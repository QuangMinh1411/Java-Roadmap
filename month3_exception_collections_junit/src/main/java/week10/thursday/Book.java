package week10.thursday;

import java.util.Objects;

/** Sách bất biến dùng trong bài sắp xếp; id và title không được null. */
public record Book(String id, String title) {
    public Book {
        Objects.requireNonNull(id, "Id sách không được null.");
        Objects.requireNonNull(title, "Tên sách không được null.");
    }
}
