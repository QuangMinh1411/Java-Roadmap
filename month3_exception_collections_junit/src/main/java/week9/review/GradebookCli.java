package week9.review;

import week9.review.GradebookService.CourseGrade;
import week9.review.StudentParser.StudentRecord;
import week9.tuesday.InvalidScoreException;
import week9.tuesday.ScoreParser;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class GradebookCli {
    private GradebookCli() {
    }

    public static void main(String[] args) {
        try {
            if (args.length < 2 || args.length % 2 != 0) {
                throw new IllegalArgumentException(
                        "Truyền dòng 'mã; tên; điểm', số tín chỉ của môn đầu và các cặp điểm, tín chỉ tiếp theo.");
            }

            StudentRecord student = StudentParser.parseStudent(args[0]);
            List<CourseGrade> grades = new ArrayList<>();
            grades.add(new CourseGrade(student.score(), parseCredits(args[1])));
            for (int index = 2; index < args.length; index += 2) {
                double score = ScoreParser.parse(args[index]);
                grades.add(new CourseGrade(score, parseCredits(args[index + 1])));
            }

            double average = new GradebookService().weightedAverage(grades);
            System.out.printf(Locale.ROOT, "%s - %s | Điểm trung bình có trọng số %.6f%n",
                    student.id(), student.name(), average);
        } catch (IllegalArgumentException | InvalidScoreException exception) {
            System.err.println(exception.getMessage());
            System.exit(1);
        }
    }

    private static int parseCredits(String input) {
        try {
            return Integer.parseInt(input.strip());
        } catch (NumberFormatException cause) {
            throw new IllegalArgumentException("Số tín chỉ phải là số nguyên: '" + input + "'.", cause);
        }
    }
}
