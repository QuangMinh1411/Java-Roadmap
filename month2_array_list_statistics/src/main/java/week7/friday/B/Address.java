package week7.friday.B;

/**
 * Đối tượng giá trị (Value Object) {@code Address} <strong>bất biến sâu (deeply immutable)</strong>.
 * <p>
 * Thiết kế tuân thủ:
 * <ul>
 *     <li>Chương 8 (Mục 8.20): dùng {@code record} với <em>compact constructor</em> để xác thực bất biến lớp.</li>
 *     <li>Effective Java Item 17 (5 quy tắc bất biến): lớp {@code final}, mọi trường {@code private final},
 *         không có mutator, mọi thành phần ({@link String}) đều bất biến nên có thể chia sẻ tham chiếu tự do
 *         (<em>freely shared</em>) giữa nhiều đối tượng mà không cần bản sao phòng vệ.</li>
 *     <li>Hướng tiếp cận hàm (<em>Functional Approach</em> — Item 17, tr. 82): các phương thức
 *         {@link #withStreet(String)}, {@link #withCity(String)}, {@link #withPostalCode(String)}
 *         luôn trả về một thực thể {@code Address} mới thay vì sửa đối tượng hiện tại.</li>
 * </ul>
 *
 * @param street     số nhà và tên đường (không null, không trắng)
 * @param city       thành phố / tỉnh (không null, không trắng)
 * @param postalCode mã bưu chính (không null, không trắng)
 */
public record Address(String street, String city, String postalCode) {

    public Address {
        street = requireNonBlank(street, "street");
        city = requireNonBlank(city, "city");
        postalCode = requireNonBlank(postalCode, "postalCode");
    }

    /**
     * Trả về một {@code Address} mới với {@code street} thay đổi; giữ nguyên đối tượng hiện tại.
     */
    public Address withStreet(String newStreet) {
        return new Address(newStreet, this.city, this.postalCode);
    }

    /**
     * Trả về một {@code Address} mới với {@code city} thay đổi; giữ nguyên đối tượng hiện tại.
     */
    public Address withCity(String newCity) {
        return new Address(this.street, newCity, this.postalCode);
    }

    /**
     * Trả về một {@code Address} mới với {@code postalCode} thay đổi; giữ nguyên đối tượng hiện tại.
     */
    public Address withPostalCode(String newPostalCode) {
        return new Address(this.street, this.city, newPostalCode);
    }

    /**
     * Định dạng địa chỉ dễ đọc phục vụ in ấn và log.
     */
    public String format() {
        return street + ", " + city + " (" + postalCode + ")";
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Trường '" + fieldName + "' của Address không được null hoặc chỉ chứa khoảng trắng.");
        }
        return value.strip();
    }
}
