package week8.review;

import java.util.Locale;
import week8.review.GradeBook.GradingPolicy;
import week8.review.GradeBook.WeightedGradebook;
import week8.review.GradeBook.WeightedGradebookDemo;

public final class GradingPolicyChecks {
    public static void main(String[] args) {
        checkBoundary(4.99, GradingPolicy.Level.CHUA_DAT);
        checkBoundary(5, GradingPolicy.Level.DAT);
        checkBoundary(7.99, GradingPolicy.Level.DAT);
        checkBoundary(8, GradingPolicy.Level.TOT);
        checkBoundary(10, GradingPolicy.Level.TOT);
        checkPolicySwap();
        System.out.println("Đạt 6/6 ca kiểm tra Bài ôn 2.");
    }

    private static void checkBoundary(double average, GradingPolicy.Level expected) {
        WeightedGradebook gradebook = new WeightedGradebook();
        gradebook.addCourse("JAVA", "Java", 2);
        gradebook.addStudent("S001", "An");
        gradebook.addScore("S001", "JAVA", average);

        GradingPolicy.Level actual = gradebook.classify("S001", GradingPolicy.THREE_LEVELS);
        expectLevel(expected, actual);
        System.out.printf(Locale.ROOT, "[PASS] %.2f → %s%n", average, actual.label());
    }

    private static void checkPolicySwap() {
        WeightedGradebook gradebook = WeightedGradebookDemo.seed10();
        double before = gradebook.weightedAverage("S001");

        expectLevel(GradingPolicy.Level.DAT, gradebook.classify("S001", GradingPolicy.THREE_LEVELS));
        expectLevel(GradingPolicy.Level.CHUA_DAT, gradebook.classify("S001", GradingPolicy.PASS_FROM_EIGHT));
        expectLevel(GradingPolicy.Level.DAT, gradebook.classify("S010", GradingPolicy.PASS_FROM_EIGHT));

        double after = gradebook.weightedAverage("S001");
        if (Double.compare(before, after) != 0) {
            throw new AssertionError("Điểm trung bình của S001 thay đổi sau khi đổi policy.");
        }
        System.out.printf(Locale.ROOT, "[PASS] S001 giữ điểm %.6f và đổi xếp loại từ đạt sang chưa đạt%n", after);
    }

    private static void expectLevel(GradingPolicy.Level expected, GradingPolicy.Level actual) {
        if (actual != expected) {
            throw new AssertionError("Kỳ vọng " + expected.label() + ", nhận được " + actual.label());
        }
    }
}
