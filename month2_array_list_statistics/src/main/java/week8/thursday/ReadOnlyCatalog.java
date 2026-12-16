package week8.thursday;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Danh mục chỉ đọc giữ một bản chụp của danh sách tại thời điểm khởi tạo.
 *
 * <p>Kế thừa {@link java.util.ArrayList} sẽ đưa các phương thức như {@code add},
 * {@code set} và {@code removeIf} vào API công khai. Ghi đè để ném ngoại lệ vẫn cho
 * phép mã gọi biên dịch và còn phải kiểm soát các đường sửa qua {@code listIterator()}
 * hay {@code subList()}. Composition giữ API của danh mục ở mức {@code list} và
 * {@code find}, đồng thời dùng {@link List#copyOf} để bảo vệ danh sách trả về.
 */
public final class ReadOnlyCatalog {
    private final List<Entry> entries;

    public ReadOnlyCatalog(List<Entry> entries) {
        this.entries = List.copyOf(entries);
    }

    /** Trả về danh sách chỉ đọc theo thứ tự đầu vào. */
    public List<Entry> list() {
        return entries;
    }

    /**
     * Tìm mục đầu tiên khớp chính xác với mã, phân biệt hoa thường.
     * Trả về {@link Optional#empty()} nếu mã không có trong danh mục.
     */
    public Optional<Entry> find(String code) {
        Objects.requireNonNull(code, "code");
        return entries.stream()
                .filter(entry -> entry.code().equals(code))
                .findFirst();
    }

    /** Mục bất biến gồm mã và tên. */
    public record Entry(String code, String name) {
        public Entry {
            Objects.requireNonNull(code, "code");
            Objects.requireNonNull(name, "name");
        }
    }
}
