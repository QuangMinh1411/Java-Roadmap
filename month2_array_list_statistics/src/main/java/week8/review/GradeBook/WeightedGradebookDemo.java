package week8.review.GradeBook;

import java.util.Locale;

public final class WeightedGradebookDemo {
    private static final String JAVA = "JAVA";
    private static final String SQL = "SQL";
    private static final String OOP = "OOP";

    public static void main(String[] args) {
        WeightedGradebook example = new WeightedGradebook();
        example.addCourse(JAVA, "Java", 2);
        example.addCourse(SQL, "SQL", 1);
        example.addStudent("S001", "An");
        example.addScore("S001", JAVA, 8);
        example.addScore("S001", SQL, 6);
        System.out.printf(Locale.ROOT, "(8 × 2 + 6 × 1) / (2 + 1) = 22/3 ≈ %.6f%n%n",
                example.weightedAverage("S001"));

        WeightedGradebook gradebook = seed10();
        System.out.println("Bảng xếp hạng 10 sinh viên (Java × 2, SQL × 1, OOP × 3)");
        int position = 1;
        for (WeightedGradebook.RankedStudent student : gradebook.ranking()) {
            System.out.printf(Locale.ROOT, "%2d. %s  %-8s  %.6f%n", position++, student.id(),
                    student.name(), student.weightedAverage());
        }

        System.out.printf(Locale.ROOT, "%nĐổi policy cho S001 (cùng điểm trung bình %.6f)%n",
                gradebook.weightedAverage("S001"));
        System.out.println("Policy ba mức → " + gradebook.classify("S001", GradingPolicy.THREE_LEVELS).label());
        System.out.println("Policy đạt từ 8 → " + gradebook.classify("S001", GradingPolicy.PASS_FROM_EIGHT).label());
    }

    public static WeightedGradebook seed10() {
        WeightedGradebook gradebook = new WeightedGradebook();
        gradebook.addCourse(JAVA, "Java", 2);
        gradebook.addCourse(SQL, "SQL", 1);
        gradebook.addCourse(OOP, "Lập trình hướng đối tượng", 3);

        addStudentWithScores(gradebook, "S004", "Dung", 9, 8, 7);
        addStudentWithScores(gradebook, "S007", "Giang", 9, 10, 7);
        addStudentWithScores(gradebook, "S009", "Khánh", 6, 7, 8);
        addStudentWithScores(gradebook, "S002", "Bình", 8, 9, 8);
        addStudentWithScores(gradebook, "S010", "Linh", 10, 9, 10);
        addStudentWithScores(gradebook, "S001", "An", 8, 6, 7);
        addStudentWithScores(gradebook, "S003", "Chi", 7, 7, 6);
        addStudentWithScores(gradebook, "S006", "Phúc", 9, 9, 9);
        addStudentWithScores(gradebook, "S005", "Hà", 7.5, 9, 8);
        addStudentWithScores(gradebook, "S008", "Huy", 6, 6, 5);
        return gradebook;
    }

    private static void addStudentWithScores(WeightedGradebook gradebook, String id, String name,
                                             double javaScore, double sqlScore, double oopScore) {
        gradebook.addStudent(id, name);
        gradebook.addScore(id, JAVA, javaScore);
        gradebook.addScore(id, SQL, sqlScore);
        gradebook.addScore(id, OOP, oopScore);
    }
}
