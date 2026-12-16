package project.view;

import java.util.List;
import java.util.Optional;
import project.model.Course;
import project.model.Enrollment;
import project.model.Evaluation;
import project.model.RankedStudent;
import project.model.Student;

/** Controller nhận dữ liệu biểu mẫu và hiển thị kết quả thông qua hợp đồng này. */
public interface GradebookView {
    Optional<String> readLine();
    void showWelcome();
    Optional<String> prompt(String label);
    void showMenu();
    void showPolicyMenu();
    void showMessage(String message);
    void showError(String message);
    void showStudents(List<Student> students);
    void showCourses(List<Course> courses);
    void showStudentDetails(Student student, List<Enrollment> enrollments);
    void showEvaluation(Evaluation evaluation);
    void showRanking(List<RankedStudent> ranking);
}
