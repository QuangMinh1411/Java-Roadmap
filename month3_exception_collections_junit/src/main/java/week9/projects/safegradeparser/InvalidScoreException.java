package week9.projects.safegradeparser;

public final class InvalidScoreException extends Exception {
    private final double score;

    public InvalidScoreException(double score, String reason) {
        super(reason);
        this.score = score;
    }

    public double getScore() {
        return score;
    }
}
