# Bài A — Sắp xếp sách theo title rồi id

[BookSorting.sortedByTitleThenId](BookSorting.java) nhận `List<Book>` và trả về
bản sao chỉ đọc, không sửa list nguồn. [Book](Book.java) là record bất biến,
từ chối `id` hoặc `title` null bằng `NullPointerException` ngay khi khởi tạo.
Đây là model riêng cho bài thứ Năm; `Book` của thứ Ba có hợp đồng so sánh bằng theo mã.

```java
Comparator.comparing(Book::title).thenComparing(Book::id);
```

So sánh `title` trước; chỉ khi title bằng nhau mới so sánh `id`.
Cả hai dùng thứ tự tự nhiên của `String`, phân biệt hoa thường, không chuẩn hóa
khoảng trắng và không sắp theo giá trị số trong id (ví dụ `B10` đứng trước `B2`).
Với `B2/Java, B1/Java, B3/SQL`, kết quả luôn là `B1/Java, B2/Java, B3/SQL`.
Khóa phụ `id` giúp kết quả không phụ thuộc thứ tự đầu vào khi title giống nhau.

Hàm sao chép sang `ArrayList`, sắp xếp bản sao rồi dùng `List.copyOf` trả kết quả
chỉ đọc. Có thể truyền cả `List.of(...)` vào hàm. Thay đổi list nguồn sau đó không
ảnh hưởng kết quả; gọi `add`, `remove`, `set` trên kết quả ném
`UnsupportedOperationException`. Phần tử trùng được giữ lại; list rỗng trả list rỗng.
List hoặc phần tử null bị từ chối bằng `NullPointerException`, kể cả list chỉ có một null.

Liên hệ: [Hợp đồng Collections Framework](java-collections-framework-contract.md),
[Chương 12 — thuật toán Collections và tập hợp chỉ đọc](../Ch12_generic_collections.md).

Chạy từ thư mục gốc dự án:

```shell
./mvnw -pl month3_exception_collections_junit -Dtest=week10.thursday.BookSortingTest test
java -cp month3_exception_collections_junit/target/classes week10.thursday.BookSorting
```

Kết quả demo:

```text
[Book[id=B1, title=Java], Book[id=B2, title=Java], Book[id=B3, title=SQL]]
```

## Bài B — Sắp người theo tuổi, tên rồi id

[PersonSorting.sortedByAgeThenNameThenId](PersonSorting.java) nhận
`List<Person>` với model [Person(String id, String name, int age)](Person.java).
Comparator so sánh lần lượt:

```java
Comparator.comparingInt(Person::age)
        .thenComparing(Person::name)
        .thenComparing(Person::id);
```

Tuổi tăng trước; nếu cùng tuổi thì tên tăng; nếu cùng tuổi và tên thì id tăng.
Tên và id dùng thứ tự tự nhiên của `String`, phân biệt hoa thường, không theo
quy tắc sắp chữ tiếng Việt. `comparingInt` so sánh tuổi mà không cần trừ hai số.

Ví dụ đầu vào: `P2/An/25, P3/Binh/25, P1/An/25, P4/Chi/20`.
Kết quả: `P4/Chi/20, P1/An/25, P2/An/25, P3/Binh/25`.
Hai người `P1` và `P2` cùng tuổi 25, cùng tên An: id quyết định `P1` đứng trước
`P2`, dù đảo thứ tự đầu vào. Test còn xáo trộn danh sách 100 lượt để kiểm tra
kết quả nhất quán. Đây là tie-break theo id; tính ổn định của thuật toán sort
giữ thứ tự đầu vào khi **cả ba khóa** đều bằng nhau.

Giống Bài A, API không sửa nguồn và trả bản sao chỉ đọc, giữ phần tử trùng.
`id`, `name`, list và phần tử null bị từ chối bằng `NullPointerException`.
List rỗng trả list rỗng. Bài chỉ thực hiện sắp xếp, không thêm quy tắc giới hạn tuổi.

```shell
./mvnw -pl month3_exception_collections_junit -Dtest=week10.thursday.PersonSortingTest test
java -cp month3_exception_collections_junit/target/classes week10.thursday.PersonSorting
```

Kết quả demo:

```text
[Person[id=P4, name=Chi, age=20], Person[id=P1, name=An, age=25], Person[id=P2, name=An, age=25], Person[id=P3, name=Binh, age=25]]
```
