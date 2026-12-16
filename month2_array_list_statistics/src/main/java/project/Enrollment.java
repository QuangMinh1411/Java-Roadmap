package project;

import java.util.Objects;
import java.util.OptionalDouble;
import week7.thursday.Course;

/** Một đăng ký bất biến. Điểm 0 khác với trạng thái chưa có điểm. */
public record Enrollment(Student student, Course course, OptionalDouble score) {
    public Enrollment {
        Objects.requireNonNull(student);
        Objects.requireNonNull(course);
        Objects.requireNonNull(score);
        if (score.isPresent()) {
            double value = score.getAsDouble();
            if (!Double.isFinite(value) || value < 0 || value > 10) {
                throw new IllegalArgumentException("Điểm phải hữu hạn và thuộc [0, 10].");
            }
        }
    }
}
