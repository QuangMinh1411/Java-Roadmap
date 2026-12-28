package week10.tuesday;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class BookTest {
    @Test
    void sameCodeWithDifferentTitlesHasEqualHashCodes() {
        Book first = new Book("B1", "Java cơ bản");
        Book second = new Book("B1", "Java nâng cao");

        assertNotSame(first, second);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void hashSetKeepsOneBookForTheSameCode() {
        Set<Book> books = new HashSet<>();

        assertTrue(books.add(new Book("B1", "Java cơ bản")));
        assertFalse(books.add(new Book("B1", "Java nâng cao")));
        assertEquals(1, books.size());
    }

    @Test
    void containsFindsAnotherObjectWithTheSameCode() {
        Set<Book> books = new HashSet<>();
        books.add(new Book("B1", "Java cơ bản"));

        assertTrue(books.contains(new Book("B1", "Tên khác")));
        assertFalse(books.contains(new Book("B2", "Java cơ bản")));
    }

    @Test
    void differentCodesAreDistinctEvenWithTheSameTitle() {
        Book first = new Book("B1", "Java");
        Book second = new Book("B2", "Java");
        Set<Book> books = new HashSet<>();

        assertNotEquals(first, second);
        books.add(first);
        books.add(second);
        assertEquals(2, books.size());
    }
}
