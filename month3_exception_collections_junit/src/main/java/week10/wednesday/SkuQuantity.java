package week10.wednesday;

import java.util.Objects;

/** Một dòng dữ liệu gồm mã sản phẩm (SKU) và số lượng. */
public record SkuQuantity(String sku, int quantity) {
    public SkuQuantity {
        Objects.requireNonNull(sku, "SKU không được null.");
    }
}
