# Chương 8: Văn bản và Các tiện ích cốt lõi (Text and Core Utilities)

* **Tài liệu nguồn:** *Learning Java, 6th Edition* (Marc Loy, Patrick Niemeyer & Daniel Leuck — O'Reilly)
* **Phạm vi nội dung gốc:** Chương 8 (tr. 237–272), Mục lục (tr. vii–viii), Phụ lục B (tr. 483), Bảng thuật ngữ (*Glossary*, tr. 495–508) và Chỉ mục (*Index*, tr. 509–527).

> **Lưu ý về tính toàn vẹn của tài liệu nguồn:** Bản trích xuất văn bản nguồn của Chương 8 chỉ bao gồm một số trang chọn lọc và bị khuyết nội dung chi tiết ở nhiều đoạn (ví dụ: tr. 237, 239, 241, 243, 245–251, 253–259, 261, 263–269, 271–272 không có đầy đủ văn bản; Hình 8-1 tại tr. 260 không hiển thị hình ảnh đồ họa). Trong bản ghi chú này, mọi nội dung trích xuất từ sách đều được dẫn số trang hoặc mục lục; những phần kiến thức cần thiết để đảm bảo tính trọn vẹn sư phạm nhưng bị khuyết trong bản trích xuất sẽ được đánh dấu rõ ràng là **[Kiến thức bổ sung]**.

---

## 1. Mục tiêu học tập và các kiến thức tiên quyết

### 1.1. Mục tiêu học tập (Learning Objectives)
Sau khi hoàn thành Chương 8, sinh viên có khả năng:
* **Thao tác với chuỗi ký tự (`String`):** Hiểu tính bất biến (*immutability*) của đối tượng `String`, khởi tạo chuỗi từ hằng chuỗi (*string literal*), khối văn bản (*text block*), mảng ký tự (`char[]`), và phân biệt đúng cách so sánh định danh đối tượng (`==`) với so sánh nội dung (`equals()`) *(tr. 238–242)*.
* **Chuyển đổi dữ liệu và tách từ (*Tokenizing*):** Phân tích cú pháp chuỗi thành kiểu nguyên thủy (*parsing primitive numbers*) thông qua các lớp bao (*wrapper classes*) như `Integer`, `Long`, và tách chuỗi thành các thành phần nhỏ bằng phương thức `String.split()` *(tr. 243–244)*.
* **Xử lý biểu thức chính quy (*Regular Expressions - Regex*):** Nắm vững ký pháp cơ bản và sử dụng API `java.util.regex` (`Pattern` và `Matcher`) để kiểm tra khớp toàn bộ chuỗi (`Pattern.matches()`) hoặc tìm kiếm mẫu con trong văn bản lớn *(tr. 245–256)*.
* **Tính toán toán học và độ chính xác cao:** Sử dụng các phương thức tĩnh (*static methods*) và hằng số (như $\pi$) trong `java.lang.Math` *(tr. 258–260, 483)*, đồng thời nhận biết nhu cầu sử dụng số có độ chính xác tùy ý (*arbitrary-precision math* — như `BigInteger`, `BigDecimal`) khi `float`/`double` không đáp ứng đủ *(tr. 261–262)*.
* **Quản lý ngày và giờ hiện đại (`java.time`):** Hiểu lý do gói `java.time` (từ Java 8) thay thế cho `java.util.Date` và `Calendar`; biết cách làm việc với ngày giờ cục bộ (`LocalDate`, `LocalTime`, `LocalDateTime`), múi giờ (`ZonedDateTime`, `ZoneId`), dấu thời gian (*timestamps*) và định dạng/phân tích chuỗi ngày giờ *(Mục lục tr. viii; tr. 262–270, 483)*.

### 1.2. Kiến thức tiên quyết (Prerequisites)
* **Cú pháp cơ bản và kiểu dữ liệu nguyên thủy vs. tham chiếu (*Primitive vs. Reference Types*):** Nắm vững cách khai báo biến, mảng và quy tắc truyền tham chiếu (*Chương 4, tr. 93–101*).
* **Lập trình hướng đối tượng (*OOP*):** Hiểu về lớp (*class*), đối tượng (*object*), phương thức tĩnh (*static method*), gói (*package*) và cơ chế tự động nhập gói `java.lang` *(Chương 5, tr. 134–166)*.
* **Xử lý ngoại lệ (*Exception Handling*):** Biết cách dùng khối `try/catch` để bắt các ngoại lệ kiểm tra (*checked exceptions*) và không kiểm tra (*unchecked exceptions* như `NumberFormatException`, `ArithmeticException`) *(Chương 6, tr. 188–197)*.

---

## 2. Các khái niệm quan trọng, định nghĩa chính xác

1. **Tính bất biến của chuỗi (*String Immutability*):**
   * *Định nghĩa:* Đối tượng thuộc lớp `java.lang.String` sau khi được tạo ra thì nội dung chuỗi ký tự bên trong nó không thể bị thay đổi. Mọi thao tác biến đổi (như cắt chuỗi, đổi chữ hoa/thường, thay thế) đều trả về một đối tượng `String` mới *(Index tr. 516; tr. 242)*.
2. **Vùng nhớ chung chuỗi (*String Pool / Global Shared-String Pool*):**
   * *Định nghĩa:* Một vùng lưu trữ toàn cục quản lý các thực thể chuỗi duy nhất để tối ưu bộ nhớ. Phương thức `intern()` dùng để truy xuất thực thể chuỗi duy nhất từ vùng nhớ này *(Bảng tr. 242)*.
3. **Định danh đối tượng (*Object Identity*) vs. Sự bằng nhau về nội dung (*Equality*):**
   * *Định nghĩa:* Trong Java, chuỗi là đối tượng (*objects*). Toán tử `==` kiểm tra định danh đối tượng (liệu hai biến tham chiếu có cùng trỏ tới một đối tượng duy nhất trong bộ nhớ hay không), trong khi phương thức `equals()` kiểm tra xem hai chuỗi có chứa cùng một dãy ký tự hay không *(tr. 240, Index tr. 516)*.
4. **Tách từ văn bản (*Tokenizing Text*):**
   * *Định nghĩa:* Quá trình phân tách một chuỗi văn bản lớn thành các phần tử nhỏ hơn (*tokens*) dựa trên một ký tự hoặc mẫu phân cách (*delimiter*), thường thực hiện qua phương thức `String.split()` kết hợp biểu thức chính quy *(tr. 244)*.
5. **Biểu thức chính quy (*Regular Expression - Regex*):**
   * *Định nghĩa:* Một chuỗi ký tự đặc biệt dùng để mô tả một mẫu tìm kiếm (*search pattern*) văn bản, hỗ trợ khớp chuỗi, tìm kiếm, tách chuỗi và thay thế văn bản phức tạp *(tr. 245–246, Glossary tr. 504)*.
6. **Toán học độ chính xác tùy ý (*Arbitrary-Precision Math*):**
   * *Định nghĩa:* Cơ chế biểu diễn và tính toán số học với số lượng chữ số tùy ý trước và sau dấu thập phân, khắc phục giới hạn độ chính xác 15 chữ số có nghĩa của kiểu nguyên thủy `double` (ví dụ: lớp `BigDecimal`, `BigInteger`) *(Chú thích 5, tr. 262; Mục lục tr. viii)*.
7. **Gói `java.time` (Date and Time API):**
   * *Định nghĩa:* Bộ thư viện chuẩn được giới thiệu từ Java 8 nhằm thay thế cho các lớp cũ `java.util.Date` và `java.util.Calendar` vốn thiếu độ chi tiết (*granularity*) và nhiều tính năng xử lý thời gian hiện đại *(tr. 262, Phụ lục B tr. 483)*.

---

## 3. Giải thích nguyên lý hoạt động từng bước

### 3.1. Cơ chế so sánh chuỗi và quản lý tham chiếu (`==` vs `equals()`)
* **Bước 1:** Khi khai báo `String foo1 = "foo";`, JVM tạo (hoặc lấy từ *String Pool*) một đối tượng `String` chứa `"foo"` và gán tham chiếu cho `foo1`.
* **Bước 2:** Khi khởi tạo chuỗi thông qua phương thức động như `String foo2 = String.valueOf(new char[] { 'f', 'o', 'o' });`, một đối tượng `String` mới được cấp phát trên vùng nhớ Heap *(tr. 240)*.
* **Bước 3:** Khi thực hiện phép so sánh:
  * `foo1 == foo2` trả về `false` vì `foo1` và `foo2` trỏ tới hai địa chỉ đối tượng khác nhau trong bộ nhớ.
  * `foo1.equals(foo2)` trả về `true` vì phương thức `equals()` duyệt từng ký tự bên trong và xác nhận nội dung cả hai đều là `'f'`, `'o'`, `'o'` *(tr. 240)*.

### 3.2. Quy trình tách chuỗi và chuyển đổi kiểu số (*Tokenizing & Parsing*)
* **Bước 1 (Tách chuỗi):** Gọi phương thức `split(regex)` trên chuỗi đầu vào (ví dụ dòng dữ liệu CSV `"4231, Java Programming, 1000.00"`). `split()` sử dụng bộ máy Regex để cắt chuỗi tại các dấu phân cách và trả về một mảng `String[]` *(tr. 244)*.
* **Bước 2 (Làm sạch khoảng trắng):** Các phần tử sau khi tách có thể dính khoảng trắng thừa ở đầu/cuối; sử dụng `strip()` hoặc `trim()` để loại bỏ khoảng trắng *(Bảng tr. 242)*.
* **Bước 3 (Phân tích cú pháp thành số):** Truyền chuỗi số đã làm sạch vào các phương thức tĩnh của lớp bao nguyên thủy (*primitive wrapper classes*), ví dụ `Integer.parseInt()` hoặc `Double.parseDouble()` *(Mục lục tr. vii; tr. 244)* **[Kiến thức bổ sung về tên phương thức cụ thể `parseInt`/`parseDouble`]**.

### 3.3. Quy trình đối chiếu Biểu thức chính quy (`java.util.regex`)
* **Cách 1 — Kiểm tra nhanh toàn bộ chuỗi (`Pattern.matches()`):**
  1. Gọi `Pattern.matches(regex, targetString)`.
  2. Phương thức này biên dịch `regex` và kiểm tra xem **toàn bộ** chuỗi `targetString` có khớp hoàn toàn với mẫu hay không *(tr. 252)*.
* **Cách 2 — Tìm kiếm mẫu con trong văn bản lớn (`Pattern` + `Matcher`):** *(tr. 252, Index tr. 519, 521)* **[Kiến thức bổ sung giải thích chi tiết từng bước từ API chuẩn Java do tr. 253–256 bị khuyết]**
  1. Biên dịch chuỗi regex thành đối tượng `Pattern` bằng `Pattern.compile(regex)` để tái sử dụng nhiều lần.
  2. Tạo đối tượng `Matcher` gắn với chuỗi văn bản nguồn qua `pattern.matcher(inputText)`.
  3. Gọi vòng lặp `while (matcher.find())` để quét từng vị trí xuất hiện của mẫu con trong văn bản lớn, sau đó trích xuất chuỗi khớp bằng `matcher.group()` hoặc vị trí bằng `matcher.start()`.

---

## 4. Thuật toán, kiến trúc, bảng và sơ đồ quan trọng

### 4.1. Sơ đồ kiến trúc các gói tiện ích cốt lõi trong Chương 8

```mermaid
flowchart TD
    Core["Java Core Utilities (Chương 8)"]
    
    Core --> Lang["java.lang (Tự động import)"]
    Core --> Regex["java.util.regex"]
    Core --> MathPkg["Toán học & Số chính xác"]
    Core --> TimePkg["java.time (Java 8+)"]
    
    Lang --> Str["String: Bất biến, split(), strip(), equals()"]
    Lang --> Wrap["Wrappers: Integer, Long, Double (Parsing)"]
    Lang --> MathCls["Math: static methods, hằng số PI"]
    
    Regex --> Pat["Pattern: compile(), matches()"]
    Regex --> Mat["Matcher: find(), lookingAt(), start()"]
    
    MathPkg --> MathCls
    MathPkg --> BigNum["java.math: BigDecimal, BigInteger (Arbitrary-precision)"]
    
    TimePkg --> LocalDT["LocalDate, LocalTime, LocalDateTime"]
    TimePkg --> ZonedDT["ZonedDateTime, OffsetDateTime, ZoneId"]
    TimePkg --> FormatDT["DateTimeFormatter: parse(), format()"]
    TimePkg --> Inst["Instant (Timestamps)"]
```

### 4.2. Lưu đồ quy trình xử lý Biểu thức chính quy (`java.util.regex`)

```mermaid
flowchart LR
    Start([Chuỗi Regex & Văn bản]) --> CheckType{Mục đích kiểm tra?}
    CheckType -- "Khớp TOÀN BỘ chuỗi (1 lần)" --> StaticMatch["Pattern.matches(regex, text)"]
    StaticMatch --> BoolRes([Trả về boolean true/false])
    
    CheckType -- "Tìm mẫu CON / Tái sử dụng" --> Compile["Pattern p = Pattern.compile(regex)"]
    Compile --> CreateMatcher["Matcher m = p.matcher(text)"]
    CreateMatcher --> LoopFind{"m.find() == true?"}
    LoopFind -- Có --> Extract["Trích xuất kết quả (m.group(), m.start())"]
    Extract --> LoopFind
    LoopFind -- Không --> Done([Kết thúc quét])
```

### 4.3. Bảng tổng hợp các phương thức quan trọng của lớp `String`
*(Trích xuất từ Bảng tổng hợp phương thức lớp `String`, tr. 242)*

| Phương thức (*Method*) | Chức năng chính (*Functionality*) |
| :--- | :--- |
| `intern()` | Lấy một thực thể duy nhất của chuỗi từ vùng nhớ chuỗi dùng chung toàn cục (*global shared-string pool*). |
| `isBlank()` | Trả về `true` nếu chuỗi có độ dài bằng 0 hoặc chỉ chứa các ký tự khoảng trắng (*whitespace*). |
| `isEmpty()` | Trả về `true` nếu chuỗi có độ dài bằng 0 (`length() == 0`). |
| `lastIndexOf()` | Tìm kiếm vị trí xuất hiện cuối cùng của một ký tự hoặc chuỗi con trong chuỗi. |
| `length()` | Trả về độ dài (số lượng ký tự) của chuỗi. |
| `lines()` | Trả về một luồng (*stream*) các dòng được phân tách bởi ký tự kết thúc dòng. |
| `matches()` | Xác định xem toàn bộ chuỗi có khớp với một mẫu biểu thức chính quy (*regex*) hay không. |
| `regionMatches()` | Kiểm tra xem một vùng của chuỗi có khớp với vùng chỉ định của chuỗi khác hay không. |
| `repeat()` | Trả về chuỗi mới là sự nối tiếp của chuỗi hiện tại lặp lại một số lần cho trước. |
| `replace()` | Thay thế tất cả các lần xuất hiện của một ký tự bằng một ký tự khác. |
| `replaceAll()` | Thay thế tất cả các chuỗi con khớp với mẫu *regex* bằng chuỗi thay thế. |
| `replaceFirst()` | Thay thế lần xuất hiện đầu tiên khớp với mẫu *regex* bằng chuỗi thay thế. |
| `split()` | Tách chuỗi thành một mảng các chuỗi (`String[]`) sử dụng mẫu *regex* làm dấu phân cách. |
| `startsWith()` | Kiểm tra xem chuỗi có bắt đầu bằng tiền tố chỉ định hay không. |
| `strip()` | Xóa khoảng trắng ở đầu và cuối chuỗi theo chuẩn Unicode (`Character.isWhitespace()`). |
| `stripLeading()` | Xóa khoảng trắng ở đầu chuỗi (tương tự `strip()`). |
| `stripTrailing()` | Xóa khoảng trắng ở cuối chuỗi (tương tự `strip()`). |
| `substring()` | Trả về một chuỗi con được trích xuất từ chuỗi gốc. |
| `toCharArray()` | Chuyển đổi và trả về mảng ký tự (`char[]`) của chuỗi. |
| `toLowerCase()` | Chuyển đổi toàn bộ chuỗi thành chữ thường. |
| `toString()` | Trả về giá trị chuỗi của một đối tượng. |
| `toUpperCase()` | Chuyển đổi toàn bộ chuỗi thành chữ hoa. |
| `trim()` | Xóa khoảng trắng đầu/cuối (định nghĩa là bất kỳ ký tự nào có mã Unicode $\le 32$, tức ký tự dấu cách). |
| `valueOf()` | Trả về biểu diễn chuỗi của một giá trị truyền vào. |

*(Lưu ý: Nửa đầu của bảng này nằm ở trang 241 bị khuyết trong bản trích xuất nguồn, bao gồm các phương thức như `charAt()`, `compareTo()`, `concat()`, `contains()`, `endsWith()`, `equals()`, `equalsIgnoreCase()`, `format()`, `indexOf()`).*

---

## 5. Ví dụ code có giải thích từng phần và kết quả mong đợi

### Ví dụ 1: Khởi tạo và so sánh chuỗi (`==` vs `equals()`)
*Nguồn: Trích xuất trực tiếp từ giáo trình, tr. 238, 240 (kết hợp phần minh họa in kết quả **[Kiến thức bổ sung]**).*

```java
public class StringComparisonDemo {
    public static void main(String[] args) {
        // 1. Khởi tạo từ mảng ký tự (tr. 238)
        char[] data = new char[] { 'L', 'e', 'm', 'm', 'i', 'n', 'g' };
        String lemming = new String(data);

        // 2. Tạo hai chuỗi có cùng nội dung nhưng khác đối tượng (tr. 240)
        String foo1 = "foo";
        String foo2 = String.valueOf(new char[] { 'f', 'o', 'o' });

        // [Kiến thức bổ sung] In kết quả kiểm tra
        System.out.println("lemming: " + lemming);
        System.out.println("foo1 == foo2: " + (foo1 == foo2));         // Kiểm tra cùng đối tượng
        System.out.println("foo1.equals(foo2): " + foo1.equals(foo2)); // Kiểm tra cùng nội dung
    }
}
```
* **Giải thích từng phần:**
  * `new String(data)`: Tạo một đối tượng `String` mới bằng cách sao chép nội dung từ mảng `char[]`.
  * `foo1` tham chiếu tới hằng chuỗi `"foo"` trong *String Pool*, trong khi `String.valueOf(...)` tạo ra một đối tượng `String` mới trên vùng nhớ Heap.
  * Toán tử `==` so sánh địa chỉ tham chiếu (trả về `false`), còn `equals()` so sánh từng ký tự (trả về `true`).
* **Kết quả mong đợi:**
  ```text
  lemming: Lemming
  foo1 == foo2: false
  foo1.equals(foo2): true
  ```

### Ví dụ 2: Kiểm tra định dạng số thực bằng `Pattern.matches()`
*Nguồn: Trích xuất từ giáo trình, tr. 252 (bọc trong lớp hoàn chỉnh **[Kiến thức bổ sung]**).*

```java
import java.util.regex.Pattern;

public class RegexFloatCheck {
    public static void main(String[] args) {
        String myText = "42.0f";
        // Kiểm tra chuỗi có khớp hoàn toàn mẫu số thực kiểu Java hay không (tr. 252)
        Boolean match = Pattern.matches("\\d+\\.\\d+f?", myText);
        
        System.out.println("Chuỗi '" + myText + "' hợp lệ: " + match);
        System.out.println("Chuỗi 'Giá là 42.0f' khớp toàn bộ: " + 
                           Pattern.matches("\\d+\\.\\d+f?", "Giá là 42.0f"));
    }
}
```
* **Giải thích từng phần:**
  * `\\d+`: Khớp một hoặc nhiều chữ số (`0-9`). Dấu gạch chéo ngược kép `\\` là bắt buộc trong chuỗi Java để thoát ký tự `\`.
  * `\\.`: Khớp chính xác ký tự dấu chấm thập phân `.` (vì trong regex, dấu `.` đơn lẻ đại diện cho ký tự bất kỳ, *Index tr. 513*).
  * `f?`: Khớp ký tự `'f'` xuất hiện 0 hoặc 1 lần (tùy chọn).
  * `Pattern.matches()` yêu cầu **toàn bộ** chuỗi mục tiêu phải khớp với mẫu, do đó `"Giá là 42.0f"` sẽ trả về `false` *(tr. 252)*.
* **Kết quả mong đợi:**
  ```text
  Chuỗi '42.0f' hợp lệ: true
  Chuỗi 'Giá là 42.0f' khớp toàn bộ: false
  ```

### Ví dụ 3: Tách dữ liệu CSV, tính toán chính xác (`BigDecimal`) và xử lý ngày giờ (`java.time`)
*Nguồn: **[Kiến thức bổ sung]** (Tổng hợp từ các chủ đề được liệt kê trong Mục lục Chương 8, tr. vii–viii & tr. 244, 261–270).*

```java
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class CoreUtilitiesIntegration {
    public static void main(String[] args) {
        // Dữ liệu giao dịch dạng CSV (tương tự cấu trúc ví dụ tr. 244)
        String record = "4231, Java Programming, 1000.00, 2026-12-03";
        
        // 1. Tách chuỗi bằng Regex (dấu phẩy kèm khoảng trắng tùy ý)
        String[] fields = record.split(",\\s*");
        
        int checkNumber = Integer.parseInt(fields[0]);
        String description = fields[1];
        
        // 2. Dùng BigDecimal để tránh sai số dấu phẩy động khi tính tiền
        BigDecimal amount = new BigDecimal(fields[2]);
        BigDecimal tax = amount.multiply(new BigDecimal("0.08"));
        BigDecimal total = amount.add(tax);
        
        // 3. Phân tích và định dạng ngày bằng java.time
        LocalDate date = LocalDate.parse(fields[3]); // Mặc định chuẩn ISO yyyy-MM-dd
        DateTimeFormatter vnFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        
        System.out.printf("Mã GD: %d | Nội dung: %s | Ngày: %s | Tổng tiền: %s%n",
                checkNumber, description, date.format(vnFormat), total);
    }
}
```
* **Giải thích từng phần:**
  * `record.split(",\\s*")`: Tách chuỗi tại dấu phẩy và loại bỏ luôn các khoảng trắng liền sau dấu phẩy.
  * `new BigDecimal(fields[2])`: Khởi tạo số thập phân chính xác tuyệt đối từ chuỗi, tránh sai số nhị phân của kiểu `double`.
  * `LocalDate.parse()` và `DateTimeFormatter.ofPattern()`: Chuyển chuỗi ngày sang đối tượng ngày bất biến của `java.time` và định dạng lại theo chuẩn Việt Nam.
* **Kết quả mong đợi:**
  ```text
  Mã GD: 4231 | Nội dung: Java Programming | Ngày: 03/12/2026 | Tổng tiền: 1080.0000
  ```

---

## 6. Các lỗi phổ biến và cách tránh

1. **Dùng toán tử `==` để so sánh nội dung hai chuỗi (`String`):**
   * *Nguyên nhân:* Người mới học Java thường nhầm lẫn `String` với kiểu nguyên thủy. Toán tử `==` chỉ kiểm tra xem hai biến có trỏ tới cùng một địa chỉ vùng nhớ hay không *(tr. 240)*.
   * *Cách tránh:* Luôn sử dụng `str1.equals(str2)` hoặc `str1.equalsIgnoreCase(str2)` để so sánh giá trị văn bản. Để tránh `NullPointerException`, nên đặt hằng chuỗi ở vế trái: `"expected".equals(userInput)`.
2. **Quên thoát ký tự gạch chéo ngược (`\`) trong chuỗi Regex của Java:**
   * *Nguyên nhân:* Trong Java, dấu `\` là ký tự thoát (*escape character*) của trình biên dịch cho các mã như `\n`, `\t`. Nếu viết `"\d+"`, trình biên dịch sẽ báo lỗi ngay lập tức.
   * *Cách tránh:* Luôn viết hai dấu gạch chéo ngược `\\` khi biểu diễn ký tự đặc biệt của Regex trong chuỗi Java (ví dụ: `"\\d+"`, `"\\s*"`, `"\\."`) *(tr. 252)*.
3. **Nhầm lẫn giữa `Pattern.matches()` và `Matcher.find()`:**
   * *Nguyên nhân:* Lập trình viên dùng `Pattern.matches()` để tìm một từ khóa nằm giữa một đoạn văn dài nhưng kết quả luôn trả về `false`.
   * *Cách tránh:* Nhớ rằng `Pattern.matches()` yêu cầu **toàn bộ chuỗi** phải khớp mẫu *(tr. 252)*. Nếu chỉ muốn tìm mẫu con xuất hiện bên trong chuỗi lớn, phải dùng `Pattern.compile()` kết hợp `Matcher.find()` *(tr. 252)*.
4. **Dùng `double` hoặc `float` cho các phép tính tài chính, tiền tệ:**
   * *Nguyên nhân:* Kiểu `double` chỉ lưu trữ khoảng 15 chữ số có nghĩa theo chuẩn dấu phẩy động nhị phân IEEE 754 *(Bảng 4-2 tr. 94; Chú thích 5 tr. 262)*, gây ra sai số làm tròn (ví dụ `0.1 + 0.2 = 0.30000000000000004`).
   * *Cách tránh:* Sử dụng lớp `java.math.BigDecimal` (khởi tạo từ `String`, không khởi tạo từ `double`) cho mọi nghiệp vụ kế toán, tiền tệ và tính toán đòi hỏi độ chính xác tuyệt đối *(Mục lục tr. viii; tr. 261)*.
5. **Bỏ qua `NumberFormatException` khi ép kiểu chuỗi sang số:**
   * *Nguyên nhân:* Truyền chuỗi chứa ký tự không phải số hoặc khoảng trắng thừa vào `Integer.parseInt()` gây sập chương trình tại thời điểm chạy (*runtime*) *(tr. 192, 244)*.
   * *Cách tránh:* Luôn gọi `.strip()` (hoặc `.trim()`) trước khi phân tích số và bọc khối lệnh trong cấu trúc `try { ... } catch (NumberFormatException e) { ... }`.

---

## 7. So sánh các công nghệ hoặc phương pháp liên quan

### 7.1. So sánh `String.trim()` và `String.strip()` (Java 11+)
*(Dựa trên Bảng tổng hợp phương thức lớp `String`, tr. 242)*

| Tiêu chí | `String.trim()` | `String.strip()` |
| :--- | :--- | :--- |
| **Định nghĩa khoảng trắng** | Xóa các ký tự có mã Unicode (codepoint) $\le 32$ (ký tự dấu cách ASCII `' '` và các ký tự điều khiển cơ bản). | Xóa các ký tự khoảng trắng theo chuẩn đầy đủ của Unicode (`Character.isWhitespace()`). |
| **Hỗ trợ ký tự quốc tế** | Không nhận diện được các ký tự khoảng trắng đặc biệt trong Unicode (như non-breaking space `\u00A0`, ideographic space `\u3000`). | Nhận diện và xóa chính xác mọi loại khoảng trắng Unicode hiện đại. |
| **Khuyến nghị sử dụng** | Chỉ dùng khi cần tương thích hệ thống cũ hoặc xử lý thuần ASCII. | **Nên ưu tiên sử dụng** trong các ứng dụng Java hiện đại (từ Java 11 trở lên). |

### 7.2. So sánh `java.util.Date` / `Calendar` (Cũ) và gói `java.time` (Java 8+)
*(Dựa trên tr. 262, Phụ lục B tr. 483 và **[Kiến thức bổ sung]**)*

| Tiêu chí | `java.util.Date` & `Calendar` (Legacy) | Gói `java.time` (Java 8+) |
| :--- | :--- | :--- |
| **Tính bất biến (*Immutability*)** | **Có thể thay đổi (*Mutable*)**: Dễ gây lỗi đồng bộ khi dùng chung giữa nhiều luồng (*threads*) **[Kiến thức bổ sung]**. | **Bất biến (*Immutable*)**: Mọi phép cộng/trừ ngày (`plus`, `minus`) đều trả về đối tượng mới, an toàn tuyệt đối đa luồng **[Kiến thức bổ sung]**. |
| **Độ chi tiết (*Granularity*)** | Thiếu độ chi tiết và tách bạch (cùng một lớp `Date` nhưng lại chứa cả ngày, giờ và múi giờ ngầm định) *(tr. 262)*. | Phân tách rõ ràng từng khái niệm: `LocalDate` (chỉ ngày), `LocalTime` (chỉ giờ), `LocalDateTime` (ngày+giờ), `ZonedDateTime` (có múi giờ), `Instant` (dấu thời gian) *(Mục lục tr. viii; tr. 483)*. |
| **Thiết kế API** | Phức tạp (tháng đánh số từ `0` đến `11`, năm tính từ `1900`) **[Kiến thức bổ sung]**. | Trực quan, chuẩn xác (tháng từ `1` đến `12`, hỗ trợ sẵn `DateTimeFormatter`) *(tr. 266–269)*. |

### 7.3. So sánh kiểu nguyên thủy `double` và lớp `BigDecimal`
*(Dựa trên tr. 94, 261–262 và **[Kiến thức bổ sung]**)*

| Tiêu chí | `double` (Primitive Type) | `BigDecimal` (Arbitrary-Precision) |
| :--- | :--- | :--- |
| **Bản chất lưu trữ** | Số thực dấu phẩy động 64-bit chuẩn nhị phân IEEE 754 *(Bảng 4-2, tr. 94)*. | Số thập phân chính xác tùy ý (*arbitrary-precision*) lưu trữ phần nguyên không giới hạn và hệ số tỉ lệ (*scale*) *(tr. 262)*. |
| **Độ chính xác** | Khoảng 15 chữ số có nghĩa *(tr. 94, Chú thích 5 tr. 262)*. | Chính xác tuyệt đối theo số chữ số thập phân được cấu hình *(tr. 262)*. |
| **Tốc độ & Bộ nhớ** | Rất nhanh, ánh xạ trực tiếp xuống phần cứng CPU *(tr. 94)*. | Chậm hơn và tốn bộ nhớ hơn do là đối tượng phức tạp **[Kiến thức bổ sung]**. |
| **Ứng dụng phù hợp** | Tính toán khoa học, đồ họa, vật lý game (ví dụ tính khoảng cách tọa độ trong `Math.sqrt()`) *(tr. 145, 259)*. | Kế toán, ngân hàng, hóa đơn thương mại điện tử, thuế *(tr. 261)*. |

---

## 8. 10 câu hỏi ôn tập kèm đáp án

1. **Câu 1 (Trích từ giáo trình — Phụ lục B, tr. 483):** Lớp nào chứa hằng số $\pi$ (`PI`)? Bạn có cần phải viết lệnh `import` lớp đó để sử dụng không?
   * **Đáp án:** Lớp `java.lang.Math` chứa hằng số `PI`. Không cần viết lệnh `import` vì tất cả các lớp thuộc gói `java.lang` đều được trình biên dịch Java tự động nhập (*imported by default*).
2. **Câu 2 (Trích từ giáo trình — Phụ lục B, tr. 483):** Gói (*package*) nào chứa các lớp thay thế mới và tốt hơn cho lớp `java.util.Date` cũ?
   * **Đáp án:** Gói `java.time` chứa các lớp hiện đại, chất lượng cao để xử lý ngày (`LocalDate`), giờ (`LocalTime`), dấu thời gian (`Instant`) và khoảng thời gian.
3. **Câu 3 (Trích từ giáo trình — Câu hỏi số 7, tr. 271):** Toán tử nào dùng để nối các chuỗi (`String`) trong Java?
   * **Đáp án:** Toán tử cộng (`+`) (hoặc toán tử gán cộng `+=`) *(xem thêm tr. 101, Bảng 4-3 tr. 114)*.
4. **Câu 4:** Tại sao việc so sánh hai chuỗi bằng toán tử `==` thường dẫn đến lỗi logic trong Java? Nên thay thế bằng phương thức nào?
   * **Đáp án:** Vì chuỗi là đối tượng, toán tử `==` chỉ kiểm tra xem hai biến có cùng trỏ tới một địa chỉ đối tượng duy nhất trong bộ nhớ hay không (*object identity*), chứ không kiểm tra nội dung ký tự. Cần dùng phương thức `equals()` (hoặc `equalsIgnoreCase()`) để so sánh nội dung chuỗi *(tr. 240)*.
5. **Câu 5:** Sự khác biệt giữa hai phương thức `isEmpty()` và `isBlank()` của lớp `String` là gì?
   * **Đáp án:** `isEmpty()` chỉ trả về `true` khi độ dài chuỗi bằng `0` (`""`). Trong khi đó, `isBlank()` trả về `true` nếu chuỗi rỗng **hoặc** chỉ chứa các ký tự khoảng trắng (ví dụ `"   \t\n"`) *(Bảng tr. 242)*.
6. **Câu 6:** Khi nào nên dùng `Pattern.matches()` và khi nào bắt buộc phải dùng đối tượng `Matcher`?
   * **Đáp án:** Dùng `Pattern.matches()` khi muốn kiểm tra nhanh một lần xem **toàn bộ** chuỗi mục tiêu có khớp hoàn toàn với biểu thức chính quy hay không. Phải dùng đối tượng `Matcher` (tạo từ `Pattern.compile()`) khi muốn tìm kiếm một mẫu con nằm bên trong một chuỗi văn bản lớn hoặc cần tái sử dụng mẫu nhiều lần *(tr. 252)*.
7. **Câu 7:** Tại sao kiểu dữ liệu `double` không được khuyến nghị dùng để lưu trữ giá trị tiền tệ? Java cung cấp giải pháp nào thay thế?
   * **Đáp án:** Vì `double` là kiểu dấu phẩy động nhị phân chỉ có độ chính xác khoảng 15 chữ số có nghĩa, dễ gây ra sai số làm tròn thập phân. Java cung cấp lớp `BigDecimal` (thuộc gói `java.math`) hỗ trợ tính toán độ chính xác tùy ý (*arbitrary-precision*) để thay thế *(tr. 94, 261–262)*.
8. **Câu 8:** Phương thức `String.split()` nhận tham số đầu vào là gì và trả về kiểu dữ liệu nào?
   * **Đáp án:** `String.split()` nhận tham số là một chuỗi biểu thức chính quy (*regular expression*) đóng vai trò làm dấu phân cách (*delimiter*) và trả về một mảng các chuỗi (`String[]`) *(tr. 242, 244)*.
9. **Câu 9:** Sự khác nhau cơ bản về hành vi giữa `trim()` và `strip()` trong lớp `String` là gì?
   * **Đáp án:** `trim()` chỉ loại bỏ các ký tự có mã Unicode $\le 32$ (khoảng trắng ASCII cơ bản), còn `strip()` loại bỏ mọi ký tự khoảng trắng theo chuẩn Unicode đầy đủ (`Character.isWhitespace()`) *(Bảng tr. 242)*.
10. **Câu 10:** Trong gói `java.time`, nếu bạn cần lưu trữ cả ngày, giờ kèm theo thông tin múi giờ địa lý (ví dụ `Asia/Ho_Chi_Minh`), bạn nên sử dụng lớp nào?
    * **Đáp án:** Lớp `ZonedDateTime` kết hợp với lớp `ZoneId` *(Mục lục tr. viii; Index tr. 527)*.

---

## 9. 5 bài tập thực hành tăng dần độ khó

### Bài 1 (Cơ bản — Chuẩn hóa và kiểm tra chuỗi)
Viết chương trình nhận vào một chuỗi họ tên người dùng nhập từ bàn phím (có thể chứa nhiều khoảng trắng thừa ở đầu, cuối và giữa các từ, chữ hoa/thường lộn xộn, ví dụ: `"   nGuYeN    vAn   aN  "`).
* **Yêu cầu:**
  1. Kiểm tra nếu chuỗi `isBlank()` thì thông báo lỗi và dừng chương trình.
  2. Dùng `strip()` và `split("\\s+")` để tách các từ, sau đó chuẩn hóa thành dạng viết hoa chữ cái đầu mỗi từ (`"Nguyen Van An"`).

### Bài 2 (Cơ bản — Nâng cấp ứng dụng dòng lệnh với tham số đầu vào)
*(Lấy cảm hứng từ bài tập `HelloChapter8` trong giáo trình, tr. 271)*
Viết chương trình `GreetingCLI` nhận 0, 1 hoặc 2 tham số từ dòng lệnh (`String[] args`):
* **Yêu cầu:**
  * 0 tham số: In ra `"Hello, utilities!"` ở tọa độ mặc định `(100, 100)`.
  * 1 tham số: In ra thông điệp ở tham số 1 tại tọa độ `(100, 100)`.
  * 2 tham số: Tham số 1 là thông điệp, tham số 2 là chuỗi tọa độ dạng `"x,y"` (ví dụ `"20,40"`). Sử dụng `split(",")` và `Integer.parseInt()` để tách và chuyển đổi tọa độ. Bắt ngoại lệ `NumberFormatException` nếu tọa độ không phải số nguyên.
  * Từ 3 tham số trở lên: In thông báo lỗi ra `System.err` và thoát chương trình.

### Bài 3 (Trung bình — Kiểm tra tính hợp lệ dữ liệu bằng Regular Expressions)
Xây dựng lớp `InputValidator` sử dụng `Pattern` và `Matcher` để kiểm tra dữ liệu đăng ký tài khoản:
* **Yêu cầu:**
  1. Viết phương thức `isValidEmail(String email)` kiểm tra định dạng email cơ bản bằng `Pattern.matches()`.
  2. Viết phương thức `extractPhoneNumbers(String paragraph)` nhận vào một đoạn văn bản dài và dùng `Pattern.compile()` + `Matcher.find()` để trích xuất toàn bộ các số điện thoại Việt Nam (bắt đầu bằng `0` hoặc `+84`, theo sau là 9 chữ số) xuất hiện trong đoạn văn.

### Bài 4 (Trung bình khá — Tính toán tài chính chính xác với `BigDecimal` và `Math`)
Viết chương trình tính lịch trả nợ vay tiêu dùng:
* **Yêu cầu:**
  1. Nhập số tiền gốc (dùng `BigDecimal`), lãi suất năm (`%`), và số tháng vay.
  2. Tính tiền lãi hàng tháng bằng `BigDecimal` với chế độ làm tròn `RoundingMode.HALF_UP` (làm tròn đến 2 chữ số thập phân) để đảm bảo không bị thất thoát/sai số làm tròn.
  3. Dùng `Math.max()` và `Math.min()` để thống kê kỳ thanh toán cao nhất và thấp nhất.

### Bài 5 (Khá — Quản lý hạn chót công việc với `java.time`)
Xây dựng ứng dụng console quản lý danh sách sự kiện/deadline:
* **Yêu cầu:**
  1. Cho phép người dùng nhập ngày giờ diễn ra sự kiện theo định dạng `"dd/MM/yyyy HH:mm"` và chuyển đổi sang `LocalDateTime` bằng `DateTimeFormatter`.
  2. So sánh thời điểm sự kiện với thời điểm hiện tại (`LocalDateTime.now()`): thông báo sự kiện đã qua hay sắp tới.
  3. Quy đổi thời gian sự kiện đó sang múi giờ Tokyo (`Asia/Tokyo`) và New York (`America/New_York`) bằng `ZonedDateTime` và in kết quả ra màn hình.

---

## 10. Mini Project áp dụng kiến thức của chương

### Tên dự án: Hệ thống Phân tích Nhật ký Giao dịch Tài chính (`TransactionLogAnalyzer`)

#### 10.1. Bối cảnh và Mục tiêu
Trong thực tế, các hệ thống ngân hàng hoặc thương mại điện tử thường xuất dữ liệu giao dịch dưới dạng các dòng văn bản thô (log text) không đồng nhất. Sinh viên cần xây dựng một công cụ Java phân tích các dòng nhật ký này, lọc ra các giao dịch hợp lệ, tính tổng doanh thu chính xác đến từng xu và thống kê theo ngày.

#### 10.2. Kiến trúc luồng xử lý của Mini Project

```mermaid
flowchart TD
    RawLog["Dữ liệu thô đa dòng (Text Block)"] --> Lines["Tách từng dòng: String.lines()"]
    Lines --> RegexFilter{"Khớp mẫu Regex?\n[YYYY-MM-DD HH:mm:ss] TXN-XXXX | AMOUNT | CURRENCY"}
    RegexFilter -- "Không khớp (Log lỗi/rác)" --> ErrorLog["Ghi nhận dòng lỗi & Bỏ qua"]
    RegexFilter -- "Khớp (Matcher.group)" --> ParseData["Trích xuất các nhóm dữ liệu"]
    
    ParseData --> ParseTime["LocalDateTime.parse() + DateTimeFormatter"]
    ParseData --> ParseMoney["new BigDecimal(amountStr)"]
    
    ParseTime --> Aggregate["Tổng hợp thống kê theo ngày & Tính tổng tiền"]
    ParseMoney --> Aggregate
    
    Aggregate --> Report([Xuất báo cáo tổng hợp ra Console])
```

#### 10.3. Yêu cầu kỹ thuật chi tiết
1. **Dữ liệu đầu vào (`String` Text Block):** Sử dụng cú pháp *Text Block* (`""" ... """`) để chứa 8–10 dòng log giả lập, trong đó có xen kẽ một số dòng sai định dạng hoặc dòng trống để kiểm thử khả năng lọc lỗi.
   * Mẫu dòng log hợp lệ: `[2026-12-03 14:25:10] TXN-8842 | 1250.75 | VND`
2. **Trích xuất bằng Regex (`java.util.regex`):**
   * Sử dụng `Pattern.compile()` với các nhóm bắt giữ (*capturing groups* `(...)`) để tách đồng thời 4 thành phần: Thời gian, Mã giao dịch (`TXN-\d{4}`), Số tiền (`\d+\.\d{2}`), và Loại tiền tệ (`[A-Z]{3}`).
3. **Xử lý thời gian (`java.time`):**
   * Chuyển đổi chuỗi thời gian trích xuất được sang đối tượng `LocalDateTime`.
   * Định dạng lại thời gian hiển thị trên báo cáo theo chuẩn `"dd/MM/yyyy 'lúc' HH:mm"`.
4. **Tính toán chính xác (`BigDecimal` & `Math`):**
   * Cộng dồn tổng giá trị các giao dịch hợp lệ bằng `BigDecimal.add()`.
   * Tính phí xử lý giao dịch $1.5\%$ trên tổng doanh thu, làm tròn 2 chữ số thập phân bằng `RoundingMode.HALF_UP`.
   * Tìm giao dịch có giá trị lớn nhất và nhỏ nhất trong lô dữ liệu.

#### 10.4. Mã nguồn khung gợi ý (Skeleton Code)
*(Lưu ý: Đây là mã nguồn bổ sung phục vụ đồ án thực hành cho sinh viên).*

```java
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TransactionLogAnalyzer {
    public static void main(String[] args) {
        String rawLogs = """
                [2026-12-03 08:15:00] TXN-1001 | 250.50 | USD
                INVALID LOG LINE CORRUPTED DATA
                [2026-12-03 09:42:18] TXN-1002 | 1499.99 | USD
                   
                [2026-12-03 15:10:05] TXN-1003 | 75.25 | USD
                [2026-12-03 18:05:44] TXN-9999 | abc.00 | USD
                """;

        // Regex với 4 nhóm bắt giữ: (1) Thời gian, (2) Mã GD, (3) Số tiền, (4) Tiền tệ
        String regex = "^\\[(\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2})\\]\\s+(TXN-\\d{4})\\s+\\|\\s+(\\d+\\.\\d{2})\\s+\\|\\s+([A-Z]{3})$";
        Pattern logPattern = Pattern.compile(regex);

        DateTimeFormatter inputFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        DateTimeFormatter outputFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal maxAmount = null;
        int validCount = 0;

        for (String line : rawLogs.lines().toList()) {
            if (line.isBlank()) continue;

            Matcher matcher = logPattern.matcher(line.strip());
            if (matcher.matches()) {
                LocalDateTime txnTime = LocalDateTime.parse(matcher.group(1), inputFmt);
                String txnId = matcher.group(2);
                BigDecimal amount = new BigDecimal(matcher.group(3));
                String currency = matcher.group(4);

                totalAmount = totalAmount.add(amount);
                if (maxAmount == null || amount.compareTo(maxAmount) > 0) {
                    maxAmount = amount;
                }
                validCount++;

                System.out.printf("Hợp lệ: %s | Thời gian: %s | Số tiền: %s %s%n",
                        txnId, txnTime.format(outputFmt), amount, currency);
            } else {
                System.err.println("Bỏ qua dòng sai định dạng: " + line);
            }
        }

        BigDecimal fee = totalAmount.multiply(new BigDecimal("0.015"))
                                    .setScale(2, RoundingMode.HALF_UP);

        System.out.println("--------------------------------------------------");
        System.out.println("Tổng số giao dịch hợp lệ : " + validCount);
        System.out.println("Tổng doanh thu           : " + totalAmount + " USD");
        System.out.println("Phí hệ thống (1.5%)      : " + fee + " USD");
        System.out.println("Giao dịch lớn nhất       : " + (maxAmount != null ? maxAmount : "0.00") + " USD");
    }
}
```