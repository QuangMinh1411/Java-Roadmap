# Chapter 9: Java Collections Framework (Tập hợp trong Java)

> **Lưu ý từ giảng viên về nguồn tài liệu:**
> - Tài liệu này được biên soạn dựa trên các trích đoạn của **Chapter 9 - Collections** trong cuốn *Core Java Volume I* (có cập nhật tính năng đến Java 19 và Java 21 như `HashSet.newHashSet`, `SequencedCollection`).
> - Các dẫn chiếu mục (Section), bảng (Table), hình (Figure), mã nguồn (Listing) đều bám sát tài liệu gốc. Những phần tài liệu nguồn **bị khuyết/cắt dòng** hoặc không hiển thị đầy đủ (ví dụ: không có số trang in sẵn trên bản trích xuất, một số nội dung của `Listing 9.2`, `9.3`, `9.6`, `Figure 9.12`) sẽ được ghi chú rõ ràng.
> - Mọi kiến thức mở rộng nhằm giúp sinh viên dễ hiểu hơn đều được gắn nhãn **[Kiến thức bổ sung]** để phân biệt rạch ròi với **[Nội dung giáo trình]**.

---

## 1. Mục tiêu học tập và các kiến thức tiên quyết

### 1.1. Mục tiêu học tập (Learning Objectives)
Sau khi hoàn thành chương này, sinh viên có khả năng:
1. Hiểu được triết lý thiết kế của **Java Collections Framework**: tách biệt giữa giao diện (interface) và lớp triển khai (implementation) *(Mục 9.1.1)*.
2. Nắm vững hệ thống phân cấp của các giao diện cốt lõi: `Collection`, `Map`, `List`, `Set`, `Queue`, `Deque`, `NavigableSet`/`NavigableMap`, và giao diện mới từ Java 21 là `SequencedCollection`/`SequencedSet`/`SequencedMap` *(Mục 9.1.2, 9.2)*.
3. Lựa chọn đúng lớp tập hợp cụ thể (concrete collection) như `ArrayList`, `LinkedList`, `ArrayDeque`, `HashSet`, `TreeSet`, `PriorityQueue`, `HashMap`, `TreeMap` dựa trên đặc tính hiệu năng và bài toán thực tế *(Mục 9.3, Table 9.1, Mục 9.4)*.
4. Sử dụng thành thạo `Iterator`, vòng lặp `for-each`, biểu thức lambda (`forEach`, `forEachRemaining`) và các thao tác cơ bản trên `Map` *(Mục 9.1.3, 9.4.1–9.4.3)*.
5. Hiểu và vận dụng cơ chế **Views** (khung nhìn), tập hợp nhỏ bất biến (`List.of`), bản sao bất biến (`copyOf`), và vùng con (`subList`) *(Mục 9.5)*.
6. Áp dụng các thuật toán có sẵn trong lớp tiện ích `Collections` (sắp xếp, xáo trộn, tìm kiếm nhị phân, thao tác hàng loạt) và biết cách xử lý các lớp kế thừa (legacy classes) như `Vector`, `Hashtable`, `Enumeration` *(Mục 9.6, 9.7)*.

### 1.2. Kiến thức tiên quyết (Prerequisites)
Để học tốt chương này, sinh viên cần nắm vững:
- **Lập trình hướng đối tượng (OOP) cơ bản**: `interface`, `abstract class`, kế thừa (inheritance), đa hình (polymorphism) *(để hiểu kiến trúc `AbstractCollection` và sự tách biệt giao diện/triển khai)*.
- **Generics (Kiểu tổng quát)**: Hiểu cú pháp `Queue<E>`, `Map<K, V>`, `Collection<? extends E>` *(được sử dụng xuyên suốt chương)*.
- **Biểu thức Lambda & Method References (Java 8+)**: Cần thiết để dùng `forEach`, `computeIfAbsent`, `replaceAll`, và `Comparator.comparingDouble(Employee::getSalary)` *(Mục 9.1.3, 9.4.1, 9.6.2)*.
- **`Comparable`, `Comparator`, `equals`, và `hashCode`**: Đã học ở *Chapter 6* (Mục 6.1.1, 6.1.8, 6.2.10) và *Object* cơ bản.

---

## 2. Các khái niệm quan trọng và định nghĩa chính xác

| Khái niệm | Định nghĩa chính xác theo giáo trình | Dẫn chiếu |
| :--- | :--- | :--- |
| **Queue (Hàng đợi)** | Cấu trúc dữ liệu cho phép thêm phần tử ở cuối (tail), xóa phần tử ở đầu (head) và kiểm tra số lượng phần tử theo nguyên tắc vào trước ra trước (**FIFO** - *first in, first out*). | Mục 9.1.1, Fig 9.1 |
| **Collection Interface** | Giao diện nền tảng cho các lớp tập hợp trong Java Collections Framework, có hai phương thức cơ bản là `add(E element)` và `iterator()`. Kế thừa `Iterable<E>`. | Mục 9.1.2, 9.1.3 |
| **Iterator (Trình lặp)** | Giao diện giúp duyệt tuần tự qua từng phần tử của tập hợp với 4 phương thức: `hasNext()`, `next()`, `remove()` (default), và `forEachRemaining(...)` (default). | Mục 9.1.3 |
| **List (Danh sách)** | Tập hợp có thứ tự (ordered collection), phần tử được đặt vào vị trí cụ thể. Hỗ trợ truy cập tuần tự qua `Iterator` và **truy cập ngẫu nhiên (random access)** qua chỉ số nguyên (`get`, `set`, `add`, `remove`). | Mục 9.2 |
| **SequencedCollection** | Giao diện mới từ **Java 21** cung cấp cách truy cập đồng nhất tới phần tử đầu (`getFirst`, `addFirst`, `removeFirst`), cuối (`getLast`, `addLast`, `removeLast`) và duyệt đảo ngược (`reversed()`). | Mục 9.2 |
| **Set (Tập hợp không trùng lặp)** | Tập hợp từ chối các phần tử trùng lặp (rejects duplicates). Phương thức `add` chỉ thêm nếu phần tử chưa tồn tại, ngược lại trả về `false`. | Mục 9.1.2, 9.3.3 |
| **Deque (Hàng đợi hai đầu)** | *Double-ended queue*: cho phép thêm hoặc xóa phần tử hiệu quả ở **cả hai đầu** (đầu và cuối), không hỗ trợ thêm ở giữa. | Mục 9.3.5 (đoạn trước 9.3.6) |
| **PriorityQueue (Hàng đợi ưu tiên)** | Tập hợp lấy ra phần tử theo thứ tự đã sắp xếp (nhỏ nhất luôn ở gốc khi gọi `remove`) dù được chèn vào theo thứ tự bất kỳ. Sử dụng cấu trúc **Heap** (cây nhị phân tự tổ chức). | Mục 9.3.6 |
| **Map (Ánh xạ)** | Cấu trúc dữ liệu lưu các cặp khóa/giá trị (**key/value pairs**). Không kế thừa `Collection`. Tra cứu giá trị bằng `get(key)` và chèn bằng `put(key, value)`. | Mục 9.2, 9.4 |
| **View (Khung nhìn)** | Đối tượng triển khai giao diện `Collection` hoặc `Map` nhưng **không tạo bản sao dữ liệu mới**, mà thao tác trực tiếp trên tập hợp gốc (ví dụ: `keySet()`, `values()`, `entrySet()`, `subList()`). | Mục 9.4.3, 9.5 |

---

## 3. Giải thích nguyên lý hoạt động từng bước

### 3.1. Nguyên lý tách biệt Interface và Implementation *(Mục 9.1.1)*
1. **Khai báo biến bằng kiểu Interface**: Ví dụ dùng `Queue<E>` thay vì `LinkedList<E>` hay `ArrayDeque<E>`.
2. **Che giấu chi tiết cài đặt**: Interface không nói gì về cách cài đặt bên dưới hay hiệu năng. Nếu lập trình viên vô tình gọi phương thức không thuộc `Queue`, trình biên dịch sẽ báo lỗi ngay lập tức (*compile-time error*).
3. **Dễ dàng thay thế cấu trúc dữ liệu**: Khi Java 6 ra mắt `ArrayDeque` (dùng mảng vòng - *circular array*, hiệu quả bộ nhớ và ít gây áp lực lên bộ thu gom rác Garbage Collector hơn `LinkedList`), các chương trình khai báo kiểu `Queue` chỉ cần sửa đúng **1 dòng code** khởi tạo để nâng cấp hiệu năng.

### 3.2. Nguyên lý duyệt phần tử bằng `Iterator` và `for-each` *(Mục 9.1.3)*
1. Gọi `collection.iterator()` để nhận về đối tượng `Iterator<E>`.
2. Luôn gọi `it.hasNext()` trước khi gọi `it.next()`. Nếu cố gọi `next()` khi đã hết phần tử, chương trình ném `NoSuchElementException`.
3. Vòng lặp `for-each` trong Java hoạt động với mọi đối tượng triển khai `Iterable<E>` (bao gồm toàn bộ `Collection`).
4. Khi muốn dùng phong cách hàm (functional style), có thể gọi `collection.forEach(...)` hoặc `iterator.forEachRemaining(Consumer<? super E> action)`.

### 3.3. Nguyên lý bảng băm (Hash Table) trong `HashSet` *(Mục 9.3.3)*
1. `HashSet` dựa trên bảng băm gồm nhiều ngăn chứa (**bucket**). Trong Java Collections Framework, số lượng bucket luôn là **lũy thừa của 2** (mặc định là `16`; giá trị truyền vào sẽ tự động làm tròn lên lũy thừa của 2 kế tiếp).
2. Khi thêm hoặc kiểm tra phần tử (`add` / `contains`), hệ thống dùng mã băm (`hashCode()`) để xác định đúng bucket và chỉ kiểm tra các phần tử trong bucket đó thay vì duyệt toàn bộ tập hợp.
3. **Quy tắc bắt buộc (hợp đồng `equals` & `hashCode`)**: Nếu `x.equals(y)` trả về `true`, thì `x.hashCode()` **phải bằng** `y.hashCode()`.
4. Vì hàm băm phân tán phần tử rải rác, `Iterator` của `HashSet` sẽ duyệt các phần tử theo thứ tự có vẻ ngẫu nhiên.

### 3.4. Nguyên lý hoạt động của `Map` Views *(Mục 9.4.3, 9.5)*
1. Do `Map` không kế thừa `Collection`, để duyệt hoặc thao tác kiểu tập hợp, ta gọi 1 trong 3 phương thức: `keySet()` (trả về `Set<K>`), `values()` (trả về `Collection<V>`), hoặc `entrySet()` (trả về `Set<Map.Entry<K, V>>`).
2. Các đối tượng này là **view** (không phải `HashSet` hay `TreeSet` mới). Mọi thay đổi (ví dụ xóa phần tử) trên view sẽ **phản chiếu trực tiếp** lên `Map` gốc.

---

## 4. Thuật toán, kiến trúc, bảng và sơ đồ quan trọng

### 4.1. Sơ đồ kiến trúc phân cấp Interface *(Phỏng dựng bằng Mermaid từ Figure 9.4)*
```mermaid
classDiagram
    direction BT
    class Iterable
    class Collection
    class Set
    class SequencedCollection
    class Queue
    class SequencedSet
    class List
    class Deque
    class SortedSet
    class NavigableSet

    Iterable <|-- Collection
    Collection <|-- Set
    Collection <|-- SequencedCollection
    Collection <|-- Queue
    Set <|-- SequencedSet
    SequencedCollection <|-- SequencedSet
    SequencedCollection <|-- List
    SequencedCollection <|-- Deque
    Queue <|-- Deque
    SequencedSet <|-- SortedSet
    SortedSet <|-- NavigableSet

    class Map
    class SequencedMap
    class SortedMap
    class NavigableMap
    Map <|-- SequencedMap
    SequencedMap <|-- SortedMap
    SortedMap <|-- NavigableMap

    class Iterator
    class ListIterator
    Iterator <|-- ListIterator

    class RandomAccess
```

### 4.2. Sơ đồ kiến trúc các lớp cụ thể *(Phỏng dựng bằng Mermaid từ Figure 9.5)*
```mermaid
classDiagram
    direction BT
    AbstractCollection <|-- AbstractList
    AbstractCollection <|-- AbstractSet
    AbstractCollection <|-- AbstractQueue
    AbstractCollection <|-- ArrayDeque

    AbstractList <|-- AbstractSequentialList
    AbstractList <|-- ArrayList
    AbstractSequentialList <|-- LinkedList

    AbstractSet <|-- HashSet
    AbstractSet <|-- EnumSet
    AbstractSet <|-- TreeSet
    HashSet <|-- LinkedHashSet

    AbstractQueue <|-- PriorityQueue

    AbstractMap <|-- HashMap
    AbstractMap <|-- TreeMap
    AbstractMap <|-- EnumMap
    AbstractMap <|-- WeakHashMap
    AbstractMap <|-- IdentityHashMap
    HashMap <|-- LinkedHashMap
```

### 4.3. Bảng tổng hợp các Concrete Collections *(Table 9.1)*
| Lớp (Collection Type) | Mô tả chính theo giáo trình |
| :--- | :--- |
| `ArrayList` | Chuỗi có chỉ số (indexed sequence), tự động giãn/co kích thước động. |
| `LinkedList` | Chuỗi có thứ tự, chèn và xóa hiệu quả tại bất kỳ vị trí nào. |
| `ArrayDeque` | Hàng đợi hai đầu (double-ended queue), cài đặt bằng mảng vòng (circular array). |
| `HashSet` | Tập hợp không có thứ tự, từ chối phần tử trùng lặp. |
| `TreeSet` | Tập hợp được sắp xếp (sorted set). |
| `EnumSet` | Tập hợp dành riêng cho các giá trị kiểu liệt kê (`enum`). |
| `LinkedHashSet` | Tập hợp ghi nhớ thứ tự phần tử được chèn vào. |
| `PriorityQueue` | Tập hợp cho phép loại bỏ hiệu quả phần tử nhỏ nhất. |
| `HashMap` | Cấu trúc lưu các cặp khóa/giá trị (key/value) bằng bảng băm. |
| `TreeMap` | Map mà các khóa (keys) được sắp xếp theo thứ tự. |
| `EnumMap` | Map có khóa thuộc kiểu liệt kê (`enum`). |
| `LinkedHashMap` | Map ghi nhớ thứ tự các mục (entries) được thêm vào. |
| `WeakHashMap` | Map có giá trị có thể bị Garbage Collector thu hồi nếu không còn nơi nào khác tham chiếu. |
| `IdentityHashMap` | Map so sánh khóa bằng toán tử `==` thay vì phương thức `equals()`. |

### 4.4. Các thuật toán quan trọng trong `Collections` *(Mục 9.6)*
- **Sắp xếp (`Collections.sort`, `List.sort`)**: Giả định phần tử cài đặt `Comparable`, hoặc truyền vào `Comparator`. Có thể dùng `Comparator.reverseOrder()` để sắp xếp giảm dần *(Mục 9.6.2)*.
- **Xáo trộn (`Collections.shuffle`)**: Đảo ngẫu nhiên vị trí phần tử. Nếu danh sách không cài đặt `RandomAccess`, thuật toán sẽ chép sang mảng, xáo trộn mảng rồi chép ngược lại danh sách *(Mục 9.6.2)*.
- **Tìm kiếm nhị phân (`Collections.binarySearch`)**: Tìm khóa trên danh sách/mảng **đã được sắp xếp** (có hỗ trợ truyền `Comparator`) *(Mục 9.6.3)*.
- **Thao tác hàng loạt (Bulk Operations)**: `coll1.removeAll(coll2)` (xóa các phần tử của `coll1` có trong `coll2`), `coll1.retainAll(coll2)` (giữ lại phần giao giữa `coll1` và `coll2`) *(Mục 9.6.5)*.

---

## 5. Ví dụ code có giải thích từng phần và kết quả mong đợi

### 5.1. Ví dụ từ giáo trình: Sử dụng `HashMap` *(Listing 9.5 — `v1ch09/MapDemo.java`)*
> **Lưu ý:** Đoạn code dưới đây trích từ tài liệu nguồn (sử dụng cú pháp Java mới `import module java.base;` và `IO.println`). Các dòng bị cắt cụt ở biên trong bản trích xuất (`LocalDate.of(1903, 12, 14...`) đã được chú thích rõ để sinh viên không bị lỗi biên dịch.

```java
// Trích Listing 9.5 (Core Java Vol 1) - Đã khôi phục phần ký tự bị cắt ở cuối dòng 12, 13, 23, 29
import java.time.LocalDate;
import java.util.HashMap;

class MapDemo {
    void main() {
        // 1. Khởi tạo HashMap lưu tên (String) và ngày sinh (LocalDate)
        var birthdays = new HashMap<String, LocalDate>();
        birthdays.put("Grace Hopper", LocalDate.of(1906, 12, 9));
        birthdays.put("Ada Lovelace", LocalDate.of(1915, 12, 10));
        birthdays.put("John von Neumann", LocalDate.of(1903, 12, 28)); // [Bản trích xuất bị cắt ngày]
        birthdays.put("Konrad Zuse", LocalDate.of(1910, 6, 22));

        // 2. In toàn bộ các cặp key/value
        IO.println(birthdays);

        // 3. Xóa một mục theo khóa
        birthdays.remove("Konrad Zuse");

        // 4. Ghi đè giá trị cho khóa đã tồn tại (sửa năm sinh của Ada Lovelace)
        birthdays.put("Ada Lovelace", LocalDate.of(1815, 12, 10));

        // 5. Tra cứu giá trị bằng khóa
        IO.println(birthdays.get("Ada Lovelace"));

        // 6. Duyệt toàn bộ map bằng lambda expression
        birthdays.forEach((k, v) -> IO.println("key=" + k + ", value=" + v));
    }
}
```
**Giải thích từng phần:**
- `put(key, value)`: Thêm mới cặp khóa/giá trị; nếu khóa đã tồn tại (`"Ada Lovelace"`), nó sẽ thay thế giá trị cũ.
- `remove(key)`: Xóa bỏ cả khóa lẫn giá trị tương ứng (`"Konrad Zuse"`).
- `get(key)`: Trả về giá trị gắn với khóa được truyền vào.
- `forEach((k, v) -> ...)`: Cách duyệt ngắn gọn và hiện đại nhất cho `Map`.

**Kết quả mong đợi:**
- Dòng 1 in ra dạng `{...}` chứa 4 nhà khoa học (thứ tự không cố định do `HashMap` không giữ thứ tự chèn).
- Dòng 2 in ra: `1815-12-10`.
- Các dòng tiếp theo in ra 3 cặp `key=..., value=...` (không còn `Konrad Zuse`).

### 5.2. Ví dụ minh họa **[Kiến thức bổ sung]**: Sử dụng `ArrayDeque` và `SequencedCollection`
```java
import java.util.*;

public class QueueAndSublistDemo {
    public static void main(String[] args) {
        // Minh họa Mục 9.1.1: Khai báo bằng interface Queue, cài đặt bằng ArrayDeque
        Queue<String> queue = new ArrayDeque<>();
        queue.add("Task 1");
        queue.add("Task 2");
        queue.add("Task 3");
        System.out.println("Lấy ra theo FIFO: " + queue.remove()); // Task 1

        // Minh họa Mục 9.5.1 & 9.5.3: List.of và subList view
        var staff = new ArrayList<>(List.of("An", "Binh", "Cuong", "Dung", "Em"));
        List<String> group = staff.subList(1, 3); // View gồm ["Binh", "Cuong"]
        group.clear(); // Xóa trên view sẽ xóa trực tiếp trên list gốc!
        System.out.println("List gốc sau khi clear view: " + staff);
    }
}
```
**Kết quả mong đợi:**
```text
Lấy ra theo FIFO: Task 1
List gốc sau khi clear view: [An, Dung, Em]
```

---

## 6. Các lỗi phổ biến và cách tránh

1. **Nhầm lẫn `Collection` (interface) và `Collections` (lớp tiện ích)** *(Mục 9.5.1 - Note)*:
   - *Cách tránh*: Nhớ rằng `Collection` (số ít) là giao diện gốc, còn `Collections` (có `s`) là lớp chứa các phương thức `static` hỗ trợ (như `sort`, `shuffle`, `nCopies`).
2. **Gọi `Iterator.remove()` không đúng quy trình** *(Mục 9.1.3)*:
   - *Lỗi*: Gọi `remove()` khi chưa gọi `next()` hoặc gọi `remove()` hai lần liên tiếp sẽ ném `IllegalStateException`. Ngoài ra một số iterator không hỗ trợ xóa và sẽ ném `UnsupportedOperationException`.
   - *Cách tránh*: Luôn tuân thủ chu trình `hasNext()` → `next()` → `remove()`.
3. **Vi phạm hợp đồng `equals()` và `hashCode()`** *(Mục 9.3.3)*:
   - *Lỗi*: Ghi đè `equals()` nhưng quên ghi đè `hashCode()`, dẫn đến `HashSet`/`HashMap` lưu trùng đối tượng hoặc không tìm thấy phần tử.
   - *Cách tránh*: Đảm bảo nếu `x.equals(y)` là `true` thì `x.hashCode() == y.hashCode()`.
4. **Thêm `null` vào tập hợp bất biến (`List.of`, `copyOf`)** *(Mục 9.5.2)*:
   - *Lỗi*: Các phương thức `of` và `copyOf` từ chối giá trị `null`.
   - *Cách tránh*: Kiểm tra và loại bỏ `null` trước khi tạo tập hợp bất biến.
5. **Dùng lớp cũ (Legacy) `Vector`, `Hashtable` không cần thiết** *(Mục 9.3.2, 9.7.1)*:
   - *Lỗi*: Các phương thức của `Vector` và `Hashtable` đều bị `synchronized`, gây lãng phí hiệu năng trong môi trường đơn luồng.
   - *Cách tránh*: Dùng `ArrayList`, `HashMap` cho đơn luồng; dùng `ConcurrentHashMap` cho đa luồng *(xem Chapter 10)*.
6. **Gọi `paths.remove("/tmp")` sai kiểu dữ liệu** *(Mục 9.1.3)*:
   - *Lỗi*: Do `remove(Object)` nhận `Object`, nếu `Collection<Path>` truyền vào `String`, code vẫn biên dịch được nhưng không bao giờ xóa được phần tử nào.

---

## 7. So sánh các công nghệ hoặc phương pháp liên quan

| Tiêu chí | `ArrayList` | `LinkedList` | `ArrayDeque` |
| :--- | :--- | :--- | :--- |
| **Cấu trúc nền** | Mảng động (*dynamic array*) | Danh sách liên kết (*linked list*) | Mảng vòng (*circular array*) |
| **Truy cập ngẫu nhiên (`get/set`)** | Rất nhanh | Kém hiệu quả (phải duyệt tuần tự) | Không hỗ trợ theo chỉ số |
| **Chèn/xóa ở giữa** | Chậm (phải dịch chuyển phần tử) | Hiệu quả *(Mục 9.3.1)* | Không hỗ trợ |
| **Hiệu năng Queue/Deque** | Không cài đặt `Queue` | Tốn bộ nhớ hơn, ảnh hưởng GC nhiều hơn | **Tốt nhất** *(Mục 9.1.1)* |

| Tiêu chí | `HashSet` / `HashMap` | `TreeSet` / `TreeMap` | `LinkedHashSet` / `LinkedHashMap` |
| :--- | :--- | :--- | :--- |
| **Thứ tự phần tử / khóa** | Không có thứ tự (như ngẫu nhiên) | **Được sắp xếp** (Sorted) | **Ghi nhớ thứ tự chèn** |
| **Cơ chế tổ chức** | Bảng băm (`hashCode`, `equals`) | Cây (`Comparable`/`Comparator`, `Navigable`) | Bảng băm + danh sách liên kết |
| **Khi nào nên dùng?** | Không quan tâm thứ tự, ưu tiên tốc độ | Cần dữ liệu luôn có thứ tự hoặc tìm lân cận | Cần tra cứu nhanh và giữ thứ tự thêm vào |

| Tiêu chí | Lớp cũ (`Vector`, `Hashtable`, `Enumeration`) | Lớp hiện đại (`ArrayList`, `HashMap`, `Iterator`) |
| :--- | :--- | :--- |
| **Đồng bộ hóa (Synchronized)** | Có ở mọi phương thức (chậm trong đơn luồng) | Không đồng bộ (nhanh hơn; đa luồng dùng `java.util.concurrent`) |
| **Phiên bản ra đời** | Java 1.0 | Java 1.2+ |

---

## 8. 10 câu hỏi ôn tập kèm đáp án

1. **Câu hỏi**: Hai giao diện nền tảng (fundamental interfaces) của Java Collections Framework là gì?
   - **Đáp án**: `Collection` và `Map` *(Mục 9.2)*.
2. **Câu hỏi**: Tại sao `Map` không kế thừa từ `Collection`?
   - **Đáp án**: Vì `Collection` lưu các phần tử đơn lẻ (thêm bằng `add(E)`), còn `Map` lưu các cặp khóa/giá trị (thêm bằng `put(K, V)`). Tuy nhiên có thể lấy các view kiểu `Collection`/`Set` từ `Map` qua `keySet()`, `values()`, `entrySet()` *(Mục 9.2, 9.4.3)*.
3. **Câu hỏi**: Giao diện nào được giới thiệu trong Java 21 để truy cập đồng nhất phần tử đầu/cuối và duyệt ngược?
   - **Đáp án**: `SequencedCollection<E>` (cùng các giao diện con/tương ứng là `SequencedSet` và `SequencedMap`) *(Mục 9.2)*.
4. **Câu hỏi**: Trong `HashSet`, số lượng bucket mặc định là bao nhiêu và theo quy luật toán học nào?
   - **Đáp án**: Mặc định là `16`, và số lượng bucket luôn là lũy thừa của 2 *(Mục 9.3.3 - Note)*.
5. **Câu hỏi**: Điều kiện bắt buộc giữa `equals()` và `hashCode()` là gì?
   - **Đáp án**: Nếu `x.equals(y)` trả về `true`, thì `x.hashCode()` bắt buộc phải bằng `y.hashCode()` *(Mục 9.3.3)*.
6. **Câu hỏi**: Khi duyệt qua một `PriorityQueue` bằng `Iterator`, các phần tử có đảm bảo được sắp xếp hoàn toàn không?
   - **Đáp án**: Không. `PriorityQueue` dùng cấu trúc `heap` nên chỉ đảm bảo phần tử nhỏ nhất ở gốc khi gọi `remove()`, không sắp xếp toàn bộ các phần tử *(Mục 9.3.6)*.
7. **Câu hỏi**: Sự khác biệt giữa `Collections` và `Collection` là gì?
   - **Đáp án**: `Collection` là giao diện gốc cho các tập hợp; `Collections` là lớp tiện ích chứa các phương thức tĩnh thao tác trên tập hợp *(Mục 9.5.1 - Note)*.
8. **Câu hỏi**: Khi gọi `staff.subList(10, 20)`, chỉ số nào được bao gồm (inclusive) và chỉ số nào bị loại trừ (exclusive)?
   - **Đáp án**: Chỉ số `10` được bao gồm (inclusive), chỉ số `20` bị loại trừ (exclusive) — lấy từ phần tử 10 đến 19 *(Mục 9.5.3)*.
9. **Câu hỏi**: Vì sao `ArrayDeque` thường được ưu tiên hơn `LinkedList` khi dùng làm `Queue`?
   - **Đáp án**: Do `ArrayDeque` dùng mảng vòng, tiết kiệm bộ nhớ hơn và ít gây áp lực cho bộ thu gom rác (garbage collector) hơn `LinkedList` *(Mục 9.1.1)*.
10. **Câu hỏi**: Làm thế nào để chuyển một `Enumeration` từ lớp legacy sang `ArrayList`?
    - **Đáp án**: Sử dụng phương thức `Collections.list(enumeration)` *(Mục 9.7.2)*.

---

## 9. 5 bài tập thực hành tăng dần độ khó *(Kiến thức bổ sung của giảng viên)*

1. **Bài 1 (Dễ) — Quản lý hàng đợi in ấn**: Khai báo biến kiểu `Queue<String>` khởi tạo bằng `ArrayDeque`. Thêm 5 tên tài liệu, in số lượng phần tử và lấy lần lượt từng tài liệu ra theo đúng thứ tự FIFO.
2. **Bài 2 (Trung bình) — Đếm từ duy nhất**: Đọc một đoạn văn bản bất kỳ, tách các từ và đưa vào `HashSet<String>`. In ra tổng số từ và số lượng từ không trùng lặp. Sau đó thử đổi sang `TreeSet<String>` và nhận xét sự khác biệt về thứ tự in ra.
3. **Bài 3 (Trung bình) — Từ điển tần suất từ**: Sử dụng `HashMap<String, Integer>` và phương thức `putIfAbsent` hoặc `computeIfAbsent` (hoặc `merge`) để đếm số lần xuất hiện của mỗi từ trong câu. In kết quả bằng `forEach((k, v) -> ...)`.
4. **Bài 4 (Khá) — Xử lý vùng con (Subrange View) & Sắp xếp**: Tạo một `ArrayList<String>` chứa danh sách 10 sinh viên. Sắp xếp danh sách bằng `Collections.sort()`, sau đó dùng `subList(0, 3)` để lấy view của 3 sinh viên đầu tiên, thử `clear()` view đó và kiểm chứng sự thay đổi trên danh sách gốc.
5. **Bài 5 (Khó) — Giao của hai tập hợp & Hàng đợi ưu tiên**: Cho hai `Set<Integer>` chứa mã số sinh viên đăng ký hai môn học khác nhau. Sử dụng `retainAll()` để tìm sinh viên học cả hai môn. Đưa danh sách sinh viên đó vào `PriorityQueue` để xuất lần lượt theo thứ tự mã số tăng dần.

---

## 10. Mini Project: Hệ thống quản lý công việc & từ điển tra cứu nhanh *(Kiến thức bổ sung)*

### Đề bài
Xây dựng ứng dụng console **Task & Tag Manager** áp dụng tổng hợp các cấu trúc trong Chapter 9:
- **Lưu trữ danh sách công việc**: Dùng `List<Task>` (`ArrayList`) để hỗ trợ sắp xếp theo độ ưu tiên (`Collections.sort` + `Comparator`).
- **Hàng đợi xử lý việc gấp**: Dùng `PriorityQueue<Task>` để luôn lấy ra công việc có mức ưu tiên cao nhất (số nhỏ nhất).
- **Lịch sử thao tác gần đây**: Dùng `Deque<String>` (`ArrayDeque`) hỗ trợ thêm/xóa hai đầu (mô phỏng Undo).
- **Phân loại theo nhãn (Tag)**: Dùng `Map<String, Set<Task>>` (`HashMap` ánh xạ từ tên nhãn sang `HashSet` các công việc, đảm bảo 1 công việc không bị gắn trùng 1 nhãn).
- **Báo cáo bất biến**: Trước khi xuất báo cáo tổng kết, tạo bản sao chỉ đọc bằng `List.copyOf(...)` để tránh bị sửa đổi ngoài ý muốn.

---
*Chúc các em học tốt và nắm vững Java Collections Framework!*