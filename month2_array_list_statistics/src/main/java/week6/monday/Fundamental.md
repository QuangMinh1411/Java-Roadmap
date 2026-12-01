# Chương 3: Các cấu trúc lập trình cơ bản trong Java (Fundamental Programming Structures in Java)

> **Lưu ý từ giảng viên về tài liệu nguồn:**
> Tài liệu này được biên soạn dựa trên **Chương 3** của cuốn sách *Core Java, Volume I* (phiên bản cập nhật tính năng Java hiện đại như phương thức `void main()`, lớp `IO`, từ khóa `var`, `switch` dạng biểu thức mũi tên `->`). Các trích dẫn mục (Section) và mã nguồn (Listing) đều bám sát giáo trình. Những phần phân tích chuyên sâu, bài tập và dự án thực hành được tách biệt rõ ràng dưới nhãn **[Kiến thức bổ sung của giảng viên]**.
> *Về hình ảnh trong tài liệu nguồn:* Một số biểu tượng trang giấy hoặc dấu chấm than trong nguồn là các biểu tượng trang trí/lưu ý (Note/Caution icons) không chứa nội dung kỹ thuật. Các lưu đồ thuật toán (Flowcharts) như Hình 3.7, 3.8, 3.12, 3.13 đều đọc rõ và đã được chuyển thể sang sơ đồ Mermaid bên dưới. Số trang vật lý không hiển thị trong bản trích xuất nên việc dẫn nguồn sẽ thực hiện chính xác theo **số mục (Section)** và **số hiệu Listing/Table/Figure**.

---

## 1. Mục tiêu học tập và các kiến thức tiên quyết

### 1.1. Kiến thức tiên quyết (Prerequisites) — [Theo Giáo trình, Mở đầu Chương 3]
* Đã cài đặt thành công bộ phát triển Java (JDK - Java Development Kit) trên hệ thống (được hướng dẫn ở Chương 2).
* Đã biết cách biên dịch và chạy thành công chương trình mẫu cơ bản từ Chương 2.

### 1.2. Mục tiêu học tập (Learning Objectives) — [Theo Giáo trình & Tổng hợp giảng viên]
Sau khi hoàn thành chương này, sinh viên có khả năng:
1. Hiểu được cấu trúc tối giản của một chương trình Java hiện đại, quy tắc đặt tên (naming conventions) và cách viết chú thích (comments) **[Mục 3.1]**.
2. Phân biệt và sử dụng chính xác 8 kiểu dữ liệu nguyên thủy (primitive types) của Java **[Mục 3.3]**.
3. Khai báo, khởi tạo biến (variables), hằng số (constants) và kiểu liệt kê (enumerated types) **[Mục 3.4]**.
4. Sử dụng thành thạo các toán tử số học, toán tử quan hệ, toán tử logic và thư viện toán học `Math` **[Mục 3.5]**.
5. Thao tác với chuỗi ký tự (Strings), phân biệt phương thức tĩnh (static methods) và phương thức thực thể (instance methods) **[Mục 3.6]**.
6. Thực hiện nhập/xuất dữ liệu qua bảng điều khiển (console I/O) và định dạng chuỗi xuất **[Mục 3.6 - 3.7]**.
7. Kiểm soát luồng thực thi chương trình (control flow) thông qua cấu trúc rẽ nhánh (`if/else`, `switch`) và vòng lặp (`while`, `do/while`, `for`, `for-each`) **[Mục 3.8, 3.10.3]**.
8. Xử lý số học độ chính xác tùy ý với `BigInteger` và `BigDecimal` **[Mục 3.9]**.
9. Khai báo, khởi tạo và thao tác trên mảng một chiều và mảng đa chiều (arrays) **[Mục 3.10]**.

---

## 2. Các khái niệm quan trọng và định nghĩa chính xác

* **Lớp (Class) [Mục 3.1]:** Là bộ chứa logic chương trình (container for program logic) định nghĩa hành vi của một ứng dụng. Trong Java, mọi thành phần của chương trình đều nằm bên trong một lớp.
* **Ngôn ngữ định kiểu mạnh (Strongly Typed Language) [Mục 3.3]:** Là ngôn ngữ bắt buộc mọi biến đều phải có một kiểu dữ liệu được khai báo rõ ràng (hoặc được suy luận kiểu tĩnh tại thời điểm biên dịch).
* **Kiểu nguyên thủy (Primitive Types) [Mục 3.3]:** Java có đúng 8 kiểu dữ liệu nguyên thủy: 4 kiểu số nguyên (`byte`, `short`, `int`, `long`), 2 kiểu số thực dấu phẩy động (`float`, `double`), 1 kiểu ký tự (`char`), và 1 kiểu luận lý (`boolean`). *Lưu ý: Các lớp số lớn như `BigInteger` là đối tượng (objects), không phải kiểu nguyên thủy.*
* **Biến (Variable) và Hằng số (Constant) [Mục 3.4]:** Biến dùng để lưu trữ giá trị có thể thay đổi; hằng số là biến có giá trị không thay đổi sau khi gán, được khai báo bằng từ khóa `final`.
* **Kiểu liệt kê (Enumerated Type - `enum`) [Mục 3.4.4]:** Kiểu dữ liệu tự định nghĩa chứa một tập hợp hữu hạn các giá trị được đặt tên, giúp tránh lỗi khi biến nhận giá trị nằm ngoài tập cho phép (ngoài các giá trị liệt kê, biến kiểu `enum` chỉ có thể nhận giá trị đặc biệt `null`).
* **Chuỗi (String) [Mục 3.6]:** Về mặt khái niệm, chuỗi trong Java là một dãy các ký tự Unicode (sequences of Unicode characters).
* **Phạm vi khối (Block Scope) [Mục 3.8.1]:** Một khối (block hay compound statement) gồm nhiều câu lệnh Java bao bọc bởi cặp dấu ngoặc nhọn `{ }`. Khối xác định phạm vi tồn tại (scope) của các biến khai báo bên trong nó.
* **Mảng (Array) [Mục 3.10]:** Cấu trúc dữ liệu lưu trữ một dãy các giá trị có cùng kiểu dữ liệu.

---

## 3. Giải thích nguyên lý hoạt động từng bước

### 3.1. Cơ chế biên dịch và thực thi chương trình tối giản [Mục 3.1]
1. **Tổ chức tệp nguồn:** Mã nguồn được lưu trong tệp có đuôi `.java` (ví dụ `FirstSample.java`). Trình biên dịch ngầm định đặt phương thức `main` vào bên trong một lớp có tên trùng với tên tệp (không tính phần mở rộng).
2. **Điểm khởi đầu (Entry point):** Máy ảo Java (JVM) tìm phương thức `void main()` để bắt đầu thực thi.
3. **Gọi phương thức xuất:** Bên trong `main()`, lệnh `IO.println(...)` gọi phương thức `println` được định nghĩa trong lớp `IO` để in thông điệp ra màn hình console.
4. **Xử lý khoảng trắng và chú thích:** Trình biên dịch bỏ qua khoảng trắng (whitespace) nên phong cách đặt dấu ngoặc nhọn (như kiểu *Kernighan & Ritchie*) không ảnh hưởng đến mã máy. Các chú thích (`//`, `/* */`, `/** */`) cũng bị bỏ qua khi biên dịch.

### 3.2. Cơ chế khai báo, khởi tạo và suy luận kiểu biến [Mục 3.4.1 - 3.4.2]
1. **Khai báo (Declaration):** Cấp phát định danh gắn với kiểu dữ liệu (ví dụ: `int vacationDays;`).
2. **Khởi tạo bắt buộc (Explicit Initialization):** Java **không** tự động khởi tạo giá trị mặc định cho biến cục bộ (local variables). Trình biên dịch sẽ báo lỗi ngay lập tức nếu cố tình đọc giá trị của một biến chưa được gán giá trị.
3. **Suy luận kiểu cục bộ (Local Variable Type Inference):** Khi sử dụng từ khóa `var` (ví dụ `var vacationDays = 12;`), trình biên dịch tự động suy luận kiểu dữ liệu của biến dựa vào giá trị khởi tạo bên phải dấu `=`.

### 3.3. Cơ chế chia số học và xử lý ngoại lệ [Mục 3.5.1]
* Toán tử `/` thực hiện **phép chia nguyên (integer division)** nếu cả hai toán hạng đều là số nguyên (ví dụ `15 / 2` cho kết quả `7`, phần dư lấy qua toán tử `%` là `1`).
* Nếu một trong hai toán hạng là số thực dấu phẩy động, `/` thực hiện **phép chia số thực (floating-point division)**.
* **Khi chia cho `0`:** Chia số nguyên cho `0` sẽ phát sinh ngoại lệ (exception) làm dừng chương trình; chia số thực cho `0` trả về giá trị vô cực (`Infinity`) hoặc `NaN` (Not a Number).

### 3.4. Cơ chế vận hành mảng và vòng lặp Enhanced `for` [Mục 3.10.1, 3.10.3]
1. **Hai bước tạo mảng:** Khai báo `int[] a;` chỉ tạo ra biến tham chiếu `a` mà chưa cấp phát bộ nhớ chứa dữ liệu. Toán tử `new int[100]` mới thực sự cấp phát vùng nhớ chứa 100 phần tử trên Heap.
2. **Vòng lặp `for-each`:** Với cú pháp `for (variable : collection)`, Java tự động duyệt tuần tự qua từng phần tử của mảng (hoặc đối tượng triển khai giao diện `Iterable`), gán giá trị từng phần tử vào `variable` rồi thực thi thân vòng lặp mà không cần quản lý biến chỉ số (index).

---

## 4. Thuật toán, kiến trúc, bảng và sơ đồ quan trọng

### 4.1. Bảng các kiểu dữ liệu số nguyên trong Java [Theo Giáo trình - Table 3.1, Mục 3.3.1]

| Kiểu dữ liệu (Type) | Kích thước lưu trữ (Storage Requirement) | Miền giá trị bao gồm hai đầu mút (Range - Inclusive) |
| :--- | :--- | :--- |
| `byte` | 1 byte | $-128$ đến $127$ |
| `short` | 2 bytes | $-32,768$ đến $32,767$ |
| `int` | 4 bytes | $-2,147,483,648$ đến $2,147,483,647$ (hơn 2 tỷ một chút) |
| `long` | 8 bytes | *(Ghi chú: Phần trích xuất bị ngắt ở dòng `int`, theo chuẩn Java là $-2^{63}$ đến $2^{63}-1$)* |

### 4.2. Sơ đồ lưu đồ thuật toán các cấu trúc điều khiển (Chuyển thể từ Giáo trình sang Mermaid)

#### A. Lưu đồ câu lệnh `if` và `if / else` [Theo Hình 3.7 và Hình 3.8, Mục 3.8.2]
```mermaid
flowchart TD
    subgraph Hinh_3_7 ["Hình 3.7: Cấu trúc if đơn"]
        A1((Bắt đầu)) --> B1{"yourSales >= target"}
        B1 -- "YES" --> C1["performance = 'Satisfactory'"]
        C1 --> D1["bonus = 100"]
        D1 --> E1((Kết thúc))
        B1 -- "NO" --> E1
    end

    subgraph Hinh_3_8 ["Hình 3.8: Cấu trúc if / else"]
        A2((Bắt đầu)) --> B2{"yourSales >= target"}
        B2 -- "YES" --> C2["performance = 'Satisfactory'"]
        C2 --> D2["bonus = 100 + 0.01 * (yourSales - target)"]
        D2 --> E2((Kết thúc))
        B2 -- "NO" --> F2["performance = 'Unsatisfactory'"]
        F2 --> G2["bonus = 0"]
        G2 --> E2
    end
```

#### B. Lưu đồ vòng lặp xác định `for` [Theo Hình 3.12, Mục 3.8.4]
```mermaid
flowchart TD
    Start((Bắt đầu)) --> Init["i = 1"]
    Init --> Cond{"i <= 10"}
    Cond -- "YES" --> Body[/"Print i"/]
    Body --> Update["i++"]
    Update --> Cond
    Cond -- "NO" --> End((Kết thúc))
```

#### C. Lưu đồ cấu trúc rẽ nhánh nhiều lựa chọn `switch` [Theo Hình 3.13, Mục 3.8.5]
```mermaid
flowchart TD
    Start((Bắt đầu)) --> C1{"choice == 1"}
    C1 -- "YES" --> A1["Xử lý nhánh 1 (...)"] --> End((Kết thúc))
    C1 -- "NO" --> C2{"choice == 2"}
    C2 -- "YES" --> A2["Xử lý nhánh 2 (...)"] --> End
    C2 -- "NO" --> C3{"choice == 3"}
    C3 -- "YES" --> A3["Xử lý nhánh 3 (...)"] --> End
    C3 -- "NO" --> C4{"choice == 4"}
    C4 -- "YES" --> A4["Xử lý nhánh 4 (...)"] --> End
    C4 -- "NO" --> Def["(default)<br/>bad input"] --> End
```

### 4.3. Sơ đồ kiến trúc quản lý chuỗi bất biến (String Immutability) trong bộ nhớ [Kiến thức bổ sung minh họa Mục 3.6.9]
```mermaid
flowchart LR
    subgraph Heap_Memory ["Bộ nhớ Heap (String Pool / Objects)"]
        S1["Đối tượng String 1: 'Hello'"]
        S2["Đối tượng String 2: ' World'"]
        S3["Đối tượng String 3: 'Hello World' (Mới tạo)"]
    end

    Var["Biến tham chiếu str"] -. "1. Ban đầu trỏ tới" .-> S1
    Var == "2. Sau phép nối chuỗi (+)" ==> S3
    S1 -. "Bị bỏ rơi (chờ Garbage Collector)" .-> GC((Thu hồi rác))
```

---

## 5. Ví dụ code có giải thích từng phần và kết quả mong đợi

### Ví dụ 1: Chương trình Java cơ bản và chú thích tài liệu [Listing 3.1 - `FirstSample.java`, Mục 3.1]
```java
/**
 * This is the first sample program in Core Java Chapter 3
 */
void main() {
    IO.println("We will not use 'Hello, World!'");
}
```
* **Giải thích từng phần:**
  * Dòng 1–3: Khối chú thích tài liệu (`/** ... */`) dùng để sinh tài liệu tự động (Javadoc).
  * Dòng 4: Khai báo phương thức `void main()` sử dụng phong cách dấu ngoặc nhọn K&R (dấu `{` mở ngay trên cùng dòng khai báo).
  * Dòng 5: Gọi phương thức `println` của lớp `IO` để xuất chuỗi ký tự nằm trong cặp nháy kép `"..."` ra màn hình console.
* **Kết quả mong đợi:**
  ```text
  We will not use 'Hello, World!'
  ```

### Ví dụ 2: Nhập dữ liệu từ Console và ép kiểu [Listing 3.2 - `InputDemo.java`, Mục 3.7]
*(Lưu ý: Dòng 12 trong bản trích xuất nguồn bị cắt khuyết ở cuối `(ag`, phần hoàn chỉnh theo văn bản mô tả của sách là `(age + 1) + ".")`)*
```java
/**
 * This program demonstrates console input.
 */
void main() {
    // get first input
    String name = IO.readln("What is your name? ");

    // get second input
    int age = Integer.parseInt(IO.readln("How old are you? "));

    // display output on console
    IO.println("Hello, " + name + ". Next year, you'll be " + (age + 1) + ".");
}
```
* **Giải thích từng phần:**
  * Dòng 6: `IO.readln("...")` hiển thị lời nhắc và đọc toàn bộ dòng văn bản người dùng nhập vào dưới dạng đối tượng `String`.
  * Dòng 9: Vì `IO.readln` luôn trả về `String`, ta phải dùng phương thức tĩnh `Integer.parseInt(...)` để chuyển đổi chuỗi số sang kiểu nguyên thủy `int`.
  * Dòng 12: Toán tử `+` thực hiện nối chuỗi (string concatenation). Biểu thức `(age + 1)` được đặt trong ngoặc để thực hiện phép cộng số học trước khi nối thành chuỗi.
* **Kết quả mong đợi (theo ví dụ trong giáo trình với tên `Cay` và tuổi `64`):**
  ```text
  What is your name? Cay
  How old are you? 64
  Hello, Cay. Next year, you'll be 65.
  ```

---

## 6. Các lỗi phổ biến và cách tránh

1. **Lồng nhau các khối chú thích `/* ... */` [Mục 3.1 - Caution]:**
   * *Lỗi:* Dùng `/* ... */` để vô hiệu hóa (comment out) một đoạn code mà bên trong đoạn code đó đã chứa sẵn ký tự đóng `*/`. Trình biên dịch sẽ kết thúc chú thích sớm tại dấu `*/` đầu tiên và báo lỗi cú pháp ở phần còn lại.
   * *Cách tránh:* Sử dụng chú thích từng dòng `//` khi muốn tạm thời vô hiệu hóa các khối code lớn (hoặc dùng phím tắt của IDE).
2. **Sử dụng biến cục bộ chưa khởi tạo [Mục 3.4.2]:**
   * *Lỗi:* Khai báo `int vacationDays;` rồi in ngay `IO.println(vacationDays);`. Trình biên dịch Java báo lỗi biên dịch (compile-time error).
   * *Cách tránh:* Luôn khởi tạo giá trị ngay lúc khai báo hoặc đảm bảo mọi nhánh logic đều gán giá trị cho biến trước khi biến được đọc.
3. **Dùng từ khóa `const` để khai báo hằng số [Mục 3.4.3 - Note]:**
   * *Lỗi:* Lập trình viên chuyển từ C/C++/JavaScript sang thường gõ `const int MAX = 10;`. Trong Java, `const` là từ khóa dự trữ nhưng không được sử dụng.
   * *Cách tránh:* Luôn dùng từ khóa `final` (ví dụ: `final int MAX = 10;`).
4. **Khai báo biến trùng tên trong các khối lồng nhau [Mục 3.8.1]:**
   * *Lỗi:* Khai báo hai biến cùng tên ở khối bao ngoài và khối lồng bên trong (khác với C++, Java nghiêm cấm việc che khuất biến cục bộ này để tránh lỗi logic).
   * *Cách tránh:* Đặt tên biến phân biệt rõ ràng ở từng cấp độ khối lệnh.
5. **Sai số làm tròn số thực trong tính toán tài chính [Mục 3.3.2]:**
   * *Lỗi:* Dùng `double` hoặc `float` cho các phép tính tiền tệ cần độ chính xác tuyệt đối (ví dụ biểu diễn phân số $1/3$ hoặc $0.1$ trong hệ nhị phân gây sai số làm tròn).
   * *Cách tránh:* Sử dụng lớp `BigDecimal` trong gói `java.math` **[Mục 3.3.2 & 3.9]**.
6. **Lạm dụng phép nối chuỗi `+` trong vòng lặp [Mục 3.6.9]:**
   * *Lỗi:* Nối chuỗi liên tục bằng dấu `+` khi đọc từng từ từ tệp hoặc phím bấm. Mỗi lần nối sẽ tạo ra một đối tượng `String` mới trên bộ nhớ, gây tốn thời gian và lãng phí bộ nhớ.
   * *Cách tránh:* Sử dụng lớp `StringBuilder` để lắp ghép chuỗi hiệu quả.
7. **Lệ thuộc định dạng vùng (Locale) khi xuất/nhập số [Mục 3.7 - Caution]:**
   * *Lỗi:* `Integer.parseInt` và `Double.parseDouble` chỉ hiểu định dạng số theo chuẩn literal của Java (dùng dấu chấm `.` thập phân), có thể thất bại hoặc hiển thị sai kỳ vọng của người dùng ở các quốc gia dùng dấu phẩy `,`.
   * *Cách tránh:* Chỉ định rõ `Locale` khi định dạng xuất, ví dụ: `String.format(Locale.US, "%8.2f", x)`.

---

## 7. So sánh các công nghệ hoặc phương pháp liên quan

### 7.1. Phương thức tĩnh (Static Method) vs. Phương thức thực thể (Instance Method) [Theo Giáo trình - Mục 3.6.2]

| Tiêu chí | Phương thức tĩnh (`static`) | Phương thức thực thể (Instance) |
| :--- | :--- | :--- |
| **Cách gọi** | Gọi thông qua **Tên lớp** (`ClassName.method(...)`). | Gọi thông qua **Đối tượng/Giá trị cụ thể** (`object.method(...)`). |
| **Ví dụ trong sách** | `String.join(" / ", "S", "M", "L", "XL")` | `"Java".repeat(3)` |
| **Dữ liệu đầu vào** | Mọi thông tin cần thiết đều được truyền qua danh sách tham số trong ngoặc đơn. | Ngoài tham số trong ngoặc, phương thức còn tác động trực tiếp lên chính đối tượng đứng trước dấu chấm (như chuỗi `"Java"`). |

### 7.2. Cấu trúc `switch` mũi tên (Arrow Form) vs. `switch` cổ điển (Classic Form) [Theo Giáo trình - Mục 3.8.5]

| Tiêu chí | `switch` mũi tên (`case X ->`) | `switch` cổ điển (`case X:`) |
| :--- | :--- | :--- |
| **Phiên bản ra mắt** | Giới thiệu từ Java 14. | Hỗ trợ từ Java 1.0 (kế thừa từ ngôn ngữ C). |
| **Cơ chế trôi lệnh (Fall-through)** | **Không trôi lệnh.** Chỉ thực thi duy nhất nhánh khớp điều kiện rồi tự thoát khỏi `switch`. | **Có trôi lệnh mặc định.** Bắt buộc phải có câu lệnh `break;` ở cuối mỗi nhánh, nếu quên sẽ chạy xuyên sang các nhánh bên dưới. |
| **Tính gọn nhẹ** | Cú pháp hiện đại, an toàn, ít sinh lỗi logic. | Dài dòng hơn, dễ mắc lỗi quên `break;`. |

### 7.3. Kiểu nguyên thủy (`int`, `double`) vs. Lớp số lớn (`BigInteger`, `BigDecimal`) [Theo Giáo trình - Mục 3.3 & 3.9]

| Tiêu chí | Kiểu nguyên thủy (`int`, `long`, `double`) | Lớp số lớn (`BigInteger`, `BigDecimal`) |
| :--- | :--- | :--- |
| **Bản chất** | Kiểu dữ liệu cơ bản của ngôn ngữ. | Các lớp đối tượng thuộc gói `java.math`. |
| **Độ chính xác / Giới hạn** | Giới hạn cố định theo số byte (ví dụ `int` tối đa $\approx 2 \times 10^9$); số thực có sai số làm tròn nhị phân. | Số lượng chữ số dài tùy ý (arbitrary-precision), tính toán chính xác tuyệt đối. |
| **Toán tử sử dụng** | Dùng trực tiếp toán tử số học (`+`, `-`, `*`, `/`). | Phải gọi phương thức của đối tượng (như `.add()`, `.multiply()`). |

---

## 8. 10 câu hỏi ôn tập kèm đáp án

1. **Câu hỏi:** Tại sao Java được gọi là ngôn ngữ định kiểu mạnh (strongly typed language)? [Mục 3.3]
   * **Đáp án:** Vì mọi biến trong Java đều bắt buộc phải có một kiểu dữ liệu xác định được khai báo (hoặc suy luận rõ ràng bởi trình biên dịch).
2. **Câu hỏi:** Java có tổng cộng bao nhiêu kiểu dữ liệu nguyên thủy (primitive types)? Hãy liệt kê nhóm của chúng. [Mục 3.3]
   * **Đáp án:** Có 8 kiểu nguyên thủy: 4 kiểu số nguyên (`byte`, `short`, `int`, `long`), 2 kiểu số thực (`float`, `double`), 1 kiểu ký tự (`char`), và 1 kiểu luận lý (`boolean`).
3. **Câu hỏi:** Điều gì xảy ra nếu bạn khai báo `int x;` bên trong phương thức `main()` và in ra `IO.println(x);` mà chưa gán giá trị? [Mục 3.4.2]
   * **Đáp án:** Trình biên dịch Java sẽ báo lỗi biên dịch (compile-time error) vì biến cục bộ chưa được khởi tạo.
4. **Câu hỏi:** Từ khóa nào được dùng để khai báo hằng số trong Java: `const` hay `final`? [Mục 3.4.3]
   * **Đáp án:** Từ khóa `final`. (`const` là từ khóa dự trữ nhưng không được sử dụng trong Java).
5. **Câu hỏi:** Sự khác biệt về kết quả và hành vi khi chia cho `0` giữa phép chia hai số nguyên (`5 / 0`) và phép chia số thực (`5.0 / 0`) là gì? [Mục 3.5.1]
   * **Đáp án:** Chia số nguyên cho `0` sẽ ném ra ngoại lệ (exception), còn chia số thực cho `0` sẽ trả về giá trị vô cực (`Infinity`) hoặc `NaN`.
6. **Câu hỏi:** Tại sao Java không có toán tử lũy thừa (như `^` hay `**`) và ta phải tính lũy thừa bằng cách nào? [Mục 3.5.2]
   * **Đáp án:** Java không hỗ trợ toán tử lũy thừa; ta phải sử dụng phương thức tĩnh `Math.pow(x, a)`.
7. **Câu hỏi:** Sự khác biệt giữa tiền tố `++m` và hậu tố `n++` trong biểu thức là gì? [Mục 3.5.6]
   * **Đáp án:** `++m` tăng giá trị của `m` lên 1 trước rồi mới lấy giá trị mới để tính toán trong biểu thức; `n++` lấy giá trị hiện tại của `n` để tính toán trước rồi mới tăng `n` lên 1.
8. **Câu hỏi:** Tại sao không nên dùng toán tử `+` để nối chuỗi liên tục nhiều lần trong vòng lặp? [Mục 3.6.9]
   * **Đáp án:** Vì mỗi lần nối chuỗi đều tạo ra một đối tượng `String` mới trên bộ nhớ, gây lãng phí bộ nhớ và giảm hiệu năng.
9. **Câu hỏi:** Lệnh `int[] a;` đã tạo ra mảng thực sự trong bộ nhớ chưa? Làm thế nào để khởi tạo mảng 50 phần tử? [Mục 3.10.1]
   * **Đáp án:** Chưa, `int[] a;` chỉ mới khai báo biến tham chiếu `a`. Phải dùng toán tử `new`: `a = new int[50];`.
10. **Câu hỏi:** Trong Java có câu lệnh `goto` không? Nếu muốn thoát khỏi nhiều vòng lặp lồng nhau cùng lúc thì dùng cơ chế nào? [Mục 3.8 & 3.8.6]
    * **Đáp án:** `goto` là từ khóa dự trữ nhưng không được sử dụng trong Java. Để thoát khỏi vòng lặp lồng nhau, Java cung cấp câu lệnh `break` có gắn nhãn (labeled `break`).

---

## 9. 5 bài tập thực hành tăng dần độ khó **[Kiến thức bổ sung của giảng viên]**

> *Ghi chú: Các bài tập dưới đây do giảng viên thiết kế nhằm giúp sinh viên vận dụng kiến thức Chương 3, sử dụng cú pháp hiện đại của giáo trình (`void main()`, `IO.readln()`, `IO.println()`).*

### Bài tập 1 (Mức độ: Dễ - Biến, Toán tử số học và Nhập/Xuất)
Viết chương trình yêu cầu người dùng nhập vào nhiệt độ theo độ Celsius (số thực `double`). Chuyển đổi nhiệt độ đó sang độ Fahrenheit theo công thức $F = C \times 1.8 + 32$ và in kết quả ra màn hình với định dạng 2 chữ số thập phân (sử dụng `String.format` hoặc `.formatted()`).

### Bài tập 2 (Mức độ: Trung bình - Cấu trúc rẽ nhánh `if/else` và `switch`)
Viết chương trình nhập vào điểm tổng kết hệ 10 (số thực từ `0.0` đến `10.0`).
1. Kiểm tra tính hợp lệ: nếu điểm $< 0$ hoặc $> 10$, in thông báo lỗi và kết thúc.
2. Quy đổi điểm số sang xếp loại chữ (`A`, `B`, `C`, `D`, `F`) bằng `if / else`.
3. Dùng cấu trúc `switch` dạng mũi tên (`->`) dựa trên xếp loại chữ để in ra nhận xét tương ứng (ví dụ: `A -> "Xuất sắc"`, `B -> "Khá"`, ..., `F -> "Cần học lại"`).

### Bài tập 3 (Mức độ: Trung bình khá - Vòng lặp và Thao tác chuỗi `StringBuilder`)
Viết chương trình nhập vào một chuỗi văn bản bất kỳ từ bàn phím. Sử dụng vòng lặp và đối tượng `StringBuilder` để:
1. Đảo ngược chuỗi đó mà không dùng phương thức `.reverse()` có sẵn.
2. Đếm xem trong chuỗi có bao nhiêu ký tự là nguyên âm (`a, e, i, o, u` không phân biệt hoa thường).
3. Kiểm tra chuỗi vừa nhập có phải là chuỗi đối xứng (Palindrome) hay không.

### Bài tập 4 (Mức độ: Khá - Mảng 1 chiều và Vòng lặp `for-each`)
Viết chương trình cho phép người dùng nhập vào số nguyên dương $N$ (số lượng phần tử của mảng).
1. Khởi tạo mảng số nguyên `int[] arr = new int[N]`.
2. Nhập giá trị cho từng phần tử của mảng.
3. Sử dụng vòng lặp `for-each` để tính tổng các phần tử và tìm giá trị lớn nhất trong mảng.
4. Sắp xếp mảng tăng dần và in lại mảng ra màn hình.

### Bài tập 5 (Mức độ: Nâng cao - Số học chính xác cao `BigInteger` / `BigDecimal` & Mảng 2 chiều)
Mô phỏng bài toán tính lãi suất kép ngân hàng và tam giác Pascal:
1. Nhập số tiền gửi ban đầu (`BigDecimal`), lãi suất năm (`BigDecimal`), và số năm gửi ($K$). Tính số tiền nhận được sau mỗi năm bằng phương thức `.multiply()` và `.add()` của `BigDecimal` để đảm bảo không sai số làm tròn.
2. Xây dựng mảng răng cưa (ragged array) 2 chiều lưu trữ tam giác Pascal $N$ dòng (tương tự kỹ thuật tính tổ hợp chập $k$ của $n$ trong mục mảng đa chiều của giáo trình) và in định dạng căn lề đẹp ra console.

---

## 10. Mini Project: Hệ thống Quản lý Bảng điểm & Thống kê Lớp học (Console Gradebook) **[Kiến thức bổ sung của giảng viên]**

### 10.1. Mô tả bài toán
Xây dựng một ứng dụng chạy trên giao diện dòng lệnh (Console) giúp giảng viên quản lý điểm số của một lớp học gồm $N$ sinh viên. Chương trình hoạt động liên tục thông qua một trình đơn tương tác (Menu) cho đến khi người dùng chọn thoát.

### 10.2. Kiến thức Chương 3 được áp dụng
* **Kiểu dữ liệu & Biến (`var`, `int`, `double`, `String`, `enum`)**: Lưu trữ thông tin sinh viên và phân loại học lực bằng `enum Rank { EXCELLENT, GOOD, AVERAGE, FAIL }`.
* **Mảng 1 chiều & Mảng 2 chiều**: Lưu danh sách tên sinh viên (`String[] names`) và bảng điểm 3 cột (Chuyên cần, Giữa kỳ, Cuối kỳ) bằng mảng 2 chiều (`double[][] scores`).
* **Cấu trúc điều khiển**: Vòng lặp `do/while` duy trì Menu chính; cấu trúc `switch` mũi tên (`->`) điều hướng chức năng; vòng lặp `for` và `for-each` để duyệt và thống kê dữ liệu.
* **Xử lý chuỗi & Định dạng xuất**: Sử dụng `StringBuilder` để tạo báo cáo tổng hợp và `String.format()` để căn cột bảng điểm thẳng hàng.

### 10.3. Sơ đồ luồng hoạt động của Mini Project
```mermaid
flowchart TD
    Start((Khởi động chương trình)) --> InputN["Nhập số lượng sinh viên N"]
    InputN --> Alloc["Cấp phát mảng names[N] và scores[N][3]"]
    Alloc --> LoopStart{"Hiển thị Menu chức năng"}
    LoopStart --> Choice{"Lựa chọn (switch)"}
    
    Choice -- "1. Nhập dữ liệu" --> Func1["Nhập tên & 3 đầu điểm cho N sinh viên"] --> LoopStart
    Choice -- "2. Xem bảng điểm" --> Func2["Tính ĐTB, phân loại Enum & in bảng định dạng"] --> LoopStart
    Choice -- "3. Thống kê lớp" --> Func3["Tìm SV điểm cao nhất, tính ĐTB cả lớp, đếm tỷ lệ đạt"] --> LoopStart
    Choice -- "4. Tìm kiếm SV" --> Func4["Tìm theo từ khóa tên (không phân biệt hoa/thường)"] --> LoopStart
    Choice -- "0. Thoát" --> End((Kết thúc chương trình))
    Choice -- "Khác" --> Err["Báo lỗi nhập sai"] --> LoopStart
```

### 10.4. Khung mã nguồn gợi ý (Cấu trúc chuẩn Java hiện đại theo Chương 3)
```java
enum Rank { EXCELLENT, GOOD, AVERAGE, FAIL }

void main() {
    int n = Integer.parseInt(IO.readln("Nhập sĩ số lớp học: "));
    var names = new String[n];
    var scores = new double[n][3]; // Cột 0: Chuyên cần, Cột 1: Giữa kỳ, Cột 2: Cuối kỳ
    boolean hasData = false;
    int choice;

    do {
        IO.println("\n=== HỆ THỐNG QUẢN LÝ ĐIỂM LỚP HỌC ===");
        IO.println("1. Nhập danh sách và điểm sinh viên");
        IO.println("2. Xuất bảng điểm tổng kết");
        IO.println("3. Thống kê kết quả học tập");
        IO.println("0. Thoát chương trình");
        choice = Integer.parseInt(IO.readln("Chọn chức năng (0-3): "));

        switch (choice) {
            case 1 -> {
                for (int i = 0; i < n; i++) {
                    IO.println("--- Sinh viên thứ " + (i + 1) + " ---");
                    names[i] = IO.readln("Họ và tên: ");
                    scores[i][0] = Double.parseDouble(IO.readln("Điểm chuyên cần (10%): "));
                    scores[i][1] = Double.parseDouble(IO.readln("Điểm giữa kỳ (30%): "));
                    scores[i][2] = Double.parseDouble(IO.readln("Điểm cuối kỳ (60%): "));
                }
                hasData = true;
            }
            case 2 -> {
                if (!hasData) {
                    IO.println("Vui lòng nhập dữ liệu ở chức năng 1 trước!");
                } else {
                    var report = new StringBuilder();
                    report.append("%-20s | %6s | %6s | %6s | %6s | %-10s\n"
                            .formatted("Họ và tên", "CC", "GK", "CK", "ĐTB", "Xếp loại"));
                    report.append("-".repeat(68)).append("\n");

                    for (int i = 0; i < n; i++) {
                        double avg = scores[i][0] * 0.1 + scores[i][1] * 0.3 + scores[i][2] * 0.6;
                        Rank rank = (avg >= 8.5) ? Rank.EXCELLENT
                                  : (avg >= 7.0) ? Rank.GOOD
                                  : (avg >= 5.0) ? Rank.AVERAGE : Rank.FAIL;

                        report.append("%-20s | %6.2f | %6.2f | %6.2f | %6.2f | %-10s\n"
                                .formatted(names[i], scores[i][0], scores[i][1], scores[i][2], avg, rank));
                    }
                    IO.print(report.toString());
                }
            }
            case 3 -> {
                if (!hasData) {
                    IO.println("Chưa có dữ liệu để thống kê!");
                } else {
                    double sumAll = 0;
                    double maxAvg = -1;
                    String topStudent = "";
                    int passCount = 0;

                    for (int i = 0; i < n; i++) {
                        double avg = scores[i][0] * 0.1 + scores[i][1] * 0.3 + scores[i][2] * 0.6;
                        sumAll += avg;
                        if (avg >= 5.0) passCount++;
                        if (avg > maxAvg) {
                            maxAvg = avg;
                            topStudent = names[i];
                        }
                    }
                    IO.println("Điểm trung bình chung cả lớp: %.2f".formatted(sumAll / n));
                    IO.println("Sinh viên cao điểm nhất: %s (%.2f điểm)".formatted(topStudent, maxAvg));
                    IO.println("Số sinh viên đạt môn: %d/%d".formatted(passCount, n));
                }
            }
            case 0 -> IO.println("Đã thoát hệ thống. Hẹn gặp lại!");
            default -> IO.println("Lựa chọn không hợp lệ, vui lòng nhập lại!");
        }
    } while (choice != 0);
}
```