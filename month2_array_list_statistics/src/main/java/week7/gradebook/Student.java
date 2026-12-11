package week7.gradebook;

import java.util.Locale;
import java.util.Objects;

/**
 * Thực thể Domain: {@code Student} đại diện cho một sinh viên trong sổ điểm.
 * <p>
 * Tự bảo vệ các bất biến dữ liệu của chính mình:
 * <ul>
 *     <li>{@code id} không rỗng/trắng, chuẩn hóa viết hoa và bất biến ({@code final}).</li>
 *     <li>{@code name} không rỗng/trắng.</li>
 *     <li>{@code score} nằm trong đoạn {@code [0.0, 10.0]}.</li>
 * </ul>
 */
public class Student {
    public static final double MIN_SCORE = 0.0;
    public static final double MAX_SCORE = 10.0;

    private final String id;
    private String name;
    private double score;

    public Student(String id, String name) {
        this(id, name, MIN_SCORE);
    }

    public Student(String id, String name, double score) {
        this.id = normalizeId(id);
        this.name = requireNonBlank(name, "name");
        this.score = requireValidScore(score);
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

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = requireValidScore(score);
    }

    /**
     * Chuẩn hóa mã sinh viên (bỏ khoảng trắng hai đầu, viết hoa theo {@link Locale#ROOT}).
     */
    public static String normalizeId(String id) {
        return requireNonBlank(id, "id").toUpperCase(Locale.ROOT);
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Trường '" + fieldName + "' của Student không được null hoặc chỉ chứa khoảng trắng.");
        }
        return value.strip();
    }

    private static double requireValidScore(double score) {
        if (!Double.isFinite(score) || score < MIN_SCORE || score > MAX_SCORE) {
            throw new IllegalArgumentException(
                    String.format(Locale.ROOT,
                            "Điểm (score) phải nằm trong đoạn [%.0f, %.0f], nhận được: %s",
                            MIN_SCORE, MAX_SCORE, score));
        }
        return score == 0.0 ? 0.0 : score;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Student other = (Student) o;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT, "Student{id='%s', name='%s', score=%.1f}", id, name, score);
    }
}
