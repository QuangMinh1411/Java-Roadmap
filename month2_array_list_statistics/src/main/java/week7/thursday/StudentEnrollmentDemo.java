package week7.thursday;

import java.util.Locale;

/**
 * Tuần 7 - Thứ Năm: Minh họa quan hệ Hợp thành (Composition — has-a):
 * {@link Student} chứa danh sách {@link Enrollment}; mỗi {@link Enrollment} chứa {@link Course} và điểm;
 * {@link Course} có số tín chỉ dương.
 * <p>
 * Các ca kiểm chứng chính:
 * <ol>
 *     <li>Java (điểm 8, tín chỉ 2) và SQL (điểm 6, tín chỉ 1) -> điểm trung bình có trọng số = {@code 22 / 3}.</li>
 *     <li>Từ chối đăng ký cùng một môn học hai lần (cả cùng tham chiếu lẫn đối tượng {@code Course} mới trùng mã).</li>
 *     <li>Từ chối {@code Course} có số tín chỉ không dương ({@code 0}, {@code -2}) và điểm/tham số không hợp lệ.</li>
 *     <li>Bảo toàn tính đóng gói: danh sách trả về từ {@link Student#getEnrollments()} là bất biến.</li>
 * </ol>
 * <p>
 * Biên dịch và chạy từ thư mục gốc dự án:
 * <pre>
 * mvn -pl month2_array_list_statistics compile
 * java -cp month2_array_list_statistics/target/classes week7.thursday.StudentEnrollmentDemo
 * </pre>
 */
public class StudentEnrollmentDemo {
    private static final double EPSILON = 1e-9;

    public static void main(String[] args) {
        System.out.println("=== 1. ĐĂNG KÝ MÔN HỌC & TÍNH TRUNG BÌNH CÓ TRỌNG SỐ (22/3) ===");
        Course javaCourse = new Course("Java", 2);
        Course sqlCourse = new Course("SQL", 1);

        Student student = new Student("S001", "An");
        student.enroll(javaCourse, 8.0);
        student.enroll(sqlCourse, 6.0);

        for (Enrollment enrollment : student.getEnrollments()) {
            System.out.println("  - " + enrollment);
        }

        double weightedSum = student.getWeightedScoreSum();
        int totalCredits = student.getTotalCredits();
        double average = student.getWeightedAverage();
        double expectedAverage = 22.0 / 3.0;

        System.out.printf(Locale.ROOT,
                "Tổng điểm có trọng số = %.1f | Tổng tín chỉ = %d | Trung bình = %.6f (22/3 = %.6f)%n",
                weightedSum, totalCredits, average, expectedAverage);
        System.out.println("Trạng thái Student: " + student);

        assertEquals(22.0, weightedSum, "Tổng điểm có trọng số phải bằng 22.0");
        if (totalCredits != 3) {
            throw new AssertionError("Tổng tín chỉ phải bằng 3, thực tế: " + totalCredits);
        }
        assertEquals(expectedAverage, average, "Điểm trung bình có trọng số phải bằng 22/3");
        System.out.println("[PASS] Điểm trung bình khớp chính xác 22/3.");

        System.out.println("\n=== 2. TỪ CHỐI ĐĂNG KÝ CÙNG MÔN HAI LẦN ===");
        expectDuplicateRejected(student, javaCourse, 9.5, "Đăng ký lại cùng đối tượng Course 'Java'");
        expectDuplicateRejected(student, new Course("java", 2), 10.0,
                "Đăng ký đối tượng Course mới trùng mã ('java' vs 'Java')");

        if (student.getEnrollments().size() != 2) {
            throw new AssertionError("Số lượng đăng ký phải giữ nguyên là 2, thực tế: "
                    + student.getEnrollments().size());
        }
        assertEquals(expectedAverage, student.getWeightedAverage(),
                "Trung bình vẫn phải giữ nguyên 22/3 sau các lần đăng ký trùng bị từ chối");

        System.out.println("\n=== 3. XÁC THỰC SỐ TÍN CHỈ DƯƠNG & DỮ LIỆU ĐẦU VÀO ===");
        expectIllegalArgument(() -> new Course("Algorithms", 0), "Course có credits = 0");
        expectIllegalArgument(() -> new Course("Algorithms", -2), "Course có credits = -2");
        expectIllegalArgument(() -> new Course("   ", 3), "Course có tên chỉ khoảng trắng");
        expectIllegalArgument(() -> new Enrollment(null, 8.0), "Enrollment có course = null");
        expectIllegalArgument(() -> student.enroll(new Course("OS", 3), -1.0), "Enrollment có score = -1");
        expectIllegalArgument(() -> student.enroll(new Course("OS", 3), 10.5), "Enrollment có score = 10.5");

        System.out.println("\n=== 4. KIỂM TRA TRẠNG THÁI RỖNG & TÍNH ĐÓNG GÓI DANH SÁCH ===");
        Student emptyStudent = new Student("S002", "Bình");
        try {
            emptyStudent.getWeightedAverage();
            throw new AssertionError("Sinh viên chưa đăng ký môn nào phải ném IllegalStateException!");
        } catch (IllegalStateException ex) {
            System.out.println("[PASS - TỪ CHỐI] Tính trung bình khi chưa có môn học -> " + ex.getMessage());
        }

        try {
            student.getEnrollments().add(new Enrollment(javaCourse, 10.0));
            throw new AssertionError("Danh sách trả về từ getEnrollments() phải là bất biến!");
        } catch (UnsupportedOperationException ex) {
            System.out.println("[PASS - ĐÓNG GÓI] Không thể sửa trực tiếp danh sách getEnrollments() từ bên ngoài.");
        }

        System.out.println("\nTất cả ca kiểm thử hợp lệ và ngoại lệ đều khớp kỳ vọng.");
    }

    private static void expectDuplicateRejected(Student student, Course course, double score, String label) {
        try {
            student.enroll(course, score);
            throw new AssertionError("Đáng lẽ phải từ chối đăng ký trùng ở ca: " + label);
        } catch (IllegalArgumentException ex) {
            System.out.printf("[PASS - TỪ CHỐI] %-56s -> %s%n", label, ex.getMessage());
        }
    }

    private static void expectIllegalArgument(Runnable action, String label) {
        try {
            action.run();
            throw new AssertionError("Đáng lẽ phải ném IllegalArgumentException ở ca: " + label);
        } catch (IllegalArgumentException ex) {
            System.out.printf("[PASS - TỪ CHỐI] %-38s -> %s%n", label, ex.getMessage());
        }
    }

    private static void assertEquals(double expected, double actual, String message) {
        if (Math.abs(expected - actual) > EPSILON) {
            throw new AssertionError(message + " (kỳ vọng=" + expected + ", thực tế=" + actual + ")");
        }
    }
}
