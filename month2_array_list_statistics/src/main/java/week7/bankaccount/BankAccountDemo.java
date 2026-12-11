package week7.bankaccount;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;

/**
 * Tuần 7 — Bài ôn 4: Kiểm chứng lớp {@link BankAccount} chỉ cho phép thay đổi {@code balance}
 * qua {@link BankAccount#deposit(BigDecimal)} và {@link BankAccount#withdraw(BigDecimal)}.
 * <p>
 * 8 ca kiểm thử chính (bắt đầu từ số dư {@code 200.00}):
 * <ol>
 *     <li>{@code deposit(50.00)} &rarr; thành công, số dư lên {@code 250.00}</li>
 *     <li>{@code deposit(null)} &rarr; từ chối ({@link IllegalArgumentException}), giữ nguyên {@code 250.00}</li>
 *     <li>{@code deposit(-30.00)} &rarr; từ chối ({@link IllegalArgumentException}), giữ nguyên {@code 250.00}</li>
 *     <li>{@code deposit(0.00)} &rarr; từ chối ({@link IllegalArgumentException}), giữ nguyên {@code 250.00}</li>
 *     <li>{@code withdraw(null)} &rarr; từ chối ({@link IllegalArgumentException}), giữ nguyên {@code 250.00}</li>
 *     <li>{@code withdraw(-20.00)} &rarr; từ chối ({@link IllegalArgumentException}), giữ nguyên {@code 250.00}</li>
 *     <li>{@code withdraw(0.00)} &rarr; từ chối ({@link IllegalArgumentException}), giữ nguyên {@code 250.00}</li>
 *     <li>{@code withdraw(250.00)} &rarr; rút vừa đủ toàn bộ số dư, thành công, số dư về {@code 0.00}</li>
 * </ol>
 * <p>
 * Biên dịch và chạy từ thư mục gốc dự án:
 * <pre>
 * mvn -pl month2_array_list_statistics compile
 * java -cp month2_array_list_statistics/target/classes week7.bankaccount.BankAccountDemo
 * </pre>
 */
public class BankAccountDemo {

    private static final class UntrustedBigDecimal extends BigDecimal {
        UntrustedBigDecimal(String val) {
            super(val);
        }
    }

    public static void main(String[] args) throws NoSuchFieldException {
        System.out.println("=== BÀI ÔN 4: KIỂM CHỨNG BankAccount — 8 CA (null, âm, 0, rút vừa đủ) ===\n");

        BankAccount account = new BankAccount("BA-001", "Lê Quang Minh", new BigDecimal("200.00"));
        assertBalance(account, "200.00", "Số dư khởi tạo phải là 200.00");
        System.out.println("Khởi tạo: " + account + "\n");

        System.out.printf("%-4s | %-20s | %-10s | %-10s | %-12s | %s%n",
                "Ca", "Thao tác", "Trước", "Sau", "Kết quả", "Chi tiết");
        System.out.println("-".repeat(116));

        // Ca 1: deposit hợp lệ -> 200.00 lên 250.00
        verifyDepositAccepted(1, account, new BigDecimal("50.00"), "250.00");

        // Ca 2: deposit với amount = null -> từ chối, giữ nguyên 250.00
        verifyDepositRejected(2, account, null, "250.00", IllegalArgumentException.class);

        // Ca 3: deposit với amount âm (-30.00) -> từ chối, giữ nguyên 250.00
        verifyDepositRejected(3, account, new BigDecimal("-30.00"), "250.00", IllegalArgumentException.class);

        // Ca 4: deposit với amount = 0 (0.00) -> từ chối, giữ nguyên 250.00
        verifyDepositRejected(4, account, new BigDecimal("0.00"), "250.00", IllegalArgumentException.class);

        // Ca 5: withdraw với amount = null -> từ chối, giữ nguyên 250.00
        verifyWithdrawRejected(5, account, null, "250.00", IllegalArgumentException.class);

        // Ca 6: withdraw với amount âm (-20.00) -> từ chối, giữ nguyên 250.00
        verifyWithdrawRejected(6, account, new BigDecimal("-20.00"), "250.00", IllegalArgumentException.class);

        // Ca 7: withdraw với amount = 0 (0.00) -> từ chối, giữ nguyên 250.00
        verifyWithdrawRejected(7, account, new BigDecimal("0.00"), "250.00", IllegalArgumentException.class);

        // Ca 8: rút vừa đủ toàn bộ số dư (250.00) -> thành công, số dư về 0.00
        verifyWithdrawAccepted(8, account, new BigDecimal("250.00"), "0.00");

        verifyEncapsulationAndAdditionalGuards(account);

        System.out.println("\n[PASS] Hoàn tất 8 ca kiểm thử chính và xác minh tính đóng gói của BankAccount.");
    }

    private static void verifyDepositAccepted(int caseNo, BankAccount account, BigDecimal amount, String expectedAfter) {
        BigDecimal before = account.getBalance();
        account.deposit(amount);
        assertBalance(account, expectedAfter, "Ca " + caseNo + " sai số dư sau deposit");
        System.out.printf("%-4d | %-20s | %-10s | %-10s | %-12s | %s%n",
                caseNo, "deposit(" + formatAmount(amount) + ")",
                before.toPlainString(), account.getBalance().toPlainString(),
                "THÀNH CÔNG", "Nạp hợp lệ: " + before.toPlainString() + " -> " + expectedAfter);
    }

    private static void verifyWithdrawAccepted(int caseNo, BankAccount account, BigDecimal amount, String expectedAfter) {
        BigDecimal before = account.getBalance();
        account.withdraw(amount);
        assertBalance(account, expectedAfter, "Ca " + caseNo + " sai số dư sau withdraw");
        System.out.printf("%-4d | %-20s | %-10s | %-10s | %-12s | %s%n",
                caseNo, "withdraw(" + formatAmount(amount) + ")",
                before.toPlainString(), account.getBalance().toPlainString(),
                "THÀNH CÔNG", "Rút vừa đủ toàn bộ số dư: " + before.toPlainString() + " -> " + expectedAfter);
    }

    private static void verifyDepositRejected(int caseNo, BankAccount account, BigDecimal amount,
                                              String expectedUnchanged,
                                              Class<? extends RuntimeException> expectedException) {
        verifyRejected(caseNo, "deposit(" + formatAmount(amount) + ")",
                () -> account.deposit(amount), account, expectedUnchanged, expectedException);
    }

    private static void verifyWithdrawRejected(int caseNo, BankAccount account, BigDecimal amount,
                                               String expectedUnchanged,
                                               Class<? extends RuntimeException> expectedException) {
        verifyRejected(caseNo, "withdraw(" + formatAmount(amount) + ")",
                () -> account.withdraw(amount), account, expectedUnchanged, expectedException);
    }

    private static void verifyRejected(int caseNo, String opLabel, Runnable action, BankAccount account,
                                       String expectedUnchanged,
                                       Class<? extends RuntimeException> expectedException) {
        BigDecimal before = account.getBalance();
        try {
            action.run();
            throw new AssertionError("Ca " + caseNo + " đáng lẽ phải từ chối " + opLabel);
        } catch (RuntimeException ex) {
            if (!expectedException.isInstance(ex)) {
                throw new AssertionError("Ca " + caseNo + " sai ngoại lệ: kỳ vọng "
                        + expectedException.getSimpleName() + ", thực tế " + ex.getClass().getSimpleName());
            }
            assertBalance(account, expectedUnchanged, "Ca " + caseNo + " số dư bị thay đổi dù bị từ chối!");
            System.out.printf("%-4d | %-20s | %-10s | %-10s | %-12s | %s: %s%n",
                    caseNo, opLabel, before.toPlainString(), account.getBalance().toPlainString(),
                    "TỪ CHỐI", ex.getClass().getSimpleName(), ex.getMessage());
        }
    }

    private static void verifyEncapsulationAndAdditionalGuards(BankAccount account) throws NoSuchFieldException {
        System.out.println("\n=== XÁC MINH TÍNH ĐÓNG GÓI & CHỐT BẢO VỆ BỔ SUNG ===");

        // 1. balance phải là private và KHÔNG tồn tại phương thức setBalance
        Field balanceField = BankAccount.class.getDeclaredField("balance");
        if (!Modifier.isPrivate(balanceField.getModifiers())) {
            throw new AssertionError("Trường balance bắt buộc phải là private!");
        }
        for (Method method : BankAccount.class.getDeclaredMethods()) {
            if (method.getName().equals("setBalance")) {
                throw new AssertionError("BankAccount không được có phương thức setBalance!");
            }
        }
        System.out.println("[PASS] Trường 'balance' là private và không tồn tại phương thức setBalance.");

        // 2. Rút vượt quá số dư hiện tại (đang là 0.00) bị từ chối và giữ nguyên 0.00
        expectException(() -> account.withdraw(new BigDecimal("0.01")),
                IllegalStateException.class, "withdraw(0.01) khi balance = 0.00");
        assertBalance(account, "0.00", "Số dư phải giữ nguyên 0.00 sau khi rút vượt số dư");

        // 3. Constructor từ chối initialBalance null và âm; hàm tạo 2 tham số mặc định 0.00
        expectException(() -> new BankAccount("BA-ERR", "Test", null),
                IllegalArgumentException.class, "Constructor initialBalance = null");
        expectException(() -> new BankAccount("BA-ERR", "Test", new BigDecimal("-1.00")),
                IllegalArgumentException.class, "Constructor initialBalance = -1.00");

        BankAccount defaultAcc = new BankAccount("BA-002", "Trần Bình");
        assertBalance(defaultAcc, "0.00", "Hàm tạo 2 tham số phải khởi tạo balance = 0.00");
        System.out.println("[PASS] Hàm tạo 2 tham số ủy quyền this(...) khởi tạo balance = "
                + defaultAcc.getBalance().toPlainString());

        // 4. Defensive copy với lớp con BigDecimal không tin cậy
        BankAccount defensiveAcc = new BankAccount("BA-003", "Phạm Lan", new UntrustedBigDecimal("10.00"));
        if (defensiveAcc.getBalance().getClass() != BigDecimal.class) {
            throw new AssertionError("BankAccount phải defensive-copy BigDecimal không tin cậy!");
        }
        System.out.println("[PASS] Defensive copy chuyển UntrustedBigDecimal -> "
                + defensiveAcc.getBalance().getClass().getName());
    }

    private static void expectException(Runnable action, Class<? extends RuntimeException> expected, String label) {
        try {
            action.run();
            throw new AssertionError("Đáng lẽ phải ném " + expected.getSimpleName() + " ở: " + label);
        } catch (RuntimeException ex) {
            if (!expected.isInstance(ex)) {
                throw new AssertionError("Sai loại ngoại lệ ở " + label + ": " + ex.getClass().getSimpleName());
            }
            System.out.printf("[PASS - TỪ CHỐI] %-38s -> %s: %s%n",
                    label, ex.getClass().getSimpleName(), ex.getMessage());
        }
    }

    private static void assertBalance(BankAccount account, String expected, String message) {
        BigDecimal expectedVal = new BigDecimal(expected);
        if (!expectedVal.equals(account.getBalance())) {
            throw new AssertionError(message + " (kỳ vọng=" + expected + ", thực tế="
                    + account.getBalance().toPlainString() + ")");
        }
    }

    private static String formatAmount(BigDecimal amount) {
        return amount == null ? "null" : amount.toPlainString();
    }
}
