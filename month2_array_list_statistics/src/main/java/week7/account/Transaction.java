package week7.account;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Locale;

/**
 * Bản ghi giao dịch bất biến sâu ({@code record}, Chương 8 Mục 8.20 &amp; Effective Java Item 17, Item 50).
 * <p>
 * Mọi tham số {@link BigDecimal} đều được chuẩn hóa và sao chép phòng vệ nếu là lớp con không tin cậy
 * của {@link BigDecimal} (vì {@link BigDecimal} trong JDK không phải {@code final}).
 *
 * @param type          loại giao dịch ({@link TransactionType})
 * @param amount        số tiền giao dịch (không âm, thang 2 chữ số thập phân)
 * @param balanceBefore số dư trước giao dịch
 * @param balanceAfter  số dư sau giao dịch
 * @param timestamp     thời điểm ghi nhận giao dịch
 */
public record Transaction(
        TransactionType type,
        BigDecimal amount,
        BigDecimal balanceBefore,
        BigDecimal balanceAfter,
        LocalDateTime timestamp) {

    public Transaction {
        if (type == null) {
            throw new IllegalArgumentException("Loại giao dịch (type) không được null.");
        }
        if (timestamp == null) {
            throw new IllegalArgumentException("Thời điểm giao dịch (timestamp) không được null.");
        }
        amount = Account.sanitizeNonNegativeAmount(amount, "amount");
        balanceBefore = Account.sanitizeNonNegativeAmount(balanceBefore, "balanceBefore");
        balanceAfter = Account.sanitizeNonNegativeAmount(balanceAfter, "balanceAfter");
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT, "%s(%s): %s -> %s [%s]",
                type, amount.toPlainString(), balanceBefore.toPlainString(),
                balanceAfter.toPlainString(), timestamp.withNano(0));
    }
}
