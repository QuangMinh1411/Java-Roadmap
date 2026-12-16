package project.model.policy;

@FunctionalInterface
public interface GradingPolicy {
    String classify(double average);

    final class ThreeLevels implements GradingPolicy {
        @Override
        public String classify(double average) {
            if (average < 5) {
                return "chưa đạt";
            }
            return average < 8 ? "đạt" : "tốt";
        }
    }

    final class PassFromEight implements GradingPolicy {
        @Override
        public String classify(double average) {
            return average < 8 ? "chưa đạt" : "đạt";
        }
    }
}
