package week6.tuesday;

import java.util.Arrays;
import java.util.Locale;

/**
 * Mục 9, bài 2: strip, split và đếm từ "java" không phân biệt hoa/thường.
 * Từ được phân cách bằng khoảng trắng; "java," khác từ "java" trong bài này.
 * Chạy từ gốc dự án:
 * java month2_array_list_statistics/src/main/java/week6/tuesday/TextKeywordStatistics.java
 */
public class TextKeywordStatistics {
    public static void main(String[] args) {
        System.out.println(analyze("   Java   21   is   powerful   and   modern!  "));
        System.out.println(analyze(" Java\tJAVA\njava "));
        System.out.println(analyze("  \t\n  "));
    }

    /** null bị từ chối; chuỗi rỗng/toàn khoảng trắng cho 0 từ và 0 lần xuất hiện. */
    public static String analyze(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Văn bản không được null.");
        }
        String stripped = text.strip();
        // Xử lý rỗng trước split để không tạo token "".
        String[] words = stripped.isEmpty() ? new String[0] : stripped.split("\\s+");
        int javaCount = 0;
        for (String word : words) {
            if (word.toLowerCase(Locale.ROOT).equals("java")) {
                javaCount++;
            }
        }

        return new StringBuilder()
                .append("Chuỗi chuẩn hóa: '").append(String.join(" ", words)).append("'\n")
                .append("Các từ: ").append(Arrays.toString(words)).append('\n')
                .append("Tổng số từ: ").append(words.length).append('\n')
                .append("Số lần xuất hiện của java: ").append(javaCount).append('\n')
                .toString();
    }
}
