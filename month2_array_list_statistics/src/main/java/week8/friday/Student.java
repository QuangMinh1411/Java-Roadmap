package week8.friday;

import java.util.Objects;

public final class Student {
    private final String id;
    private final String name;

    public Student(String id, String name) {
        this.id = Objects.requireNonNull(id, "Mã sinh viên không được null.");
        this.name = name;
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Student other && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "Student{id='" + id + "', name='" + name + "'}";
    }
}
