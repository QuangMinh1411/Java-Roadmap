package week6;

import java.util.ArrayList;
import java.util.List;

/**
 * Tuần 6: Đếm số lần xuất hiện không chồng lấn (non-overlapping) của chuỗi con {@code query}
 * trong {@code text}, kèm chế độ xuất trace con trỏ từng bước.
 *
 * Hợp đồng công bố:
 * 1. Khớp nguyên văn (literal, phân biệt hoa/thường) bằng {@link String#indexOf(String, int)} —
 *    không diễn giải ký tự đặc biệt Regex (ví dụ {@code "."} chỉ khớp dấu chấm).
 * 2. Không chồng lấn (non-overlapping): sau khi khớp tại {@code foundIndex}, con trỏ
 *    {@code fromIndex} nhảy tới {@code foundIndex + query.length()} thay vì {@code foundIndex + 1},
 *    bảo đảm các đoạn khớp {@code [foundIndex, foundIndex + query.length())} hoàn toàn rời nhau.
 *    Ví dụ: {@code "aa"} trong {@code "aaaaa"} khớp tại {@code [0, 2)} và {@code [2, 4)} → {@code 2}.
 * 3. Từ chối đầu vào không hợp lệ bằng {@link IllegalArgumentException}:
 *    - {@code text == null} hoặc {@code query == null}.
 *    - {@code query.isEmpty()} ({@code ""}): tránh vòng lặp vô hạn vì
 *      {@code text.indexOf("", fromIndex) == fromIndex} trong khi bước nhảy {@code query.length() == 0}.
 * 4. Phân biệt {@code isEmpty()} và {@code isBlank()}:
 *    - Chỉ từ chối {@code query} rỗng ({@code ""}); chuỗi khoảng trắng như {@code " "} hay {@code "  "}
 *      có độ dài {@code > 0} nên vẫn là {@code query} hợp lệ.
 *
 * Chạy từ thư mục gốc dự án:
 * java month2_array_list_statistics/src/main/java/week6/NonOverlappingSubstringCounter.java
 */
public class NonOverlappingSubstringCounter {

    /**
     * Ảnh chụp trạng thái con trỏ tại một bước tìm kiếm {@code text.indexOf(query, fromIndex)}.
     *
     * @param step              số thứ tự bước (1-based)
     * @param fromIndex         vị trí con trỏ bắt đầu tìm kiếm ở bước này
     * @param foundIndex        vị trí tìm thấy, hoặc {@code -1} nếu không còn khớp
     * @param matchEndExclusive chỉ số kết thúc (loại trừ) của đoạn khớp, hoặc {@code -1} nếu không khớp
     * @param nextFromIndex     giá trị con trỏ kế tiếp ({@code foundIndex + query.length()}), hoặc {@code -1} khi dừng
     * @param countAfter        tổng số lần khớp tích lũy sau bước này
     */
    public record TraceStep(
            int step,
            int fromIndex,
            int foundIndex,
            int matchEndExclusive,
            int nextFromIndex,
            int countAfter) {
        public boolean matched() {
            return foundIndex != -1;
        }
    }

    /**
     * Kết quả đếm kèm toàn bộ lịch sử di chuyển của con trỏ.
     */
    public record TraceResult(String text, String query, int count, List<TraceStep> steps) {
    }

    public static void main(String[] args) {
        System.out.println("=== ĐẾM CHUỖI CON KHÔNG CHỒNG LẤN & TRACE CON TRỎ ===\n");

        // 1. In trace con trỏ chi tiết cho ca cốt lõi: 'aa' trong 'aaaaa' -> 2
        TraceResult coreTrace = countWithTrace("aaaaa", "aa");
        if (coreTrace.count() != 2) {
            throw new AssertionError("Ca cốt lõi ('aaaaa', 'aa') phải trả về 2, nhận: " + coreTrace.count());
        }
        System.out.println(formatTraceTable(coreTrace));

        // 2. In thêm trace minh họa trường hợp foundIndex > fromIndex và dừng tại fromIndex == text.length()
        TraceResult extraTrace = countWithTrace("abababa", "aba");
        if (extraTrace.count() != 2) {
            throw new AssertionError("Ca ('abababa', 'aba') phải trả về 2, nhận: " + extraTrace.count());
        }
        System.out.println(formatTraceTable(extraTrace));

        // 3. Kiểm thử các ca hợp lệ và ca biên
        System.out.println("=== KIỂM THỬ CÁC CA HỢP LỆ VÀ CA BIÊN ===");
        verify("Ca cốt lõi ('aa' trong 'aaaaa')", "aaaaa", "aa", 2);
        verify("Độ dài chẵn ('aa' trong 'aaaa')", "aaaa", "aa", 2);
        verify("Lẻ ngắn ('aa' trong 'aaa')", "aaa", "aa", 1);
        verify("Không chồng lấn ('aba' trong 'abababa')", "abababa", "aba", 2);
        verify("Khớp chính xác toàn chuỗi", "aa", "aa", 1);
        verify("Query dài hơn text", "a", "aa", 0);
        verify("Text rỗng với query hợp lệ", "", "aa", 0);
        verify("Không xuất hiện", "hello world", "xyz", 0);
        verify("Query 1 ký tự", "aaaaa", "a", 5);
        verify("Phân biệt hoa/thường (không khớp)", "AaAaA", "aa", 0);
        verify("Phân biệt hoa/thường (khớp 1 lần)", "AaAAa", "AA", 1);
        verify("Query khoảng trắng (không rỗng -> hợp lệ)", "a   b", "  ", 1);
        verify("Ký tự đặc biệt Regex khớp nguyên văn", "a.b.c.", ".", 3);
        verify("Unicode surrogate pair ('😀😀' trong 5 emoji)", "😀😀😀😀😀", "😀😀", 2);

        // 4. Kiểm thử các ca bắt buộc bị từ chối
        System.out.println("\n=== KIỂM THỬ CÁC CA TỪ CHỐI (IllegalArgumentException) ===");
        verifyRejected("Query rỗng với text không rỗng", "aaaaa", "");
        verifyRejected("Query rỗng với text rỗng", "", "");
        verifyRejected("Query null", "aaaaa", null);
        verifyRejected("Text null", null, "aa");

        System.out.println("\nTất cả ca kiểm thử đều khớp kỳ vọng.");
    }

    /**
     * Đếm số lần xuất hiện không chồng lấn của {@code query} trong {@code text}.
     *
     * @param text  chuỗi nguồn
     * @param query chuỗi con cần tìm (không được {@code null} hoặc rỗng)
     * @return số lần xuất hiện không chồng lấn ({@code >= 0})
     * @throws IllegalArgumentException nếu {@code text} là {@code null},
     *                                  hoặc {@code query} là {@code null} / rỗng
     */
    public static int countNonOverlapping(String text, String query) {
        validateInputs(text, query);

        int count = 0;
        int fromIndex = 0;
        int queryLength = query.length();

        while (true) {
            int foundIndex = text.indexOf(query, fromIndex);
            if (foundIndex == -1) {
                break;
            }
            count++;
            // Nhảy qua toàn bộ đoạn khớp để không chồng lấn với lần tìm kế tiếp.
            fromIndex = foundIndex + queryLength;
        }
        return count;
    }

    /**
     * Đếm số lần xuất hiện không chồng lấn đồng thời ghi lại trace con trỏ từng bước.
     *
     * @param text  chuỗi nguồn
     * @param query chuỗi con cần tìm (không được {@code null} hoặc rỗng)
     * @return {@link TraceResult} gồm tổng số lần khớp và danh sách bước trace bất biến
     * @throws IllegalArgumentException nếu {@code text} là {@code null},
     *                                  hoặc {@code query} là {@code null} / rỗng
     */
    public static TraceResult countWithTrace(String text, String query) {
        validateInputs(text, query);

        List<TraceStep> steps = new ArrayList<>();
        int count = 0;
        int fromIndex = 0;
        int queryLength = query.length();
        int stepNumber = 0;

        while (true) {
            stepNumber++;
            int foundIndex = text.indexOf(query, fromIndex);
            if (foundIndex == -1) {
                steps.add(new TraceStep(stepNumber, fromIndex, -1, -1, -1, count));
                break;
            }
            count++;
            int matchEndExclusive = foundIndex + queryLength;
            int nextFromIndex = matchEndExclusive;
            steps.add(new TraceStep(stepNumber, fromIndex, foundIndex, matchEndExclusive, nextFromIndex, count));
            fromIndex = nextFromIndex;
        }

        return new TraceResult(text, query, count, List.copyOf(steps));
    }

    /**
     * Định dạng bảng trace con trỏ dễ đọc cho đầu ra console hoặc báo cáo.
     */
    public static String formatTraceTable(TraceResult result) {
        StringBuilder sb = new StringBuilder();
        String text = result.text();
        String query = result.query();

        sb.append(String.format("Trace: text='%s' (len=%d), query='%s' (len=%d) -> count=%d%n",
                text, text.length(), query, query.length(), result.count()));
        sb.append("-----------------------------------------------------------------------------------------------------\n");
        sb.append(String.format("%-6s | %-9s | %-12s | %-10s | %-14s | %-13s | %-5s | %s%n",
                "Bước", "fromIndex", "Phần còn lại", "foundIndex", "Đoạn khớp", "nextFromIndex", "count", "Minh họa"));
        sb.append("-----------------------------------------------------------------------------------------------------\n");

        for (TraceStep step : result.steps()) {
            String remaining = step.fromIndex() <= text.length() ? text.substring(step.fromIndex()) : "";
            String range = step.matched()
                    ? "[" + step.foundIndex() + ", " + step.matchEndExclusive() + ")"
                    : "-";
            String nextPtr = step.matched() ? String.valueOf(step.nextFromIndex()) : "DỪNG";
            String visual = step.matched()
                    ? highlightMatch(text, step.foundIndex(), step.matchEndExclusive())
                    : "Không khớp từ index " + step.fromIndex() + " -> thoát vòng lặp";

            sb.append(String.format("%-6d | %-9d | %-12s | %-10d | %-14s | %-13s | %-5d | %s%n",
                    step.step(),
                    step.fromIndex(),
                    "'" + remaining + "'",
                    step.foundIndex(),
                    range,
                    nextPtr,
                    step.countAfter(),
                    visual));
        }
        sb.append("-----------------------------------------------------------------------------------------------------\n");
        return sb.toString();
    }

    private static void validateInputs(String text, String query) {
        if (text == null) {
            throw new IllegalArgumentException("Chuỗi nguồn (text) không được null.");
        }
        if (query == null) {
            throw new IllegalArgumentException("Chuỗi cần tìm (query) không được null.");
        }
        if (query.isEmpty()) {
            throw new IllegalArgumentException("Chuỗi cần tìm (query) không được rỗng (\"\").");
        }
    }

    private static String highlightMatch(String text, int start, int endExclusive) {
        return text.substring(0, start)
                + "[" + text.substring(start, endExclusive) + "]"
                + text.substring(endExclusive);
    }

    private static void verify(String label, String text, String query, int expected) {
        int actualCount = countNonOverlapping(text, query);
        TraceResult trace = countWithTrace(text, query);
        if (actualCount != expected || trace.count() != expected) {
            throw new AssertionError(String.format(
                    "Sai kết quả ở ca '%s': cần %d, nhận count=%d, trace.count=%d",
                    label, expected, actualCount, trace.count()));
        }
        System.out.printf("[PASS] %-44s | text=%-14s | query=%-8s | kết quả=%d (%d bước)%n",
                label, "'" + text + "'", "'" + query + "'", actualCount, trace.steps().size());
    }

    private static void verifyRejected(String label, String text, String query) {
        try {
            int unexpected = countNonOverlapping(text, query);
            throw new AssertionError(String.format(
                    "Ca '%s' lẽ ra phải bị từ chối nhưng lại trả về %d", label, unexpected));
        } catch (IllegalArgumentException expectedFromCount) {
            try {
                countWithTrace(text, query);
                throw new AssertionError("countWithTrace lẽ ra cũng phải từ chối ca '" + label + "'");
            } catch (IllegalArgumentException expectedFromTrace) {
                System.out.printf("[PASS] %-36s | Từ chối đúng: %s%n",
                        label, expectedFromCount.getMessage());
            }
        }
    }
}
