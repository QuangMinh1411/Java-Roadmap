package week10.wednesday;

import week10.tuesday.Book;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public final class MapExercises {
    private MapExercises() {
    }

    /** Đếm từ ngăn bởi khoảng trắng; giữ nguyên dấu câu, từ chối đầu vào null. */
    public static Map<String, Integer> countWords(String text) {
        String normalized = Objects.requireNonNull(text, "Văn bản không được null.")
                .strip().toLowerCase(Locale.ROOT);
        Map<String, Integer> counts = new HashMap<>();
        if (normalized.isEmpty()) {
            return counts;
        }

        // Cùng định nghĩa khoảng trắng Character.isWhitespace như strip().
        for (String word : normalized.split("\\p{javaWhitespace}+")) {
            counts.merge(word, 1, Integer::sum);
        }
        return counts;
    }

    /**
     * Lập chỉ mục theo mã chính xác (có phân biệt hoa thường).
     * @throws IllegalArgumentException nếu có mã trùng, kể cả cùng một đối tượng sách
     * @throws NullPointerException nếu danh sách hoặc phần tử là null
     */
    public static Map<String, Book> indexBooks(List<Book> books) {
        Objects.requireNonNull(books, "Danh sách sách không được null.");
        Map<String, Book> index = new HashMap<>();
        for (Book book : books) {
            Objects.requireNonNull(book, "Sách không được null.");
            String code = book.getCode();
            if (index.putIfAbsent(code, book) != null) {
                throw new IllegalArgumentException("Trùng mã sách: " + code);
            }
        }
        return index;
    }

    /** Cộng dồn số lượng theo SKU chính xác; danh sách rỗng trả về map rỗng. */
    public static Map<String, Integer> totalQuantityBySku(List<SkuQuantity> items) {
        Objects.requireNonNull(items, "Danh sách không được null.");
        Map<String, Integer> totals = new HashMap<>();
        for (SkuQuantity item : items) {
            Objects.requireNonNull(item, "Dòng dữ liệu không được null.");
            // SKU mới: lưu lượng đầu tiên; SKU đã có: cộng vào tổng hiện tại.
            totals.merge(item.sku(), item.quantity(), Integer::sum);
        }
        return totals;
    }

    public static void main(String[] args) {
        System.out.println(countWords(" Java java code "));
        System.out.println(countWords(""));

        List<Book> books = List.of(new Book("B1", "Java"), new Book("B2", "Collections"));
        System.out.println(indexBooks(books).get("B1"));
        try {
            indexBooks(List.of(books.getFirst(), new Book("B1", "Java nâng cao")));
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        List<SkuQuantity> items = List.of(
                new SkuQuantity("A", 2),
                new SkuQuantity("B", 1),
                new SkuQuantity("A", 3));
        System.out.println(totalQuantityBySku(items)); // {A=5, B=1}, thứ tự khóa có thể khác
    }
}
