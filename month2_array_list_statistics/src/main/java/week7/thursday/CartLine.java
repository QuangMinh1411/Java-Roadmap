package week7.thursday;

import java.math.BigDecimal;
import java.util.Locale;

/**
 * Thực thể Domain bất biến: {@code CartLine} áp dụng quan hệ Hợp thành (Composition — has-a)
 * để kết hợp một {@link Product} với số lượng dương ({@code quantity >= 1}).
 * <p>
 * Mọi số lượng {@code <= 0} (bao gồm {@code 0}) đều bị từ chối ngay tại hàm tạo.
 */
public class CartLine {
    public static final int MIN_QUANTITY = 1;

    private final Product product;
    private final int quantity;

    /**
     * Khởi tạo một dòng hàng trong giỏ.
     *
     * @param product  sản phẩm (không được {@code null})
     * @param quantity số lượng dương ({@code >= 1})
     * @throws IllegalArgumentException nếu {@code product == null} hoặc {@code quantity <= 0}
     */
    public CartLine(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Sản phẩm (product) trong CartLine không được null.");
        }
        if (quantity < MIN_QUANTITY) {
            throw new IllegalArgumentException(
                    "Số lượng (quantity) cho sản phẩm '" + product.getName()
                            + "' phải lớn hơn 0, nhận được: " + quantity);
        }
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    /**
     * Thành tiền của dòng hàng: {@code product.getUnitPrice() * quantity}.
     */
    public BigDecimal getLineTotal() {
        return product.getUnitPrice().multiply(BigDecimal.valueOf(quantity));
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT,
                "CartLine{product='%s', unitPrice=%s, quantity=%d, lineTotal=%s}",
                product.getName(),
                product.getUnitPrice().stripTrailingZeros().toPlainString(),
                quantity,
                getLineTotal().stripTrailingZeros().toPlainString());
    }
}
