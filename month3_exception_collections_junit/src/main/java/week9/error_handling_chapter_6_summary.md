# Chương 6: Error Handling (Xử lý lỗi)

> **Tài liệu nguồn:** *Learning Java, 6th Edition* (Marc Loy, Patrick Niemeyer, Daniel Leuck), Chương 6: *Error Handling*, tr. 187–209 và Phụ lục B: *Exercise Answers*, tr. 480–481.
>
> **Quy ước trình bày:**
> - Các nội dung trích từ giáo trình đều kèm số trang (`tr. X`) hoặc tên mục.
> - Phần mở rộng do giảng viên bổ sung để làm rõ kiến thức thực tế được đánh dấu rõ ràng bằng nhãn **[Kiến thức bổ sung]**.
> - Các đoạn văn bản hoặc hình ảnh bị khuyết/lỗi OCR trong bản số hóa nguồn sẽ được ghi chú minh bạch.

---

## 1. Mục tiêu học tập và các kiến thức tiên quyết

### Mục tiêu học tập (Learning Objectives)
Sau khi hoàn thành chương này, sinh viên có thể:
1. Giải thích lý do Java sử dụng cơ chế ngoại lệ (*exceptions*) thay vì trả về mã lỗi đặc biệt như ngôn ngữ C (`tr. 187–188`).
2. Phân biệt rõ hệ thống phân cấp giữa `Throwable`, `Error`, `Exception` và `RuntimeException` (`tr. 188–191`, Hình 6-1 & 6-3).
3. Phân biệt và áp dụng đúng cách giữa ngoại lệ đã kiểm tra (*checked exceptions*) và không kiểm tra (*unchecked exceptions*) (`tr. 196–197`).
4. Sử dụng thành thạo `try`/`catch`, nhiều khối `catch` theo đúng thứ tự kế thừa, `finally`, `try-with-resources` (mục *try with Resources*, tr. 202) và cơ chế lan truyền ngoại lệ (*bubbling up*) kèm từ khóa `throws` (`tr. 191–195`, `tr. 201–203`).
5. Đọc hiểu vết ngăn xếp (*stack traces*) để gỡ lỗi (*debugging*) hiệu quả (`tr. 195–196`).
6. Tự định nghĩa và ném ngoại lệ tùy chỉnh (*custom exceptions*) với từ khóa `throw` (`tr. 197–199`).
7. Sử dụng khẳng định (*assertions*) để kiểm tra các giả định logic nội bộ khi phát triển phần mềm (`tr. 204–206`).

### Kiến thức tiên quyết (Prerequisites)
- Cú pháp cơ bản của Java: biến, câu lệnh điều khiển, hàm (*methods*), mảng (Chương 4).
- Lập trình hướng đối tượng (OOP): lớp (*classes*), đối tượng (*objects*), hàm tạo (*constructors*), kế thừa (*inheritance*) và từ khóa `super` (Chương 5).
- Khái niệm biên dịch bằng `javac` và chạy chương trình bằng `java` từ dòng lệnh kèm tham số (*command-line arguments*) (Chương 3).

---

## 2. Các khái niệm quan trọng, định nghĩa chính xác

- **Exception (Ngoại lệ)** (`tr. 188`): Một điều kiện bất thường hoặc điều kiện lỗi xảy ra trong chương trình. Khi có sự cố, môi trường thực thi (*runtime*) sẽ chuyển quyền điều khiển (*throw*) sang một đoạn mã chuyên biệt để xử lý (*catch*), giúp tách biệt luồng xử lý lỗi khỏi luồng chạy bình thường của chương trình. Tất cả ngoại lệ là thể hiện (*instance*) của lớp `java.lang.Exception` hoặc các lớp con của nó.
- **Error (Lỗi nghiêm trọng)** (`tr. 190`): Được biểu diễn bởi `java.lang.Error` và các lớp con. Dùng cho các sự cố nghiêm trọng, thường không thể phục hồi ở thời điểm chạy (*runtime*), chẳng hạn như lỗi máy ảo JVM (`OutOfMemoryError`, `StackOverflowError`) hoặc `AssertionError`. Các nhà thiết kế Java khuyến cáo lập trình viên **không** nên cố gắng `catch` hoặc phục hồi từ `Error`.
- **Throwable** (`tr. 190`): Lớp cơ sở (*base class*) của cả `Exception` và `Error`. Chỉ những đối tượng kế thừa từ `Throwable` mới có thể được ném ra bằng câu lệnh `throw`.
- **Stack Trace (Vết ngăn xếp)** (`tr. 189`, `tr. 195`): Danh sách toàn bộ các phương thức đã được gọi theo thứ tự từ `main()` cho đến đúng vị trí nơi ngoại lệ được ném ra. Rất hữu ích cho việc gỡ lỗi.
- **Checked Exception (Ngoại lệ được kiểm tra)** (`tr. 196–197`): Các ngoại lệ ở mức ứng dụng (ví dụ: `IOException`, `FileNotFoundException`, `InterruptedException`). Trình biên dịch (*compiler*) **bắt buộc** phương thức có khả năng phát sinh ngoại lệ này phải xử lý bằng `try`/`catch` hoặc khai báo lan truyền bằng `throws`.
- **Unchecked Exception (Ngoại lệ không được kiểm tra)** (`tr. 197`): Là các lớp con của `java.lang.RuntimeException` hoặc `java.lang.Error`. Trình biên dịch không bắt buộc phải `try`/`catch` hay khai báo `throws`. Thường phản ánh lỗi lập trình hoặc lỗi hệ thống (ví dụ: truy cập mảng vượt quá chỉ số).
- **try Creep** (`tr. 200`): Hiện tượng khi đặt phép gán biến cục bộ (*local variable*) bên trong khối `try`, trình biên dịch có thể báo lỗi chưa khởi tạo biến nếu bạn dùng biến đó sau khối `try/catch`, khiến lập trình viên có xu hướng kéo ngày càng nhiều mã nguồn vào bên trong khối `try`.
- **Assertion (Khẳng định)** (`tr. 204–206`): Cơ chế kiểm tra đúng/sai (*pass/fail*) đối với một điều kiện logic tại thời điểm chạy để "kiểm tra độ tỉnh táo" (*sanity check*) của mã nguồn. Nếu sai, chương trình sẽ dừng với `AssertionError`. Có thể bật/tắt khi chạy (*runtime*) để loại bỏ chi phí hiệu năng.

---

## 3. Giải thích nguyên lý hoạt động từng bước

### 3.1. Cơ chế ném và bắt ngoại lệ (`try`/`catch`) (`tr. 189–193`)
1. Chương trình thực thi các câu lệnh bên trong khối `try`.
2. Nếu **không có lỗi**, toàn bộ các câu lệnh trong `try` chạy bình thường và bỏ qua các khối `catch`.
3. Nếu **xảy ra lỗi** tại một dòng lệnh:
   - Môi trường thực thi tạo ra một đối tượng `Exception` chứa thông tin lỗi và *stack trace*.
   - Các câu lệnh còn lại bên trong khối `try` ngay sau dòng lỗi sẽ **bị hủy bỏ (không chạy)** (Hình 6-2, `tr. 190`).
   - Java duyệt qua các khối `catch` theo **thứ tự từ trên xuống dưới** và chọn khối `catch` đầu tiên có kiểu tương thích (*assignable match*). Chỉ tối đa **một** khối `catch` được thực thi (`tr. 193`).
4. Sau khi khối `catch` chạy xong, chương trình tiếp tục thực hiện các câu lệnh phía sau cấu trúc `try/catch` (phục hồi êm đẹp – *graceful recovery*).

### 3.2. Cơ chế lan truyền ngoại lệ (*Bubbling Up / Exception Propagation*) (`tr. 194–195`)
Theo Hình 6-4 (`tr. 194`):
1. `getContent()` gọi `openConnection()` bên trong một khối `try/catch`.
2. `openConnection()` gọi `sendRequest()`.
3. `sendRequest()` gọi `writeBody()` và tại đây phát sinh `IOException`.
4. Vì `sendRequest()` không có `try/catch` (nhưng có khai báo `throws IOException`), ngoại lệ được ném ngược lên (*bubble up*) điểm gọi nó trong `openConnection()`.
5. `openConnection()` cũng không bắt ngoại lệ mà tiếp tục khai báo `throws IOException`, nên ngoại lệ tiếp tục ném ngược lên `getContent()`.
6. Tại `getContent()`, khối `catch (IOException e)` bắt được ngoại lệ và xử lý.

### 3.3. Khối `finally` và `try-with-resources` (`tr. 201–203`, `tr. 480`)
- Khối `finally` **luôn luôn được thực thi** khi kết thúc khối `try`, bất kể: (a) không có lỗi, (b) có lỗi và đã được `catch`, hoặc (c) có lỗi không được bắt và đang lan truyền lên trên (`tr. 480`).
- **Lưu ý dữ liệu nguồn:** Trong bản số hóa của giáo trình, nội dung chi tiết cú pháp và ví dụ mã nguồn đầy đủ của mục *The finally Clause* (`tr. 201`) và *try with Resources* (`tr. 202–203`) bị khuyết một phần; chỉ còn đoạn phân tích khó khăn khi dọn dẹp tài nguyên thủ công (kiểm tra `null`, khả năng `close()` tự ném ngoại lệ) và đáp án câu 3 ở Phụ lục B (`tr. 480`).

---

## 4. Thuật toán, kiến trúc, bảng và sơ đồ quan trọng

### 4.1. Sơ đồ phân cấp `Throwable` (Tái hiện từ Hình 6-1, `tr. 189` và Hình 6-3, `tr. 191`)

> *Ghi chú nguồn:* Trong bản số hóa, Hình 6-1 (`tr. 189`) chỉ hiển thị một phần danh sách lớp con (`NullPointerException`, `RuntimeException`, `SecurityException`, `UnsupportedOperationException`). Hình 6-3 (`tr. 191`) hiển thị đầy đủ các lớp con của `Error`. Sơ đồ dưới đây kết hợp các lớp được nêu trực tiếp trong giáo trình.

```mermaid
classDiagram
    Object <|-- Throwable
    Throwable <|-- Exception
    Throwable <|-- Error

    Exception <|-- RuntimeException
    Exception <|-- IOException
    RuntimeException <|-- NullPointerException
    RuntimeException <|-- SecurityException
    RuntimeException <|-- UnsupportedOperationException
    IOException <|-- FileNotFoundException
    IOException <|-- MalformedURLException

    Error <|-- AssertionError
    Error <|-- LinkageError
    Error <|-- VirtualMachineError
    Error <|-- ThreadDeath
    VirtualMachineError <|-- OutOfMemoryError
    VirtualMachineError <|-- StackOverflowError
    VirtualMachineError <|-- InternalError
    VirtualMachineError <|-- UnknownError
    LinkageError <|-- NoClassDefFoundError
    LinkageError <|-- VerifyError
```

### 4.2. Sơ đồ luồng lan truyền ngoại lệ (Tái hiện Hình 6-4, `tr. 194`)

```mermaid
sequenceDiagram
    participant GC as getContent() [try/catch]
    participant OC as openConnection() [throws IOException]
    participant SR as sendRequest() [throws IOException]
    participant WB as writeBody()

    GC->>OC: 1. Gọi trong khối try
    OC->>SR: 2. Gọi sendRequest()
    SR->>WB: Gọi writeBody()
    WB-->>SR: 3. Ném IOException!
    SR-->>OC: 4. Lan truyền (Bubble up)
    OC-->>GC: 5. Lan truyền (Bubble up)
    Note over GC: Bắt và xử lý trong catch (IOException e)
```

### 4.3. Bảng tổng hợp các loại ngoại lệ và lỗi

| Phân loại | Lớp cơ sở | Kiểm tra khi biên dịch? | Khai báo `throws`? | Mục đích sử dụng |
| :--- | :--- | :--- | :--- | :--- |
| **Checked Exception** | `Exception` (trừ `RuntimeException`) | **Có** | Bắt buộc nếu không bắt | Lỗi mức ứng dụng có thể phục hồi (thiếu file, lỗi mạng) (`tr. 196–197`) |
| **Unchecked Exception** | `RuntimeException` | Không | Không bắt buộc | Lỗi logic/hệ thống (truy cập sai chỉ số mảng, chia cho 0...) (`tr. 197`) |
| **Error** | `Error` | Không | Không bắt buộc | Lỗi nghiêm trọng của JVM/môi trường, không nên bắt (`tr. 190`, `tr. 197`) |

---

## 5. Ví dụ code có giải thích từng phần và kết quả mong đợi

### Ví dụ 1: Bắt nhiều ngoại lệ theo thứ tự từ cụ thể đến tổng quát (`tr. 193`)
```java
try {
    readFromFile("foo");
    // do any other file things
} catch (FileNotFoundException e) {
    // Handle file not found
} catch (IOException e) {
    // Handle read error
} catch (Exception e) {
    // Handle all other errors
}
```
- **Giải thích:** `FileNotFoundException` là lớp con của `IOException`, còn `IOException` là lớp con của `Exception`. Java kiểm tra từ trên xuống dưới; nếu đặt `IOException` lên trước, nó sẽ bắt luôn cả `FileNotFoundException` khiến khối `catch` cụ thể phía sau không bao giờ được gọi.

### Ví dụ 2: Tự định nghĩa ngoại lệ `ParseException` (`tr. 198`)
```java
class ParseException extends Exception {
    private int lineNumber;

    ParseException() {
        super();
        this.lineNumber = -1;
    }

    ParseException(String desc, int lineNumber) {
        super(desc);
        this.lineNumber = lineNumber;
    }

    public int getLineNumber() {
        return lineNumber;
    }
}
```
- **Giải thích:** Tạo một *checked exception* tùy chỉnh lưu thêm thông tin số dòng bị lỗi (`lineNumber`). Gọi `super(desc)` để truyền thông báo lỗi lên lớp cha `Exception`.

### Ví dụ 3: Ghi log và ném lại ngoại lệ (*Logging and Re-throwing*) (`tr. 199`)
```java
try {
    // ...
} catch (IOException cause) {
    log(cause); // Ghi nhận lỗi cục bộ
    throw cause; // Ném lại để phương thức gọi xử lý tiếp
}
```
- **Giải thích:** Mẫu thiết kế phổ biến khi hàm hiện tại không đủ thông tin/tài nguyên để phục hồi hoàn toàn, nhưng vẫn muốn ghi nhận dấu vết lỗi trước khi chuyển tiếp lên trên.

### Ví dụ 4: Sử dụng `assert` để kiểm tra điều kiện bất biến (`tr. 206`)
```java
if (direction == LEFT)
    goLeft();
else if (direction == RIGHT)
    goRight();
else
    assert false : "bad direction";
```
- **Kết quả mong đợi (khi bật assertion bằng cờ `-ea`):** Nếu `direction` khác cả `LEFT` và `RIGHT`, chương trình sẽ ném `AssertionError: bad direction` và dừng thực thi.

---

## 6. Các lỗi phổ biến và cách tránh

1. **Đặt khối `catch` tổng quát trước khối `catch` cụ thể (`tr. 193`):**
   - *Hậu quả:* Trình biên dịch báo lỗi mã không thể truy cập (*unreachable catch block*).
   - *Cách tránh:* Luôn sắp xếp `catch` từ lớp con cụ thể nhất đến lớp cha tổng quát nhất.
2. **Bắt `Error` để cố gắng phục hồi (`tr. 190`):**
   - *Hậu quả:* Che giấu lỗi nghiêm trọng của JVM như `OutOfMemoryError`, khiến hệ thống hoạt động sai lệch.
   - *Cách tránh:* Chỉ bắt các `Exception` (và lớp con), trừ khi có mục đích ghi log đặc biệt ở tầng cao nhất.
3. **Bị dính lỗi `try Creep` do chưa khởi tạo biến cục bộ (`tr. 200`):**
   - *Hậu quả:* Lỗi biên dịch `variable might not have been initialized`.
   - *Cách tránh:* Khởi tạo giá trị mặc định trước khối `try`, hoặc thực hiện `return`/ném ngoại lệ ngay trong khối `catch`.
4. **Dùng `assert` để kiểm tra dữ liệu đầu vào từ người dùng **[Kiến thức bổ sung]**:**
   - *Hậu quả:* Khi triển khai thực tế (*production*), `assert` thường bị tắt để tối ưu hiệu năng, dẫn đến mất lớp bảo vệ dữ liệu.
   - *Cách tránh:* Chỉ dùng `assert` cho các điều kiện logic nội bộ; dùng `if` + `throw IllegalArgumentException` cho dữ liệu đầu vào công khai.

---

## 7. So sánh các công nghệ hoặc phương pháp liên quan

| Tiêu chí | Mã lỗi đặc biệt (C: `-1`, `null`) (`tr. 187`) | Ngoại lệ Java (`try`/`catch`/`throw`) (`tr. 188`) | Assertions (`assert`) (`tr. 204–206`) |
| :--- | :--- | :--- | :--- |
| **Luồng dữ liệu** | Trộn lẫn trong giá trị trả về bình thường | Tách biệt hoàn toàn khỏi luồng xử lý chính | Kiểm tra trực tiếp điều kiện logic, làm dừng chương trình nếu sai |
| **Khả năng bỏ sót** | Rất dễ quên kiểm tra mã lỗi | Bắt buộc kiểm tra đối với *checked exceptions* | Có thể bật/tắt linh hoạt bằng cờ `-ea`/`-da` khi chạy |
| **Chi phí kiểm tra** | Tốn kém nếu kiểm tra thủ công ở mọi dòng | Hầu như không ảnh hưởng nếu không phát sinh lỗi | Không có chi phí hiệu năng đáng kể khi bị tắt |
| **Khi nào nên dùng** | Trường hợp kết quả chưa sẵn sàng (ví dụ `Image.getHeight()` trả `-1`) (`tr. 188`) | Mọi lỗi ứng dụng/runtime cần phục hồi hoặc thông báo rõ ràng | Kiểm tra giả định lập trình nội bộ khi phát triển & kiểm thử |

---

## 8. 10 câu hỏi ôn tập kèm đáp án

*(Câu 1–4 lấy trực tiếp từ mục Review Questions `tr. 208` và đáp án Phụ lục B `tr. 480`; Câu 5–10 là câu hỏi **[Kiến thức bổ sung]** bám sát nội dung chương).*

1. **(Nguồn tr. 208)** Bạn nên dùng câu lệnh nào để quản lý các ngoại lệ tiềm ẩn trong mã nguồn?
   - **Đáp án:** Khối `try`/`catch`.
2. **(Nguồn tr. 208)** Trình biên dịch yêu cầu bạn phải xử lý hoặc ném tiếp loại ngoại lệ nào?
   - **Đáp án:** Ngoại lệ được kiểm tra (*checked exceptions*). Phải dùng `try`/`catch` hoặc khai báo trong mệnh đề `throws`.
3. **(Nguồn tr. 208)** Bạn đặt đoạn mã dọn dẹp tài nguyên (*cleanup code*) muốn luôn chạy sau khối `try` ở đâu?
   - **Đáp án:** Trong khối `finally`. Nó luôn chạy dù có lỗi hay không, đã được bắt hay chưa (`tr. 480`).
4. **(Nguồn tr. 208)** `Assertions` có gây suy giảm hiệu năng nhiều khi bị tắt (*disabled*) không?
   - **Đáp án:** Không. Khi bị tắt, chúng không gây chi phí hiệu năng đáng kể (`tr. 205`).
5. **[Bổ sung]** Lớp cha chung trực tiếp của `Exception` và `Error` là gì?
   - **Đáp án:** `java.lang.Throwable`.
6. **[Bổ sung]** Tại sao `FileNotFoundException` phải được đặt trước `IOException` khi dùng nhiều khối `catch`?
   - **Đáp án:** Vì `FileNotFoundException` là lớp con của `IOException`. Nếu đặt sau, `IOException` sẽ bắt hết mọi trường hợp trước đó.
7. **[Bổ sung]** Phương thức nào dùng để in ra toàn bộ danh sách các hàm đã gọi dẫn tới ngoại lệ?
   - **Đáp án:** `e.printStackTrace(System.err)`.
8. **[Bổ sung]** Hai nhánh lớp nào đại diện cho *unchecked exceptions*?
   - **Đáp án:** Các lớp con của `java.lang.RuntimeException` và `java.lang.Error`.
9. **[Bổ sung]** Cơ chế nối chuỗi ngoại lệ (*exception chaining*) dùng phương thức nào để gắn nguyên nhân gốc?
   - **Đáp án:** `e.initCause(cause)` (đã xuất hiện ở `tr. 199`).
10. **[Bổ sung]** Hiện tượng trình biên dịch báo biến chưa được khởi tạo sau khối `try/catch` gọi là gì?
    - **Đáp án:** *try creep* (`tr. 200`).

---

## 9. 5 bài tập thực hành tăng dần độ khó

1. **Cơ bản (Nguồn tr. 208):** Tải/viết lại lớp `Pause.java` sử dụng `Thread.sleep(5000)`. Xử lý lỗi biên dịch do ngoại lệ kiểm tra `InterruptedException` bằng `try`/`catch`.
2. **Dễ (`tr. 192`):** Viết chương trình `Euclid2` nhận 2 tham số dòng lệnh (`args[0]`, `args[1]`) để tính ước chung lớn nhất (GCD). Bắt `NumberFormatException` để nếu người dùng nhập chữ thay vì số thì tự động dùng giá trị mặc định `2701` và `222`.
3. **Trung bình **[Kiến thức bổ sung]**:** Viết phương thức `divide(int a, int b)` ném `ArithmeticException` có thông báo rõ ràng khi `b == 0`. Ở `main()`, gọi hàm trong `try`/`catch`/`finally` và in thông báo kết thúc trong `finally`.
4. **Khá (Nguồn *Advanced Exercises*, tr. 209 & tr. 481):** Xây dựng lớp ngoại lệ tùy chỉnh `GCDException extends Exception` lưu hai số nguyên `badA`, `badB`. Viết lớp `Euclid3` kiểm tra nếu GCD bằng `1` thì ném `GCDException`, sau đó bắt và in ra thông báo thân thiện kèm hai số đó.
5. **Khó **[Kiến thức bổ sung]**:** Mô phỏng một hàm `loadConfig(String path)` có 3 tầng gọi nhau (`main()` → `initApp()` → `loadConfig()`). Sử dụng kỹ thuật *logging and re-throwing* ở tầng giữa, đồng thời dùng `initCause()` để bọc `FileNotFoundException` thành một ngoại lệ nghiệp vụ `ConfigException`.

---

## 10. Mini Project: Trình đọc và kiểm tra dữ liệu điểm sinh viên an toàn (`SafeGradeParser`)

**[Kiến thức bổ sung - Áp dụng tổng hợp Chương 6]**

### Mục tiêu
Xây dựng ứng dụng dòng lệnh đọc một danh sách chuỗi điểm thi (ví dụ: `{"8.5", "abc", "12.0", "7.0", "-1.5"}`), kiểm tra tính hợp lệ, sử dụng ngoại lệ tùy chỉnh và luôn thống kê tổng kết dù có dữ liệu hỏng.

### Thiết kế kiến trúc
- **Lớp `InvalidScoreException extends Exception`:** Lưu giá trị điểm sai và lý do (nhỏ hơn 0 hoặc lớn hơn 10).
- **Phương thức `parseAndValidate(String rawScore) throws InvalidScoreException`:**
  - Chuyển chuỗi sang `double` bằng `Double.parseDouble()` (có thể phát sinh `NumberFormatException`).
  - Kiểm tra khoảng điểm `[0, 10]`; nếu sai thì `throw new InvalidScoreException(...)`.
- **Hàm `main()`:**
  - Duyệt mảng dữ liệu đầu vào, bọc từng phần tử trong `try/catch` riêng biệt để **một dòng lỗi không làm sập cả danh sách**.
  - Bắt riêng `NumberFormatException` và `InvalidScoreException`.
  - Sử dụng khối `finally` để luôn tăng bộ đếm số bản ghi đã duyệt.
  - Tính và in điểm trung bình của các bản ghi hợp lệ.