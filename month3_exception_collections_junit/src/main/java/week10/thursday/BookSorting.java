package week10.thursday;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public final class BookSorting {
    private static final Comparator<Book> BY_TITLE_THEN_ID =
            Comparator.comparing(Book::title).thenComparing(Book::id);

    private BookSorting() {
    }

    /**
     * Trả về bản sao chỉ đọc, sắp title tăng rồi id tăng theo thứ tự tự nhiên
     * của String (phân biệt hoa thường). Giữ phần tử trùng, không sửa list nguồn.
     *
     * @throws NullPointerException nếu danh sách hoặc phần tử là null
     */
    public static List<Book> sortedByTitleThenId(List<Book> books) {
        Objects.requireNonNull(books, "Danh sách sách không được null.");
        List<Book> sorted = new ArrayList<>(books);
        for (Book book : sorted) {
            Objects.requireNonNull(book, "Sách không được null.");
        }
        sorted.sort(BY_TITLE_THEN_ID);
        return List.copyOf(sorted);
    }

    public static void main(String[] args) {
        List<Book> books = List.of(
                new Book("B2", "Java"),
                new Book("B1", "Java"),
                new Book("B3", "SQL"));
        System.out.println(sortedByTitleThenId(books));
    }
}
