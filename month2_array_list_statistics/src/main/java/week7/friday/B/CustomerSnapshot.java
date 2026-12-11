package week7.friday.B;

/**
 * Ảnh chụp trạng thái khách hàng <strong>bất biến sâu (deeply immutable snapshot)</strong>
 * chứa {@link Address} bất biến (quan hệ Composition — <em>has-a</em>, Chương 8 Mục 8.13 &amp; 8.20).
 * <p>
 * <strong>Tại sao {@code CustomerSnapshot} KHÔNG cần deep copy cho {@link Address}?</strong>
 * <ul>
 *     <li>Mọi trường của {@code CustomerSnapshot} ({@link String}, {@link Address}) đều là kiểu
 *         {@code final} và <em>bất biến sâu</em>.</li>
 *     <li>Theo Effective Java Item 17 (tr. 83 — <em>"Immutable objects can be shared freely"</em>),
 *         {@code CustomerSnapshot} có thể chia sẻ trực tiếp tham chiếu {@code Address} với đối tượng
 *         nguồn {@link Customer} mà không sợ bị sửa đổi ngầm.</li>
 *     <li>Khi {@link Customer} thay đổi địa chỉ, nó chỉ có thể trỏ trường {@code address} của mình
 *         sang một đối tượng {@link Address} <em>mới</em>; đối tượng {@link Address} cũ mà
 *         {@code CustomerSnapshot} đang giữ hoàn toàn không đổi.</li>
 * </ul>
 *
 * @param customerId mã định danh khách hàng (không null, không trắng)
 * @param fullName   họ tên khách hàng tại thời điểm chụp (không null, không trắng)
 * @param address    địa chỉ bất biến tại thời điểm chụp (không null)
 */
public record CustomerSnapshot(String customerId, String fullName, Address address) {

    public CustomerSnapshot {
        customerId = requireNonBlank(customerId, "customerId");
        fullName = requireNonBlank(fullName, "fullName");
        if (address == null) {
            throw new IllegalArgumentException("Address của CustomerSnapshot không được null.");
        }
        // Không cần defensive copy cho address vì Address là record bất biến sâu (Item 17).
    }

    /**
     * Static factory chụp ảnh trạng thái hiện tại từ đối tượng nguồn khả biến {@link Customer}.
     *
     * @param source khách hàng nguồn (không null)
     * @return bản chụp {@code CustomerSnapshot} bất biến độc lập với mọi chỉnh sửa sau này trên {@code source}
     */
    public static CustomerSnapshot from(Customer source) {
        if (source == null) {
            throw new IllegalArgumentException("Đối tượng Customer nguồn không được null.");
        }
        return new CustomerSnapshot(source.getId(), source.getFullName(), source.getAddress());
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Trường '" + fieldName + "' của CustomerSnapshot không được null hoặc chỉ chứa khoảng trắng.");
        }
        return value.strip();
    }
}
