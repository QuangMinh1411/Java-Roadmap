package week9.tuesday;

public final class ScoreParser {
    private ScoreParser() {
    }

    public static double parse(String input) throws InvalidScoreException {
        if (input == null) {
            throw new InvalidScoreException("Thiếu chuỗi điểm.");
        }

        double score;
        try {
            score = Double.parseDouble(input);
        } catch (NumberFormatException cause) {
            throw new InvalidScoreException("Điểm sai định dạng: '" + input + "'.", cause);
        }

        if (!Double.isFinite(score) || score < 0 || score > 10) {
            throw new InvalidScoreException("Điểm phải nằm trong khoảng [0, 10]: '" + input + "'.");
        }
        return score;
    }
}
