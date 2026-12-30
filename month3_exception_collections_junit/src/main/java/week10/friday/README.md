# Thứ Sáu — Queue, Deque và PriorityQueue

[QueueExercises](QueueExercises.java) minh họa hàng đợi mượn sách.
Ba hàm tạo trả về queue có thể thay đổi, sao chép từ list đầu vào;
list rỗng hợp lệ, list hoặc phần tử null bị từ chối bằng `NullPointerException`.

| Yêu cầu | Cách thực hiện | Kiểm tra bằng JUnit |
| --- | --- | --- |
| Queue mượn nhập A, B, C → lấy A, B, C | `borrowingQueue`, `ArrayDeque`, `offer`/`poll` | FIFO, `peek` không xóa, queue rỗng |
| Deque kiểm tra hai đầu | `borrowingDeque`, `offerFirst`/`offerLast`, `peekFirst`/`peekLast`, `pollFirst`/`pollLast` | Thêm A trước B, C sau B; lấy A đầu, C cuối, còn B; hai đầu khi rỗng |
| Hạn ngày 1/3/2 → lấy ngày 1/2/3 | `loansByDueDate`, `PriorityQueue`, `Comparator.comparing(Loan::dueDate)` | Gọi `poll()` liên tiếp; thêm ca khác tháng/năm và cùng hạn |
| Undo: thêm A, thêm B → undo còn A | `UndoHistory`, `Deque`, `addLast`/`pollLast` | LIFO, undo rỗng trả thông báo, thêm lại sau undo, phần tử trùng |

`Queue` là interface, không bắt buộc mọi implementation đều FIFO.
Trong bài này `ArrayDeque` dùng như FIFO; `PriorityQueue` lấy phần tử nhỏ nhất
theo comparator, tức hạn trả sớm nhất, thay vì thứ tự thêm vào.

[Loan](Loan.java) dùng `LocalDate` để so sánh ngày đầy đủ, không so sánh chuỗi
hay chỉ số ngày trong tháng. Record bất biến giữ khóa ưu tiên ổn định trong heap.
Nếu nhiều phiếu cùng hạn, tất cả được giữ nhưng không cam kết thứ tự giữa chúng.

**Không dùng iterator, for-each, stream hay `toString()` của PriorityQueue để
khẳng định thứ tự ưu tiên.** Heap chỉ đảm bảo phần tử nhỏ nhất nằm ở đầu.
Muốn lấy toàn bộ theo ưu tiên, gọi `poll()` đến khi rỗng (queue sẽ bị lấy hết).
Không khẳng định iterator luôn sai thứ tự: nó có thể tình cờ đúng với một số dữ liệu.

`peek` chỉ xem; `poll` lấy và xóa. Với queue rỗng, chúng trả `null`;
`element`/`remove` ném `NoSuchElementException`. Các biến thể `peekFirst`,
`peekLast`, `pollFirst`, `pollLast` cũng trả `null` khi deque rỗng.

## Mô phỏng undo bằng Deque

[UndoHistory](UndoHistory.java) mô phỏng hoàn tác riêng thao tác thêm phần tử.
`add("A")`, `add("B")` lưu `[A, B]`; `undo()` dùng `pollLast()` lấy B,
trả `Đã hoàn tác thêm B.` và còn `[A]`. Undo tiếp lấy A, còn `[]`.
Undo trên rỗng trả `Không có thao tác để hoàn tác.`, không thay đổi trạng thái
và không ném `NoSuchElementException`. Không cần bắt ngoại lệ vì `pollLast()`
trả `null` khi rỗng; `add(null)` bị từ chối bằng `NullPointerException` theo hợp đồng.

Đây là LIFO: thêm và lấy ở cùng đầu cuối. Mỗi lần undo chỉ xóa một lần thêm,
kể cả giá trị trùng. `entries()` trả bản sao chỉ đọc theo thứ tự thêm để xem
các phần tử còn lại. Phạm vi bài chỉ gồm undo thao tác thêm, chưa có redo.

Chạy từ thư mục gốc dự án (JDK 21 trở lên):

```shell
./mvnw -pl month3_exception_collections_junit '-Dtest=week10.friday.*Test' test
java -cp month3_exception_collections_junit/target/classes week10.friday.QueueExercises
```

Kết quả demo (dữ liệu cố định, không cần nhập bàn phím):

```text
Queue poll: A B C
Deque peek: A / C
Deque poll: A / C
Deque còn lại: B
PriorityQueue poll: 2026-12-01 2026-12-02 2026-12-03
Undo ban đầu: [A, B]
Đã hoàn tác thêm B.
Undo còn lại: [A]
Đã hoàn tác thêm A.
Không có thao tác để hoàn tác.
```

Đối chiếu [Chương 9 — mục 9.1.1, 9.3.5, 9.3.6](../chapter_9_java_collections_framework.md)
và [Chương 12 — mục 12.7](../Ch12_generic_collections.md).
