package project;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Scanner;
import project.controller.GradebookController;
import project.fixture.GradebookFixture;
import project.model.Evaluation;
import project.service.GradebookService;
import project.view.ConsoleGradebookView;

/** Kiểm tra các phiên menu qua Controller, Service và View thực. */
public final class GradebookMvcChecks {
    private static int passed;

    public static void main(String[] args) {
        checkCreateAndUpdate();
        checkPolicyChanges();
        checkInvalidMenu();
        checkCreditsRetry();
        checkScoreRetry();
        checkMissingScores();
        checkDuplicatesAndUnknownIds();
        checkRequiredText();
        checkCancellation();
        checkEofDuringForms();
        checkSessionTermination();
        checkIndependentControllers();
        checkSearch();
        checkEmptyCatalog();
        checkViewFormatting();
        System.out.println("PASS " + passed + " kiểm tra menu MVC");
    }

    private static void checkCreateAndUpdate() {
        GradebookService book = new GradebookService();
        String output = run(book, """
                1
                s011
                Đặng Hải Yến
                3
                web
                Lập trình web
                2
                5
                S011
                WEB
                6
                S011
                WEB
                8.5
                7
                s011
                2
                4
                9
                0
                """);
        equal("Đặng Hải Yến", book.findStudent("S011").name());
        equal(2, book.findCourse("WEB").getCredits());
        equal(8.5, book.weightedAverage("S011"));
        contains(output, "Đã thêm sinh viên S011.");
        contains(output, "Đã thêm môn học WEB.");
        contains(output, "Đã đăng ký S011 vào môn WEB. Điểm đang để trống.");
        contains(output, "Trung bình: 8.500000 | Xếp loại: tốt");
        contains(output, "WEB  Lập trình web (2 tín chỉ)");
        contains(output, "1. S011  8.500000");
    }

    private static void checkPolicyChanges() {
        GradebookService book = GradebookFixture.create();
        String output = run(book, "7\nS001\n10\n2\n7\nS001\n10\nsai\n0\n7\nS001\n10\n1\n7\nS001\n0\n");
        equal(2L, count(output, "Trung bình: 7.333333 | Xếp loại: đạt"));
        equal(2L, count(output, "Trung bình: 7.333333 | Xếp loại: chưa đạt"));
        contains(output, "Lỗi: Vui lòng chọn 0, 1 hoặc 2.");
        equal(22.0 / 3, book.weightedAverage("S001"));
        equal(List.of("S010", "S006"), book.ranking().subList(0, 2).stream()
                .map(row -> row.student().id()).toList());
    }

    private static void checkInvalidMenu() {
        String output = run(GradebookFixture.create(), "abc\n-1\n11\n1 x\n7\nS001\n0\n");
        equal(4L, count(output, "Lỗi: Vui lòng chọn một số từ 0 đến 10."));
        contains(output, "Trung bình: 7.333333 | Xếp loại: đạt");
        contains(output, "Đã thoát Gradebook.");
    }

    private static void checkCreditsRetry() {
        GradebookService book = new GradebookService();
        String output = run(book, "3\nWEB\nLập trình web\nabc\n0\n-1\n2.5\n2147483648\n2\n0\n");
        equal(5L, count(output, "Lỗi: Số tín chỉ phải là số nguyên dương."));
        equal(2, book.findCourse("WEB").getCredits());
        equal(1, book.listCourses().size());
    }

    private static void checkScoreRetry() {
        GradebookService book = GradebookFixture.create();
        String output = run(book, "6\nS001\nJAVA\n-1\n11\nNaN\nInfinity\n-Infinity\nabc\n8,5\n/huy\n7\nS001\n0\n");
        equal(7L, count(output, "Lỗi: Điểm phải hữu hạn và thuộc [0, 10]."));
        contains(output, "Đã hủy thao tác.");
        equal(8.0, book.enrollmentsOf("S001").getFirst().score().orElseThrow());
        contains(output, "Trung bình: 7.333333 | Xếp loại: đạt");
        String updated = run(book, "6\nS001\nJAVA\nabc\n9\n7\nS001\n0\n");
        contains(updated, "Trung bình: 8.000000 | Xếp loại: tốt");
        equal(9.0, book.enrollmentsOf("S001").getFirst().score().orElseThrow());
    }

    private static void checkMissingScores() {
        GradebookService book = GradebookFixture.create();
        String output = run(book, "5\nS001\nOOP\n7\nS001\n9\n6\nS001\nOOP\n0\n7\nS001\n9\n6\nS001\nOOP\n10\n7\nS001\n0\n");
        contains(output, "OOP × 3 tín chỉ: chưa có");
        equal(2L, count(output, "Lỗi: S001 thiếu điểm OOP"));
        contains(output, "Trung bình: 3.666667 | Xếp loại: chưa đạt");
        contains(output, "10. S001  3.666667");
        contains(output, "Trung bình: 8.666667 | Xếp loại: tốt");
    }

    private static void checkDuplicatesAndUnknownIds() {
        GradebookService book = GradebookFixture.create();
        String output = run(book, "1\ns001\nTên trùng\n3\njava\nJava mới\n1\n5\nS001\nJAVA\n5\nS999\n5\nS001\nWEB\n7\nS999\n6\nS001\nOOP\n8\n0\n");
        contains(output, "Lỗi: Trùng mã sinh viên S001");
        contains(output, "Lỗi: Trùng mã môn JAVA");
        contains(output, "Lỗi: S001 đã đăng ký JAVA");
        equal(2L, count(output, "Lỗi: Không tìm thấy sinh viên S999"));
        contains(output, "Lỗi: Không tìm thấy môn WEB");
        contains(output, "Lỗi: S001 chưa đăng ký OOP");
        equal(10, book.searchByName("").size());
        equal(3, book.listCourses().size());
        equal(2, book.enrollmentsOf("S001").size());
        equal("Nguyễn Minh An", book.findStudent("S001").name());
    }

    private static void checkRequiredText() {
        GradebookService book = new GradebookService();
        String output = run(book, "1\n  \ns011\n\nHuy\n0\n");
        equal(2L, count(output, "Lỗi: Thông tin này không được để trống."));
        equal("Huy", book.findStudent("S011").name());
    }

    private static void checkCancellation() {
        GradebookService book = GradebookFixture.create();
        String output = run(book, "1\nS099\n/huy\n3\nWEB\nWeb\n/huy\n5\nS001\n/huy\n6\nS001\nJAVA\n/huy\n7\n/huy\n8\n/huy\n10\n/huy\n0\n");
        equal(7L, count(output, "Đã hủy thao tác."));
        equal(10, book.searchByName("").size());
        equal(3, book.listCourses().size());
        equal(2, book.enrollmentsOf("S001").size());
        equal(22.0 / 3, book.weightedAverage("S001"));
    }

    private static void checkEofDuringForms() {
        for (String commands : List.of("1\nS099\n", "3\nWEB\nWeb\n", "5\nS001\n",
                "6\nS001\nJAVA\n", "7\n", "8\n", "10\n")) {
            GradebookService book = GradebookFixture.create();
            String output = run(book, commands);
            equal(false, output.contains("Lỗi:"));
            equal(10, book.searchByName("").size());
            equal(3, book.listCourses().size());
            equal(2, book.enrollmentsOf("S001").size());
            equal(22.0 / 3, book.weightedAverage("S001"));
        }
    }

    private static void checkSessionTermination() {
        GradebookService book = GradebookFixture.create();
        String output = run(book, "  \n 7 \n s001 \n 0 \n1\nS099\nKhông thêm\n");
        contains(output, "Trung bình: 7.333333 | Xếp loại: đạt");
        equal(10, book.searchByName("").size());
        contains(output, "Đã thoát Gradebook.");
        equal(false, run(book, "").contains("Lỗi:"));
    }

    private static void checkIndependentControllers() {
        GradebookService book = GradebookFixture.create();
        contains(run(book, "10\n2\n7\nS001\n0\n"), "7.333333 | Xếp loại: chưa đạt");
        contains(run(book, "7\nS001\n0\n"), "7.333333 | Xếp loại: đạt");
    }

    private static void checkSearch() {
        String output = run(GradebookFixture.create(), "8\nNGỌC A\u0301NH\n8\n\n0\n");
        contains(output, "1 kết quả");
        contains(output, "S003  Lê Ngọc Ánh");
        contains(output, "10 kết quả");
    }

    private static void checkEmptyCatalog() {
        GradebookService book = new GradebookService();
        String output = run(book, "5\n1\nS011\nAn\n6\nS011\n0\n");
        contains(output, "Cần có sinh viên và môn học trước khi đăng ký.");
        contains(output, "Sinh viên chưa đăng ký môn nào. Chọn 5 để đăng ký trước.");
        equal(0, book.enrollmentsOf("S011").size());
    }

    private static void checkViewFormatting() {
        Locale previous = Locale.getDefault();
        try {
            Locale.setDefault(Locale.GERMANY);
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            ConsoleGradebookView view = new ConsoleGradebookView(new Scanner("một dòng\n"),
                    new PrintStream(bytes, true, StandardCharsets.UTF_8));
            equal("một dòng", view.prompt("Nhập tên:").orElseThrow());
            equal(true, view.readLine().isEmpty());
            view.showEvaluation(new Evaluation(22.0 / 3, "đạt"));
            contains(bytes.toString(StandardCharsets.UTF_8), "7.333333 | Xếp loại: đạt");
        } finally {
            Locale.setDefault(previous);
        }
    }

    private static String run(GradebookService book, String commands) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (Scanner input = new Scanner(commands);
             PrintStream output = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            new GradebookController(book, new ConsoleGradebookView(input, output)).run();
        }
        return bytes.toString(StandardCharsets.UTF_8);
    }

    private static long count(String output, String prefix) {
        return output.lines().filter(line -> line.startsWith(prefix)).count();
    }

    private static void contains(String output, String expected) {
        if (!output.contains(expected)) {
            throw new AssertionError("Thiếu kết quả '" + expected + "' trong\n" + output);
        }
        passed++;
    }

    private static void equal(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("Mong đợi " + expected + ", nhận " + actual);
        }
        passed++;
    }
}
