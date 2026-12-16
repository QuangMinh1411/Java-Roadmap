package week8.review.GradeBook;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import week7.thursday.Course;
import week7.thursday.Enrollment;
import week7.thursday.Student;

public final class WeightedGradebook {
    private final Map<String, Student> studentsById = new LinkedHashMap<>();
    private final Map<String, Course> coursesByCode = new LinkedHashMap<>();

    public void addStudent(String id, String name) {
        Student student = new Student(normalizeStudentId(id), name);
        if (studentsById.putIfAbsent(student.getId(), student) != null) {
            throw new IllegalArgumentException("Trùng mã sinh viên " + student.getId());
        }
    }

    public void addCourse(String code, String name, int weight) {
        Course course = new Course(code, name, weight);
        if (coursesByCode.putIfAbsent(course.getCode(), course) != null) {
            throw new IllegalArgumentException("Trùng mã môn học " + course.getCode());
        }
    }

    public List<Course> listCourses() {
        return List.copyOf(coursesByCode.values());
    }

    public void addScore(String studentId, String courseCode, double score) {
        Student student = requireStudent(studentId);
        String code = Course.normalizeCode(courseCode);
        Course course = coursesByCode.get(code);
        if (course == null) {
            throw new IllegalArgumentException("Không tìm thấy môn học " + code);
        }
        student.enroll(course, score);
    }

    /** Tính trung bình có trọng số khi sinh viên đã có điểm ở tất cả các môn. */
    public double weightedAverage(String studentId) {
        return divideByWeight(weightedTotal(requireStudent(studentId)), totalWeight());
    }

    public GradingPolicy.Level classify(String studentId, GradingPolicy policy) {
        return Objects.requireNonNull(policy, "Cần cung cấp policy xếp loại.")
                .classify(weightedAverage(studentId));
    }

    /** Xếp điểm giảm dần rồi theo mã tăng dần. Báo lỗi nếu sinh viên nào còn thiếu điểm. */
    public List<RankedStudent> ranking() {
        long weight = totalWeight();
        // Tất cả sinh viên có cùng mẫu số, nên so sánh tử số trước khi chuyển sang double.
        return studentsById.values().stream()
                .map(student -> new WeightedTotal(student, weightedTotal(student)))
                .sorted(Comparator.comparing(WeightedTotal::points).reversed()
                        .thenComparing(total -> total.student().getId()))
                .map(total -> new RankedStudent(total.student().getId(), total.student().getName(),
                        divideByWeight(total.points(), weight)))
                .toList();
    }

    private BigDecimal weightedTotal(Student student) {
        if (coursesByCode.isEmpty()) {
            throw new IllegalStateException("Sổ điểm chưa có môn học.");
        }
        List<Enrollment> enrollments = student.getEnrollments();
        if (enrollments.size() < coursesByCode.size()) {
            for (Course course : coursesByCode.values()) {
                if (!student.isEnrolledIn(course)) {
                    throw new IllegalStateException("Sinh viên " + student.getId()
                            + " thiếu điểm môn " + course.getCode());
                }
            }
        }

        BigDecimal total = BigDecimal.ZERO;
        for (Enrollment enrollment : enrollments) {
            BigDecimal score = BigDecimal.valueOf(enrollment.getScore());
            BigDecimal weight = BigDecimal.valueOf(enrollment.getCourse().getCredits());
            total = total.add(score.multiply(weight));
        }
        return total;
    }

    private long totalWeight() {
        return coursesByCode.values().stream().mapToLong(Course::getCredits).sum();
    }

    private static double divideByWeight(BigDecimal total, long weight) {
        return total.divide(BigDecimal.valueOf(weight), MathContext.DECIMAL128).doubleValue();
    }

    private Student requireStudent(String id) {
        String normalizedId = normalizeStudentId(id);
        Student student = studentsById.get(normalizedId);
        if (student == null) {
            throw new IllegalArgumentException("Không tìm thấy sinh viên " + normalizedId);
        }
        return student;
    }

    private static String normalizeStudentId(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Mã sinh viên không được để trống.");
        }
        return id.strip().toUpperCase(Locale.ROOT);
    }

    public record RankedStudent(String id, String name, double weightedAverage) {}

    private record WeightedTotal(Student student, BigDecimal points) {}
}
