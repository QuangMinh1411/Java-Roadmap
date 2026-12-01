package week6.tuesday;

import java.util.Arrays;

/**
 * Ghép danh sách tên bằng StringBuilder, chỉ thêm "; " giữa các phần tử.
 * Không có dấu phân cách cuối; mảng rỗng trả về chuỗi rỗng.
 *
 * Chạy từ thư mục gốc dự án:
 * java month2_array_list_statistics/src/main/java/week6/tuesday/NameListBuilderDemo.java
 */
public class NameListBuilderDemo {
    public static void main(String[] args) {
        printExample(new String[]{"An", "Bình", "Chi"});
        printExample(new String[]{"An"});
        printExample(new String[]{});
    }

    /**
     * Giữ nguyên nội dung và thứ tự tên; không sửa mảng đầu vào.
     * @throws IllegalArgumentException nếu mảng hoặc một tên là null
     */
    public static String joinNames(String[] names) {
        if (names == null) {
            throw new IllegalArgumentException("Mảng tên không được null.");
        }

        StringBuilder result = new StringBuilder();
        for (int i = 0; i < names.length; i++) {
            if (names[i] == null) {
                throw new IllegalArgumentException("Tên tại chỉ số " + i + " không được null.");
            }

            // Đặt dấu phân cách TRƯỚC mỗi tên từ tên thứ hai trở đi.
            // Vì vậy không cần thêm rồi xóa dấu phân cách cuối.
            if (i > 0) {
                result.append("; ");
            }
            result.append(names[i]);
        }
        // Mảng rỗng không chạy vòng lặp: builder rỗng trả về "".
        return result.toString();
    }

    private static void printExample(String[] names) {
        System.out.printf("%s → '%s'%n", Arrays.toString(names), joinNames(names));
    }
}
