package week9.projects.safegradeparser;

import java.util.Locale;

public final class SafeGradeParser {
    private static final String[] SAMPLE_SCORES = {"8.5", "abc", "12.0", "7.0", "-1.5"};

    private SafeGradeParser() {
    }

    public static void main(String[] args) {
        String[] rawScores = args.length == 0 ? SAMPLE_SCORES : args;
        int processedCount = 0;
        int validCount = 0;
        double total = 0.0;

        for (String rawScore : rawScores) {
            int recordNumber = processedCount + 1;
            try {
                double score = parseAndValidate(rawScore);
                total += score;
                validCount++;
                System.out.printf(Locale.ROOT, "[OK] Bản ghi %d: %.2f%n", recordNumber, score);
            } catch (NumberFormatException exception) {
                System.out.printf("[LỖI ĐỊNH DẠNG] Bản ghi %d ('%s'): Không đọc được điểm dưới dạng số.%n",
                        recordNumber, rawScore);
            } catch (InvalidScoreException exception) {
                System.out.printf("[LỖI GIÁ TRỊ] Bản ghi %d (%s): %s%n",
                        recordNumber, exception.getScore(), exception.getMessage());
            } finally {
                processedCount++;
            }
        }

        System.out.printf("%n--- TỔNG KẾT ---%nĐã duyệt: %d | Hợp lệ: %d | Có lỗi: %d%n",
                processedCount, validCount, processedCount - validCount);
        if (validCount == 0) {
            System.out.println("Điểm trung bình: Không có điểm hợp lệ.");
        } else {
            System.out.printf(Locale.ROOT, "Điểm trung bình: %.2f%n", total / validCount);
        }
    }

    public static double parseAndValidate(String rawScore) throws InvalidScoreException {
        if (rawScore == null) {
            throw new NumberFormatException("Thiếu chuỗi điểm.");
        }

        double score = Double.parseDouble(rawScore);
        if (!Double.isFinite(score)) {
            throw new InvalidScoreException(score, "Điểm phải là số hữu hạn.");
        }
        if (score < 0) {
            throw new InvalidScoreException(score, "Điểm nhỏ hơn 0.");
        }
        if (score > 10) {
            throw new InvalidScoreException(score, "Điểm lớn hơn 10.");
        }
        return score;
    }
}
