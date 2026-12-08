package week7.gradebook;

import java.util.Locale;

/**
 * Thực thể Domain: {@code Course} đại diện cho một môn học.
 * <p>
 * Bảo vệ các bất biến: {@code code} không rỗng (bất biến, viết hoa), {@code title} không rỗng,
 * và {@code credits} phải lớn hơn 0.
 */
public class Course {
    private final String code;
    private String title;
    private final int credits;

    public Course(String code, String title, int credits) {
        this.code = normalizeCode(code);
        this.title = requireNonBlank(title, "title");
        if (credits <= 0) {
            throw new IllegalArgumentException("Số tín chỉ (credits) phải lớn hơn 0, nhận được: " + credits);
        }
        this.credits = credits;
    }

    public String getCode() {
        return code;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = requireNonBlank(title, "title");
    }

    public int getCredits() {
        return credits;
    }

    /**
     * Chuẩn hóa mã môn học (bỏ khoảng trắng hai đầu, viết hoa theo {@link Locale#ROOT}).
     */
    public static String normalizeCode(String code) {
        return requireNonBlank(code, "code").toUpperCase(Locale.ROOT);
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Trường '" + fieldName + "' của Course không được null hoặc chỉ chứa khoảng trắng.");
        }
        return value.strip();
    }

    @Override
    public String toString() {
        return String.format("Course{code='%s', title='%s', credits=%d}", code, title, credits);
    }
}
