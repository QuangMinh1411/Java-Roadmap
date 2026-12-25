package week7.gradebook;

final class ScoreParser {
    private ScoreParser() {
    }

    /** Chuyển chuỗi thành số. {@link Student} kiểm tra khoảng điểm hợp lệ. */
    static double parse(String input) {
        if (input == null) {
            throw new IllegalArgumentException("Thiếu điểm.");
        }

        try {
            return Double.parseDouble(input.strip());
        } catch (NumberFormatException cause) {
            throw new IllegalArgumentException("Điểm không phải số hợp lệ: '" + input + "'.", cause);
        }
    }
}
