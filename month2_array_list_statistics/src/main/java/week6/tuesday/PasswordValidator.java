package week6.tuesday;

import java.util.ArrayList;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Mục 9, bài 5: kiểm tra tất cả tiêu chí và liệt kê từng lỗi, không dừng ở lỗi đầu.
 * Độ dài dùng String.length theo đề; chữ hoa/thường dùng miền A-Z/a-z.
 * Chạy từ gốc dự án:
 * java month2_array_list_statistics/src/main/java/week6/tuesday/PasswordValidator.java
 */
public class PasswordValidator {
    private static final Pattern WHITESPACE = Pattern.compile("\\s", Pattern.UNICODE_CHARACTER_CLASS);
    private static final Pattern UPPERCASE = Pattern.compile("[A-Z]");
    private static final Pattern LOWERCASE = Pattern.compile("[a-z]");
    private static final Pattern DIGIT = Pattern.compile("[0-9]");
    private static final Pattern SPECIAL = Pattern.compile("[!@#$%^&*]");

    public static void main(String[] args) {
        // Chỉ là mật khẩu mẫu dùng cho bài tập.
        String[] passwords = {"Java2026!", "Ab1!", "java2026!", "JAVA2026!", "JavaJava!",
                "Java2026", "Java 2026!", "Java\n2026!", "Password2026!", "Ab123456!",
                "A".repeat(33) + "a1!", "", null};
        for (int i = 0; i < passwords.length; i++) {
            ArrayList<String> errors = validate(passwords[i]);
            System.out.printf("Mật khẩu mẫu #%d: %s%n", i + 1, errors.isEmpty() ? "VALID" : "INVALID");
            for (String error : errors) {
                System.out.println("  - " + error);
            }
        }
    }

    /** Trả về danh sách lỗi; danh sách rỗng là hợp lệ. null được báo là đầu vào sai. */
    public static ArrayList<String> validate(String password) {
        ArrayList<String> errors = new ArrayList<>();
        if (password == null) {
            errors.add("Mật khẩu không được null.");
            return errors;
        }
        if (password.length() < 8 || password.length() > 32) {
            errors.add("Độ dài phải từ 8 đến 32 ký tự.");
        }
        // find() nhận cả tab/xuống dòng; không dùng .* vốn không khớp mọi dòng.
        if (WHITESPACE.matcher(password).find()) {
            errors.add("Không được chứa khoảng trắng, tab hoặc xuống dòng.");
        }
        if (!UPPERCASE.matcher(password).find()) {
            errors.add("Thiếu chữ cái in hoa A-Z.");
        }
        if (!LOWERCASE.matcher(password).find()) {
            errors.add("Thiếu chữ cái thường a-z.");
        }
        if (!DIGIT.matcher(password).find()) {
            errors.add("Thiếu chữ số 0-9.");
        }
        if (!SPECIAL.matcher(password).find()) {
            errors.add("Thiếu ký tự đặc biệt trong !@#$%^&*.");
        }
        String lower = password.toLowerCase(Locale.ROOT);
        if (lower.contains("password")) {
            errors.add("Không được chứa chuỗi password (không phân biệt hoa/thường).");
        }
        if (lower.contains("123456")) {
            errors.add("Không được chứa chuỗi 123456.");
        }
        return errors;
    }
}
