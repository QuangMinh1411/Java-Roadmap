# Bài Giảng Chuyên Sâu: Gói `java.util` (Java SE 21 & JDK 21)

> **Tài liệu nguồn:** [Oracle Java SE 21 & JDK 21 API Documentation — Package `java.util`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/package-summary.html)  
> **Module:** `java.base` | **Phiên bản ra mắt:** JDK 1.0 (Cập nhật lớn tại Java 21 với *Sequenced Collections*)  
> **Đối tượng:** Sinh viên CNTT, Lập trình viên Java Backend / Full-Stack

---

## 1. Mục tiêu học tập và các kiến thức tiên quyết

### 1.1. Mục tiêu học tập (Learning Outcomes)
Sau khi hoàn thành chuyên đề về gói `java.util` trên nền tảng **Java SE 21**, người học có khả năng:

1. **Làm chủ kiến trúc Java Collections Framework (JCF):** Phân tích được hệ thống phân cấp các Interface cốt lõi (`Collection`, `List`, `Set`, `Queue`, `Deque`, `Map`) và đặc biệt là bộ ba giao diện mới của **Java 21** (`SequencedCollection`, `SequencedSet`, `SequencedMap`).
2. **Lựa chọn cấu trúc dữ liệu tối ưu:** Đánh giá và chọn đúng lớp cài đặt (`ArrayList`, `LinkedList`, `ArrayDeque`, `HashSet`, `TreeSet`, `HashMap`, `LinkedHashMap`, `TreeMap`, `PriorityQueue`, `EnumSet`, `EnumMap`) dựa trên độ phức tạp thuật toán Big-O, yêu cầu về thứ tự phần tử và chi phí bộ nhớ.
3. **Khai thác hiệu quả các lớp tiện ích (Utility Classes):** Sử dụng thành thạo `Collections`, `Arrays`, `Objects`, `Optional`, `Base64`, `HexFormat`, `Scanner`, `Formatter`, `Properties`, và `ServiceLoader` để viết mã nguồn sạch, an toàn trước `NullPointerException`.
4. **Nhận diện và loại bỏ API lỗi thời (Legacy APIs):** Phân biệt rõ các lớp kế thừa từ JDK 1.0/1.1 (`Vector`, `Stack`, `Hashtable`, `Enumeration`, `Date`, `Calendar`) để tránh dùng trong dự án mới và biết cách chuyển đổi sang các giải pháp hiện đại (`java.time`, `java.util.concurrent`).
5. **Phòng tránh lỗi vận hành phổ biến:** Xử lý triệt để các ngoại lệ kinh điển như `ConcurrentModificationException`, `UnsupportedOperationException`, `NoSuchElementException`, và lỗi vi phạm hợp đồng `equals()`/`hashCode()`.

### 1.2. Kiến thức tiên quyết (Prerequisites)
Để tiếp thu trọn vẹn nội dung bài giảng, người học cần nắm vững:
* **Lập trình hướng đối tượng (OOP) trong Java:** Kế thừa (`extends`), đa hình, triển khai giao diện (`implements`), lớp trừu tượng (`abstract class`), và phương thức mặc định (`default method` trong interface).
* **Java Generics:** Tham số kiểu (`<E>`, `<K, V>`), ký tự đại diện (`? extends T`, `? super T` — nguyên tắc PECS), và cơ chế xóa kiểu (*Type Erasure*).
* **Hợp đồng của lớp `java.lang.Object`:** Cơ chế hoạt động của `equals(Object)` và `hashCode()`, cùng giao diện `Comparable<T>`.
* **Cấu trúc dữ liệu & Giải thuật cơ bản:** Mảng động (*Dynamic Array*), danh sách liên kết đôi (*Doubly Linked List*), bảng băm (*Hash Table*), cây đỏ-đen (*Red-Black Tree*), và đống nhị phân (*Binary Heap*).

---

## 2. Các khái niệm quan trọng, định nghĩa chính xác

Gói `java.util` nằm trong module gốc **`java.base`** và là một trong những gói nền tảng quan trọng nhất của thư viện chuẩn Java. Theo đặc tả Java SE 21, nội dung của `java.util` được tổ chức thành **6 nhóm chức năng chính**:

### 2.1. Java Collections Framework (JCF) — Hệ thống giao diện cốt lõi
* **`Collection<E>`**: Giao diện gốc (*root interface*) của hệ thống phân cấp tập hợp (trừ `Map`), đại diện cho một nhóm các đối tượng gọi là phần tử (*elements*).
* **`SequencedCollection<E>` *(Mới trong Java 21 — JEP 431)***: Giao diện con của `Collection<E>`, định nghĩa một tập hợp có **thứ tự duyệt xác định** (*well-defined encounter order*), hỗ trợ thao tác trực tiếp ở cả hai đầu (`addFirst`, `addLast`, `getFirst`, `getLast`, `removeFirst`, `removeLast`) và cung cấp góc nhìn đảo ngược (`reversed()`).
* **`List<E>`**: Kế thừa `SequencedCollection<E>`. Là tập hợp có thứ tự chỉ mục (*indexed*), cho phép truy cập ngẫu nhiên theo vị trí (`get(int index)`) và **cho phép phần tử trùng lặp**.
* **`Set<E>`**: Tập hợp **không chứa phần tử trùng lặp** (hai phần tử `e1`, `e2` không được thỏa mãn `Objects.equals(e1, e2)`).
  * `SortedSet<E>`: `Set` duy trì các phần tử theo thứ tự tăng dần tự nhiên (`Comparable`) hoặc theo `Comparator`.
  * `NavigableSet<E>` & `SequencedSet<E>`: Mở rộng khả năng tìm kiếm phần tử lân cận (`lower`, `floor`, `ceiling`, `higher`) và duyệt hai chiều.
* **`Queue<E>` & `Deque<E>`**:
  * `Queue<E>`: Cấu trúc hàng đợi phục vụ lưu trữ phần tử trước khi xử lý, thường theo nguyên tắc **FIFO** (*First-In, First-Out*) hoặc theo độ ưu tiên (`PriorityQueue`).
  * `Deque<E>` (*Double-Ended Queue*): Kế thừa cả `Queue<E>` và `SequencedCollection<E>`, hỗ trợ chèn/xóa phần tử ở cả hai đầu (có thể dùng như cả hàng đợi FIFO lẫn ngăn xếp LIFO).
* **`Map<K, V>`**: Đối tượng ánh xạ khóa (*Key*) tới giá trị (*Value*). **Không kế thừa `Collection<E>`**. Mỗi khóa là duy nhất và ánh xạ tới tối đa một giá trị.
  * `SequencedMap<K, V>` *(Mới trong Java 21)*: `Map` có thứ tự duyệt xác định, hỗ trợ `firstEntry()`, `lastEntry()`, `putFirst()`, `putLast()`, `reversed()`.
  * `SortedMap<K, V>` & `NavigableMap<K, V>`: `Map` duy trì các cặp khóa-giá trị được sắp xếp theo khóa.

### 2.2. Các lớp tiện ích và Container hiện đại
* **`Optional<T>`** *(cùng `OptionalInt`, `OptionalLong`, `OptionalDouble`)*: Lớp bao đóng (*container object*) có thể chứa hoặc không chứa một giá trị khác `null`, giúp biểu diễn tường minh trạng thái "vắng mặt dữ liệu" ở kiểu trả về của phương thức thay vì trả về `null` gây rủi ro `NullPointerException`.
* **`Collections` & `Arrays` & `Objects`**:
  * `Collections`: Lớp chứa toàn bộ phương thức `static` thao tác trên tập hợp (sắp xếp `sort`, tìm kiếm nhị phân `binarySearch`, đảo ngược `reverse`, tạo tập hợp bất biến `unmodifiableList`, đồng bộ hóa `synchronizedMap`).
  * `Arrays`: Các phương thức `static` thao tác trên mảng nguyên thủy và mảng đối tượng (`sort`, `parallelSort`, `binarySearch`, `copyOf`, `asList`, `stream`).
  * `Objects`: Các phương thức kiểm tra điều kiện và an toàn null (`requireNonNull`, `isNull`, `nonNull`, `equals`, `hash`).
* **`Comparator<T>`**: Giao diện hàm (*Functional Interface*) định nghĩa hàm so sánh áp đặt **thứ tự toàn phần** (*total ordering*) lên một tập đối tượng mà không cần sửa đổi mã nguồn của lớp đối tượng đó.
* **`Iterator<E>` & `ListIterator<E>` & `Spliterator<T>`**:
  * `Iterator<E>`: Con trỏ duyệt tuần tự qua tập hợp và cho phép xóa an toàn phần tử hiện tại (`remove()`).
  * `ListIterator<E>`: Mở rộng `Iterator` cho `List`, cho phép duyệt hai chiều (`hasPrevious()`, `previous()`), thêm mới (`add()`) và cập nhật (`set()`) phần tử khi đang duyệt.
  * `Spliterator<T>`: Bộ duyệt có khả năng phân tách (*split*) dữ liệu phục vụ xử lý song song trong `java.util.stream`.

### 2.3. Xử lý dữ liệu nhị phân, văn bản & định dạng
* **`Base64`** (`Base64.Encoder`, `Base64.Decoder`): Cung cấp bộ mã hóa/giải mã theo chuẩn RFC 4648 (Basic, URL-safe, MIME).
* **`HexFormat`**: Chuyển đổi hai chiều giữa mảng `byte[]`/kiểu nguyên thủy và chuỗi thập lục phân (Hex), hỗ trợ tiền tố, hậu tố và ký tự phân tách.
* **`BitSet`**: Mảng vector các bit tự động mở rộng kích thước khi cần, tối ưu bộ nhớ cho các phép toán logic bit (`and`, `or`, `xor`).
* **`Scanner` & `Formatter`**:
  * `Scanner`: Bộ phân tích cú pháp văn bản đơn giản sử dụng biểu thức chính quy (*Regular Expressions*) để đọc kiểu nguyên thủy và chuỗi từ luồng nhập (`InputStream`, `File`, `String`).
  * `Formatter`: Bộ thông dịch chuỗi định dạng kiểu `printf` (nền tảng đứng sau `String.format()`).

### 2.4. Cấu hình hệ thống, Nạp dịch vụ & Quốc tế hóa (i18n)
* **`Properties`**: Lớp con kế thừa `Hashtable<Object, Object>`, lưu trữ tập hợp cặp khóa-giá trị dạng chuỗi bền vững (đọc/ghi từ tệp `.properties` hoặc XML).
* **`ServiceLoader<S>`**: Cơ chế nạp các cài đặt dịch vụ (*Service Provider Interface — SPI*) tại thời điểm chạy (*runtime*), tạo nền tảng cho kiến trúc module lỏng lẻo (*loose coupling*).
* **`Locale`, `ResourceBundle`, `Currency`**: Bộ công cụ quốc tế hóa ứng dụng theo vùng địa lý, ngôn ngữ, định dạng tiền tệ và tệp tài nguyên bản địa hóa.

### 2.5. Các lớp kế thừa cũ (Legacy Classes — Cần lưu ý lịch sử)
* **Tập hợp cũ (JDK 1.0):** `Vector`, `Stack`, `Hashtable`, `Dictionary`, `Enumeration`. Các lớp này đồng bộ hóa (`synchronized`) trên từng phương thức nên hiệu năng thấp và thiết kế lỗi thời.
* **Ngày giờ cũ (JDK 1.0/1.1):** `Date`, `Calendar`, `GregorianCalendar`, `TimeZone`, `SimpleTimeZone`. Các lớp này có tính chất khả biến (*mutable*), không an toàn đa luồng và thiết kế API dễ gây nhầm lẫn (ví dụ: tháng bắt đầu từ `0`).
* **Mẫu thiết kế cũ (Deprecated):** `Observable` và `Observer` đã bị đánh dấu `@Deprecated` từ Java 9.

---

## 3. Giải thích nguyên lý hoạt động từng bước

### 3.1. Cơ chế lưu trữ và tìm kiếm của `HashMap<K, V>`
`HashMap` đạt độ phức tạp trung bình $O(1)$ cho thao tác `put` và `get` thông qua quy trình 5 bước:

1. **Tính mã băm (Hashing):** Khi gọi `map.put(key, value)`, nếu `key == null`, `HashMap` đặt mục nhập vào chỉ mục `0`. Ngược lại, nó gọi `key.hashCode()` và áp dụng hàm xáo trộn bit cao (*perturbation function*): `(h = key.hashCode()) ^ (h >>> 16)` nhằm giảm thiểu xung đột khi kích thước bảng nhỏ.
2. **Xác định chỉ mục thùng chứa (Bucket Index):** Chỉ mục trong mảng `Node<K,V>[] table` có độ dài $N = 2^k$ được tính bằng phép toán bit cực nhanh: `index = (N - 1) & hash`.
3. **Xử lý va chạm (Collision Resolution):**
   * Nếu `table[index]` trống: Tạo mới một `Node` và lưu trực tiếp vào ô này.
   * Nếu `table[index]` đã có phần tử: Duyệt qua danh sách các nút tại thùng đó, kiểm tra đồng thời `node.hash == hash` và `(node.key == key || key.equals(node.key))`. Nếu trùng khóa thì ghi đè `value`; nếu không trùng thì nối nút mới vào cuối chuỗi.
4. **Cây hóa (Treeification — Tối ưu chống tấn công HashDoS):** Khi số lượng phần tử trong cùng một bucket vượt ngưỡng `TREEIFY_THRESHOLD = 8` và tổng dung lượng bảng đạt tối thiểu `MIN_TREEIFY_CAPACITY = 64`, `HashMap` tự động chuyển danh sách liên kết tại bucket đó thành **Cây đỏ-đen (`TreeNode`)**, cải thiện độ phức tạp trường hợp xấu nhất từ $O(n)$ xuống $O(\log n)$.
5. **Tái băm (Rehashing):** Khi tổng số phần tử vượt quá `capacity * loadFactor` (mặc định $16 	imes 0.75 = 12$), mảng `table` được nhân đôi kích thước ($2N$) và phân phối lại các nút.

### 3.2. Cơ chế tự động mở rộng mảng của `ArrayList<E>`
1. **Khởi tạo lười (Lazy Allocation):** Khi khởi tạo `new ArrayList<>()`, mảng nội bộ `Object[] elementData` trỏ tới một mảng rỗng dùng chung (`DEFAULTCAPACITY_EMPTY_ELEMENTDATA`), chưa tốn bộ nhớ cấp phát cho 10 phần tử cho đến khi phần tử đầu tiên được thêm vào.
2. **Tăng trưởng 1.5 lần:** Khi mảng đầy và gọi `add(e)`, phương thức `grow()` tính dung lượng mới: `newCapacity = oldCapacity + (oldCapacity >> 1)` (tăng thêm **50%**).
3. **Sao chép khối bộ nhớ:** Sử dụng `Arrays.copyOf()`, gọi xuống hàm native `System.arraycopy()` để sao chép toàn bộ vùng nhớ liên tiếp sang mảng mới với tốc độ cao. Do đó, chi phí trung bình phân bổ (*amortized time*) của `add(e)` vẫn là $O(1)$.

### 3.3. Cơ chế phát hiện sửa đổi đồng thời `Fail-Fast` của `Iterator`
Hầu hết các tập hợp không đồng bộ trong `java.util` (`ArrayList`, `HashMap`, `HashSet`...) duy trì một biến đếm nội bộ `modCount` (số lần thay đổi cấu trúc tập hợp như thêm/xóa phần tử):
1. Khi gọi `collection.iterator()`, đối tượng `Iterator` sao chép giá trị hiện tại: `expectedModCount = modCount`.
2. Ở mỗi bước gọi `next()` hoặc `remove()`, `Iterator` thực thi hàm kiểm tra `checkForComodification()`.
3. Nếu phát hiện `modCount != expectedModCount` (do một luồng khác sửa đổi tập hợp, hoặc chính luồng hiện tại gọi `list.remove()` thay vì `iterator.remove()`), hệ thống lập tức ném ra ngoại lệ **`ConcurrentModificationException`** để ngăn ngừa lỗi sai lệch dữ liệu âm thầm.

### 3.4. Nguyên lý góc nhìn đảo ngược `reversed()` trong Java 21 `SequencedCollection`
Trước Java 21, muốn duyệt ngược một `ArrayList`, `LinkedHashSet` hay `Deque`, lập trình viên phải viết nhiều cách khác nhau. Với Java 21:
1. Giao diện `SequencedCollection<E>` định nghĩa phương thức `reversed()`.
2. Phương thức này **không sao chép dữ liệu** sang một tập hợp mới (tránh tốn $O(n)$ bộ nhớ), mà trả về một **góc nhìn trực tiếp (*live view*)** ủy quyền ngược lại tập hợp gốc.
3. Mọi thao tác đọc hoặc ghi trên `list.reversed()` đều ánh xạ trực tiếp vào `list` theo chiều ngược lại (ví dụ: `list.reversed().addFirst(x)` tương đương với `list.addLast(x)`).

---

## 4. Thuật toán, kiến trúc, bảng và sơ đồ quan trọng

### 4.1. Sơ đồ phân cấp Java Collections Framework (Cập nhật Java 21)

Sơ đồ dưới đây thể hiện kiến trúc tổng thể của JCF trong `java.util`, bao gồm tầng giao diện tuần tự `Sequenced*` mới của Java 21:

```mermaid
flowchart TD
    Iterable["Iterable&lt;E&gt;"] --> Collection["Collection&lt;E&gt;"]
    Collection --> SequencedCollection["SequencedCollection&lt;E&gt; (Java 21)"]
    Collection --> Set["Set&lt;E&gt;"]
    Collection --> Queue["Queue&lt;E&gt;"]

    SequencedCollection --> List["List&lt;E&gt;"]
    SequencedCollection --> Deque["Deque&lt;E&gt;"]
    SequencedCollection --> SequencedSet["SequencedSet&lt;E&gt; (Java 21)"]

    Set --> SequencedSet
    Set --> SortedSet["SortedSet&lt;E&gt;"]
    SortedSet --> NavigableSet["NavigableSet&lt;E&gt;"]
    SequencedSet --> NavigableSet

    Queue --> Deque
    Queue --> PriorityQueue["PriorityQueue&lt;E&gt; (Heap)"]

    List --> ArrayList["ArrayList&lt;E&gt;"]
    List --> LinkedList["LinkedList&lt;E&gt;"]
    Deque --> LinkedList
    Deque --> ArrayDeque["ArrayDeque&lt;E&gt;"]

    Set --> HashSet["HashSet&lt;E&gt;"]
    SequencedSet --> LinkedHashSet["LinkedHashSet&lt;E&gt;"]
    NavigableSet --> TreeSet["TreeSet&lt;E&gt;"]

    Map["Map&lt;K, V&gt; (Độc lập)"] --> SequencedMap["SequencedMap&lt;K, V&gt; (Java 21)"]
    Map --> SortedMap["SortedMap&lt;K, V&gt;"]
    Map --> HashMap["HashMap&lt;K, V&gt;"]
    SequencedMap --> LinkedHashMap["LinkedHashMap&lt;K, V&gt;"]
    SequencedMap --> NavigableMap["NavigableMap&lt;K, V&gt;"]
    SortedMap --> NavigableMap
    NavigableMap --> TreeMap["TreeMap&lt;K, V&gt;"]

    style SequencedCollection fill:#d9edf7,stroke:#31708f,stroke-width:2px
    style SequencedSet fill:#d9edf7,stroke:#31708f,stroke-width:2px
    style SequencedMap fill:#d9edf7,stroke:#31708f,stroke-width:2px
```

### 4.2. Sơ đồ hệ sinh thái gói `java.util` và các gói liên quan

```mermaid
flowchart LR
    JavaBase["Module: java.base"] --> JavaUtil["Package: java.util"]
    JavaLogging["Module: java.logging"] --> UtilLogging["java.util.logging"]
    JavaPrefs["Module: java.prefs"] --> UtilPrefs["java.util.prefs"]

    JavaUtil -. "Sub-packages (java.base)" .-> UtilStream["java.util.stream (Stream API)"]
    JavaUtil -. "Sub-packages (java.base)" .-> UtilConcurrent["java.util.concurrent (Đa luồng)"]
    JavaUtil -. "Sub-packages (java.base)" .-> UtilFunction["java.util.function (Lambda)"]
    JavaUtil -. "Sub-packages (java.base)" .-> UtilRegex["java.util.regex (Biểu thức chính quy)"]
    JavaUtil -. "Sub-packages (java.base)" .-> UtilRandom["java.util.random (Sinh số ngẫu nhiên)"]
    JavaUtil -. "Sub-packages (java.base)" .-> UtilZipJar["java.util.zip & java.util.jar"]
```

### 4.3. Sơ đồ hoạt động bên trong `HashMap.put(key, value)`

```mermaid
flowchart TD
    Start(["Bắt đầu: put(key, value)"]) --> NullCheck{"key == null?"}
    NullCheck -- "Có" --> Bucket0["Chọn bucket index = 0"]
    NullCheck -- "Không" --> CalcHash["Tính hash = (h = key.hashCode()) ^ (h >>> 16)<br/>index = (n - 1) & hash"]
    Bucket0 --> EmptyCheck{"table[index] trống?"}
    CalcHash --> EmptyCheck

    EmptyCheck -- "Có" --> CreateNode["Tạo Node mới tại table[index]"]
    EmptyCheck -- "Không" --> NodeType{"Nút đầu là TreeNode?"}

    NodeType -- "Có" --> TreeInsert["Chèn/Cập nhật trong Cây Đỏ-Đen O(log n)"]
    NodeType -- "Không" --> ListTraverse["Duyệt danh sách liên kết<br/>Kiểm tra hash & key.equals()"]

    ListTraverse --> KeyFound{"Tìm thấy key trùng?"}
    KeyFound -- "Có" --> Overwrite["Ghi đè value cũ & trả về oldValue"]
    KeyFound -- "Không" --> AppendNode["Nối Node mới vào cuối chuỗi"]

    AppendNode --> TreeifyCheck{"Độ dài chuỗi >= 8<br/>và table.length >= 64?"}
    TreeifyCheck -- "Có" --> Treeify["Chuyển bucket thành Cây Đỏ-Đen (Treeify)"]
    TreeifyCheck -- "Không" --> SizeCheck

    CreateNode --> SizeCheck{"++size > threshold?"}
    TreeInsert --> SizeCheck
    Treeify --> SizeCheck

    SizeCheck -- "Có" --> Resize["Nhân đôi mảng & Rehash O(n)"]
    SizeCheck -- "Không" --> End(["Kết thúc"])
    Resize --> End
```

### 4.4. Bảng tổng hợp độ phức tạp thuật toán & đặc tính các lớp Collection

| Lớp cài đặt | Interface chính | Cấu trúc dữ liệu nền | Truy cập / Tìm kiếm | Thêm / Xóa | Duy trì thứ tự | Cho phép `null` |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **`ArrayList`** | `List`, `RandomAccess` | Mảng động (`Object[]`) | $O(1)$ theo index<br>$O(n)$ theo giá trị | $O(1)$ cuối mảng (amortized)<br>$O(n)$ đầu/giữa | Thứ tự chèn | Có (nhiều phần tử) |
| **`LinkedList`** | `List`, `Deque` | Danh sách liên kết đôi | $O(n)$ | $O(1)$ tại 2 đầu | Thứ tự chèn | Có |
| **`ArrayDeque`** | `Deque` | Mảng vòng (*Circular Array*) | $O(1)$ tại 2 đầu | $O(1)$ tại 2 đầu (amortized) | Thứ tự chèn | **Không** (`NPE`) |
| **`PriorityQueue`** | `Queue` | Đống nhị phân (*Binary Heap*) | $O(1)$ cho `peek()` | $O(\log n)$ | Thứ tự ưu tiên (`Comparator`) | **Không** (`NPE`) |
| **`HashSet`** | `Set` | Bảng băm (bọc `HashMap`) | $O(1)$ trung bình | $O(1)$ trung bình | Không đảm bảo | Có (tối đa 1) |
| **`LinkedHashSet`** | `SequencedSet` | Bảng băm + Liên kết đôi | $O(1)$ trung bình | $O(1)$ trung bình | Thứ tự chèn | Có (tối đa 1) |
| **`TreeSet`** | `NavigableSet` | Cây đỏ-đen (*Red-Black Tree*) | $O(\log n)$ | $O(\log n)$ | Thứ tự sắp xếp | **Không** (`NPE`) |
| **`EnumSet`** | `Set` | Vector bit (`long` / `long[]`) | $O(1)$ (cực nhanh) | $O(1)$ (cực nhanh) | Thứ tự khai báo `Enum` | **Không** (`NPE`) |

### 4.5. Bảng tổng hợp các lớp cài đặt `Map<K, V>` trong `java.util`

| Lớp cài đặt | Interface chính | Cấu trúc dữ liệu nền | Độ phức tạp `get`/`put` | Thứ tự khóa (`Key`) | Ghi chú kỹ thuật |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **`HashMap`** | `Map` | Mảng Bucket + LinkedList / Red-Black Tree | $O(1)$ trung bình<br>$O(\log n)$ xấu nhất | Không thứ tự | Cho phép 1 key `null` và nhiều value `null`. |
| **`LinkedHashMap`** | `SequencedMap` | `HashMap` + Danh sách liên kết đôi | $O(1)$ trung bình | Thứ tự chèn hoặc thứ tự truy cập (*access-order*) | Lý tưởng để xây dựng bộ nhớ đệm **LRU Cache**. |
| **`TreeMap`** | `NavigableMap` | Cây đỏ-đen (*Red-Black Tree*) | $O(\log n)$ | Sắp xếp tăng dần theo `Comparable`/`Comparator` | Không cho phép key `null`. Hỗ trợ truy vấn khoảng (`subMap`). |
| **`EnumMap`** | `Map` | Mảng kích thước cố định theo `Enum.ordinal()` | $O(1)$ | Thứ tự khai báo hằng số `Enum` | Nhanh và tiết kiệm bộ nhớ nhất khi khóa là `Enum`. |
| **`IdentityHashMap`** | `Map` | Bảng băm thăm dò tuyến tính (*Linear Probing*) | $O(1)$ | Không thứ tự | So sánh khóa bằng tham chiếu `k1 == k2` thay vì `equals()`. |
| **`WeakHashMap`** | `Map` | Bảng băm với `WeakReference` cho khóa | $O(1)$ | Không thứ tự | Tự động giải phóng mục nhập khi khóa bị Garbage Collector thu hồi. |

---

## 5. Ví dụ code có giải thích từng phần và kết quả mong đợi

### Ví dụ 1: Khai thác `SequencedCollection` và `SequencedMap` trong Java 21

```java
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.SequencedCollection;
import java.util.SequencedMap;

public class Java21SequencedDemo {
    public static void main(String[] args) {
        // 1. Sử dụng SequencedCollection với ArrayList
        SequencedCollection<String> steps = new ArrayList<>(List.of("Phân tích", "Thiết kế", "Lập trình"));
        steps.addFirst("Khởi tạo dự án"); // Thêm trực tiếp vào đầu danh sách
        steps.addLast("Kiểm thử & Triển khai"); // Thêm trực tiếp vào cuối danh sách

        System.out.println("Bước đầu tiên: " + steps.getFirst());
        System.out.println("Bước cuối cùng: " + steps.getLast());

        // 2. Tạo góc nhìn đảo ngược (Live View - không tốn bộ nhớ sao chép)
        SequencedCollection<String> reversedSteps = steps.reversed();
        System.out.println("Thứ tự ngược: " + reversedSteps);

        // 3. Sử dụng SequencedMap với LinkedHashMap
        SequencedMap<Integer, String> statusCodes = new LinkedHashMap<>();
        statusCodes.put(200, "OK");
        statusCodes.put(404, "Not Found");
        statusCodes.putFirst(100, "Continue"); // Chèn vào đầu Map

        System.out.println("Entry đầu tiên trong Map: " + statusCodes.firstEntry());
        System.out.println("Map đảo ngược: " + statusCodes.reversed());
    }
}
```

* **Giải thích từng phần:**
  * `steps.addFirst(...)` và `steps.getFirst()`: Thống nhất cú pháp thao tác hai đầu cho mọi tập hợp có thứ tự, loại bỏ cách viết rườm rà `list.get(list.size() - 1)` trước đây.
  * `steps.reversed()`: Trả về một *view* ánh xạ ngược. Nếu thêm/xóa trên `reversedSteps`, `steps` cũng tự động cập nhật.
  * `statusCodes.putFirst(100, "Continue")`: Tính năng mới của `SequencedMap` cho phép chèn trực tiếp một cặp khóa-giá trị lên đầu `LinkedHashMap` mà không cần tạo lại Map mới.
* **Kết quả mong đợi:**
  ```text
  Bước đầu tiên: Khởi tạo dự án
  Bước cuối cùng: Kiểm thử & Triển khai
  Thứ tự ngược: [Kiểm thử & Triển khai, Lập trình, Thiết kế, Phân tích, Khởi tạo dự án]
  Entry đầu tiên trong Map: 100=Continue
  Map đảo ngược: {404=Not Found, 200=OK, 100=Continue}
  ```

---

### Ví dụ 2: Kết hợp `HashMap`, `Comparator` và `Collections` để thống kê và xếp hạng

```java
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WordFrequencyAnalyzer {
    public static void main(String[] args) {
        List<String> logs = List.of("ERROR", "INFO", "WARN", "ERROR", "INFO", "ERROR", "DEBUG");

        // 1. Đếm tần suất bằng Map.merge()
        Map<String, Integer> frequencyMap = new HashMap<>();
        for (String level : logs) {
            frequencyMap.merge(level, 1, Integer::sum);
        }

        // 2. Chuyển sang List<Map.Entry> để sắp xếp theo tần suất giảm dần, sau đó theo tên tăng dần
        List<Map.Entry<String, Integer>> sortedEntries = new ArrayList<>(frequencyMap.entrySet());
        sortedEntries.sort(
            Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder())
                     .thenComparing(Map.Entry.comparingByKey())
        );

        // 3. In kết quả xếp hạng
        for (Map.Entry<String, Integer> entry : sortedEntries) {
            System.out.printf("%-6s : %d lần%n", entry.getKey(), entry.getValue());
        }
    }
}
```

* **Giải thích từng phần:**
  * `frequencyMap.merge(level, 1, Integer::sum)`: Phương thức hiện đại của `Map` giúp rút gọn thao tác kiểm tra tồn tại và cộng dồn giá trị chỉ trong 1 dòng lệnh an toàn.
  * `Comparator.reverseOrder()` kết hợp `.thenComparing(...)`: Xây dựng bộ so sánh đa tiêu chí rõ ràng, tránh phải viết biểu thức điều kiện `if-else` thủ công.
* **Kết quả mong đợi:**
  ```text
  ERROR  : 3 lần
  INFO   : 2 lần
  DEBUG  : 1 lần
  WARN   : 1 lần
  ```

---

### Ví dụ 3: Xử lý an toàn Null và mã hóa dữ liệu với `Optional`, `Base64` và `HexFormat`

```java
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Objects;
import java.util.Optional;

public class UtilityPipelineDemo {
    static Optional<String> findApiToken(String envValue) {
        return Optional.ofNullable(envValue)
                       .map(String::trim)
                       .filter(s -> !s.isEmpty());
    }

    public static void main(String[] args) {
        String rawInput = "  Java21-Secret-Key  ";
        String token = findApiToken(rawInput)
                .orElseThrow(() -> new IllegalStateException("Thiếu API Token!"));

        byte[] tokenBytes = Objects.requireNonNull(token).getBytes(StandardCharsets.UTF_8);

        // Mã hóa Base64 URL-safe
        String base64Encoded = Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);

        // Định dạng Hex có dấu hai chấm phân cách
        String hexFormatted = HexFormat.ofDelimiter(":").withUpperCase().formatHex(tokenBytes);

        System.out.println("Token sạch  : " + token);
        System.out.println("Base64 URL  : " + base64Encoded);
        System.out.println("Hex Format  : " + hexFormatted);
    }
}
```

* **Giải thích từng phần:**
  * `Optional.ofNullable(...).map(...).filter(...)`: Tạo chuỗi biến đổi hàm (*monadic pipeline*) an toàn trước giá trị `null` và chuỗi rỗng.
  * `Base64.getUrlEncoder().withoutPadding()`: Mã hóa dữ liệu nhị phân thành chuỗi an toàn khi truyền qua URL/HTTP Header.
  * `HexFormat.ofDelimiter(":").withUpperCase()`: Tiện ích chuẩn hóa từ Java 17+, thay thế hoàn toàn các vòng lặp `StringBuilder` + `String.format("%02X", b)` thủ công.
* **Kết quả mong đợi:**
  ```text
  Token sạch  : Java21-Secret-Key
  Base64 URL  : SmF2YTIxLVNlY3JldC1LZXk
  Hex Format  : 4A:61:76:61:32:31:2D:53:65:63:72:65:74:2D:4B:65:79
  ```

---

## 6. Các lỗi phổ biến và cách tránh

### Lỗi 1: Xóa phần tử trong vòng lặp `for-each` gây `ConcurrentModificationException`
* **Nguyên nhân:** Vòng lặp `for (String s : list)` ngầm sử dụng `Iterator`. Nếu gọi trực tiếp `list.remove(s)` bên trong vòng lặp, `modCount` của `list` tăng lên nhưng `expectedModCount` của `Iterator` không đổi.
* **Cách tránh:**
  * Dùng `list.removeIf(s -> s.startsWith("TEMP"))` (ngắn gọn và tối ưu nhất cho `ArrayList` với độ phức tạp $O(n)$).
  * Hoặc sử dụng tường minh `Iterator<String> it = list.iterator()` và gọi `it.remove()`.

### Lỗi 2: Sử dụng đối tượng khả biến (Mutable) làm Key trong `HashMap` / `HashSet`
* **Nguyên nhân:** Khi một đối tượng được đưa vào `HashMap`, vị trí bucket được tính từ `hashCode()` tại thời điểm `put()`. Nếu sau đó thuộc tính của đối tượng bị thay đổi làm thay đổi `hashCode()`, `map.get(key)` sẽ tìm sai bucket và trả về `null` (gây rò rỉ bộ nhớ *memory leak*).
* **Cách tránh:** Luôn dùng các lớp bất biến (**Immutable**) như `String`, `Integer`, `UUID`, hoặc Java `record` làm khóa cho `HashMap` và `HashSet`. Đồng thời luôn ghi đè đồng bộ cả `equals()` và `hashCode()`.

### Lỗi 3: Nhầm lẫn giữa `Arrays.asList()` và `List.of()` khi thêm/xóa phần tử
* **Nguyên nhân:**
  * `Arrays.asList(arr)` trả về danh sách có **kích thước cố định** bọc trực tiếp mảng gốc (cho phép `set()`, nhưng gọi `add()`/`remove()` sẽ ném `UnsupportedOperationException`).
  * `List.of(...)` trả về danh sách **bất biến hoàn toàn** (*unmodifiable*) và **không cho phép phần tử `null`** (truyền `null` sẽ ném `NullPointerException`).
* **Cách tránh:** Khi cần một danh sách có thể thêm/xóa tự do, hãy bọc lại bằng constructor sao chép: `new ArrayList<>(List.of(...))`.

### Lỗi 4: Trôi lệnh nhập liệu khi dùng `Scanner.nextInt()` trước `Scanner.nextLine()`
* **Nguyên nhân:** `nextInt()` chỉ đọc các ký tự chữ số và để lại ký tự xuống dòng `
` trong bộ đệm. Lệnh `nextLine()` kế tiếp sẽ đọc ngay ký tự `
` còn sót lại và trả về chuỗi rỗng `""`.
* **Cách tránh:** Đọc toàn bộ dòng bằng `scanner.nextLine()` và ép kiểu tường minh qua `Integer.parseInt(line.trim())`.

### Lỗi 5: Gọi trực tiếp `optional.get()` hoặc lạm dụng `Optional` làm thuộc tính lớp
* **Nguyên nhân:** Gọi `optional.get()` khi giá trị rỗng sẽ ném `NoSuchElementException` — không khác gì `NullPointerException`. Ngoài ra, `Optional` không triển khai `Serializable`, nên dùng làm trường dữ liệu (*field*) của Entity/DTO sẽ gây lỗi tuần tự hóa.
* **Cách tránh:** Chỉ dùng `Optional` làm **kiểu trả về của phương thức**. Luôn ưu tiên `orElse()`, `orElseGet()`, `orElseThrow()`, hoặc `ifPresent()`.

---

## 7. So sánh các công nghệ hoặc phương pháp liên quan

### 7.1. So sánh bộ ba `List` & `Deque` phổ biến: `ArrayList` vs `LinkedList` vs `ArrayDeque`

| Tiêu chí | `ArrayList` | `LinkedList` | `ArrayDeque` |
| :--- | :--- | :--- | :--- |
| **Cấu trúc nội bộ** | Mảng động liên tiếp | Danh sách liên kết đôi (các node rời rạc) | Mảng vòng (*Circular Buffer*) |
| **Chi phí bộ nhớ** | Thấp (chỉ lưu tham chiếu trong mảng) | **Cao** (mỗi node tốn thêm 24–32 bytes cho con trỏ `prev`/`next` và header đối tượng) | Thấp |
| **CPU Cache Locality** | **Rất tốt** (vùng nhớ liền kề) | Kém (các node nằm rải rác trên Heap) | **Rất tốt** |
| **Trường hợp nên dùng** | Mặc định cho hầu hết bài toán danh sách, duyệt và truy cập theo chỉ mục. | Hiếm khi tối ưu trên phần cứng hiện đại; chỉ cân nhắc khi cần xóa/chèn qua `ListIterator` đang đứng sẵn tại vị trí. | Lựa chọn **số 1** để cài đặt Ngăn xếp (**Stack**) và Hàng đợi (**Queue**). |

### 7.2. So sánh các giải pháp `Map`: `HashMap` vs `LinkedHashMap` vs `TreeMap` vs `ConcurrentHashMap`

| Tiêu chí | `HashMap` | `LinkedHashMap` | `TreeMap` | `ConcurrentHashMap` (`java.util.concurrent`) |
| :--- | :--- | :--- | :--- | :--- |
| **Hiệu năng** | Nhanh nhất $O(1)$ | Gần bằng `HashMap` $O(1)$ | Chậm hơn $O(\log n)$ | Nhanh $O(1)$, tối ưu cho đa luồng |
| **Thứ tự duyệt** | Ngẫu nhiên | Giữ nguyên thứ tự chèn / truy cập | Sắp xếp theo khóa | Không thứ tự |
| **An toàn đa luồng** | Không | Không | Không | **Có** (khóa phân đoạn / CAS) |
| **Bài toán điển hình** | Tra cứu nhanh tổng quát | Trả về JSON giữ thứ tự trường; làm LRU Cache | Truy vấn theo khoảng (*range queries*), tìm khóa gần nhất | Bộ nhớ đệm dùng chung cho nhiều luồng |

### 7.3. So sánh API kế thừa trong `java.util` với các giải pháp thay thế hiện đại

| Thành phần cũ trong `java.util` | Giải pháp hiện đại thay thế | Lý do chuyển đổi bắt buộc trong Java 21 |
| :--- | :--- | :--- |
| `java.util.Date` & `Calendar` | Gói **`java.time`** (`LocalDate`, `LocalDateTime`, `Instant`, `ZonedDateTime`) | `java.time` bất biến (*immutable*), an toàn đa luồng, hỗ trợ múi giờ chuẩn ISO-8601 và API trực quan. |
| `java.util.Vector` | `ArrayList` hoặc `CopyOnWriteArrayList` | `Vector` khóa toàn bộ đối tượng ở mọi thao tác đọc/ghi gây nghẽn cổ chai hiệu năng. |
| `java.util.Stack` | **`ArrayDeque`** (qua giao diện `Deque`) | `Stack` kế thừa sai thiết kế từ `Vector` (cho phép chèn/xóa ở giữa ngăn xếp, phá vỡ nguyên tắc LIFO). |
| `java.util.Hashtable` | `HashMap` hoặc **`ConcurrentHashMap`** | `ConcurrentHashMap` cho phép nhiều luồng đọc đồng thời không cần khóa và ghi song song trên các bucket khác nhau. |
| `java.util.StringTokenizer` | `String.split()` hoặc `java.util.regex.Pattern` | `StringTokenizer` được giữ lại chỉ vì tương thích ngược; `Pattern` và `String.split()` hỗ trợ biểu thức chính quy đầy đủ. |
| Vòng lặp `Iterator` phức tạp | **`java.util.stream.Stream`** (`collection.stream()`) | Cho phép xử lý dữ liệu theo phong cách hàm khai báo (*declarative pipeline*: `filter`, `map`, `collect`) và dễ dàng song song hóa (`parallelStream()`). |
