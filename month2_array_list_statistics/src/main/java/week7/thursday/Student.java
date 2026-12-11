package week7.thursday;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Thực thể Domain: {@code Student} sử dụng quan hệ Hợp thành (Composition — has-a, Chương 8 Mục 8.13)
 * để quản lý danh sách các {@link Enrollment} (mỗi lượt đăng ký chứa một {@link Course} và điểm).
 * <p>
 * Các quy tắc nghiệp vụ & bất biến được bảo vệ:
 * <ul>
 *     <li>Từ chối đăng ký trùng cùng một môn học hai lần (dựa trên {@link Course#equals(Object)}).</li>
 *     <li>Bảo vệ tính đóng gói bằng cách trả về bản sao bất biến từ {@link #getEnrollments()}.</li>
 *     <li>Tính điểm trung bình có trọng số theo tín chỉ:
 *         {@code sum(score * credits) / sum(credits)}.</li>
 * </ul>
 */
public class Student {
    private final String id;
    private String name;
    private final List<Enrollment> enrollments = new ArrayList<>();

    /**
     * Khởi tạo sinh viên mới với danh sách đăng ký môn học rỗng.
     *
     * @param id   mã sinh viên (không null, không trắng)
     * @param name tên sinh viên (không null, không trắng)
     */
    public Student(String id, String name) {
        this.id = requireNonBlank(id, "id");
        this.name = requireNonBlank(name, "name");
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

    /**
     * Đăng ký một môn học kèm điểm số cho sinh viên.
     *
     * @param course môn học cần đăng ký (không null)
     * @param score  điểm số trong đoạn {@code [0.0, 10.0]}
     * @return đối tượng {@link Enrollment} vừa được thêm vào danh sách
     * @throws IllegalArgumentException nếu tham số không hợp lệ hoặc sinh viên đã đăng ký môn này trước đó
     */
    public Enrollment enroll(Course course, double score) {
        return enroll(new Enrollment(course, score));
    }

    /**
     * Thêm một {@link Enrollment} vào sinh viên. Từ chối nếu môn học đã được đăng ký trước đó.
     *
     * @param enrollment đối tượng đăng ký (không null)
     * @return chính đối tượng {@link Enrollment} sau khi thêm thành công
     * @throws IllegalArgumentException nếu {@code enrollment == null} hoặc môn học đã tồn tại
     */
    public Enrollment enroll(Enrollment enrollment) {
        if (enrollment == null) {
            throw new IllegalArgumentException("Enrollment không được null.");
        }
        Course course = enrollment.getCourse();
        if (isEnrolledIn(course)) {
            throw new IllegalArgumentException(
                    String.format("Sinh viên '%s' (%s) đã đăng ký môn '%s' (mã '%s') rồi; từ chối đăng ký hai lần.",
                            name, id, course.getName(), course.getCode()));
        }
        enrollments.add(enrollment);
        return enrollment;
    }

    /**
     * Kiểm tra sinh viên đã đăng ký môn học tương ứng hay chưa.
     */
    public boolean isEnrolledIn(Course course) {
        if (course == null) {
            return false;
        }
        for (Enrollment existing : enrollments) {
            if (existing.getCourse().equals(course)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Trả về bản sao bất biến danh sách đăng ký môn học để ngăn mã bên ngoài sửa trực tiếp
     * và vượt qua quy tắc chặn đăng ký trùng môn.
     */
    public List<Enrollment> getEnrollments() {
        return List.copyOf(enrollments);
    }

    /**
     * Tổng số tín chỉ của tất cả môn học sinh viên đã đăng ký.
     */
    public int getTotalCredits() {
        int totalCredits = 0;
        for (Enrollment enrollment : enrollments) {
            totalCredits += enrollment.getCourse().getCredits();
        }
        return totalCredits;
    }

    /**
     * Tổng điểm có trọng số: {@code sum(score * credits)}.
     */
    public double getWeightedScoreSum() {
        double weightedSum = 0.0;
        for (Enrollment enrollment : enrollments) {
            weightedSum += enrollment.getWeightedScore();
        }
        return weightedSum;
    }

    /**
     * Tính điểm trung bình có trọng số theo tín chỉ: {@code sum(score * credits) / sum(credits)}.
     *
     * @return điểm trung bình có trọng số (ví dụ Java 8/2 tín chỉ và SQL 6/1 tín chỉ -> {@code 22.0 / 3.0})
     * @throws IllegalStateException nếu sinh viên chưa đăng ký môn học nào
     */
    public double getWeightedAverage() {
        int totalCredits = getTotalCredits();
        if (totalCredits == 0) {
            throw new IllegalStateException(
                    "Sinh viên '" + name + "' (" + id + ") chưa đăng ký môn học nào để tính điểm trung bình.");
        }
        return getWeightedScoreSum() / totalCredits;
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Trường '" + fieldName + "' của Student không được null, rỗng hoặc chỉ chứa khoảng trắng.");
        }
        return value.strip();
    }

    @Override
    public String toString() {
        String averageDisplay = enrollments.isEmpty()
                ? "N/A"
                : String.format(Locale.ROOT, "%.4f", getWeightedAverage());
        return String.format(Locale.ROOT,
                "Student{id='%s', name='%s', courses=%d, totalCredits=%d, weightedAverage=%s}",
                id, name, enrollments.size(), getTotalCredits(), averageDisplay);
    }
}
