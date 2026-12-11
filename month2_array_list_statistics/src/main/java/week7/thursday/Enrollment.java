package week7.thursday;

import java.util.Locale;
import java.util.Objects;

/**
 * Thực thể Domain: {@code Enrollment} áp dụng quan hệ Hợp thành (Composition — has-a, Chương 8 Mục 8.13)
 * để gắn một đối tượng {@link Course} với điểm số của sinh viên ở môn học đó.
 */
public class Enrollment {
    public static final double MIN_SCORE = 0.0;
    public static final double MAX_SCORE = 10.0;

    private final Course course;
    private double score;

    /**
     * Khởi tạo một lượt đăng ký môn học kèm điểm số.
     *
     * @param course môn học được đăng ký (không được {@code null})
     * @param score  điểm số nằm trong đoạn {@code [0.0, 10.0]}
     * @throws IllegalArgumentException nếu {@code course == null} hoặc {@code score} ngoài {@code [0.0, 10.0]}
     */
    public Enrollment(Course course, double score) {
        if (course == null) {
            throw new IllegalArgumentException("Môn học (course) trong Enrollment không được null.");
        }
        this.course = course;
        this.score = requireValidScore(score);
    }

    public Course getCourse() {
        return course;
    }

    public double getScore() {
        return score;
    }

    /**
     * Cập nhật điểm số sau khi xác thực; giữ nguyên điểm cũ nếu dữ liệu mới không hợp lệ.
     *
     * @param score điểm mới trong đoạn {@code [0.0, 10.0]}
     */
    public void setScore(double score) {
        this.score = requireValidScore(score);
    }

    /**
     * Tính tích điểm có trọng số của lượt đăng ký: {@code score * course.getCredits()}.
     */
    public double getWeightedScore() {
        return score * course.getCredits();
    }

    private static double requireValidScore(double score) {
        if (!Double.isFinite(score) || score < MIN_SCORE || score > MAX_SCORE) {
            throw new IllegalArgumentException(
                    String.format(Locale.ROOT,
                            "Điểm (score) phải là số hữu hạn trong đoạn [%.0f, %.0f], nhận được: %s",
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
        Enrollment other = (Enrollment) o;
        return course.equals(other.course);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(course);
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT,
                "Enrollment{course='%s' (%d tín chỉ), score=%.1f, weighted=%.1f}",
                course.getName(), course.getCredits(), score, getWeightedScore());
    }
}
