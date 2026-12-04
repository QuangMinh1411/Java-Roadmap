package week6.friday;

import java.util.regex.Pattern;

/**
 * Tuần 6 - Thứ Sáu: Phân tích bản ghi sinh viên dạng {@code "id; name; score"}.
 *
 * Quy tắc phân tích:
 * - Tách theo dấu {@code ';'} với {@code limit = -1} rồi {@code strip()} từng trường để giữ nguyên
 *   các ô rỗng ở đầu, giữa và cuối (ví dụ {@code "S1; ;8"} tách thành {@code ["S1", "", "8"]},
 *   {@code "SV001; An; "} tách thành {@code ["SV001", "An", ""]}).
 * - Yêu cầu đúng 3 trường: {@code id} (không rỗng), {@code name} (không rỗng), {@code score} trong {@code [0, 10]}.
 * - Báo rõ trường sai khi kiểm tra thất bại.
 * - Lưu ý về mã sinh viên: parser này chỉ yêu cầu mã không rỗng sau khi {@code strip()},
 *   nên {@code "SV001"} được chấp nhận ở đây; điều này khác với mẫu chuẩn {@code "SV"} + 4 chữ số
 *   ({@code SV[0-9]{4}}) trong bài lab Regex ngày thứ Năm ({@code week6.thursday.StudentCodeValidatorDemo}).
 *
 * Chạy từ thư mục gốc dự án:
 * java month2_array_list_statistics/src/main/java/week6/friday/StudentRecordParserDemo.java
 */
public class StudentRecordParserDemo {
    public static final String DELIMITER = ";";
    private static final Pattern DELIMITER_PATTERN = Pattern.compile(Pattern.quote(DELIMITER));
    private static final Pattern DECIMAL_PATTERN = Pattern.compile("[+-]?(?:[0-9]+(?:\\.[0-9]+)?|\\.[0-9]+)");

    public record StudentRecord(String studentCode, String name, double score) {
    }

    public static void main(String[] args) {
        System.out.println("=== PHÂN TÍCH BẢN GHI SINH VIÊN ('id; name; score', giữ trường rỗng) ===");
        System.out.println("Ghi chú: Mã 'SV001' trong ví dụ này hợp lệ theo quy tắc 'mã không rỗng',");
        System.out.println("         khác với mẫu chặt 'SV' + 4 chữ số (SV[0-9]{4}) ở lab Regex (week6.thursday).\n");

        // Ca hợp lệ và các ca lỗi cốt lõi
        StudentRecord valid = verifyValid("SV001; An; 8.5", "SV001", "An", 8.5);
        System.out.println("  -> Ghi nhận: " + valid.studentCode()
                + " (chỉ cần không rỗng; khác mẫu SV+4 số ở lab Regex)");

        verifyInvalid("SV001; An; ", "score", "Thiếu điểm (ô 'score' rỗng được giữ lại nhờ limit = -1)");
        verifyInvalid("; An; 8", "id", "Thiếu mã sinh viên (ô 'id' rỗng)");
        verifyInvalid("SV001; An; abc", "score", "Điểm không phải số hợp lệ");
        verifyInvalid("S1; ;8", "name", "Ô 'name' rỗng (được giữ lại thay vì gộp mất dù ';8' không có khoảng trắng)");
        verifyInvalid("S1; An; 8; extra", "số trường", "Dư trường thứ 4 ('extra'), yêu cầu đúng 3 trường");

        // Các ca biên và định dạng bổ sung
        verifyValid("SV0001; Bình; 0", "SV0001", "Bình", 0.0);
        verifyValid("SV0002; Chi; 10", "SV0002", "Chi", 10.0);
        verifyValid("S1;An;8", "S1", "An", 8.0);
        verifyInvalid("S1;;8", "name", "Ô 'name' rỗng hoàn toàn giữa hai dấu ';'");
        verifyInvalid("SV001; An; -0.5", "score", "Điểm nhỏ hơn 0");
        verifyInvalid("SV001; An; 10.5", "score", "Điểm lớn hơn 10");
        verifyInvalid("   ; An; 8.5", "id", "Ô 'id' chỉ chứa khoảng trắng");
        verifyInvalid("SV001; An", "số trường", "Chỉ có 2 trường (thiếu trường)");
        verifyInvalid("SV001; An; 8.5f", "score", "Hậu tố 'f' không hợp lệ cho điểm");
        verifyInvalid("SV001; An; NaN", "score", "Giá trị NaN không hợp lệ");
        verifyInvalid(null, "dòng dữ liệu", "Đầu vào null");

        System.out.println("\nTất cả ca kiểm thử đều khớp kỳ vọng.");
    }

    /**
     * Phân tích một dòng văn bản dạng {@code "id; name; score"}.
     *
     * @param line dòng dữ liệu đầu vào
     * @return bản ghi {@link StudentRecord} hợp lệ
     * @throws IllegalArgumentException nếu dòng null, không đủ/dư 3 trường,
     *                                  {@code id}/{@code name} rỗng hoặc {@code score} không nằm trong {@code [0, 10]}
     */
    public static StudentRecord parse(String line) {
        if (line == null) {
            throw new IllegalArgumentException("Trường sai [dòng dữ liệu]: không được null.");
        }

        // Dùng limit = -1 để giữ lại mọi ô rỗng (ở đầu, giữa và cuối chuỗi).
        String[] fields = DELIMITER_PATTERN.split(line, -1);
        if (fields.length != 3) {
            throw new IllegalArgumentException(
                    "Trường sai [số trường]: cần đúng 3 trường ('id; name; score'), nhận được "
                            + fields.length + " trường.");
        }

        String studentCode = fields[0].strip();
        if (studentCode.isEmpty()) {
            throw new IllegalArgumentException("Trường sai [id]: mã sinh viên không được rỗng.");
        }

        String name = fields[1].strip();
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Trường sai [name]: tên sinh viên không được rỗng.");
        }

        String scoreText = fields[2].strip();
        if (scoreText.isEmpty()) {
            throw new IllegalArgumentException("Trường sai [score]: điểm không được rỗng.");
        }

        double score = parseScore(scoreText);
        return new StudentRecord(studentCode, name, score);
    }

    private static double parseScore(String scoreText) {
        if (!DECIMAL_PATTERN.matcher(scoreText).matches()) {
            throw new IllegalArgumentException(
                    "Trường sai [score]: điểm không phải số hợp lệ: '" + scoreText + "'.");
        }
        double score;
        try {
            score = Double.parseDouble(scoreText);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Trường sai [score]: điểm không phải số hợp lệ: '" + scoreText + "'.", e);
        }

        if (!Double.isFinite(score) || score < 0.0 || score > 10.0) {
            throw new IllegalArgumentException(
                    "Trường sai [score]: điểm phải nằm trong đoạn [0, 10], nhận được: " + scoreText + ".");
        }
        return score == 0.0 ? 0.0 : score;
    }

    private static StudentRecord verifyValid(String input, String expectedCode,
                                             String expectedName, double expectedScore) {
        StudentRecord record = parse(input);
        if (!expectedCode.equals(record.studentCode())
                || !expectedName.equals(record.name())
                || Double.compare(expectedScore, record.score()) != 0) {
            throw new AssertionError("Kết quả phân tích không khớp kỳ vọng cho: " + input + " -> " + record);
        }
        System.out.printf("[HỢP LỆ] %-22s -> %s%n", formatInput(input), record);
        return record;
    }

    private static void verifyInvalid(String input, String expectedFieldTag, String expectedReason) {
        try {
            StudentRecord unexpected = parse(input);
            throw new AssertionError("Đáng lẽ phải báo lỗi (" + expectedReason + ") cho: "
                    + formatInput(input) + ", nhưng lại trả về: " + unexpected);
        } catch (IllegalArgumentException e) {
            if (!e.getMessage().contains("[" + expectedFieldTag + "]")) {
                throw new AssertionError("Thông báo lỗi không chỉ đúng trường sai [" + expectedFieldTag
                        + "] cho " + formatInput(input) + ": " + e.getMessage());
            }
            System.out.printf("[BÁO LỖI] %-22s -> %s (%s)%n",
                    formatInput(input), e.getMessage(), expectedReason);
        }
    }

    private static String formatInput(String input) {
        return input == null ? "null" : "'" + input + "'";
    }
}
