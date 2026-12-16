package project;

import java.util.Locale;

public record Student(String id, String name) {
    public Student {
        id = normalizeId(id);
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Tên sinh viên không được trống.");
        }
        name = name.strip();
    }

    static String normalizeId(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Mã sinh viên không được trống.");
        }
        return id.strip().toUpperCase(Locale.ROOT);
    }
}
