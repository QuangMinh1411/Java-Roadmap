package week7.wednesday;

/**
 * Lớp {@code Student} minh họa sự kết hợp giữa:
 * <ul>
 *     <li>Biến lớp {@code static} ({@code counter}): dùng chung ở mức lớp để tự động cấp mã {@code S001}, {@code S002}, ...</li>
 *     <li>Biến thực thể {@code final} ({@code id}): cố định ngay khi khởi tạo và không thể gán lại sau đó.</li>
 *     <li>Biến thực thể thông thường ({@code name}, {@code score}): thuộc riêng từng đối tượng trên Heap.</li>
 * </ul>
 */
public class Student {
    public static final double MIN_SCORE = 0.0;
    public static final double MAX_SCORE = 10.0;

    /** Bộ đếm tĩnh gắn với lớp Student (chỉ tồn tại trong bộ nhớ JVM hiện tại). */
    private static int counter = 0;

    /** Mã sinh viên bất biến sau khi đối tượng được khởi tạo. */
    private final String id;
    /** Tên sinh viên thuộc vùng trạng thái riêng của từng đối tượng. */
    private String name;
    /** Điểm số thuộc vùng trạng thái riêng của từng đối tượng. */
    private double score;

    /**
     * Khởi tạo sinh viên với điểm mặc định {@code 0.0} (ủy quyền hàm tạo qua {@code this(...)}).
     *
     * @param name tên sinh viên (không null, không trắng)
     */
    public Student(String name) {
        this(name, 0.0);
    }

    /**
     * Khởi tạo sinh viên mới và tự động sinh mã {@code S001}, {@code S002}, ... từ {@code static counter}.
     * <p>
     * Toàn bộ tham số được xác thực <em>trước</em> khi tăng {@code counter} để tránh nhảy số nếu khởi tạo thất bại.
     *
     * @param name  tên sinh viên (không null, không trắng)
     * @param score điểm số thuộc đoạn {@code [0.0, 10.0]}
     * @throws IllegalArgumentException nếu {@code name} trắng hoặc {@code score} ngoài {@code [0.0, 10.0]}
     */
    public Student(String name, double score) {
        String validName = requireNonBlank(name, "name");
        double validScore = requireValidScore(score);

        this.id = nextId();
        this.name = validName;
        this.score = validScore;
    }

    private static String nextId() {
        counter++;
        return String.format("S%03d", counter);
    }

    /**
     * Trả về tổng số đối tượng {@code Student} đã được khởi tạo thành công trong phiên chạy JVM hiện tại.
     */
    public static int getCreatedCount() {
        return counter;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    /**
     * Đổi tên cho riêng đối tượng hiện tại ({@code this}); không ảnh hưởng các đối tượng {@code Student} khác.
     *
     * @param name tên mới (không null, không trắng)
     */
    public void setName(String name) {
        this.name = requireNonBlank(name, "name");
    }

    public double getScore() {
        return score;
    }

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
