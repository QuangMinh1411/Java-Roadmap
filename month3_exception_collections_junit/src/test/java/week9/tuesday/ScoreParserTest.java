package week9.tuesday;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ScoreParserTest {
    @Test
    void acceptsAsciiWhitespaceAroundScore() throws InvalidScoreException {
        assertEquals(8.5, ScoreParser.parse(" \t8.5\n "));
    }

    @Test
    void acceptsUnicodeWhitespaceAroundScore() throws InvalidScoreException {
        assertEquals(8.5, ScoreParser.parse("\u20038.5\u2003"));
    }

    @ParameterizedTest
    @CsvSource({"0, 0.0", "10, 10.0"})
    void acceptsInclusiveBoundaries(String input, double expected) throws InvalidScoreException {
        assertEquals(expected, ScoreParser.parse(input));
    }

    @Test
    void rejectsNullAsMissingInput() {
        InvalidScoreException error = assertThrows(InvalidScoreException.class, () -> ScoreParser.parse(null));

        assertNull(error.getCause());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " \t\n", "abc"})
    void rejectsMalformedInputAndPreservesCause(String input) {
        InvalidScoreException error = assertThrows(InvalidScoreException.class, () -> ScoreParser.parse(input));

        assertInstanceOf(NumberFormatException.class, error.getCause());
    }

    @ParameterizedTest
    @ValueSource(strings = {"NaN", "Infinity", "-0.01", "10.01"})
    void rejectsNonFiniteOrOutOfRangeScore(String input) {
        InvalidScoreException error = assertThrows(InvalidScoreException.class, () -> ScoreParser.parse(input));

        assertNull(error.getCause());
    }
}
