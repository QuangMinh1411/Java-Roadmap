package week9.review;

import org.junit.jupiter.api.Test;
import week9.review.GradebookService.CourseGrade;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GradebookServiceTest {
    private final GradebookService service = new GradebookService();

    @Test
    void weightsScoresByCredits() {
        List<CourseGrade> grades = List.of(new CourseGrade(8, 2), new CourseGrade(6, 1));

        assertEquals(22.0 / 3.0, service.weightedAverage(grades), 1e-9);
    }

    @Test
    void rejectsEmptyGradeList() {
        assertThrows(IllegalArgumentException.class, () -> service.weightedAverage(List.of()));
    }

    @Test
    void rejectsZeroCredits() {
        assertThrows(IllegalArgumentException.class, () -> new CourseGrade(8, 0));
    }
}
