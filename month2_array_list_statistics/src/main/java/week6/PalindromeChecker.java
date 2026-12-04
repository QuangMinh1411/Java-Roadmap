package week6;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Tuần 6: Kiểm tra chuỗi đối xứng (Palindrome) sau khi bỏ khoảng trắng và chuyển chữ thường.
 *
 * Quy tắc và chính sách công bố:
 * 1. Chuẩn hóa đầu vào:
 *    - Loại bỏ toàn bộ ký tự khoảng trắng theo {@code Character.isWhitespace}
 *      ({@code \p{javaWhitespace}+}: dấu cách, tab, xuống dòng, khoảng trắng Unicode).
 *    - Chuyển về chữ thường bằng {@link String#toLowerCase(Locale)} với {@link Locale#ROOT}.
 * 2. Chính sách dấu câu (Punctuation Policy):
 *    - KHÔNG loại bỏ dấu câu hay ký tự đặc biệt; dấu câu được giữ nguyên để đối chiếu.
 *    - Hệ quả: {@code "madam!"} hoặc {@code "A man, a plan, a canal: Panama"} trả về {@code false}
 *      vì dấu câu không đối xứng (khác với biến thể chỉ giữ chữ và số). Ngược lại {@code "a, a"}
 *      trả về {@code true} vì dấu phẩy ở đúng tâm đối xứng.
 * 3. Đối chiếu Unicode:
 *    - So sánh hai đầu trên mảng Unicode code point ({@code normalized.codePoints().toArray()}),
 *      bảo toàn cặp surrogate cho ký tự ngoài BMP (ví dụ {@code "A 😀 a"} là palindrome).
 * 4. Biên rỗng & {@code null}:
 *    - Chuỗi rỗng hoặc chỉ gồm khoảng trắng sau chuẩn hóa thành {@code ""}, được tính là {@code true}.
 *    - Đầu vào {@code null} bị từ chối bằng {@link IllegalArgumentException}.
 *
 * Chạy từ thư mục gốc dự án:
 * java month2_array_list_statistics/src/main/java/week6/PalindromeChecker.java
 */
public class PalindromeChecker {
    private static final Pattern WHITESPACE = Pattern.compile("\\p{javaWhitespace}+");

    public static void main(String[] args) {
        System.out.println("=== KIỂM TRA PALINDROME (Bỏ khoảng trắng + lowercase) ===");
        System.out.println("Chính sách dấu câu: GIỮ NGUYÊN dấu câu (chỉ bỏ khoảng trắng theo Character.isWhitespace).");
        System.out.println("So sánh: đối chiếu theo Unicode code point, không phân biệt hoa/thường (Locale.ROOT).\n");

        // Các ca cốt lõi theo yêu cầu
        verify("Never odd or even", true, "Bỏ khoảng trắng + lowercase -> 'neveroddoreven'");
        verify("Java", false, "Đảo thành 'avaj' != 'java'");

        // Các ca chứng minh chính sách dấu câu
        verify("madam!", false, "Giữ dấu câu '!' -> 'madam!' != '!madam'");
        verify("A man, a plan, a canal: Panama", false, "Giữ dấu ',' và ':' nên không đối xứng");
        verify("a, a", true, "Giữ dấu ',' ở giữa tâm đối xứng -> 'a,a'");

        // Các ca khoảng trắng nhiều dạng, Unicode, tiếng Việt, một ký tự, rỗng
        verify("  Race\tCar\n ", true, "Bỏ space/tab/newline + lowercase -> 'racecar'");
        verify("\u2003Mâm\u2003", true, "Tiếng Việt có dấu + EM SPACE -> 'mâm'");
        verify("A 😀 a", true, "Unicode surrogate pair đối xứng theo code point -> 'a😀a'");
        verify("x", true, "Một ký tự đơn");
        verify("", true, "Chuỗi rỗng sau chuẩn hóa -> true theo quy ước");
        verify("   \t\n\u2003  ", true, "Chỉ khoảng trắng -> '' sau chuẩn hóa -> true");

        try {
            isPalindrome(null);
            throw new AssertionError("Lẽ ra phải từ chối đầu vào null.");
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] null                           -> Từ chối: " + e.getMessage());
        }

        System.out.println("\nTất cả ca kiểm thử đều khớp kỳ vọng.");
    }

    /**
     * Chuẩn hóa bằng cách bỏ toàn bộ khoảng trắng và chuyển chữ thường theo {@link Locale#ROOT};
     * giữ nguyên dấu câu.
     *
     * @throws IllegalArgumentException nếu {@code text} là {@code null}
     */
    public static String normalize(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Chuỗi đầu vào không được null.");
        }
        return WHITESPACE.matcher(text).replaceAll("").toLowerCase(Locale.ROOT);
    }

    /**
     * Kiểm tra chuỗi có đối xứng sau khi bỏ khoảng trắng và lowercase hay không.
     * Dấu câu vẫn được giữ nguyên theo chính sách công bố.
     *
     * @throws IllegalArgumentException nếu {@code text} là {@code null}
     */
    public static boolean isPalindrome(String text) {
        String normalized = normalize(text);
        int[] codePoints = normalized.codePoints().toArray();
        int left = 0;
        int right = codePoints.length - 1;
        while (left < right) {
            if (codePoints[left] != codePoints[right]) {
                return false;
            }
            left++;
            right--;
        }
        return true;
    }

    private static void verify(String input, boolean expected, String note) {
        boolean actual = isPalindrome(input);
        if (actual != expected) {
            throw new AssertionError(String.format(
                    "Sai kết quả cho '%s': cần %s, nhận %s", input, expected, actual));
        }
        System.out.printf("[PASS] %-30s | chuẩn hóa='%s' | kết quả=%-5s | %s%n",
                "'" + input.replace("\n", "\\n").replace("\t", "\\t") + "'",
                normalize(input),
                actual,
                note);
    }
}
