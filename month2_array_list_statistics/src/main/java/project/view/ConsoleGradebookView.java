package project.view;

import java.io.PrintStream;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Scanner;
import project.model.Course;
import project.model.Enrollment;
import project.model.Evaluation;
import project.model.RankedStudent;
import project.model.Student;

/** Đọc và định dạng dữ liệu console, nhận dữ liệu đã xử lý từ controller. */
public final class ConsoleGradebookView implements GradebookView {
    private final Scanner input;
    private final PrintStream output;

    public ConsoleGradebookView(Scanner input, PrintStream output) {
        this.input = Objects.requireNonNull(input, "input");
        this.output = Objects.requireNonNull(output, "output");
    }

    @Override
    public Optional<String> readLine() {
        return input.hasNextLine() ? Optional.of(input.nextLine()) : Optional.empty();
    }

    @Override
    public void showWelcome() {
        showMessage("GRADEBOOK | Chính sách ban đầu: ba mức");
    }

    @Override
    public Optional<String> prompt(String label) {
        output.println(label);
        output.flush();
        return readLine();
    }

    @Override
    public void showMenu() {
        output.println("""
                
                ===== MENU GRADEBOOK =====
                 1. Thêm sinh viên
                 2. Xem danh sách sinh viên
                 3. Thêm môn học
                 4. Xem danh sách môn học
                 5. Đăng ký môn học cho sinh viên
                 6. Nhập / cập nhật điểm
                 7. Xem bảng điểm sinh viên
                 8. Tìm sinh viên theo tên
                 9. Xem bảng xếp hạng
                10. Đổi chính sách xếp loại
                 0. Thoát
                Trong biểu mẫu, nhập /huy để quay lại menu.""");
    }

    @Override
    public void showPolicyMenu() {
        output.println("""
                1. Ba mức: dưới 5 chưa đạt, từ 5 đạt, từ 8 tốt
                2. Đạt từ 8: dưới 8 chưa đạt, từ 8 đạt
                0. Quay lại menu chính""");
    }

    @Override
    public void showMessage(String message) {
        output.println(message);
    }

    @Override
    public void showError(String message) {
        showMessage("Lỗi: " + message);
    }

    @Override
    public void showStudents(List<Student> students) {
        output.println(students.size() + " kết quả");
        for (Student student : students) {
            output.println(student.id() + "  " + student.name());
        }
    }

    @Override
    public void showCourses(List<Course> courses) {
        for (Course course : courses) {
            output.printf("%s  %s (%d tín chỉ)%n", course.getCode(), course.getName(), course.getCredits());
        }
    }

    @Override
    public void showStudentDetails(Student student, List<Enrollment> enrollments) {
        output.println(student.id() + "  " + student.name());
        for (Enrollment entry : enrollments) {
            String score = entry.score().isPresent() ? Double.toString(entry.score().getAsDouble()) : "chưa có";
            output.printf("  %s × %d tín chỉ: %s%n", entry.course().getCode(), entry.course().getCredits(), score);
        }
    }

    @Override
    public void showEvaluation(Evaluation evaluation) {
        output.printf(Locale.ROOT, "Trung bình: %.6f | Xếp loại: %s%n",
                evaluation.average(), evaluation.classification());
    }

    @Override
    public void showRanking(List<RankedStudent> ranking) {
        int position = 1;
        for (var row : ranking) {
            output.printf(Locale.ROOT, "%2d. %s  %.6f  %s%n", position++, row.student().id(),
                    row.average(), row.student().name());
        }
    }
}
