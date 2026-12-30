package week10.friday;

import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;

public final class QueueExercises {
    private QueueExercises() {
    }

    /** Tạo hàng đợi FIFO độc lập, có thể thay đổi; từ chối list hoặc phần tử null. */
    public static Queue<String> borrowingQueue(List<String> borrowers) {
        return new ArrayDeque<>(borrowers);
    }

    /** Tạo deque độc lập, có thể thay đổi; từ chối list hoặc phần tử null. */
    public static Deque<String> borrowingDeque(List<String> borrowers) {
        return new ArrayDeque<>(borrowers);
    }

    /**
     * Hạn trả sớm nhất ở đầu hàng đợi. Không cam kết thứ tự khi cùng hạn trả.
     * Trả queue độc lập, có thể thay đổi; từ chối list hoặc phần tử null.
     */
    public static Queue<Loan> loansByDueDate(List<Loan> loans) {
        Queue<Loan> queue = new PriorityQueue<>(Comparator.comparing(Loan::dueDate));
        queue.addAll(loans);
        return queue;
    }

    public static void main(String[] args) {
        Queue<String> queue = borrowingQueue(List.of());
        queue.offer("A");
        queue.offer("B");
        queue.offer("C");
        System.out.print("Queue poll:");
        while (!queue.isEmpty()) {
            System.out.print(" " + queue.poll());
        }
        System.out.println();

        Deque<String> deque = borrowingDeque(List.of("B"));
        deque.offerFirst("A");
        deque.offerLast("C");
        System.out.println("Deque peek: " + deque.peekFirst() + " / " + deque.peekLast());
        System.out.println("Deque poll: " + deque.pollFirst() + " / " + deque.pollLast());
        System.out.println("Deque còn lại: " + deque.pollFirst());

        LocalDate day1 = LocalDate.of(2026, 12, 1);
        Queue<Loan> dueDates = loansByDueDate(List.of(
                new Loan("A", day1),
                new Loan("B", day1.plusDays(2)),
                new Loan("C", day1.plusDays(1))));
        // Iterator/toString của PriorityQueue không cam kết thứ tự ưu tiên.
        System.out.print("PriorityQueue poll:");
        while (!dueDates.isEmpty()) {
            System.out.print(" " + dueDates.poll().dueDate());
        }
        System.out.println();

        UndoHistory history = new UndoHistory();
        history.add("A");
        history.add("B");
        System.out.println("Undo ban đầu: " + history.entries());
        System.out.println(history.undo());
        System.out.println("Undo còn lại: " + history.entries());
        System.out.println(history.undo());
        System.out.println(history.undo());
    }
}
