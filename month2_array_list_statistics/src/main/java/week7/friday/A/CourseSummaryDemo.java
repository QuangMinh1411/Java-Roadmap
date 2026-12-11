package week7.friday.A;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Tuần 7 - Thứ Sáu: Kiểm chứng thiết kế bất biến &amp; bản sao phòng vệ ({@code List.copyOf})
 * theo Chương 8 ({@code record} + compact constructor) và Effective Java (Items 15–17, Item 50).
 * <p>
 * Các ca kiểm chứng chính:
 * <ol>
 *     <li>Tạo {@link CourseSummary} từ {@code ArrayList<String>}; sửa list gốc sau khi tạo
 *         ({@code add}, {@code set}, {@code remove}, {@code clear}) không làm thay đổi {@code CourseSummary}.</li>
 *     <li>Thử sửa list trả về từ accessor {@link CourseSummary#studentNames()} đều bị từ chối với
 *         {@link UnsupportedOperationException}.</li>
 *     <li>Xác thực dữ liệu đầu vào (tên khóa học rỗng, list {@code null}, phần tử {@code null}/trắng).</li>
 *     <li>Chứng minh <strong>bất biến nông (shallow immutability)</strong>: nếu phần tử trong list là kiểu
 *         <em>mutable</em> ({@link MutableStudent}), riêng {@code List.copyOf} là <strong>chưa đủ</strong>.</li>
 *     <li>Chứng minh cách khắc phục đạt <strong>bất biến sâu (deep immutability)</strong> bằng deep copy
 *         từng phần tử ở cả constructor lẫn accessor.</li>
 * </ol>
 * <p>
 * Biên dịch và chạy từ thư mục gốc dự án:
 * <pre>
 * mvn -pl month2_array_list_statistics compile
 * java -cp month2_array_list_statistics/target/classes week7.friday.CourseSummaryDemo
 * </pre>
 */
public class CourseSummaryDemo {

    /**
     * Ví dụ ĐỐI CHỨNG — BẤT BIẾN NÔNG (Shallow Immutability):
     * Dù đã dùng {@code List.copyOf(students)} trong compact constructor,
     * từng phần tử {@link MutableStudent} vẫn dùng chung tham chiếu Heap với bên ngoài.
     */
    record ShallowMutableCourseSummary(String courseName, List<MutableStudent> students) {
        ShallowMutableCourseSummary {
            if (courseName == null || courseName.isBlank()) {
                throw new IllegalArgumentException("Tên khóa học không hợp lệ.");
            }
            Objects.requireNonNull(students, "Danh sách học viên không được null.");
            students = List.copyOf(students); // Chỉ bảo vệ cấu trúc List, KHÔNG sao chép đối tượng MutableStudent!
        }
    }

    /**
     * Ví dụ KHẮC PHỤC — BẤT BIẾN SÂU (Deep Immutability) khi bắt buộc chứa phần tử mutable:
     * Phải sao chép từng phần tử ở CẢ đầu vào (constructor) LẪN đầu ra (accessor).
     */
    record DeepMutableCourseSummary(String courseName, List<MutableStudent> students) {
        DeepMutableCourseSummary {
            if (courseName == null || courseName.isBlank()) {
                throw new IllegalArgumentException("Tên khóa học không hợp lệ.");
            }
            Objects.requireNonNull(students, "Danh sách học viên không được null.");
            // Defensive copy từng phần tử mutable trước khi khóa cấu trúc List bằng List.copyOf
            List<MutableStudent> clonedElements = new ArrayList<>(students.size());
            for (MutableStudent student : students) {
                Objects.requireNonNull(student, "Phần tử học viên không được null.");
                clonedElements.add(new MutableStudent(student));
            }
            students = List.copyOf(clonedElements);
        }

        /**
         * Ghi đè accessor: phải trả về bản sao mới của từng phần tử mutable,
         * nếu không client vẫn gọi được {@code summary.students().get(0).setName(...)}.
         */
        @Override
        public List<MutableStudent> students() {
            return students.stream()
                    .map(MutableStudent::new)
                    .toList(); // Java 16+: trả về Unmodifiable List chứa các bản sao độc lập
        }
    }

    public static void main(String[] args) {
        verifyMutatingOriginalListDoesNotChangeSummary();
        verifyMutatingAccessorListIsRejected();
        verifyInputValidation();
        verifyShallowImmutabilityWithMutableElements();
        verifyDeepCopyFixForMutableElements();

        System.out.println("\nTất cả ca kiểm thử bất biến và defensive copy đều PASS.");
    }

    private static void verifyMutatingOriginalListDoesNotChangeSummary() {
        System.out.println("=== 1. SỬA LIST GỐC SAU KHI TẠO KHÔNG ĐỔI CourseSummary ===");
        List<String> originalNames = new ArrayList<>(List.of("An", "Bình", "Chi"));
        CourseSummary summary = new CourseSummary("Java Core", originalNames);
        List<String> expectedSnapshot = List.of("An", "Bình", "Chi");

        System.out.println("Ban đầu   - originalNames : " + originalNames);
        System.out.println("Ban đầu   - CourseSummary : " + summary);

        // Sửa mạnh danh sách gốc sau khi đã khởi tạo CourseSummary
        originalNames.add("Dũng");
        originalNames.set(0, "HACKER");
        originalNames.remove("Bình");

        System.out.println("Sau sửa 1 - originalNames : " + originalNames);
        System.out.println("Sau sửa 1 - CourseSummary : " + summary);
        assertEquals(expectedSnapshot, summary.studentNames(),
                "CourseSummary không được đổi khi thêm/sửa/xóa trên list gốc");

        originalNames.clear();
        System.out.println("Sau clear - originalNames : " + originalNames);
        System.out.println("Sau clear - CourseSummary : " + summary);
        assertEquals(expectedSnapshot, summary.studentNames(),
                "CourseSummary không được đổi khi clear() list gốc");
        assertEquals(3, summary.studentCount(), "Số lượng học viên phải giữ nguyên là 3");
        System.out.println("[PASS] Sửa hoặc xóa sạch list gốc hoàn toàn không ảnh hưởng CourseSummary.");
    }

    private static void verifyMutatingAccessorListIsRejected() {
        System.out.println("\n=== 2. THỬ SỬA LIST TỪ ACCESSOR BỊ TỪ CHỐI (UnsupportedOperationException) ===");
        CourseSummary summary = new CourseSummary("Data Structures", new ArrayList<>(List.of("An", "Bình")));
        List<String> exposedNames = summary.studentNames();

        expectUnsupported(() -> exposedNames.add("Chi"), "summary.studentNames().add(\"Chi\")");
        expectUnsupported(() -> exposedNames.set(0, "HACKER"), "summary.studentNames().set(0, \"HACKER\")");
        expectUnsupported(() -> exposedNames.remove(0), "summary.studentNames().remove(0)");
        expectUnsupported(exposedNames::clear, "summary.studentNames().clear()");

        assertEquals(List.of("An", "Bình"), summary.studentNames(),
                "Danh sách trong CourseSummary phải giữ nguyên sau mọi nỗ lực sửa qua accessor");
        System.out.println("[PASS] Mọi thao tác sửa danh sách từ accessor đều bị từ chối.");
    }

    private static void verifyInputValidation() {
        System.out.println("\n=== 3. XÁC THỰC DỮ LIỆU ĐẦU VÀO TRONG COMPACT CONSTRUCTOR ===");
        expectException(IllegalArgumentException.class,
                () -> new CourseSummary("   ", List.of("An")),
                "courseName chỉ chứa khoảng trắng");
        expectException(IllegalArgumentException.class,
                () -> new CourseSummary("Java", null),
                "studentNames là null");
        expectException(IllegalArgumentException.class,
                () -> new CourseSummary("Java", List.of("An", "   ")),
                "studentNames chứa tên học viên trống");

        List<String> listWithNull = new ArrayList<>();
        listWithNull.add("An");
        listWithNull.add(null);
        expectException(NullPointerException.class,
                () -> new CourseSummary("Java", listWithNull),
                "studentNames chứa phần tử null (List.copyOf từ chối)");
    }

    private static void verifyShallowImmutabilityWithMutableElements() {
        System.out.println("\n=== 4. BẪY BẤT BIẾN NÔNG: List.copyOf KHÔNG BẢO VỆ PHẦN TỬ MUTABLE ===");
        MutableStudent alice = new MutableStudent("S01", "Alice");
        MutableStudent bob = new MutableStudent("S02", "Bob");
        List<MutableStudent> rawList = new ArrayList<>(List.of(alice, bob));

        ShallowMutableCourseSummary shallow = new ShallowMutableCourseSummary("OOP Lab", rawList);
        System.out.println("Ban đầu            : " + shallow);

        // (a) Cấu trúc List vẫn được bảo vệ bởi List.copyOf
        rawList.add(new MutableStudent("S03", "Charlie"));
        assertEquals(2, shallow.students().size(), "List.copyOf vẫn chặn thay đổi cấu trúc từ list gốc");
        expectUnsupported(() -> shallow.students().add(new MutableStudent("S04", "Dave")),
                "shallow.students().add(...)");

        // (b) LỖ HỔNG 1: Sửa trực tiếp đối tượng mutable qua tham chiếu gốc
        alice.setName("Alice (BỊ SỬA TỪ NGOÀI)");
        System.out.println("Sau alice.setName  : " + shallow);
        assertEquals("Alice (BỊ SỬA TỪ NGOÀI)", shallow.students().get(0).getName(),
                "Phần tử trong ShallowMutableCourseSummary đã bị biến đổi ngầm qua tham chiếu gốc!");

        // (c) LỖ HỔNG 2: Sửa trực tiếp đối tượng mutable lấy ra từ accessor
        shallow.students().get(1).setName("Bob (BỊ SỬA QUA ACCESSOR)");
        System.out.println("Sau accessor.set   : " + shallow);
        assertEquals("Bob (BỊ SỬA QUA ACCESSOR)", shallow.students().get(1).getName(),
                "Phần tử trong ShallowMutableCourseSummary đã bị biến đổi qua accessor!");

        System.out.println("[CHỨNG MINH] Dù đã dùng List.copyOf, phần tử mutable vẫn phá vỡ tính bất biến.");
    }

    private static void verifyDeepCopyFixForMutableElements() {
        System.out.println("\n=== 5. KHẮC PHỤC BẤT BIẾN SÂU: DEEP COPY Ở CẢ CONSTRUCTOR LẪN ACCESSOR ===");
        MutableStudent alice = new MutableStudent("S01", "Alice");
        MutableStudent bob = new MutableStudent("S02", "Bob");
        List<MutableStudent> rawList = new ArrayList<>(List.of(alice, bob));

        DeepMutableCourseSummary deep = new DeepMutableCourseSummary("OOP Lab Safe", rawList);
        System.out.println("Ban đầu            : " + deep);

        // Thử tấn công cả 3 hướng: sửa list gốc, sửa phần tử gốc, sửa phần tử từ accessor
        rawList.clear();
        alice.setName("HACKED-ORIGIN");
        deep.students().get(1).setName("HACKED-ACCESSOR");
        expectUnsupported(() -> deep.students().add(new MutableStudent("S03", "Eve")),
                "deep.students().add(...)");

        System.out.println("Sau mọi cuộc tấn công: " + deep);
        assertEquals("Alice", deep.students().get(0).getName(), "Tên Alice trong deep summary phải giữ nguyên");
        assertEquals("Bob", deep.students().get(1).getName(), "Tên Bob trong deep summary phải giữ nguyên");
        assertEquals(2, deep.students().size(), "Số học viên trong deep summary phải giữ nguyên là 2");
        System.out.println("[PASS] Deep copy từng phần tử ở cả constructor và accessor đảm bảo bất biến sâu.");
    }

    private static void expectUnsupported(Runnable action, String label) {
        expectException(UnsupportedOperationException.class, action, label);
    }

    private static <T extends Throwable> void expectException(Class<T> expectedType, Runnable action, String label) {
        try {
            action.run();
            throw new AssertionError("Đáng lẽ phải ném " + expectedType.getSimpleName() + " ở ca: " + label);
        } catch (Throwable ex) {
            if (!expectedType.isInstance(ex)) {
                throw new AssertionError("Kỳ vọng " + expectedType.getSimpleName()
                        + " nhưng nhận " + ex.getClass().getSimpleName() + " ở ca: " + label, ex);
            }
            System.out.printf("[PASS - TỪ CHỐI] %-48s -> %s%n",
                    label, expectedType.getSimpleName() + (ex.getMessage() != null ? ": " + ex.getMessage() : ""));
        }
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(message + " (kỳ vọng=" + expected + ", thực tế=" + actual + ")");
        }
    }
}
