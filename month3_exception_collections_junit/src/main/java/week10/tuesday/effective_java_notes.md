# Effective Java — Chapter 3: Methods Common to All Objects (Study Notes)

## Roadmap (Item 10 → Item 12)
1. **Item 10 — `equals`**: (1) Bản chất & khi nào nên ghi đè → (2) 5 quy tắc "hợp đồng chung" → (3) Các cạm bẫy khi triển khai.
2. **Item 11 — `hashCode`**: Cơ chế băm & lý do không được tách rời khỏi `equals`.
3. **Item 12 — `toString`**: Cách giúp object tự mô tả rõ ràng khi log và debug.

---

## Item 10 (Phần 1): Bản chất của `equals` và câu hỏi "Tại sao?"

### 1. Nỗi đau ban đầu ("Tại sao" phải quan tâm?)
- Trong Java, mọi class đều kế thừa từ lớp `Object`.
- Phương thức `equals` mặc định của `Object` chỉ kiểm tra **object identity**: hai biến có đang trỏ vào cùng một đối tượng duy nhất hay không (`this == obj`).
- Ví dụ thực tế: Trong app danh bạ, nếu có hai bản ghi cùng lưu số `707-867-5309` nhưng được tạo ở hai thời điểm khác nhau, Java sẽ kết luận chúng **KHÁC NHAU** nếu không ghi đè `equals`. Hệ quả là danh bạ bị trùng lặp, tìm kiếm hoặc xóa trong collection trả về sai.

### 2. Phép so sánh đời sống thực tế
- **Bằng nhau về mặt logic (Logical Equality):** Hai tờ tiền 50.000đ khác nhau về mặt vật lý (hai mảnh giấy riêng biệt), nhưng có cùng giá trị.
- **Thực thể duy nhất đang hoạt động (Active Entity):** Hai nhân viên giao hàng dù trùng tên, mặc cùng đồng phục vẫn là hai cá thể riêng biệt, không thể gộp làm một.

### 3. Khi nào KHÔNG NÊN và NÊN ghi đè `equals`?
**KHÔNG NÊN ghi đè `equals` khi:**
- Mỗi thực thể vốn là duy nhất (ví dụ: `Thread`).
- Không cần kiểm tra "bằng nhau về mặt logic" (ví dụ: `java.util.regex.Pattern`).
- Lớp cha đã ghi đè `equals` và hành vi đó đã phù hợp (ví dụ: `AbstractSet`, `AbstractList`, `AbstractMap`).
- Lớp là `private` hoặc `package-private` và chắc chắn `equals` không bao giờ được gọi.

**NÊN ghi đè `equals` khi:**
- Lớp đại diện cho một **giá trị (Value Class)** có khái niệm "bằng nhau về mặt logic" khác với địa chỉ ô nhớ (ví dụ: `PhoneNumber`, `Integer`, `String`, tọa độ, số tiền).
- (Ngoại lệ: Enum hoặc các class dùng *instance control* đảm bảo mỗi giá trị chỉ tồn tại tối đa 1 object).

### 4. Cơ chế bên trong JVM (Stack & Heap)
- **Trên Stack:** Các biến cục bộ `aliceNumber` và `copyOfAlice` chỉ lưu **địa chỉ ô nhớ** (ví dụ `@0x1A` và `@0x2B`), không lưu trực tiếp dữ liệu.
- **Trên Heap:** Chứa hai "chiếc hộp" đối tượng tách biệt tại `@0x1A` và `@0x2B`, cả hai đều chứa `{areaCode = 707, prefix = 867, lineNum = 5309}`.
- `equals` mặc định chạy `this == obj` → so sánh `@0x1A == @0x2B` trên Stack ($O(1)$), không mở hộp trên Heap.
- `equals` ghi đè: nếu khác địa chỉ nhà thì mở cả hai hộp trên Heap ra và so sánh từng trường dữ liệu bên trong ($O(k)$ với $k$ là số trường).

### 5. Ví dụ Code sạch: `PhoneNumber` (Java 17/21)

```java
public final class PhoneNumber {
    private final short areaCode;
    private final short prefix;
    private final short lineNum;

    public PhoneNumber(int areaCode, int prefix, int lineNum) {
        this.areaCode = validateRange(areaCode, 999, "area code");
        this.prefix   = validateRange(prefix, 999, "prefix");
        this.lineNum  = validateRange(lineNum, 9999, "line num");
    }

    private static short validateRange(int value, int max, String fieldName) {
        if (value < 0 || value > max) {
            throw new IllegalArgumentException(fieldName + ": " + value);
        }
        return (short) value;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof PhoneNumber other)) {
            return false;
        }
        return other.lineNum == this.lineNum
                && other.prefix == this.prefix
                && other.areaCode == this.areaCode;
    }

    public static void main(String[] args) {
        PhoneNumber aliceNumber  = new PhoneNumber(707, 867, 5309);
        PhoneNumber copyOfAlice  = new PhoneNumber(707, 867, 5309);
        PhoneNumber aliasToAlice = aliceNumber;

        System.out.println("1. So sánh chính nó: " + aliceNumber.equals(aliasToAlice));
        System.out.println("2. So sánh bản sao:  " + aliceNumber.equals(copyOfAlice));
        System.out.println("3. So sánh String:   " + aliceNumber.equals("707-867-5309"));
        System.out.println("4. So sánh null:     " + aliceNumber.equals(null));
    }
}
```

### 6. Dry Run — Mô phỏng thực thi từng bước
Giả sử trên Heap:
- `aliceNumber` = `@0x1A` (`{707, 867, 5309}`)
- `copyOfAlice` = `@0x2B` (`{707, 867, 5309}`)
- `aliasToAlice` = `@0x1A`

1. `aliceNumber.equals(aliasToAlice)`: `o == this` (`@0x1A == @0x1A`) → **`true`**, trả về ngay (tối ưu hiệu năng).
2. `aliceNumber.equals(copyOfAlice)`: `o == this` là `false` → `instanceof PhoneNumber other` khớp → so sánh `5309 == 5309 && 867 == 867 && 707 == 707` → **`true`**.
3. `aliceNumber.equals("707-867-5309")`: `o instanceof PhoneNumber` là `false` → trả về **`false`** an toàn (không `ClassCastException`).
4. `aliceNumber.equals(null)`: `null instanceof PhoneNumber` luôn là `false` trong Java → trả về **`false`** an toàn (không `NullPointerException`).

### 7. Lưu ý / Cạm bẫy (Pitfalls)
- Luôn dùng `@Override` để tránh vô tình **overload** (`equals(PhoneNumber o)`) thay vì **override** (`equals(Object o)`).
- Đừng "cố thông minh quá mức" (ví dụ: so sánh `PhoneNumber` với `String`, hoặc cố coi các alias/symbolic link là bằng nhau).
- Khi ghi đè `equals`, trong thực tế luôn phải ghi đè cả `hashCode` (Item 11).

---

### 8. Câu hỏi kiểm tra (Feynman + Socratic)
1. **Feynman:** Giải thích cho người chưa từng học lập trình trong 3–4 câu: *"Tại sao có hai số điện thoại ghi y hệt nhau mà nếu không viết hàm `equals` thì máy tính lại bảo khác nhau?"*
2. **Socratic:** Trong 3 class sau, class nào **NÊN** ghi đè `equals`, class nào **KHÔNG NÊN**, và vì sao?
   - `Money` (lưu `amount` và `currency`)
   - `BackgroundTaskThread` (luồng chạy ngầm xử lý tác vụ gửi email)
   - `PrinterConfig` (lưu khổ giấy, độ phân giải khi in)

---

### Bài A — `Book` trong `HashSet`: hợp đồng `equals` / `hashCode`

Mã nguồn: [Book.java](Book.java). Kiểm thử: [BookTest.java](../../../../test/java/week10/tuesday/BookTest.java).

- Tạo hai đối tượng riêng biệt `Book("B1", "Java cơ bản")` và `Book("B1", "Java nâng cao")`.
- `equals()` chỉ so sánh `code`; `hashCode()` cũng chỉ tính từ `code`. Tên sách không tham gia xác định bằng nhau.
- Thêm cả hai vào `HashSet<Book>`: lần thêm thứ hai trả về `false`, `size()` bằng `1`.
- `contains(new Book("B1", "Tên khác"))` trả về `true`; tìm mã `B2` trả về `false`.
- Trường `code` là `final` để mã băm không thay đổi trong thời gian đối tượng nằm trong tập hợp.

Chạy từ thư mục gốc dự án:

```shell
mvn -pl month3_exception_collections_junit -Dtest=week10.tuesday.BookTest test
```

**Thí nghiệm bỏ `hashCode()`:** Tạm xóa cả phương thức và annotation `@Override` của nó, giữ nguyên `equals()`, rồi chạy lại lệnh trên. Trong lần chạy kiểm chứng, 3/4 test thất bại: hai sách bằng nhau có mã băm khác nhau, lần thêm sách cùng mã trả về `true`, và `contains` trả về `false`. Đã khôi phục `hashCode()` sau thí nghiệm.

`Object.hashCode()` không bảo đảm hai đối tượng bằng nhau theo `equals()` tự viết sẽ có cùng mã băm; cũng không bảo đảm mọi đối tượng khác nhau có mã băm khác nhau. Vì vậy hiện tượng khi bỏ `hashCode()` không được bảo đảm giống nhau ở mọi lần chạy. Hợp đồng bắt buộc là: **nếu `a.equals(b)` thì `a.hashCode() == b.hashCode()`**; chiều ngược lại không bắt buộc. `HashSet` dùng mã băm để thu hẹp tìm kiếm trước khi kiểm tra bằng nhau.

### Bài B — Key có `id` mutable và invariant hash

Phiên bản đã sửa: [Key.java](Key.java). Thí nghiệm trước/sau: [KeyTest.java](../../../../test/java/week10/tuesday/KeyTest.java).

Test giữ một lớp `MutableKey` riêng để tái hiện lỗi: `equals()` và `hashCode()` đều dựa trên `int id`, nhưng `id` có thể đổi. Thêm key có `id = 1` vào `HashSet`, rồi gán `key.id = 2`:

| Phép kiểm tra | Trước khi đổi id | Sau khi đổi id |
| --- | --- | --- |
| `contains(key)` | `true` | `false` |
| `contains(new MutableKey(1))` | `true` | `false` |
| `contains(new MutableKey(2))` | `false` | `false` |
| `size()` | `1` | `1` |

Đây là kết quả với dữ liệu 1 → 2 trong thí nghiệm trên. `HashSet` lưu mã băm tại lúc thêm; đổi `id` không khiến set tự băm lại phần tử. Tìm theo id mới dùng mã băm mới nên không tìm được phần tử đã lưu theo mã cũ; tìm theo id cũ cũng không còn bằng nhau theo `equals()`. Duyệt bằng iterator vẫn thấy chính đối tượng đó. Nhìn chung, không được dựa vào hành vi của set sau khi thay đổi trạng thái ảnh hưởng đến `equals()` trong lúc phần tử còn nằm trong set.

**Cách sửa:** `Key` dùng `private final int id`, nhận id qua constructor và không có setter. Muốn biểu diễn id khác, tạo key mới.

**Invariant hash:** Trong suốt thời gian một key nằm trong `HashSet`, các giá trị tham gia `equals()` / `hashCode()` phải ổn định; đặc biệt `hashCode()` phải giữ nguyên giá trị lúc chèn. Đồng thời, hai key bằng nhau phải có cùng mã băm. `final int id` bảo đảm trạng thái xác định bằng nhau không đổi trong ví dụ này. Với trường tham chiếu, chỉ thêm `final` chưa đủ nếu đối tượng được tham chiếu vẫn có thể thay đổi.

```shell
mvn -pl month3_exception_collections_junit -Dtest=week10.tuesday.KeyTest test
```
