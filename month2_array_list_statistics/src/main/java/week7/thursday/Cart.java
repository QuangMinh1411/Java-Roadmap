package week7.thursday;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Thực thể Domain: {@code Cart} áp dụng quan hệ Hợp thành (Composition — has-a, Chương 8 Mục 8.13)
 * để quản lý danh sách các dòng hàng {@link CartLine}.
 * <p>
 * Bảo vệ các bất biến:
 * <ul>
 *     <li>Từ chối thêm dòng hàng khi {@code quantity <= 0} (ví dụ {@code 0}) hoặc {@code product == null}
 *         <em>trước khi</em> thay đổi danh sách nội bộ.</li>
 *     <li>{@link #getLines()} trả về bản sao bất biến ({@link List#copyOf}) để bảo vệ tính đóng gói.</li>
 *     <li>{@link #getTotal()} tính tổng thành tiền chính xác bằng {@link BigDecimal}.</li>
 * </ul>
 */
public class Cart {
    private final List<CartLine> lines = new ArrayList<>();

    /**
     * Xác thực và thêm một sản phẩm với số lượng dương vào giỏ hàng.
     * Nếu {@code quantity <= 0} (bao gồm {@code 0}) hoặc {@code product == null}, ngoại lệ được ném
     * <em>trước khi</em> thêm nên trạng thái giỏ hàng hoàn toàn không đổi.
     *
     * @param product  sản phẩm cần thêm (không null)
     * @param quantity số lượng dương ({@code > 0})
     * @return {@link CartLine} vừa được thêm vào giỏ
     * @throws IllegalArgumentException nếu {@code product == null} hoặc {@code quantity <= 0}
     */
    public CartLine addItem(Product product, int quantity) {
        if (quantity < CartLine.MIN_QUANTITY) {
            throw new IllegalArgumentException(
                    "Từ chối thêm vào giỏ hàng: số lượng (quantity) phải lớn hơn 0, nhận được: " + quantity);
        }
        return addLine(new CartLine(product, quantity));
    }

    /**
     * Thêm một đối tượng {@link CartLine} hợp lệ vào giỏ hàng.
     *
     * @param line dòng hàng không {@code null}
     * @return chính {@link CartLine} sau khi thêm thành công
     * @throws IllegalArgumentException nếu {@code line == null}
     */
    public CartLine addLine(CartLine line) {
        if (line == null) {
            throw new IllegalArgumentException("Từ chối thêm vào giỏ hàng: CartLine không được null.");
        }
        lines.add(line);
        return line;
    }

    /**
     * Trả về bản sao bất biến danh sách các dòng hàng trong giỏ.
     */
    public List<CartLine> getLines() {
        return List.copyOf(lines);
    }

    /**
     * Số lượng dòng hàng ({@link CartLine}) hiện có trong giỏ.
     */
    public int getLineCount() {
        return lines.size();
    }

    /**
     * Tổng số đơn vị sản phẩm trên tất cả các dòng hàng.
     */
    public int getTotalQuantity() {
        int totalQuantity = 0;
        for (CartLine line : lines) {
            totalQuantity = Math.addExact(totalQuantity, line.getQuantity());
        }
        return totalQuantity;
    }

    /**
     * Tính tổng tiền toàn bộ giỏ hàng: {@code sum(line.getLineTotal())}.
     * Trả về {@link BigDecimal#ZERO} nếu giỏ hàng rỗng.
     */
    public BigDecimal getTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (CartLine line : lines) {
            total = total.add(line.getLineTotal());
        }
        return total;
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT,
                "Cart{lineCount=%d, totalQuantity=%d, total=%s}",
                lines.size(), getTotalQuantity(), getTotal().stripTrailingZeros().toPlainString());
    }
}
