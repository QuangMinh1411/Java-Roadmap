package week10.thursday;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class BookSortingTest {
    private final Book b1 = new Book("B1", "Java");
    private final Book b2 = new Book("B2", "Java");
    private final Book b3 = new Book("B3", "SQL");

    @Test
    void sortsByTitleThenIdForTheGivenExample() {
        assertEquals(List.of(b1, b2, b3),
                BookSorting.sortedByTitleThenId(List.of(b2, b1, b3)));
    }

    @Test
    void titleTakesPriorityOverId() {
        Book java = new Book("Z9", "Java");
        Book sql = new Book("A1", "SQL");

        assertEquals(List.of(java, sql),
                BookSorting.sortedByTitleThenId(List.of(sql, java)));
    }

    @Test
    void repeatedCallsAndShuffledInputsProduceTheSameOrder() {
        List<Book> input = new ArrayList<>(List.of(b2, b1, b3));
        List<Book> expected = List.of(b1, b2, b3);
        Random random = new Random(42);

        for (int i = 0; i < 100; i++) {
            assertEquals(expected, BookSorting.sortedByTitleThenId(input));
            Collections.shuffle(input, random);
        }
        assertEquals(expected, BookSorting.sortedByTitleThenId(expected));
    }

    @Test
    void leavesMutableSourceUnchangedAndReturnsAnIndependentList() {
        List<Book> source = new ArrayList<>(List.of(b2, b1, b3));

        List<Book> result = BookSorting.sortedByTitleThenId(source);

        assertEquals(List.of(b2, b1, b3), source);
        source.clear();
        assertEquals(List.of(b1, b2, b3), result);
    }

    @Test
    void resultDoesNotAllowChanges() {
        List<Book> result = BookSorting.sortedByTitleThenId(List.of(b2, b1, b3));

        assertThrows(UnsupportedOperationException.class, () -> result.add(b1));
        assertThrows(UnsupportedOperationException.class, () -> result.remove(0));
        assertThrows(UnsupportedOperationException.class, () -> result.set(0, b3));
    }

    @Test
    void handlesEmptySingletonAndDuplicateBooks() {
        assertEquals(List.of(), BookSorting.sortedByTitleThenId(List.of()));
        assertEquals(List.of(b1), BookSorting.sortedByTitleThenId(List.of(b1)));
        assertEquals(List.of(b1, b1, b2),
                BookSorting.sortedByTitleThenId(List.of(b2, b1, b1)));
    }

    @Test
    void rejectsNullTitleAndIdAtConstruction() {
        assertThrows(NullPointerException.class, () -> new Book("B1", null));
        assertThrows(NullPointerException.class, () -> new Book(null, "Java"));
    }

    @Test
    void rejectsNullListAndNullElementsEvenForSingleton() {
        assertThrows(NullPointerException.class, () -> BookSorting.sortedByTitleThenId(null));
        assertThrows(NullPointerException.class,
                () -> BookSorting.sortedByTitleThenId(Collections.singletonList(null)));

        List<Book> source = new ArrayList<>(Arrays.asList(b2, null, b1));
        assertThrows(NullPointerException.class, () -> BookSorting.sortedByTitleThenId(source));
        assertEquals(Arrays.asList(b2, null, b1), source);
    }
}
