package week7.monday;

/**
 * Mô hình hóa đối tượng sinh viên với 3 thuộc tính đóng gói: {@code id}, {@code name}, và {@code score}.
 * <p>
 * Áp dụng các nguyên lý cốt lõi của OOP (Chương 5 - Objects in Java & Chương 8 - Custom Classes):
 * <ul>
 *     <li>Biến thực thể {@code private} để đóng gói dữ liệu; mỗi instance có vùng trạng thái riêng trên Heap.</li>
 *     <li>{@code id} là {@code final} (bất biến sau khi khởi tạo) để bảo toàn định danh sinh viên.</li>
 *     <li>Hàm tạo và phương thức mutator ({@code setName}, {@code setScore}) dùng {@code this} và xác thực dữ liệu.</li>
 * </ul>
 */
public class Student {
    private final String id;
    private String name;
    private double score;

    /**
     * Khởi tạo một đối tượng {@code Student} mới với dữ liệu được xác thực.
     *
     * @param id    mã sinh viên (không được {@code null} hoặc rỗng)
     * @param name  tên sinh viên (không được {@code null} hoặc rỗng)
     * @param score điểm số trong đoạn {@code [0.0, 10.0]}
     * @throws IllegalArgumentException nếu bất kỳ tham số nào không hợp lệ
     */
    public Student(String id, String name, double score) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Mã sinh viên (id) không được null hoặc rỗng.");
        }
        this.id = id.strip();
        setName(name);
        setScore(score);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    /**
     * Cập nhật tên của riêng đối tượng sinh viên hiện tại ({@code this}).
     *
     * @param name tên mới (không được {@code null} hoặc rỗng)
     * @throws IllegalArgumentException nếu {@code name} là {@code null} hoặc chỉ chứa khoảng trắng
     */
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Tên sinh viên (name) không được null hoặc rỗng.");
        }
        this.name = name.strip();
    }

    public double getScore() {
        return score;
    }

    /**
     * Cập nhật điểm số của riêng đối tượng sinh viên hiện tại ({@code this}).
     *
     * @param score điểm số trong đoạn {@code [0.0, 10.0]}
     * @throws IllegalArgumentException nếu {@code score} là {@code NaN} hoặc nằm ngoài {@code [0.0, 10.0]}
     */
    public void setScore(double score) {
        if (Double.isNaN(score) || score < 0.0 || score > 10.0) {
            throw new IllegalArgumentException("Điểm (score) phải nằm trong đoạn [0.0, 10.0].");
        }
        this.score = score;
    }

    @Override
    public String toString() {
        return String.format("Student{id='%s', name='%s', score=%.1f}", id, name, score);
    }
}
