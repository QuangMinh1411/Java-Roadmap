package week6;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Tuần 6: Chuẩn hóa mã sách bằng {@code strip()} + {@code toUpperCase(Locale.ROOT)}
 * rồi kiểm tra định dạng {@code BK-000001} ({@code BK-[0-9]{6}});
 * đồng thời giữ nguyên tên gốc để hiển thị và không tự loại bỏ dấu tiếng Việt khi tìm kiếm.
 *
 * Hợp đồng công bố:
 * 1. Chuẩn hóa & kiểm tra mã sách:
 *    - Cắt khoảng trắng hai đầu theo Unicode ({@link String#strip()}) và viết hoa theo {@link Locale#ROOT}.
 *    - Đối chiếu toàn chuỗi với {@code BK-[0-9]{6}} (tiền tố {@code BK-} + đúng 6 chữ số ASCII {@code 0-9}).
 *    - Ví dụ: {@code "  bk-000001  "} và {@code "\u2003Bk-000001\t"} sau chuẩn hóa thành {@code "BK-000001"} (hợp lệ).
 *    - Mã {@code null} hoặc không khớp mẫu sau chuẩn hóa bị từ chối bằng {@link IllegalArgumentException}.
 * 2. Chính sách tên hiển thị & dấu tiếng Việt:
 *    - Giữ nguyên chuỗi tên gốc ({@code displayName}) để lưu trữ và hiển thị — không đổi chữ hoa/thường
 *      và không tự bỏ dấu tiếng Việt.
 *    - Khi tìm kiếm theo tên, chỉ chuẩn hóa bản tạm ({@code strip().toLowerCase(Locale.ROOT)}) để so khớp
 *      không phân biệt hoa/thường, KHÔNG loại dấu tiếng Việt: {@code "anh"} khớp {@code "Anh hùng xạ điêu"}
 *      nhưng không khớp {@code "Ánh sáng phương Đông"}; {@code "dat"} không khớp {@code "Đất rừng phương Nam"}.
 *    - Tên {@code null} hoặc chỉ gồm khoảng trắng ({@code isBlank()}) bị từ chối bằng {@link IllegalArgumentException}.
 *
 * Chạy từ thư mục gốc dự án:
 * java month2_array_list_statistics/src/main/java/week6/BookCatalogDemo.java
 */
public class BookCatalogDemo {
    public static final String BOOK_CODE_REGEX = "BK-[0-9]{6}";
    private static final Pattern BOOK_CODE_PATTERN = Pattern.compile(BOOK_CODE_REGEX);

    /**
     * Bản ghi sách: lưu mã đã chuẩn hóa ({@code BK-000001}) và giữ nguyên tên gốc cho hiển thị.
     */
    public record BookEntry(String code, String displayName) {
        public BookEntry {
            code = normalizeAndValidateBookCode(code);
            if (displayName == null || displayName.isBlank()) {
                throw new IllegalArgumentException("Tên hiển thị không được null hoặc rỗng.");
            }
        }

        public String formatForDisplay() {
            return code + " | " + displayName;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== CHUẨN HÓA MÃ SÁCH (strip + uppercase -> BK-000001) & GIỮ TÊN GỐC TIẾNG VIỆT ===\n");

        // 1. Kiểm tra chuẩn hóa + xác thực mã sách
        System.out.println("--- 1. Chuẩn hóa & kiểm tra mã sách ---");
        verifyValidCode("BK-000001", "BK-000001", "Đúng chuẩn sẵn");
        verifyValidCode("bk-000001", "BK-000001", "Chuyển chữ thường sang chữ hoa");
        verifyValidCode("  bk-000001  ", "BK-000001", "Bỏ khoảng trắng ASCII hai đầu + viết hoa");
        verifyValidCode("\u2003Bk-000001\t\n", "BK-000001", "Bỏ khoảng trắng Unicode (EM SPACE, tab, newline) + viết hoa");

        verifyInvalidCode("BK-00001", "Thiếu chữ số (5/6)");
        verifyInvalidCode("BK-0000001", "Dư chữ số (7/6)");
        verifyInvalidCode("BK-000001X", "Dư ký tự 'X' ở cuối");
        verifyInvalidCode("BK 000001", "Thiếu dấu '-' (khoảng trắng giữa chuỗi không bị strip)");
        verifyInvalidCode("SV-000001", "Sai tiền tố (phải là BK-)");
        verifyInvalidCode("BK-\uFF10\uFF10\uFF10\uFF10\uFF10\uFF11", "Chữ số fullwidth Unicode, không phải ASCII [0-9]");
        verifyInvalidCode("", "Chuỗi rỗng");
        verifyInvalidCode("   ", "Chỉ gồm khoảng trắng");
        verifyInvalidCode(null, "Đầu vào null");

        // 2. Tạo danh mục sách: mã được chuẩn hóa, tên gốc được giữ nguyên vẹn để hiển thị
        System.out.println("\n--- 2. Danh mục sách (mã đã chuẩn hóa, giữ nguyên tên gốc để hiển thị) ---");
        List<BookEntry> catalog = List.of(
                createEntry("  bk-000001  ", "Lập trình Java căn bản"),
                createEntry("bk-000002", "Ánh sáng phương Đông"),
                createEntry("\tBk-000003\n", "Anh hùng xạ điêu"),
                createEntry("BK-000004", "Đất rừng phương Nam")
        );

        assertEquals("BK-000001", catalog.get(0).code(), "Mã đầu tiên phải là BK-000001");
        assertEquals("Lập trình Java căn bản", catalog.get(0).displayName(), "Phải giữ nguyên tên gốc");
        assertEquals("Ánh sáng phương Đông", catalog.get(1).displayName(), "Phải giữ nguyên dấu tiếng Việt ở tên gốc");

        for (BookEntry entry : catalog) {
            System.out.println("  • " + entry.formatForDisplay());
        }

        // 3. Tra cứu theo mã (chuẩn hóa mã truy vấn trước khi so khớp)
        System.out.println("\n--- 3. Tra cứu theo mã (strip + uppercase) ---");
        BookEntry foundByCode = findByCode(catalog, "  bk-000001 ");
        if (foundByCode == null || !"Lập trình Java căn bản".equals(foundByCode.displayName())) {
            throw new AssertionError("Tra cứu '  bk-000001 ' phải trả về đúng sách với tên gốc.");
        }
        System.out.println("[PASS] Tra mã '  bk-000001 ' -> " + foundByCode.formatForDisplay());

        BookEntry notFoundByCode = findByCode(catalog, "bk-999999");
        if (notFoundByCode != null) {
            throw new AssertionError("Mã hợp lệ 'bk-999999' không có trong danh mục phải trả về null.");
        }
        System.out.println("[PASS] Tra mã 'bk-999999'    -> Không tìm thấy (null)");

        // 4. Tìm kiếm theo tên: không phân biệt hoa/thường nhưng KHÔNG tự loại dấu tiếng Việt
        System.out.println("\n--- 4. Tìm theo tên (giữ dấu tiếng Việt, trả về tên gốc để hiển thị) ---");
        verifyNameSearch(catalog, " anh ", List.of("BK-000003 | Anh hùng xạ điêu"),
                "Không tự loại dấu: 'anh' không khớp 'Ánh sáng phương Đông'");
        verifyNameSearch(catalog, "ÁNH", List.of("BK-000002 | Ánh sáng phương Đông"),
                "Không phân biệt hoa/thường nhưng giữ đúng dấu sắc; hiển thị tên gốc");
        verifyNameSearch(catalog, "dat", List.of(),
                "Không tự loại dấu: 'dat' không khớp 'Đất rừng phương Nam'");
        verifyNameSearch(catalog, "đất", List.of("BK-000004 | Đất rừng phương Nam"),
                "Khớp đúng khi nhập đủ dấu 'đất'; hiển thị nguyên 'Đất rừng phương Nam'");
        verifyNameSearch(catalog, "java", List.of("BK-000001 | Lập trình Java căn bản"),
                "Tìm 'java' trả về tên gốc giữ chữ hoa 'Java' và dấu tiếng Việt");
        verifyNameSearch(catalog, "   ", List.of(
                        "BK-000001 | Lập trình Java căn bản",
                        "BK-000002 | Ánh sáng phương Đông",
                        "BK-000003 | Anh hùng xạ điêu",
                        "BK-000004 | Đất rừng phương Nam"),
                "Từ khóa rỗng sau strip trả toàn bộ danh mục với tên gốc");

        // 5. Từ chối tên null / blank khi tạo bản ghi và từ khóa null khi tìm kiếm
        verifyRejectedEntry("BK-000005", null, "Tên hiển thị null");
        verifyRejectedEntry("BK-000005", "   \t ", "Tên hiển thị chỉ có khoảng trắng");
        try {
            searchByDisplayName(catalog, null);
            throw new AssertionError("Từ khóa null lẽ ra phải bị từ chối.");
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] Từ chối từ khóa null  -> " + e.getMessage());
        }

        System.out.println("\nTất cả ca kiểm thử đều khớp kỳ vọng.");
    }

    /**
     * Chuẩn hóa mã sách bằng {@code strip()} và {@code toUpperCase(Locale.ROOT)}.
     *
     * @throws IllegalArgumentException nếu {@code rawCode} là {@code null}
     */
    public static String normalizeBookCode(String rawCode) {
        if (rawCode == null) {
            throw new IllegalArgumentException("Mã sách không được null.");
        }
        return rawCode.strip().toUpperCase(Locale.ROOT);
    }

    /**
     * Kiểm tra mã sách có hợp lệ theo {@code BK-[0-9]{6}} sau khi {@code strip()} và {@code uppercase} không.
     * Chính sách {@code null}: trả về {@code false}.
     */
    public static boolean isValidNormalizedBookCode(String rawCode) {
        if (rawCode == null) {
            return false;
        }
        String normalized = normalizeBookCode(rawCode);
        return BOOK_CODE_PATTERN.matcher(normalized).matches();
    }

    /**
     * Chuẩn hóa mã sách ({@code strip()} + {@code toUpperCase(Locale.ROOT)}) và kiểm tra khớp {@code BK-[0-9]{6}}.
     *
     * @return mã sách đã chuẩn hóa (ví dụ {@code "BK-000001"})
     * @throws IllegalArgumentException nếu {@code rawCode} là {@code null} hoặc sai định dạng sau chuẩn hóa
     */
    public static String normalizeAndValidateBookCode(String rawCode) {
        String normalized = normalizeBookCode(rawCode);
        if (!BOOK_CODE_PATTERN.matcher(normalized).matches()) {
            throw new IllegalArgumentException(
                    "Mã sách không hợp lệ sau chuẩn hóa: '" + normalized
                            + "' (yêu cầu định dạng " + BOOK_CODE_REGEX + ", ví dụ BK-000001).");
        }
        return normalized;
    }

    /**
     * Tạo bản ghi sách với mã đã chuẩn hóa/kiểm tra và giữ nguyên tên gốc cho hiển thị.
     */
    public static BookEntry createEntry(String rawCode, String originalDisplayName) {
        return new BookEntry(rawCode, originalDisplayName);
    }

    /**
     * Tra cứu sách theo mã (mã truy vấn được chuẩn hóa và kiểm tra trước khi so khớp).
     *
     * @return bản ghi tìm thấy (với tên hiển thị gốc), hoặc {@code null} nếu không có trong danh mục
     * @throws IllegalArgumentException nếu danh mục {@code null} hoặc mã truy vấn không hợp lệ
     */
    public static BookEntry findByCode(List<BookEntry> catalog, String rawCode) {
        if (catalog == null) {
            throw new IllegalArgumentException("Danh mục sách không được null.");
        }
        String targetCode = normalizeAndValidateBookCode(rawCode);
        for (BookEntry entry : catalog) {
            if (entry != null && targetCode.equals(entry.code())) {
                return entry;
            }
        }
        return null;
    }

    /**
     * Tìm sách theo tên hiển thị: chỉ chuẩn hóa bản tạm bằng {@code strip().toLowerCase(Locale.ROOT)},
     * KHÔNG tự loại dấu tiếng Việt và KHÔNG sửa tên gốc của sách.
     *
     * @throws IllegalArgumentException nếu danh mục hoặc từ khóa là {@code null}
     */
    public static List<BookEntry> searchByDisplayName(List<BookEntry> catalog, String keyword) {
        if (catalog == null || keyword == null) {
            throw new IllegalArgumentException("Danh mục sách và từ khóa không được null.");
        }
        String normalizedKeyword = keyword.strip().toLowerCase(Locale.ROOT);
        List<BookEntry> matches = new ArrayList<>();
        for (BookEntry entry : catalog) {
            if (entry == null) {
                throw new IllegalArgumentException("Phần tử trong danh mục sách không được null.");
            }
            // Chỉ tạo bản tạm để đối chiếu; giữ nguyên dấu tiếng Việt và giữ nguyên entry.displayName() gốc.
            String comparisonName = entry.displayName().strip().toLowerCase(Locale.ROOT);
            if (comparisonName.contains(normalizedKeyword)) {
                matches.add(entry);
            }
        }
        return List.copyOf(matches);
    }

    private static void verifyValidCode(String rawInput, String expectedNormalized, String note) {
        if (!isValidNormalizedBookCode(rawInput)) {
            throw new AssertionError("Mã hợp lệ lại bị đánh giá sai: " + formatRaw(rawInput));
        }
        String actual = normalizeAndValidateBookCode(rawInput);
        assertEquals(expectedNormalized, actual, "Sai mã sau chuẩn hóa cho " + formatRaw(rawInput));
        System.out.printf("[PASS] %-24s -> %-10s | %s%n", formatRaw(rawInput), actual, note);
    }

    private static void verifyInvalidCode(String rawInput, String note) {
        if (isValidNormalizedBookCode(rawInput)) {
            throw new AssertionError("Mã không hợp lệ lại được chấp nhận: " + formatRaw(rawInput));
        }
        try {
            String unexpected = normalizeAndValidateBookCode(rawInput);
            throw new AssertionError("Lẽ ra phải từ chối " + formatRaw(rawInput) + ", lại trả về: " + unexpected);
        } catch (IllegalArgumentException e) {
            System.out.printf("[PASS] %-24s -> Từ chối    | %s%n", formatRaw(rawInput), note);
        }
    }

    private static void verifyNameSearch(List<BookEntry> catalog, String keyword,
                                         List<String> expectedFormatted, String note) {
        List<BookEntry> matches = searchByDisplayName(catalog, keyword);
        List<String> actualFormatted = matches.stream().map(BookEntry::formatForDisplay).toList();
        if (!expectedFormatted.equals(actualFormatted)) {
            throw new AssertionError(String.format(
                    "Sai kết quả tìm kiếm '%s': cần %s, nhận %s", keyword, expectedFormatted, actualFormatted));
        }
        System.out.printf("[PASS] Từ khóa %-8s -> %s (%s)%n", "'" + keyword + "'", actualFormatted, note);
    }

    private static void verifyRejectedEntry(String rawCode, String displayName, String note) {
        try {
            createEntry(rawCode, displayName);
            throw new AssertionError("Lẽ ra phải từ chối bản ghi (" + note + ").");
        } catch (IllegalArgumentException e) {
            System.out.printf("[PASS] Từ chối bản ghi (%s) -> %s%n", note, e.getMessage());
        }
    }

    private static void assertEquals(String expected, String actual, String message) {
        if (!expected.equals(actual)) {
            throw new AssertionError(message + " (cần '" + expected + "', nhận '" + actual + "')");
        }
    }

    private static String formatRaw(String input) {
        if (input == null) {
            return "null";
        }
        return "'" + input.replace("\n", "\\n").replace("\t", "\\t").replace("\u2003", "\\u2003") + "'";
    }
}
