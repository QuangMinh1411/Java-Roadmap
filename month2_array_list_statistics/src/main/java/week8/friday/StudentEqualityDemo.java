package week8.friday;

public class StudentEqualityDemo {
    public static void main(String[] args) {
        Student first = new Student("S001", "An");
        // Tạo chuỗi riêng để kiểm tra so sánh mã theo giá trị.
        Student second = new Student(new String("S001"), "Bình");
        Student third = new Student("S001", "Chi");
        Student differentId = new Student("S002", "An");

        check(first.equals(first), "Tính phản xạ");
        check(first.equals(second) && second.equals(first), "Tính đối xứng khi cùng mã và khác tên");
        check(second.equals(third) && first.equals(third), "Tính bắc cầu");
        check(first.hashCode() == second.hashCode() && second.hashCode() == third.hashCode(),
                "Các sinh viên bằng nhau có cùng hashCode");
        check(!first.equals(null), "So sánh với null trả về false");
        check(!first.equals(differentId), "Cùng tên và khác mã thì không bằng nhau");
        check(first.toString().equals("Student{id='S001', name='An'}"), "toString hiển thị mã và tên");

        System.out.println(first);
        System.out.println(second);
        System.out.println("Đạt tất cả kiểm tra của Bài A.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
