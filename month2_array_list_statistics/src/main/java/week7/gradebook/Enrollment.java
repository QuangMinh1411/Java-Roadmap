package week7.gradebook;

import java.time.LocalDate;
import java.util.Locale;
import java.util.Objects;

/**
 * Thực thể Domain: {@code Enrollment} áp dụng quan hệ Hợp thành (Composition — has-a, Chương 8 Mục 8.13)
 * để liên kết một đối tượng {@link Student} với một đối tượng {@link Course} và ngày đăng ký.
 * <p>
 * Định danh tự nhiên của một lượt đăng ký là cặp {@code (student, course)}.
 */
public class Enrollment {
    private final Student student;
    private final Course course;
    private final LocalDate enrolledDate;

    public Enrollment(Student student, Course course, LocalDate enrolledDate) {
        if (student == null) {
            throw new IllegalArgumentException("Sinh viên (student) trong Enrollment không được null.");
        }
        if (course == null) {
            throw new IllegalArgumentException("Môn học (course) trong Enrollment không được null.");
        }
        if (enrolledDate == null) {
            throw new IllegalArgumentException("Ngày đăng ký (enrolledDate) không được null.");
        }
        this.student = student;
        this.course = course;
        this.enrolledDate = enrolledDate;
    }

    public Student getStudent() {
        return student;
    }

    public Course getCourse() {
        return course;
    }

    public LocalDate getEnrolledDate() {
        return enrolledDate;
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
        return student.equals(other.student) && course.equals(other.course);
    }

    @Override
    public int hashCode() {
        return Objects.hash(student, course);
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT, "Enrollment{student=%s (%s), course=%s (%s), date=%s}",
                student.getId(), student.getName(), course.getCode(), course.getTitle(), enrolledDate);
    }
}
