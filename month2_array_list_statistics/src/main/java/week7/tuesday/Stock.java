package week7.tuesday;

/**
 * Lớp {@code Stock} quản lý số lượng tồn kho ({@code quantity}) với các bất biến được bảo vệ nghiêm ngặt:
 * <ul>
 *     <li>{@code id} và {@code name} không được {@code null} hoặc chỉ chứa khoảng trắng.</li>
 *     <li>{@code quantity} luôn {@code >= 0}.</li>
 *     <li>{@link #withdraw(int)} từ chối mọi {@code qty <= 0} hoặc {@code qty > quantity} trước khi thay đổi trạng thái.</li>
 * </ul>
 */
public class Stock {
    private final String id;
    private String name;
    private int quantity;

    /**
     * Khởi tạo một mục tồn kho mới.
     *
     * @param id       mã hàng (không null, không trắng)
     * @param name     tên hàng (không null, không trắng)
     * @param quantity số lượng tồn ban đầu ({@code >= 0})
     * @throws IllegalArgumentException nếu {@code id}/{@code name} trắng hoặc {@code quantity < 0}
     */
    public Stock(String id, String name, int quantity) {
        this.id = requireNonBlank(id, "id");
        this.name = requireNonBlank(name, "name");
        if (quantity < 0) {
            throw new IllegalArgumentException("Tồn kho ban đầu (quantity) không được âm, nhận được: " + quantity);
        }
        this.quantity = quantity;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = requireNonBlank(name, "name");
    }

    public int getQuantity() {
        return quantity;
    }

    /**
     * Rút {@code qty} đơn vị khỏi tồn kho.
     * Kiểm tra điều kiện trước khi trừ nên nếu thất bại, {@code quantity} giữ nguyên giá trị cũ.
     *
     * @param qty số lượng cần rút (phải {@code > 0} và {@code <= quantity})
     * @throws IllegalArgumentException nếu {@code qty <= 0}
     * @throws IllegalStateException    nếu {@code qty > quantity} (vượt quá tồn kho hiện có)
     */
    public void withdraw(int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("Số lượng rút (qty) phải lớn hơn 0, nhận được: " + qty);
        }
        if (qty > this.quantity) {
            throw new IllegalStateException(
                    String.format("Không thể rút %d vì vượt quá tồn kho hiện tại (%d).", qty, this.quantity));
        }
        this.quantity -= qty;
    }

    /**
     * Nhập thêm {@code qty} đơn vị vào tồn kho.
     *
     * @param qty số lượng nhập thêm (phải {@code > 0})
     * @throws IllegalArgumentException nếu {@code qty <= 0}
     */
    public void restock(int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("Số lượng nhập (qty) phải lớn hơn 0, nhận được: " + qty);
        }
        this.quantity = Math.addExact(this.quantity, qty);
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Trường '" + fieldName + "' không được null, rỗng hoặc chỉ chứa khoảng trắng.");
        }
        return value.strip();
    }

    @Override
    public String toString() {
        return String.format("Stock{id='%s', name='%s', quantity=%d}", id, name, quantity);
    }
}
