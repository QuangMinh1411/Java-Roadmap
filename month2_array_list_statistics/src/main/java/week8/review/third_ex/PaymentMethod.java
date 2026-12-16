package week8.review.third_ex;

@FunctionalInterface
public interface PaymentMethod {
    /** Nhận số tiền không âm tính bằng đồng và trả về kết quả thanh toán mô phỏng. */
    String pay(long amountDong);
}
