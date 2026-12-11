package week7.account;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Thực thể Domain: {@code Account} quản lý tài khoản tiền tệ sử dụng {@link BigDecimal}
 * nhằm tránh sai số dấu phẩy động (Chương 8 Mục 8.5.2) và bảo vệ chặt chẽ các bất biến trạng thái:
 * <ul>
 *     <li>{@code accountNumber} bất biến ({@code final}), chuẩn hóa viết hoa, không null/trắng.</li>
 *     <li>{@code ownerName} không null/trắng.</li>
 *     <li>{@code balance} luôn {@code >= 0.00} với thang đo cố định 2 chữ số thập phân.</li>
 *     <li>{@link #deposit(BigDecimal)} và {@link #withdraw(BigDecimal)} kiểm tra đầy đủ điều kiện
 *         <strong>trước khi</strong> cập nhật trạng thái: mọi số tiền {@code null}, âm, bằng {@code 0}
 *         hoặc rút vượt quá số dư đều bị từ chối và giữ nguyên {@code balance} lẫn lịch sử giao dịch.</li>
 *     <li>Áp dụng <em>defensive copy</em> cho {@link BigDecimal} không phải lớp gốc (Item 50)
 *         và trả về {@link List#copyOf} cho lịch sử giao dịch (bất biến sâu).</li>
 * </ul>
 */
public class Account {
    public static final int MONEY_SCALE = 2;
    public static final BigDecimal ZERO_BALANCE = new BigDecimal("0.00");

    private static int totalAccountsCreated = 0;

    private final String accountNumber;
    private String ownerName;
    private BigDecimal balance;
    private final List<Transaction> transactions = new ArrayList<>();

    /**
     * Hàm tạo nạp chồng với số dư mặc định {@code 0.00}, ủy quyền qua {@code this(...)}.
     */
    public Account(String accountNumber, String ownerName) {
        this(accountNumber, ownerName, ZERO_BALANCE);
    }

    /**
     * Hàm tạo đầy đủ cho tài khoản.
     *
     * @param accountNumber  mã tài khoản (không null/trắng)
     * @param ownerName      tên chủ tài khoản (không null/trắng)
     * @param initialBalance số dư ban đầu ({@code >= 0.00}, tối đa 2 chữ số thập phân có nghĩa)
     * @throws IllegalArgumentException nếu tham số không hợp lệ hoặc {@code initialBalance < 0}
     */
    public Account(String accountNumber, String ownerName, BigDecimal initialBalance) {
        this.accountNumber = requireNonBlank(accountNumber, "accountNumber").toUpperCase(Locale.ROOT);
        this.ownerName = requireNonBlank(ownerName, "ownerName");
        BigDecimal safeBalance = sanitizeNonNegativeAmount(initialBalance, "initialBalance");
        this.balance = safeBalance;
        this.transactions.add(new Transaction(
                TransactionType.OPEN, safeBalance, ZERO_BALANCE, safeBalance, LocalDateTime.now()));
        totalAccountsCreated++;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = requireNonBlank(ownerName, "ownerName");
    }

    /**
     * Trả về số dư hiện tại. Vì {@code balance} luôn là thực thể {@link BigDecimal} gốc (bất biến),
     * việc trả về trực tiếp là an toàn theo Effective Java Item 17.
     */
    public BigDecimal getBalance() {
        return balance;
    }

    /**
     * Trả về bản sao bất biến danh sách giao dịch đã thành công (bảo vệ tính đóng gói — Item 50).
     */
    public List<Transaction> getTransactions() {
        return List.copyOf(transactions);
    }

    public static int getTotalAccountsCreated() {
        return totalAccountsCreated;
    }

    /**
     * Nạp tiền vào tài khoản.
     * Từ chối nếu {@code amount == null} hoặc {@code amount <= 0} — trạng thái không đổi.
     *
     * @param amount số tiền cần nạp ({@code > 0.00})
     * @throws IllegalArgumentException nếu {@code amount} null, {@code <= 0}, hoặc quá 2 chữ số thập phân
     */
    public void deposit(BigDecimal amount) {
        BigDecimal safeAmount = sanitizePositiveAmount(amount, "deposit");
        BigDecimal before = this.balance;
        BigDecimal after = before.add(safeAmount).setScale(MONEY_SCALE, RoundingMode.UNNECESSARY);
        this.balance = after;
        this.transactions.add(new Transaction(
                TransactionType.DEPOSIT, safeAmount, before, after, LocalDateTime.now()));
    }

    /**
     * Rút tiền khỏi tài khoản.
     * Kiểm tra toàn bộ điều kiện trước khi trừ nên nếu thất bại, {@code balance} và lịch sử giữ nguyên.
     *
     * @param amount số tiền cần rút ({@code > 0.00} và {@code <= balance})
     * @throws IllegalArgumentException nếu {@code amount} null, {@code <= 0}, hoặc quá 2 chữ số thập phân
     * @throws IllegalStateException    nếu {@code amount > balance} (rút quá số dư hiện có)
     */
    public void withdraw(BigDecimal amount) {
        BigDecimal safeAmount = sanitizePositiveAmount(amount, "withdraw");
        if (safeAmount.compareTo(this.balance) > 0) {
            throw new IllegalStateException(String.format(Locale.ROOT,
                    "Từ chối rút %s vì vượt quá số dư hiện tại (%s).",
                    safeAmount.toPlainString(), this.balance.toPlainString()));
        }
        BigDecimal before = this.balance;
        BigDecimal after = before.subtract(safeAmount).setScale(MONEY_SCALE, RoundingMode.UNNECESSARY);
        this.balance = after;
        this.transactions.add(new Transaction(
                TransactionType.WITHDRAW, safeAmount, before, after, LocalDateTime.now()));
    }

    static BigDecimal sanitizeNonNegativeAmount(BigDecimal value, String fieldName) {
        BigDecimal safe = defensiveCopyBigDecimal(value, fieldName);
        if (safe.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(String.format(Locale.ROOT,
                    "Số tiền '%s' không được âm, nhận được: %s", fieldName, safe.toPlainString()));
        }
        return normalizeMoneyScale(safe, fieldName);
    }

    private static BigDecimal sanitizePositiveAmount(BigDecimal value, String operation) {
        BigDecimal safe = defensiveCopyBigDecimal(value, operation);
        if (safe.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(String.format(Locale.ROOT,
                    "Số tiền '%s' phải lớn hơn 0, nhận được: %s", operation, safe.toPlainString()));
        }
        return normalizeMoneyScale(safe, operation);
    }

    /**
     * Effective Java Item 17 &amp; Item 50: {@link BigDecimal} không phải lớp {@code final},
     * nên phải sao chép phòng vệ nếu đối số thuộc lớp con không tin cậy.
     */
    private static BigDecimal defensiveCopyBigDecimal(BigDecimal value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException("Số tiền '" + fieldName + "' không được null.");
        }
        return value.getClass() == BigDecimal.class
                ? value
                : new BigDecimal(value.unscaledValue(), value.scale());
    }

    private static BigDecimal normalizeMoneyScale(BigDecimal value, String fieldName) {
        BigDecimal stripped = value.stripTrailingZeros();
        if (stripped.scale() > MONEY_SCALE) {
            throw new IllegalArgumentException(String.format(Locale.ROOT,
                    "Số tiền '%s' chỉ cho phép tối đa %d chữ số thập phân, nhận được: %s",
                    fieldName, MONEY_SCALE, value.toPlainString()));
        }
        return stripped.setScale(MONEY_SCALE, RoundingMode.UNNECESSARY);
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Trường '" + fieldName + "' của Account không được null hoặc chỉ chứa khoảng trắng.");
        }
        return value.strip();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Account other = (Account) o;
        return accountNumber.equals(other.accountNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(accountNumber);
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT, "Account{accountNumber='%s', ownerName='%s', balance=%s}",
                accountNumber, ownerName, balance.toPlainString());
    }
}
