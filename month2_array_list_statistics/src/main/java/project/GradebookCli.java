package project;

import java.util.Objects;
import java.util.Scanner;
import project.GradebookConsole.CancelledForm;
import project.GradebookConsole.EndOfInput;
import project.fixture.GradebookFixture;
import project.model.policy.GradingPolicy;
import project.service.GradebookService;

/** Khởi động và điều phối một phiên menu Gradebook. */
public final class GradebookCli {
    private final GradebookService book;
    private final GradebookConsole console;
    private GradingPolicy policy = new GradingPolicy.ThreeLevels();

    public static void main(String[] args) {
        var console = new GradebookConsole(new Scanner(System.in), System.out);
        new GradebookCli(GradebookFixture.create(), console).run();
    }

    GradebookCli(GradebookService book, GradebookConsole console) {
        this.book = Objects.requireNonNull(book, "book");
        this.console = Objects.requireNonNull(console, "console");
    }

    void run() {
        console.showMessage("GRADEBOOK | Chính sách ban đầu: ba mức");
        while (true) {
            var choice = console.readMenuChoice();
            if (choice.isEmpty() || !handleMenuChoice(choice.get())) {
                return;
            }
        }
    }

    /** Xử lý một lựa chọn và trả về true nếu phiên tiếp tục. */
    private boolean handleMenuChoice(String choice) {
        try {
            switch (choice) {
                case "" -> { }
                case "0" -> {
                    console.showMessage("Đã thoát Gradebook.");
                    return false;
                }
                case "1" -> addStudent();
                case "2" -> console.showStudents(book.searchByName(""));
                case "3" -> addCourse();
                case "4" -> console.showCourses(book.listCourses());
                case "5" -> enrollStudent();
                case "6" -> updateScore();
                case "7" -> showStudent();
                case "8" -> searchStudents();
                case "9" -> console.showRanking(book.ranking());
                case "10" -> changePolicy();
                default -> console.showError("Vui lòng chọn một số từ 0 đến 10.");
            }
        } catch (EndOfInput ignored) {
            return false;
        } catch (CancelledForm ignored) {
            console.showMessage("Đã hủy thao tác.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            console.showError(e.getMessage());
        }
        return true;
    }

    private void addStudent() {
        String id = console.readText("Nhập mã sinh viên:");
        String name = console.readText("Nhập họ tên sinh viên:");
        book.addStudent(id, name);
        console.showMessage("Đã thêm sinh viên " + book.findStudent(id).id() + ".");
    }

    private void addCourse() {
        String code = console.readText("Nhập mã môn học:");
        String name = console.readText("Nhập tên môn học:");
        int credits = console.readCredits();
        book.addCourse(code, name, credits);
        console.showMessage("Đã thêm môn học " + book.findCourse(code).getCode() + ".");
    }

    private void enrollStudent() {
        var students = book.searchByName("");
        var courses = book.listCourses();
        if (students.isEmpty() || courses.isEmpty()) {
            console.showMessage("Cần có sinh viên và môn học trước khi đăng ký. Chọn 1 hoặc 3 để thêm.");
            return;
        }
        console.showMessage("Danh sách sinh viên có thể đăng ký:");
        console.showStudents(students);
        console.showMessage("Danh sách môn học:");
        console.showCourses(courses);
        String studentId = console.readText("Nhập mã sinh viên đăng ký:");
        var student = book.findStudent(studentId);
        String courseCode = console.readText("Nhập mã môn muốn đăng ký:");
        book.enroll(studentId, courseCode);
        console.showMessage("Đã đăng ký " + student.id()
                + " vào môn " + book.findCourse(courseCode).getCode() + ". Điểm đang để trống.");
    }

    private void updateScore() {
        String studentId = console.readText("Nhập mã sinh viên:");
        var student = book.findStudent(studentId);
        var entries = book.enrollmentsOf(studentId);
        console.showStudentDetails(student, entries);
        if (entries.isEmpty()) {
            console.showMessage("Sinh viên chưa đăng ký môn nào. Chọn 5 để đăng ký trước.");
            return;
        }
        String courseCode = console.readText("Nhập mã môn cần cập nhật điểm:");
        double score = console.readScore();
        book.updateScore(studentId, courseCode, score);
        console.showMessage("Đã ghi điểm " + score + " cho " + student.id()
                + " - " + book.findCourse(courseCode).getCode() + ".");
    }

    private void showStudent() {
        String id = console.readText("Nhập mã sinh viên cần xem:");
        console.showStudentDetails(book.findStudent(id), book.enrollmentsOf(id));
        console.showEvaluation(book.evaluate(id, policy));
    }

    private void searchStudents() {
        String name = console.readText("Nhập tên cần tìm (Enter để xem tất cả):", true);
        console.showStudents(book.searchByName(name));
    }

    private void changePolicy() {
        switch (console.readPolicyChoice()) {
            case "0" -> { }
            case "1" -> {
                policy = new GradingPolicy.ThreeLevels();
                console.showMessage("Đã chọn chính sách ba mức.");
            }
            case "2" -> {
                policy = new GradingPolicy.PassFromEight();
                console.showMessage("Đã chọn chính sách đạt từ 8.");
            }
        }
    }
}
