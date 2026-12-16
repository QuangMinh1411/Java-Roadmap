package week8.friday;

import java.util.Objects;

public final class Book {
    private final String isbn;
    private final String title;

    public Book(String isbn, String title) {
        this.isbn = Objects.requireNonNull(isbn, "ISBN không được null.");
        this.title = title;
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Book other && isbn.equals(other.isbn);
    }

    @Override
    public int hashCode() {
        return isbn.hashCode();
    }

    @Override
    public String toString() {
        return "Book{isbn='" + isbn + "', title='" + title + "'}";
    }
}
