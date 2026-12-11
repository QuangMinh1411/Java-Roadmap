package week7.bankaccount;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.Objects;

/**
 * Tuần 7 — Bài ôn 4: Thiết kế lớp {@code BankAccount} tuân thủ chặt chẽ tính đóng gói
 * (Chương 8 — {@code Custom Class.md} &amp; {@code Objects.md}):
 * <ul>
 *     <li>Trường {@code balance} được khai báo {@code private} và <strong>không có phương thức
 *         {@code setBalance}</strong>; mọi thay đổi số dư chỉ được phép đi qua
 *         {@link #deposit(BigDecimal)} và {@link #withdraw(BigDecimal)}.</li>
 *     <li>Sử dụng {@link BigDecimal} với thang đo cố định 2 chữ số thập phân để tránh sai số
 *         dấu phẩy động và bảo vệ trước lớp con không tin cậy bằng defensive copy.</li>
 *     <li>Bất biến trạng thái: {@code balance >= 0.00} luôn được duy trì ở cả constructor
 *         lẫn sau mọi thao tác nạp/rút. Khi đầu vào không hợp lệ ({@code null}, âm, bằng {@code 0},
 *         hoặc rút vượt số dư), phương thức ném ngoại lệ trước khi cập nhật nên {@code balance}
 *         giữ nguyên giá trị cũ.</li>
 * </ul>
 */
public class BankAccount {
    public static final int MONEY_SCALE = 2;
    public static final BigDecimal ZERO_BALANCE = new BigDecimal("0.00");

    private final String accountNumber;
    private String ownerName;
    private BigDecimal balance;

    /**
     * Hàm tạo 2 tham số với số dư ban đầu mặc định {@code 0.00},
     * ủy quyền sang hàm tạo 3 tham số qua {@code this(...)}.
     *
     * @param accountNumber mã tài khoản (không {@code null}/trắng)
     * @param ownerName     tên chủ tài khoản (không {@code null}/trắng)
     */
    public BankAccount(String accountNumber, String ownerName) {
        this(accountNumber, ownerName, ZERO_BALANCE);
    }

    /**
     * Hàm tạo đầy đủ 3 tham số — điểm tập trung duy nhất xác thực bất biến khởi tạo.
     *
     * @param accountNumber  mã tài khoản (không {@code null}/trắng)
     * @param ownerName      tên chủ tài khoản (không {@code null}/trắng)
     * @param initialBalance số dư ban đầu ({@code >= 0.00}, tối đa 2 chữ số thập phân có nghĩa)
     * @throws IllegalArgumentException nếu tham số không hợp lệ hoặc {@code initialBalance < 0}
     */
    public BankAccount(String accountNumber, String ownerName, BigDecimal initialBalance) {
        this.accountNumber = requireNonBlank(accountNumber, "accountNumber").toUpperCase(Locale.ROOT);
        this.ownerName = requireNonBlank(ownerName, "ownerName");
        this.balance = sanitizeNonNegativeAmount(initialBalance, "initialBalance");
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
     * Truy xuất số dư hiện tại (chỉ đọc). Không tồn tại {@code setBalance} để đảm bảo
     * số dư chỉ thay đổi qua {@link #deposit(BigDecimal)} và {@link #withdraw(BigDecimal)}.
     */
    public BigDecimal getBalance() {
        return balance;
    }

    /**
     * Nạp tiền vào tài khoản.
     * Từ chối khi {@code amount} là {@code null}, âm, bằng {@code 0} hoặc vượt quá 2 chữ số thập phân;
     * khi bị từ chối, {@code balance} không đổi.
     *
     * @param amount số tiền nạp ({@code > 0.00})
     * @throws IllegalArgumentException nếu {@code amount} không hợp lệ
     */
    public void deposit(BigDecimal amount) {
        BigDecimal safeAmount = sanitizePositiveAmount(amount, "deposit");
        this.balance = this.balance.add(safeAmount).setScale(MONEY_SCALE, RoundingMode.UNNECESSARY);
    }

    /**
     * Rút tiền khỏi tài khoản. Cho phép rút vừa đủ toàn bộ số dư ({@code amount == balance}),
     * khi đó số dư mới về {@code 0.00}.
     * Kiểm tra toàn bộ điều kiện trước khi cập nhật nên nếu thất bại, {@code balance} không đổi.
     *
     * @param amount số tiền rút ({@code > 0.00} và {@code <= balance})
     * @throws IllegalArgumentException nếu {@code amount} là {@code null}, âm, bằng {@code 0},
     *                                  hoặc vượt quá 2 chữ số thập phân
     * @throws IllegalStateException    nếu {@code amount > balance} (rút vượt quá số dư hiện có)
     */
    public void withdraw(BigDecimal amount) {
        BigDecimal safeAmount = sanitizePositiveAmount(amount, "withdraw");
        if (safeAmount.compareTo(this.balance) > 0) {
            throw new IllegalStateException(String.format(Locale.ROOT,
                    "Từ chối rút %s vì vượt quá số dư hiện tại (%s).",
                    safeAmount.toPlainString(), this.balance.toPlainString()));
        }
        this.balance = this.balance.subtract(safeAmount).setScale(MONEY_SCALE, RoundingMode.UNNECESSARY);
    }

    private static BigDecimal sanitizeNonNegativeAmount(BigDecimal value, String fieldName) {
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
                    "Trường '" + fieldName + "' của BankAccount không được null hoặc chỉ chứa khoảng trắng.");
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
        BankAccount other = (BankAccount) o;
        return accountNumber.equals(other.accountNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(accountNumber);
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT, "BankAccount{accountNumber='%s', ownerName='%s', balance=%s}",
                accountNumber, ownerName, balance.toPlainString());
    }
}
