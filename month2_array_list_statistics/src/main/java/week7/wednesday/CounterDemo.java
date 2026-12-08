package week7.wednesday;

/**
 * Tuần 7 - Thứ Tư: Kiểm chứng {@link Counter} với {@code static totalCreated} và biến thực thể {@code value}.
 * <p>
 * Kịch bản:
 * <ol>
 *     <li>Tạo 2 đối tượng {@code c1}, {@code c2} ({@code totalCreated == 2}, {@code value == 0 / 0}).</li>
 *     <li>Tăng {@code c1} 3 lần bằng {@link Counter#increment()}.</li>
 *     <li>Xác nhận {@code Counter.getTotalCreated() == 2}, {@code c1.getValue() == 3}, {@code c2.getValue() == 0}.</li>
 * </ol>
 * <p>
 * Biên dịch và chạy từ thư mục gốc dự án:
 * <pre>
 * mvn -pl month2_array_list_statistics compile
 * java -cp month2_array_list_statistics/target/classes week7.wednesday.CounterDemo
 * </pre>
 */
public class CounterDemo {
    public static void main(String[] args) {
        System.out.println("=== KHỞI TẠO 2 ĐỐI TƯỢNG Counter ===");
        Counter c1 = new Counter();
        Counter c2 = new Counter();

        System.out.printf("Ban đầu -> totalCreated = %d | c1.value = %d | c2.value = %d%n",
                Counter.getTotalCreated(), c1.getValue(), c2.getValue());

        System.out.println("\n=== TĂNG c1 3 LẦN ===");
        for (int i = 1; i <= 3; i++) {
            c1.increment();
            System.out.printf("Lần %d  -> totalCreated = %d | c1.value = %d | c2.value = %d%n",
                    i, Counter.getTotalCreated(), c1.getValue(), c2.getValue());
        }

        if (c1 == c2) {
            throw new AssertionError("c1 và c2 phải là hai đối tượng độc lập!");
        }
        if (Counter.getTotalCreated() != 2) {
            throw new AssertionError("totalCreated phải bằng 2, thực tế: " + Counter.getTotalCreated());
        }
        if (c1.getValue() != 3 || c2.getValue() != 0) {
            throw new AssertionError("Giá trị phải là 3/0, thực tế: " + c1.getValue() + "/" + c2.getValue());
        }

        System.out.printf("%nKết quả kiểm chứng: tổng tạo = %d, giá trị c1/c2 = %d/%d.%n",
                Counter.getTotalCreated(), c1.getValue(), c2.getValue());
    }
}
