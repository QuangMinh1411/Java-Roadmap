package week7.tuesday;

/**
 * Tuần 7 - Thứ Ba: Kiểm chứng xác thực dữ liệu (validation) trong constructor và phương thức cập nhật của {@link Student}.
 * <p>
 * Các ca kiểm thử bắt buộc:
 * <ol>
 *     <li>Cập nhật điểm từ {@code 8} thành {@code -1}: phải thất bại và giữ nguyên điểm {@code 8.0}.</li>
 *     <li>Điểm biên {@code -1}, {@code 0}, {@code 10}, {@code 11} ở cả constructor và {@code setScore}.</li>
 *     <li>{@code id} rỗng ({@code ""}) và {@code id} chỉ chứa khoảng trắng ({@code "   \t "}).</li>
 *     <li>Bổ sung kiểm tra {@code name} rỗng/trắng để xác nhận trạng thái cũ luôn được bảo toàn.</li>
 * </ol>
 * <p>
 * Biên dịch và chạy từ thư mục gốc dự án:
 * <pre>
 * mvn -pl month2_array_list_statistics compile
 * java -cp month2_array_list_statistics/target/classes week7.tuesday.StudentValidationDemo
 * </pre>
 */
public class StudentValidationDemo {
    public static void main(String[] args) {
        System.out.println("=== 1. CẬP NHẬT ĐIỂM TỪ 8 THÀNH -1 PHẢI THẤT BẠI VÀ GIỮ ĐIỂM 8 ===");
        Student s1 = new Student("S1", "An", 8);
        System.out.println("Ban đầu : " + s1);
        testScoreUpdateFailure(s1, -1, 8.0);
        System.out.println("Sau lỗi : " + s1 + " (giữ nguyên điểm 8.0)\n");

        System.out.println("=== 2. KIỂM TRA CÁC GIÁ TRỊ BIÊN ĐIỂM (-1, 0, 10, 11) TRONG CONSTRUCTOR ===");
        testConstructorInvalid("score = -1", "S2", "Bình", -1);
        testConstructorValid("score = 0", "S2", "Bình", 0);
        testConstructorValid("score = 10", "S3", "Chi", 10);
        testConstructorInvalid("score = 11", "S4", "Dũng", 11);
        testConstructorInvalid("score = NaN", "S5", "Hà", Double.NaN);

        System.out.println("\n=== 3. KIỂM TRA CÁC GIÁ TRỊ BIÊN ĐIỂM (-1, 0, 10, 11) KHI CẬP NHẬT ===");
        testScoreUpdateSuccess(s1, 0);
        testScoreUpdateSuccess(s1, 10);
        testScoreUpdateFailure(s1, 11, 10.0);
        testScoreUpdateFailure(s1, -1, 10.0);

        System.out.println("\n=== 4. KIỂM TRA id RỖNG, id CHỈ KHOẢNG TRẮNG VÀ name TRẮNG ===");
        testConstructorInvalid("id rỗng (\"\")", "", "An", 8);
        testConstructorInvalid("id chỉ khoảng trắng (\"   \\t \")", "   \t ", "An", 8);
        testConstructorInvalid("id null", null, "An", 8);
        testConstructorInvalid("name rỗng (\"\")", "S6", "", 8);
        testConstructorInvalid("name chỉ khoảng trắng (\"   \")", "S6", "   ", 8);
        testNameUpdateFailure(s1, "   ", "An");

        System.out.println("\nTất cả ca kiểm thử hợp lệ và ngoại lệ đều khớp kỳ vọng.");
    }

    private static void testConstructorValid(String label, String id, String name, double score) {
        Student created = new Student(id, name, score);
        if (Double.compare(created.getScore(), score) != 0) {
            throw new AssertionError("Điểm khởi tạo không khớp ở ca: " + label);
        }
        System.out.printf("[PASS - HỢP LỆ]    %-34s -> %s%n", label, created);
    }

    private static void testConstructorInvalid(String label, String id, String name, double score) {
        try {
            new Student(id, name, score);
            throw new AssertionError("Đáng lẽ phải ném IllegalArgumentException ở ca: " + label);
        } catch (IllegalArgumentException ex) {
            System.out.printf("[PASS - TỪ CHỐI]   %-34s -> %s%n", label, ex.getMessage());
        }
    }

    private static void testScoreUpdateSuccess(Student student, double newScore) {
        double before = student.getScore();
        student.setScore(newScore);
        if (Double.compare(student.getScore(), newScore) != 0) {
            throw new AssertionError("Cập nhật điểm thất bại cho giá trị hợp lệ: " + newScore);
        }
        System.out.printf("[PASS - CẬP NHẬT]  setScore(%4.1f): %.1f -> %.1f%n", newScore, before, student.getScore());
    }

    private static void testScoreUpdateFailure(Student student, double invalidScore, double expectedRemainingScore) {
        try {
            student.setScore(invalidScore);
            throw new AssertionError("Đáng lẽ phải từ chối setScore(" + invalidScore + ")");
        } catch (IllegalArgumentException ex) {
            if (Double.compare(student.getScore(), expectedRemainingScore) != 0) {
                throw new AssertionError("Điểm bị thay đổi sai sau ngoại lệ! Kỳ vọng "
                        + expectedRemainingScore + ", thực tế " + student.getScore());
            }
            System.out.printf("[PASS - GIỮ NGUYÊN] setScore(%4.1f) bị từ chối (%s) | điểm giữ nguyên = %.1f%n",
                    invalidScore, ex.getMessage(), student.getScore());
        }
    }

    private static void testNameUpdateFailure(Student student, String invalidName, String expectedRemainingName) {
        try {
            student.setName(invalidName);
            throw new AssertionError("Đáng lẽ phải từ chối setName với tên trắng");
        } catch (IllegalArgumentException ex) {
            if (!expectedRemainingName.equals(student.getName())) {
                throw new AssertionError("Tên bị thay đổi sai sau ngoại lệ! Kỳ vọng "
                        + expectedRemainingName + ", thực tế " + student.getName());
            }
            System.out.printf("[PASS - GIỮ NGUYÊN] setName(\"   \") bị từ chối (%s) | tên giữ nguyên = \"%s\"%n",
                    ex.getMessage(), student.getName());
        }
    }
}
