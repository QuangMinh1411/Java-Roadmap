package week8.thursday;

import java.util.ArrayList;
import java.util.List;

public final class Gradebook {
    private final List<Double> scores = new ArrayList<>();

    /**
     * Thêm một điểm vào sổ điểm.
     *
     * @throws IllegalArgumentException nếu điểm nằm ngoài khoảng [0, 10] hoặc không hữu hạn
     */
    public void addScore(double score) {
        if (!Double.isFinite(score) || score < 0.0 || score > 10.0) {
            throw new IllegalArgumentException("Điểm phải nằm trong khoảng từ 0 đến 10.");
        }
        scores.add(score);
    }

    /**
     * Trả về trung bình cộng của các điểm đã thêm.
     *
     * @throws IllegalStateException nếu sổ điểm chưa có điểm
     */
    public double average() {
        return scores.stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElseThrow(() -> new IllegalStateException("Sổ điểm chưa có điểm."));
    }
}
