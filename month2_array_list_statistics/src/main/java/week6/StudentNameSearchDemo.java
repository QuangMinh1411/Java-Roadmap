package week6;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;

/**
 * Minh họa tìm kiếm chuỗi theo string_nlp.md: strip, lowercase và contains.
 * Mỗi tên trong mảng đại diện cho một sinh viên của danh sách 10 sinh viên.
 *
 * Hợp đồng:
 * - Bỏ khoảng trắng hai đầu tên và từ khóa, so sánh không phân biệt hoa/thường.
 * - Tìm chuỗi con bằng contains, không yêu cầu khớp toàn bộ tên.
 * - Từ khóa rỗng sau strip trả toàn bộ; không tìm thấy trả danh sách rỗng.
 * - Giữ dấu tiếng Việt: "anh" không khớp "Ánh".
 * - Không sửa tên gốc; kết quả là danh sách mới, giữ thứ tự đầu vào.
 * - Mảng, tên hoặc từ khóa null bị từ chối bằng IllegalArgumentException.
 *
 * Chạy từ thư mục gốc dự án:
 * java month2_array_list_statistics/src/main/java/week6/StudentNameSearchDemo.java
 */
public class StudentNameSearchDemo {
    public static void main(String[] args) {
        String[] students = {
                "An", "Anh", "Bình", "Chi", "Dũng",
                "Hà", "Hương", "Linh", "Ngọc", "Ánh"
        };
        System.out.println("Danh sách " + students.length + " sinh viên: " + Arrays.toString(students));

        printSearch(students, " an "); // [An, Anh].
        printSearch(students, "AN");   // Không phân biệt hoa/thường.
        printSearch(students, " LINH ");
        printSearch(students, " ánh "); // [Ánh]: giữ dấu.
        printSearch(students, "anh");   // [Anh], không tự bỏ dấu để khớp Ánh.
        printSearch(students, "");      // Toàn bộ 10 sinh viên.
        printSearch(students, "   ");   // strip thành rỗng: cũng trả toàn bộ.
        printSearch(students, "zzz");   // Không tìm thấy: [].
    }

    /** Trả tên gốc của các sinh viên có tên chứa từ khóa sau chuẩn hóa để so sánh. */
    public static ArrayList<String> searchNames(String[] students, String keyword) {
        if (students == null || keyword == null) {
            throw new IllegalArgumentException("Danh sách sinh viên và từ khóa không được null.");
        }

        String normalizedKeyword = keyword.strip().toLowerCase(Locale.ROOT);
        ArrayList<String> matches = new ArrayList<>();
        for (int i = 0; i < students.length; i++) {
            if (students[i] == null) {
                throw new IllegalArgumentException("Tên sinh viên tại chỉ số " + i + " không được null.");
            }
            // Chỉ chuẩn hóa bản dùng để tìm; giữ nguyên tên trong mảng nguồn.
            // Locale.ROOT giúp kết quả không phụ thuộc ngôn ngữ mặc định của máy.
            String normalizedName = students[i].strip().toLowerCase(Locale.ROOT);
            // Mọi chuỗi đều contains("") nên tự đáp ứng hợp đồng từ khóa rỗng.
            if (normalizedName.contains(normalizedKeyword)) {
                matches.add(students[i]);
            }
        }
        return matches;
    }

    private static void printSearch(String[] students, String keyword) {
        ArrayList<String> matches = searchNames(students, keyword);
        System.out.printf("Từ khóa '%s' → %s (%d kết quả)%n", keyword, matches, matches.size());
    }
}
