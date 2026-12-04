package week6;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Tuần 6: Bộ phân tích văn bản {@code TextAnalyzer}.
 *
 * Quy tắc công bố:
 * 1. Chuẩn hóa biên: loại bỏ khoảng trắng đầu/cuối bằng {@link String#strip()} (theo chuẩn {@code Character.isWhitespace}).
 * 2. Tách token: tách theo cụm khoảng trắng {@code \p{javaWhitespace}+} (đồng nhất với {@code strip()}).
 *    Mỗi token là chuỗi ký tự liên tiếp không chứa khoảng trắng; dấu câu gắn liền với từ được giữ nguyên trong token
 *    (ví dụ {@code "Java,"} là 1 token có 5 code point).
 * 3. Đếm token và tìm từ dài nhất:
 *    - Độ dài mỗi token được đo bằng số Unicode code point ({@code codePointCount(0, length())}),
 *      tránh đếm nhầm surrogate pair (ví dụ {@code "😀🎉"} có {@code length() == 4} nhưng chỉ gồm {@code 2} code point).
 *    - Nếu nhiều token có cùng độ dài lớn nhất, chọn token xuất hiện đầu tiên.
 * 4. Đầu vào rỗng / chỉ gồm khoảng trắng: trả về {@code wordCount = 0}, {@code longestWord = ""}, {@code tokens = []}.
 * 5. Đầu vào {@code null}: từ chối bằng {@link IllegalArgumentException}.
 *
 * Chạy từ thư mục gốc dự án:
 * java month2_array_list_statistics/src/main/java/week6/TextAnalyzer.java
 */
public class TextAnalyzer {
    private static final Pattern WHITESPACE_DELIMITER = Pattern.compile("\\p{javaWhitespace}+");

    public record AnalysisResult(int wordCount, String longestWord, List<String> tokens) {
    }

    public static void main(String[] args) {
        System.out.println("=== TEXT ANALYZER (strip + tách token theo khoảng trắng + dài nhất theo code point) ===");
        System.out.println("Quy tắc công bố:");
        System.out.println("  - Bỏ khoảng trắng đầu/cuối bằng strip(), tách token theo \\p{javaWhitespace}+.");
        System.out.println("  - Dấu câu không bị tách khỏi token; độ dài đo bằng Unicode codePointCount.");
        System.out.println("  - Hòa độ dài thì chọn token xuất hiện đầu tiên; rỗng/toàn khoảng trắng cho 0 từ & \"\".\n");

        // 1. Ví dụ chuẩn theo yêu cầu
        verify("Ví dụ chuẩn ('java java code')", "java java code", 3, "java");
        verify("Khoảng trắng đầu/cuối", "   java   java   code   ", 3, "java");

        // 2. Chuỗi rỗng và toàn khoảng trắng
        verify("Chuỗi rỗng", "", 0, "");
        verify("Chỉ khoảng trắng (gồm tab, xuống dòng, EM SPACE)", " \t\r\n\u2003 ", 0, "");

        // 3. Nhiều dòng
        verify("Văn bản nhiều dòng", "  Dòng một\n\tDòng hai\r\n   Lập trình  \n ", 6, "trình");

        // 4. Một từ
        verify("Một từ đơn", "Java", 1, "Java");
        verify("Một từ có khoảng trắng bao quanh", "  \n\tSingleton\u2003  ", 1, "Singleton");

        // 5. Unicode (tiếng Việt có dấu, khoảng trắng Unicode, surrogate pair)
        verify("Unicode tiếng Việt + EM SPACE", "\u2003Học   Java   tiếng Việt\u2003", 4, "tiếng");
        verify("Unicode surrogate pair (2 emoji = 2 cp < 4 cp)", "😀🎉 abcd", 2, "abcd");
        verify("Hòa độ dài theo code point (3 cp vs 3 cp)", "A😀B xyz", 2, "A😀B");

        // 6. Dấu câu theo quy tắc công bố (giữ dấu câu dính liền trong token)
        verify("Dấu câu dính token (hòa 5 cp)", "Java, code!", 2, "Java,");
        verify("Dấu câu tách riêng và dính từ", "xin chào, thế-giới!", 3, "thế-giới!");
        verify("Token toàn dấu câu", "Hi! ...", 2, "Hi!");

        // 7. Đầu vào null
        try {
            analyze(null);
            throw new AssertionError("Lẽ ra phải từ chối đầu vào null.");
        } catch (IllegalArgumentException e) {
            System.out.println("[HỢP LỆ] Đầu vào null -> Từ chối: " + e.getMessage());
        }

        System.out.println("\nTất cả ca kiểm thử đều khớp kỳ vọng.");
    }

    /**
     * Phân tích văn bản theo quy tắc công bố của {@link TextAnalyzer}.
     *
     * @param text chuỗi văn bản đầu vào
     * @return kết quả gồm số token, từ dài nhất (đo bằng code point) và danh sách token bất biến
     * @throws IllegalArgumentException nếu {@code text} là {@code null}
     */
    public static AnalysisResult analyze(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Văn bản đầu vào không được null.");
        }

        String stripped = text.strip();
        if (stripped.isEmpty()) {
            return new AnalysisResult(0, "", List.of());
        }

        String[] rawTokens = WHITESPACE_DELIMITER.split(stripped);
        String longestWord = rawTokens[0];
        int maxCodePoints = longestWord.codePointCount(0, longestWord.length());

        for (int i = 1; i < rawTokens.length; i++) {
            String candidate = rawTokens[i];
            int candidateCodePoints = candidate.codePointCount(0, candidate.length());
            // Chỉ cập nhật khi lớn hơn hẳn để bảo đảm hòa độ dài thì lấy từ xuất hiện đầu tiên.
            if (candidateCodePoints > maxCodePoints) {
                longestWord = candidate;
                maxCodePoints = candidateCodePoints;
            }
        }

        return new AnalysisResult(rawTokens.length, longestWord, List.of(rawTokens));
    }

    private static void verify(String label, String input, int expectedCount, String expectedLongest) {
        AnalysisResult result = analyze(input);
        if (result.wordCount() != expectedCount || !expectedLongest.equals(result.longestWord())) {
            throw new AssertionError(String.format(
                    "Sai kết quả ở ca '%s': cần (count=%d, longest='%s'), nhận (count=%d, longest='%s')",
                    label, expectedCount, expectedLongest, result.wordCount(), result.longestWord()));
        }
        System.out.printf("[PASS] %-44s | từ=%d | dài nhất='%s' (%d cp) | tokens=%s%n",
                label,
                result.wordCount(),
                result.longestWord(),
                result.longestWord().codePointCount(0, result.longestWord().length()),
                result.tokens());
    }
}
