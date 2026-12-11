package week7.rectangle;

import java.util.Locale;
import java.util.Objects;

/**
 * Thực thể Domain: {@code Rectangle} biểu diễn hình chữ nhật với bất biến nghiêm ngặt:
 * <ul>
 *     <li>{@code width > 0} và hữu hạn ({@link Double#isFinite(double)}).</li>
 *     <li>{@code height > 0} và hữu hạn ({@link Double#isFinite(double)}).</li>
 *     <li>Cả hàm tạo (có ủy quyền {@code this(...)}, Chương 8 Mục 8.10) lẫn các phương thức biến đổi
 *         ({@link #resize(double, double)}, {@link #scale(double)}, {@link #setWidth(double)}, {@link #setHeight(double)})
 *         đều kiểm tra <strong>toàn bộ</strong> tham số trước khi gán. Khi bị từ chối, kích thước cũ giữ nguyên hoàn toàn.</li>
 * </ul>
 */
public class Rectangle {
    public static final double DEFAULT_DIMENSION = 1.0;

    private double width;
    private double height;

    /**
     * Hàm tạo mặc định: hình vuông {@code 1.0 x 1.0}, ủy quyền qua {@code this(...)}.
     */
    public Rectangle() {
        this(DEFAULT_DIMENSION, DEFAULT_DIMENSION);
    }

    /**
     * Hàm tạo 1 tham số: hình vuông cạnh {@code side}, ủy quyền qua {@code this(...)}.
     *
     * @param side độ dài cạnh ({@code > 0} và hữu hạn)
     * @throws IllegalArgumentException nếu {@code side <= 0} hoặc không hữu hạn
     */
    public Rectangle(double side) {
        this(side, side);
    }

    /**
     * Hàm tạo đầy đủ 2 tham số — điểm tập trung duy nhất kiểm tra bất biến khởi tạo.
     *
     * @param width  chiều rộng ({@code > 0} và hữu hạn)
     * @param height chiều cao ({@code > 0} và hữu hạn)
     * @throws IllegalArgumentException nếu {@code width} hoặc {@code height} {@code <= 0} hay không hữu hạn
     */
    public Rectangle(double width, double height) {
        double validWidth = requirePositive(width, "width");
        double validHeight = requirePositive(height, "height");
        this.width = validWidth;
        this.height = validHeight;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public void setWidth(double width) {
        this.width = requirePositive(width, "width");
    }

    public void setHeight(double height) {
        this.height = requirePositive(height, "height");
    }

    /**
     * Đổi đồng thời kích thước hình chữ nhật.
     * <p>
     * Kiểm tra <strong>cả hai</strong> {@code newWidth} và {@code newHeight} trước khi cập nhật
     * để tránh cập nhật dở dang (partial mutation): nếu bất kỳ chiều nào {@code <= 0} hoặc không hữu hạn,
     * ném {@link IllegalArgumentException} và giữ nguyên kích thước cũ.
     *
     * @param newWidth  chiều rộng mới ({@code > 0} và hữu hạn)
     * @param newHeight chiều cao mới ({@code > 0} và hữu hạn)
     * @throws IllegalArgumentException nếu {@code newWidth} hoặc {@code newHeight} không hợp lệ
     */
    public void resize(double newWidth, double newHeight) {
        double validWidth = requirePositive(newWidth, "newWidth");
        double validHeight = requirePositive(newHeight, "newHeight");
        this.width = validWidth;
        this.height = validHeight;
    }

    /**
     * Phóng to/thu nhỏ theo hệ số {@code factor > 0}.
     * Nếu {@code factor <= 0} hoặc kết quả tràn/về 0, giữ nguyên kích thước cũ.
     *
     * @param factor hệ số tỉ lệ ({@code > 0} và hữu hạn)
     * @throws IllegalArgumentException nếu {@code factor} hoặc kích thước sau nhân không hợp lệ
     */
    public void scale(double factor) {
        double validFactor = requirePositive(factor, "factor");
        double scaledWidth = requirePositive(this.width * validFactor, "scaledWidth");
        double scaledHeight = requirePositive(this.height * validFactor, "scaledHeight");
        this.width = scaledWidth;
        this.height = scaledHeight;
    }

    public double area() {
        return width * height;
    }

    public double perimeter() {
        return 2.0 * (width + height);
    }

    public boolean isSquare() {
        return Double.compare(width, height) == 0;
    }

    private static double requirePositive(double value, String fieldName) {
        if (!Double.isFinite(value) || value <= 0.0) {
            throw new IllegalArgumentException(String.format(Locale.ROOT,
                    "Kích thước '%s' phải lớn hơn 0 và hữu hạn, nhận được: %s", fieldName, value));
        }
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Rectangle other = (Rectangle) o;
        return Double.compare(width, other.width) == 0
                && Double.compare(height, other.height) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(width, height);
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT, "Rectangle{width=%.2f, height=%.2f, area=%.2f, perimeter=%.2f}",
                width, height, area(), perimeter());
    }
}
