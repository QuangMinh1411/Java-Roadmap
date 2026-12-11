package week7.friday.A;

import java.util.List;

/**
 * Bản tóm tắt khóa học bất biến (immutable {@code record}) chứa tên khóa học và danh sách tên học viên.
 * <p>
 * Thiết kế tuân thủ:
 * <ul>
 *     <li>Chương 8 (Mục 8.20): dùng {@code record} với <em>compact constructor</em> để xác thực dữ liệu.</li>
 *     <li>Effective Java Item 17 (5 quy tắc bất biến) &amp; Item 50 (<em>Defensive Copy</em>):
 *         sao chép phòng vệ bằng {@link List#copyOf(java.util.Collection)} ngay trong constructor
 *         <strong>trước</strong> khi kiểm tra các phần tử (chống lỗi TOCTOU).</li>
 * </ul>
 * <p>
 * Vì {@link String} là kiểu bất biến và {@link List#copyOf} trả về bản sao danh sách không thể sửa đổi
 * cấu trúc (unmodifiable copy), {@code CourseSummary} đạt được <strong>bất biến sâu (deep immutability)</strong>:
 * <ul>
 *     <li>Sửa danh sách gốc sau khi khởi tạo không làm thay đổi {@code CourseSummary}.</li>
 *     <li>Thử sửa danh sách trả về từ accessor {@link #studentNames()} sẽ bị từ chối với
 *         {@link UnsupportedOperationException}.</li>
 * </ul>
 *
 * @param courseName   tên khóa học (không null, không trắng)
 * @param studentNames danh sách tên học viên (không null, không chứa phần tử null hoặc trắng)
 */
public record CourseSummary(String courseName, List<String> studentNames) {

    /**
     * Compact constructor thực hiện phòng vệ (defensive copy) và xác thực bất biến lớp.
     *
     * @throws IllegalArgumentException nếu {@code courseName} rỗng/null, {@code studentNames} là null,
     *                                  hoặc có tên học viên rỗng/chỉ chứa khoảng trắng
     * @throws NullPointerException     nếu {@code studentNames} chứa phần tử {@code null} (do {@link List#copyOf})
     */
    public CourseSummary {
        if (courseName == null || courseName.isBlank()) {
            throw new IllegalArgumentException("Tên khóa học không được null hoặc chỉ chứa khoảng trắng.");
        }
        courseName = courseName.strip();

        if (studentNames == null) {
            throw new IllegalArgumentException("Danh sách tên học viên không được null.");
        }

        // Item 50: Sao chép phòng vệ TRƯỚC khi kiểm tra bất biến từng phần tử để tránh cửa sổ TOCTOU.
        // List.copyOf(...) tạo bản sao độc lập (cắt đứt liên kết với list gốc) và từ chối phần tử null.
        List<String> defensiveCopy = List.copyOf(studentNames);
        for (String studentName : defensiveCopy) {
            if (studentName.isBlank()) {
                throw new IllegalArgumentException(
                        "Tên học viên trong CourseSummary không được rỗng hoặc chỉ chứa khoảng trắng.");
            }
        }
        studentNames = defensiveCopy;
    }

    /**
     * Trả về số lượng học viên trong khóa học.
     */
    public int studentCount() {
        return studentNames.size();
    }
}
