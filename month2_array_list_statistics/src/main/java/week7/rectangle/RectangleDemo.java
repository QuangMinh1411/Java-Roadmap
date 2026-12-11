package week7.rectangle;

import java.util.Locale;

/**
 * Tuần 7 — Bài ôn 3: Kiểm chứng bất biến {@code width > 0, height > 0} trên {@link Rectangle}
 * ở cả constructor và {@link Rectangle#resize(double, double)}, khẳng định mọi lời gọi âm/0/không hữu hạn
 * đều bị từ chối và giữ nguyên hoàn toàn kích thước cũ.
 * <p>
 * Biên dịch và chạy từ thư mục gốc dự án:
 * <pre>
 * mvn -pl month2_array_list_statistics compile
 * java -cp month2_array_list_statistics/target/classes week7.rectangle.RectangleDemo
 * </pre>
 */
public class RectangleDemo {
    public static void main(String[] args) {
        System.out.println("=== BÀI ÔN 3: KIỂM CHỨNG INVARIANT Rectangle (width > 0, height > 0) ===\n");

        verifyConstructors();
        verifyResizeAndMutations();

        System.out.println("\n[PASS] Tất cả ca kiểm thử constructor, resize, scale và setter của Rectangle đều đạt yêu cầu.");
    }

    private static void verifyConstructors() {
        System.out.println("--- 1. Kiểm chứng Constructor nạp chồng & Bảo vệ bất biến khởi tạo ---");

        Rectangle unit = new Rectangle();
        assertDimensions(unit, 1.0, 1.0, "new Rectangle() phải tạo 1.0 x 1.0");
        System.out.println("[OK] Mặc định   : " + unit);

        Rectangle square = new Rectangle(5.0);
        assertDimensions(square, 5.0, 5.0, "new Rectangle(5.0) phải tạo 5.0 x 5.0");
        if (!square.isSquare()) {
            throw new AssertionError("Rectangle(5.0) phải là hình vuông!");
        }
        System.out.println("[OK] Hình vuông : " + square);

        Rectangle rect = new Rectangle(4.0, 3.0);
        assertDimensions(rect, 4.0, 3.0, "new Rectangle(4.0, 3.0) phải tạo 4.0 x 3.0");
        System.out.println("[OK] 2 tham số  : " + rect);

        expectConstructorRejected(() -> new Rectangle(0.0, 3.0), "new Rectangle(0, 3)");
        expectConstructorRejected(() -> new Rectangle(4.0, 0.0), "new Rectangle(4, 0)");
        expectConstructorRejected(() -> new Rectangle(-4.0, 3.0), "new Rectangle(-4, 3)");
        expectConstructorRejected(() -> new Rectangle(4.0, -3.0), "new Rectangle(4, -3)");
        expectConstructorRejected(() -> new Rectangle(-2.0), "new Rectangle(-2)");
        expectConstructorRejected(() -> new Rectangle(Double.NaN, 3.0), "new Rectangle(NaN, 3)");
        expectConstructorRejected(() -> new Rectangle(3.0, Double.POSITIVE_INFINITY), "new Rectangle(3, +Inf)");
    }

    private static void verifyResizeAndMutations() {
        System.out.println("\n--- 2. Bảng trạng thái trước / sau của resize, scale và setter ---");
        Rectangle rect = new Rectangle(4.0, 3.0);

        System.out.printf("%-4s | %-24s | %-13s | %-13s | %-12s | %s%n",
                "Ca", "Thao tác", "Trước (W x H)", "Sau (W x H)", "Kết quả", "Chi tiết");
        System.out.println("-".repeat(116));

        // 1. resize hợp lệ
        verifyAccepted(1, "resize(6.0, 2.5)", () -> rect.resize(6.0, 2.5), rect, 6.0, 2.5);
        // 2. resize width âm -> giữ nguyên 6.0 x 2.5
        verifyRejected(2, "resize(-5.0, 3.0)", () -> rect.resize(-5.0, 3.0), rect, 6.0, 2.5);
        // 3. resize width dương nhưng height âm -> KHÔNG cập nhật dở dang, giữ nguyên 6.0 x 2.5
        verifyRejected(3, "resize(8.0, -2.0)", () -> rect.resize(8.0, -2.0), rect, 6.0, 2.5);
        // 4. resize cả hai âm -> giữ nguyên 6.0 x 2.5
        verifyRejected(4, "resize(-1.0, -4.0)", () -> rect.resize(-1.0, -4.0), rect, 6.0, 2.5);
        // 5. resize width = 0 -> giữ nguyên 6.0 x 2.5
        verifyRejected(5, "resize(0.0, 5.0)", () -> rect.resize(0.0, 5.0), rect, 6.0, 2.5);
        // 6. resize height = 0 -> giữ nguyên 6.0 x 2.5
        verifyRejected(6, "resize(5.0, 0.0)", () -> rect.resize(5.0, 0.0), rect, 6.0, 2.5);
        // 7. resize không hữu hạn (NaN) -> giữ nguyên 6.0 x 2.5
        verifyRejected(7, "resize(NaN, 2.0)", () -> rect.resize(Double.NaN, 2.0), rect, 6.0, 2.5);
        // 8. scale hợp lệ -> 12.0 x 5.0
        verifyAccepted(8, "scale(2.0)", () -> rect.scale(2.0), rect, 12.0, 5.0);
        // 9. scale âm -> giữ nguyên 12.0 x 5.0
        verifyRejected(9, "scale(-1.5)", () -> rect.scale(-1.5), rect, 12.0, 5.0);
        // 10. setWidth âm / setHeight bằng 0 -> giữ nguyên 12.0 x 5.0
        verifyRejected(10, "setWidth(-3.0)", () -> rect.setWidth(-3.0), rect, 12.0, 5.0);
        verifyRejected(11, "setHeight(0.0)", () -> rect.setHeight(0.0), rect, 12.0, 5.0);
    }

    private static void verifyAccepted(int step, String opLabel, Runnable action,
                                       Rectangle rect, double expectedW, double expectedH) {
        String before = formatDim(rect);
        action.run();
        assertDimensions(rect, expectedW, expectedH, "Ca " + step + " sai kích thước sau " + opLabel);
        System.out.printf("%-4d | %-24s | %-13s | %-13s | %-12s | %s%n",
                step, opLabel, before, formatDim(rect), "THÀNH CÔNG",
                String.format(Locale.ROOT, "area=%.2f, perimeter=%.2f", rect.area(), rect.perimeter()));
    }

    private static void verifyRejected(int step, String opLabel, Runnable action,
                                       Rectangle rect, double expectedW, double expectedH) {
        String before = formatDim(rect);
        try {
            action.run();
            throw new AssertionError("Ca " + step + " đáng lẽ phải từ chối " + opLabel);
        } catch (IllegalArgumentException ex) {
            assertDimensions(rect, expectedW, expectedH,
                    "Ca " + step + " kích thước bị thay đổi dù " + opLabel + " thất bại!");
            System.out.printf("%-4d | %-24s | %-13s | %-13s | %-12s | %s%n",
                    step, opLabel, before, formatDim(rect), "TỪ CHỐI", ex.getMessage());
        }
    }

    private static void expectConstructorRejected(Runnable action, String label) {
        try {
            action.run();
            throw new AssertionError("Đáng lẽ constructor phải từ chối: " + label);
        } catch (IllegalArgumentException ex) {
            System.out.printf("[TỪ CHỐI] %-28s -> %s%n", label, ex.getMessage());
        }
    }

    private static void assertDimensions(Rectangle rect, double expectedW, double expectedH, String message) {
        if (Double.compare(rect.getWidth(), expectedW) != 0
                || Double.compare(rect.getHeight(), expectedH) != 0) {
            throw new AssertionError(String.format(Locale.ROOT,
                    "%s (kỳ vọng=%.2f x %.2f, thực tế=%.2f x %.2f)",
                    message, expectedW, expectedH, rect.getWidth(), rect.getHeight()));
        }
    }

    private static String formatDim(Rectangle rect) {
        return String.format(Locale.ROOT, "%.2f x %.2f", rect.getWidth(), rect.getHeight());
    }
}
