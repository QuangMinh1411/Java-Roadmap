package week6;

import java.util.Arrays;
import java.util.Locale;

/**
 * Minh họa mục 10 của string_nlp.md: AI Text Sanitizer & Tokenizer.
 * Quy trình: che email/SĐT → chữ thường → bỏ nhiễu → gom khoảng trắng → tách từ.
 * Chính sách: null được coi là chuỗi rỗng; không tạo token rỗng.
 *
 * Phạm vi minh họa: email thông dụng và SĐT gồm đúng 10 chữ số, bắt đầu bằng 0.
 * Tên riêng, số dạng +84 hoặc có dấu cách/gạch nối chưa được che trong ví dụ này.
 * Token ở đây là các từ tách bằng khoảng trắng, không phải token của bộ mã hóa LLM.
 *
 * Chạy từ thư mục gốc dự án:
 * java month2_array_list_statistics/src/main/java/week6/AITextSanitizer.java
 */
public class AITextSanitizer {
    // Cho phép dấu + trong phần tên email; nhóm (?:...) nhận các miền con.
    private static final String EMAIL_REGEX =
            "[a-zA-Z0-9_+.-]+@[a-zA-Z0-9-]+(?:\\.[a-zA-Z0-9-]+)*\\.[a-zA-Z]{2,}";

    // Không nhận một đoạn 10 số nằm bên trong mã chữ/số hoặc số điện thoại dài hơn.
    private static final String PHONE_REGEX =
            "(?<![\\p{L}\\p{N}_])0[0-9]{9}(?![\\p{L}\\p{N}_])";

    public static void main(String[] args) {
        String customerFeedback = """
                Khách hàng Nguyễn Văn A (email: nguyenvana@example.com, SĐT: 0912345678)
                phản hồi:   Sản phẩm   RẤT   tốt!!   Liên hệ lại qua   support@company.vn.
                """;

        System.out.println("--- 1. VĂN BẢN GỐC (DỮ LIỆU MẪU) ---");
        System.out.println(customerFeedback);

        // Che PII trước khi chuẩn hóa để không phá định dạng cần nhận diện.
        String safeText = redactPII(customerFeedback);
        System.out.println("--- 2. SAU KHI CHE EMAIL VÀ SĐT ---");
        System.out.println(safeText);

        String[] tokens = cleanAndTokenize(safeText);
        // StringBuilder dùng để ghép báo cáo thay vì cộng chuỗi trong vòng lặp.
        StringBuilder report = new StringBuilder();
        report.append("--- 3. CHUỖI CHUẨN HÓA VÀ MẢNG TOKEN ---\n")
                .append("Chuỗi chuẩn hóa: ").append(String.join(" ", tokens)).append('\n')
                .append("Tổng số token: ").append(tokens.length).append('\n')
                .append("Mảng token: ").append(Arrays.toString(tokens)).append('\n');
        System.out.print(report);

        System.out.println("\n--- 4. CÁC CA BIÊN ---");
        printTokens("Đầu vào null", null);
        printTokens("Chuỗi rỗng", "");
        printTokens("Chỉ khoảng trắng (cả NBSP)", "  \t\n\u00A0  ");
        printTokens("Chỉ dấu câu", "!!! ... ( ) ???");
        printTokens("Tiếng Việt và khoảng trắng Unicode", "  RẤT\u00A0TỐT!\tCảm ơn. ");
        printTokens("Email có dấu + và SĐT", "Liên hệ: an+java@example.com; 0912345678.");
        printTokens("Số dài hơn 10 chữ số", "Mã: 09123456789");
    }

    /**
     * Thay email bằng <EMAIL> và SĐT 10 chữ số bắt đầu bằng 0 bằng <PHONE>.
     * Không sửa chuỗi gốc (String bất biến). null/rỗng trả về "".
     */
    public static String redactPII(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        String noEmail = text.replaceAll(EMAIL_REGEX, "<EMAIL>");
        return noEmail.replaceAll(PHONE_REGEX, "<PHONE>");
    }

    /**
     * Nhận văn bản đã che PII, trả về mảng từ; không tự gọi lại redactPII.
     * Giữ chữ Unicode, dấu kết hợp, chữ số và ngoặc của thẻ che thông tin.
     * Chữ thường làm <EMAIL>/<PHONE> trở thành <email>/<phone>.
     */
    public static String[] cleanAndTokenize(String text) {
        if (text == null || text.isEmpty()) {
            return new String[0];
        }

        // Locale.ROOT giúp kết quả không phụ thuộc ngôn ngữ mặc định của máy.
        // Không dùng [a-z] vì sẽ làm mất chữ tiếng Việt có dấu.
        String cleaned = text.toLowerCase(Locale.ROOT)
                .replaceAll("[^\\p{L}\\p{M}\\p{N}<>]", " ");
        // Ký tự nhiễu và khoảng trắng Unicode đều đã được thay bằng dấu cách.
        String normalized = cleaned.replaceAll("\\s+", " ").trim();

        // "".split(" ") tạo một token rỗng, nên xử lý riêng trước khi split.
        return normalized.isEmpty() ? new String[0] : normalized.split(" ");
    }

    private static void printTokens(String label, String text) {
        String safeText = redactPII(text);
        String[] tokens = cleanAndTokenize(safeText);
        System.out.printf("%s → %s; %d token%n", label, Arrays.toString(tokens), tokens.length);
    }
}
