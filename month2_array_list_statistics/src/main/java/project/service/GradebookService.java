package project.service;

import project.model.Course;
import project.model.Enrollment;
import project.model.Evaluation;
import project.model.RankedStudent;
import project.model.Student;
import project.model.policy.GradingPolicy;

import java.math.BigDecimal;
import java.math.MathContext;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.OptionalDouble;

public final class GradebookService {
    private final Map<String, Student> students = new LinkedHashMap<>();
    private final Map<String, Course> courses = new LinkedHashMap<>();
    private final List<Enrollment> enrollments = new ArrayList<>();

    public void addStudent(String id, String name) {
        Student student = new Student(id, name);
        if (students.putIfAbsent(student.id(), student) != null) {
            throw new IllegalArgumentException("Trùng mã sinh viên " + student.id());
        }
    }

    public void addCourse(String code, String name, int credits) {
        Course course = new Course(code, name, credits);
        if (courses.putIfAbsent(course.getCode(), course) != null) {
            throw new IllegalArgumentException("Trùng mã môn " + course.getCode());
        }
    }

    public Student findStudent(String id) {
        String key = Student.normalizeId(id);
        Student student = students.get(key);
        if (student == null) {
            throw new IllegalArgumentException("Không tìm thấy sinh viên " + key);
        }
        return student;
    }

    public Course findCourse(String code) {
        String key = Course.normalizeCode(code);
        Course course = courses.get(key);
        if (course == null) {
            throw new IllegalArgumentException("Không tìm thấy môn " + key);
        }
        return course;
    }

    public List<Course> listCourses() {
        return List.copyOf(courses.values());
    }

    public List<Student> searchByName(String keyword) {
        if (keyword == null) {
            throw new IllegalArgumentException("Từ khóa không được null.");
        }
        String query = searchKey(keyword);
        List<Student> matches = new ArrayList<>();
        for (Student student : students.values()) {
            if (searchKey(student.name()).contains(query)) {
                matches.add(student);
            }
        }
        return List.copyOf(matches);
    }

    private static String searchKey(String text) {
        return Normalizer.normalize(text.strip().toLowerCase(Locale.ROOT), Normalizer.Form.NFC);
    }

    public void enroll(String studentId, String courseCode) {
        Student student = findStudent(studentId);
        Course course = findCourse(courseCode);
        if (indexOf(student, course) >= 0) {
            throw new IllegalArgumentException(student.id() + " đã đăng ký " + course.getCode());
        }
        enrollments.add(new Enrollment(student, course, OptionalDouble.empty()));
    }

    public void updateScore(String studentId, String courseCode, double score) {
        Student student = findStudent(studentId);
        Course course = findCourse(courseCode);
        int index = indexOf(student, course);
        if (index < 0) {
            throw new IllegalArgumentException(student.id() + " chưa đăng ký " + course.getCode());
        }
        // Constructor kiểm tra điểm trước khi thay bản ghi cũ.
        Enrollment updated = new Enrollment(student, course, OptionalDouble.of(score));
        enrollments.set(index, updated);
    }

    private int indexOf(Student student, Course course) {
        for (int i = 0; i < enrollments.size(); i++) {
            Enrollment entry = enrollments.get(i);
            if (entry.student().equals(student) && entry.course().equals(course)) {
                return i;
            }
        }
        return -1;
    }

    public List<Enrollment> enrollmentsOf(String studentId) {
        Student student = findStudent(studentId);
        List<Enrollment> result = new ArrayList<>();
        for (Enrollment entry : enrollments) {
            if (entry.student().equals(student)) {
                result.add(entry);
            }
        }
        return List.copyOf(result);
    }

    public double weightedAverage(String studentId) {
        List<Enrollment> entries = enrollmentsOf(studentId);
        if (entries.isEmpty()) {
            throw new IllegalStateException(studentId + " chưa đăng ký môn nào.");
        }
        BigDecimal points = BigDecimal.ZERO;
        long credits = 0;
        for (Enrollment entry : entries) {
            if (entry.score().isEmpty()) {
                throw new IllegalStateException(entry.student().id() + " thiếu điểm " + entry.course().getCode());
            }
            int weight = entry.course().getCredits();
            BigDecimal score = BigDecimal.valueOf(entry.score().getAsDouble());
            points = points.add(score.multiply(BigDecimal.valueOf(weight)));
            credits += weight;
        }
        return points.divide(BigDecimal.valueOf(credits), MathContext.DECIMAL128).doubleValue();
    }

    public Evaluation evaluate(String studentId, GradingPolicy policy) {
        double average = weightedAverage(studentId);
        return new Evaluation(average, policy.classify(average));
    }

    public List<RankedStudent> ranking() {
        List<RankedStudent> rows = new ArrayList<>();
        for (Student student : students.values()) {
            rows.add(new RankedStudent(student, weightedAverage(student.id())));
        }
        rows.sort(Comparator.comparingDouble(RankedStudent::average).reversed()
                .thenComparing(row -> row.student().id()));
        return List.copyOf(rows);
    }
}
