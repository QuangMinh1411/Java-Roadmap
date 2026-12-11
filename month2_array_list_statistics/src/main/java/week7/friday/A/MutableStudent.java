package week7.friday.A;

import java.util.Objects;

/**
 * Lớp học viên <strong>khả biến (mutable)</strong> dùng để minh họa sự khác biệt giữa
 * <em>bất biến nông (shallow immutability)</em> và <em>bất biến sâu (deep immutability)</em>
 * khi lưu đối tượng khả biến bên trong {@code List.copyOf(...)}.
 * <p>
 * Cung cấp hàm tạo sao chép (copy constructor) thay cho {@code clone()} theo khuyến nghị
 * Effective Java Item 50 để hỗ trợ sao chép sâu (deep copy) an toàn.
 */
public final class MutableStudent {
    private final String id;
    private String name;

    public MutableStudent(String id, String name) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Mã học viên không được null hoặc rỗng.");
        }
        this.id = id.strip();
        setName(name);
    }

    /**
     * Hàm tạo sao chép (copy constructor) tạo một bản sao độc lập trên Heap.
     */
    public MutableStudent(MutableStudent other) {
        Objects.requireNonNull(other, "Đối tượng MutableStudent cần sao chép không được null.");
        this.id = other.id;
        this.name = other.name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    /**
     * Mutator làm thay đổi trực tiếp trạng thái nội tại của đối tượng {@code MutableStudent}.
     */
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Tên học viên không được null hoặc rỗng.");
        }
        this.name = name.strip();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof MutableStudent that)) {
            return false;
        }
        return id.equals(that.id) && name.equals(that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name);
    }

    @Override
    public String toString() {
        return id + ":" + name;
    }
}
