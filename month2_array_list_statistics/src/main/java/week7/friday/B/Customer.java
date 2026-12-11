package week7.friday.B;

/**
 * Thực thể nguồn <strong>khả biến (mutable)</strong> đại diện cho khách hàng đang hoạt động.
 * <p>
 * Trạng thái của {@code Customer} có thể thay đổi theo thời gian ({@link #setFullName(String)},
 * {@link #setAddress(Address)}), thể hiện quan hệ Hợp thành (Composition — <em>has-a</em>, Chương 8 Mục 8.13)
 * khi chứa một {@link Address} bất biến.
 * <p>
 * Vì {@code Customer} là đối tượng nguồn khả biến, khi cần lưu trạng thái tại một thời điểm cố định
 * (ví dụ lập hóa đơn, ghi log đơn hàng, truyền sang luồng khác), ta chụp ra {@link CustomerSnapshot}.
 */
public final class Customer {
    private final String id;
    private String fullName;
    private Address address;

    public Customer(String id, String fullName, Address address) {
        this.id = requireNonBlank(id, "id");
        setFullName(fullName);
        setAddress(address);
    }

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public Address getAddress() {
        return address;
    }

    public void setFullName(String fullName) {
        this.fullName = requireNonBlank(fullName, "fullName");
    }

    /**
     * Cập nhật địa chỉ khách hàng bằng cách gán sang tham chiếu {@link Address} bất biến mới.
     */
    public void setAddress(Address address) {
        if (address == null) {
            throw new IllegalArgumentException("Address của Customer không được null.");
        }
        this.address = address;
    }

    /**
     * Chụp lại trạng thái hiện tại của khách hàng thành một {@link CustomerSnapshot} bất biến.
     */
    public CustomerSnapshot toSnapshot() {
        return CustomerSnapshot.from(this);
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Trường '" + fieldName + "' của Customer không được null hoặc chỉ chứa khoảng trắng.");
        }
        return value.strip();
    }

    @Override
    public String toString() {
        return "Customer{id='" + id + "', fullName='" + fullName + "', address=" + address.format() + "}";
    }
}
