package week10.friday;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Queue;

import static org.junit.jupiter.api.Assertions.*;

class QueueExercisesTest {
    private final LocalDate day1 = LocalDate.of(2026, 12, 1);

    @Test
    void borrowingQueueProcessesRequestsInArrivalOrder() {
        Queue<String> queue = QueueExercises.borrowingQueue(List.of());
        queue.offer("A");
        queue.offer("B");
        queue.offer("C");

        assertEquals("A", queue.peek());
        assertEquals(3, queue.size()); // peek không lấy phần tử ra
        assertEquals("A", queue.poll());
        assertEquals("B", queue.poll());
        assertEquals("C", queue.poll());
        assertTrue(queue.isEmpty());
        assertNull(queue.peek());
        assertNull(queue.poll());
    }

    @Test
    void dequeSupportsBothEndsWithoutRemovingOnPeek() {
        Deque<String> deque = QueueExercises.borrowingDeque(List.of("B"));
        deque.offerFirst("A");
        deque.offerLast("C");

        assertEquals("A", deque.peekFirst());
        assertEquals("C", deque.peekLast());
        assertEquals(3, deque.size());
        assertEquals("A", deque.pollFirst());
        assertEquals("C", deque.pollLast());
        assertEquals("B", deque.peekFirst());
        assertEquals("B", deque.peekLast());
        assertEquals("B", deque.pollLast());
        assertNull(deque.peekFirst());
        assertNull(deque.peekLast());
        assertNull(deque.pollFirst());
        assertNull(deque.pollLast());
    }

    @Test
    void priorityQueuePollsDaysOneTwoThreeForInsertionOneThreeTwo() {
        Loan first = new Loan("A", day1);
        Loan third = new Loan("B", day1.plusDays(2));
        Loan second = new Loan("C", day1.plusDays(1));
        Queue<Loan> queue = QueueExercises.loansByDueDate(List.of(first, third, second));

        assertEquals(first, queue.peek());
        assertEquals(3, queue.size());
        assertEquals(first, queue.poll());
        assertEquals(second, queue.poll());
        assertEquals(third, queue.poll());
        assertNull(queue.poll());
        assertNull(queue.peek());
    }

    @Test
    void priorityUsesFullDateAcrossMonthAndYearBoundaries() {
        Loan january = new Loan("A", LocalDate.of(2027, 1, 1));
        Loan december = new Loan("Z", LocalDate.of(2026, 12, 31));
        Queue<Loan> queue = QueueExercises.loansByDueDate(List.of(january, december));

        assertEquals(december, queue.poll());
        assertEquals(january, queue.poll());
    }

    @Test
    void equalDueDatesKeepAllLoansWithoutAssumingTieOrder() {
        Loan a = new Loan("A", day1);
        Loan b = new Loan("B", day1);
        Queue<Loan> queue = QueueExercises.loansByDueDate(List.of(a, b, a));
        List<Loan> polled = new ArrayList<>();
        while (!queue.isEmpty()) {
            polled.add(queue.poll());
        }

        assertEquals(3, polled.size());
        assertEquals(2, Collections.frequency(polled, a));
        assertEquals(1, Collections.frequency(polled, b));
    }

    @Test
    void queuesAreIndependentFromInputListsAndRetainDuplicates() {
        List<String> borrowers = new ArrayList<>(List.of("A", "A"));
        Queue<String> fifo = QueueExercises.borrowingQueue(borrowers);
        Deque<String> deque = QueueExercises.borrowingDeque(borrowers);
        borrowers.clear();
        assertEquals("A", fifo.poll());
        assertEquals("A", fifo.poll());
        assertEquals("A", deque.pollFirst());
        assertEquals("A", deque.pollLast());

        Loan loan = new Loan("A", day1);
        List<Loan> loans = new ArrayList<>(List.of(loan));
        Queue<Loan> priority = QueueExercises.loansByDueDate(loans);
        assertEquals(List.of(loan), loans);
        loans.clear();
        assertEquals(loan, priority.poll());
    }

    @Test
    void emptyInputsProduceEmptyQueues() {
        assertNull(QueueExercises.borrowingQueue(List.of()).poll());
        assertNull(QueueExercises.borrowingDeque(List.of()).pollLast());
        assertNull(QueueExercises.loansByDueDate(List.of()).poll());
    }

    @Test
    void rejectsNullInputsAndLoanFields() {
        assertThrows(NullPointerException.class, () -> QueueExercises.borrowingQueue(null));
        assertThrows(NullPointerException.class, () -> QueueExercises.borrowingDeque(null));
        assertThrows(NullPointerException.class, () -> QueueExercises.loansByDueDate(null));
        assertThrows(NullPointerException.class,
                () -> QueueExercises.borrowingQueue(Collections.singletonList(null)));
        assertThrows(NullPointerException.class,
                () -> QueueExercises.borrowingDeque(Collections.singletonList(null)));
        assertThrows(NullPointerException.class,
                () -> QueueExercises.loansByDueDate(Collections.singletonList(null)));
        assertThrows(NullPointerException.class, () -> new Loan(null, day1));
        assertThrows(NullPointerException.class, () -> new Loan("A", null));
    }
}
