package week10.tuesday;

import java.util.Objects;

/** Hai sách được coi là bằng nhau khi có cùng mã, bất kể tên sách. */
public final class Book {
    private final String code;
    private final String title;

    public Book(String code, String title) {
        this.code = Objects.requireNonNull(code, "Mã sách không được null.");
        this.title = title;
    }

    public String getCode() {
        return code;
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Book other && code.equals(other.code);
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }

    @Override
    public String toString() {
        return "Book{code='" + code + "', title='" + title + "'}";
    }
}
