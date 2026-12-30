package week10.thursday;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public final class PersonSorting {
    private static final Comparator<Person> BY_AGE_THEN_NAME_THEN_ID =
            Comparator.comparingInt(Person::age)
                    .thenComparing(Person::name)
                    .thenComparing(Person::id);

    private PersonSorting() {
    }

    /**
     * Trả về bản sao chỉ đọc, sắp tuổi tăng, tên tăng rồi id tăng.
     * Tên và id theo thứ tự tự nhiên của String, phân biệt hoa thường.
     * Giữ phần tử trùng, không sửa list nguồn.
     *
     * @throws NullPointerException nếu danh sách hoặc phần tử là null
     */
    public static List<Person> sortedByAgeThenNameThenId(List<Person> people) {
        Objects.requireNonNull(people, "Danh sách người không được null.");
        List<Person> sorted = new ArrayList<>(people);
        for (Person person : sorted) {
            Objects.requireNonNull(person, "Người không được null.");
        }
        sorted.sort(BY_AGE_THEN_NAME_THEN_ID);
        return List.copyOf(sorted);
    }

    public static void main(String[] args) {
        List<Person> people = List.of(
                new Person("P2", "An", 25),
                new Person("P3", "Binh", 25),
                new Person("P1", "An", 25),
                new Person("P4", "Chi", 20));
        System.out.println(sortedByAgeThenNameThenId(people));
    }
}
