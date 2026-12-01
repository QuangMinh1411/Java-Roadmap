package week6.wednesday;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

/**
 * Đảo thứ tự code point của "A😀B" thành "B😀A",
 * đối chiếu với đảo từng char (UTF-16 code unit) và giải thích surrogate pair.
 *
 * Chạy từ thư mục gốc dự án:
 * java month2_array_list_statistics/src/main/java/week6/wednesday/CodePointReversalDemo.java
 */
public class CodePointReversalDemo {
    public static void main(String[] args) {
        String input = "A😀B";

        String reversedByCodePoint = reverseByCodePoints(input);
        String reversedByChar = reverseByChars(input);
        String reversedByStringBuilder = new StringBuilder(input).reverse().toString();

        System.out.println("=== ĐỐI CHIẾU KẾT QUẢ ĐẢO CHUỖI 'A😀B' ===");
        inspectResult("Chuỗi gốc", input);
        inspectResult("1. Đảo theo code point", reversedByCodePoint);
        inspectResult("2. Đảo từng char (charAt)", reversedByChar);
        inspectResult("3. StringBuilder.reverse()", reversedByStringBuilder);

        // Kiểm chứng kết quả mong đợi
        if (!"B😀A".equals(reversedByCodePoint)) {
            throw new AssertionError("Đảo theo code point phải tạo ra \"B😀A\".");
        }
        if ("B😀A".equals(reversedByChar)) {
            throw new AssertionError("Đảo từng char phải làm hỏng surrogate pair.");
        }
        if (reversedByChar.codePointCount(0, reversedByChar.length()) != 4) {
            throw new AssertionError("Khi surrogate bị đảo ngược, 2 char không ghép lại được nên codePointCount == 4.");
        }
        if (!"B😀A".equals(reversedByStringBuilder)) {
            throw new AssertionError("StringBuilder.reverse() trong Java tự bảo toàn surrogate pair.");
        }

        // Kiểm tra cả trường hợp 2 emoji bổ sung liền nhau và chuỗi rỗng
        if (!"🎉😀".equals(reverseByCodePoints("😀🎉"))) {
            throw new AssertionError("Sai khi đảo chuỗi chỉ gồm supplementary code points.");
        }
        if (!"".equals(reverseByCodePoints(""))) {
            throw new AssertionError("Sai với chuỗi rỗng.");
        }

        System.out.println("\n=== GIẢI THÍCH TOÁN HỌC SURROGATE PAIR CHO '😀' (U+1F600) ===");
        explainSurrogatePair(0x1F600);

        System.out.println("\n=== HẬU QUẢ KHI MÃ HÓA UTF-8 ===");
        HexFormat hex = HexFormat.ofDelimiter(" ").withUpperCase();
        System.out.println("UTF-8 của đảo theo code point ('B😀A'): "
                + hex.formatHex(reversedByCodePoint.getBytes(StandardCharsets.UTF_8)));
        System.out.println("UTF-8 của đảo từng char (surrogate lỗi bị encoder thay bằng 0x3F = '?'): "
                + hex.formatHex(reversedByChar.getBytes(StandardCharsets.UTF_8)));
    }

    /**
     * Đảo ngược chuỗi theo từng Unicode code point (bảo toàn surrogate pair).
     *
     * @throws IllegalArgumentException nếu text là null
     */
    public static String reverseByCodePoints(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Văn bản không được null.");
        }
        StringBuilder result = new StringBuilder(text.length());
        for (int i = text.length(); i > 0; ) {
            int cp = text.codePointBefore(i);
            result.appendCodePoint(cp);
            i -= Character.charCount(cp);
        }
        return result.toString();
    }

    /**
     * Đảo ngược chuỗi theo từng char (UTF-16 code unit) — cách làm ngây thơ sẽ phá vỡ surrogate pair.
     *
     * @throws IllegalArgumentException nếu text là null
     */
    public static String reverseByChars(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Văn bản không được null.");
        }
        StringBuilder result = new StringBuilder(text.length());
        for (int i = text.length() - 1; i >= 0; i--) {
            result.append(text.charAt(i));
        }
        return result.toString();
    }

    private static void inspectResult(String label, String text) {
        StringBuilder units = new StringBuilder("[");
        for (int i = 0; i < text.length(); i++) {
            if (i > 0) {
                units.append(", ");
            }
            char ch = text.charAt(i);
            String tag = Character.isHighSurrogate(ch) ? "High"
                    : Character.isLowSurrogate(ch) ? "Low"
                    : String.valueOf(ch);
            units.append(String.format("U+%04X(%s)", (int) ch, tag));
        }
        units.append(']');

        int cpCount = text.codePointCount(0, text.length());
        System.out.printf("%-28s | chuỗi=\"%s\" | length=%d | codePointCount=%d | chars=%s%n",
                label, text, text.length(), cpCount, units);
    }

    private static void explainSurrogatePair(int codePoint) {
        int offset = codePoint - 0x10000;
        int highSurrogate = 0xD800 + (offset >>> 10);
        int lowSurrogate = 0xDC00 + (offset & 0x3FF);
        char[] pair = Character.toChars(codePoint);

        System.out.printf("Code point gốc : U+%04X (%s)%n", codePoint, Character.getName(codePoint));
        System.out.printf("Bù trừ 0x10000 : 0x%05X (20 bit: 10 bit cao = 0x%03X, 10 bit thấp = 0x%03X)%n",
                offset, offset >>> 10, offset & 0x3FF);
        System.out.printf("High Surrogate : 0xD800 + 0x%03X = U+%04X (API Character.highSurrogate = U+%04X)%n",
                offset >>> 10, highSurrogate, (int) pair[0]);
        System.out.printf("Low Surrogate  : 0xDC00 + 0x%03X = U+%04X (API Character.lowSurrogate  = U+%04X)%n",
                offset & 0x3FF, lowSurrogate, (int) pair[1]);
        System.out.println("Hợp lệ khi High đứng trước Low (\\uD83D\\uDE00); đảo thành \\uDE00\\uD83D sẽ thành 2 surrogate lỗi.");
    }
}
