package week10.thursday;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class PersonSortingTest {
    private final Person p1 = new Person("P1", "An", 25);
    private final Person p2 = new Person("P2", "An", 25);
    private final Person p3 = new Person("P3", "Binh", 25);
    private final Person p4 = new Person("P4", "Chi", 20);

    @Test
    void sortsByAgeThenNameThenId() {
        assertEquals(List.of(p4, p1, p2, p3),
                PersonSorting.sortedByAgeThenNameThenId(List.of(p2, p3, p1, p4)));
    }

    @Test
    void nameTakesPriorityOverIdWhenAgesMatch() {
        Person an = new Person("Z9", "An", 25);
        Person binh = new Person("A1", "Binh", 25);

        assertEquals(List.of(an, binh),
                PersonSorting.sortedByAgeThenNameThenId(List.of(binh, an)));
    }

    @Test
    void idBreaksEqualAgeAndNameRegardlessOfInputOrder() {
        assertEquals(p1.age(), p2.age());
        assertEquals(p1.name(), p2.name());
        assertNotEquals(p1.id(), p2.id());
        assertEquals(List.of(p1, p2),
                PersonSorting.sortedByAgeThenNameThenId(List.of(p2, p1)));
        assertEquals(List.of(p1, p2),
                PersonSorting.sortedByAgeThenNameThenId(List.of(p1, p2)));
    }

    @Test
    void repeatedCallsAndShuffledInputsProduceTheSameOrder() {
        List<Person> input = new ArrayList<>(List.of(p2, p3, p1, p4));
        List<Person> expected = List.of(p4, p1, p2, p3);
        Random random = new Random(42);

        for (int i = 0; i < 100; i++) {
            assertEquals(expected, PersonSorting.sortedByAgeThenNameThenId(input));
            Collections.shuffle(input, random);
        }
        assertEquals(expected, PersonSorting.sortedByAgeThenNameThenId(expected));
    }

    @Test
    void leavesSourceUnchangedAndReturnsAnIndependentReadOnlyList() {
        List<Person> source = new ArrayList<>(List.of(p2, p1));

        List<Person> result = PersonSorting.sortedByAgeThenNameThenId(source);

        assertEquals(List.of(p2, p1), source);
        source.clear();
        assertEquals(List.of(p1, p2), result);
        assertThrows(UnsupportedOperationException.class, () -> result.add(p3));
        assertThrows(UnsupportedOperationException.class, () -> result.remove(0));
        assertThrows(UnsupportedOperationException.class, () -> result.set(0, p3));
    }

    @Test
    void handlesEmptySingletonAndDuplicates() {
        assertEquals(List.of(), PersonSorting.sortedByAgeThenNameThenId(List.of()));
        assertEquals(List.of(p1), PersonSorting.sortedByAgeThenNameThenId(List.of(p1)));
        assertEquals(List.of(p1, p1, p2),
                PersonSorting.sortedByAgeThenNameThenId(List.of(p2, p1, p1)));
    }

    @Test
    void rejectsNullIdAndName() {
        assertThrows(NullPointerException.class, () -> new Person(null, "An", 25));
        assertThrows(NullPointerException.class, () -> new Person("P1", null, 25));
    }

    @Test
    void rejectsNullListAndElementsWithoutChangingSource() {
        assertThrows(NullPointerException.class,
                () -> PersonSorting.sortedByAgeThenNameThenId(null));
        assertThrows(NullPointerException.class,
                () -> PersonSorting.sortedByAgeThenNameThenId(Collections.singletonList(null)));
        List<Person> source = new ArrayList<>(Arrays.asList(p2, null, p1));
        assertThrows(NullPointerException.class,
                () -> PersonSorting.sortedByAgeThenNameThenId(source));
        assertEquals(Arrays.asList(p2, null, p1), source);
    }
}
