package week7.tuesday;

/**
 * Lớp {@code Student} bảo vệ bất biến dữ liệu (invariants) tại cả hàm tạo và các phương thức cập nhật:
 * <ul>
 *     <li>{@code id} và {@code name} không được {@code null}, rỗng, hay chỉ chứa khoảng trắng.</li>
 *     <li>{@code score} luôn nằm trong đoạn {@code [0.0, 10.0]} (không chấp nhận {@code NaN}).</li>
 *     <li>Khi cập nhật sai, phương thức ném {@link IllegalArgumentException} trước khi gán nên trạng thái cũ được giữ nguyên.</li>
 * </ul>
 */
public class Student {
    public static final double MIN_SCORE = 0.0;
    public static final double MAX_SCORE = 10.0;

    private final String id;
    private String name;
    private double score;

    /**
     * Khởi tạo đối tượng {@code Student} mới sau khi xác thực toàn bộ dữ liệu đầu vào.
     *
     * @param id    mã sinh viên (không null, không rỗng, không chỉ gồm khoảng trắng)
     * @param name  tên sinh viên (không null, không rỗng, không chỉ gồm khoảng trắng)
     * @param score điểm số thuộc đoạn {@code [0, 10]}
     * @throws IllegalArgumentException nếu bất kỳ tham số nào vi phạm ràng buộc
     */
    public Student(String id, String name, double score) {
        this.id = requireNonBlank(id, "id");
        this.name = requireNonBlank(name, "name");
        this.score = requireValidScore(score);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    /**
     * Cập nhật tên sinh viên. Nếu tên mới không hợp lệ, ném ngoại lệ và giữ nguyên tên cũ.
     *
     * @param name tên mới (không null, không trắng)
     * @throws IllegalArgumentException nếu {@code name} là {@code null} hoặc chỉ chứa khoảng trắng
     */
    public void setName(String name) {
        this.name = requireNonBlank(name, "name");
    }

    public double getScore() {
        return score;
    }

    /**
     * Cập nhật điểm sinh viên trong đoạn {@code [0, 10]}.
     * Nếu điểm mới không hợp lệ, ném ngoại lệ trước khi gán nên điểm hiện tại được giữ nguyên.
     *
     * @param score điểm mới thuộc {@code [0, 10]}
     * @throws IllegalArgumentException nếu {@code score} là {@code NaN} hoặc nằm ngoài {@code [0, 10]}
     */
    public void setScore(double score) {
        this.score = requireValidScore(score);
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Trường '" + fieldName + "' không được null, rỗng hoặc chỉ chứa khoảng trắng.");
        }
        return value.strip();
    }

    private static double requireValidScore(double score) {
        if (Double.isNaN(score) || score < MIN_SCORE || score > MAX_SCORE) {
            throw new IllegalArgumentException(
                    String.format("Điểm (score) phải nằm trong đoạn [%.0f, %.0f], nhận được: %s",
                            MIN_SCORE, MAX_SCORE, score));
        }
        return score;
    }

    @Override
    public String toString() {
        return String.format("Student{id='%s', name='%s', score=%.1f}", id, name, score);
    }
}
