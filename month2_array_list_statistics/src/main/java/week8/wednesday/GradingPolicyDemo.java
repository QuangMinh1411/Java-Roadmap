package week8.wednesday;

import java.util.Objects;
import java.util.stream.DoubleStream;

public class GradingPolicyDemo {
    public static void main(String[] args) {
        GradingPolicy passFromFive = score -> score >= 5 ? Result.PASS : Result.FAIL;
        GradingPolicy passFromSix = score -> score >= 6 ? Result.PASS : Result.FAIL;

        Gradebook gradebookWithThresholdFive = new Gradebook(passFromFive);
        Gradebook gradebookWithThresholdSix = new Gradebook(passFromSix);
        double[] scores = {5, 6};

        System.out.println("Threshold 5: " + gradebookWithThresholdFive.classifyAverage(scores));
        System.out.println("Threshold 6: " + gradebookWithThresholdSix.classifyAverage(scores));
    }

    enum Result {
        PASS, FAIL
    }

    @FunctionalInterface
    interface GradingPolicy {
        Result classify(double score);
    }

    static final class Gradebook {
        private final GradingPolicy policy;

        Gradebook(GradingPolicy policy) {
            this.policy = Objects.requireNonNull(policy, "policy");
        }

        Result classifyAverage(double... scores) {
            double average = DoubleStream.of(scores)
                    .average()
                    .orElseThrow(() -> new IllegalArgumentException("At least one score is required"));
            return policy.classify(average);
        }
    }
}
