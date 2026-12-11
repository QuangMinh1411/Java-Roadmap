package week7.gradebook;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Tầng Giao diện (Menu Layer): {@code GradebookMenuApp} chỉ nhận lệnh người dùng,
 * gọi trực tiếp các phương thức của {@link GradebookService} và hiển thị kết quả/thông báo lỗi.
 * <p>
 * Menu <strong>không</strong> tự tạo đối tượng Domain ({@code new Student}, {@code new Course}, {@code new Enrollment})
 * và <strong>không</strong> tự quản lý cấu trúc dữ liệu lưu trữ.
 * <p>
 * Cách chạy từ thư mục gốc dự án:
 * <pre>
 * mvn -pl month2_array_list_statistics compile
 * # Chạy kịch bản tự động đi qua chính vòng lặp menu (mặc định):
 * java -cp month2_array_list_statistics/target/classes week7.gradebook.GradebookMenuApp
 * # Chạy chế độ tương tác từ bàn phím:
 * java -cp month2_array_list_statistics/target/classes week7.gradebook.GradebookMenuApp --interactive
 * </pre>
 */
public class GradebookMenuApp {
    private final GradebookService service;

    public GradebookMenuApp(GradebookService service) {
        if (service == null) {
            throw new IllegalArgumentException("GradebookService không được null.");
        }
        this.service = service;
    }

    public static void main(String[] args) {
        GradebookService service = new GradebookService();
        GradebookMenuApp app = new GradebookMenuApp(service);

        if (args != null && args.length > 0 && "--interactive".equalsIgnoreCase(args[0])) {
            try (Scanner scanner = new Scanner(System.in)) {
                app.runMenu(scanner, false);
            }
        } else {
            runAutomatedMenuScenario(app, service);
        }
    }

    /**
     * Chạy kịch bản kiểm chứng đi qua chính vòng lặp {@link #runMenu(Scanner, boolean)}:
     * <ul>
     *     <li>Thêm S001 lần 1 -> thành công; thêm S001 lần 2 -> bị từ chối.</li>
     *     <li>Thêm S002 và môn học JAVA101 -> thành công.</li>
     *     <li>Enroll S001 vào JAVA101 -> thành công; enroll S999 -> báo không có sinh viên.</li>
     *     <li>Tìm S001 -> có kết quả; tìm S999 -> báo không có.</li>
     * </ul>
     */
    private static void runAutomatedMenuScenario(GradebookMenuApp app, GradebookService service) {
        System.out.println("=== CHẠY KỊCH BẢN MENU -> SERVICE -> DOMAIN ===");
        String scriptedInput = String.join("\n",
                "1", "S001", "An", "8.5",            // Thêm S001 lần 1 (hợp lệ)
                "1", "S001", "An Trùng", "9.0",      // Thêm S001 lần 2 (PHẢI BỊ TỪ CHỐI)
                "1", "S002", "Bình", "7.0",          // Thêm S002 (hợp lệ)
                "2", "JAVA101", "Lập trình Java", "3", // Thêm môn học JAVA101
                "3", "S001", "JAVA101",              // Enroll S001 vào JAVA101 (hợp lệ)
                "3", "S001", "JAVA101",              // Enroll trùng (bị từ chối)
                "3", "S999", "JAVA101",              // Enroll sinh viên không tồn tại (bị từ chối)
                "4", "S001",                         // Tìm S001 (tồn tại)
                "4", "S999",                         // Tìm S999 (PHẢI BÁO KHÔNG CÓ)
                "5",                                 // Xem tổng quan danh sách
                "0"                                  // Thoát
        );

        try (Scanner scanner = new Scanner(scriptedInput)) {
            app.runMenu(scanner, true);
        }

        // Tự động kiểm chứng hậu điều kiện thông qua GradebookService
        Optional<Student> s001 = service.findStudent("S001");
        if (s001.isEmpty() || !"An".equals(s001.get().getName())) {
            throw new AssertionError("S001 phải tồn tại và giữ nguyên tên ban đầu 'An' (không bị ghi đè)!");
        }
        if (service.findStudent("S999").isPresent()) {
            throw new AssertionError("S999 không được tồn tại trong hệ thống!");
        }
        if (service.listStudents().size() != 2) {
            throw new AssertionError("Hệ thống phải có đúng 2 sinh viên (S001, S002), thực tế: "
                    + service.listStudents().size());
        }
        if (service.listCourses().size() != 1 || service.listEnrollments().size() != 1) {
            throw new AssertionError("Hệ thống phải có đúng 1 môn học và 1 lượt đăng ký hợp lệ!");
        }

        System.out.println("\n[PASS] Kiểm chứng hoàn tất: S001 thêm lần 2 bị từ chối, tìm S999 báo không có, "
                + "toàn bộ thao tác đi theo luồng Menu -> GradebookService -> Domain.");
    }

    /**
     * Vòng lặp menu chính — mọi thao tác nghiệp vụ đều ủy quyền cho {@link GradebookService}.
     *
     * @param scanner   nguồn đọc lệnh (không được {@code null})
     * @param echoInput in lại giá trị nhập khi chạy kịch bản tự động để dễ theo dõi
     * @throws IllegalArgumentException nếu {@code scanner} là {@code null}
     */
    public void runMenu(Scanner scanner, boolean echoInput) {
        if (scanner == null) {
            throw new IllegalArgumentException("Scanner không được null.");
        }

        boolean running = true;
        while (running) {
            printMenu();
            String choice = readLine(scanner, "Chọn chức năng (0-5): ", echoInput);
            if (choice == null) {
                break;
            }
            switch (choice) {
                case "1" -> running = handleAddStudent(scanner, echoInput);
                case "2" -> running = handleAddCourse(scanner, echoInput);
                case "3" -> running = handleEnroll(scanner, echoInput);
                case "4" -> running = handleFindStudent(scanner, echoInput);
                case "5" -> handleSummary();
                case "0" -> {
                    System.out.println("Thoát menu sổ điểm.");
                    running = false;
                }
                default -> System.out.println("[LỖI MENU] Lựa chọn không hợp lệ: '" + choice + "'.");
            }
        }
    }

    private void printMenu() {
        System.out.println("""

                --- MENU GRADEBOOK (Chỉ gọi GradebookService) ---
                1. Thêm sinh viên (addStudent)
                2. Thêm môn học   (addCourse)
                3. Đăng ký môn    (enroll)
                4. Tìm sinh viên  (findStudent)
                5. Xem danh sách tổng quan
                0. Thoát""");
    }

    private boolean handleAddStudent(Scanner scanner, boolean echoInput) {
        String id = readLine(scanner, "  Nhập mã sinh viên: ", echoInput);
        if (id == null) {
            return false;
        }
        String name = readLine(scanner, "  Nhập tên sinh viên: ", echoInput);
        if (name == null) {
            return false;
        }
        String rawScore = readLine(scanner, "  Nhập điểm [0-10]: ", echoInput);
        if (rawScore == null) {
            return false;
        }

        try {
            double score = Double.parseDouble(rawScore);
            Student added = service.addStudent(id, name, score);
            System.out.println("  [OK] Đã thêm: " + added);
        } catch (NumberFormatException ex) {
            System.out.println("  [TỪ CHỐI] Điểm không phải số hợp lệ: '" + rawScore + "'.");
        } catch (IllegalArgumentException ex) {
            System.out.println("  [TỪ CHỐI] " + ex.getMessage());
        }
        return true;
    }

    private boolean handleAddCourse(Scanner scanner, boolean echoInput) {
        String code = readLine(scanner, "  Nhập mã môn học: ", echoInput);
        if (code == null) {
            return false;
        }
        String title = readLine(scanner, "  Nhập tên môn học: ", echoInput);
        if (title == null) {
            return false;
        }
        String rawCredits = readLine(scanner, "  Nhập số tín chỉ: ", echoInput);
        if (rawCredits == null) {
            return false;
        }

        try {
            int credits = Integer.parseInt(rawCredits);
            Course added = service.addCourse(code, title, credits);
            System.out.println("  [OK] Đã thêm: " + added);
        } catch (NumberFormatException ex) {
            System.out.println("  [TỪ CHỐI] Số tín chỉ không phải số nguyên hợp lệ: '" + rawCredits + "'.");
        } catch (IllegalArgumentException ex) {
            System.out.println("  [TỪ CHỐI] " + ex.getMessage());
        }
        return true;
    }

    private boolean handleEnroll(Scanner scanner, boolean echoInput) {
        String studentId = readLine(scanner, "  Nhập mã sinh viên cần đăng ký: ", echoInput);
        if (studentId == null) {
            return false;
        }
        String courseCode = readLine(scanner, "  Nhập mã môn học: ", echoInput);
        if (courseCode == null) {
            return false;
        }

        try {
            Enrollment enrollment = service.enroll(studentId, courseCode);
            System.out.println("  [OK] Đăng ký thành công: " + enrollment);
        } catch (IllegalArgumentException ex) {
            System.out.println("  [TỪ CHỐI] " + ex.getMessage());
        }
        return true;
    }

    private boolean handleFindStudent(Scanner scanner, boolean echoInput) {
        String id = readLine(scanner, "  Nhập mã sinh viên cần tìm: ", echoInput);
        if (id == null) {
            return false;
        }

        Optional<Student> found = service.findStudent(id);
        if (found.isPresent()) {
            System.out.println("  [TÌM THẤY] " + found.get());
        } else {
            System.out.println("  [KHÔNG CÓ] Không tìm thấy sinh viên có mã '" + id + "'.");
        }
        return true;
    }

    private void handleSummary() {
        List<Student> students = service.listStudents();
        List<Course> courses = service.listCourses();
        List<Enrollment> enrollments = service.listEnrollments();

        System.out.println("  --- Tổng quan hiện tại ---");
        System.out.println("  Sinh viên (" + students.size() + "): " + students);
        System.out.println("  Môn học   (" + courses.size() + "): " + courses);
        System.out.println("  Đăng ký   (" + enrollments.size() + "): " + enrollments);
    }

    private static String readLine(Scanner scanner, String prompt, boolean echoInput) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            System.out.println();
            return null;
        }
        String line = scanner.nextLine().strip();
        if (echoInput) {
            System.out.println(line);
        }
        return line;
    }
}
