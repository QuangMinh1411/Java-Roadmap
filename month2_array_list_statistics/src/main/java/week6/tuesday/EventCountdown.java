package week6.tuesday;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

/**
 * Mục 9, bài 4: phân tích ngày giờ, đổi múi giờ và tính thời gian đến sự kiện.
 * Chạy từ gốc dự án (không truyền tham số sẽ dùng ngày mẫu):
 * java month2_array_list_statistics/src/main/java/week6/tuesday/EventCountdown.java "25/12/2026 09:00"
 */
public class EventCountdown {
    private static final ZoneId VIETNAM = ZoneId.of("Asia/Ho_Chi_Minh");
    // uuuu + STRICT từ chối ngày như 31/02, không tự điều chỉnh về ngày cuối tháng.
    private static final DateTimeFormatter INPUT_FORMAT = DateTimeFormatter
            .ofPattern("dd/MM/uuuu HH:mm", Locale.ROOT).withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter OUTPUT_FORMAT = DateTimeFormatter
            .ofPattern("dd/MM/uuuu HH:mm XXX VV", Locale.ROOT);

    public static void main(String[] args) {
        if (args.length > 1) {
            System.err.println("Lỗi: nhận một tham số ngày giờ, ví dụ \"25/12/2026 09:00\".");
            System.exit(1);
            return;
        }
        String input = args.length == 0 ? "25/12/2026 09:00" : args[0];
        try {
            System.out.println(buildReport(input, ZonedDateTime.now(VIETNAM)));
        } catch (DateTimeParseException | IllegalArgumentException e) {
            System.err.println("Lỗi: cần ngày giờ hợp lệ theo dd/MM/yyyy HH:mm.");
            System.exit(1);
        }
    }

    /** Nhận thời điểm hiện tại qua tham số để có thể kiểm tra kết quả cố định. */
    public static String buildReport(String input, ZonedDateTime now) {
        if (input == null || now == null) {
            throw new IllegalArgumentException("Ngày giờ và thời điểm hiện tại không được null.");
        }
        LocalDateTime localEvent = LocalDateTime.parse(input.strip(), INPUT_FORMAT);
        ZonedDateTime event = ZonedDateTime.of(localEvent, VIETNAM);
        StringBuilder report = new StringBuilder();
        report.append("Việt Nam: ").append(event.format(OUTPUT_FORMAT)).append('\n')
                .append("New York: ").append(event.withZoneSameInstant(ZoneId.of("America/New_York"))
                        .format(OUTPUT_FORMAT)).append('\n')
                .append("London:   ").append(event.withZoneSameInstant(ZoneId.of("Europe/London"))
                        .format(OUTPUT_FORMAT)).append('\n');

        if (event.isBefore(now)) {
            report.append("Sự kiện đã diễn ra.");
        } else if (event.isEqual(now)) {
            report.append("Sự kiện đang bắt đầu.");
        } else {
            // So theo thời điểm thực; một ngày ở đây là đủ 24 giờ.
            long hours = ChronoUnit.HOURS.between(now, event);
            if (hours == 0) {
                report.append("Còn dưới 1 giờ đến sự kiện.");
            } else {
                report.append("Còn ").append(hours / 24).append(" ngày ")
                        .append(hours % 24).append(" giờ (tính theo giờ trọn vẹn).");
            }
        }
        return report.toString();
    }
}
