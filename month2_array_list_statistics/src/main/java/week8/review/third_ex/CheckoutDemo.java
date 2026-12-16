package week8.review.third_ex;

public final class CheckoutDemo {
    private static final long TOTAL_DONG = 150_000;

    public static void main(String[] args) {
        Checkout checkout = new Checkout();
        verifyPayment(checkout, new Cash(), "Cash: 150000 VND");
        verifyPayment(checkout, new Card(), "Card: 150000 VND");

        PaymentMethod qr = amountDong -> "QR: " + amountDong + " VND";
        verifyPayment(checkout, qr, "QR: 150000 VND");

        System.out.println("Đạt 3/3 ca thanh toán mô phỏng của Bài ôn 3.");
    }

    private static void verifyPayment(Checkout checkout, PaymentMethod method, String expected) {
        String actual = checkout.pay(TOTAL_DONG, method);
        if (!expected.equals(actual)) {
            throw new AssertionError("Kỳ vọng " + expected + ", nhận được " + actual);
        }
        System.out.println(actual);
    }

    static final class Cash implements PaymentMethod {
        @Override
        public String pay(long amountDong) {
            return "Cash: " + amountDong + " VND";
        }
    }

    static final class Card implements PaymentMethod {
        @Override
        public String pay(long amountDong) {
            return "Card: " + amountDong + " VND";
        }
    }
}
