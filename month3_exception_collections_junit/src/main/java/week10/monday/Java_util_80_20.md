# Java `java.util` — Tóm tắt Pareto 80/20

**Nguồn:** [Oracle Java SE 21 — Package java.util](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/package-summary.html).

*Đây là trang tổng quan API của package. Ghi chú ưu tiên Collections Framework, bổ sung ví dụ ứng dụng và sơ đồ quan hệ để dễ ôn tập. Các sơ đồ chỉ thể hiện những quan hệ quan trọng, không liệt kê toàn bộ API hay hệ lớp cha trừu tượng.*

## 1. Mục tiêu chính của chương

Hiểu và sử dụng `java.util` để:

- **Lưu trữ, tra cứu, xử lý dữ liệu** bằng collections.
- Sắp xếp, tìm kiếm và duyệt phần tử.
- Sử dụng các tiện ích như `Scanner`, `Optional`, `Objects`, `Properties`.

**Trọng tâm 80/20:** nắm chắc `List`, `Set`, `Map`, `Deque` và cách chọn implementation phù hợp.

## 2. Các khái niệm quan trọng nhất

### Chọn cấu trúc dữ liệu theo nhu cầu

| Nhu cầu | Interface | Implementation thường dùng | Đặc điểm |
|---|---|---|---|
| Danh sách, truy cập theo chỉ số | `List<E>` | `ArrayList<>` | Giữ thứ tự, cho phép trùng |
| Tập hợp phần tử duy nhất | `Set<E>` | `HashSet<>` | Không trùng, không đảm bảo thứ tự duyệt |
| Loại trùng và giữ thứ tự thêm | `Set<E>` | `LinkedHashSet<>` | Có thứ tự duyệt xác định |
| Tra cứu theo khóa | `Map<K,V>` | `HashMap<>` | Khóa duy nhất; giá trị được trùng |
| Tra cứu và sắp xếp theo khóa | `Map<K,V>` | `TreeMap<>` | Khóa theo natural order hoặc comparator |
| Hàng đợi/ngăn xếp | `Deque<E>` | `ArrayDeque<>` | Thêm, lấy ở hai đầu |
| Xử lý theo độ ưu tiên | `Queue<E>` | `PriorityQueue<>` | Phần tử đầu theo thứ tự ưu tiên |

### Các phân biệt cần hiểu

- **Interface và implementation:** thường khai báo `List<String> names = new ArrayList<>();`.
- **Generics:** `<E>` là kiểu phần tử; `<K,V>` là kiểu khóa và giá trị. Dùng `Integer`, không dùng `int` làm type argument.
- **`Collection`** là interface gốc của hệ collections; **`Collections`** là lớp tiện ích chứa static methods.
- **`Map` không kế thừa `Collection`.**
- **Có thứ tự — ordered** không đồng nghĩa **đã sắp xếp — sorted**.
- Java 21 có `SequencedCollection`, `SequencedSet`, `SequencedMap` cho cấu trúc có thứ tự duyệt xác định, hỗ trợ thao tác hai đầu và đảo chiều.

### Sơ đồ interface: Collection, List, Set và Deque

Mũi tên tam giác trỏ về **interface cha** (`extends`). `Iterable` thuộc `java.lang`; các interface còn lại thuộc `java.util`.

```mermaid
classDiagram
direction TB
class Iterable {
    <<interface>>
}
class Collection {
    <<interface>>
}
class SequencedCollection {
    <<interface>>
}
class List {
    <<interface>>
}
class Set {
    <<interface>>
}
class SequencedSet {
    <<interface>>
}
class SortedSet {
    <<interface>>
}
class NavigableSet {
    <<interface>>
}
class Queue {
    <<interface>>
}
class Deque {
    <<interface>>
}
Iterable <|-- Collection
Collection <|-- SequencedCollection
Collection <|-- Set
Collection <|-- Queue
SequencedCollection <|-- List
SequencedCollection <|-- SequencedSet
Set <|-- SequencedSet
SequencedSet <|-- SortedSet
SortedSet <|-- NavigableSet
Queue <|-- Deque
SequencedCollection <|-- Deque
```

**Điểm cần đọc đúng:** trong Java 21, `List` kế thừa `SequencedCollection`; `Deque` kế thừa cả `Queue` và `SequencedCollection`; `SequencedSet` kết hợp tính duy nhất với thứ tự duyệt.

### Sơ đồ class triển khai List, Queue và Deque

Đường nét đứt với tam giác thể hiện **class triển khai interface** (`implements`). Các lớp cha trừu tượng được lược bỏ.

```mermaid
classDiagram
direction TB
class List {
    <<interface>>
}
class Queue {
    <<interface>>
}
class Deque {
    <<interface>>
}
List <|.. ArrayList
List <|.. LinkedList
Deque <|.. LinkedList
Deque <|.. ArrayDeque
Queue <|.. PriorityQueue
```

`LinkedList` vừa là `List` vừa là `Deque`. `ArrayDeque` thích hợp cho các thao tác queue/stack thông dụng; `PriorityQueue` chọn phần tử theo độ ưu tiên, không theo thứ tự thêm.

### Sơ đồ class triển khai Set

```mermaid
classDiagram
direction TB
class Set {
    <<interface>>
}
class SequencedSet {
    <<interface>>
}
class NavigableSet {
    <<interface>>
}
Set <|.. HashSet
HashSet <|-- LinkedHashSet
SequencedSet <|.. LinkedHashSet
NavigableSet <|.. TreeSet
```

`LinkedHashSet` kế thừa `HashSet` và triển khai `SequencedSet`. `TreeSet` triển khai `NavigableSet`, nên cũng có các khả năng của `SortedSet`, `SequencedSet` và `Set`.

### Sơ đồ Map và các class quan trọng

```mermaid
classDiagram
direction TB
class Map {
    <<interface>>
}
class SequencedMap {
    <<interface>>
}
class SortedMap {
    <<interface>>
}
class NavigableMap {
    <<interface>>
}
Map <|-- SequencedMap
SequencedMap <|-- SortedMap
SortedMap <|-- NavigableMap
Map <|.. HashMap
HashMap <|-- LinkedHashMap
SequencedMap <|.. LinkedHashMap
NavigableMap <|.. TreeMap
```

`HashMap` không đảm bảo thứ tự duyệt. `LinkedHashMap` mặc định giữ thứ tự thêm, có thể cấu hình theo thứ tự truy cập. `TreeMap` sắp xếp theo khóa. **Map là một nhánh riêng, không nằm dưới Collection.**

### Các lớp tiện ích không phải collection

| Kiểu | Vai trò |
|---|---|
| `Collections` | Static methods thao tác trên hoặc trả về collections |
| `Arrays` | Static methods xử lý mảng |
| `Comparator<T>` | Interface định nghĩa cách so sánh/sắp xếp |
| `Iterator<E>` | Interface duyệt phần tử |
| `Objects` | Kiểm tra và thao tác với object |
| `Optional<T>` | Biểu diễn khả năng có hoặc không có giá trị khác `null` |

## 3. Bảng tổng hợp cú pháp và chức năng

*Các dòng là ví dụ độc lập; giả sử các biến đã được khai báo đúng kiểu.*

| Cú pháp | Chức năng / lưu ý |
|---|---|
| `import java.util.*;` | Import các kiểu trong `java.util`; không import package con |
| `List<String> xs = new ArrayList<>();` | Tạo danh sách thay đổi được |
| `xs.add("Java"); xs.get(0);` | Thêm và đọc theo chỉ số |
| `xs.set(0, "Python");` | Thay phần tử tại vị trí |
| `xs.size(); xs.isEmpty();` | Lấy số lượng, kiểm tra rỗng |
| `xs.contains("Java");` | Kiểm tra phần tử tồn tại |
| `Set<String> s = new HashSet<>();` | Tạo tập hợp không trùng |
| `s.add("A");` | Trả về `false` nếu phần tử đã tồn tại |
| `Map<String,Integer> m = new HashMap<>();` | Tạo ánh xạ khóa → giá trị |
| `m.put("An", 9); m.get("An");` | Ghi và đọc giá trị theo khóa |
| `m.getOrDefault("Bình", 0);` | Trả mặc định nếu khóa chưa có ánh xạ |
| `m.merge("Java", 1, Integer::sum);` | Cộng dồn số đếm theo khóa |
| `for (var e : m.entrySet()) { ... }` | Duyệt cặp khóa–giá trị |
| `xs.sort(Comparator.naturalOrder());` | Sắp xếp danh sách tăng dần |
| `Comparator.comparingInt(String::length)` | Tạo bộ so sánh theo độ dài |
| `Arrays.sort(a);` | Sắp xếp mảng |
| `Collections.reverse(xs);` | Đảo thứ tự danh sách tại chỗ |
| `Deque<String> q = new ArrayDeque<>();` | Tạo deque |
| `q.offerLast("A"); q.pollFirst();` | Dùng deque như hàng đợi FIFO |
| `q.push("A"); q.pop();` | Dùng deque như stack LIFO; `pop()` lỗi nếu rỗng |
| `Objects.equals(a, b);` | So sánh an toàn khi có `null` |
| `Optional.ofNullable(value).orElse("N/A");` | Cung cấp giá trị dự phòng |
| `new Random().nextInt(10);` | Sinh số nguyên từ `0` đến `9` |
| `xs.getFirst(); xs.getLast();` | Java 21: đọc phần tử đầu/cuối; lỗi nếu rỗng |
| `xs.reversed();` | Java 21: trả view theo thứ tự đảo ngược, không phải bản sao độc lập |

Các tiện ích tra cứu khi cần: `Scanner` đọc dữ liệu; `Properties` chứa cấu hình; `Locale` và `ResourceBundle` hỗ trợ đa ngôn ngữ; `UUID` biểu diễn định danh.

## 4. Ví dụ code minh họa ngắn gọn

### Đếm tần suất, loại trùng và sắp xếp

```java
import java.util.*;

public class Main {
    public static void main(String[] args) {
        List<String> words =
                List.of("java", "python", "java", "sql");

        // Đếm số lần xuất hiện; TreeMap sắp xếp theo khóa
        Map<String, Integer> counts = new TreeMap<>();
        for (String word : words) {
            counts.merge(word, 1, Integer::sum);
        }
        System.out.println(counts);
        // {java=2, python=1, sql=1}

        // Loại trùng, giữ thứ tự xuất hiện
        Set<String> unique = new LinkedHashSet<>(words);
        System.out.println(unique);
        // [java, python, sql]

        // Tạo bản sao thay đổi được rồi sắp xếp
        List<String> sorted = new ArrayList<>(unique);
        sorted.sort(Comparator.naturalOrder());
        System.out.println(sorted);
        // [java, python, sql]
    }
}
```

### Hàng đợi FIFO

```java
Deque<String> jobs = new ArrayDeque<>();
jobs.offerLast("Đọc file");
jobs.offerLast("Xử lý dữ liệu");

String job;
while ((job = jobs.pollFirst()) != null) {
    System.out.println(job);
}
```

`pollFirst()` trả `null` khi rỗng; `ArrayDeque` không chấp nhận phần tử `null`.

### SequencedCollection trong Java 21

```java
List<String> names = new ArrayList<>(List.of("An", "Bình", "Chi"));
System.out.println(names.getFirst()); // An
System.out.println(names.getLast());  // Chi
System.out.println(names.reversed()); // [Chi, Bình, An]
System.out.println(names);            // [An, Bình, Chi]
```

`reversed()` trả view đảo chiều; lệnh này tự nó không đổi thứ tự danh sách gốc. Những thay đổi được hỗ trợ qua view sẽ phản ánh vào danh sách gốc và ngược lại.

## 5. Các lỗi thường gặp và cách tránh

| Lỗi / hiểu nhầm | Cách tránh |
|---|---|
| Gọi `add()`, `remove()` trên `List.of(...)` | Tạo `new ArrayList<>(List.of(...))` nếu cần sửa |
| Cho rằng `Arrays.asList(...)` là danh sách co giãn | Danh sách này có kích thước cố định; bọc bằng `new ArrayList<>(...)` |
| Xóa trực tiếp trong enhanced `for` | Dùng `removeIf(...)` hoặc `Iterator.remove()` đúng cách |
| Cho rằng `HashMap`/`HashSet` giữ thứ tự thêm | Dùng `LinkedHashMap`/`LinkedHashSet` |
| Với `List<Integer>`, gọi `remove(1)` để xóa giá trị `1` | Lệnh đó xóa **chỉ số 1**; dùng `remove(Integer.valueOf(1))` |
| Dùng object làm hash key nhưng thiếu `equals()`/`hashCode()` phù hợp | Triển khai nhất quán; không sửa trạng thái dùng để tính hash khi key đang nằm trong map |
| Gọi `Optional.get()` khi rỗng | Dùng `orElse`, `orElseGet`, `ifPresent` hoặc `orElseThrow` |
| `Scanner.nextLine()` đọc rỗng sau `nextInt()` | Đọc toàn bộ bằng `nextLine()` rồi parse, hoặc xử lý phần cuối dòng còn lại |
| Duyệt `PriorityQueue` và mong kết quả đã sắp xếp | Lấy lần lượt bằng `poll()` để nhận thứ tự ưu tiên |
| Cho rằng `reversed()` tạo bản sao độc lập | Nếu cần bản sao, dùng `new ArrayList<>(xs.reversed())` |

## 6. Những kiến thức bắt buộc phải ghi nhớ

1. **`List` = danh sách; `Set` = duy nhất; `Map` = khóa–giá trị; `Deque` = hai đầu.**
2. Bắt đầu với `ArrayList`, `HashSet`, `HashMap`, `ArrayDeque`; đổi khi yêu cầu về thứ tự hoặc tra cứu đòi hỏi.
3. `HashMap` ghi lại cùng khóa sẽ thay giá trị cũ.
4. `List.of`, `Set.of`, `Map.of` tạo cấu trúc **không cho phép sửa**, không chấp nhận `null`; object bên trong vẫn có thể thay đổi nếu bản thân nó mutable.
5. `Comparator` quyết định thứ tự sắp xếp; với `TreeSet`/`TreeMap`, kết quả so sánh bằng `0` còn quyết định phần tử/khóa tương đương.
6. `ArrayList`, `HashMap`, `HashSet` không tự đồng bộ để dùng chung an toàn giữa nhiều thread.
7. `java.util.stream`, `java.util.concurrent`, `java.util.function` là các package riêng, cần import riêng.
8. Trong sơ đồ: **nét liền + tam giác = kế thừa**, **nét đứt + tam giác = triển khai interface**; tam giác trỏ về kiểu cha/interface.

## 7. 5 câu hỏi tự kiểm tra

1. Khi nào chọn `List`, `Set` và `Map`? Nêu một tình huống cho mỗi loại.
2. `HashSet`, `LinkedHashSet`, `TreeSet` khác nhau thế nào về thứ tự?
3. Vì sao `List.of("A").add("B")` thất bại? Sửa ra sao?
4. Với `List<Integer> xs`, `xs.remove(1)` khác `xs.remove(Integer.valueOf(1))` thế nào?
5. Vì sao một object làm key có thể không được tìm thấy sau khi bạn thay đổi thuộc tính của nó?

## 8. 3 bài tập thực hành củng cố kiến thức

1. **Quản lý tên học viên**  
   Nhập tên bằng `Scanner`, lưu vào `ArrayList`, loại tên trùng bằng `LinkedHashSet`, rồi in danh sách theo alphabet.  
   **Kiểm tra:** danh sách rỗng, tên trùng, tên có khoảng trắng.

2. **Đếm tần suất từ**  
   Nhập một câu, chuẩn hóa chữ thường, đếm từ bằng `Map<String,Integer>` và `merge()`. In kết quả theo thứ tự từ.  
   **Kiểm tra:** với `"java python java"`, nhận `{java=2, python=1}`.

3. **Mô phỏng hàng đợi phục vụ**  
   Dùng `ArrayDeque<String>` để thêm khách, phục vụ khách đến trước và xem khách đầu hàng.  
   **Kiểm tra:** thêm `An`, `Bình` thì phục vụ `An` trước; thao tác khi hàng rỗng phải được xử lý rõ ràng.
