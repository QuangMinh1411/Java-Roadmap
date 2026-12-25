package week9.review;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import week9.review.StudentParser.StudentRecord;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StudentParserTest {
    @Test
    void parsesStudentAndStripsSpaces() {
        StudentRecord student = StudentParser.parseStudent("S1; An; 8");

        assertEquals(new StudentRecord("S1", "An", 8), student);
    }

    @Test
    void rejectsBlankStudentId() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> StudentParser.parseStudent("   ; An; 8"));

        assertTrue(error.getMessage().contains("Mã sinh viên"));
    }

    @Test
    void rejectsMissingField() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> StudentParser.parseStudent("S1; An"));

        assertTrue(error.getMessage().contains("3 trường"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"S1; An;", "S1; An; abc", "S1; An; NaN", "S1; An; 11"})
    void rejectsInvalidScore(String line) {
        assertThrows(IllegalArgumentException.class, () -> StudentParser.parseStudent(line));
    }
}
