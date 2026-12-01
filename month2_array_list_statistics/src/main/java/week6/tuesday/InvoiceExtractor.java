package week6.tuesday;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Mục 9, bài 3: Matcher.find, nhóm bắt giữ và tổng tiền bằng BigDecimal.
 * Chạy từ gốc dự án:
 * java month2_array_list_statistics/src/main/java/week6/tuesday/InvoiceExtractor.java
 */
public class InvoiceExtractor {
    private static final Pattern INVOICE_PATTERN = Pattern.compile(
            "#(ORD-[0-9]{4}-[0-9]{3})\\s*\\|\\s*Số tiền:\\s*"
                    + "([0-9]+\\.[0-9]{2})\\s+USD\\b");

    public static void main(String[] args) {
        String logs = "Mã ĐH: #ORD-2026-001 | Số tiền: 1250.50 USD; "
                + "Mã ĐH: #ORD-2026-042 | Số tiền: 89.00 USD";
        System.out.println(extractAndReport(logs)); // Tổng: 1339.50 USD.
        System.out.println(extractAndReport("Không có hóa đơn hợp lệ."));
    }

    /**
     * Chỉ trích các đoạn đúng mẫu; đoạn không khớp bị bỏ qua, không tính vào tổng.
     * Nhận số tiền không âm, đúng hai chữ số thập phân và đơn vị USD.
     * null bị từ chối; rỗng/không có kết quả cho tổng 0.00 USD.
     */
    public static String extractAndReport(String logs) {
        if (logs == null) {
            throw new IllegalArgumentException("Nhật ký không được null.");
        }
        Matcher matcher = INVOICE_PATTERN.matcher(logs);
        BigDecimal total = new BigDecimal("0.00");
        int count = 0;
        StringBuilder report = new StringBuilder();
        while (matcher.find()) {
            String orderId = matcher.group(1);
            // Tạo từ chuỗi để không đưa sai số double vào phép tính tiền.
            BigDecimal amount = new BigDecimal(matcher.group(2));
            total = total.add(amount);
            count++;
            report.append(orderId).append(" → ").append(amount.toPlainString()).append(" USD\n");
        }
        report.append("Số hóa đơn tìm thấy: ").append(count).append('\n')
                .append("Tổng số tiền: ").append(total.toPlainString()).append(" USD\n");
        return report.toString();
    }
}
