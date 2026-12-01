package week6.thursday;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Tuần 6 - Thứ Năm: Kiểm tra định dạng mã sinh viên chuẩn bằng Regex.
 *
 * Quy chuẩn:
 * - Bắt đầu bằng "SV" (đúng chữ hoa) và theo sau đúng 4 chữ số ASCII [0-9].
 * - Dùng matches() để kiểm tra toàn chuỗi (không khớp từng phần).
 * - Không tự ý strip/toUpperCase trước khi kiểm tra hợp lệ thô:
 *   "SV001", "sv0001", "SV12345", " SV0001" đều không hợp lệ trước chuẩn hóa.
 *
 * Chạy từ thư mục gốc dự án:
 * java month2_array_list_statistics/src/main/java/week6/thursday/StudentCodeValidatorDemo.java
 */
public class StudentCodeValidatorDemo {
    public static final String STUDENT_CODE_REGEX = "SV[0-9]{4}";
    private static final Pattern STUDENT_CODE_PATTERN = Pattern.compile(STUDENT_CODE_REGEX);

    public static void main(String[] args) {
        System.out.println("=== KIỂM TRA MÃ SINH VIÊN TRƯỚC CHUẨN HÓA (Regex: " + STUDENT_CODE_REGEX + ") ===");
        System.out.printf("%-16s | %-18s | %-18s | %s%n",
                "Đầu vào", "Trước chuẩn hóa", "Sau chuẩn hóa", "Ghi chú");
        System.out.println("-".repeat(86));

        verifyCase("SV0001", true, true, "Hợp lệ chuẩn");
        verifyCase("SV1234", true, true, "Hợp lệ chuẩn");
        verifyCase("SV001", false, false, "Thiếu chữ số (chỉ có 3 chữ số)");
        verifyCase("sv0001", false, true, "Sai chữ thường 'sv' trước chuẩn hóa");
        verifyCase("SV12345", false, false, "Dư chữ số (5 chữ số; matches kiểm tra toàn chuỗi)");
        verifyCase(" SV0001", false, true, "Dư khoảng trắng đầu trước chuẩn hóa");
        verifyCase("SV0001 ", false, true, "Dư khoảng trắng cuối trước chuẩn hóa");
        verifyCase("SV0001\n", false, true, "Dư ký tự xuống dòng cuối");
        verifyCase("SV00A1", false, false, "Chứa ký tự không phải chữ số ASCII");
        verifyCase("SV\uFF10\uFF10\uFF10\uFF11", false, false, "Chữ số fullwidth Unicode (không phải ASCII)");
        verifyCase("", false, false, "Chuỗi rỗng");
        verifyCase(null, false, false, "Đầu vào null");

        System.out.println("\nTất cả ca kiểm thử đều khớp kỳ vọng.");
    }

    /**
     * Kiểm tra toàn chuỗi có khớp mã chuẩn SV + 4 chữ số ASCII hay không.
     * Chính sách null: trả về false, không ném NullPointerException.
     */
    public static boolean isValidStudentCode(String code) {
        if (code == null) {
            return false;
        }
        // Matcher.matches() đối chiếu toàn bộ chuỗi; tương đương Pattern.matches(STUDENT_CODE_REGEX, code).
        return STUDENT_CODE_PATTERN.matcher(code).matches();
    }

    /**
     * Chuẩn hóa tùy chọn (cắt khoảng trắng hai đầu theo Unicode và viết hoa theo Locale.ROOT).
     * Trả về null nếu đầu vào là null.
     */
    public static String normalizeStudentCode(String code) {
        if (code == null) {
            return null;
        }
        return code.strip().toUpperCase(Locale.ROOT);
    }

    private static void verifyCase(String input, boolean expectedRaw,
                                   boolean expectedAfterNormalize, String note) {
        boolean actualRaw = isValidStudentCode(input);
        boolean actualMatchesApi = input != null && Pattern.matches(STUDENT_CODE_REGEX, input);
        if (actualRaw != actualMatchesApi) {
            throw new AssertionError("Pattern.compile().matcher().matches() lệch với Pattern.matches() ở: " + input);
        }

        String normalized = normalizeStudentCode(input);
        boolean actualNormalized = isValidStudentCode(normalized);

        if (actualRaw != expectedRaw) {
            throw new AssertionError("Sai kết quả trước chuẩn hóa cho đầu vào: " + formatInput(input));
        }
        if (actualNormalized != expectedAfterNormalize) {
            throw new AssertionError("Sai kết quả sau chuẩn hóa cho đầu vào: " + formatInput(input));
        }

        System.out.printf("%-16s | %-18s | %-18s | %s%n",
                formatInput(input),
                actualRaw ? "Hợp lệ" : "Không hợp lệ",
                actualNormalized ? "Hợp lệ" : "Không hợp lệ",
                note);
    }

    private static String formatInput(String input) {
        if (input == null) {
            return "null";
        }
        return "'" + input.replace("\n", "\\n") + "'";
    }
}
