package week10.friday;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Objects;

/** Mô phỏng undo thao tác thêm: phần tử thêm sau được hoàn tác trước (LIFO). */
public final class UndoHistory {
    private final Deque<String> additions = new ArrayDeque<>();

    /** Thêm một phần tử; từ chối null bằng NullPointerException. */
    public void add(String value) {
        additions.addLast(Objects.requireNonNull(value, "Giá trị không được null."));
    }

    /**
     * Xóa lần thêm gần nhất và trả thông báo. Khi rỗng, trả thông báo,
     * không đổi trạng thái và không ném NoSuchElementException.
     */
    public String undo() {
        String removed = additions.pollLast();
        return removed == null
                ? "Không có thao tác để hoàn tác."
                : "Đã hoàn tác thêm " + removed + ".";
    }

    /** Bản sao chỉ đọc của các phần tử còn lại, theo thứ tự thêm. */
    public List<String> entries() {
        return List.copyOf(additions);
    }
}
