package week8.review.Fifth_Ex;

import java.util.Locale;
import week8.review.GradeBook.GradingPolicy;
import week8.review.GradeBook.GradingPolicy.Level;

public final class GradingPolicyRefactorDemo {
    public static void main(String[] args) {
        double[] averages = {4.99, 5, 7.99, 8};

        compare(PolicyType.THREE_LEVELS, GradingPolicy.THREE_LEVELS, averages);
        compare(PolicyType.PASS_FROM_EIGHT, GradingPolicy.PASS_FROM_EIGHT, averages);
        System.out.println("Đạt 8/8 phép đối chiếu trước và sau refactor.");
    }

    private static void compare(PolicyType type, GradingPolicy policy, double[] averages) {
        System.out.println(type);
        System.out.printf("%-6s %-16s %s%n", "Điểm", "Trước (switch)", "Sau (interface)");
        for (double average : averages) {
            Level before = classifyWithSwitch(type, average);
            Level after = policy.classify(average);
            System.out.printf(Locale.ROOT, "%-6.2f %-16s %s%n", average, before.label(), after.label());

            if (before != after) {
                throw new AssertionError(type + " tại điểm " + average
                        + " cho kết quả khác nhau trước và sau refactor.");
            }
        }
        System.out.println();
    }

    private static Level classifyWithSwitch(PolicyType type, double average) {
        return switch (type) {
            case THREE_LEVELS -> {
                if (average < 5) {
                    yield Level.CHUA_DAT;
                }
                if (average < 8) {
                    yield Level.DAT;
                }
                yield Level.TOT;
            }
            case PASS_FROM_EIGHT -> average < 8 ? Level.CHUA_DAT : Level.DAT;
        };
    }

    private enum PolicyType {
        THREE_LEVELS,
        PASS_FROM_EIGHT
    }
}
