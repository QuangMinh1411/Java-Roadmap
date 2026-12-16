package project;

import project.fixture.GradebookFixture;
import project.model.Enrollment;
import project.model.policy.GradingPolicy;
import project.service.GradebookService;

import java.util.List;
import java.util.Objects;

public final class GradebookChecks {
    private static int passed;

    public static void main(String[] args) {
        checkFixture();
        checkEnrollment();
        checkPolicies();
        checkCopies();
        checkDecimalTie();
        System.out.println("PASS " + passed + " kiểm tra Gradebook");
    }

    private static void checkFixture() {
        GradebookService book = GradebookFixture.create();
        equal(10, book.searchByName(" ").size());
        equal(3, book.listCourses().size());
        equal("Nguyễn Minh An", book.findStudent(" s001 ").name());
        equal(2, book.findCourse(" java ").getCredits());
        equal(List.of(book.findStudent("S003")), book.searchByName(" NGỌC A\u0301NH "));
        equal(List.of(book.findStudent("S004")), book.searchByName("anh"));
        equal(List.of(), book.searchByName("zzz"));
        equal(22.0 / 3, book.weightedAverage("S001"));
        equal(List.of("S010", "S006", "S002", "S007", "S005", "S004", "S001", "S009", "S003", "S008"),
                book.ranking().stream().map(row -> row.student().id()).toList());

        expect(IllegalArgumentException.class, () -> book.addStudent(" s001 ", "Trùng"));
        expect(IllegalArgumentException.class, () -> book.addCourse(" java ", "Trùng", 9));
        expect(IllegalArgumentException.class, () -> book.addCourse("WEB", "Web", 0));
        expect(IllegalArgumentException.class, () -> book.addCourse("WEB", "Web", -1));
        expect(IllegalArgumentException.class, () -> book.addStudent("  ", "An"));
        expect(IllegalArgumentException.class, () -> book.addStudent("S011", " "));
        expect(IllegalArgumentException.class, () -> book.enroll("S001", " java "));
        expect(IllegalArgumentException.class, () -> book.enroll("S011", "JAVA"));
        expect(IllegalArgumentException.class, () -> book.enroll("S001", "WEB"));
        expect(IllegalArgumentException.class, () -> book.updateScore("S001", "OOP", 8));
        equal(2, book.enrollmentsOf("S001").size());
        equal("Nguyễn Minh An", book.findStudent("S001").name());
        equal(22.0 / 3, book.weightedAverage("S001"));
    }

    private static void checkEnrollment() {
        GradebookService book = new GradebookService();
        equal(List.of(), book.ranking());
        book.addStudent("S", "An");
        book.addCourse("J", "Java", 2);
        expect(IllegalStateException.class, () -> book.weightedAverage("S"));
        book.enroll("S", "J");
        expect(IllegalStateException.class, () -> book.evaluate("S", new GradingPolicy.ThreeLevels()));
        expect(IllegalStateException.class, book::ranking);
        book.updateScore("S", "J", 8);
        for (double invalid : new double[]{-1, 11, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            expect(IllegalArgumentException.class, () -> book.updateScore("S", "J", invalid));
            equal(8.0, book.weightedAverage("S"));
        }
        book.updateScore("S", "J", 0);
        equal(0.0, book.weightedAverage("S"));
        book.updateScore("S", "J", 10);
        equal(10.0, book.ranking().getFirst().average());
    }

    private static void checkPolicies() {
        GradebookService book = GradebookFixture.create();
        GradingPolicy standard = new GradingPolicy.ThreeLevels();
        GradingPolicy strict = new GradingPolicy.PassFromEight();
        var first = book.evaluate("S001", standard);
        var second = book.evaluate("S001", strict);
        equal("đạt", first.classification());
        equal("chưa đạt", second.classification());
        equal(first.average(), second.average());
        equal("chưa đạt", standard.classify(4.99));
        equal("đạt", standard.classify(5));
        equal("tốt", standard.classify(8));
        equal("đạt", strict.classify(8));
    }

    private static void checkCopies() {
        GradebookService book = GradebookFixture.create();
        List<Enrollment> before = book.enrollmentsOf("S001");
        expect(UnsupportedOperationException.class, before::clear);
        expect(UnsupportedOperationException.class, () -> book.searchByName("").clear());
        expect(UnsupportedOperationException.class, () -> book.listCourses().clear());
        expect(UnsupportedOperationException.class, () -> book.ranking().clear());
        book.updateScore("S001", "JAVA", 9);
        equal(8.0, before.getFirst().score().orElseThrow());
        equal(9.0, book.enrollmentsOf("S001").getFirst().score().orElseThrow());
    }

    private static void checkDecimalTie() {
        GradebookService book = new GradebookService();
        book.addCourse("A", "A", 2);
        book.addCourse("B", "B", 1);
        for (String id : List.of("S2", "S1")) {
            book.addStudent(id, "An");
            book.enroll(id, "A");
            book.enroll(id, "B");
        }
        book.updateScore("S2", "A", 0.1);
        book.updateScore("S2", "B", 0.1);
        book.updateScore("S1", "A", 0);
        book.updateScore("S1", "B", 0.3);
        equal("S1", book.ranking().getFirst().student().id());
        book.updateScore("S2", "B", 0.1000001);
        equal("S2", book.ranking().getFirst().student().id());
    }

    private static void equal(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("Mong đợi " + expected + ", nhận " + actual);
        }
        passed++;
    }

    private static void expect(Class<? extends RuntimeException> type, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException error) {
            if (!type.isInstance(error)) {
                throw error;
            }
            passed++;
            return;
        }
        throw new AssertionError("Thiếu ngoại lệ " + type.getSimpleName());
    }
}
