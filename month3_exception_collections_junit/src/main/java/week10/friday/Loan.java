package week10.friday;

import java.time.LocalDate;
import java.util.Objects;

/** Phiếu mượn bất biến để hạn trả không thay đổi khi đang nằm trong heap. */
public record Loan(String borrower, LocalDate dueDate) {
    public Loan {
        Objects.requireNonNull(borrower, "Người mượn không được null.");
        Objects.requireNonNull(dueDate, "Hạn trả không được null.");
    }
}
