package week7.friday.B;

import java.util.Objects;

/**
 * Tuần 7 - Thứ Sáu (Bài B): Thiết kế {@link Address} bất biến và {@link CustomerSnapshot} chứa {@link Address};
 * chứng minh sửa đối tượng nguồn không làm snapshot đổi và giải thích khi nào cần <em>deep copy</em>.
 * <p>
 * Các ca kiểm chứng chính:
 * <ol>
 *     <li>{@link Address} bất biến &amp; hướng tiếp cận hàm (Item 17): {@code withCity/withStreet}
 *         trả về đối tượng mới, giữ nguyên {@code Address} cũ.</li>
 *     <li>Chụp {@link CustomerSnapshot} từ nguồn khả biến {@link Customer}: chia sẻ an toàn cùng
 *         tham chiếu {@link Address} mà không cần deep copy; sửa tên và đổi địa chỉ trên {@code Customer}
 *         nguồn hoàn toàn không làm {@code CustomerSnapshot} đổi.</li>
 *     <li>Xác thực dữ liệu đầu vào (từ chối trường null/trắng).</li>
 *     <li>Đối chứng với {@link MutableAddress} KHÔNG deep copy: sửa địa chỉ nguồn hoặc sửa qua accessor
 *         làm hỏng ngay lập tức tính bất biến của snapshot.</li>
 *     <li>Khắc phục với {@link MutableAddress} BẰNG deep copy ở cả constructor lẫn accessor (Item 50).</li>
 * </ol>
 * <p>
 * Biên dịch và chạy từ thư mục gốc dự án:
 * <pre>
 * mvn -pl month2_array_list_statistics compile
 * java -cp month2_array_list_statistics/target/classes week7.friday.B.CustomerSnapshotDemo
 * </pre>
 */
public class CustomerSnapshotDemo {

    /**
     * Đối chứng BẤT BIẾN NÔNG: chứa {@link MutableAddress} nhưng KHÔNG deep copy.
     */
    record ShallowMutableSnapshot(String customerId, String fullName, MutableAddress address) {
        ShallowMutableSnapshot {
            Objects.requireNonNull(customerId);
            Objects.requireNonNull(fullName);
            Objects.requireNonNull(address); // LỖ HỔNG: giữ trực tiếp tham chiếu mutable từ bên ngoài!
        }
    }

    /**
     * Khắc phục BẤT BIẾN SÂU khi bắt buộc chứa thành phần khả biến {@link MutableAddress} (Item 50):
     * phải deep copy ở CẢ đầu vào (constructor) LẪN đầu ra (accessor).
     */
    record DeepCopiedSnapshot(String customerId, String fullName, MutableAddress address) {
        DeepCopiedSnapshot {
            Objects.requireNonNull(customerId);
            Objects.requireNonNull(fullName);
            Objects.requireNonNull(address, "MutableAddress không được null.");
            // Biên đầu vào: tạo bản sao độc lập trên Heap bằng copy constructor
            address = new MutableAddress(address);
        }

        /**
         * Biên đầu ra: trả về bản sao mới mỗi lần truy xuất để ngăn client gọi
         * {@code snapshot.address().setCity(...)}.
         */
        @Override
        public MutableAddress address() {
            return new MutableAddress(address);
        }
    }

    public static void main(String[] args) {
        verifyImmutableAddressFunctionalApproach();
        verifyMutatingSourceCustomerDoesNotChangeSnapshot();
        verifyValidation();
        verifyShallowCopyLeakWithMutableAddress();
        verifyDeepCopyFixWithMutableAddress();

        System.out.println("\nTất cả ca kiểm thử Address, CustomerSnapshot và Deep Copy đều PASS.");
    }

    private static void verifyImmutableAddressFunctionalApproach() {
        System.out.println("=== 1. ADDRESS BẤT BIẾN & HƯỚNG TIẾP CẬN HÀM (ITEM 17) ===");
        Address hcm = new Address("123 Lê Lợi", "TP.HCM", "700000");
        Address hanoi = hcm.withCity("Hà Nội").withPostalCode("100000");

        System.out.println("Address gốc : " + hcm.format());
        System.out.println("Address mới : " + hanoi.format());

        assertEquals("TP.HCM", hcm.city(), "Address gốc phải giữ nguyên city cũ");
        assertEquals("700000", hcm.postalCode(), "Address gốc phải giữ nguyên postalCode cũ");
        assertEquals("Hà Nội", hanoi.city(), "Address mới phải nhận city mới");
        assertEquals("100000", hanoi.postalCode(), "Address mới phải nhận postalCode mới");
        System.out.println("[PASS] Các phương thức with... tạo Address mới mà không làm đổi Address gốc.");
    }

    private static void verifyMutatingSourceCustomerDoesNotChangeSnapshot() {
        System.out.println("\n=== 2. SỬA ĐỐI TƯỢNG NGUỒN Customer KHÔNG LÀM ĐỔI CustomerSnapshot ===");
        Address initialAddress = new Address("45 Nguyễn Huệ", "TP.HCM", "700000");
        Customer sourceCustomer = new Customer("C001", "Nguyễn Minh An", initialAddress);

        // Chụp snapshot tại thời điểm T0
        CustomerSnapshot snapshotT0 = sourceCustomer.toSnapshot();
        System.out.println("Lúc T0 - Customer nguồn  : " + sourceCustomer);
        System.out.println("Lúc T0 - CustomerSnapshot: " + snapshotT0);

        // Minh họa lợi ích của Address bất biến: snapshot và source chia sẻ an toàn cùng đối tượng Address
        if (snapshotT0.address() != sourceCustomer.getAddress()) {
            throw new AssertionError("Kỳ vọng chia sẻ cùng tham chiếu Address bất biến tại thời điểm chụp T0");
        }
        System.out.println("[INFO] Tại T0: snapshot.address() == source.getAddress() (chia sẻ an toàn, không tốn deep copy).");

        // Thời điểm T1: Sửa toàn bộ thông tin trên đối tượng nguồn Customer
        sourceCustomer.setFullName("Nguyễn Minh An (Đã đổi tên)");
        sourceCustomer.setAddress(sourceCustomer.getAddress().withStreet("99 Trần Hưng Đạo").withCity("Đà Nẵng"));

        // Thử gọi phương thức with... trên snapshot.address() cũng chỉ tạo Address mới, không đổi snapshot
        Address derivedFromSnapshot = snapshotT0.address().withCity("Cần Thơ");

        System.out.println("Lúc T1 - Customer nguồn  : " + sourceCustomer);
        System.out.println("Lúc T1 - Snapshot T0     : " + snapshotT0);
        System.out.println("Address tạo mới từ T0    : " + derivedFromSnapshot.format());

        // Khẳng định snapshotT0 hoàn toàn bất biến so với thời điểm T0
        assertEquals("C001", snapshotT0.customerId(), "customerId của snapshot không đổi");
        assertEquals("Nguyễn Minh An", snapshotT0.fullName(), "fullName của snapshot không đổi");
        assertEquals(new Address("45 Nguyễn Huệ", "TP.HCM", "700000"), snapshotT0.address(),
                "Address của snapshot không đổi dù Customer nguồn đã chuyển địa chỉ");

        // Chụp thêm snapshot T1 để đối chiếu sự khác biệt giữa 2 mốc thời gian
        CustomerSnapshot snapshotT1 = CustomerSnapshot.from(sourceCustomer);
        assertEquals("Đà Nẵng", snapshotT1.address().city(), "Snapshot T1 phản ánh địa chỉ mới của nguồn");
        assertEquals("TP.HCM", snapshotT0.address().city(), "Snapshot T0 vẫn giữ nguyên địa chỉ cũ");
        System.out.println("[PASS] Sửa đối tượng nguồn Customer hoàn toàn không làm thay đổi CustomerSnapshot.");
    }

    private static void verifyValidation() {
        System.out.println("\n=== 3. XÁC THỰC DỮ LIỆU ĐẦU VÀO ===");
        expectIllegalArgument(() -> new Address("  ", "TP.HCM", "700000"), "Address có street trắng");
        expectIllegalArgument(() -> new Address("123 Lê Lợi", null, "700000"), "Address có city null");
        expectIllegalArgument(() -> new CustomerSnapshot("C001", "An", null), "CustomerSnapshot có address null");
        expectIllegalArgument(() -> CustomerSnapshot.from(null), "CustomerSnapshot.from(null)");
    }

    private static void verifyShallowCopyLeakWithMutableAddress() {
        System.out.println("\n=== 4. ĐỐI CHỨNG: NẾU DÙNG MutableAddress MÀ KHÔNG DEEP COPY -> RÒ RỈ BẤT BIẾN ===");
        MutableAddress sourceAddr = new MutableAddress("10 Hai Bà Trưng", "Hà Nội", "100000");
        ShallowMutableSnapshot shallow = new ShallowMutableSnapshot("C002", "Trần Bình", sourceAddr);
        System.out.println("Ban đầu            : " + shallow);

        // Lỗ hổng 1: Sửa trực tiếp đối tượng nguồn MutableAddress
        sourceAddr.setCity("Hải Phòng");
        System.out.println("Sau sửa nguồn      : " + shallow);
        assertEquals("Hải Phòng", shallow.address().getCity(),
                "ShallowMutableSnapshot đã bị đổi ngầm khi sửa đối tượng nguồn!");

        // Lỗ hổng 2: Sửa trực tiếp qua accessor của snapshot
        shallow.address().setStreet("88 Lạch Tray");
        System.out.println("Sau sửa accessor   : " + shallow);
        assertEquals("88 Lạch Tray", shallow.address().getStreet(),
                "ShallowMutableSnapshot đã bị đổi ngầm qua accessor!");

        System.out.println("[CHỨNG MINH] Khi thành phần địa chỉ khả biến, thiếu deep copy sẽ phá vỡ hoàn toàn snapshot.");
    }

    private static void verifyDeepCopyFixWithMutableAddress() {
        System.out.println("\n=== 5. KHẮC PHỤC KHI DÙNG MutableAddress: DEEP COPY Ở CẢ CONSTRUCTOR LẪN ACCESSOR ===");
        MutableAddress sourceAddr = new MutableAddress("10 Hai Bà Trưng", "Hà Nội", "100000");
        DeepCopiedSnapshot deep = new DeepCopiedSnapshot("C002", "Trần Bình", sourceAddr);
        System.out.println("Ban đầu            : " + deep);

        // Tấn công 1: Sửa đối tượng nguồn
        sourceAddr.setCity("Hải Phòng");
        sourceAddr.setStreet("999 Đã Sửa Nguồn");

        // Tấn công 2: Sửa đối tượng lấy ra từ accessor
        deep.address().setCity("Đà Lạt");
        deep.address().setStreet("777 Đã Sửa Accessor");

        System.out.println("Sau 2 cuộc tấn công: " + deep);
        assertEquals("10 Hai Bà Trưng", deep.address().getStreet(), "street trong deep snapshot phải giữ nguyên");
        assertEquals("Hà Nội", deep.address().getCity(), "city trong deep snapshot phải giữ nguyên");
        assertEquals("100000", deep.address().getPostalCode(), "postalCode trong deep snapshot phải giữ nguyên");
        System.out.println("[PASS] Deep copy ở cả đầu vào và đầu ra bảo vệ snapshot trước mọi chỉnh sửa trên MutableAddress.");
    }

    private static void expectIllegalArgument(Runnable action, String label) {
        try {
            action.run();
            throw new AssertionError("Đáng lẽ phải ném IllegalArgumentException ở ca: " + label);
        } catch (IllegalArgumentException ex) {
            System.out.printf("[PASS - TỪ CHỐI] %-36s -> %s%n", label, ex.getMessage());
        }
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(message + " (kỳ vọng=" + expected + ", thực tế=" + actual + ")");
        }
    }
}
