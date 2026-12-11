package week7.friday.B;

import java.util.Objects;

/**
 * Phiên bản địa chỉ <strong>khả biến (mutable)</strong> dùng để đối chứng:
 * nếu thành phần địa chỉ bên trong snapshot là kiểu khả biến thay vì {@link Address} bất biến,
 * thì việc sao chép tham chiếu nông (<em>shallow copy</em>) sẽ làm rò rỉ tính bất biến và
 * <strong>bắt buộc phải thực hiện deep copy ở cả đầu vào lẫn đầu ra</strong> (Effective Java Item 50).
 */
public final class MutableAddress {
    private String street;
    private String city;
    private String postalCode;

    public MutableAddress(String street, String city, String postalCode) {
        setStreet(street);
        setCity(city);
        setPostalCode(postalCode);
    }

    /**
     * Copy constructor tạo bản sao độc lập trên Heap (khuyến nghị của Item 50 thay cho {@code clone()}).
     */
    public MutableAddress(MutableAddress other) {
        Objects.requireNonNull(other, "MutableAddress cần sao chép không được null.");
        this.street = other.street;
        this.city = other.city;
        this.postalCode = other.postalCode;
    }

    public String getStreet() {
        return street;
    }

    public String getCity() {
        return city;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setStreet(String street) {
        this.street = requireNonBlank(street, "street");
    }

    public void setCity(String city) {
        this.city = requireNonBlank(city, "city");
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = requireNonBlank(postalCode, "postalCode");
    }

    public String format() {
        return street + ", " + city + " (" + postalCode + ")";
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Trường '" + fieldName + "' của MutableAddress không được null hoặc rỗng.");
        }
        return value.strip();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof MutableAddress that)) {
            return false;
        }
        return street.equals(that.street)
                && city.equals(that.city)
                && postalCode.equals(that.postalCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(street, city, postalCode);
    }

    @Override
    public String toString() {
        return format();
    }
}
