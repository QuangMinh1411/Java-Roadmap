package week10.friday;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UndoHistoryTest {
    @Test
    void addingAThenBAndUndoingLeavesA() {
        UndoHistory history = new UndoHistory();
        history.add("A");
        history.add("B");
        assertEquals(List.of("A", "B"), history.entries());

        assertEquals("Đã hoàn tác thêm B.", history.undo());
        assertEquals(List.of("A"), history.entries());
        assertEquals("Đã hoàn tác thêm A.", history.undo());
        assertEquals(List.of(), history.entries());
        assertEquals("Không có thao tác để hoàn tác.", assertDoesNotThrow(history::undo));
    }

    @Test
    void repeatedUndoOnInitiallyEmptyHistoryReturnsMessageAndAllowsLaterAdd() {
        UndoHistory history = new UndoHistory();

        for (int i = 0; i < 3; i++) {
            assertEquals("Không có thao tác để hoàn tác.", assertDoesNotThrow(history::undo));
            assertEquals(List.of(), history.entries());
        }
        history.add("A");
        assertEquals("Đã hoàn tác thêm A.", history.undo());
        assertTrue(history.entries().isEmpty());
    }

    @Test
    void eachUndoRemovesOnlyOneAdditionIncludingDuplicates() {
        UndoHistory history = new UndoHistory();
        history.add("A");
        history.add("A");

        history.undo();
        assertEquals(List.of("A"), history.entries());
        history.add("C");
        assertEquals("Đã hoàn tác thêm C.", history.undo());
        assertEquals(List.of("A"), history.entries());
    }

    @Test
    void entriesAreAnIndependentReadOnlySnapshot() {
        UndoHistory history = new UndoHistory();
        history.add("A");
        List<String> snapshot = history.entries();

        history.undo();

        assertEquals(List.of("A"), snapshot);
        assertThrows(UnsupportedOperationException.class, () -> snapshot.add("B"));
        assertTrue(history.entries().isEmpty());
    }

    @Test
    void nullAdditionIsRejectedWithoutChangingHistory() {
        UndoHistory history = new UndoHistory();
        history.add("A");

        assertThrows(NullPointerException.class, () -> history.add(null));
        assertEquals(List.of("A"), history.entries());
    }
}
