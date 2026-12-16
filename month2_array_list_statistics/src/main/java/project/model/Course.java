package project.model;

import java.util.Locale;
import java.util.Objects;

/**
 * Thực thể Domain: {@code Course} đại diện cho một môn học bất biến (immutable).
 * <p>
 * Các bất biến được bảo vệ ngay tại hàm tạo (Chương 8 — Đóng gói, {@code final}, ủy quyền {@code this(...)}):
 * <ul>
 *     <li>{@code code} không null/trắng, được chuẩn hóa viết hoa để nhận diện trùng môn nhất quán.</li>
 *     <li>{@code name} không null/trắng.</li>
 *     <li>{@code credits} là số nguyên dương ({@code credits >= 1}).</li>
 * </ul>
 */
public final class Course {
    public static final int MIN_CREDITS = 1;

    private final String code;
    private final String name;
    private final int credits;

    /**
     * Khởi tạo môn học từ tên và số tín chỉ; tự động suy ra {@code code} bằng tên chuẩn hóa viết hoa.
     * Ủy quyền về hàm tạo đầy đủ bằng {@code this(...)} (Chương 8, Mục 8.10).
     *
     * @param name    tên môn học (ví dụ {@code "Java"}, {@code "SQL"})
     * @param credits số tín chỉ dương ({@code > 0})
     */
    public Course(String name, int credits) {
        this(name, name, credits);
    }

    /**
     * Khởi tạo môn học đầy đủ với mã môn, tên môn và số tín chỉ dương.
     *
     * @param code    mã môn học (không null, không trắng)
     * @param name    tên môn học (không null, không trắng)
     * @param credits số tín chỉ dương ({@code >= 1})
     * @throws IllegalArgumentException nếu {@code code}/{@code name} trắng hoặc {@code credits <= 0}
     */
    public Course(String code, String name, int credits) {
        this.code = normalizeCode(code);
        this.name = requireNonBlank(name, "name");
        if (credits < MIN_CREDITS) {
            throw new IllegalArgumentException(
                    "Số tín chỉ (credits) của môn '" + this.name
                            + "' phải là số dương (>= " + MIN_CREDITS + "), nhận được: " + credits);
        }
        this.credits = credits;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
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
                    "Trường '" + fieldName + "' của Course không được null, rỗng hoặc chỉ chứa khoảng trắng.");
        }
        return value.strip();
    }

    /**
     * Hai đối tượng {@code Course} được coi là cùng một môn học nếu có cùng {@code code} đã chuẩn hóa.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Course other = (Course) o;
        return code.equals(other.code);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(code);
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT, "Course{code='%s', name='%s', credits=%d}", code, name, credits);
    }
}
