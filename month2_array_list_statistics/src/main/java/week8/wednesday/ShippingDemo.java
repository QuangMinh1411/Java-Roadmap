package week8.wednesday;

import java.util.Objects;

public class ShippingDemo {
    private static final long STANDARD_FEE_DONG = 20_000;
    private static final long FREE_SHIPPING_THRESHOLD_DONG = 500_000;

    public static void main(String[] args) {
        ShippingPolicy standard = subtotalDong -> STANDARD_FEE_DONG;
        ShippingPolicy freeFromThreshold = subtotalDong ->
                subtotalDong >= FREE_SHIPPING_THRESHOLD_DONG ? 0 : STANDARD_FEE_DONG;

        ShippingCalculator standardShipping = new ShippingCalculator(standard);
        ShippingCalculator promotionalShipping = new ShippingCalculator(freeFromThreshold);
        long subtotalDong = 600_000;

        System.out.println("Standard shipping: " + standardShipping.quoteFee(subtotalDong) + " VND");
        System.out.println("Threshold policy: " + promotionalShipping.quoteFee(subtotalDong) + " VND");
    }

    @FunctionalInterface
    interface ShippingPolicy {
        /** Nhận tổng tiền không âm và trả phí giao hàng không âm, tính bằng đồng. */
        long feeFor(long subtotalDong);
    }

    static final class ShippingCalculator {
        private final ShippingPolicy policy;

        ShippingCalculator(ShippingPolicy policy) {
            this.policy = Objects.requireNonNull(policy, "policy");
        }

        long quoteFee(long subtotalDong) {
            if (subtotalDong < 0) {
                throw new IllegalArgumentException("subtotalDong must be nonnegative");
            }
            return policy.feeFor(subtotalDong);
        }
    }
}
