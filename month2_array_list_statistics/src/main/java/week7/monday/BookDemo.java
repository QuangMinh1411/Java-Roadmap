package week7.monday;

/**
 * Tuần 7 - Thứ Hai: Minh họa hai đối tượng {@link Book} có vùng tồn kho ({@code available}) độc lập.
 * <p>
 * Nội dung kiểm chứng:
 * <ul>
 *     <li>Tạo hai instance {@code b1} ({@code B1}, tồn kho 2) và {@code b2} ({@code B2}, tồn kho 2).</li>
 *     <li>Giảm tồn kho {@code b1} từ 2 xuống 1 bằng {@link Book#borrowCopy()}.</li>
 *     <li>Xác minh {@code b1.getAvailable() == 1} trong khi {@code b2.getAvailable() == 2} không đổi.</li>
 * </ul>
 * <p>
 * Biên dịch và chạy từ thư mục gốc dự án:
 * <pre>
 * mvn -pl month2_array_list_statistics compile
 * java -cp month2_array_list_statistics/target/classes week7.monday.BookDemo
 * </pre>
 */
public class BookDemo {
    public static void main(String[] args) {
        // 1. Tạo hai đối tượng Book độc lập trên Heap
        Book b1 = new Book("B1", "Java Core", 2);
        Book b2 = new Book("B2", "Clean Code", 2);

        System.out.println("=== TRẠNG THÁI TỒN KHO BAN ĐẦU ===");
        printBook("b1", b1);
        printBook("b2", b2);
        System.out.printf("b1 == b2 ? %b (hai đối tượng độc lập trên Heap)%n", b1 == b2);

        // 2. Giảm tồn kho B1 từ 2 xuống 1
        System.out.println("\n=== GIẢM TỒN KHO B1 TỪ 2 XUỐNG 1 (b1.borrowCopy()) ===");
        b1.borrowCopy();

        // 3. Hiển thị lại trạng thái hai đối tượng
        System.out.println("\n=== TRẠNG THÁI SAU KHI GIẢM B1 ===");
        printBook("b1", b1);
        printBook("b2", b2);

        // 4. Kiểm chứng tồn kho độc lập
        if (b1 == b2) {
            throw new AssertionError("b1 và b2 phải là hai đối tượng khác nhau!");
        }
        if (b1.getAvailable() != 1) {
            throw new AssertionError("Tồn kho của B1 phải giảm từ 2 xuống 1, thực tế: " + b1.getAvailable());
        }
        if (b2.getAvailable() != 2) {
            throw new AssertionError("Tồn kho của B2 phải giữ nguyên 2, thực tế: " + b2.getAvailable());
        }

        System.out.println("\nKết luận: Tồn kho B1 giảm từ 2 xuống " + b1.getAvailable()
                + ", còn tồn kho B2 giữ nguyên " + b2.getAvailable() + ".");
    }

    private static void printBook(String variableName, Book book) {
        System.out.printf("%-2s -> %-46s [identityHash=0x%08x]%n",
                variableName, book, System.identityHashCode(book));
    }
}
