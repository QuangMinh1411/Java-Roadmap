package week7.tuesday;

/**
 * Tuần 7 - Thứ Ba: Kiểm chứng {@link Stock#withdraw(int)} và in bảng trạng thái trước/sau.
 * <p>
 * Ca trọng tâm: tồn {@code 5}, gọi {@code withdraw(6)} phải bị từ chối và tồn kho vẫn giữ nguyên {@code 5};
 * các ca {@code qty <= 0} ({@code 0}, {@code -2}) cũng phải bị từ chối và giữ nguyên tồn kho.
 * <p>
 * Biên dịch và chạy từ thư mục gốc dự án:
 * <pre>
 * mvn -pl month2_array_list_statistics compile
 * java -cp month2_array_list_statistics/target/classes week7.tuesday.StockWithdrawDemo
 * </pre>
 */
public class StockWithdrawDemo {
    public static void main(String[] args) {
        Stock stock = new Stock("STK-01", "Laptop Dell", 5);

        System.out.println("=== KIỂM CHỨNG Stock.withdraw(qty) — BẢNG TRẠNG THÁI TRƯỚC / SAU ===");
        System.out.println("Khởi tạo: " + stock + "\n");

        System.out.printf("%-4s | %-15s | %-10s | %-10s | %-12s | %s%n",
                "STT", "Thao tác", "Tồn trước", "Tồn sau", "Kết quả", "Chi tiết");
        System.out.println("-".repeat(108));

        // 1. Ca bắt buộc: tồn 5, rút 6 -> thất bại, vẫn 5
        verifyRejected(1, stock, 6, 5, IllegalStateException.class);
        // 2. Biên qty = 0 -> thất bại, vẫn 5
        verifyRejected(2, stock, 0, 5, IllegalArgumentException.class);
        // 3. Biên qty âm (-2) -> thất bại, vẫn 5
        verifyRejected(3, stock, -2, 5, IllegalArgumentException.class);
        // 4. Rút hợp lệ 2 -> 5 xuống 3
        verifyAccepted(4, stock, 2, 3);
        // 5. Vượt tồn mới (tồn 3, rút 4) -> thất bại, vẫn 3
        verifyRejected(5, stock, 4, 3, IllegalStateException.class);
        // 6. Rút hết tồn hiện tại (tồn 3, rút 3) -> 3 xuống 0
        verifyAccepted(6, stock, 3, 0);
        // 7. Tồn 0, rút 1 -> thất bại, vẫn 0
        verifyRejected(7, stock, 1, 0, IllegalStateException.class);

        // Kiểm tra thêm constructor từ chối tồn âm
        verifyConstructorNegativeQuantity();

        System.out.println("\nTất cả ca kiểm thử Stock.withdraw(qty) đều khớp kỳ vọng.");
    }

    private static void verifyAccepted(int step, Stock stock, int qty, int expectedAfter) {
        int before = stock.getQuantity();
        stock.withdraw(qty);
        int after = stock.getQuantity();
        if (after != expectedAfter) {
            throw new AssertionError("Sai tồn kho sau withdraw(" + qty + "): kỳ vọng " + expectedAfter + ", thực tế " + after);
        }
        System.out.printf("%-4d | %-15s | %-10d | %-10d | %-12s | %s%n",
                step, "withdraw(" + qty + ")", before, after, "THÀNH CÔNG",
                "Giảm tồn từ " + before + " xuống " + after);
    }

    private static void verifyRejected(int step, Stock stock, int qty, int expectedUnchanged,
                                       Class<? extends RuntimeException> expectedException) {
        int before = stock.getQuantity();
        try {
            stock.withdraw(qty);
            throw new AssertionError("Đáng lẽ phải từ chối withdraw(" + qty + ") khi tồn = " + before);
        } catch (RuntimeException ex) {
            if (!expectedException.isInstance(ex)) {
                throw new AssertionError("Sai loại ngoại lệ cho withdraw(" + qty + "): kỳ vọng "
                        + expectedException.getSimpleName() + ", thực tế " + ex.getClass().getSimpleName());
            }
            int after = stock.getQuantity();
            if (after != expectedUnchanged) {
                throw new AssertionError("Tồn kho bị thay đổi dù withdraw(" + qty + ") thất bại! Kỳ vọng "
                        + expectedUnchanged + ", thực tế " + after);
            }
            System.out.printf("%-4d | %-15s | %-10d | %-10d | %-12s | %s: %s%n",
                    step, "withdraw(" + qty + ")", before, after, "TỪ CHỐI",
                    ex.getClass().getSimpleName(), ex.getMessage());
        }
    }

    private static void verifyConstructorNegativeQuantity() {
        try {
            new Stock("STK-02", "Chuột", -1);
            throw new AssertionError("Đáng lẽ constructor phải từ chối quantity = -1");
        } catch (IllegalArgumentException ex) {
            System.out.println("\n[PASS - CONSTRUCTOR] Từ chối tồn ban đầu âm (-1): " + ex.getMessage());
        }
    }
}
