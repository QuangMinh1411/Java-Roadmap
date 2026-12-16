package week8.review;

import java.util.List;
import java.util.Objects;
import week7.thursday.Course;
import week8.review.GradeBook.WeightedGradebook;
import week8.review.GradeBook.WeightedGradebookDemo;

public final class WeightedGradebookChecks {
    public static void main(String[] args) {
        run("01. Seed có đúng 10 sinh viên và 3 môn với trọng số 2, 1, 3", () -> {
            WeightedGradebook gradebook = WeightedGradebookDemo.seed10();
            expectEquals(10, gradebook.ranking().size());
            expectEquals(List.of("JAVA", "SQL", "OOP"),
                    gradebook.listCourses().stream().map(Course::getCode).toList());
            expectEquals(List.of(2, 1, 3), gradebook.listCourses().stream().map(Course::getCredits).toList());
        });
        run("02. (8 × 2 + 6 × 1) / 3 bằng 22/3", () -> {
            WeightedGradebook gradebook = twoCourses();
            gradebook.addStudent("S001", "An");
            gradebook.addScore("S001", "JAVA", 8);
            gradebook.addScore("S001", "SQL", 6);
            expectAverage(22.0 / 3.0, gradebook.weightedAverage("S001"));
        });
        run("03. Điểm trung bình của ba môn dùng đúng trọng số", () -> {
            WeightedGradebook gradebook = WeightedGradebookDemo.seed10();
            expectAverage(43.0 / 6.0, gradebook.weightedAverage("S001"));
        });
        run("04. Seed xếp giảm dần và phân xử hòa điểm theo mã tăng dần", () -> {
            expectEquals(List.of("S010", "S006", "S002", "S007", "S005", "S004", "S001", "S009",
                    "S003", "S008"), rankedIds(WeightedGradebookDemo.seed10()));
        });
        run("05. Tổng thập phân bằng nhau vẫn hòa điểm", () -> {
            WeightedGradebook gradebook = twoCourses();
            gradebook.addStudent("S002", "Bình");
            gradebook.addScore("S002", "JAVA", 0.1);
            gradebook.addScore("S002", "SQL", 0.1);
            gradebook.addStudent("S001", "An");
            gradebook.addScore("S001", "JAVA", 0.0);
            gradebook.addScore("S001", "SQL", 0.3);
            expectEquals(List.of("S001", "S002"), rankedIds(gradebook));
        });
        run("06. Xếp đúng hai điểm chỉ khác nhau sau chữ số thập phân thứ sáu", () -> {
            WeightedGradebook gradebook = oneCourse();
            gradebook.addStudent("S001", "An");
            gradebook.addScore("S001", "JAVA", 8.0000001);
            gradebook.addStudent("S002", "Bình");
            gradebook.addScore("S002", "JAVA", 8.0000002);
            expectEquals(List.of("S002", "S001"), rankedIds(gradebook));
        });
        run("07. Trùng mã sinh viên sau chuẩn hóa giữ lại tên gốc", () -> {
            WeightedGradebook gradebook = oneCourse();
            gradebook.addStudent("S001", "An");
            expectFailure(IllegalArgumentException.class, "S001", () -> gradebook.addStudent(" s001 ", "Tên mới"));
            gradebook.addScore("S001", "JAVA", 8);
            expectEquals("An", gradebook.ranking().getFirst().name());
        });
        run("08. Trùng mã môn sau chuẩn hóa giữ lại trọng số gốc", () -> {
            WeightedGradebook gradebook = oneCourse();
            expectFailure(IllegalArgumentException.class, "JAVA", () -> gradebook.addCourse(" java ", "Java khác", 3));
            expectEquals(List.of(2), gradebook.listCourses().stream().map(Course::getCredits).toList());
        });
        run("09. Ghi điểm trùng cho một sinh viên và môn giữ lại điểm gốc", () -> {
            WeightedGradebook gradebook = oneCourse();
            gradebook.addStudent("S001", "An");
            gradebook.addScore("S001", "JAVA", 8);
            expectFailure(IllegalArgumentException.class, "JAVA", () -> gradebook.addScore(" s001 ", " java ", 9));
            expectAverage(8, gradebook.weightedAverage("S001"));
        });
        run("10. Thiếu một điểm thì báo rõ sinh viên và môn học", () -> {
            WeightedGradebook gradebook = twoCourses();
            gradebook.addStudent("S001", "An");
            gradebook.addScore("S001", "JAVA", 8);
            expectFailure(IllegalStateException.class, "S001 thiếu điểm môn SQL",
                    () -> gradebook.weightedAverage("S001"));
        });
        run("11. Có sinh viên chưa có điểm thì báo lỗi xếp hạng, bổ sung điểm thì xếp được", () -> {
            WeightedGradebook gradebook = oneCourse();
            gradebook.addStudent("S001", "An");
            gradebook.addScore("S001", "JAVA", 8);
            gradebook.addStudent("S002", "Bình");
            expectFailure(IllegalStateException.class, "S002 thiếu điểm môn JAVA", gradebook::ranking);
            gradebook.addScore("S002", "JAVA", 9);
            expectEquals(List.of("S002", "S001"), rankedIds(gradebook));
        });
        run("12. Từ chối trọng số bằng 0", () -> {
            WeightedGradebook gradebook = oneCourse();
            expectFailure(IllegalArgumentException.class, "0", () -> gradebook.addCourse("SQL", "SQL", 0));
            expectEquals(1, gradebook.listCourses().size());
        });
        run("13. Từ chối trọng số âm", () -> {
            WeightedGradebook gradebook = oneCourse();
            expectFailure(IllegalArgumentException.class, "-2", () -> gradebook.addCourse("SQL", "SQL", -2));
            expectEquals(1, gradebook.listCourses().size());
        });
        run("14. Chấp nhận cả điểm 0 và điểm 10", () -> {
            WeightedGradebook gradebook = twoCourses();
            gradebook.addStudent("S001", "An");
            gradebook.addScore("S001", "JAVA", 0);
            gradebook.addScore("S001", "SQL", 10);
            expectAverage(10.0 / 3.0, gradebook.weightedAverage("S001"));
        });
        run("15. Từ chối điểm ngoài [0, 10] hoặc không hữu hạn", () -> {
            WeightedGradebook gradebook = oneCourse();
            gradebook.addStudent("S001", "An");
            for (double score : new double[]{-0.1, 10.1, Double.NaN, Double.POSITIVE_INFINITY,
                    Double.NEGATIVE_INFINITY}) {
                expectFailure(IllegalArgumentException.class, "Điểm (score)",
                        () -> gradebook.addScore("S001", "JAVA", score));
            }
            gradebook.addScore("S001", "JAVA", 8);
            expectAverage(8, gradebook.weightedAverage("S001"));
        });

        System.out.println("Đạt 15/15 ca kiểm tra Bài ôn 1.");
    }

    private static WeightedGradebook oneCourse() {
        WeightedGradebook gradebook = new WeightedGradebook();
        gradebook.addCourse("JAVA", "Java", 2);
        return gradebook;
    }

    private static WeightedGradebook twoCourses() {
        WeightedGradebook gradebook = oneCourse();
        gradebook.addCourse("SQL", "SQL", 1);
        return gradebook;
    }

    private static List<String> rankedIds(WeightedGradebook gradebook) {
        return gradebook.ranking().stream().map(WeightedGradebook.RankedStudent::id).toList();
    }

    private static void run(String label, Runnable testCase) {
        testCase.run();
        System.out.println("[PASS] " + label);
    }

    private static void expectEquals(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("Kỳ vọng " + expected + ", nhận được " + actual);
        }
    }

    private static void expectAverage(double expected, double actual) {
        if (!(Math.abs(expected - actual) <= 1e-12)) {
            throw new AssertionError("Kỳ vọng trung bình " + expected + ", nhận được " + actual);
        }
    }

    private static void expectFailure(Class<? extends RuntimeException> expected, String message, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException exception) {
            if (expected.isInstance(exception) && exception.getMessage() != null
                    && exception.getMessage().contains(message)) {
                return;
            }
            throw new AssertionError("Kỳ vọng " + expected.getSimpleName() + " có thông báo chứa " + message,
                    exception);
        }
        throw new AssertionError("Kỳ vọng " + expected.getSimpleName() + " khi chạy thao tác.");
    }
}
