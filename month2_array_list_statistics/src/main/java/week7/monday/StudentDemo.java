package week7.monday;

/**
 * Tuần 7 - Thứ Hai: Lớp điều khiển (Driver Class) minh họa hai instance {@link Student} độc lập.
 * <p>
 * Nội dung kiểm chứng:
 * <ul>
 *     <li>Tạo hai đối tượng riêng biệt bằng từ khóa {@code new}: {@code S1/An/8} và {@code S2/Bình/6}.</li>
 *     <li>Hiển thị trạng thái ban đầu của từng đối tượng.</li>
 *     <li>Thay đổi tên của {@code s1} thông qua {@link Student#setName(String)}.</li>
 *     <li>Hiển thị lại và xác minh {@code s1} đổi tên nhưng {@code s2} vẫn giữ nguyên tên {@code "Bình"}.</li>
 * </ul>
 * <p>
 * Biên dịch và chạy từ thư mục gốc dự án:
 * <pre>
 * mvn -pl month2_array_list_statistics compile
 * java -cp month2_array_list_statistics/target/classes week7.monday.StudentDemo
 * </pre>
 */
public class StudentDemo {
    public static void main(String[] args) {
        // 1. Tạo hai đối tượng Student riêng biệt trên Heap bằng từ khóa new
        Student s1 = new Student("S1", "An", 8);
        Student s2 = new Student("S2", "Bình", 6);

        System.out.println("=== TRẠNG THÁI BAN ĐẦU ===");
        printStudent("s1", s1);
        printStudent("s2", s2);
        System.out.printf("s1 == s2 ? %b (hai đối tượng độc lập trên Heap)%n", s1 == s2);

        // 2. Thay đổi tên của đối tượng s1
        System.out.println("\n=== THAY ĐỔI TÊN CỦA s1 (\"An\" -> \"An Nguyễn\") ===");
        s1.setName("An Nguyễn");

        // 3. Hiển thị lại từng đối tượng sau khi thay đổi tên s1
        System.out.println("\n=== TRẠNG THÁI SAU KHI ĐỔI TÊN s1 ===");
        printStudent("s1", s1);
        printStudent("s2", s2);

        // 4. Kiểm chứng rõ ràng trạng thái hai vùng nhớ độc lập
        verifyState(s1, "S1", "An Nguyễn", 8.0);
        verifyState(s2, "S2", "Bình", 6.0);
        if (s1 == s2) {
            throw new AssertionError("s1 và s2 phải là hai đối tượng riêng biệt!");
        }

        System.out.println("\nKết luận: Thay đổi s1.setName(...) chỉ cập nhật vùng trạng thái của s1; "
                + "s2 vẫn giữ nguyên tên \"" + s2.getName() + "\".");
    }

    private static void printStudent(String variableName, Student student) {
        System.out.printf("%-2s -> %-42s [identityHash=0x%08x]%n",
                variableName, student, System.identityHashCode(student));
    }

    private static void verifyState(Student student, String expectedId, String expectedName, double expectedScore) {
        if (!expectedId.equals(student.getId())
                || !expectedName.equals(student.getName())
                || Double.compare(expectedScore, student.getScore()) != 0) {
            throw new AssertionError("Trạng thái đối tượng không khớp kỳ vọng: " + student);
        }
    }
}
