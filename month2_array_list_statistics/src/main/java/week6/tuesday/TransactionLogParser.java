package week6.tuesday;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Mục 10: phân tích nhật ký giao dịch và báo cáo tài chính bằng String, Regex,
 * BigDecimal, Math, LocalDateTime, DateTimeFormatter và ChronoUnit.
 *
 * Chính sách: bỏ qua dòng trắng; ghi nhận lỗi theo số dòng rồi tiếp tục.
 * Chỉ SUCCESS đóng góp doanh thu/max; SUCCESS và FAILED hợp lệ đều tính mốc giờ.
 * Mỗi dòng đúng mẫu là một bản ghi, không khử trùng mã giao dịch.
 * null bị từ chối; nhật ký rỗng/toàn lỗi cho các thống kê bằng 0, không chia cho 0.
 *
 * Chạy từ gốc dự án:
 * java month2_array_list_statistics/src/main/java/week6/tuesday/TransactionLogParser.java
 */
public class TransactionLogParser {
    private static final Pattern LOG_PATTERN = Pattern.compile(
            "^\\[([0-9]{4}-[0-9]{2}-[0-9]{2} [0-9]{2}:[0-9]{2}:[0-9]{2})\\]"
                    + "\\s+(TXN-[0-9]+)\\s+\\|\\s+CUSTOMER:\\s+(.+?)"
                    + "\\s+\\|\\s+AMOUNT:\\s+([0-9]+\\.[0-9]{2})"
                    + "\\s+\\|\\s+STATUS:\\s+(SUCCESS|FAILED)$");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter
            .ofPattern("uuuu-MM-dd HH:mm:ss", Locale.ROOT).withResolverStyle(ResolverStyle.STRICT);

    public static void main(String[] args) {
        String rawLogs = """
                [2026-12-01 08:15:30] TXN-1001 | CUSTOMER: Nguyen Van A | AMOUNT: 1250.75 | STATUS: SUCCESS
                [2026-12-01 09:42:10] TXN-1002 | CUSTOMER: Tran Thi B   | AMOUNT: 340.20  | STATUS: SUCCESS
                [2026-12-01 10:05:00] TXN-1003 | CUSTOMER: Le Van C     | AMOUNT: 500.00  | STATUS: FAILED
                [2026-12-01 11:30:45] TXN-1004 | CUSTOMER: Pham Minh D  | AMOUNT: 2890.05 | STATUS: SUCCESS
                [INVALID-DATE-LINE]   TXN-9999 | CORRUPTED DATA RECORD
                [2026-12-01 14:20:15] TXN-1005 | CUSTOMER: Hoang Thi E  | AMOUNT: 719.00  | STATUS: SUCCESS
                """;
        System.out.println(analyze(rawLogs));
    }

    /** Phân tích chuỗi và trả báo cáo mới; không sửa đầu vào, không dùng double cho tiền. */
    public static String analyze(String rawLogs) {
        if (rawLogs == null) {
            throw new IllegalArgumentException("Nhật ký không được null.");
        }
        BigDecimal totalRevenue = new BigDecimal("0.00");
        BigDecimal maxTransaction = new BigDecimal("0.00");
        String topCustomer = "N/A";
        int successCount = 0;
        int failedCount = 0;
        int corruptedCount = 0;
        LocalDateTime firstTimestamp = null;
        LocalDateTime lastTimestamp = null;
        StringBuilder report = new StringBuilder("=== BẮT ĐẦU PHÂN TÍCH NHẬT KÝ GIAO DỊCH ===\n");

        // Không strip toàn bộ văn bản để số dòng lỗi khớp với dữ liệu gốc.
        String[] lines = rawLogs.split("\\R", -1);
        for (int i = 0; i < lines.length; i++) {
            String cleanLine = lines[i].strip();
            if (cleanLine.isEmpty()) {
                continue;
            }
            Matcher matcher = LOG_PATTERN.matcher(cleanLine);
            if (!matcher.matches()) {
                corruptedCount++;
                report.append("[CẢNH BÁO] Dòng #").append(i + 1)
                        .append(" sai định dạng: ").append(cleanLine).append('\n');
                continue;
            }

            try {
                LocalDateTime timestamp = LocalDateTime.parse(matcher.group(1), TIME_FORMAT);
                String txnId = matcher.group(2);
                String customer = matcher.group(3).strip();
                if (customer.isEmpty()) {
                    corruptedCount++;
                    report.append("[LỖI DỮ LIỆU] Dòng #").append(i + 1)
                            .append(": tên khách hàng rỗng.\n");
                    continue;
                }
                BigDecimal amount = new BigDecimal(matcher.group(4));
                String status = matcher.group(5);

                // Chỉ cập nhật thống kê sau khi toàn bộ dữ liệu dòng đã hợp lệ.
                if (firstTimestamp == null || timestamp.isBefore(firstTimestamp)) {
                    firstTimestamp = timestamp;
                }
                if (lastTimestamp == null || timestamp.isAfter(lastTimestamp)) {
                    lastTimestamp = timestamp;
                }
                if ("SUCCESS".equals(status)) {
                    successCount++;
                    totalRevenue = totalRevenue.add(amount);
                    // Ghi nhận cả giao dịch đầu có giá trị 0.00; hòa thì giữ dòng đầu.
                    if (successCount == 1 || amount.compareTo(maxTransaction) > 0) {
                        maxTransaction = amount;
                        topCustomer = customer + " (" + txnId + ")";
                    }
                } else {
                    failedCount++;
                }
            } catch (DateTimeParseException | NumberFormatException e) {
                corruptedCount++;
                report.append("[LỖI DỮ LIỆU] Dòng #").append(i + 1)
                        .append(": ").append(e.getMessage()).append('\n');
            }
        }

        BigDecimal averageRevenue = successCount == 0 ? new BigDecimal("0.00")
                : totalRevenue.divide(BigDecimal.valueOf(successCount), 2, RoundingMode.HALF_UP);
        long activeMinutes = firstTimestamp == null ? 0
                : ChronoUnit.MINUTES.between(firstTimestamp, lastTimestamp);
        // double chỉ dùng cho số giờ hiển thị, không dùng để tính tiền.
        double activeHours = Math.round(activeMinutes / 60.0 * 10.0) / 10.0;

        report.append("\n=== BÁO CÁO TỔNG HỢP TÀI CHÍNH ===\n")
                .append("- Giao dịch thành công: ").append(successCount)
                .append(" | Thất bại: ").append(failedCount)
                .append(" | Lỗi định dạng/dữ liệu: ").append(corruptedCount).append('\n')
                .append("- Tổng doanh thu (chính xác tuyệt đối): $").append(totalRevenue.toPlainString()).append('\n')
                .append("- Giá trị trung bình mỗi giao dịch: $").append(averageRevenue.toPlainString()).append('\n')
                .append("- Giao dịch giá trị cao nhất: $").append(maxTransaction.toPlainString())
                .append(" - ").append(topCustomer).append('\n')
                .append("- Tổng thời gian ghi nhận nhật ký: ").append(activeMinutes)
                .append(" phút (").append(activeHours).append(" giờ)\n");
        return report.toString();
    }
}
