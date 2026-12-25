package week7.bankaccount;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BankAccountTest {
    private final BankAccount account = new BankAccount("BA001", "Minh", new BigDecimal("100.00"));

    @Test
    void rejectsWithdrawalAboveBalanceAndKeepsBalance() {
        BigDecimal balanceBefore = account.getBalance();

        assertThrows(IllegalStateException.class, () -> account.withdraw(new BigDecimal("100.01")));
        assertEquals(balanceBefore, account.getBalance());
    }

    @Test
    void allowsWithdrawalEqualToBalanceAndLeavesZero() {
        BigDecimal balanceBefore = account.getBalance();

        assertDoesNotThrow(() -> account.withdraw(balanceBefore));
        assertEquals(new BigDecimal("0.00"), account.getBalance());
    }
}
