package week9.friday;

import week9.tuesday.InvalidScoreException;
import week9.tuesday.ScoreParser;

final class Score {
    private double value;

    Score(String initialValue) throws InvalidScoreException {
        value = ScoreParser.parse(initialValue);
    }

    double value() {
        return value;
    }

    void update(String input) throws InvalidScoreException {
        value = ScoreParser.parse(input);
    }
}
