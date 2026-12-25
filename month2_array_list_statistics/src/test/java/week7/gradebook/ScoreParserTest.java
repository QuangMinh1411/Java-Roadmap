package week7.gradebook;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ScoreParserTest {
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void rejectsMissingScore(String input) {
        assertThrows(IllegalArgumentException.class, () -> ScoreParser.parse(input));
    }

    @ParameterizedTest
    @ValueSource(strings = {"8.5", " 8.5 "})
    void parsesDecimalScore(String input) {
        assertEquals(8.5, ScoreParser.parse(input));
    }
}
