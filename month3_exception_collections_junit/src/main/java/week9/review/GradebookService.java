package week9.review;

import java.util.List;

public final class GradebookService {
    public double weightedAverage(List<CourseGrade> grades) {
        if (grades.isEmpty()) {
            throw new IllegalArgumentException("Cần ít nhất một điểm môn học.");
        }

        double weightedSum = 0;
        long totalCredits = 0;
        for (CourseGrade grade : grades) {
            weightedSum += grade.score() * grade.credits();
            totalCredits += grade.credits();
        }
        return weightedSum / totalCredits;
    }

    public record CourseGrade(double score, int credits) {
        public CourseGrade {
            if (!Double.isFinite(score) || score < 0 || score > 10) {
                throw new IllegalArgumentException("Điểm phải nằm trong khoảng [0, 10].");
            }
            if (credits <= 0) {
                throw new IllegalArgumentException("Số tín chỉ phải lớn hơn 0.");
            }
        }
    }
}
