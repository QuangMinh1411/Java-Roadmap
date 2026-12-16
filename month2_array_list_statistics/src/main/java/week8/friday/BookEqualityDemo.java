package week8.friday;

public class BookEqualityDemo {
    public static void main(String[] args) {
        Book first = new Book("9780134685991", "Effective Java");
        // Dùng hai đối tượng String riêng để kiểm tra ISBN được so sánh theo giá trị.
        Book sameIsbn = new Book(new String("9780134685991"), "Effective Java, ấn bản thứ ba");
        Book differentIsbn = new Book("9780132350884", "Effective Java");

        check(first.equals(sameIsbn) && sameIsbn.equals(first), "Cùng ISBN và khác tiêu đề vẫn bằng nhau");
        check(first.hashCode() == sameIsbn.hashCode(), "Hai sách cùng ISBN có cùng hashCode");
        check(!first.equals(differentIsbn), "Cùng tiêu đề và khác ISBN thì không bằng nhau");

        System.out.println(first);
        System.out.println(sameIsbn);
        System.out.println(differentIsbn);
        System.out.println("Đạt tất cả kiểm tra của Bài B.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
