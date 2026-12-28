# Chương 7: Collections and Generics (Tập hợp và Lập trình tổng quát)

> **Tài liệu nguồn:** *Learning Java, 6th Edition* — Marc Loy, Patrick Niemeyer & Daniel Leuck (O'Reilly), Chương 7, trang 211–236; Đáp án bài tập tại Phụ lục B (trang 481–482); Bảng thuật ngữ (Glossary, trang 495–508).
>
> **Lưu ý về tính toàn vẹn của bản số hóa nguồn:** Trong dữ liệu sách được cung cấp, một số trang giữa của Chương 7 bị khuyết (ví dụ: phần chi tiết các lớp con cụ thể của `Collection`/`Map`, nội dung trang 213–215, 221, 223–233 về `Erasure`, `Raw Types`, `Parameterized Type Relationships`, `Casts`, `Converting Between Collections and Arrays`, `Iterator`, `sort()` và một phần `Application: Trees on the Field`). Ngoài ra, hình ảnh **Figure 7-1** (*Rendering all the trees in our List*, trang 234) không hiển thị ảnh gốc trong văn bản trích xuất. Để đảm bảo tính trung thực học thuật, mọi ý chính trích từ sách đều ghi rõ số trang/mục; các phần phải bổ sung từ chuẩn Java để hoàn thiện bài giảng sẽ được đánh dấu rõ ràng bằng nhãn **[Kiến thức bổ sung]**.

---

## 1. Mục tiêu học tập và các kiến thức tiên quyết

### 1.1. Mục tiêu học tập (Learning Objectives)
Sau khi hoàn thành chương này, sinh viên có thể:
1. Giải thích được hạn chế của mảng tĩnh (*static arrays*) và lý do Java cung cấp khung làm việc tập hợp (*collections framework*) trong gói `java.util` (tr. 211–212).
2. Phân biệt hai nhánh phân cấp chính trong `java.util`: `Collection` (lưu trữ các phần tử) và `Map` (lưu trữ các cặp khóa/giá trị — *key/value pairs*) (tr. 212).
3. Hiểu bản chất của lập trình tổng quát (*generics*) hay kiểu tham số hóa (*parameterized types*), giúp trừu tượng hóa thuật toán và đảm bảo an toàn kiểu tại thời điểm biên dịch (*compile-time type safety*) (Ch. 4 tr. 93, Ch. 7 tr. 217–220).
4. Sử dụng thành thạo `ArrayList`, `Map`, `Set`, vòng lặp `for` nâng cao (*enhanced for loop*), `Iterator`, và biết cách sắp xếp dữ liệu bằng `Collections.sort()` / giao diện `Comparable` (tr. 218, 231–236, 481–482).
5. Áp dụng `List<T>` để quản lý và hiển thị tập hợp đối tượng động trong ứng dụng thực tế (ví dụ: vẽ nhiều cây `Tree` và hàng rào `Hedge` trên sân `Field` trong game *Apple Toss*) (tr. 233–234, 482).

### 1.2. Kiến thức tiên quyết (Prerequisites)
* **Mảng (*Arrays*)** và giới hạn kích thước cố định (Chương 4, mục *Arrays*, tr. 120).
* **Vòng lặp `for` nâng cao (*Enhanced for loop*)** áp dụng cho mảng và các đối tượng cài đặt `java.lang.Iterable` (Chương 4, tr. 114).
* **Lập trình hướng đối tượng cơ bản**: Lớp (*Class*), Đối tượng (*Object*), Giao diện (*Interface*), Kế thừa (*Inheritance*) và Đa hình (*Polymorphism*) (Chương 5, tr. 135–176).
* **Lớp bao (*Wrapper classes*)** cho các kiểu dữ liệu nguyên thủy (*primitive types*) (Chương 4 tr. 94, Chương 5 tr. 152) — cần thiết khi lưu số nguyên/số thực vào *collection* vì *collections* chỉ lưu đối tượng (*reference types*).
* **Công cụ `jshell`** để thử nghiệm nhanh mã nguồn (Chương 3, mục *Trying Java*, tr. 73).

---

## 2. Các khái niệm quan trọng và định nghĩa chính xác

| Khái niệm | Định nghĩa từ giáo trình & Vị trí |
| :--- | :--- |
| **Collections (Tập hợp)** | Là các cấu trúc dữ liệu nền tảng dùng để tham chiếu đến một nhóm các đối tượng (*group of objects*) (Ch. 7, tr. 211). |
| **Collections Framework** | Cách tiếp cận toàn diện của Java nhằm chuẩn hóa cách làm việc với nhiều loại tập hợp khác nhau, đặt xung quanh các giao diện trong gói `java.util` (Ch. 7, tr. 211–212). |
| **`Collection` Interface** | "Người mẹ của mọi tập hợp" (*the mother of all collections*); đóng vai trò vật chứa các đối tượng khác (gọi là phần tử — *elements*). Bản thân nó không quy định có cho phép trùng lặp hay có thứ tự hay không; các chi tiết đó dành cho giao diện con hoặc lớp cài đặt (Ch. 7, tr. 212). |
| **`Map` Interface** | Một hệ thống phân cấp tách biệt với `Collection`, đại diện cho một nhóm các cặp khóa/giá trị (*key/value pairs*), trong đó khóa (*key*) được dùng để truy xuất giá trị (*value*) một cách hiệu quả (Ch. 7, tr. 212). |
| **Generics (Lập trình tổng quát)** | Cú pháp và cơ chế cài đặt kiểu tham số hóa (*parameterized types*) được thêm vào từ Java 5.0. Cho phép tạo lớp và phương thức hoạt động giống nhau trên nhiều kiểu đối tượng khác nhau bằng cách biến kiểu đối tượng thành tham số tường minh (Ch. 7, tr. 217; *Glossary*, tr. 500). |
| **Parameterized Type (Kiểu tham số hóa)** | Một lớp sử dụng cú pháp generics của Java, phụ thuộc vào một hoặc nhiều kiểu do người dùng chỉ định để chuyên biệt hóa hành vi của lớp (*Glossary*, tr. 504; Ch. 7, tr. 217, 222). |
| **Type Parameter / Type Variable** | Tham số kiểu (ví dụ `E` trong `List<E>`) được truyền vào khi sử dụng lớp generic. Giáo trình lưu ý Java Language Specification thường gọi là *parameter*, dù ngoài thực tế cũng có người gọi là *type variable* (Ch. 7, tr. 220, chú thích 1). |
| **Raw Type (Kiểu thô)** | Cách dùng một lớp generic theo kiểu không truyền tham số kiểu (ví dụ: `ArrayList things = new ArrayList();`). Trình biên dịch sẽ cảnh báo *unchecked call* khi thêm phần tử vào kiểu thô (Ch. 7, tr. 218, 220 chú thích 2, 225). |
| **Type Erasure (Xóa kiểu)** | **[Kiến thức bổ sung - dựa trên tiêu đề mục *Erasure*, tr. 224]** Cơ chế trình biên dịch Java xóa bỏ thông tin tham số kiểu generic sau khi kiểm tra an toàn kiểu lúc biên dịch, thay thế bằng `Object` (hoặc kiểu giới hạn) trong bytecode để tương thích ngược với các phiên bản Java cũ. |
| **Templates (Bản mẫu)** | Thuật ngữ dùng trong một số ngôn ngữ khác (như C++). Giáo trình phân biệt rằng *templates* giống các lớp trung gian chờ tham số kiểu, còn Java generics đi theo hướng khác với cả ưu và nhược điểm riêng (Ch. 7, tr. 217). |

---

## 3. Giải thích nguyên lý hoạt động từng bước

### 3.1. Cơ chế thay thế biến kiểu của Generics (tr. 217–222)
Khi lập trình viên khai báo một biến với kiểu tham số hóa, ví dụ `List<String> listOfStrings`:
1. **Khai báo kiểu tham số**: Người dùng truyền `String` làm tham số kiểu (*type argument*) vào lớp generic `List<E>`.
2. **Thay thế logic ở mức biên dịch**: Theo giáo trình (tr. 222), những gì ta nhận được về mặt hiệu quả là một `List` trong đó kiểu `String` đã được thay thế cho biến kiểu `E` xuyên suốt phần thân lớp (kiểu tham số phương thức, kiểu trả về, hoặc biểu thức `new`).
3. **Kiểm tra an toàn kiểu (*Compile-time type safety*)**: Trình biên dịch chặn ngay mọi nỗ lực thêm đối tượng không phải `String` vào danh sách (Ch. 4, tr. 93).
4. **Hành động với `Raw Type`**: Nếu lập trình viên bỏ qua `<...>` (như trong ví dụ `ArrayList things = new ArrayList();` ở tr. 218), hệ thống vẫn cho phép thêm cả `String` lẫn `JLabel` nhưng phát ra cảnh báo: `unchecked call to add(E) as a member of the raw type java.util.ArrayList`.

### 3.2. Nguyên lý duyệt và hiển thị tập hợp đối tượng (tr. 233–234)
1. Khởi tạo cấu trúc lưu trữ động (ví dụ `List<Tree> trees` hoặc `List<Hedge> hedges = new ArrayList<>()` — tr. 234, 482).
2. Khi cần vẽ toàn bộ các phần tử trong phương thức `paintComponent(Graphics g)` của lớp `Field`, không cần viết hàm riêng để lấy từng chỉ số.
3. Dùng vòng lặp `for` nâng cao (`for (Tree t : trees)`) để duyệt qua từng phần tử theo giao diện `Iterable` và gọi `t.draw(g)`.

---

## 4. Thuật toán, kiến trúc, bảng và sơ đồ quan trọng

### 4.1. Sơ đồ phân cấp hai nhánh của Java Collections Framework (tr. 211–216, 481–482)
Dựa trên mô tả của giáo trình (tr. 212) và các lớp/giao diện được nhắc đến trong Chương 7 và Phụ lục B:

```mermaid
flowchart TD
    subgraph H1 ["Nhánh 1: Collection Hierarchy (Lưu phần tử đơn lẻ)"]
        Iterable["java.lang.Iterable<T>"] --> Collection["Collection<E>"]
        Collection --> List["List<E><br/>(Có thứ tự, truy cập theo chỉ số)"]
        Collection --> Set["Set<E><br/>(Không trùng lặp)"]
        Collection --> Queue["Queue<E><br/>(Hàng đợi - Ch.9 tr.305)"]
        
        List --> ArrayList["ArrayList<E>"]
        List --> LinkedList["LinkedList<E> (Ch.9 tr.293)"]
        Set --> SortedSet["SortedSet<E> (Phụ lục B tr.482)"]
        
        Vector["Vector (Lớp cũ - Legacy, đã tích hợp lại)"] -.-> Collection
    end

    subgraph H2 ["Nhánh 2: Map Hierarchy (Lưu cặp Key/Value)"]
        Map["Map<K, V>"] --> HashMap["HashMap<K, V><br/>(Cho phép khóa/giá trị null - tr.216)"]
        Map --> TreeMap["TreeMap<K, V><br/>(Giữ khóa được sắp xếp - Phụ lục B tr.482)"]
        Hashtable["Hashtable (Lớp cũ - Legacy, đã tích hợp lại)"] -.-> Map
    end
```

### 4.2. Sơ đồ luồng hoạt động của Generics: Biên dịch vs. Thực thi
*(Ghi chú: Minh họa dựa trên mục `Enter Generics` tr. 219 và các tiêu đề `Erasure`, `Raw Types` tr. 224–225 cùng **[Kiến thức bổ sung]** về quy trình dịch bytecode của Java)*:

```mermaid
flowchart LR
    A["Mã nguồn Java<br/>List&lt;String&gt; list = new ArrayList&lt;&gt;();"] --> B["Trình biên dịch (javac)<br/>Kiểm tra an toàn kiểu (Type Safety)"]
    B -- "Sai kiểu dữ liệu" --> C["Báo lỗi biên dịch<br/>(Compile-time Error)"]
    B -- "Hợp lệ" --> D["Xóa kiểu (Type Erasure)<br/>& Chèn ép kiểu tự động (Cast)"]
    D --> E["Bytecode (.class)<br/>Chỉ còn kiểu gốc / Object"]
    E --> F["JVM Thực thi<br/>An toàn tại runtime"]
```

### 4.3. Bảng so sánh Array tĩnh và Collections Framework (tr. 211–212)

| Tiêu chí | Mảng tĩnh (*Arrays*) | Collections Framework (`java.util`) |
| :--- | :--- | :--- |
| **Kích thước** | Cố định (*fixed length*), bất tiện khi dữ liệu tăng/giảm (tr. 211). | Động (*dynamic*), tự co giãn theo vòng đời ứng dụng (tr. 211). |
| **Biểu diễn quan hệ** | Kém trong việc biểu diễn quan hệ trừu tượng giữa các đối tượng (tr. 211). | Hỗ trợ tốt các mô hình trừu tượng (`List`, `Set`, `Map`, `Queue`) (tr. 212). |
| **Kiểu phần tử** | Lưu được cả kiểu nguyên thủy (`int[]`) và đối tượng (`String[]`) (Ch. 4, tr. 94). | Chỉ lưu đối tượng (*objects*); kiểu nguyên thủy cần lớp bao (*wrapper*) (**[Kiến thức bổ sung]**). |

---

## 5. Ví dụ code có giải thích từng phần và kết quả mong đợi

### Ví dụ 1: Vấn đề khi dùng `Raw Type` trong `jshell` (Trích từ giáo trình, tr. 218)

```java
jshell> import java.util.ArrayList;
jshell> import javax.swing.JLabel;
jshell> ArrayList things = new ArrayList();
things ==> []
jshell> things.add("Hi there");
Warning:
| unchecked call to add(E) as a member of the raw type java.util.ArrayList
| things.add("Hi there");
$3 ==> true
jshell> things.add(new JLabel("Hi there"));
Warning:
| unchecked call to add(E) as a member of the raw type java.util.ArrayList
| things.add(new JLabel("Hi there"));
$5 ==> true
```

* **Giải thích từng phần:**
  * `ArrayList things = new ArrayList();`: Khởi tạo một `ArrayList` dạng kiểu thô (*raw type*) không có tham số kiểu `<...>`.
  * `things.add("Hi there");` và `things.add(new JLabel("Hi there"));`: Vì không giới hạn kiểu, danh sách chấp nhận cả hai đối tượng không liên quan (`String` và `JLabel`).
  * Trình biên dịch `jshell` phát cảnh báo `unchecked call to add(E)` vì không thể đảm bảo an toàn kiểu.
* **Kết quả mong đợi:** Cả hai lệnh `add()` đều trả về `true`, nhưng kèm theo cảnh báo từ trình biên dịch. Khi lấy phần tử ra sau này, lập trình viên rất dễ gặp lỗi ép kiểu sai ở thời điểm chạy (*runtime*).

---

### Ví dụ 2: Sử dụng `List` kết hợp `Enhanced for loop` trong lớp `Field.java` (Trích từ giáo trình, tr. 234)

```java
// File: Field.java
protected void paintComponent(Graphics g) {
    g.setColor(fieldColor);
    g.fillRect(0, 0, getWidth(), getHeight());
    for (Tree t : trees) {
        t.draw(g);
    }
    physicist.draw(g);
    apple.draw(g);
}
```

* **Giải thích từng phần:**
  * `protected void paintComponent(Graphics g)`: Phương thức vẽ lại giao diện của thành phần đồ họa Swing (kế thừa từ `JComponent`, xem Ch. 2 tr. 52).
  * `for (Tree t : trees)`: Vòng lặp `for` nâng cao duyệt lần lượt qua từng đối tượng `Tree` nằm trong danh sách `trees`.
  * `t.draw(g);`: Gọi phương thức vẽ cho từng cái cây hiện có trên sân.
* **Kết quả mong đợi:** Tất cả các cây trong danh sách `trees` đều được vẽ lên nền xanh `fieldColor` của sân chơi cùng với nhà vật lý (`physicist`) và quả táo (`apple`) (minh họa tại *Figure 7-1*, tr. 234 — lưu ý: hình ảnh gốc không đọc được trong bản trích xuất).

---

### Ví dụ 3: Mở rộng quản lý nhiều hàng rào `Hedge` bằng `ArrayList` và Generics (Trích từ Phụ lục B, tr. 482)

```java
// File: ch07/exercises/Field.java
List<Hedge> hedges = new ArrayList<>();
// ...
protected void paintComponent(Graphics g) {
    // ...
    for (Hedge h : hedges) {
        h.draw(g);
    }
    // ...
}
```

* **Giải thích từng phần:**
  * `List<Hedge> hedges = new ArrayList<>();`: Khai báo kiểu giao diện `List<Hedge>` bên trái và khởi tạo lớp cụ thể `ArrayList<>()` bên phải bằng toán tử kim cương (`<>`), đảm bảo danh sách chỉ chứa các đối tượng `Hedge`.
  * `for (Hedge h : hedges)`: Duyệt và gọi vẽ từng hàng rào an toàn mà không cần ép kiểu (*cast*).

---

## 6. Các lỗi phổ biến và cách tránh

1. **Sử dụng kiểu thô (*Raw Types*) thay vì Generics**
   * *Lỗi:* Khai báo `ArrayList things = new ArrayList();` khiến bạn có thể vô tình nhét lẫn `String` và `JLabel` vào cùng một danh sách (tr. 218).
   * *Cách tránh:* Luôn chỉ định tham số kiểu tường minh (ví dụ `List<String>` hoặc `List<Hedge> hedges = new ArrayList<>();`) để trình biên dịch kiểm tra lỗi ngay từ lúc gõ mã.
2. **Hiểu nhầm `null` trong các cài đặt `Map`**
   * *Lỗi:* Giả định mọi `Map` đều cho phép khóa (*key*) hoặc giá trị (*value*) là `null`.
   * *Cách tránh:* Giáo trình lưu ý rõ (tr. 216) rằng `HashMap` cho phép `null` làm khóa hoặc giá trị, nhưng một số cài đặt `Map` khác thì không. Luôn kiểm tra tài liệu của lớp `Map` cụ thể trước khi đưa `null` vào.
3. **Nhầm lẫn rằng `List<Date>` là lớp con của `List<Object>`** *(Đề cập tại mục `Why Isn't a List<Date> a List<Object>?`, tr. 228)*
   * *Lỗi:* **[Kiến thức bổ sung]** Cố truyền `List<Date>` vào phương thức nhận `List<Object>`. Trong Java, Generics là bất biến (*invariant*) để ngăn chặn việc chèn một `String` vào danh sách vốn chỉ dành cho `Date`.
   * *Cách tránh:* Dùng ký tự đại diện (*wildcard*) như `List<?>` hoặc `List<? extends Object>` khi chỉ cần đọc dữ liệu tổng quát.
4. **Dùng nhầm các lớp cũ (*Legacy Classes*)**
   * *Lỗi:* Dùng `java.util.Vector` hoặc `java.util.Hashtable` trong dự án mới.
   * *Cách tránh:* Giáo trình khuyến cáo (tr. 211) rằng các lớp cũ vẫn tồn tại nhưng được tích hợp lại với một số điểm dị biệt (*eccentricities*) và nhìn chung **không còn được sử dụng**. Hãy dùng `ArrayList` và `HashMap` (hoặc các lớp trong `java.util.concurrent` khi làm việc đa luồng, Ch. 9 tr. 305).

---

## 7. So sánh các công nghệ hoặc phương pháp liên quan

| Nhóm đối chiếu | Phương án A | Phương án B | Nhận xét & Lời khuyên từ giáo trình |
| :--- | :--- | :--- | :--- |
| **Lưu trữ cũ vs. mới** | `Vector` & `Hashtable` | `ArrayList` & `HashMap` | Lớp cũ vẫn tồn tại nhưng mang nhiều điểm dị biệt và không còn khuyến nghị dùng (tr. 211). |
| **Cấu trúc Collection vs. Map** | `Collection` (`List`, `Set`) | `Map` | `Collection` chứa các phần tử đơn lẻ; `Map` lưu cặp khóa/giá trị để tra cứu nhanh theo khóa (tr. 212). |
| **Kiểu tổng quát** | Java Generics | Templates (C++) | *Templates* tạo lớp trung gian chờ tham số kiểu; Java generics giữ thiết kế khác với quy trình kiểm tra tại thời điểm biên dịch (tr. 217). |
| **Lưu trữ danh bạ (Review Q1)** | `List` (danh sách) | `Map` (ánh xạ) | Với danh bạ tên và số điện thoại, `Map` (khóa là tên, giá trị là số điện thoại hoặc đối tượng) là phù hợp nhất (tr. 235, 481). |
| **Đa luồng (Liên kết Ch. 9)** | `ArrayList` / `HashMap` | `java.util.concurrent` | Với lập trình đa luồng, nên dùng các lớp thread-safe như `ConcurrentLinkedQueue`, `ConcurrentHashMap` (Ch. 9, tr. 305, 482). |

---

## 8. 10 câu hỏi ôn tập kèm đáp án

> *Câu 1–5 được lấy trực tiếp từ mục **Review Questions** của giáo trình (tr. 235–236) kèm đáp án tại **Appendix B** (tr. 481–482). Câu 6–10 là **[Kiến thức bổ sung]** giúp củng cố toàn diện chương học.*

1. ***(Giáo trình, tr. 235)*** Nếu bạn muốn lưu một danh bạ gồm tên và số điện thoại, loại collection nào phù hợp nhất?
   * **Đáp án:** `Map`. Khóa (*key*) có thể là `String` chứa tên người liên hệ, và giá trị (*value*) có thể là `Long` (hoặc tạo các lớp tùy chỉnh `Person` và `PhoneNumber`) (Phụ lục B, tr. 481).
2. ***(Giáo trình, tr. 235)*** Bạn dùng phương thức nào để lấy một bộ lặp (*iterator*) cho các phần tử trong một `Set`?
   * **Đáp án:** **[Kiến thức bổ sung - phần đáp án câu 2 bị khuyết chữ trong Phụ lục B tr. 481]** Gọi phương thức `iterator()` trên đối tượng `Set` (ví dụ: `Iterator<E> it = mySet.iterator();`).
3. ***(Giáo trình, tr. 235)*** Làm thế nào để chuyển một `List` thành một mảng (*array*)?
   * **Đáp án:** **[Kiến thức bổ sung]** Sử dụng phương thức `toArray()` (ví dụ: `String[] arr = list.toArray(new String[0]);`).
4. ***(Giáo trình, tr. 235)*** Làm thế nào để chuyển một mảng (*array*) thành một `List`?
   * **Đáp án:** **[Kiến thức bổ sung]** Sử dụng phương thức tĩnh `Arrays.asList(array)` (hoặc `List.of(array)` trong các phiên bản Java hiện đại để tạo danh sách bất biến).
5. ***(Giáo trình, tr. 236)*** Bạn nên cài đặt giao diện (*interface*) nào để sắp xếp một danh sách bằng phương thức `Collections.sort()`?
   * **Đáp án:** Giao diện `Comparable` (xác nhận tại Phụ lục B, mục *Advanced Exercises*, tr. 482).
6. ***(Kiến thức bổ sung)*** Tại sao `HashMap` không giữ thứ tự các khóa khi in ra, và nên thay bằng lớp nào nếu muốn khóa luôn được sắp xếp?
   * **Đáp án:** `HashMap` tối ưu cho tốc độ tra cứu dựa trên mã băm. Nếu muốn khóa luôn được giữ theo thứ tự sắp xếp, hãy dùng `TreeMap` (hoặc `SortedSet` đối với tập hợp) (Phụ lục B, tr. 482 chú thích 2).
7. ***(Kiến thức bổ sung)*** Khi khai báo `ArrayList things = new ArrayList();`, trình biên dịch cảnh báo điều gì khi ta gọi `things.add("Hi there");`?
   * **Đáp án:** Cảnh báo `unchecked call to add(E) as a member of the raw type java.util.ArrayList` (tr. 218).
8. ***(Kiến thức bổ sung)*** Hai hệ thống phân cấp chính của Java Collections Framework trong gói `java.util` là gì?
   * **Đáp án:** Nhánh thứ nhất kế thừa từ giao diện `Collection` (lưu các đối tượng phần tử) và nhánh thứ hai dựa trên giao diện `Map` (lưu các cặp khóa/giá trị) (tr. 212).
9. ***(Kiến thức bổ sung)*** Có thể lưu trực tiếp giá trị kiểu nguyên thủy `int` vào `List<int>` trong Java không?
   * **Đáp án:** Không. Generics trong Java chỉ làm việc với kiểu tham chiếu (*reference types*). Bạn phải dùng lớp bao (*wrapper class*) là `List<Integer>`.
10. ***(Kiến thức bổ sung)*** Vòng lặp `for (Tree t : trees)` hoạt động được với `List<Tree>` nhờ `List` kế thừa giao diện nào?
    * **Đáp án:** Giao diện `java.lang.Iterable` (Ch. 4, tr. 114).

---

## 9. 5 bài tập thực hành tăng dần độ khó

1. **Mức 1 (Dễ — Làm quen `List` & `Enhanced for loop`):** Tạo một `ArrayList<String>` chứa tên 5 ngôn ngữ lập trình. Thêm một phần tử mới, xóa một phần tử theo tên, sau đó dùng vòng lặp `for` nâng cao để in toàn bộ danh sách kèm tổng số phần tử (`size()`).
2. **Mức 2 (Trung bình — Làm việc với `Map` và `HashMap`):** Xây dựng chương trình quản lý danh bạ đơn giản bằng `Map<String, String>`. Cho phép thêm liên hệ mới, tìm số điện thoại theo tên, kiểm tra xem một tên có tồn tại không và xử lý hợp lý khi tra cứu tên chưa có trong danh bạ.
3. **Mức 3 (Khá — Sắp xếp khóa của `Map`, lấy cảm hứng từ *Code Exercise 1* tr. 236):** Cho một `Map<Integer, Employee>` lưu mã nhân viên (`ID`) và đối tượng `Employee`. Hãy lấy tập khóa bằng `keySet()`, đưa chúng vào một `List<Integer>`, sắp xếp bằng `Collections.sort()` và in danh sách nhân viên theo đúng thứ tự mã ID tăng dần.
4. **Mức 4 (Khó — Sắp xếp đối tượng tùy chỉnh bằng `Comparable`, lấy cảm hứng từ *Advanced Exercise 1* tr. 482):** Cài đặt giao diện `Comparable<Employee>` cho lớp `Employee` để sắp xếp nhân viên theo tên (hoặc mức lương). Dùng `values()` của `Map` để tạo một `List<Employee>` tạm thời, gọi `Collections.sort()` và in kết quả.
5. **Mức 5 (Thử thách — Mở rộng đồ họa, lấy cảm hứng từ *Application: Trees on the Field* tr. 234 & *Appendix B* tr. 482):** Bổ sung danh sách `List<Hedge> hedges = new ArrayList<>();` vào lớp `Field` trong game *Apple Toss*, viết phương thức thêm hàng rào và vẽ toàn bộ hàng rào trong `paintComponent(Graphics g)` bằng vòng lặp `for` nâng cao.

---

## 10. Mini Project: Hệ thống Quản lý Sinh viên & Tra cứu Điểm (`StudentRegistry`)

### 10.1. Mô tả yêu cầu **[Kiến thức bổ sung - ứng dụng tổng hợp Chương 7]**
Xây dựng ứng dụng dòng lệnh (CLI) quản lý danh sách sinh viên sử dụng kết hợp `Map`, `List`, `Generics` và `Comparable`:
1. Tạo lớp `Student` cài đặt `Comparable<Student>` gồm: `id` (`String`), `fullName` (`String`), `gpa` (`double`). Định nghĩa thứ tự sắp xếp mặc định theo điểm `gpa` giảm dần (nếu bằng nhau thì xếp theo `fullName` tăng dần).
2. Trong lớp `StudentRegistry`:
   * Sử dụng `Map<String, Student>` (`HashMap`) để lưu trữ sinh viên theo khóa là `id` nhằm tra cứu tức thì.
   * Sử dụng `List<String>` để lưu nhật ký các thao tác thêm/xóa đã thực hiện.
3. Cung cấp các chức năng menu:
   * Thêm sinh viên mới (chặn trùng `id`).
   * Tìm kiếm sinh viên theo `id`.
   * Xóa sinh viên theo `id`.
   * Hiển thị bảng xếp hạng sinh viên (chuyển `map.values()` sang `ArrayList<Student>` và dùng `Collections.sort()`).
   * Thống kê tổng số sinh viên và điểm trung bình toàn khóa.

### 10.2. Sơ đồ kiến trúc Mini Project

```mermaid
classDiagram
    class Student {
        -String id
        -String fullName
        -double gpa
        +getId() String
        +getFullName() String
        +getGpa() double
        +compareTo(Student other) int
        +toString() String
    }

    class StudentRegistry {
        -Map~String, Student~ studentMap
        -List~String~ actionLogs
        +addStudent(Student s) boolean
        +findById(String id) Student
        +removeById(String id) boolean
        +getSortedStudents() List~Student~
        +printLogs() void
    }

    Student ..|> Comparable : implements
    StudentRegistry o-- Student : manages (HashMap)
```

### 10.3. Gợi ý tiêu chí chấm điểm (Rubric)
* **Sử dụng đúng Generics (30%):** Tuyệt đối không dùng *raw type*, không có cảnh báo *unchecked*.
* **Chọn đúng cấu trúc dữ liệu (30%):** Dùng `Map` cho tra cứu theo `id`, `List` cho lưu lịch sử và sắp xếp.
* **Cài đặt chuẩn `Comparable` (25%):** Thuật toán `compareTo()` chính xác, không gây lỗi khi so sánh `double` (`Double.compare(other.gpa, this.gpa)`).
* **Xử lý biên & mã sạch (15%):** Kiểm tra `null`, khóa trùng lặp, dùng `for` nâng cao khi duyệt danh sách.