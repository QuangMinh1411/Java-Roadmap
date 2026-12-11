package week7.account;

/**
 * Kiểu liệt kê ({@code enum}, Chương 8 Mục 8.14) biểu diễn loại giao dịch trên {@link Account}.
 */
public enum TransactionType {
    OPEN("Mở tài khoản"),
    DEPOSIT("Nạp tiền"),
    WITHDRAW("Rút tiền");

    private final String description;

    TransactionType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
