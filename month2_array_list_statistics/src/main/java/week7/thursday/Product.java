package week7.thursday;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Objects;

/**
 * Thực thể Domain bất biến: {@code Product} đại diện cho một sản phẩm với mã, tên và đơn giá không âm.
 * <p>
 * Sử dụng {@link BigDecimal} cho đơn giá tiền tệ (theo Chương 8 — {@code Custom Class.md})
 * để tránh sai số dấu phẩy động khi nhân số lượng và cộng tổng giỏ hàng.
 */
public class Product {
    private final String code;
    private final String name;
    private final BigDecimal unitPrice;

    /**
     * Khởi tạo sản phẩm từ tên và đơn giá; tự động sinh {@code code} chuẩn hóa viết hoa.
     * Ủy quyền hàm tạo qua {@code this(...)} (Chương 8, Mục 8.10).
     *
     * @param name      tên sản phẩm (không null, không trắng)
     * @param unitPrice đơn giá không âm ({@code >= 0})
     */
    public Product(String name, BigDecimal unitPrice) {
        this(name, name, unitPrice);
    }

    /**
     * Khởi tạo sản phẩm đầy đủ với mã, tên và đơn giá không âm.
     *
     * @param code      mã sản phẩm (không null, không trắng)
     * @param name      tên sản phẩm (không null, không trắng)
     * @param unitPrice đơn giá không âm ({@code >= 0})
     * @throws IllegalArgumentException nếu {@code code}/{@code name} trắng hoặc {@code unitPrice} null/âm
     */
    public Product(String code, String name, BigDecimal unitPrice) {
        this.code = normalizeCode(code);
        this.name = requireNonBlank(name, "name");
        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Đơn giá (unitPrice) của sản phẩm '" + this.name
                            + "' không được null hoặc âm, nhận được: " + unitPrice);
        }
        this.unitPrice = unitPrice;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public static String normalizeCode(String code) {
        return requireNonBlank(code, "code").toUpperCase(Locale.ROOT);
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Trường '" + fieldName + "' của Product không được null, rỗng hoặc chỉ chứa khoảng trắng.");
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
        Product other = (Product) o;
        return code.equals(other.code);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(code);
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT,
                "Product{code='%s', name='%s', unitPrice=%s}",
                code, name, unitPrice.stripTrailingZeros().toPlainString());
    }
}
