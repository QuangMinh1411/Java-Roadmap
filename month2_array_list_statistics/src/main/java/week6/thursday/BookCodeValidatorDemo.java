package week6.thursday;

import java.util.regex.Pattern;

/**
 * Tuần 6 - Thứ Năm: Kiểm tra mã sách chuẩn bằng Regex.
 *
 * Quy chuẩn:
 * - Bắt đầu bằng "BK-" (đúng chữ hoa) và theo sau đúng 6 chữ số ASCII [0-9].
 * - Dùng matches() để kiểm tra toàn chuỗi (không khớp từng phần).
 * - Nộp 5 ca kiểm thử:
 *   1. "BK-000123"  -> Đạt
 *   2. "BK-123"     -> Không đạt (thiếu chữ số: chỉ có 3 chữ số)
 *   3. "BK-000123X" -> Không đạt (dư ký tự 'X' ở cuối)
 *   4. "bk-000123"  -> Không đạt (sai chữ thường 'bk-')
 *   5. "BK-0001234" -> Không đạt (dư chữ số: 7 chữ số)
 *
 * Chạy từ thư mục gốc dự án:
 * java month2_array_list_statistics/src/main/java/week6/thursday/BookCodeValidatorDemo.java
 */
public class BookCodeValidatorDemo {
    public static final String BOOK_CODE_REGEX = "BK-[0-9]{6}";
    private static final Pattern BOOK_CODE_PATTERN = Pattern.compile(BOOK_CODE_REGEX);

    public static void main(String[] args) {
        System.out.println("=== KIỂM TRA MÃ SÁCH CHUẨN (Regex: " + BOOK_CODE_REGEX + ") ===");
        System.out.printf("%-4s | %-14s | %-10s | %s%n", "Ca", "Mã sách", "Kết quả", "Giải thích");
        System.out.println("-".repeat(74));

        verifyCase(1, "BK-000123", true, "Đúng tiền tố BK- và đúng 6 chữ số ASCII");
        verifyCase(2, "BK-123", false, "Thiếu chữ số (chỉ có 3/6 chữ số)");
        verifyCase(3, "BK-000123X", false, "Dư ký tự 'X' ở cuối; matches() kiểm tra toàn chuỗi");
        verifyCase(4, "bk-000123", false, "Sai chữ thường 'bk-' (phân biệt hoa/thường)");
        verifyCase(5, "BK-0001234", false, "Dư chữ số (7 chữ số thay vì đúng 6 chữ số)");

        // Kiểm tra biên bổ sung cho chính sách null và chữ số ngoài ASCII
        if (isValidBookCode(null) || isValidBookCode("BK-\uFF10\uFF10\uFF10\uFF11\uFF12\uFF13")) {
            throw new AssertionError("null và chữ số không phải ASCII phải bị từ chối.");
        }

        System.out.println("\nTất cả 5 ca nộp đều khớp kỳ vọng.");
    }

    /**
     * Kiểm tra toàn chuỗi có khớp mã sách BK- theo sau đúng 6 chữ số ASCII hay không.
     * Chính sách null: trả về false, không ném NullPointerException.
     */
    public static boolean isValidBookCode(String code) {
        if (code == null) {
            return false;
        }
        return BOOK_CODE_PATTERN.matcher(code).matches();
    }

    private static void verifyCase(int caseNumber, String input, boolean expected, String reason) {
        boolean actual = isValidBookCode(input);
        boolean actualMatchesApi = input != null && Pattern.matches(BOOK_CODE_REGEX, input);
        if (actual != actualMatchesApi) {
            throw new AssertionError("Kết quả Pattern.matcher().matches() lệch với Pattern.matches() ở ca #" + caseNumber);
        }
        if (actual != expected) {
            throw new AssertionError("Sai kết quả ở ca #" + caseNumber + ": " + input);
        }

        System.out.printf("%-4d | %-14s | %-10s | %s%n",
                caseNumber, "'" + input + "'", actual ? "Đạt" : "Không đạt", reason);
    }
}
