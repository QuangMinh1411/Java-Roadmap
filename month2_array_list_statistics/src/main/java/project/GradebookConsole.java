package project;

import java.io.PrintStream;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Scanner;
import java.util.function.Function;
import java.util.function.Predicate;
import project.model.Course;
import project.model.Enrollment;
import project.model.Evaluation;
import project.model.RankedStudent;
import project.model.Student;

/** Đọc biểu mẫu, kiểm tra định dạng đầu vào và hiển thị kết quả trên console. */
final class GradebookConsole {
    private final Scanner input;
    private final PrintStream output;

    GradebookConsole(Scanner input, PrintStream output) {
        this.input = Objects.requireNonNull(input, "input");
        this.output = Objects.requireNonNull(output, "output");
    }

    String readText(String label) {
        return readText(label, false);
    }

    String readText(String label, boolean allowBlank) {
        return readText(label, allowBlank, true);
    }

    private String readText(String label, boolean allowBlank, boolean allowCancel) {
        while (true) {
            String value = readLine(label);
            checkCancellation(value, allowCancel);
            if (allowBlank || !value.isEmpty()) {
                return value;
            }
            showError("Thông tin này không được để trống. Nhập /huy để quay lại menu.");
        }
    }

    private String readLine(String label) {
        showMessage(label);
        output.flush();
        if (!input.hasNextLine()) {
            throw new EndOfInput();
        }
        return input.nextLine().strip();
    }

    private void checkCancellation(String value, boolean allowCancel) {
        if (allowCancel && value.equalsIgnoreCase("/huy")) {
            throw new CancelledForm();
        }
    }

    int readCredits() {
        return readValidated("Nhập số tín chỉ (số nguyên dương):",
                Integer::parseInt, credits -> credits > 0,
                "Số tín chỉ phải là số nguyên dương. Vui lòng nhập lại.");
    }

    double readScore() {
        return readValidated("Nhập điểm từ 0 đến 10 (dùng dấu chấm thập phân):",
                Double::parseDouble, score -> score >= 0 && score <= 10,
                "Điểm phải hữu hạn và thuộc [0, 10]. Vui lòng nhập lại.");
    }

    private <T> T readValidated(String label, Function<String, T> parse, Predicate<T> isValid,
                                String errorMessage) {
        while (true) {
            String text = readText(label);
            try {
                T value = parse.apply(text);
                if (isValid.test(value)) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
                // Sai định dạng và sai giá trị đều yêu cầu nhập lại.
            }
            showError(errorMessage);
        }
    }

    Optional<String> readMenuChoice() {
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
        try {
            // Menu cho phép Enter và xử lý /huy như một lựa chọn không hợp lệ.
            return Optional.of(readText("Chọn chức năng:", true, false));
        } catch (EndOfInput ignored) {
            return Optional.empty();
        }
    }

    String readPolicyChoice() {
        output.println("""
                1. Ba mức: dưới 5 chưa đạt, từ 5 đạt, từ 8 tốt
                2. Đạt từ 8: dưới 8 chưa đạt, từ 8 đạt
                0. Quay lại menu chính""");
        return readValidated("Chọn chính sách (0 để quay lại):",
                Function.identity(), List.of("0", "1", "2")::contains,
                "Vui lòng chọn 0, 1 hoặc 2.");
    }

    void showMessage(String message) {
        output.println(message);
    }

    void showError(String message) {
        showMessage("Lỗi: " + message);
    }

    void showStudents(List<Student> students) {
        output.println(students.size() + " kết quả");
        for (Student student : students) {
            output.println(student.id() + "  " + student.name());
        }
    }

    void showCourses(List<Course> courses) {
        for (Course course : courses) {
            output.printf("%s  %s (%d tín chỉ)%n", course.getCode(), course.getName(), course.getCredits());
        }
    }

    void showStudentDetails(Student student, List<Enrollment> enrollments) {
        output.println(student.id() + "  " + student.name());
        for (Enrollment entry : enrollments) {
            String score = entry.score().isPresent() ? Double.toString(entry.score().getAsDouble()) : "chưa có";
            output.printf("  %s × %d tín chỉ: %s%n", entry.course().getCode(), entry.course().getCredits(), score);
        }
    }

    void showEvaluation(Evaluation evaluation) {
        output.printf(Locale.ROOT, "Trung bình: %.6f | Xếp loại: %s%n",
                evaluation.average(), evaluation.classification());
    }

    void showRanking(List<RankedStudent> ranking) {
        int position = 1;
        for (var row : ranking) {
            output.printf(Locale.ROOT, "%2d. %s  %.6f  %s%n", position++, row.student().id(),
                    row.average(), row.student().name());
        }
    }

    /** EOF dừng toàn bộ phiên kể cả khi đang nhập dở một biểu mẫu. */
    static final class EndOfInput extends RuntimeException {}

    /** /huy quay về menu trước khi biểu mẫu gọi phương thức thay đổi dữ liệu. */
    static final class CancelledForm extends RuntimeException {}
}
