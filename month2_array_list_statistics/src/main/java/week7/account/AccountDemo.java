package week7.account;

import java.math.BigDecimal;
import java.util.List;

/**
 * Tuần 7 — Bài ôn 2: Kiểm chứng lớp {@link Account} dùng {@link BigDecimal} qua 10 ca đầy đủ
 * kèm kiểm tra bất biến, bảo toàn trạng thái khi bị từ chối và bản sao phòng vệ.
 * <p>
 * Chuỗi trọng tâm:
 * <ul>
 *     <li>Khởi tạo {@code balance = 100.00}</li>
 *     <li>{@code deposit(50.00)} &rarr; {@code 150.00}</li>
 *     <li>{@code withdraw(40.00)} &rarr; {@code 110.00}</li>
 *     <li>{@code withdraw(110.00)} &rarr; {@code 0.00}</li>
 *     <li>Mọi thao tác tiền âm, bằng {@code 0}, hoặc rút quá số dư đều bị từ chối và trạng thái không đổi.</li>
 * </ul>
 * <p>
 * Cách biên dịch và chạy từ thư mục gốc dự án:
 * <pre>
 * mvn -pl month2_array_list_statistics compile
 * java -cp month2_array_list_statistics/target/classes week7.account.AccountDemo
 * </pre>
 */
public class AccountDemo {

    /**
     * Lớp con {@link BigDecimal} giả lập đối tượng không tin cậy để kiểm chứng defensive copy (Item 50).
     */
    private static final class UntrustedBigDecimal extends BigDecimal {
        UntrustedBigDecimal(String val) {
            super(val);
        }
    }

    public static void main(String[] args) {
        System.out.println("=== BÀI ÔN 2: KIỂM CHỨNG Account (BigDecimal) — 10 CA TRẠNG THÁI TRƯỚC / SAU ===\n");
        System.out.printf("%-4s | %-20s | %-10s | %-10s | %-12s | %s%n",
                "Ca", "Thao tác", "Trước", "Sau", "Kết quả", "Chi tiết");
        System.out.println("-".repeat(118));

        // Ca 1: Khởi tạo tài khoản với balance ban đầu = 100.00
        Account account = new Account("ACC-001", "Nguyễn Minh An", new BigDecimal("100.00"));
        assertBalance(account, "100.00", "Ca 1: balance ban đầu phải là 100.00");
        assertTransactionCount(account, 1, "Ca 1: phải có 1 giao dịch OPEN");
        System.out.printf("%-4d | %-20s | %-10s | %-10s | %-12s | %s%n",
                1, "new Account(100.00)", "-", account.getBalance().toPlainString(),
                "THÀNH CÔNG", "Khởi tạo tài khoản " + account.getAccountNumber() + " với số dư 100.00");

        // Ca 2: deposit(50.00) -> 150.00
        verifyDepositAccepted(2, account, new BigDecimal("50.00"), "150.00");

        // Ca 3: deposit(0.00) -> từ chối, giữ nguyên 150.00
        verifyDepositRejected(3, account, new BigDecimal("0.00"), "150.00", IllegalArgumentException.class);

        // Ca 4: deposit(-25.00) -> từ chối, giữ nguyên 150.00
        verifyDepositRejected(4, account, new BigDecimal("-25.00"), "150.00", IllegalArgumentException.class);

        // Ca 5: withdraw(40.00) -> 110.00
        verifyWithdrawAccepted(5, account, new BigDecimal("40.00"), "110.00");

        // Ca 6: withdraw(0.00) -> từ chối, giữ nguyên 110.00
        verifyWithdrawRejected(6, account, new BigDecimal("0.00"), "110.00", IllegalArgumentException.class);

        // Ca 7: withdraw(-15.00) -> từ chối, giữ nguyên 110.00
        verifyWithdrawRejected(7, account, new BigDecimal("-15.00"), "110.00", IllegalArgumentException.class);

        // Ca 8: withdraw(110.01) -> rút quá số dư, từ chối, giữ nguyên 110.00
        verifyWithdrawRejected(8, account, new BigDecimal("110.01"), "110.00", IllegalStateException.class);

        // Ca 9: withdraw(110.00) -> rút đúng toàn bộ số dư -> 0.00
        verifyWithdrawAccepted(9, account, new BigDecimal("110.00"), "0.00");

        // Ca 10: withdraw(1.00) khi số dư = 0.00 -> rút quá số dư, từ chối, giữ nguyên 0.00
        verifyWithdrawRejected(10, account, new BigDecimal("1.00"), "0.00", IllegalStateException.class);

        // Kiểm chứng bổ sung: constructor âm/null, deposit/withdraw null, defensive copy & immutability
        verifyAdditionalGuards(account);

        System.out.println("\n--- Lịch sử giao dịch hợp lệ đã ghi nhận (" + account.getTransactions().size() + ") ---");
        for (Transaction tx : account.getTransactions()) {
            System.out.println("  * " + tx);
        }

        System.out.println("\n[PASS] Hoàn tất kiểm chứng cả 10 ca và các chốt bảo vệ bất biến của Account.");
    }

    private static void verifyDepositAccepted(int caseNo, Account account, BigDecimal amount, String expectedAfter) {
        BigDecimal before = account.getBalance();
        int txBefore = account.getTransactions().size();

        account.deposit(amount);

        assertBalance(account, expectedAfter, "Ca " + caseNo + " sai số dư sau deposit");
        assertTransactionCount(account, txBefore + 1, "Ca " + caseNo + " phải thêm 1 giao dịch DEPOSIT");
        System.out.printf("%-4d | %-20s | %-10s | %-10s | %-12s | %s%n",
                caseNo, "deposit(" + amount.toPlainString() + ")",
                before.toPlainString(), account.getBalance().toPlainString(),
                "THÀNH CÔNG", "Tăng số dư từ " + before.toPlainString() + " lên " + expectedAfter);
    }

    private static void verifyWithdrawAccepted(int caseNo, Account account, BigDecimal amount, String expectedAfter) {
        BigDecimal before = account.getBalance();
        int txBefore = account.getTransactions().size();

        account.withdraw(amount);

        assertBalance(account, expectedAfter, "Ca " + caseNo + " sai số dư sau withdraw");
        assertTransactionCount(account, txBefore + 1, "Ca " + caseNo + " phải thêm 1 giao dịch WITHDRAW");
        System.out.printf("%-4d | %-20s | %-10s | %-10s | %-12s | %s%n",
                caseNo, "withdraw(" + amount.toPlainString() + ")",
                before.toPlainString(), account.getBalance().toPlainString(),
                "THÀNH CÔNG", "Giảm số dư từ " + before.toPlainString() + " xuống " + expectedAfter);
    }

    private static void verifyDepositRejected(int caseNo, Account account, BigDecimal amount,
                                              String expectedUnchanged,
                                              Class<? extends RuntimeException> expectedException) {
        verifyRejected(caseNo, "deposit(" + amount.toPlainString() + ")",
                () -> account.deposit(amount), account, expectedUnchanged, expectedException);
    }

    private static void verifyWithdrawRejected(int caseNo, Account account, BigDecimal amount,
                                               String expectedUnchanged,
                                               Class<? extends RuntimeException> expectedException) {
        verifyRejected(caseNo, "withdraw(" + amount.toPlainString() + ")",
                () -> account.withdraw(amount), account, expectedUnchanged, expectedException);
    }

    private static void verifyRejected(int caseNo, String opLabel, Runnable action, Account account,
                                       String expectedUnchanged,
                                       Class<? extends RuntimeException> expectedException) {
        BigDecimal before = account.getBalance();
        int txBefore = account.getTransactions().size();
        try {
            action.run();
            throw new AssertionError("Ca " + caseNo + " đáng lẽ phải từ chối " + opLabel);
        } catch (RuntimeException ex) {
            if (!expectedException.isInstance(ex)) {
                throw new AssertionError("Ca " + caseNo + " sai ngoại lệ: kỳ vọng "
                        + expectedException.getSimpleName() + ", thực tế " + ex.getClass().getSimpleName());
            }
            assertBalance(account, expectedUnchanged, "Ca " + caseNo + " số dư bị đổi dù bị từ chối!");
            assertTransactionCount(account, txBefore, "Ca " + caseNo + " lịch sử giao dịch bị đổi dù bị từ chối!");
            System.out.printf("%-4d | %-20s | %-10s | %-10s | %-12s | %s: %s%n",
                    caseNo, opLabel, before.toPlainString(), account.getBalance().toPlainString(),
                    "TỪ CHỐI", ex.getClass().getSimpleName(), ex.getMessage());
        }
    }

    private static void verifyAdditionalGuards(Account account) {
        System.out.println("\n=== KIỂM CHỨNG BỔ SUNG (CONSTRUCTOR, NULL, DEFENSIVE COPY & IMMUTABILITY) ===");

        // 1. Constructor từ chối số dư âm và null
        expectException(() -> new Account("ACC-ERR", "Test", new BigDecimal("-0.01")),
                IllegalArgumentException.class, "Constructor số dư ban đầu âm (-0.01)");
        expectException(() -> new Account("ACC-ERR", "Test", null),
                IllegalArgumentException.class, "Constructor số dư ban đầu null");

        // 2. deposit(null) và withdraw(null) bị từ chối, trạng thái không đổi
        int txCount = account.getTransactions().size();
        expectException(() -> account.deposit(null), IllegalArgumentException.class, "deposit(null)");
        expectException(() -> account.withdraw(null), IllegalArgumentException.class, "withdraw(null)");
        assertBalance(account, "0.00", "Số dư phải giữ nguyên 0.00 sau deposit/withdraw(null)");
        assertTransactionCount(account, txCount, "Lịch sử không đổi sau deposit/withdraw(null)");

        // 3. Defensive copy cho lớp con BigDecimal không tin cậy (Item 50)
        Account defensiveAcc = new Account("ACC-002", "Trần Bình", new UntrustedBigDecimal("20.00"));
        if (defensiveAcc.getBalance().getClass() != BigDecimal.class) {
            throw new AssertionError("Account phải defensive-copy thành đúng lớp BigDecimal gốc!");
        }
        System.out.println("[PASS] Defensive copy chuyển UntrustedBigDecimal -> " + defensiveAcc.getBalance().getClass().getName());

        // 4. Danh sách giao dịch trả ra phải bất biến (List.copyOf)
        List<Transaction> history = account.getTransactions();
        expectException(history::clear, UnsupportedOperationException.class, "Thử xóa List từ getTransactions()");
        System.out.println("[PASS] Tổng số tài khoản hợp lệ đã khởi tạo (static): " + Account.getTotalAccountsCreated());
    }

    private static void expectException(Runnable action, Class<? extends RuntimeException> expected, String label) {
        try {
            action.run();
            throw new AssertionError("Đáng lẽ phải ném " + expected.getSimpleName() + " ở: " + label);
        } catch (RuntimeException ex) {
            if (!expected.isInstance(ex)) {
                throw new AssertionError("Sai loại ngoại lệ ở " + label + ": " + ex.getClass().getSimpleName());
            }
            System.out.printf("[PASS - TỪ CHỐI] %-42s -> %s%n", label, ex.getClass().getSimpleName());
        }
    }

    private static void assertBalance(Account account, String expected, String message) {
        BigDecimal expectedVal = new BigDecimal(expected);
        if (!expectedVal.equals(account.getBalance())) {
            throw new AssertionError(message + " (kỳ vọng=" + expected + ", thực tế="
                    + account.getBalance().toPlainString() + ")");
        }
    }

    private static void assertTransactionCount(Account account, int expected, String message) {
        if (account.getTransactions().size() != expected) {
            throw new AssertionError(message + " (kỳ vọng=" + expected + ", thực tế="
                    + account.getTransactions().size() + ")");
        }
    }
}
