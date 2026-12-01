package week6.tuesday;

import java.util.Locale;

/**
 * Minh họa strip, split, đổi hoa/thường theo text_and_core_utilities.md.
 * Dựng tên đã chuẩn hóa bằng StringBuilder; chuỗi nguồn không thay đổi.
 *
 * Chạy từ thư mục gốc dự án:
 * java month2_array_list_statistics/src/main/java/week6/tuesday/NameNormalizationDemo.java
 */
public class NameNormalizationDemo {
    public static void main(String[] args) {
        runExample("Tên nhiều từ", "  nGUYỄN   vĂN aN ", "Nguyễn Văn An");
        runExample("Tên một từ", "  hƯƠNG  ", "Hương");
        runExample("Toàn khoảng trắng", "     ", "");
        runExample("Chuỗi rỗng", "", "");
        runExample("Tab, xuống dòng và dấu cách Unicode", "\u2003nGUYỄN\t vĂN\naN\u2003",
                "Nguyễn Văn An");
        runExample("Tên đã chuẩn hóa", "Nguyễn Văn An", "Nguyễn Văn An");

        // Chính sách null: báo đầu vào sai một cách rõ ràng, không coi null là tên rỗng.
        try {
            normalizeName(null);
        } catch (IllegalArgumentException e) {
            System.out.println("Đầu vào null → Từ chối: " + e.getMessage());
        }
    }

    /**
     * Bỏ khoảng trắng hai đầu, gộp khoảng trắng giữa các từ thành một dấu cách.
     * Mỗi từ có chữ đầu viết hoa và phần còn lại viết thường, giữ dấu tiếng Việt.
     * Khoảng trắng theo Character.isWhitespace (như strip), gồm tab và xuống dòng.
     * Chuỗi rỗng hoặc toàn khoảng trắng trả về "".
     * @throws IllegalArgumentException nếu name là null
     */
    public static String normalizeName(String name) {
        if (name == null) {
            throw new IllegalArgumentException("Tên không được null.");
        }

        String stripped = name.strip();
        // Tránh tạo từ rỗng và truy cập ký tự đầu của chuỗi rỗng.
        if (stripped.isEmpty()) {
            return "";
        }

        // Locale.ROOT giúp kết quả không phụ thuộc ngôn ngữ mặc định của máy.
        // Dùng cùng định nghĩa khoảng trắng với strip thay vì chỉ dấu cách ASCII.
        String[] words = stripped.toLowerCase(Locale.ROOT).split("\\p{javaWhitespace}+");
        StringBuilder result = new StringBuilder();
        for (String word : words) {
            if (result.length() > 0) {
                result.append(' '); // Chỉ thêm một dấu cách giữa hai từ.
            }

            // Lấy ký tự Unicode đầu tiên mà không cắt đôi một cặp surrogate.
            int firstEnd = word.offsetByCodePoints(0, 1);
            result.append(word.substring(0, firstEnd).toUpperCase(Locale.ROOT));
            result.append(word, firstEnd, word.length());
        }
        return result.toString();
    }

    private static void runExample(String label, String input, String expected) {
        String result = normalizeName(input);
        System.out.printf("%s → \"%s\"%n", label, result);
        if (!expected.equals(result)) {
            throw new AssertionError("Sai kết quả ở ca " + label + "; cần: " + expected);
        }
    }
}
