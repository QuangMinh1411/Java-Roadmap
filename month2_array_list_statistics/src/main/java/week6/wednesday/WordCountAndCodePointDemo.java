package week6.wednesday;

import java.util.Arrays;

/**
 * Bài A (Week 6 - Wednesday):
 * 1. Đếm từ theo quy định: từ là nhóm ký tự ngăn bởi khoảng trắng (không rỗng).
 *    Ví dụ: "Học Java vui" có 3 từ.
 * 2. Phân tích chuỗi "A😀B" theo char (UTF-16 code unit) và Unicode code point:
 *    length() == 4 nhưng codePointCount(0, length()) == 3.
 * 3. Minh họa vì sao không đồng nhất số code point với số ký tự hiển thị (grapheme cluster).
 *
 * Chạy từ thư mục gốc dự án:
 * java month2_array_list_statistics/src/main/java/week6/wednesday/WordCountAndCodePointDemo.java
 */
public class WordCountAndCodePointDemo {
    public static void main(String[] args) {
        System.out.println("=== PHẦN 1: ĐẾM TỪ NGĂN BỞI KHOẢNG TRẮNG ===");
        verifyWordCount("Chuỗi chuẩn", "Học Java vui", 3);
        verifyWordCount("Nhiều khoảng trắng đầu/cuối/giữa", "   Học   Java   vui   ", 3);
        verifyWordCount("Tab, xuống dòng, dấu cách Unicode", "\u2003Học\tJava\nvui\u2003", 3);
        verifyWordCount("Chuỗi có emoji liền khối", "A😀B", 1);
        verifyWordCount("Emoji tách riêng bằng khoảng trắng", "A 😀 B", 3);
        verifyWordCount("Chuỗi rỗng", "", 0);
        verifyWordCount("Chuỗi toàn khoảng trắng", "  \t\n\u2003 ", 0);

        try {
            countWords(null);
            throw new AssertionError("Lẽ ra phải từ chối đầu vào null.");
        } catch (IllegalArgumentException e) {
            System.out.println("Đầu vào null -> Từ chối: " + e.getMessage());
        }

        System.out.println("\n=== PHẦN 2: PHÂN TÍCH 'A😀B' (char vs code point) ===");
        String sample = "A😀B";
        int charLength = sample.length();
        int cpCount = sample.codePointCount(0, charLength);

        System.out.printf("Chuỗi mẫu: \"%s\"%n", sample);
        System.out.printf("length() (số char / UTF-16 code unit) = %d%n", charLength);
        System.out.printf("codePointCount(0, length())           = %d%n", cpCount);

        if (charLength != 4 || cpCount != 3) {
            throw new AssertionError("Kết quả đo 'A😀B' không khớp kỳ vọng length=4, codePointCount=3.");
        }

        printCharTable(sample);
        printCodePointTable(sample);

        System.out.println("\n=== PHẦN 3: KHÔNG ĐỒNG NHẤT CODE POINT VỚI KÝ TỰ HIỂN THỊ ===");
        System.out.println("Ghi chú: 1 code point KHÔNG luôn tương ứng với 1 ký tự hiển thị (grapheme cluster).");
        inspectDisplayCaveat("Chữ 'e' + dấu sắc tổ hợp (e + U+0301)", "e\u0301", 2, 2, "1 ký tự hiển thị (é)");
        inspectDisplayCaveat("Cờ Việt Nam (2 Regional Indicator)", "🇻🇳", 4, 2, "1 biểu tượng hiển thị (🇻🇳)");
        inspectDisplayCaveat("Emoji gia đình nối bằng ZWJ (U+200D)", "👨‍👩‍👧‍👦", 11, 7, "1 biểu tượng hiển thị (👨‍👩‍👧‍👦)");
    }

    /**
     * Tách chuỗi thành các từ ngăn bởi khoảng trắng theo Character.isWhitespace.
     * Chuỗi rỗng hoặc toàn khoảng trắng trả về mảng rỗng.
     *
     * @throws IllegalArgumentException nếu text là null
     */
    public static String[] extractWords(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Văn bản không được null.");
        }
        String stripped = text.strip();
        if (stripped.isEmpty()) {
            return new String[0];
        }
        // \p{javaWhitespace}+ khớp cùng tập khoảng trắng với String.strip() / Character.isWhitespace().
        return stripped.split("\\p{javaWhitespace}+");
    }

    /**
     * Đếm số từ trong chuỗi, với từ là nhóm ký tự không chứa khoảng trắng.
     *
     * @throws IllegalArgumentException nếu text là null
     */
    public static int countWords(String text) {
        return extractWords(text).length;
    }

    private static void verifyWordCount(String label, String input, int expectedCount) {
        String[] words = extractWords(input);
        int actualCount = words.length;
        System.out.printf("%-36s | từ=%d | %s%n", label, actualCount, Arrays.toString(words));
        if (actualCount != expectedCount) {
            throw new AssertionError("Sai số từ ở ca '" + label + "': cần " + expectedCount + ", nhận " + actualCount);
        }
    }

    private static void printCharTable(String text) {
        System.out.println("\n-- Bảng char (UTF-16 code unit) --");
        System.out.printf("%-7s | %-11s | %-8s | %-7s | %s%n",
                "Index", "char", "Hex", "Decimal", "Loại UTF-16");
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            String displayChar = Character.isSurrogate(ch) ? "(surrogate)" : String.valueOf(ch);
            String kind;
            if (Character.isHighSurrogate(ch)) {
                kind = "High Surrogate (U+D800..U+DBFF)";
            } else if (Character.isLowSurrogate(ch)) {
                kind = "Low Surrogate (U+DC00..U+DFFF)";
            } else {
                kind = "BMP char (1 code unit)";
            }
            System.out.printf("%-7d | %-11s | U+%04X   | %-7d | %s%n",
                    i, displayChar, (int) ch, (int) ch, kind);
        }
    }

    private static void printCodePointTable(String text) {
        System.out.println("\n-- Bảng Unicode code point --");
        System.out.printf("%-5s | %-10s | %-9s | %-10s | %-8s | %-6s | %s%n",
                "CP #", "Char range", "charCount", "CodePoint", "Decimal", "Ký tự", "Tên Unicode");
        int cpIndex = 0;
        for (int i = 0; i < text.length(); ) {
            int cp = text.codePointAt(i);
            int charCount = Character.charCount(cp);
            String range = charCount == 1 ? String.valueOf(i) : i + ".." + (i + charCount - 1);
            String hexCp = String.format("U+%04X", cp);
            String symbol = new String(Character.toChars(cp));
            String name = Character.getName(cp);
            System.out.printf("%-5d | %-10s | %-9d | %-10s | %-8d | %-6s | %s%n",
                    cpIndex, range, charCount, hexCp, cp, symbol, name);
            i += charCount;
            cpIndex++;
        }
    }

    private static void inspectDisplayCaveat(String label, String text,
                                             int expectedLength, int expectedCodePoints,
                                             String displayedNote) {
        int len = text.length();
        int cps = text.codePointCount(0, len);
        if (len != expectedLength || cps != expectedCodePoints) {
            throw new AssertionError("Sai số liệu minh họa ở ca: " + label);
        }
        System.out.printf("- %-40s -> length=%2d, codePointCount=%d, nhưng chỉ có %s%n",
                label, len, cps, displayedNote);
    }
}
