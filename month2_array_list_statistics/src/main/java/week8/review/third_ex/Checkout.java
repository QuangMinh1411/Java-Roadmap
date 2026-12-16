package week8.review.third_ex;

import java.util.Objects;

public final class Checkout {
    public String pay(long amountDong, PaymentMethod paymentMethod) {
        if (amountDong < 0) {
            throw new IllegalArgumentException("Số tiền không được âm.");
        }
        return Objects.requireNonNull(paymentMethod, "Cần cung cấp phương thức thanh toán.")
                .pay(amountDong);
    }
}
