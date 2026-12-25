package week9.friday;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import week9.tuesday.InvalidScoreException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ScoreTest {
    @ParameterizedTest
    @CsvSource({
            "0, 0.0",
            "4.99, 4.99",
            "5, 5.00",
            "8, 8.0",
            "10, 10.0"
    })
    void updatesScoreForValidInput(String input, double expected) throws InvalidScoreException {
        Score score = new Score("7.5");

        score.update(input);

        assertEquals(expected, score.value());
    }

    @ParameterizedTest
    @ValueSource(strings = {"-1", "11", "abc"})
    void keepsOldScoreWhenUpdateFails(String input) throws InvalidScoreException {
        Score score = new Score("7.5");

        assertThrows(InvalidScoreException.class, () -> score.update(input));
        assertEquals(7.5, score.value());
    }
}
