package project.fixture;

import project.service.GradebookService;

public final class GradebookFixture {
    private GradebookFixture() {}

    public static GradebookService create() {
        GradebookService book = new GradebookService();
        book.addCourse("JAVA", "Java cơ bản", 2);
        book.addCourse("SQL", "Cơ sở dữ liệu", 1);
        book.addCourse("OOP", "Lập trình hướng đối tượng", 3);

        // Điểm theo thứ tự JAVA, SQL, OOP. S001 chỉ đăng ký hai môn đầu.
        addStudent(book, "S001", "Nguyễn Minh An", 8, 6);
        addStudent(book, "S007", "Trần Hà Giang", 9, 10, 7);
        addStudent(book, "S003", "Lê Ngọc Ánh", 7, 7, 6);
        addStudent(book, "S004", "Đặng Anh Dũng", 9, 8, 7);
        addStudent(book, "S005", "Vũ Thu Hà", 7.5, 9, 8);
        addStudent(book, "S006", "Phạm Hoàng Phúc", 9, 9, 9);
        addStudent(book, "S002", "Nguyễn Bình", 8, 9, 8);
        addStudent(book, "S008", "Đỗ Quang Huy", 6, 6, 5);
        addStudent(book, "S009", "Bùi Gia Khánh", 6, 7, 8);
        addStudent(book, "S010", "Võ Mỹ Linh", 10, 9, 10);
        return book;
    }

    private static void addStudent(GradebookService book, String id, String name, double... scores) {
        book.addStudent(id, name);
        var courses = book.listCourses();
        for (int i = 0; i < scores.length; i++) {
            String code = courses.get(i).getCode();
            book.enroll(id, code);
            book.updateScore(id, code, scores[i]);
        }
    }
}
