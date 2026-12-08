package week7.wednesday;

/**
 * Tuần 7 - Thứ Tư: Minh họa {@code static counter} cấp mã {@code S001}, {@code S002},
 * {@code final id} bất biến sau khi tạo, và {@code name} độc lập giữa từng đối tượng {@link Student}.
 * <p>
 * Biên dịch và chạy từ thư mục gốc dự án:
 * <pre>
 * mvn -pl month2_array_list_statistics compile
 * java -cp month2_array_list_statistics/target/classes week7.wednesday.StaticCounterStudentDemo
 * </pre>
 */
public class StaticCounterStudentDemo {
    public static void main(String[] args) {
        System.out.println("=== 1. TẠO HAI STUDENT BẰNG STATIC COUNTER ===");
        System.out.println("Số sinh viên trước khi tạo (Student.getCreatedCount()): " + Student.getCreatedCount());

        Student s1 = new Student("An", 8.0);
        Student s2 = new Student("Bình", 6.0);

        printStudent("s1", s1);
        printStudent("s2", s2);
        System.out.println("Tổng số sinh viên đã tạo (Student.getCreatedCount()): " + Student.getCreatedCount());

        verifyStudent(s1, "S001", "An", 8.0);
        verifyStudent(s2, "S002", "Bình", 6.0);
        if (Student.getCreatedCount() != 2) {
            throw new AssertionError("Static counter phải bằng 2, thực tế: " + Student.getCreatedCount());
        }

        System.out.println("\n=== 2. KIỂM CHỨNG KHỞI TẠO LỖI KHÔNG LÀM NHẢY STATIC COUNTER ===");
        try {
            new Student("   ", 7.0);
            throw new AssertionError("Đáng lẽ phải từ chối tên trắng!");
        } catch (IllegalArgumentException ex) {
            System.out.println("[PASS - TỪ CHỐI] Khởi tạo tên trắng bị chặn: " + ex.getMessage());
            System.out.println("Student.getCreatedCount() vẫn giữ nguyên = " + Student.getCreatedCount());
            if (Student.getCreatedCount() != 2) {
                throw new AssertionError("Counter bị tăng nhầm khi khởi tạo thất bại!");
            }
        }

        System.out.println("\n=== 3. ĐỔI TÊN S001 VÀ KIỂM CHỨNG S002 KHÔNG BỊ ẢNH HƯỞNG ===");
        s1.setName("An Trần");

        printStudent("s1", s1);
        printStudent("s2", s2);

        verifyStudent(s1, "S001", "An Trần", 8.0);
        verifyStudent(s2, "S002", "Bình", 6.0);

        System.out.println("""

                === 4. GIẢI THÍCH & GIỚI HẠN ===
                - Vì sao đổi tên S001 không ảnh hưởng S002:
                  + 'name' là biến thực thể (instance variable), mỗi đối tượng s1 và s2 có vùng nhớ riêng trên Heap.
                  + s1.setName("An Trần") chỉ cập nhật 'this.name' trên vùng nhớ của s1; vùng nhớ của s2 không đổi.
                  + 'id' được khai báo 'private final String id' và không có setter nên S001/S002 cố định suốt vòng đời đối tượng.
                - Giới hạn của 'static counter' khi khởi động lại ứng dụng:
                  + 'counter' chỉ tồn tại trong bộ nhớ RAM của tiến trình JVM hiện tại.
                  + Khi tắt và chạy lại chương trình, lớp Student được nạp mới nên 'counter' reset về 0 -> lại sinh S001, S002.
                  + Nếu dữ liệu đã lưu xuống file/CSDL, lần chạy sau sẽ sinh trùng mã S001, S002 với bản ghi cũ.
                """);
    }

    private static void printStudent(String label, Student student) {
        System.out.printf("%-2s -> %-44s [identityHash=0x%08x]%n",
                label, student, System.identityHashCode(student));
    }

    private static void verifyStudent(Student student, String expectedId, String expectedName, double expectedScore) {
        if (!expectedId.equals(student.getId())
                || !expectedName.equals(student.getName())
                || Double.compare(expectedScore, student.getScore()) != 0) {
            throw new AssertionError("Trạng thái đối tượng không khớp kỳ vọng: " + student);
        }
    }
}
