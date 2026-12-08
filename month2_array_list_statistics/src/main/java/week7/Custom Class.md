# Ghi Chú Bài Giảng: Chương 8 – Mô Hình Hóa Thế Giới Thực Với Các Lớp Tùy Chỉnh (Real-World Modeling with Custom Classes)

> **Tài liệu nguồn:** *Java for Programmers with Generative AI, Fifth Edition* (Paul Deitel & Harvey Deitel) – Chương 8 (Mục 8.1 đến 8.21).
> **Lưu ý từ giảng viên:** Tài liệu này phân tách rõ ràng giữa **Nội dung cốt lõi từ giáo trình** (có dẫn chiếu mục cụ thể) và **Kiến thức bổ sung/Code minh họa mở rộng** (được biên soạn thêm nhằm giúp sinh viên thực hành, do một số hình minh họa mã nguồn trong bản trích xuất của giáo trình bị cắt khuyết ở lề phải hoặc không hiển thị đầy đủ).

---

## 1. Mục tiêu học tập và Kiến thức tiên quyết

### 1.1. Mục tiêu học tập (Objectives – Giáo trình, phần mở đầu Chương 8)
Sau khi hoàn thành chương này, sinh viên có khả năng:
* Khai báo các lớp tùy chỉnh (custom classes) và khởi tạo đối tượng (objects) từ các lớp đó.
* Gọi phương thức (methods) để điều khiển đối tượng thực hiện các hành vi/thao tác.
* Phân biệt biến cục bộ (local variables) trong phương thức với biến thực thể (instance variables) của lớp.
* Khởi tạo đối tượng bằng hàm tạo (constructors), bao gồm nạp chồng hàm tạo (overloaded constructors) và ủy quyền giữa các hàm tạo thông qua từ khóa `this`.
* Hiểu tại sao lớp (classes) là cách tiếp cận tự nhiên để mô hình hóa các thực thể trong thế giới thực và các thực thể trừu tượng.
* Kiểm soát quyền truy cập vào các thành phần của lớp (access modifiers: `public`, `private`, package access), sử dụng phương thức *set*/*get* để xác thực dữ liệu (data validation) và ném ngoại lệ (throwing exceptions) khi có lỗi thời gian chạy.
* Định nghĩa và nhập khẩu các thành phần lớp dùng chung với từ khóa `static` (`static` class members & `static` import).
* Khai báo hằng số thực thể với `final` và tạo tập hợp hằng số có tên với kiểu liệt kê (`enum` types) có tham số.
* Sử dụng lớp `record` (`record` classes) để tạo các đối tượng bất biến (immutable objects) lưu trữ dữ liệu và kết hợp với biểu thức `switch` khớp mẫu (pattern-matching `switch` expressions).

### 1.2. Kiến thức tiên quyết (Prerequisites)
* **[Giáo trình – Mục 1.4, 1.5]:** Nắm vững các khái niệm nền tảng về công nghệ hướng đối tượng (object technology) như lớp, đối tượng, thuộc tính (attributes) và hành vi (behaviors).
* **[Giáo trình – Mục 2, 3, 4, 5, 6, 7]:** Thành thạo các kiểu dữ liệu nguyên thủy (primitive types), kiểu tham chiếu (reference types), cấu trúc điều khiển (`if`, `while`, `for`, `switch`), phương thức, mảng, `ArrayList`, `BigDecimal` (Mục 4.11) và xử lý ngoại lệ cơ bản với `try ... catch` (Mục 6.12).

---

## 2. Các khái niệm quan trọng và Định nghĩa chính xác

* **Biến thực thể (Instance Variables) [Giáo trình – Mục 8.2.1]:** Các biến được khai báo bên trong thân lớp (bên ngoài tất cả các phương thức) nhằm duy trì dữ liệu riêng biệt cho từng đối tượng (instance) của lớp đó.
* **Lớp điều khiển (Driver Class) [Giáo trình – Mục 8.2.2]:** Là lớp chứa phương thức `main`, chịu trách nhiệm khởi tạo đối tượng của các lớp khác và gọi các phương thức của chúng để điều khiển luồng thực thi chương trình (ví dụ: `AccountTest`, `Time1Test`).
* **Tính đóng gói & Che giấu thông tin (Encapsulation & Information Hiding) [Giáo trình – Mục 8.2.6, 8.8]:** Kỹ thuật khai báo các biến thực thể là `private` để ngăn chặn mã bên ngoài truy cập trực tiếp, đồng thời cung cấp các phương thức `public` (*set* và *get*) như một giao diện công khai (public interface) có kiểm soát.
* **Phương thức biến đổi & Phương thức truy xuất (Mutator & Accessor/Query Methods) [Giáo trình – Mục 8.12]:** Các phương thức *set* thường được gọi là **mutator methods** vì chúng làm thay đổi trạng thái của đối tượng (cập nhật giá trị biến thực thể); các phương thức *get* được gọi là **accessor methods** hoặc **query methods** vì chúng chỉ đọc và trả về giá trị dữ liệu.
* **Hàm tạo (Constructor) [Giáo trình – Mục 8.4, 8.11]:** Một khối mã đặc biệt có tên trùng với tên lớp, không có kiểu trả về (kể cả `void`), được tự động gọi khi từ khóa `new` tạo ra một đối tượng để khởi tạo các biến thực thể của đối tượng đó.
* **Tham chiếu `this` (`this` Reference) [Giáo trình – Mục 8.9]:** Một tham chiếu ngầm định hoặc tường minh giúp mỗi đối tượng tự trỏ tới chính bản thân nó. Dùng để phân biệt biến thực thể bị che khuất (shadowed) bởi tham số trùng tên, hoặc dùng để gọi một hàm tạo khác trong cùng lớp (`this(...)` – Mục 8.10).
* **Quan hệ Hợp thành (Composition / *has-a* relationship) [Giáo trình – Mục 8.13]:** Khả năng một lớp chứa các tham chiếu đến đối tượng của các lớp khác làm thành phần (biến thực thể) của mình (ví dụ: lớp `Employee` chứa hai đối tượng thuộc lớp `Date` là `birthDate` và `hireDate`).
* **Kiểu liệt kê (`enum` Types) [Giáo trình – Mục 8.14]:** Một kiểu tham chiếu đặc biệt (tương tự lớp) định nghĩa một tập hợp các hằng số đại diện cho các định danh duy nhất. Mỗi hằng số `enum` thực chất là một đối tượng của kiểu `enum` đó và có thể có biến thực thể, hàm tạo và phương thức riêng.
* **Thu gom rác tự động (Garbage Collection) [Giáo trình – Mục 8.15]:** Cơ chế tự động của máy ảo Java (JVM) nhằm thu hồi vùng nhớ bị chiếm giữ bởi các đối tượng không còn bất kỳ biến tham chiếu nào trỏ tới, giúp ngăn ngừa rò rỉ tài nguyên (resource leaks).
* **Thành viên lớp tĩnh (`static` Class Members) [Giáo trình – Mục 8.16]:** Các trường (`static` fields / class variables) hoặc phương thức (`static` methods) gắn liền với bản thân lớp thay vì từng đối tượng riêng lẻ. Mọi đối tượng của lớp đều dùng chung một bản sao duy nhất của biến `static`.
* **Biến thực thể hằng (`final` Instance Variables) [Giáo trình – Mục 8.18]:** Các biến thực thể không thể bị thay đổi giá trị sau khi đã được khởi tạo (tại lúc khai báo hoặc bên trong mọi hàm tạo của lớp), giúp thực thi nguyên lý đặc quyền tối thiểu (principle of least privilege).
* **Lớp bản ghi (`record` Classes) [Giáo trình – Mục 8.20]:** Cú pháp rút gọn (từ Java 16 / JEP 395) dùng để khai báo các lớp tạo ra các đối tượng **bất biến (immutable)** chuyên dùng để lưu trữ dữ liệu. Trình biên dịch tự động sinh ra các trường `private final`, hàm tạo chuẩn, các phương thức truy xuất (accessor), `equals`, `hashCode` và `toString`.

---

## 3. Giải thích nguyên lý hoạt động từng bước

### 3.1. Cơ chế khởi tạo đối tượng và Khởi tạo mặc định [Giáo trình – Mục 8.3, 8.4, 8.11]
1. **Bước 1 – Cấp phát bộ nhớ:** Khi gặp biểu thức `new Account(...)`, JVM cấp phát vùng nhớ cho đối tượng mới và tất cả các biến thực thể của nó.
2. **Bước 2 – Khởi tạo mặc định (Default Initialization):** Trước khi hàm tạo chạy, các biến thực thể chưa được gán giá trị tường minh sẽ nhận giá trị mặc định: `0` (cho các kiểu số nguyên thủy), `false` (cho `boolean`), và `null` (cho các kiểu tham chiếu như `String`, `BigDecimal`). *(Lưu ý: Biến cục bộ trong phương thức không được khởi tạo mặc định).*
3. **Bước 3 – Thực thi Hàm tạo (Constructor Execution):**
   * Nếu lớp **không** định nghĩa bất kỳ hàm tạo nào, trình biên dịch tự động tạo một **hàm tạo mặc định (default constructor)** không tham số (Mục 8.11).
   * Nếu lớp đã khai báo ít nhất một hàm tạo tùy chỉnh, trình biên dịch sẽ **không** tạo hàm tạo mặc định nữa.
   * Bên trong hàm tạo, dữ liệu đầu vào được kiểm tra tính hợp lệ (data validation); nếu hợp lệ thì gán vào biến thực thể, nếu sai sẽ ném ngoại lệ (như `IllegalArgumentException` ở Mục 8.13, 8.20).

### 3.2. Nguyên lý Ủy quyền Hàm tạo (Constructor Delegation) với `this` [Giáo trình – Mục 8.10]
Trong các lớp có nhiều hàm tạo nạp chồng (như `Time2` với 5 hàm tạo):
1. Các hàm tạo ít tham số (ví dụ: `Time2()`, `Time2(int hour)`, `Time2(int hour, int minute)`) không tự viết lại logic kiểm tra dữ liệu.
2. Thay vào đó, câu lệnh đầu tiên của chúng gọi `this(hour, minute, second)` để chuyển giao (delegate) công việc cho hàm tạo đầy đủ 3 tham số.
3. Hàm tạo 3 tham số thực hiện xác thực toàn bộ dữ liệu và gán giá trị, giúp tránh lặp mã (DRY – Don't Repeat Yourself) và dễ bảo trì.

### 3.3. Cơ chế đối sánh mẫu (Pattern Matching) và Phân rã `record` trong `switch` [Giáo trình – Mục 8.20.1, 8.20.2]
1. **Bước 1 – Nhận đối tượng tổng quát:** Biểu thức `switch (shape)` nhận một tham chiếu kiểu `Object` (có thể là `Rectangle`, `Circle` hoặc kiểu khác).
2. **Bước 2 – Kiểm tra kiểu và Phân rã (Decomposing):**
   * Với cú pháp pattern matching chuẩn (`case Rectangle r -> ...`): JVM kiểm tra nếu `shape` là thực thể của `Rectangle`, nó tự động ép kiểu và gán vào biến `r`.
   * Với cú pháp **record pattern** (`case Rectangle(var length, var width) -> ...` – Mục 8.20.2): JVM vừa kiểm tra kiểu `Rectangle`, vừa tự động trích xuất (decompose) giá trị hai thành phần bên trong `Rectangle` và gán trực tiếp vào hai biến cục bộ `length` và `width` (sử dụng suy luận kiểu `var`), giúp nhánh `->` tính toán ngay mà không cần gọi phương thức truy xuất.
3. **Bước 3 – Nhánh mặc định (`default`):** Nếu đối tượng không khớp với bất kỳ `case` nào, nhánh `default` thực thi (trong ví dụ của giáo trình là ném `IllegalArgumentException`).

---

## 4. Kiến trúc, Bảng và Sơ đồ quan trọng

### 4.1. Sơ đồ lớp UML (UML Class Diagram) của `Account` [Tái hiện từ Hình minh họa Mục 8.5.2]
Trong giáo trình (Mục 8.2.4 & Mục 8.5.2), một sơ đồ lớp UML gồm 3 ngăn: Tên lớp (trên), Thuộc tính (giữa, dấu `-` biểu thị `private`), và Thao tác/Phương thức (dưới, dấu `+` biểu thị `public`).

```mermaid
classDiagram
    class Account {
        -name : String
        -balance : BigDecimal
        +Account(name : String, balance : BigDecimal)
        +deposit(amount : BigDecimal)
        +getBalance() : BigDecimal
        +setName(name : String)
        +getName() : String
    }
```

### 4.2. Sơ đồ quan hệ Hợp thành (Composition - *has-a*) và Vòng đời Đối tượng [Dựa trên Mục 8.13 & 8.15]

```mermaid
flowchart LR
    subgraph EmployeeObject ["Đối tượng Employee (Mục 8.13)"]
        firstName["firstName : String"]
        lastName["lastName : String"]
        bDate["birthDate : Date"]
        hDate["hireDate : Date"]
    end

    DateObj1["Đối tượng Date 1\n(Ngày sinh)"]
    DateObj2["Đối tượng Date 2\n(Ngày tuyển dụng)"]
    GC["JVM Garbage Collector\n(Mục 8.15)"]

    bDate -->|tham chiếu tới| DateObj1
    hDate -->|tham chiếu tới| DateObj2
    EmployeeObject -.->|Khi không còn tham chiếu trỏ tới| GC
```

### 4.3. Bảng tổng hợp Mức độ truy cập (Access Modifiers) trong Chương 8 [Giáo trình – Mục 8.8, 8.19]

| Mức truy cập (Access Modifier) | Trong cùng lớp (`Same Class`) | Các lớp khác trong cùng gói (`Same Package`) | Các lớp ở gói khác (`Different Package`) | Mục đích sử dụng trong thiết kế phần mềm |
| :--- | :---: | :---: | :---: | :--- |
| **`public`** (Mục 8.8) | Có | Có | Có | Tạo giao diện công khai (public interface) cho client sử dụng dịch vụ của lớp. |
| **Package Access** (không ghi từ khóa – Mục 8.19) | Có | Có | Không | Cho phép các lớp cộng tác chặt chẽ trong cùng một gói chia sẻ quyền truy cập nội bộ. |
| **`private`** (Mục 8.8) | Có | Không | Không | Che giấu dữ liệu (biến thực thể) và các phương thức trợ giúp nội bộ (helper methods). |

*(Lưu ý: Mức truy cập `protected` được giáo trình nhắc tới ở Mục 8.8 nhưng sẽ được trình bày chi tiết ở Chương 9).*

---

## 5. Ví dụ code có giải thích từng phần và kết quả mong đợi

> **Ghi chú minh bạch từ giảng viên:** Trong bản trích xuất nguồn được cung cấp, một số đoạn code của Chương 8 bị cắt khuyết ở lề phải hoặc chỉ hiển thị một phần (như Fig. 8.7 `Card.java`, Fig. 8.12 `MemberAccessTest`, Fig. 8.25 `Records.java`). Dưới đây, tôi trích xuất nguyên vẹn phần hiển thị từ giáo trình ở **Ví dụ 5.1**, và biên soạn **Ví dụ 5.2** (hoàn chỉnh) dựa trên mô tả chi tiết của Mục 8.20.1 & 8.20.2 để sinh viên có thể biên dịch và chạy thử.

### 5.1. Ví dụ trích xuất từ Giáo trình: Định nghĩa `record` với Compact Constructor (Fig. 8.25 – Mục 8.20)
*Phần mã nguồn hiển thị được trong giáo trình:*
```java
// Fig. 8.25: Records.java
// Demonstrating an Employee record class.
record Employee(
    String first,
    String last,
    double salary,
    String department) {

    // compact constructor for validation
    Employee {
        if (salary < 0.0) {
            throw new IllegalArgumentException( // (Dòng báo lỗi trong sách bị cắt lề phải)
        }
    }
}
```
* **Giải thích từng phần (theo Mục 8.20):**
  * `record Employee(...)`: Khai báo một lớp bản ghi tên `Employee` với 4 thành phần dữ liệu. Trình biên dịch tự động tạo 4 trường `private final`, các phương thức truy xuất `first()`, `last()`, `salary()`, `department()`, cùng `toString()`, `equals()`, và `hashCode()`.
  * `Employee { ... }`: Đây là cú pháp **compact constructor** (hàm tạo rút gọn) đặc trưng của `record`. Nó không cần khai báo lại danh sách tham số mà chỉ chứa mã kiểm tra tính hợp lệ (`salary < 0.0`). Nếu không ném ngoại lệ, Java sẽ tự động gán các tham số vào các trường tương ứng ở cuối khối lệnh.

### 5.2. Ví dụ bổ sung hoàn chỉnh: Pattern Matching và Phân rã `record` trong `switch`
*(Code do giảng viên biên soạn hoàn chỉnh dựa trên mô tả của Fig. 8.26 & Fig. 8.27 – Mục 8.20.1, 8.20.2)*
```java
public class RecordPatternMatchingDemo {
    // Khai báo hai record class bất biến (Mục 8.20.1)
    record Rectangle(double length, double width) {}
    record Circle(double radius) {}

    public static void main(String[] args) {
        Rectangle r = new Rectangle(5.0, 4.0);
        Circle c = new Circle(10.0);

        System.out.printf("Rectangle r : %s%nperimeter: %.2f%n%n", r, getPerimeter(r));
        System.out.printf("Circle c : %s%nperimeter: %.2f%n", c, getPerimeter(c));
    }

    // Sử dụng Record Patterns trong biểu thức switch (Mục 8.20.2)
    public static double getPerimeter(Object shape) {
        return switch (shape) {
            case Rectangle(var length, var width) -> 2 * (length + width);
            case Circle(var radius) -> 2 * Math.PI * radius;
            default -> throw new IllegalArgumentException("Unrecognized shape type");
        };
    }
}
```
* **Giải thích từng phần:**
  * `System.out.printf("... %s ...", c)`: Khi truyền đối tượng `record` vào `%s`, Java ngầm định gọi phương thức `toString()` do trình biên dịch tự sinh ra, cho định dạng chuẩn `Circle[radius=10.0]`.
  * `case Circle(var radius) -> 2 * Math.PI * radius;`: Sử dụng **record pattern** để phân rã (decompose) đối tượng `Circle`, lấy trực tiếp giá trị `radius` và tính chu vi bằng hằng số `Math.PI`.
  * `default -> throw new IllegalArgumentException(...)`: Xử lý an toàn nếu đối tượng truyền vào không thuộc các kiểu hình học đã định nghĩa.
* **Kết quả mong đợi (khớp với ảnh minh họa kết quả Fig. 8.26 trong giáo trình):**
  ```text
  Rectangle r : Rectangle[length=5.0, width=4.0]
  perimeter: 18.00

  Circle c : Circle[radius=10.0]
  perimeter: 62.83
  ```

---

## 6. Các lỗi phổ biến và cách tránh

1. **Gọi phương thức non-static từ phương thức `static` (như `main`) mà không có tham chiếu đối tượng [Giáo trình – Mục 8.2.5, 8.16]:**
   * *Lỗi:* Trong `main`, gọi trực tiếp một phương thức thực thể hoặc truy cập biến thực thể mà không thông qua tên đối tượng (ví dụ: gọi `getName()` thay vì `myAccount.getName()`), gây lỗi biên dịch.
   * *Cách tránh:* Nhớ rằng thành phần `static` thuộc về lớp, không gắn với đối tượng cụ thể nào. Muốn truy cập thành phần thực thể từ ngữ cảnh `static`, bắt buộc phải khởi tạo hoặc nhận vào một tham chiếu đối tượng.
2. **Truy cập trực tiếp thành phần `private` từ bên ngoài lớp [Giáo trình – Mục 8.8, Fig. 8.12]:**
   * *Lỗi:* Viết `time.minute = 15;` từ lớp khác khi `minute` được khai báo là `private`, dẫn đến lỗi biên dịch (`error: minute has private access`).
   * *Cách tránh:* Chỉ tương tác với dữ liệu `private` thông qua các phương thức `public` (*set* / *get*) mà lớp cung cấp.
3. **Khai báo kiểu trả về (kể cả `void`) cho Hàm tạo (Constructor) [Giáo trình – Mục 8.4.2]:**
   * *Lỗi:* Viết `public void Account(String name)`. Trình biên dịch sẽ coi đây là một phương thức thông thường trùng tên lớp chứ không phải hàm tạo, khiến việc khởi tạo đối tượng bằng `new Account("...")` báo lỗi.
   * *Cách tránh:* Không bao giờ ghi kiểu trả về (kể cả `void`) trước tên hàm tạo.
4. **Gọi hàm tạo mặc định không tham số sau khi đã tự viết hàm tạo có tham số [Giáo trình – Mục 8.11]:**
   * *Lỗi:* Sau khi thêm hàm tạo `public Account(String name)`, lại gọi `new Account()` ở lớp kiểm thử. Trình biên dịch không còn tự sinh hàm tạo mặc định nữa nên sẽ báo lỗi biên dịch.
   * *Cách tránh:* Nếu vẫn cần khởi tạo đối tượng rỗng, hãy chủ động khai báo thêm một hàm tạo không tham số (no-argument constructor) tường minh.
5. **Quên khởi tạo biến thực thể `final` [Giáo trình – Mục 8.18]:**
   * *Lỗi:* Khai báo `private final String face;` nhưng quên gán giá trị cho nó tại dòng khai báo hoặc trong **tất cả** các hàm tạo của lớp, gây lỗi biên dịch.
   * *Cách tránh:* Đảm bảo mọi biến `final` đều được gán giá trị đúng một lần ngay khi khai báo hoặc trong mọi nhánh hàm tạo của lớp.
6. **Gọi phương thức trên tham chiếu `null` (`NullPointerException`) [Giáo trình – Mục 8.6]:**
   * *Lỗi:* Tạo mảng đối tượng (ví dụ `Card[] deck = new Card[52];` — mặc định các phần tử là `null`) và gọi phương thức trên phần tử trước khi khởi tạo đối tượng cho từng phần tử đó.
   * *Cách tránh:* Luôn khởi tạo từng đối tượng trong mảng trước khi sử dụng và kiểm tra khác `null` trước khi gọi phương thức.
7. **Tự gán biến cho chính nó do quên từ khóa `this` (`x = x;`) [Giáo trình – Mục 8.9]:**
   * *Lỗi:* Trong hàm tạo hoặc phương thức *set* có tham số trùng tên biến thực thể, viết `name = name;` làm tham số tự gán cho chính nó, còn biến thực thể vẫn giữ giá trị `null`.
   * *Cách tránh:* Luôn viết `this.name = name;` khi tham số bị trùng tên (shadowing) với biến thực thể.

---

## 7. So sánh các công nghệ và phương pháp liên quan

### 7.1. Lớp truyền thống (`class`) vs. Lớp bản ghi (`record`) [Giáo trình – Mục 8.2, 8.18, 8.20]

| Tiêu chí so sánh | Lớp thông thường (`class`) | Lớp bản ghi (`record` – Java 16+) |
| :--- | :--- | :--- |
| **Mục đích thiết kế** | Mô hình hóa thực thể có trạng thái thay đổi linh hoạt, nghiệp vụ phức tạp. | Tạo đối tượng chứa dữ liệu **bất biến (immutable data carriers)** ngắn gọn. |
| **Tính bất biến của dữ liệu** | Mặc định có thể thay đổi (mutable), trừ khi tự thêm từ khóa `final` cho từng trường. | Mặc định **bất biến hoàn toàn** (mọi thành phần đều ngầm định là `private final`). |
| **Mã nguồn khuôn mẫu (Boilerplate)** | Lập trình viên phải tự viết hàm tạo, các hàm *get*, `toString()`, `equals()`, `hashCode()`. | Trình biên dịch **tự động sinh** toàn bộ hàm tạo, accessor, `toString()`, `equals()`, `hashCode()`. |
| **Hỗ trợ Pattern Matching** | Hỗ trợ khớp kiểu cơ bản trong `switch`. | Hỗ trợ **phân rã trực tiếp (decomposing)** các thành phần dữ liệu trong `switch` (Mục 8.20.2). |

### 7.2. Kế thừa (`is-a` relationship) vs. Hợp thành (`has-a` relationship) [Giáo trình – Mục 8.13 & Tổng quan Chương 9]

| Tiêu chí so sánh | Hợp thành (Composition – *has-a*) | Kế thừa (Inheritance – *is-a*) |
| :--- | :--- | :--- |
| **Cơ chế hoạt động** | Một lớp chứa tham chiếu tới đối tượng của lớp khác làm biến thực thể (ví dụ: `Employee` có `Date`). | Một lớp con mở rộng từ lớp cha để tái sử dụng thuộc tính và hành vi (ví dụ: `SalariedEmployee` là một `Employee`). |
| **Mức độ gắn kết** | Gắn kết lỏng (loose coupling), dễ dàng thay đổi thành phần bên trong mà không phá vỡ cấu trúc. | Gắn kết chặt (tight coupling), thay đổi ở lớp cha có thể ảnh hưởng trực tiếp tới lớp con. |

---

## 8. 10 Câu hỏi ôn tập kèm đáp án

1. **Câu hỏi:** Tại sao các biến thực thể (instance variables) của một lớp thường được khai báo với mức truy cập `private` thay vì `public`?
   * **Đáp án:** Để thực hiện tính che giấu thông tin (information hiding), ngăn chặn mã khách (client code) sửa đổi dữ liệu tùy tiện làm sai lệch trạng thái đối tượng, đồng thời buộc mọi thay đổi phải đi qua các phương thức `public` (*set*) có kiểm tra tính hợp lệ (data validation) (Mục 8.2.6, 8.8, 8.12).

2. **Câu hỏi:** Điều gì xảy ra nếu một lớp không khai báo bất kỳ hàm tạo (constructor) nào? Và điều gì xảy ra nếu lớp đó đã khai báo một hàm tạo có 1 tham số?
   * **Đáp án:** Nếu không khai báo hàm tạo nào, trình biên dịch tự động tạo một hàm tạo mặc định (default constructor) không tham số. Nếu lớp đã khai báo một hàm tạo có 1 tham số, trình biên dịch sẽ **không** tạo hàm tạo mặc định nữa (Mục 8.4.2, 8.11).

3. **Câu hỏi:** Nêu 3 công dụng chính của từ khóa `this` được trình bày trong Chương 8.
   * **Đáp án:** (1) Phân biệt biến thực thể với tham số hoặc biến cục bộ trùng tên (shadowing); (2) Gọi tường minh các thành phần thực thể của đối tượng hiện tại; (3) Ủy quyền (delegate) từ hàm tạo này sang hàm tạo khác trong cùng một lớp bằng cú pháp `this(...)` (Mục 8.2.1, 8.9, 8.10).

4. **Câu hỏi:** Tại sao không thể sử dụng từ khóa `this` bên trong một phương thức `static`?
   * **Đáp án:** Vì phương thức `static` gắn với bản thân lớp chứ không gắn với một đối tượng (instance) cụ thể nào, nên không tồn tại tham chiếu "đối tượng hiện tại" để `this` trỏ tới (Mục 8.9, 8.16).

5. **Câu hỏi:** Mối quan hệ hợp thành (composition) là gì? Hãy nêu ví dụ minh họa trong giáo trình.
   * **Đáp án:** Composition (quan hệ *has-a*) là việc một lớp chứa các tham chiếu tới đối tượng của các lớp khác làm thành phần của nó. Ví dụ trong giáo trình: lớp `Employee` chứa hai tham chiếu tới đối tượng của lớp `Date` là `birthDate` và `hireDate` (Mục 8.13).

6. **Câu hỏi:** Trong Java, kiểu liệt kê (`enum`) có thể chứa hàm tạo (constructor), biến thực thể và phương thức hay không? Mỗi hằng số trong `enum` thực chất là gì?
   * **Đáp án:** Có. Giống như lớp, `enum` là kiểu tham chiếu có thể chứa biến thực thể, hàm tạo và phương thức. Mỗi hằng số trong `enum` thực chất là một đối tượng của kiểu `enum` đó với bản sao biến thực thể riêng (Mục 8.14).

7. **Câu hỏi:** Phương thức tĩnh nào được trình biên dịch tự động tạo ra cho mọi kiểu `enum` để lấy danh sách các hằng số theo đúng thứ tự khai báo?
   * **Đáp án:** Phương thức `values()`, trả về một mảng chứa tất cả các hằng số của `enum` theo đúng thứ tự khai báo (Mục 8.14).

8. **Câu hỏi:** Khi nào một đối tượng trong Java trở thành đối tượng đủ điều kiện để Bộ thu gom rác (Garbage Collector) thu hồi bộ nhớ?
   * **Đáp án:** Khi không còn bất kỳ biến tham chiếu nào trong chương trình trỏ tới đối tượng đó nữa (Mục 8.15, 8.16).

9. **Câu hỏi:** Hai hình thức khai báo `static import` trong Java là gì và mục đích của chúng ra sao?
   * **Đáp án:** Gồm *SingleStaticImportDeclaration* (nhập một thành phần tĩnh cụ thể) và *StaticImportOnDemandDeclaration* (nhập toàn bộ thành phần tĩnh của một lớp bằng dấu `*`). Mục đích là giúp gọi các thành phần tĩnh bằng tên ngắn gọn mà không cần tiền tố `TênLớp.` (Mục 8.17).

10. **Câu hỏi:** Compact constructor (hàm tạo rút gọn) trong lớp `record` khác gì với hàm tạo thông thường và thường dùng để làm gì?
    * **Đáp án:** Compact constructor không cần viết lại danh sách tham số trong ngoặc đơn và không cần tự viết các câu lệnh gán biến thực thể ở cuối. Nó thường dùng để viết mã kiểm tra tính hợp lệ của dữ liệu đầu vào (data validation) trước khi trình biên dịch tự động gán giá trị (Mục 8.20).

---

## 9. 5 Bài tập thực hành tăng dần độ khó

* **Bài 1 (Mức độ Dễ – Đóng gói & Hàm tạo cơ bản):**
  Xây dựng lớp `Book` với các biến thực thể `private`: `title` (`String`), `author` (`String`), và `price` (`BigDecimal`). Viết hàm tạo 3 tham số và các phương thức *set*/*get*. Trong hàm tạo và `setPrice`, kiểm tra nếu `price` nhỏ hơn `BigDecimal.ZERO` thì giữ nguyên hoặc ném ngoại lệ `IllegalArgumentException`. Viết lớp `BookTest` để kiểm thử.

* **Bài 2 (Mức độ Trung bình – Nạp chồng hàm tạo & Ủy quyền với `this`):**
  Xây dựng lớp `Rectangle` biểu diễn hình chữ nhật với hai thuộc tính `length` và `width` (kiểu `double`, mặc định là `1.0`). Cung cấp 3 hàm tạo nạp chồng: không tham số, 1 tham số (hình vuông), và 2 tham số. Sử dụng kỹ thuật ủy quyền `this(...)` để dồn logic xác thực (`0.0 < value < 20.0`, nếu sai ném `IllegalArgumentException`) về một hàm tạo duy nhất. Viết thêm phương thức tính chu vi và diện tích.

* **Bài 3 (Mức độ Trung bình Khá – Composition & `static` members):**
  Tạo lớp `Author` (`name`, `email`) và lớp `Article` sử dụng **Composition** để chứa một đối tượng `Author` làm tác giả. Bổ sung một biến `private static int totalArticles` trong lớp `Article` để tự động đếm tổng số bài báo đã được khởi tạo trong hệ thống, kèm theo phương thức `public static int getTotalArticles()`.

* **Bài 4 (Mức độ Khá – Kiểu liệt kê `enum` có tham số & `EnumSet`):**
  Tạo kiểu `enum` tên `TrafficLight` gồm 3 hằng số `RED(30)`, `GREEN(45)`, `YELLOW(5)` với biến thực thể `private final int duration` lưu thời gian đèn sáng (giây). Viết chương trình sử dụng `TrafficLight.values()` và `EnumSet.range(...)` để in ra danh sách các trạng thái đèn cùng thời gian tương ứng.

* **Bài 5 (Mức độ Nâng cao – `record` Classes & Pattern Matching `switch`):**
  Khai báo 3 lớp `record` biểu diễn các giao dịch tài chính: `Deposit(double amount)`, `Withdrawal(double amount)`, và `Transfer(double amount, String targetAccount)`. Sử dụng **compact constructor** trong mỗi `record` để đảm bảo `amount > 0`. Viết một phương thức `processTransaction(Object tx)` sử dụng biểu thức `switch` kết hợp **record patterns** (Mục 8.20.2) để phân rã đối tượng và trả về chuỗi mô tả chi tiết giao dịch.

---

## 10. Mini Project: Hệ Thống Mô Hình Hóa Quản Lý Thư Viện Số (Digital Library Modeling System)

### 10.1. Bối cảnh & Yêu cầu bài toán
Xây dựng một ứng dụng mô phỏng hoạt động quản lý sách và giao dịch mượn/trả tại một thư viện số, áp dụng toàn diện tư duy thiết kế hướng đối tượng của Chương 8:
1. **Kiểu liệt kê `BookCategory` (`enum` – Mục 8.14):** Định nghĩa các thể loại sách (`COMPUTER_SCIENCE`, `ARTIFICIAL_INTELLIGENCE`, `MATHEMATICS`, `LITERATURE`) kèm theo mã kệ sách (shelf code) và mức phí phạt trễ hạn mỗi ngày (`BigDecimal`).
2. **Lớp `LibraryBook` (Đóng gói, `final`, `static` – Mục 8.2, 8.16, 8.18):** Lưu trữ mã ISBN (`private final String`), tên sách (`private final String`), thể loại (`BookCategory`), trạng thái đã mượn hay chưa (`private boolean isBorrowed`), và biến tĩnh `totalBooksCreated` đếm tổng số đầu sách.
3. **Lớp `LoanRecord` (Composition – Mục 8.13):** Sử dụng quan hệ *has-a* để kết nối đối tượng `LibraryBook` với tên độc giả (`String borrowerName`) và ngày mượn (`java.time.LocalDate` – kiến thức Chương 5).
4. **Xử lý sự kiện giao dịch bằng `record` & Pattern Matching `switch` (Mục 8.20):** Sử dụng các `record` bất biến (`BorrowAction`, `ReturnAction`) và biểu thức `switch` phân rã `record` để thực thi và ghi nhận nhật ký hoạt động của thư viện.

### 10.2. Kiến trúc hệ thống (Mermaid Class Diagram)

```mermaid
classDiagram
    class BookCategory {
        <<enumeration>>
        COMPUTER_SCIENCE
        ARTIFICIAL_INTELLIGENCE
        MATHEMATICS
        LITERATURE
        -shelfCode : String
        -lateFeePerDay : BigDecimal
        +getShelfCode() : String
        +getLateFeePerDay() : BigDecimal
    }

    class LibraryBook {
        -isbn : String
        -title : String
        -category : BookCategory
        -borrowed : boolean
        -totalBooksCreated : int$
        +LibraryBook(isbn : String, title : String, category : BookCategory)
        +borrowBook() : void
        +returnBook() : void
        +getTotalBooksCreated() : int$
        +toString() : String
    }

    class LoanRecord {
        -book : LibraryBook
        -borrowerName : String
        -borrowDate : LocalDate
        +LoanRecord(book : LibraryBook, borrowerName : String, borrowDate : LocalDate)
        +toString() : String
    }

    LibraryBook --> BookCategory : has-a (Composition)
    LoanRecord --> LibraryBook : has-a (Composition)
```

### 10.3. Khung sườn gợi ý triển khai (Java)
```java
import java.math.BigDecimal;
import java.time.LocalDate;

// 1. Enum với tham số và phương thức (Mục 8.14)
enum BookCategory {
    COMPUTER_SCIENCE("CS-01", new BigDecimal("5000")),
    ARTIFICIAL_INTELLIGENCE("AI-02", new BigDecimal("7000")),
    MATHEMATICS("MA-03", new BigDecimal("4000"));

    private final String shelfCode;
    private final BigDecimal lateFeePerDay;

    BookCategory(String shelfCode, BigDecimal lateFeePerDay) {
        this.shelfCode = shelfCode;
        this.lateFeePerDay = lateFeePerDay;
    }

    public String getShelfCode() { return shelfCode; }
    public BigDecimal getLateFeePerDay() { return lateFeePerDay; }
}

// 2. Lớp tùy chỉnh áp dụng final, static, validation và exception (Mục 8.4, 8.16, 8.18)
class LibraryBook {
    private final String isbn;
    private final String title;
    private final BookCategory category;
    private boolean borrowed;
    private static int totalBooksCreated = 0;

    public LibraryBook(String isbn, String title, BookCategory category) {
        if (isbn == null || isbn.isBlank() || title == null || title.isBlank()) {
            throw new IllegalArgumentException("ISBN và tên sách không được để trống");
        }
        this.isbn = isbn;
        this.title = title;
        this.category = category;
        this.borrowed = false;
        totalBooksCreated++;
    }

    public void borrowBook() {
        if (borrowed) {
            throw new IllegalStateException("Sách '" + title + "' hiện đã có người mượn!");
        }
        borrowed = true;
    }

    public void returnBook() {
        borrowed = false;
    }

    public String getTitle() { return title; }
    public boolean isBorrowed() { return borrowed; }
    public static int getTotalBooksCreated() { return totalBooksCreated; }

    @Override
    public String toString() {
        return String.format("[%s] %s (Kệ: %s - Trạng thái: %s)",
            isbn, title, category.getShelfCode(), borrowed ? "Đang mượn" : "Sẵn sàng");
    }
}

// 3. Composition: LoanRecord chứa tham chiếu tới LibraryBook (Mục 8.13)
class LoanRecord {
    private final LibraryBook book;
    private final String borrowerName;
    private final LocalDate borrowDate;

    public LoanRecord(LibraryBook book, String borrowerName, LocalDate borrowDate) {
        if (book == null || borrowerName == null || borrowerName.isBlank()) {
            throw new IllegalArgumentException("Thông tin phiếu mượn không hợp lệ");
        }
        this.book = book;
        this.borrowerName = borrowerName;
        this.borrowDate = borrowDate;
    }

    @Override
    public String toString() {
        return String.format("Phiếu mượn: Độc giả '%s' mượn cuốn '%s' vào ngày %s",
            borrowerName, book.getTitle(), borrowDate);
    }
}

// 4. Lớp điều khiển (Driver Class) sử dụng Record & Pattern Matching Switch (Mục 8.20)
public class DigitalLibraryApp {
    record BorrowEvent(LibraryBook book, String studentName) {}
    record ReturnEvent(LibraryBook book) {}

    public static void main(String[] args) {
        LibraryBook book1 = new LibraryBook("978-013", "Java for Programmers with GenAI", BookCategory.ARTIFICIAL_INTELLIGENCE);
        LibraryBook book2 = new LibraryBook("978-014", "Clean Software Architecture", BookCategory.COMPUTER_SCIENCE);

        System.out.println("Tổng số sách khởi tạo: " + LibraryBook.getTotalBooksCreated());
        System.out.println(book1);

        // Xử lý sự kiện bằng Pattern Matching Switch
        handleLibraryEvent(new BorrowEvent(book1, "Trần Minh Khoa"));
        System.out.println("Sau giao dịch: " + book1);

        handleLibraryEvent(new ReturnEvent(book1));
        System.out.println("Sau khi trả: " + book1);
    }

    public static void handleLibraryEvent(Object event) {
        String log = switch (event) {
            case BorrowEvent(var book, var student) -> {
                book.borrowBook();
                LoanRecord record = new LoanRecord(book, student, LocalDate.now());
                yield "THÀNH CÔNG -> " + record;
            }
            case ReturnEvent(var book) -> {
                book.returnBook();
                yield "THÀNH CÔNG -> Đã tiếp nhận trả sách: " + book.getTitle();
            }
            default -> throw new IllegalArgumentException("Sự kiện thư viện không được hỗ trợ!");
        };
        System.out.println(log);
    }
}
```

### 10.4. Tiêu chí đánh giá Mini Project
* **Thiết kế hướng đối tượng & Đóng gói (35%):** Khai báo đúng phạm vi truy cập (`private`, `public`, `static`, `final`), không để lộ biến thực thể ra bên ngoài.
* **Áp dụng đúng kiến thức Chương 8 (35%):** Thể hiện rõ quan hệ Composition (*has-a*), sử dụng hiệu quả `enum` có tham số, `record` và biểu thức `switch` phân rã `record`.
* **Xác thực dữ liệu & Xử lý ngoại lệ (20%):** Kiểm tra dữ liệu đầu vào trong hàm tạo và phương thức biến đổi, ném đúng ngoại lệ (`IllegalArgumentException`, `IllegalStateException`) và bắt ngoại lệ an toàn ở lớp điều khiển.
* **Tính rõ ràng của mã nguồn & Kết quả chạy (10%):** Đặt tên biến/phương thức theo chuẩn quy ước của Java, kết quả hiển thị đầy đủ, mạch lạc.