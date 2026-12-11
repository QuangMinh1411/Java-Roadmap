package week7.thursday;

import java.math.BigDecimal;

/**
 * Tuần 7 - Thứ Năm: Kiểm chứng mô hình Hợp thành {@link Cart} chứa {@link CartLine}({@link Product}, {@code quantity}).
 * <p>
 * Các ca kiểm chứng chính:
 * <ol>
 *     <li>Hai dòng hàng {@code 10 × 2 = 20} và {@code 5 × 3 = 15} cho tổng giỏ hàng bằng {@code 35}.</li>
 *     <li>Số lượng {@code 0} (và số âm) bị từ chối <em>trước khi</em> thêm; giỏ hàng giữ nguyên số dòng và tổng tiền.</li>
 *     <li>Xác thực dữ liệu đầu vào khác ({@code product == null}, {@code line == null}, đơn giá âm).</li>
 *     <li>Bảo vệ tính đóng gói: danh sách trả về từ {@link Cart#getLines()} là bất biến.</li>
 * </ol>
 * <p>
 * Biên dịch và chạy từ thư mục gốc dự án:
 * <pre>
 * mvn -pl month2_array_list_statistics compile
 * java -cp month2_array_list_statistics/target/classes week7.thursday.CartDemo
 * </pre>
 */
public class CartDemo {
    public static void main(String[] args) {
        System.out.println("=== 1. HAI DÒNG HÀNG 10×2 VÀ 5×3 CHO TỔNG = 35 ===");
        Product notebook = new Product("P01", "Sổ tay", BigDecimal.valueOf(10));
        Product pen = new Product("P02", "Bút bi", BigDecimal.valueOf(5));

        Cart cart = new Cart();
        assertBigDecimalEquals(BigDecimal.ZERO, cart.getTotal(), "Giỏ hàng rỗng phải có tổng = 0");

        cart.addItem(notebook, 2);
        cart.addItem(pen, 3);

        for (CartLine line : cart.getLines()) {
            System.out.println("  - " + line);
        }
        System.out.println("Trạng thái Cart: " + cart);

        if (cart.getLineCount() != 2) {
            throw new AssertionError("Số dòng hàng phải bằng 2, thực tế: " + cart.getLineCount());
        }
        if (cart.getTotalQuantity() != 5) {
            throw new AssertionError("Tổng số lượng phải bằng 5, thực tế: " + cart.getTotalQuantity());
        }
        assertBigDecimalEquals(BigDecimal.valueOf(35), cart.getTotal(),
                "Tổng giỏ hàng (10×2 + 5×3) phải bằng 35");
        System.out.println("[PASS] Tổng giỏ hàng khớp chính xác 35.");

        System.out.println("\n=== 2. TỪ CHỐI SỐ LƯỢNG 0 (VÀ SỐ ÂM) TRƯỚC KHI THÊM ===");
        expectIllegalArgument(() -> cart.addItem(notebook, 0), "cart.addItem(notebook, 0)");
        expectIllegalArgument(() -> new CartLine(pen, 0), "new CartLine(pen, 0)");
        expectIllegalArgument(() -> cart.addItem(pen, -2), "cart.addItem(pen, -2)");

        if (cart.getLineCount() != 2) {
            throw new AssertionError("Số dòng hàng phải giữ nguyên 2 sau khi từ chối quantity <= 0!");
        }
        assertBigDecimalEquals(BigDecimal.valueOf(35), cart.getTotal(),
                "Tổng giỏ hàng phải giữ nguyên 35 sau khi từ chối quantity <= 0");
        System.out.println("[PASS] Giỏ hàng giữ nguyên 2 dòng và tổng = 35 sau khi chặn quantity = 0.");

        System.out.println("\n=== 3. XÁC THỰC DỮ LIỆU ĐẦU VÀO KHÁC & TÍNH ĐÓNG GÓI ===");
        expectIllegalArgument(() -> cart.addItem(null, 1), "cart.addItem(null, 1)");
        expectIllegalArgument(() -> cart.addLine(null), "cart.addLine(null)");
        expectIllegalArgument(() -> new Product("P03", "Thước kẻ", BigDecimal.valueOf(-1)),
                "Product có đơn giá âm (-1)");
        expectIllegalArgument(() -> new Product("   ", BigDecimal.TEN), "Product có tên trắng");

        try {
            cart.getLines().add(new CartLine(notebook, 1));
            throw new AssertionError("Danh sách trả về từ cart.getLines() phải là bất biến!");
        } catch (UnsupportedOperationException ex) {
            System.out.println("[PASS - ĐÓNG GÓI] Không thể sửa trực tiếp danh sách cart.getLines() từ bên ngoài.");
        }

        System.out.println("\nTất cả ca kiểm thử hợp lệ và ngoại lệ đều khớp kỳ vọng.");
    }

    private static void expectIllegalArgument(Runnable action, String label) {
        try {
            action.run();
            throw new AssertionError("Đáng lẽ phải ném IllegalArgumentException ở ca: " + label);
        } catch (IllegalArgumentException ex) {
            System.out.printf("[PASS - TỪ CHỐI] %-34s -> %s%n", label, ex.getMessage());
        }
    }

    private static void assertBigDecimalEquals(BigDecimal expected, BigDecimal actual, String message) {
        if (expected.compareTo(actual) != 0) {
            throw new AssertionError(message + " (kỳ vọng=" + expected + ", thực tế=" + actual + ")");
        }
    }
}
