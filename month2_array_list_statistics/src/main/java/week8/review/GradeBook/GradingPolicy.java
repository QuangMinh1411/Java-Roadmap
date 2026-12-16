package week8.review.GradeBook;

@FunctionalInterface
public interface GradingPolicy {
    GradingPolicy THREE_LEVELS = average -> {
        if (average < 5) {
            return Level.CHUA_DAT;
        }
        if (average < 8) {
            return Level.DAT;
        }
        return Level.TOT;
    };

    GradingPolicy PASS_FROM_EIGHT = average -> average < 8 ? Level.CHUA_DAT : Level.DAT;

    /** Xếp loại một điểm trung bình hợp lệ trong đoạn [0, 10]. */
    Level classify(double average);

    enum Level {
        CHUA_DAT("chưa đạt"),
        DAT("đạt"),
        TOT("tốt");

        private final String label;

        Level(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }
    }
}
