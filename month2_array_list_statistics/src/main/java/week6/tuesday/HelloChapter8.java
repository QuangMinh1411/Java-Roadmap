package week6.tuesday;

/**
 * Mục 9, bài 1: xử lý 0..2 tham số dòng lệnh; minh họa bằng console và tọa độ.
 * Chạy từ gốc dự án:
 * java month2_array_list_statistics/src/main/java/week6/tuesday/HelloChapter8.java
 * java month2_array_list_statistics/src/main/java/week6/tuesday/HelloChapter8.java "Xin chào" "20,20"
 */
public class HelloChapter8 {
    public static void main(String[] args) {
        if (args.length > 2) {
            System.err.println("Lỗi: chỉ nhận tối đa 2 tham số: [thông báo] [x,y].");
            System.exit(1);
            return;
        }

        String message = args.length == 0 ? "Hello, utilities!" : args[0];
        int x = 0;
        int y = 0;
        if (args.length == 2) {
            try {
                // -1 giữ cả trường rỗng cuối để phát hiện "20," sai định dạng.
                String[] coordinates = args[1].split(",", -1);
                if (coordinates.length != 2) {
                    throw new NumberFormatException("Cần đúng hai tọa độ.");
                }
                x = Integer.parseInt(coordinates[0].strip());
                y = Integer.parseInt(coordinates[1].strip());
            } catch (NumberFormatException e) {
                System.err.println("Lỗi: tọa độ phải có dạng x,y với hai số nguyên int.");
                System.exit(1);
                return;
            }
        }
        System.out.printf("%s — tọa độ (%d,%d)%n", message, x, y);
    }
}
