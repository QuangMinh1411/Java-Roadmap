package week6.monday;

/**
 * Minh họa String theo string_nlp.md, mục 7.3.
 * Java dùng dấu nháy kép cho chuỗi: "Java"; dấu nháy đơn dành cho một ký tự.
 *
 * Kết luận viết trước khi chạy:
 * - Hai literal "Java" dùng chung đối tượng trong String pool: == true, equals true.
 * - Literal và new String("Java"): == false, equals true.
 * - "Java" và "java": == false, equals false (phân biệt hoa/thường).
 * - "" và new String(""): == false, equals true.
 * - null khác mọi chuỗi, kể cả ""; hai null được coi là bằng nhau.
 *
 * Chạy từ thư mục gốc dự án:
 * java month2_array_list_statistics/src/main/java/week6/monday/StringComparisonDemo.java
 */
public class StringComparisonDemo {
    public static void main(String[] args) {
        // In dự đoán trước khi thực hiện các phép so sánh bên dưới.
        System.out.println("""
                KẾT LUẬN TRƯỚC KHI CHẠY:
                == so tham chiếu; equals so nội dung, phân biệt hoa/thường.
                Hai literal giống nhau: == true, equals true.
                Literal và new String cùng nội dung: == false, equals true.
                Java khác java; chuỗi rỗng khác null.
                Chính sách sameContent: hai null bằng nhau, một null thì khác nhau.
                Không gọi equals trên biến null.
                """);

        String literal = "Java";
        String anotherLiteral = "Java";
        String created = new String("Java"); // Cố ý tạo đối tượng mới để so tham chiếu.

        System.out.printf("%-36s | %-5s | %s%n", "Ca so sánh", "==", "sameContent (equals)");
        compare("literal / literal", literal, anotherLiteral, true, true);
        compare("literal / new String", literal, created, false, true);
        compare("new String / new String", created, new String("Java"), false, true);
        compare("Java / java", literal, "java", false, false);
        compare("rỗng / literal rỗng", "", "", true, true);
        compare("rỗng / new String rỗng", "", new String(""), false, true);
        compare("Java / rỗng", literal, "", false, false);
        compare("Java / null", literal, null, false, false);
        compare("null / Java", null, literal, false, false);
        compare("rỗng / null", "", null, false, false);
        compare("null / rỗng", null, "", false, false);
        compare("null / null", null, null, true, true);

        System.out.println("\nTất cả 12 ca khớp dự đoán; không có NullPointerException.");
    }

    /**
     * So nội dung có phân biệt hoa/thường, an toàn với mọi cặp String/null.
     * Không quy đổi null thành "", không trim hay đổi chữ hoa/thường.
     */
    public static boolean sameContent(String left, String right) {
        if (left == null) {
            return right == null;
        }
        // left chắc chắn khác null; String.equals(null) trả false.
        return left.equals(right);
    }

    private static void compare(String label, String left, String right,
                                boolean expectedReference, boolean expectedContent) {
        boolean sameReference = left == right;
        boolean contentMatches = sameContent(left, right);
        System.out.printf("%-36s | %-5b | %b%n", label, sameReference, contentMatches);

        // Kiểm tra với dự đoán đã ghi sẵn, không cần bật tùy chọn -ea.
        if (sameReference != expectedReference || contentMatches != expectedContent) {
            throw new AssertionError("Kết quả khác dự đoán ở ca: " + label);
        }
    }
}
