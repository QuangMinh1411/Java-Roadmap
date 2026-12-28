# Chương 8: Lập trình tổng quát (Generic Programming)

> **Tài liệu nguồn:** *Core Java Volume 1* — Chapter 8: Generic Programming (Các mục 8.1 đến 8.6).  
> **Ghi chú về nguồn:** Tài liệu trích xuất không hiển thị số trang cụ thể, do đó mọi trích dẫn sẽ dẫn theo **số mục (Section)**, **Listing** và **Figure**. Một số hình ảnh và đoạn mã nguồn bị cắt khuất trong bản trích xuất sẽ được nêu rõ tại vị trí tương ứng.

---

## 1. Mục tiêu học tập và các kiến thức tiên quyết

### Mục tiêu học tập (Learning Objectives)
*Từ nội dung tổng quan đầu Chương 8 và Mục 8.1.2:*
1. Hiểu được động lực ra đời của lập trình tổng quát (Generic Programming) từ Java 5 và ưu điểm so với việc dùng lớp `Object`.
2. Phân biệt 3 cấp độ kỹ năng khi làm việc với Generics: sử dụng lớp có sẵn, hiểu để gỡ lỗi (troubleshooting), và tự thiết kế lớp/phương thức tổng quát (Mục 8.1.2).
3. Xây dựng được lớp tổng quát (Generic Class), phương thức tổng quát (Generic Method) và áp dụng ràng buộc kiểu (Bounds for Type Variables).
4. Nắm vững cơ chế xóa kiểu (Type Erasure) trong máy ảo Java (JVM) và lý do đằng sau các quy tắc kế thừa, phương thức cầu nối (Bridge Methods).
5. Sử dụng thành thạo ký tự đại diện (Wildcard Types) gồm `? extends`, `? super`, `?` và kỹ thuật bắt ký tự đại diện (Wildcard Capture).
6. Nhận diện và xử lý các hạn chế của Generics trong Java (Mục 8.5), đồng thời biết cách dùng Reflection để đọc thông tin kiểu tổng quát và áp dụng Type Literals (Mục 8.6).

### Kiến thức tiên quyết (Prerequisites) *(Kiến thức bổ sung từ giảng viên)*
- Lập trình hướng đối tượng (OOP) cơ bản trong Java: Lớp (Class), Giao diện (Interface), Kế thừa (Inheritance), Đa hình (Polymorphism) và lớp gốc `Object`.
- Khái niệm về ngoại lệ (Exceptions) và ép kiểu (Casting) lúc chạy (`ClassCastException`).
- Kiến thức cơ bản về `ArrayList`, mảng (Arrays), biểu thức Lambda (`Supplier`, `Predicate`) và Reflection cơ bản (`Class`, `Constructor`).

---

## 2. Các khái niệm quan trọng và định nghĩa chính xác

| Khái niệm (Thuật ngữ) | Định nghĩa chính xác | Nguồn |
| :--- | :--- | :--- |
| **Lập trình tổng quát (Generic Programming)** | Viết mã nguồn có thể tái sử dụng cho các đối tượng thuộc nhiều kiểu dữ liệu khác nhau (ví dụ: dùng một lớp `ArrayList` duy nhất thay vì tạo riêng cho `String`, `File`,...). | Mục 8.1 |
| **Tham số kiểu (Type Parameter) / Biến kiểu (Type Variable)** | Kiểu dữ liệu đại diện đặt trong cặp ngoặc nhọn `< >` (ví dụ `T`, `U`, `E`) sau tên lớp hoặc trước kiểu trả về của phương thức để chỉ định kiểu cụ thể sẽ sử dụng. | Mục 8.1.1, 8.1.3 |
| **Cú pháp kim cương (Diamond Syntax `<>`)** | Cho phép lược bỏ tham số kiểu ở vế phải khi khởi tạo nếu vế trái đã khai báo kiểu tường minh (trình biên dịch tự suy luận kiểu). | Mục 8.1.1 |
| **Lớp tổng quát (Generic Class)** | Một lớp có một hoặc nhiều biến kiểu (type variables), đóng vai trò như một "nhà máy" (factory) sinh ra các lớp thông thường. Ví dụ: `Pair<T>`. | Mục 8.1.3 |
| **Phương thức tổng quát (Generic Method)** | Phương thức có khai báo tham số kiểu riêng (đặt sau modifier và trước kiểu trả về). Có thể nằm trong cả lớp thường lẫn lớp tổng quát. | Mục 8.1.4 |
| **Ràng buộc biến kiểu (Bounds for Type Variables)** | Giới hạn các kiểu dữ liệu được phép truyền vào biến kiểu bằng từ khóa `extends` (ví dụ `<T extends Comparable & Serializable>`). `T` phải là kiểu con (subtype) của tất cả các bound. | Mục 8.1.5 |
| **Kiểu thô (Raw Type)** | Tên của lớp tổng quát khi đã lược bỏ toàn bộ tham số kiểu (ví dụ `Pair` là raw type của `Pair<T>`), được tạo ra tự động do cơ chế xóa kiểu. | Mục 8.2.1 |
| **Xóa kiểu (Type Erasure)** | Quá trình trình biên dịch xóa bỏ các tham số kiểu và thay thế chúng bằng kiểu ràng buộc (bounding type) hoặc `Object` (nếu không có ràng buộc). | Mục 8.2.1 |
| **Phương thức cầu nối (Bridge Method)** | Phương thức do trình biên dịch tự tổng hợp (synthesize) sau khi xóa kiểu nhằm bảo toàn tính đa hình (polymorphism) khi ghi đè phương thức hoặc có kiểu trả về đồng biến (covariant return types). | Mục 8.2.3 |
| **Kiểu ký tự đại diện (Wildcard Type)** | Sử dụng dấu `?` cho phép tham số kiểu biến thiên một cách linh hoạt nhưng vẫn an toàn về kiểu (ví dụ: `Pair<? extends Employee>`, `Pair<? super Executive>`, `Pair<?>`). | Mục 8.4.1 - 8.4.3 |
| **Bắt ký tự đại diện (Wildcard Capture)** | Kỹ thuật truyền một tham chiếu chứa wildcard vào một phương thức hỗ trợ tổng quát (`<T>`) để trình biên dịch nắm bắt được kiểu cụ thể đại diện cho dấu `?`. | Mục 8.4.4 |
| **Type Literal** | Kỹ thuật tạo một lớp con ẩn danh (`new TypeLiteral<ArrayList<Integer>>(){}`) để lưu giữ thông tin kiểu tổng quát của lớp cha (supertype) phục vụ truy xuất qua Reflection lúc chạy. | Mục 8.6.4 |

---

## 3. Giải thích nguyên lý hoạt động từng bước

### 3.1. Cơ chế Xóa kiểu (Type Erasure) và Dịch mã Generics (Mục 8.2)
Máy ảo Java (JVM) **không có** khái niệm đối tượng thuộc kiểu tổng quát; mọi đối tượng lúc chạy đều thuộc các lớp thông thường. Quá trình biên dịch diễn ra qua 4 bước:

1. **Xóa tham số kiểu (Type Erasure):** Thay thế mọi biến kiểu không ràng buộc bằng `Object`, hoặc bằng ràng buộc đầu tiên (first bounding type) nếu có khai báo `extends`.
   - Ví dụ: `Pair<T>` $\rightarrow$ `Pair` (dùng `Object`).
   - Ví dụ: `Interval<T extends Comparable & Serializable>` $\rightarrow$ `Interval` (dùng `Comparable`). *(Nếu đảo thứ tự thành `Serializable & Comparable`, `T` bị thay bằng `Serializable` và trình biên dịch sẽ chèn ép kiểu sang `Comparable` khi cần).*
2. **Dịch biểu thức tổng quát (Translating Generic Expressions - Mục 8.2.2):** Khi gọi phương thức trả về kiểu tổng quát (ví dụ `Employee buddy = buddies.getFirst();`), trình biên dịch sinh ra 2 chỉ thị JVM:
   - Gọi phương thức thô `Pair.getFirst()` (trả về `Object`).
   - Chèn lệnh ép kiểu (`cast`) từ `Object` sang `Employee`.
3. **Tổng hợp phương thức cầu nối (Bridge Methods - Mục 8.2.3):** Khi lớp con kế thừa từ lớp tổng quát đã chỉ định kiểu (ví dụ `DateInterval extends Pair<LocalDate>`) và ghi đè `setSecond(LocalDate)`, lớp cha sau khi xóa kiểu chỉ có `setSecond(Object)`. Trình biên dịch tự sinh ra phương thức cầu nối `setSecond(Object)` trong `DateInterval` để gọi chuyển tiếp sang `setSecond(LocalDate)`.
4. **Đảm bảo tương thích mã cũ (Legacy Code - Mục 8.2.4):** Cho phép truyền đối tượng tổng quát vào mã cũ dùng kiểu thô (raw type), chấp nhận cảnh báo *unchecked* (có thể tắt bằng `@SuppressWarnings("unchecked")`).

```mermaid
flowchart TD
    A["Mã nguồn Java (Generics)<br/>Pair&lt;Employee&gt; buddies"] --> B["Trình biên dịch (javac)<br/>Kiểm tra an toàn kiểu lúc biên dịch"]
    B --> C["Type Erasure<br/>Xóa &lt;T&gt;, thay bằng Object hoặc Bound đầu tiên"]
    C --> D["Tự động chèn Cast<br/>(Employee) buddies.getFirst()"]
    C --> E["Sinh Bridge Method<br/>Bảo toàn đa hình khi override"]
    D --> F["Bytecode chạy trên JVM<br/>(Chỉ còn các lớp thường & Raw Types)"]
    E --> F
```

### 3.2. Nguyên lý hoạt động của Wildcard: Đọc (`extends`) vs Ghi (`super`) (Mục 8.4)
- **Subtype Bound (`? extends Employee` - Mục 8.4.1):**
  - *Đọc (Accessor):* `Employee first = p.getFirst();` $\rightarrow$ **Hợp lệ**. Dù kiểu thật là `Employee` hay `Manager`, nó chắc chắn là một `Employee`.
  - *Ghi (Mutator):* `p.setFirst(new Employee(...));` $\rightarrow$ **Lỗi biên dịch**. Trình biên dịch không biết kiểu cụ thể bên trong là `Employee` hay một lớp con khác nên từ chối mọi đối số (trừ `null`).
- **Supertype Bound (`? super Executive` - Mục 8.4.2):**
  - *Ghi (Mutator):* `result.setFirst(smallest);` (với `smallest` là `Executive`) $\rightarrow$ **Hợp lệ**. Mọi kiểu cha của `Executive` (`Manager`, `Employee`, `Object`) đều chứa được `Executive`.
  - *Đọc (Accessor):* Chỉ có thể gán kết quả của `getFirst()` vào biến kiểu `Object`.
- **Unbounded Wildcard (`?` - Mục 8.4.3):**
  - `getFirst()` chỉ trả về gán được cho `Object`.
  - `setFirst(...)` không thể gọi được với bất kỳ đối tượng nào (kể cả `Object`), chỉ nhận `null`.

---

## 4. Thuật toán, kiến trúc, bảng và sơ đồ quan trọng

### 4.1. Sơ đồ quan hệ kế thừa của kiểu danh sách tổng quát (Dựa trên Figure 8.2 - Mục 8.3)
> *Lưu ý:* Hình ảnh gốc `Figure 8.2` thể hiện rõ rằng `ArrayList<Manager>` **không phải** là lớp con của `ArrayList<Employee>` hay `List<Employee>`.

```mermaid
classDiagram
    class List_raw["«interface» List (raw)"]
    class List_Manager["«interface» List&lt;Manager&gt;"]
    class List_Employee["«interface» List&lt;Employee&gt;"]
    class ArrayList_raw["ArrayList (raw)"]
    class ArrayList_Manager["ArrayList&lt;Manager&gt;"]
    class ArrayList_Employee["ArrayList&lt;Employee&gt;"]

    List_Manager --|> List_raw
    List_Employee --|> List_raw
    ArrayList_raw ..|> List_raw
    ArrayList_Manager --|> ArrayList_raw
    ArrayList_Employee --|> ArrayList_raw
    ArrayList_Manager ..|> List_Manager
    ArrayList_Employee ..|> List_Employee

    note for ArrayList_Manager "Không có quan hệ kế thừa<br/>với ArrayList&lt;Employee&gt;!"
```

### 4.2. Sơ đồ quan hệ với Wildcard `? extends` (Dựa trên Figure 8.3 - Mục 8.4.1)
```mermaid
classDiagram
    class Pair_raw["Pair (raw)"]
    class Pair_extends["Pair&lt;? extends Employee&gt;"]
    class Pair_Manager["Pair&lt;Manager&gt;"]
    class Pair_Employee["Pair&lt;Employee&gt;"]

    Pair_extends --|> Pair_raw
    Pair_Manager --|> Pair_extends
    Pair_Employee --|> Pair_extends
```

### 4.3. Ghi chú về hình ảnh không đọc được đầy đủ trong tài liệu nguồn
- **Figure 8.4 (A wildcard with a supertype bound - Mục 8.4.2):** Phần dưới của ảnh bị che khuất bởi một khối xám, chỉ thấy được `Pair (raw)`. Tuy nhiên dựa theo nội dung văn bản Mục 8.4.2, sơ đồ này mô tả mối quan hệ mà `Pair<Executive>`, `Pair<Manager>`, `Pair<Employee>`, `Pair<Object>` là kiểu con của `Pair<? super Executive>`.
- **Figure 8.5 (The `Type` interface and its descendants - Mục 8.6.3):** Phần dưới của ảnh bị che khuất bởi khối xám. Dựa vào văn bản Mục 8.6.3, hệ thống phân cấp của giao diện `java.lang.reflect.Type` gồm 5 nhánh con:
  - Lớp `Class` (mô tả kiểu cụ thể)
  - Giao diện `TypeVariable` (mô tả biến kiểu, vd: `T extends Comparable<? super T>`)
  - Giao diện `WildcardType` (mô tả wildcard, vd: `? super T`)
  - Giao diện `ParameterizedType` (mô tả lớp/giao diện tổng quát, vd: `Comparable<? super T>`)
  - Giao diện `GenericArrayType` (mô tả mảng tổng quát, vd: `T[]`)

### 4.4. Quy tắc đặt ràng buộc và hạn chế chính (Mục 8.1.5, 8.5)
| Hạn chế | Mô tả | Cách khắc phục (Workaround) |
| :--- | :--- | :--- |
| Kiểu nguyên thủy (Mục 8.5.1) | Không có `Pair<double>`, `Pair<int>`. | Dùng lớp bao (Wrapper class): `Pair<Double>`, `Pair<Integer>`. |
| Ép kiểu / Kiểm tra kiểu (Mục 8.5.2) | JVM chỉ biết raw type; ép kiểu `(Pair<String>) obj` sinh cảnh báo. | Chấp nhận kiểm tra trên raw type hoặc dùng `Class<T>` để định danh. |
| Mảng kiểu tham số (Mục 8.5.3) | Cấm `new Pair<String>[10]`. | Dùng `ArrayList<Pair<String>>` thay cho mảng. |
| Khởi tạo biến kiểu (Mục 8.5.6) | Cấm `new T(...)` và `T.class`. | Truyền `Supplier<T>` (vd: `String::new`) hoặc `Class<T>` rồi dùng `Constructor.newInstance()`. |
| Tạo mảng tổng quát (Mục 8.5.7) | Cấm `new T[2]`. | Khai báo mảng kiểu erased (`Object[]`) bên trong lớp hoặc nhận mảng mẫu từ caller. |
| Ngữ cảnh `static` (Mục 8.5.8) | Cấm dùng biến kiểu `T` trong field/method `static` của lớp tổng quát. | Chuyển thành generic method riêng hoặc dùng cơ chế khác. |
| Ngoại lệ tổng quát (Mục 8.1.6) | Cấm lớp tổng quát `extends Throwable`, cấm `catch (T e)`. | Chỉ được phép dùng `throws T` ở khai báo phương thức. |

---

## 5. Ví dụ code có giải thích từng phần và kết quả mong đợi

### Ví dụ 1: Lớp tổng quát `Pair<T>` và Phương thức `minmax` (Nguồn: Mục 8.1.3 & Listing 8.2)
*(Lưu ý: Trong tài liệu nguồn, `Listing 8.1` bị cắt dòng từ dòng 13; dưới đây trích đầy đủ từ Mục 8.1.3 và `Listing 8.2`.)*

```java
// Trích từ Mục 8.1.3
public class Pair<T> {
    private T first;
    private T second;

    public Pair() { first = null; second = null; }
    public Pair(T first, T second) { this.first = first; this.second = second; }

    public T getFirst() { return first; }
    public T getSecond() { return second; }

    public void setFirst(T newValue) { first = newValue; }
    public void setSecond(T newValue) { second = newValue; }
}
```

```java
// Trích từ Listing 8.2: v1ch08/PairDemo2.java
package v1ch08;

import module java.base;
import com.horstmann.corejava.Pair;

class PairDemo2 {
    void main() {
        LocalDate[] birthdays = {
            LocalDate.of(1906, 12, 9),  // G. Hopper
            LocalDate.of(1815, 12, 10), // A. Lovelace
            LocalDate.of(1903, 12, 3),  // J. von Neumann
            LocalDate.of(1910, 6, 22),  // K. Zuse
        };
        Pair<LocalDate> mm = minmax(birthdays);
        IO.println("min = " + mm.getFirst());
        IO.println("max = " + mm.getSecond());
    }

    <T extends Comparable> Pair<T> minmax(T[] a) {
        if (a == null || a.length == 0) return null;
        T smallest = a[0];
        T largest = a[0];
        for (int i = 1; i < a.length; i++) {
            if (smallest.compareTo(a[i]) > 0) smallest = a[i];
            if (largest.compareTo(a[i]) < 0) largest = a[i];
        }
        return new Pair<>(smallest, largest);
    }
}
```
- **Giải thích:**
  - `<T extends Comparable>` ràng buộc `T` phải cài đặt `Comparable` để gọi được `compareTo`.
  - `new Pair<>(smallest, largest)` dùng cú pháp kim cương để tự suy luận kiểu `LocalDate`.
- **Kết quả mong đợi:**
```text
min = 1815-12-10
max = 1910-06-22
```

### Ví dụ 2: Wildcard và Wildcard Capture (Nguồn: Listing 8.3 - `v1ch08/PairDemo3.java`)
*(Một số dòng ở cuối lệnh bị cắt ngang trong bản trích xuất nguồn, phần logic cốt lõi giữ nguyên từ `Listing 8.3`.)*

```java
// Trích lược logic các phương thức từ Listing 8.3
void printBuddies(Pair<? extends Employee> p) {
    Employee first = p.getFirst();
    Employee second = p.getSecond();
    IO.println(first.getName() + " and " + second.getName() + " are buddies.");
}

void maxminTitle(Executive[] a, Pair<? super Executive> result) {
    minmaxTitle(a, result);
    swap(result); // OK -- swapHelper captures wildcard type
}

boolean hasNulls(Pair<?> p) {
    return p.getFirst() == null || p.getSecond() == null;
}

void swap(Pair<?> p) {
    swapHelper(p);
}

<T> void swapHelper(Pair<T> p) {
    T t = p.getFirst();
    p.setFirst(p.getSecond());
    p.setSecond(t);
}
```
- **Giải thích:**
  - `printBuddies` nhận `Pair<Manager>` nhờ `? extends Employee` (chỉ đọc).
  - `maxminTitle` ghi kết quả vào `Pair<Employee>` hoặc `Pair<Object>` nhờ `? super Executive`.
  - `swap` không thể viết biến `? t = p.getFirst();` trực tiếp, nên ủy quyền cho `<T> void swapHelper(Pair<T> p)` để trình biên dịch bắt kiểu (capture) của `?` thành `T`.
- **Kết quả mong đợi** *(khi chạy `main` trong `Listing 8.3` với `"Gus Greedy"` và `"Sue Striver"`)*:
  - In ra cặp buddies, `hasNulls: true`, sau đó in tên theo thứ tự độ dài chức danh tăng dần (`first: Gus Greedy, second: Sue Striver`) và đảo ngược lại sau khi gọi `maxminTitle`.

---

## 6. Các lỗi phổ biến và cách tránh

1. **Giả định `ArrayList<Manager>` là lớp con của `ArrayList<Employee>` (Mục 8.3):**
   - *Lỗi:* Gán trực tiếp hoặc truyền `Pair<Manager>` vào hàm nhận `Pair<Employee>`.
   - *Cách tránh:* Dùng wildcard `? extends Employee` nếu chỉ đọc, hoặc `? super Manager` nếu chỉ ghi.
2. **Dùng kiểu thô (Raw Type) làm mất an toàn kiểu (cuối tài liệu nguồn):**
   - *Lỗi:* Gán `ArrayList<String> strings` vào `ArrayList rawList`, sau đó gọi `rawList.add(new Date())`. Không lỗi lúc chạy dòng đó nhưng gây `ClassCastException` khi gọi `strings.get(...)` ở nơi khác.
   - *Cách tránh:* Luôn khai báo tham số kiểu đầy đủ và không bỏ qua cảnh báo *unchecked*.
3. **Cố tình gọi `setFirst()` trên `Pair<? extends Employee>` (Mục 8.4.1):**
   - *Lỗi:* Biên dịch báo lỗi khi truyền `Employee` hay thậm chí `Manager` vào.
   - *Cách tránh:* Chỉ dùng `? extends` cho việc đọc dữ liệu ra.
4. **Xung đột tên phương thức sau khi xóa kiểu (Mục 8.5.8):**
   - *Lỗi:* Khai báo `public boolean equals(T value)` trong `Pair<T>`. Sau khi xóa kiểu, nó biến thành `equals(Object)` trùng với `Object.equals`.
   - *Cách tránh:* Đổi tên phương thức hoặc dùng `@Override` đúng chữ ký `equals(Object)`.
5. **Kế thừa hai lần cùng một generic interface với tham số khác nhau (Mục 8.5.8):**
   - *Lỗi:* `Employee implements Comparable<Employee>` và `Manager extends Employee implements Comparable<Manager>`.
   - *Cách tránh:* Chỉ giữ một parameterization duy nhất ở lớp cha.
6. **Chậm biên dịch do suy luận quá nhiều dấu `<>` (Mục 8.1.4):**
   - *Cách tránh:* Với `List.of(...)` chứa hàng trăm phần tử generic, hãy chỉ định tường minh như `List.<Pair<String>>of(...)`.

---

## 7. So sánh các công nghệ hoặc phương pháp liên quan

### 7.1. Generics trong Java vs C++ vs C# (Nguồn: Note ở Mục 8.2.1)
| Tiêu chí | Java | C++ | C# |
| :--- | :--- | :--- | :--- |
| **Cơ chế triển khai** | **Type Erasure** (xóa kiểu lúc biên dịch). | **Template Instantiation** (sinh mã riêng cho từng kiểu). | **Reified Generics** (kết hợp: 1 bản cho reference types, bản riêng cho từng value type). |
| **Hỗ trợ kiểu nguyên thủy** | Không (phải dùng Wrapper classes như `Integer`, `Double`). | Có. | Có (Value types lưu trực tiếp không cần reference). |
| **Kích thước mã biên dịch** | Hiệu quả, không phình to mã (chỉ có 1 raw class). | Có thể gây phình mã (code bloat) nếu dùng nhiều kiểu. | Cân bằng giữa hiệu năng và kích thước. |

### 7.2. So sánh `Pair<T>` (Generics) vs `Pair` (Raw Type / `Object`) (Nguồn: Mục 8.1.1)
| Tiêu chí | Trước Java 5 (`Object` / Raw Type) | Java 5+ (Generics `<T>`) |
| :--- | :--- | :--- |
| **Ép kiểu khi lấy giá trị** | Bắt buộc ép kiểu thủ công `(String) files.get(i)`. | Không cần ép kiểu thủ công. |
| **Kiểm tra lỗi kiểu** | Không kiểm tra lúc biên dịch, lỗi `ClassCastException` xảy ra lúc chạy (runtime). | Trình biên dịch báo lỗi ngay lúc biên dịch (compile-time). |
| **Khả năng đọc hiểu mã** | Khó biết danh sách chứa kiểu gì nếu không đọc toàn bộ code. | Rõ ràng ngay tại dòng khai báo biến. |

---

## 8. 10 câu hỏi ôn tập kèm đáp án

1. **Câu 1:** Hai vấn đề lớn nhất khi dùng `ArrayList` chứa `Object[]` trước Java 5 là gì? *(Mục 8.1.1)*
   - **Đáp án:** (1) Phải ép kiểu thủ công mỗi khi lấy dữ liệu ra; (2) Không có kiểm tra lỗi lúc biên dịch, dễ gây `ClassCastException` lúc chạy.
2. **Câu 2:** Cú pháp kim cương (diamond syntax `<>`) hoạt động khi nào? *(Mục 8.1.1)*
   - **Đáp án:** Khi biến ở vế trái được khai báo kiểu tường minh (không dùng `var`), cho phép bỏ trống tham số kiểu ở hàm tạo vế phải để trình biên dịch tự suy luận.
3. **Câu 3:** Tại sao Java dùng từ khóa `extends` thay vì `implements` cho ràng buộc biến kiểu dù ràng buộc là một Interface? *(Mục 8.1.5)*
   - **Đáp án:** Vì `<T extends BoundingType>` diễn tả `T` là kiểu con (subtype) của `BoundingType` (có thể là class hoặc interface), và các nhà thiết kế không muốn thêm từ khóa mới vào ngôn ngữ.
4. **Câu 4:** Nếu khai báo `T extends Comparable & Serializable`, kiểu của `T` sau khi xóa kiểu (type erasure) là gì? *(Mục 8.2.1)*
   - **Đáp án:** Là kiểu ràng buộc đầu tiên (`Comparable`).
5. **Câu 5:** Tại sao trình biên dịch phải tự sinh ra phương thức cầu nối (bridge method)? *(Mục 8.2.3)*
   - **Đáp án:** Để bảo toàn tính đa hình (polymorphism) khi lớp con ghi đè phương thức của lớp cha tổng quát sau khi các tham số kiểu đã bị xóa.
6. **Câu 6:** Nếu `Manager` là lớp con của `Employee`, thì `Pair<Manager>` có phải là lớp con của `Pair<Employee>` không? *(Mục 8.3)*
   - **Đáp án:** Không. Hai kiểu này không có quan hệ kế thừa với nhau.
7. **Câu 7:** Điểm khác biệt cốt lõi giữa `Pair<?>` và raw type `Pair` là gì? *(Mục 8.4.3)*
   - **Đáp án:** Với `Pair<?>`, bạn không thể gọi `setFirst()` với bất kỳ đối tượng nào (trừ `null`). Với raw type `Pair`, bạn có thể truyền `Object` bất kỳ vào `setFirst()`.
8. **Câu 8:** Khi nào cần dùng Wildcard Capture? *(Mục 8.4.4)*
   - **Đáp án:** Khi làm việc với đối tượng chứa wildcard (`?`) và cần một biến kiểu tạm thời (ví dụ để hoán đổi hai phần tử) nhưng không thể khai báo biến kiểu `?` trực tiếp.
9. **Câu 9:** Làm thế nào để tạo một đối tượng của kiểu `T` bên trong phương thức tổng quát khi `new T()` bị cấm? *(Mục 8.5.6)*
   - **Đáp án:** Truyền một `Supplier<T>` (ví dụ `String::new`) hoặc truyền `Class<T>` và gọi `Constructor.newInstance()` thông qua Reflection.
10. **Câu 10:** Làm sao để lưu giữ thông tin kiểu tổng quát như `ArrayList<Integer>` vượt qua cơ chế Type Erasure để dùng lúc chạy? *(Mục 8.6.4)*
    - **Đáp án:** Dùng kỹ thuật Type Literal bằng cách tạo lớp con ẩn danh: `new TypeLiteral<ArrayList<Integer>>(){}` rồi gọi `getClass().getGenericSuperclass()`.

---

## 9. 5 bài tập thực hành tăng dần độ khó *(Kiến thức bổ sung)*

1. **Cơ bản (Lớp tổng quát):** Dựa trên `Pair<T>`, hãy viết lớp `Triple<T, U, V>` lưu trữ 3 giá trị thuộc 3 kiểu dữ liệu khác nhau, kèm getter, setter và `toString()`.
2. **Cơ bản - Trung bình (Phương thức tổng quát có ràng buộc):** Viết phương thức generic `<T extends Comparable<? super T>> T findSecondLargest(T[] array)` tìm phần tử lớn thứ hai trong mảng. Kiểm thử với mảng `String[]` và `LocalDate[]`.
3. **Trung bình (Wildcard `extends` & `super`):** Viết phương thức `copy(List<? super T> dest, List<? extends T> src)` sao chép toàn bộ phần tử từ danh sách nguồn sang danh sách đích (giống `Collections.copy`).
4. **Khá (Khắc phục `new T()`):** Viết phương thức `static <T> List<T> fill(int count, Supplier<T> factory)` tạo một `List<T>` gồm `count` đối tượng được khởi tạo từ `factory` (ví dụ `StringBuilder::new`).
5. **Nâng cao (Reflection & TypeLiteral):** Mở rộng ý tưởng `TypeLiteral<T>` (Listing 8.6) để viết một chương trình in ra tên lớp và kiểu tổng quát thực sự của các trường (fields) trong một lớp bất kỳ (ví dụ phân biệt được `ArrayList<Integer>` và `ArrayList<String>`).

---

## 10. Mini Project: Hệ thống quản lý Kho dữ liệu tổng quát (`Generic Repository`) *(Kiến thức bổ sung)*

### Mục tiêu
Xây dựng một thư viện lưu trữ dữ liệu trong bộ nhớ (in-memory repository) áp dụng đầy đủ kiến thức Chương 8: lớp tổng quát, ràng buộc kiểu, wildcard (`extends`/`super`), và `Supplier<T>`.

### Cấu trúc đề xuất
```mermaid
classDiagram
    class Identifiable {
        <<interface>>
        +getId() String
    }
    class Repository~T extends Identifiable~ {
        -List~T~ storage
        +add(T item) void
        +addAll(Collection~? extends T~ items) void
        +findById(String id) T
        +removeIf(Predicate~? super T~ filter) boolean
        +getMinMaxId() Pair~T~
        +createAndAdd(Supplier~T~ factory) T
    }
    class Employee {
        -String id
        -String name
        +getId() String
    }
    class Manager {
        -String department
    }

    Manager --|> Employee
    Employee ..|> Identifiable
    Repository --> Pair : sử dụng
```

### Yêu cầu triển khai
1. Tạo interface `Identifiable` có phương thức `String getId()`.
2. Xây dựng lớp `Repository<T extends Identifiable & Comparable<? super T>>`:
   - `addAll(Collection<? extends T> items)`: Cho phép thêm `List<Manager>` vào `Repository<Employee>`.
   - `removeIf(Predicate<? super T> filter)`: Cho phép truyền `Predicate<Object>` để lọc xóa.
   - `getMinMaxId()`: Trả về `Pair<T>` chứa phần tử nhỏ nhất và lớn nhất.
   - `createAndAdd(Supplier<T> factory)`: Khởi tạo đối tượng mới không dùng `new T()` và thêm vào kho.
3. Viết lớp `Main` kiểm thử với `Employee` và `Manager`, đảm bảo biên dịch sạch không có cảnh báo *unchecked*.