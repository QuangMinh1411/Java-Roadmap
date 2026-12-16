package project.controller;

import java.util.Objects;
import project.model.policy.GradingPolicy;
import project.service.GradebookService;
import project.view.GradebookView;

/** Điều phối menu và các biểu mẫu nhập liệu của một phiên. */
public final class GradebookController {
    private final GradebookService book;
    private final GradebookView view;
    private GradingPolicy policy = new GradingPolicy.ThreeLevels();

    public GradebookController(GradebookService book, GradebookView view) {
        this.book = Objects.requireNonNull(book, "book");
        this.view = Objects.requireNonNull(view, "view");
    }

    public void run() {
        view.showWelcome();
        while (true) {
            view.showMenu();
            var input = view.prompt("Chọn chức năng:");
            if (input.isEmpty()) {
                return;
            }
            String choice = input.get().strip();
            if (choice.equals("0")) {
                view.showMessage("Đã thoát Gradebook.");
                return;
            }
            if (choice.isEmpty()) {
                continue;
            }
            try {
                execute(choice);
            } catch (EndOfInput e) {
                return;
            } catch (CancelledForm e) {
                view.showMessage("Đã hủy thao tác.");
            } catch (IllegalArgumentException | IllegalStateException e) {
                view.showError(e.getMessage());
            }
        }
    }

    private void execute(String choice) {
        switch (choice) {
            case "1" -> addStudent();
            case "2" -> view.showStudents(book.searchByName(""));
            case "3" -> addCourse();
            case "4" -> view.showCourses(book.listCourses());
            case "5" -> enrollStudent();
            case "6" -> updateScore();
            case "7" -> showStudent();
            case "8" -> view.showStudents(book.searchByName(readText("Nhập tên cần tìm (Enter để xem tất cả):", true)));
            case "9" -> view.showRanking(book.ranking());
            case "10" -> changePolicy();
            default -> view.showError("Vui lòng chọn một số từ 0 đến 10.");
        }
    }

    private void addStudent() {
        String id = readText("Nhập mã sinh viên:");
        String name = readText("Nhập họ tên sinh viên:");
        book.addStudent(id, name);
        view.showMessage("Đã thêm sinh viên " + book.findStudent(id).id() + ".");
    }

    private void addCourse() {
        String code = readText("Nhập mã môn học:");
        String name = readText("Nhập tên môn học:");
        int credits = readCredits();
        book.addCourse(code, name, credits);
        view.showMessage("Đã thêm môn học " + book.findCourse(code).getCode() + ".");
    }

    private void enrollStudent() {
        var students = book.searchByName("");
        var courses = book.listCourses();
        if (students.isEmpty() || courses.isEmpty()) {
            view.showMessage("Cần có sinh viên và môn học trước khi đăng ký. Chọn 1 hoặc 3 để thêm.");
            return;
        }
        view.showMessage("Danh sách sinh viên có thể đăng ký:");
        view.showStudents(students);
        view.showMessage("Danh sách môn học:");
        view.showCourses(courses);
        String studentId = readText("Nhập mã sinh viên đăng ký:");
        book.findStudent(studentId);
        String courseCode = readText("Nhập mã môn muốn đăng ký:");
        book.enroll(studentId, courseCode);
        view.showMessage("Đã đăng ký " + book.findStudent(studentId).id()
                + " vào môn " + book.findCourse(courseCode).getCode() + ". Điểm đang để trống.");
    }

    private void updateScore() {
        String studentId = readText("Nhập mã sinh viên:");
        var student = book.findStudent(studentId);
        var entries = book.enrollmentsOf(studentId);
        view.showStudentDetails(student, entries);
        if (entries.isEmpty()) {
            view.showMessage("Sinh viên chưa đăng ký môn nào. Chọn 5 để đăng ký trước.");
            return;
        }
        String courseCode = readText("Nhập mã môn cần cập nhật điểm:");
        double score = readScore();
        book.updateScore(studentId, courseCode, score);
        view.showMessage("Đã ghi điểm " + score + " cho " + student.id()
                + " - " + book.findCourse(courseCode).getCode() + ".");
    }

    private void showStudent() {
        String id = readText("Nhập mã sinh viên cần xem:");
        view.showStudentDetails(book.findStudent(id), book.enrollmentsOf(id));
        view.showEvaluation(book.evaluate(id, policy));
    }

    private void changePolicy() {
        view.showPolicyMenu();
        while (true) {
            String choice = readText("Chọn chính sách (0 để quay lại):");
            switch (choice) {
                case "0" -> { return; }
                case "1" -> {
                    policy = new GradingPolicy.ThreeLevels();
                    view.showMessage("Đã chọn chính sách ba mức.");
                    return;
                }
                case "2" -> {
                    policy = new GradingPolicy.PassFromEight();
                    view.showMessage("Đã chọn chính sách đạt từ 8.");
                    return;
                }
                default -> view.showError("Vui lòng chọn 0, 1 hoặc 2.");
            }
        }
    }

    private String readText(String label) {
        return readText(label, false);
    }

    private String readText(String label, boolean allowBlank) {
        while (true) {
            String value = view.prompt(label).orElseThrow(EndOfInput::new).strip();
            if (value.equalsIgnoreCase("/huy")) {
                throw new CancelledForm();
            }
            if (allowBlank || !value.isEmpty()) {
                return value;
            }
            view.showError("Thông tin này không được để trống. Nhập /huy để quay lại menu.");
        }
    }

    private int readCredits() {
        while (true) {
            String value = readText("Nhập số tín chỉ (số nguyên dương):");
            try {
                int credits = Integer.parseInt(value);
                if (credits > 0) {
                    return credits;
                }
            } catch (NumberFormatException ignored) {
                // Hiển thị cùng hướng dẫn cho mọi giá trị tín chỉ không hợp lệ.
            }
            view.showError("Số tín chỉ phải là số nguyên dương. Vui lòng nhập lại.");
        }
    }

    private double readScore() {
        while (true) {
            String value = readText("Nhập điểm từ 0 đến 10 (dùng dấu chấm thập phân):");
            try {
                double score = Double.parseDouble(value);
                if (Double.isFinite(score) && score >= 0 && score <= 10) {
                    return score;
                }
            } catch (NumberFormatException ignored) {
                // Điểm sai được nhập lại trước khi chuyển cho service.
            }
            view.showError("Điểm phải hữu hạn và thuộc [0, 10]. Vui lòng nhập lại.");
        }
    }

    /** EOF dừng toàn bộ phiên kể cả khi đang nhập dở một biểu mẫu. */
    private static final class EndOfInput extends RuntimeException {}

    /** /huy quay về menu trước khi biểu mẫu gọi phương thức thay đổi dữ liệu. */
    private static final class CancelledForm extends RuntimeException {}
}
