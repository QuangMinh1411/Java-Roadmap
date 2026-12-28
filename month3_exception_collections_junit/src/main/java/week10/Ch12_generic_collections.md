# Tóm tắt Chương 12: Tập hợp tổng quát (Generic Collections)

> **Lưu ý về nguồn tài liệu:**  
> Tài liệu đính kèm (`Java for Programmers with Generative AI`, 5th Edition – Paul & Harvey Deitel) **chỉ cung cấp mục lục chi tiết (Mục 12.1 – 12.13) và phần giới thiệu tổng quan** về Chương 12 (*Part 4: Data Structures, Generic Collections, Lambdas and Streams*, *Tour of the Book*). Các trang nội dung chi tiết, hình minh họa gốc và đoạn mã nguồn (code listings) bên trong Chương 12 **không có trong dữ liệu nguồn**.  
> Do đó, tài liệu này phân biệt rõ:
> - **[Giáo trình]**: Các mục, chủ đề và mô tả được xác nhận trực tiếp từ mục lục và phần giới thiệu sách (kèm tham chiếu Chương 5, 6, 8).
> - **[Kiến thức bổ sung]**: Định nghĩa chuẩn của Java API, sơ đồ kiến trúc, ví dụ code minh họa và phân tích chuyên sâu do giảng viên biên soạn để phục vụ việc học tập.

---

## 1. Mục tiêu học tập và các kiến thức tiên quyết

### Mục tiêu học tập
- **[Giáo trình – High-Level Overview & Tour of the Book]**:
  - Sử dụng các cấu trúc dữ liệu đóng gói sẵn (prepackaged / pre-built generic data structures) từ **Java Collections Framework (JCF)** để tránh phải tự cài đặt lại từ đầu (*reinventing the wheel*).
  - Hiểu các giao diện (interfaces) định nghĩa khả năng của từng loại tập hợp, các lớp (classes) triển khai chúng, các phương thức xử lý đối tượng tập hợp, và bộ lặp (**Iterators**) dùng để duyệt phần tử.
- **[Kiến thức bổ sung]**:
  - Phân biệt rõ khi nào nên dùng `List`, `Set`, `Queue`, `PriorityQueue`, `Map`.
  - Hiểu cơ chế *boxing/unboxing*, *hashing* (`hashCode` & `equals`), tập hợp bất biến (*immutable collections*) và tập hợp đồng thời (*concurrent collections*).

### Kiến thức tiên quyết
- **[Giáo trình – Mục lục & Tour of the Book]**:
  - **Chương 6 (Mục 6.19, 6.20)**: Hiểu mảng (arrays), lớp tiện ích `Arrays` và bước đầu làm quen với `ArrayList<E>`.
  - **Chương 8 (Records & `final`)**: Hiểu khái niệm lớp tùy chỉnh, `equals()` và `hashCode()` (được nhắc trước sẽ bàn sâu ở **Mục 12.10**).
  - **Chương 9–10**: Hiểu kế thừa (inheritance), giao diện (interfaces), tính đa hình (polymorphism) và xử lý ngoại lệ (exception handling).

---

## 2. Các khái niệm quan trọng và định nghĩa chính xác

*(Dựa trên cấu trúc các mục 12.2 – 12.12 trong giáo trình; phần định nghĩa chi tiết là [Kiến thức bổ sung] theo chuẩn Java API)*

- **Khung tập hợp Java (Java Collections Framework – JCF) *(Mục 12.2)***: Hệ thống các giao diện (interfaces), lớp triển khai (implementations) và thuật toán (algorithms) chuẩn hóa để lưu trữ và thao tác trên nhóm các đối tượng trong bộ nhớ.
- **Lớp bao kiểu dữ liệu (Type-Wrapper Classes) *(Mục 12.3)***: Các lớp đại diện cho 8 kiểu nguyên thủy (primitive types) dưới dạng đối tượng (`Byte`, `Short`, `Integer`, `Long`, `Float`, `Double`, `Boolean`, `Character`), vì Generic trong Java chỉ làm việc với kiểu tham chiếu (reference types).
- **Đóng gói và Mở gói tự động (Boxing & Unboxing) *(Mục 12.4)***:
  - *Autoboxing*: Tự động chuyển đổi giá trị kiểu nguyên thủy sang đối tượng lớp bao tương ứng (VD: `int` → `Integer`).
  - *Unboxing*: Tự động chuyển đổi ngược lại từ đối tượng lớp bao sang kiểu nguyên thủy (VD: `Integer` → `int`).
- **Danh sách (List) *(Mục 12.5)***: Tập hợp có thứ tự (ordered collection / sequence) cho phép lưu phần tử trùng lặp và truy cập bằng chỉ số (index). Bao gồm `ArrayList` *(12.5.1)* và `LinkedList` *(12.5.2)*.
- **Bộ lặp (Iterator) *(Mục 12.5.1)***: Đối tượng cho phép duyệt tuần tự qua các phần tử của tập hợp mà không cần biết cấu trúc lưu trữ bên trong, đồng thời hỗ trợ xóa phần tử an toàn khi đang duyệt.
- **Góc nhìn tập hợp (Views into Collections) *(Mục 12.5.3)***: Đối tượng đại diện được tạo ra từ một mảng hoặc tập hợp khác (ví dụ `Arrays.asList(...)`). Thay đổi trên *view* sẽ tác động trực tiếp lên dữ liệu gốc (và ngược lại), nhưng thường có kích thước cố định.
- **Hàng đợi (Queue) & Hàng đợi ưu tiên (PriorityQueue) *(Mục 12.7)***:
  - `Queue`: Cấu trúc dữ liệu hoạt động theo nguyên tắc FIFO (*First-In, First-Out* – Vào trước ra trước).
  - `PriorityQueue`: Hàng đợi sắp xếp phần tử theo thứ tự ưu tiên tự nhiên (*natural ordering*) hoặc theo một `Comparator` tùy chỉnh thay vì thứ tự chèn vào.
- **Bảng băm (Hash Tables) *(Mục 12.8)***: Cấu trúc dữ liệu ánh xạ khóa sang vị trí bộ nhớ (*bucket*) thông qua hàm băm (`hashCode()`), cho phép tìm kiếm, chèn, xóa với độ phức tạp trung bình $O(1)$.
- **Tập hợp không trùng lặp (Sets) *(Mục 12.9)***: Tập hợp không cho phép chứa các phần tử trùng lặp (kiểm tra dựa trên `equals()` và `hashCode()` hoặc `compareTo()`). Các lớp phổ biến: `HashSet`, `TreeSet`, `LinkedHashSet`.
- **Ánh xạ (Maps) *(Mục 12.10)***: Cấu trúc lưu trữ dữ liệu theo cặp **khóa – giá trị (key-value pairs)**. Khóa phải là duy nhất, mỗi khóa ánh xạ tới tối đa một giá trị. Các lớp phổ biến: `HashMap`, `TreeMap`, `LinkedHashMap`.
- **Phương thức khởi tạo tiện lợi cho tập hợp bất biến (Convenience Factory Methods for Immutable Collections) *(Mục 12.11)***: Các phương thức tĩnh như `List.of()`, `Set.of()`, `Map.of()` (từ Java 9) giúp tạo nhanh các tập hợp không thể thay đổi (unmodifiable/immutable).
- **Tập hợp đồng thời (Concurrent Collections) *(Mục 12.12)***: Các lớp tập hợp an toàn luồng (*thread-safe*) trong gói `java.util.concurrent` (như `ConcurrentHashMap`, `CopyOnWriteArrayList`) được tối ưu cho lập trình đa luồng (multithreading).

---

## 3. Giải thích nguyên lý hoạt động từng bước

*([Kiến thức bổ sung] minh họa các cơ chế cốt lõi được liệt kê tại Mục 12.4, 12.6, 12.8)*

### 3.1. Cơ chế Băm (Hashing) trong `HashMap` / `HashSet` *(Mục 12.8 – 12.10)*
1. **Tính mã băm (Hash Code)**: Khi thêm đối tượng `key`, Java gọi phương thức `key.hashCode()` để nhận một số nguyên.
2. **Xác định chỉ số ngăn (Bucket Index)**: Áp dụng phép toán bit/modulo lên mã băm để tìm ra vị trí *bucket* tương ứng trong mảng nội bộ.
3. **Kiểm tra đụng độ (Collision Resolution)**:
   - Nếu *bucket* đang trống → chèn trực tiếp phần tử mới.
   - Nếu *bucket* đã có phần tử → gọi `equals()` để so sánh với từng khóa trong *bucket*.
     - Nếu trùng khóa → ghi đè giá trị mới (với `Map`) hoặc bỏ qua (với `Set`).
     - Nếu khác khóa → thêm vào danh sách liên kết hoặc cây cân bằng (Red-Black Tree trong Java 8+) tại *bucket* đó.

### 3.2. Các thao tác thuật toán của lớp `Collections` *(Mục 12.6)*
- `sort` *(12.6.1)*: Sắp xếp `List` theo thứ tự tự nhiên (`Comparable`) hoặc theo `Comparator` (dùng thuật toán TimSort ổn định).
- `shuffle` *(12.6.2)*: Xáo trộn ngẫu nhiên thứ tự phần tử trong `List`.
- `reverse`, `fill`, `copy`, `max`, `min` *(12.6.3)*: Đảo ngược danh sách, gán cùng một giá trị, sao chép sang danh sách đích (cần đủ kích thước), tìm phần tử lớn nhất/nhỏ nhất.
- `binarySearch` *(12.6.4)*: Tìm kiếm nhị phân trên **`List` đã được sắp xếp**. Độ phức tạp $O(\log n)$.
- `addAll`, `frequency`, `disjoint` *(12.6.5)*: Thêm nhiều phần tử, đếm số lần xuất hiện của một phần tử, kiểm tra hai tập hợp có hoàn toàn tách rời (không có phần tử chung) hay không.

---

## 4. Thuật toán, kiến trúc, bảng và sơ đồ quan trọng

*([Kiến thức bổ sung] trực quan hóa kiến trúc Java Collections Framework tương ứng với Mục 12.2 – 12.10)*

### Sơ đồ phân cấp Java Collections Framework (Mermaid)

```mermaid
classDiagram
    class Iterable {
        <<interface>>
    }
    class Collection {
        <<interface>>
    }
    class List {
        <<interface>>
    }
    class Set {
        <<interface>>
    }
    class Queue {
        <<interface>>
    }
    class Map {
        <<interface>>
    }

    Iterable <|-- Collection
    Collection <|-- List
    Collection <|-- Set
    Collection <|-- Queue

    List <|.. ArrayList
    List <|.. LinkedList
    Queue <|.. LinkedList
    Queue <|.. PriorityQueue
    Set <|.. HashSet
    Set <|.. TreeSet
    Map <|.. HashMap
    Map <|.. TreeMap
```

### Quy trình chọn cấu trúc dữ liệu phù hợp (Mermaid)

```mermaid
flowchart TD
    A[Cần lưu trữ dữ liệu?] --> B{Lưu theo cặp Key-Value?}
    B -- Có --> C{Cần sắp xếp theo Key?}
    C -- Có --> D[TreeMap]
    C -- Không --> E[HashMap / ConcurrentHashMap]
    B -- Không --> F{Cho phép trùng lặp?}
    F -- Không --> G{Cần sắp xếp phần tử?}
    G -- Có --> H[TreeSet]
    G -- Không --> I[HashSet]
    F -- Có --> J{Xử lý theo thứ tự ưu tiên/FIFO?}
    J -- Có --> K[PriorityQueue / Queue]
    J -- Không --> L{Truy cập ngẫu nhiên nhiều hay chèn/xóa đầu-giữa nhiều?}
    L -- Truy cập nhiều --> M[ArrayList]
    L -- Chèn/xóa nhiều --> N[LinkedList]
```

### Bảng tóm tắt độ phức tạp thời gian trung bình (Big O)

| Cấu trúc dữ liệu | Truy cập (Access) | Tìm kiếm (Search) | Chèn (Insert) | Xóa (Delete) | Ghi chú |
| :--- | :---: | :---: | :---: | :---: | :--- |
| **`ArrayList`** *(12.5.1)* | $O(1)$ | $O(n)$ | $O(n)$ *(cuối: $O(1)$)* | $O(n)$ | Mảng động liên tiếp |
| **`LinkedList`** *(12.5.2)* | $O(n)$ | $O(n)$ | $O(1)$ *(tại node đã biết)* | $O(1)$ *(tại node đã biết)* | Danh sách liên kết đôi |
| **`PriorityQueue`** *(12.7)* | $O(1)$ *(peek)* | $O(n)$ | $O(\log n)$ | $O(\log n)$ *(poll)* | Cấu trúc Binary Heap |
| **`HashSet` / `HashMap`** *(12.8–12.10)* | - | $O(1)$ | $O(1)$ | $O(1)$ | Dựa trên bảng băm |
| **`TreeSet` / `TreeMap`** *(12.9–12.10)* | - | $O(\log n)$ | $O(\log n)$ | $O(\log n)$ | Dựa trên cây đỏ-đen |

---

## 5. Ví dụ code có giải thích từng phần và kết quả mong đợi

> **Lưu ý:** Đoạn code dưới đây là **[Kiến thức bổ sung]** do giảng viên viết để minh họa các chủ đề trong Mục 12.4 – 12.11, **không phải** code trích từ hình/bài mẫu gốc trong giáo trình.

```java
import java.util.*;

public class CollectionsDemo {
    public static void main(String[] args) {
        // 1. List, Autoboxing (12.4) & Arrays.asList (12.5.3)
        List<Integer> scores = new ArrayList<>(Arrays.asList(85, 92, 78, 92, 65));

        // 2. Thuật toán từ lớp Collections (12.6)
        Collections.sort(scores); // Sắp xếp tăng dần
        int idx = Collections.binarySearch(scores, 85);
        System.out.println("Sorted scores: " + scores);
        System.out.println("Index of 85: " + idx);

        // 3. Loại bỏ phần tử trùng bằng Set (12.9)
        Set<Integer> uniqueScores = new LinkedHashSet<>(scores);
        System.out.println("Unique scores: " + uniqueScores);

        // 4. Đếm tần suất bằng Map (12.10)
        Map<Integer, Integer> freqMap = new HashMap<>();
        for (int s : scores) { // Unboxing Integer -> int
            freqMap.put(s, freqMap.getOrDefault(s, 0) + 1);
        }
        System.out.println("Frequency map: " + freqMap);

        // 5. Convenience Factory Method cho tập hợp bất biến (12.11)
        List<String> fixedRoles = List.of("ADMIN", "USER", "GUEST");
        System.out.println("Immutable roles: " + fixedRoles);
    }
}
```

### Giải thích từng phần
1. `new ArrayList<>(Arrays.asList(...))`: Bọc *view* `Arrays.asList` vào một `ArrayList` thực thụ để có thể thay đổi kích thước (thêm/xóa) linh hoạt. Các số nguyên `int` được *autoboxing* thành `Integer`.
2. `Collections.sort(scores)` trước `binarySearch`: Đảm bảo điều kiện tiên quyết của tìm kiếm nhị phân là danh sách đã sắp xếp.
3. `LinkedHashSet`: Vừa loại bỏ phần tử trùng lặp (`92`), vừa giữ nguyên thứ tự đã sắp xếp.
4. `freqMap.getOrDefault(s, 0) + 1`: Pattern chuẩn khi thống kê tần suất với `Map`.
5. `List.of(...)`: Tạo danh sách bất biến (*immutable*). Mọi thao tác `add`/`remove`/`set` sẽ ném ngoại lệ `UnsupportedOperationException`.

### Kết quả mong đợi
```text
Sorted scores: [65, 78, 85, 92, 92]
Index of 85: 2
Unique scores: [65, 78, 85, 92]
Frequency map: {65=1, 78=1, 85=1, 92=2}
Immutable roles: [ADMIN, USER, GUEST]
```

---

## 6. Các lỗi phổ biến và cách tránh

*([Kiến thức bổ sung] – Các lỗi kinh điển khi làm việc với Java Collections)*

1. **Lỗi `ConcurrentModificationException` khi xóa phần tử trong vòng lặp `for-each`**:
   - *Nguyên nhân*: Gọi `list.remove(item)` bên trong vòng lặp nâng cao (`enhanced for`).
   - *Cách tránh*: Dùng `Iterator.remove()` hoặc `list.removeIf(condition)`.
2. **Quên sắp xếp trước khi gọi `Collections.binarySearch()`**:
   - *Nguyên nhân*: Truyền danh sách chưa sắp xếp (giống lỗi đã cảnh báo với `Arrays.binarySearch` ở Chương 6, Mục 6.19).
   - *Cách tránh*: Luôn gọi `Collections.sort(list)` trước (hoặc đảm bảo dữ liệu đã sắp xếp theo đúng `Comparator`).
3. **Thay đổi kích thước `Arrays.asList(...)` hoặc `List.of(...)`**:
   - *Nguyên nhân*: Gọi `.add()` hoặc `.remove()` trên *view* kích thước cố định hoặc tập hợp bất biến → gây lỗi `UnsupportedOperationException`.
   - *Cách tránh*: Bọc lại bằng `new ArrayList<>(list)` nếu cần chỉnh sửa.
4. **Ghi đè `equals()` nhưng quên ghi đè `hashCode()` khi dùng `HashSet`/`HashMap`**:
   - *Nguyên nhân*: Hai đối tượng bằng nhau về mặt logic nhưng sinh ra hai mã băm khác nhau → `HashSet` chứa trùng lặp, `HashMap.get()` trả về `null`.
   - *Cách tránh*: Luôn ghi đè đồng bộ cả `equals()` và `hashCode()` (hoặc dùng `record` đã học ở Chương 8).
5. **Lỗi `NullPointerException` khi Unboxing**:
   - *Nguyên nhân*: Gán một tham chiếu `Integer` đang mang giá trị `null` vào biến kiểu `int`.
   - *Cách tránh*: Kiểm tra `null` trước khi thực hiện phép toán hoặc gán sang kiểu nguyên thủy.

---

## 7. So sánh các công nghệ hoặc phương pháp liên quan

*([Kiến thức bổ sung])*

| Tiêu chí | `ArrayList` *(12.5.1)* | `LinkedList` *(12.5.2)* |
| :--- | :--- | :--- |
| Cấu trúc bên trong | Mảng động liên tiếp (Dynamic array) | Danh sách liên kết đôi (Doubly linked list) |
| Truy cập theo chỉ số (`get(i)`) | Rất nhanh: $O(1)$ | Chậm: $O(n)$ |
| Chèn/Xóa ở đầu hoặc giữa | Chậm: $O(n)$ (phải dịch chuyển phần tử) | Nhanh: $O(1)$ (nếu đã có node/iterator) |
| Tiêu tốn bộ nhớ | Thấp hơn (chỉ lưu dữ liệu + dung lượng dự phòng) | Cao hơn (mỗi node lưu thêm 2 tham chiếu `prev`/`next`) |

| Tiêu chí | `HashMap` *(12.10)* | `TreeMap` *(12.10)* | `ConcurrentHashMap` *(12.12)* |
| :--- | :--- | :--- | :--- |
| Thứ tự khóa (Keys) | Không đảm bảo thứ tự | Sắp xếp tăng dần / theo `Comparator` | Không đảm bảo thứ tự |
| Độ phức tạp `get`/`put` | $O(1)$ trung bình | $O(\log n)$ | $O(1)$ trung bình |
| Cho phép khóa `null` | Cho phép 1 khóa `null` | Không cho phép `null` | Không cho phép `null` |
| An toàn luồng (Thread-safe) | Không | Không | Có (tối ưu khóa phân đoạn) |

---

## 8. 10 câu hỏi ôn tập kèm đáp án

1. **Tại sao không thể khai báo `List<int>` trong Java?**
   - *Đáp án*: Vì Java Generics chỉ hỗ trợ kiểu tham chiếu (reference types). Phải dùng lớp bao kiểu dữ liệu (wrapper class) là `List<Integer>`. *(Mục 12.3)*
2. **Autoboxing và Unboxing là gì?**
   - *Đáp án*: Autoboxing là tự động chuyển kiểu nguyên thủy sang wrapper object; Unboxing là chuyển ngược lại từ wrapper object về kiểu nguyên thủy. *(Mục 12.4)*
3. **Nên chọn `ArrayList` hay `LinkedList` khi ứng dụng chủ yếu đọc dữ liệu ngẫu nhiên theo index?**
   - *Đáp án*: Chọn `ArrayList` vì độ phức tạp truy cập `get(index)` là $O(1)$, so với $O(n)$ của `LinkedList`. *(Mục 12.5)*
4. **Điều gì xảy ra nếu gọi `add()` trên kết quả trả về của `Arrays.asList(...)`?**
   - *Đáp án*: Ném ngoại lệ `UnsupportedOperationException` vì đó là *view* có kích thước cố định gắn liền với mảng gốc. *(Mục 12.5.3)*
5. **Điều kiện tiên quyết để sử dụng `Collections.binarySearch()` là gì?**
   - *Đáp án*: Danh sách phải được sắp xếp trước theo đúng thứ tự tìm kiếm. *(Mục 12.6.4)*
6. **`PriorityQueue` sắp xếp các phần tử như thế nào?**
   - *Đáp án*: Theo thứ tự tự nhiên (`Comparable`) hoặc theo một `Comparator` được cung cấp khi khởi tạo (phần tử có độ ưu tiên cao nhất luôn nằm ở đầu hàng đợi). *(Mục 12.7)*
7. **Hai phương thức nào của lớp `Object` phải phối hợp chặt chẽ khi đưa đối tượng vào `HashSet` hoặc dùng làm khóa trong `HashMap`?**
   - *Đáp án*: `hashCode()` và `equals()`. *(Mục 12.8 – 12.10)*
8. **Sự khác biệt chính giữa `Set` và `List` là gì?**
   - *Đáp án*: `List` cho phép phần tử trùng lặp và truy cập theo chỉ số; `Set` không cho phép phần tử trùng lặp. *(Mục 12.5 & 12.9)*
9. **Ưu điểm của `List.of()` / `Set.of()` / `Map.of()` là gì?**
   - *Đáp án*: Cú pháp ngắn gọn để tạo tập hợp bất biến (*immutable*), tiết kiệm bộ nhớ và an toàn hơn khi truyền dữ liệu chỉ đọc. *(Mục 12.11)*
10. **Khi nhiều luồng (threads) cùng đọc/ghi một bảng ánh xạ dữ liệu, nên dùng lớp nào thay cho `HashMap`?**
    - *Đáp án*: `ConcurrentHashMap` trong gói `java.util.concurrent`. *(Mục 12.12)*

---

## 9. 5 bài tập thực hành tăng dần độ khó

*([Kiến thức bổ sung] – Bài tập tự luyện theo chủ đề từng mục của Chương 12)*

1. **Cơ bản (`ArrayList` & `Collections`)**: Nhập một danh sách tên sinh viên vào `ArrayList<String>`. Sắp xếp theo thứ tự bảng chữ cái (`Collections.sort`), đảo ngược (`Collections.reverse`) và in ra màn hình.
2. **Dễ (`Set` & `Iterator`)**: Cho một mảng số nguyên có nhiều phần tử trùng lặp. Chuyển sang `HashSet` để lọc trùng, sau đó dùng `Iterator` để xóa tất cả các số chẵn và in kết quả.
3. **Trung bình (`Map` – Đếm từ)**: Nhập một đoạn văn bản tiếng Anh. Tách từ bằng `split()` và dùng `HashMap<String, Integer>` để thống kê tần suất xuất hiện của từng từ (không phân biệt hoa thường).
4. **Khá (`PriorityQueue` & `Comparator`)**: Tạo lớp/record `Task(String name, int priority)`. Đưa 5 công việc vào `PriorityQueue` sao cho công việc có độ ưu tiên nhỏ nhất (số 1 = khẩn cấp nhất) được lấy ra trước bằng `poll()`.
5. **Nâng cao (`TreeMap` & `Collections.disjoint`)**: Xây dựng từ điển anh-việt đơn giản bằng `TreeMap<String, Set<String>>` (một từ tiếng Anh có nhiều nghĩa). Viết hàm kiểm tra hai từ có chung nghĩa nào không bằng `Collections.disjoint()`.

---

## 10. Mini Project: Hệ thống quản lý đơn hàng & thống kê bán hàng mini

- **Mô tả bài toán**: Xây dựng ứng dụng console mô phỏng xử lý đơn hàng trong cửa hàng trực tuyến, kết hợp toàn bộ kiến thức Chương 12.
- **Yêu cầu cấu trúc dữ liệu**:
  - `List<Order>` (`ArrayList`): Lưu lịch sử toàn bộ đơn hàng đã xử lý.
  - `Queue<Order>` (`PriorityQueue`): Hàng đợi xử lý đơn hàng ưu tiên khách hàng VIP trước.
  - `Set<String>` (`HashSet`): Lưu danh sách các mã khách hàng duy nhất đã mua hàng.
  - `Map<String, Double>` (`HashMap`): Tính tổng doanh thu theo từng danh mục sản phẩm.
  - `Set<String>` (`Set.of`): Danh sách các danh mục hợp lệ bất biến (VD: `"BOOK"`, `"TECH"`, `"FASHION"`).
- **Chức năng chính**:
  1. Thêm đơn hàng mới vào `PriorityQueue` (kiểm tra danh mục hợp lệ từ `Set.of`).
  2. Xử lý lần lượt các đơn hàng từ `PriorityQueue`, đẩy vào lịch sử `ArrayList`, cập nhật `HashSet` khách hàng và cộng dồn doanh thu vào `HashMap`.
  3. Hiển thị báo cáo tổng hợp: Top đơn hàng giá trị cao nhất (`Collections.max`), số lượng khách hàng duy nhất và bảng doanh thu theo danh mục.