package week9.review;

import week9.tuesday.InvalidScoreException;
import week9.tuesday.ScoreParser;

public final class StudentParser {
    private StudentParser() {
    }

    /** Phân tích dòng dạng {@code mã; tên; điểm}. Dòng sai gây ra {@link IllegalArgumentException}. */
    public static StudentRecord parseStudent(String line) {
        if (line == null) {
            throw new IllegalArgumentException("Thiếu dòng dữ liệu sinh viên.");
        }

        String[] fields = line.split(";", -1);
        if (fields.length != 3) {
            throw new IllegalArgumentException("Cần đúng 3 trường (mã, tên, điểm).");
        }

        String id = fields[0].strip();
        String name = fields[1].strip();
        if (id.isEmpty()) {
            throw new IllegalArgumentException("Mã sinh viên không được để trống.");
        }
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Tên sinh viên không được để trống.");
        }

        try {
            return new StudentRecord(id, name, ScoreParser.parse(fields[2].strip()));
        } catch (InvalidScoreException cause) {
            throw new IllegalArgumentException(cause.getMessage(), cause);
        }
    }

    public record StudentRecord(String id, String name, double score) {
    }
}
