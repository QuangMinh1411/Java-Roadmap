package week7.wednesday;

/**
 * Minh họa sự khác biệt giữa biến lớp {@code static} ({@code totalCreated}) và biến thực thể ({@code value}):
 * <ul>
 *     <li>{@code totalCreated}: dùng chung cho toàn bộ lớp {@code Counter}, tăng mỗi khi tạo thành công một đối tượng mới.</li>
 *     <li>{@code value}: thuộc riêng từng đối tượng {@code Counter}; tăng ở đối tượng này không ảnh hưởng đối tượng khác.</li>
 * </ul>
 */
public class Counter {
    /** Tổng số đối tượng Counter đã được khởi tạo trong phiên chạy hiện tại (dùng chung cấp lớp). */
    private static int totalCreated = 0;

    /** Giá trị đếm riêng của từng đối tượng Counter trên Heap. */
    private int value;

    /**
     * Khởi tạo bộ đếm với giá trị ban đầu bằng {@code 0}.
     */
    public Counter() {
        this(0);
    }

    /**
     * Khởi tạo bộ đếm với giá trị ban đầu không âm.
     *
     * @param initialValue giá trị khởi đầu ({@code >= 0})
     * @throws IllegalArgumentException nếu {@code initialValue < 0}
     */
    public Counter(int initialValue) {
        if (initialValue < 0) {
            throw new IllegalArgumentException("Giá trị khởi đầu (initialValue) không được âm: " + initialValue);
        }
        this.value = initialValue;
        totalCreated++;
    }

    /**
     * Tăng giá trị {@code value} của riêng đối tượng hiện tại ({@code this}) lên 1.
     */
    public void increment() {
        this.value++;
    }

    public int getValue() {
        return value;
    }

    /**
     * Trả về tổng số đối tượng {@code Counter} đã được tạo.
     */
    public static int getTotalCreated() {
        return totalCreated;
    }

    @Override
    public String toString() {
        return "Counter{value=" + value + "}";
    }
}
