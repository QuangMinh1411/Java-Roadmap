package week7.monday;

/**
 * Mô hình hóa đầu sách với 3 thuộc tính đóng gói {@code private}: {@code id}, {@code title}, và {@code available}.
 * <p>
 * Mỗi đối tượng {@code Book} sở hữu biến thực thể {@code available} (tồn kho) riêng biệt trên Heap,
 * do đó thao tác giảm tồn kho trên một instance không ảnh hưởng tới các instance khác.
 */
public class Book {
    private final String id;
    private String title;
    private int available;

    /**
     * Khởi tạo một đối tượng {@code Book} với dữ liệu hợp lệ.
     *
     * @param id        mã sách (không được {@code null} hoặc rỗng)
     * @param title     tên sách (không được {@code null} hoặc rỗng)
     * @param available số lượng tồn kho ban đầu (phải {@code >= 0})
     * @throws IllegalArgumentException nếu {@code id}/{@code title} rỗng hoặc {@code available < 0}
     */
    public Book(String id, String title, int available) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Mã sách (id) không được null hoặc rỗng.");
        }
        this.id = id.strip();
        setTitle(title);
        setAvailable(available);
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Tên sách (title) không được null hoặc rỗng.");
        }
        this.title = title.strip();
    }

    public int getAvailable() {
        return available;
    }

    public void setAvailable(int available) {
        if (available < 0) {
            throw new IllegalArgumentException("Số lượng tồn kho (available) không được âm.");
        }
        this.available = available;
    }

    /**
     * Giảm tồn kho của riêng đối tượng sách hiện tại ({@code this}) đi 1 bản khi cho mượn.
     *
     * @throws IllegalStateException nếu sách đã hết tồn kho ({@code available == 0})
     */
    public void borrowCopy() {
        if (available == 0) {
            throw new IllegalStateException("Sách '" + id + "' đã hết bản sẵn có để mượn.");
        }
        this.available--;
    }

    /**
     * Tăng tồn kho của riêng đối tượng sách hiện tại ({@code this}) thêm 1 bản khi trả sách.
     */
    public void returnCopy() {
        this.available++;
    }

    @Override
    public String toString() {
        return String.format("Book{id='%s', title='%s', available=%d}", id, title, available);
    }
}
