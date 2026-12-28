package week10.wednesday;

import org.junit.jupiter.api.Test;
import week10.tuesday.Book;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class MapExercisesTest {
    @Test
    void sumsQuantitiesForRepeatedSkuWithoutLosingFirstQuantity() {
        List<SkuQuantity> items = List.of(
                new SkuQuantity("A", 2),
                new SkuQuantity("B", 1),
                new SkuQuantity("A", 3));

        assertEquals(Map.of("A", 5, "B", 1), MapExercises.totalQuantityBySku(items));
    }

    @Test
    void sumsEveryOccurrenceIncludingIdenticalLines() {
        SkuQuantity item = new SkuQuantity("A", 2);
        assertEquals(Map.of("A", 6),
                MapExercises.totalQuantityBySku(List.of(item, item, item)));
    }

    @Test
    void emptyQuantityListReturnsEmptyMap() {
        assertEquals(Map.of(), MapExercises.totalQuantityBySku(List.of()));
    }

    @Test
    void rejectsNullQuantityInputs() {
        assertThrows(NullPointerException.class, () -> MapExercises.totalQuantityBySku(null));
        assertThrows(NullPointerException.class,
                () -> MapExercises.totalQuantityBySku(Arrays.asList(new SkuQuantity("A", 2), null)));
        assertThrows(NullPointerException.class, () -> new SkuQuantity(null, 2));
    }

    @Test
    void countsWordsIgnoringCaseAndSurroundingWhitespace() {
        assertEquals(Map.of("java", 2, "code", 1), MapExercises.countWords(" Java java code "));
    }

    @Test
    void emptyOrWhitespaceOnlyTextHasNoWords() {
        assertEquals(Map.of(), MapExercises.countWords(""));
        assertEquals(Map.of(), MapExercises.countWords(" \t\n\u2003 "));
    }

    @Test
    void splitsRepeatedWhitespaceAndKeepsPunctuation() {
        assertEquals(Map.of("java", 2, "code!", 1),
                MapExercises.countWords("\tJava\n\nJAVA\u2003code! "));
    }

    @Test
    void lowercasingDoesNotDependOnDefaultLocale() {
        Locale original = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            assertEquals(Map.of("i", 2), MapExercises.countWords("I i"));
        } finally {
            Locale.setDefault(original);
        }
    }

    @Test
    void indexesOriginalBooksByCodeAndAcceptsEmptyList() {
        Book first = new Book("B1", "Java");
        Book second = new Book("B2", "Java");
        Map<String, Book> index = MapExercises.indexBooks(List.of(first, second));

        assertEquals(2, index.size());
        assertSame(first, index.get("B1"));
        assertSame(second, index.get("B2"));
        assertEquals(Map.of(), MapExercises.indexBooks(List.of()));
    }

    @Test
    void rejectsDuplicateCodesWithDifferentTitles() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> MapExercises.indexBooks(List.of(
                        new Book("B1", "Java"), new Book("B1", "Collections"))));

        assertTrue(error.getMessage().contains("B1"));
    }

    @Test
    void rejectsEvenTheSameBookRepeatedTwice() {
        Book book = new Book("B1", "Java");
        assertThrows(IllegalArgumentException.class,
                () -> MapExercises.indexBooks(List.of(book, book)));
    }

    @Test
    void rejectsNullInputsAndNullBooks() {
        assertThrows(NullPointerException.class, () -> MapExercises.countWords(null));
        assertThrows(NullPointerException.class, () -> MapExercises.indexBooks(null));
        assertThrows(NullPointerException.class,
                () -> MapExercises.indexBooks(Arrays.asList(new Book("B1", "Java"), null)));
    }
}
