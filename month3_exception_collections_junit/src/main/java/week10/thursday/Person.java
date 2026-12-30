package week10.thursday;

import java.util.Objects;

/** Người bất biến dùng trong bài sắp xếp; id và name không được null. */
public record Person(String id, String name, int age) {
    public Person {
        Objects.requireNonNull(id, "Id không được null.");
        Objects.requireNonNull(name, "Tên không được null.");
    }
}
