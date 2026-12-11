package week7.gradebook;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Lớp Dịch vụ (Service Layer): {@code GradebookService} điều phối toàn bộ nghiệp vụ sổ điểm
 * giữa tầng giao diện (Menu) và tầng thực thể (Domain: {@link Student}, {@link Course}, {@link Enrollment}).
 * <p>
 * Quy tắc nghiệp vụ được thực thi tập trung tại Service:
 * <ul>
 *     <li>Không cho phép trùng mã sinh viên khi gọi {@link #addStudent(String, String, double)}.</li>
 *     <li>Không cho phép trùng mã môn học khi gọi {@link #addCourse(String, String, int)}.</li>
 *     <li>Chỉ cho phép {@link #enroll(String, String)} khi cả sinh viên và môn học đều tồn tại và chưa đăng ký trùng.</li>
 *     <li>{@link #findStudent(String)} trả về {@link Optional#empty()} khi không tồn tại (ví dụ {@code S999}).</li>
 * </ul>
 */
public class GradebookService {
    private final Map<String, Student> studentsById = new LinkedHashMap<>();
    private final Map<String, Course> coursesByCode = new LinkedHashMap<>();
    private final Set<Enrollment> enrollments = new LinkedHashSet<>();

    /**
     * Thêm sinh viên mới với điểm mặc định {@link Student#MIN_SCORE}.
     */
    public Student addStudent(String id, String name) {
        return addStudent(id, name, Student.MIN_SCORE);
    }

    /**
     * Thêm sinh viên mới vào sổ điểm. Từ chối nếu mã sinh viên đã tồn tại.
     *
     * @param id    mã sinh viên (ví dụ {@code "S001"})
     * @param name  tên sinh viên
     * @param score điểm trong {@code [0, 10]}
     * @return đối tượng {@link Student} vừa được tạo và lưu trữ
     * @throws IllegalArgumentException nếu dữ liệu không hợp lệ hoặc mã sinh viên bị trùng
     */
    public Student addStudent(String id, String name, double score) {
        Student student = new Student(id, name, score);
        if (studentsById.containsKey(student.getId())) {
            throw new IllegalArgumentException(
                    "Từ chối thêm sinh viên: mã '" + student.getId() + "' đã tồn tại trong hệ thống.");
        }
        studentsById.put(student.getId(), student);
        return student;
    }

    /**
     * Thêm môn học mới. Từ chối nếu mã môn học đã tồn tại.
     *
     * @param code    mã môn học (ví dụ {@code "JAVA101"})
     * @param title   tên môn học
     * @param credits số tín chỉ ({@code > 0})
     * @return đối tượng {@link Course} vừa được tạo và lưu trữ
     * @throws IllegalArgumentException nếu dữ liệu không hợp lệ hoặc mã môn học bị trùng
     */
    public Course addCourse(String code, String title, int credits) {
        Course course = new Course(code, title, credits);
        if (coursesByCode.containsKey(course.getCode())) {
            throw new IllegalArgumentException(
                    "Từ chối thêm môn học: mã '" + course.getCode() + "' đã tồn tại trong hệ thống.");
        }
        coursesByCode.put(course.getCode(), course);
        return course;
    }

    /**
     * Đăng ký sinh viên vào môn học.
     *
     * @param studentId  mã sinh viên đã tồn tại
     * @param courseCode mã môn học đã tồn tại
     * @return đối tượng {@link Enrollment} vừa tạo
     * @throws IllegalArgumentException nếu dữ liệu trống/null, sinh viên hoặc môn học không tồn tại, hoặc đã đăng ký trước đó
     */
    public Enrollment enroll(String studentId, String courseCode) {
        if (studentId == null || studentId.isBlank()) {
            throw new IllegalArgumentException(
                    "Không thể đăng ký: mã sinh viên không được null hoặc chỉ chứa khoảng trắng.");
        }
        if (courseCode == null || courseCode.isBlank()) {
            throw new IllegalArgumentException(
                    "Không thể đăng ký: mã môn học không được null hoặc chỉ chứa khoảng trắng.");
        }

        String normalizedStudentId = Student.normalizeId(studentId);
        Student student = findStudent(normalizedStudentId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Không thể đăng ký: không tìm thấy sinh viên mã '" + normalizedStudentId + "'."));

        String normalizedCourseCode = Course.normalizeCode(courseCode);
        Course course = findCourse(normalizedCourseCode)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Không thể đăng ký: không tìm thấy môn học mã '" + normalizedCourseCode + "'."));

        Enrollment enrollment = new Enrollment(student, course, LocalDate.now());
        if (!enrollments.add(enrollment)) {
            throw new IllegalArgumentException(
                    "Sinh viên '" + student.getId() + "' đã đăng ký môn '" + course.getCode() + "' trước đó.");
        }
        return enrollment;
    }

    /**
     * Tìm sinh viên theo mã. Trả về {@link Optional#empty()} nếu mã rỗng/null hoặc không tìm thấy.
     *
     * @param id mã sinh viên cần tìm (ví dụ {@code "S001"} hoặc {@code "S999"})
     * @return {@link Optional} chứa {@link Student} nếu tồn tại, ngược lại {@link Optional#empty()}
     */
    public Optional<Student> findStudent(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(studentsById.get(Student.normalizeId(id)));
    }

    /**
     * Tìm môn học theo mã. Trả về {@link Optional#empty()} nếu mã rỗng/null hoặc không tìm thấy.
     */
    public Optional<Course> findCourse(String code) {
        if (code == null || code.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(coursesByCode.get(Course.normalizeCode(code)));
    }

    /** Trả về bản sao bất biến danh sách sinh viên (bảo vệ tính đóng gói của Service). */
    public List<Student> listStudents() {
        return List.copyOf(studentsById.values());
    }

    /** Trả về bản sao bất biến danh sách môn học. */
    public List<Course> listCourses() {
        return List.copyOf(coursesByCode.values());
    }

    /** Trả về bản sao bất biến danh sách đăng ký môn học. */
    public List<Enrollment> listEnrollments() {
        return List.copyOf(enrollments);
    }
}
