# Chương 8: Xử lý Văn bản và Các Tiện ích Cốt lõi (Text and Core Utilities)

**Nguồn tài liệu:** *Learning Java, 6th Edition* (Marc Loy, Patrick Niemeyer, Daniel Leuck) — Chương 8 (tr. 237–272), Phụ lục B (tr. 483), Glossary & Index (tr. 495–527).

> **Lưu ý từ Giảng viên về nguồn trích xuất & quy ước ký hiệu:**
>
> 1. **Phân biệt nguồn kiến thức:** Mọi nội dung trích xuất trực tiếp từ giáo trình đều được dẫn rõ số trang, tên mục hoặc chỉ mục (Index/Appendix B). Các phần giải thích chi tiết bổ khuyết, câu hỏi ôn tập mở rộng, bài tập bổ sung và mini project do giảng viên biên soạn để đảm bảo tính hoàn chỉnh của khung bài giảng được gắn nhãn **`[Kiến thức bổ sung]`**.
>
> 2. **Tình trạng văn bản nguồn (OCR/Trích đoạn):** Trong bản trích xuất nguồn của Chương 8 (tr. 237–272), nhiều trang nội dung chi tiết bị cắt khuyết giữa các đoạn (cụ thể: phần thân mục *Constructing Strings* ở tr. 238–239; *Strings from Things* ở tr. 239; nửa đầu bảng *String Method Summary* ở tr. 241–242; *Parsing Primitive Numbers* ở tr. 243–244; bảng ký hiệu chi tiết *Regex Notation* ở tr. 246–251; chi tiết *The java.util.regex API* ở tr. 252–256; bảng *Math Utilities* và *Big/Precise Numbers* ở tr. 257–261; toàn bộ thân mục *Dates and Times* ở tr. 262–270; và phần đầu *Review Questions* tr. 271). Ngoài ra, ở đề bài *Code Exercises* (tr. 271), tên lớp mẫu bị tách dòng bởi OCR thành `Hello Chapter8` (tên chuẩn liền mạch là `HelloChapter8`). Giảng viên tuyệt đối không gán ghép mã nguồn tự viết thành nội dung của sách mà tách bạch rõ ràng.

---

## 1. Mục tiêu học tập và các kiến thức tiên quyết

### 1.1. Mục tiêu học tập (Learning Objectives)

Sau khi hoàn thành Chương 8 *(Mục lục tr. vi–vii; Chương 8, tr. 237–271)*, sinh viên cần đạt được các năng lực sau:

* **Thao tác thành thạo với chuỗi ký tự (`String`):** Hiểu tính bất biến (immutability) của `String`, các cách khởi tạo chuỗi (hằng chuỗi, khối văn bản — text blocks, mảng ký tự), phân biệt so sánh tham chiếu (`==`) với so sánh nội dung (`equals()`), tìm kiếm, tách chuỗi (`split()`) và chuyển đổi kiểu dữ liệu *(tr. 237–245)*.
* **Làm chủ Biểu thức chính quy (Regular Expressions - Regex):** Nắm vững cú pháp mẫu (pattern notation) và sử dụng API `java.util.regex` (`Pattern`, `Matcher`) để khớp mẫu, tìm kiếm và trích xuất dữ liệu văn bản phức tạp *(tr. 245–257)*.
* **Sử dụng các tiện ích toán học và số học chính xác cao:** Vận dụng lớp `java.lang.Math` cho các phép tính lượng giác, logarit, làm tròn và sử dụng `BigInteger`, `BigDecimal` khi cần độ chính xác tùy ý *(tr. 257–262)*.
* **Xử lý Ngày và Giờ hiện đại (`java.time`):** Thao tác với ngày/giờ cục bộ (`LocalDate`, `LocalTime`, `LocalDateTime`), múi giờ (`ZonedDateTime`, `ZoneId`), dấu thời gian (`Instant`/timestamps), so sánh khoảng thời gian và định dạng/phân tích cú pháp qua `DateTimeFormatter` *(tr. 262–270)*.
* **Biết cách tra cứu các tiện ích bổ trợ:** Sử dụng các lớp tiện ích trong `java.util` (như `Random`), `java.text` và `java.time` để giải quyết bài toán thực tế *(tr. 270)*.

### 1.2. Kiến thức tiên quyết (Prerequisites)

* **Từ giáo trình *(Chương 4–7 & đầu Chương 8, tr. 85–237)*:**
  * Nắm vững hệ thống kiểu nguyên thủy và kiểu tham chiếu, đặc biệt là cơ chế lưu trữ đối tượng và tham chiếu *(Chương 4, tr. 93–102)*.
  * Hiểu cách gọi phương thức tĩnh (`static` methods) như `Math.sqrt()` thông qua tên lớp mà không cần khởi tạo đối tượng *(Chương 5, tr. 147)*.
  * Biết xử lý ngoại lệ (Exception Handling) với khối `try/catch` (ví dụ `NumberFormatException`, `ArithmeticException`, `DateTimeParseException`) *(Chương 6, tr. 187–204)*.
  * Làm quen với cấu trúc mảng (`String[]`) và tập hợp (`List`, `Stream`) *(Chương 4 & Chương 7)*.
* **`[Kiến thức bổ sung]` Nền tảng lập trình & Toán học:**
  * Hiểu bảng mã ký tự Unicode/UTF-8 và khái niệm múi giờ quốc tế (UTC/GMT).

---

## 2. Các khái niệm quan trọng, định nghĩa chính xác

### 2.1. Chuỗi ký tự (`java.lang.String`) và Tính bất biến (Immutability)

* **Định nghĩa:** `String` là lớp thuộc gói `java.lang` đại diện cho một chuỗi các ký tự Unicode không thể thay đổi *(tr. 237; Index, tr. 507, 524)*.
* **Tính bất biến (Immutability):** Một khi đối tượng `String` đã được tạo ra, nội dung bên trong nó không bao giờ bị sửa đổi; mọi thao tác biến đổi (như nối chuỗi, cắt chuỗi, đổi chữ hoa/thường) đều tạo ra và trả về một đối tượng `String` mới *(tr. 237; Index, tr. 517)*.
* **Khối văn bản (Text Blocks):** Cú pháp cho phép viết các chuỗi nhiều dòng trực tiếp trong mã nguồn mà không cần nối chuỗi phức tạp, tuy nhiên giáo trình khuyến cáo với văn bản dài hơn vài chục dòng nên đọc từ tệp tin (Chương 10) thay vì nhúng cứng trong mã nguồn *(tr. 238; Index, tr. 525)*.
* **Bể chuỗi dùng chung (Shared-string Pool):** Vùng bộ nhớ đặc biệt quản lý các thể hiện chuỗi duy nhất; phương thức `intern()` dùng để lấy về thể hiện duy nhất của chuỗi từ bể này *(Bảng tóm tắt phương thức String, tr. 242)*.

### 2.2. Đồng nhất đối tượng (Object Identity) vs. Bình đẳng nội dung (Equality)

* **Định nghĩa *(Mục "Comparing Strings", tr. 240; Index, tr. 517)*:**
  * **Đồng nhất đối tượng (Object Identity — toán tử `==`):** Kiểm tra xem hai biến tham chiếu có cùng trỏ tới **một đối tượng vật lý duy nhất** trong bộ nhớ hay không.
  * **Bình đẳng nội dung (Equality — phương thức `equals()` / `equalsIgnoreCase()`):** Kiểm tra xem hai đối tượng `String` có chứa **cùng một dãy ký tự** hay không (bất kể chúng có phải là hai đối tượng khác nhau trong bộ nhớ hay không).

### 2.3. Tách từ văn bản (Tokenizing Text) và Phân tích số nguyên thủy

* **Tokenizing Text:** Quá trình phân tách một chuỗi văn bản thành các phần tử nhỏ hơn (tokens) dựa trên ký tự phân cách (delimiter) như dấu cách hoặc dấu phẩy (CSV). Công cụ tiêu chuẩn hiện đại được giáo trình giới thiệu là phương thức `String.split()` kết hợp biểu thức chính quy *(Mục "Tokenizing Text", tr. 244–245)*.
* **Parsing Primitive Numbers:** Quá trình chuyển đổi chuỗi ký tự biểu diễn số sang các kiểu dữ liệu nguyên thủy thông qua các phương thức phân tích của lớp bao (wrapper classes) như `Integer`, `Long` *(Mục "Parsing Primitive Numbers", tr. 243–244; Index, tr. 517, 519)*.

### 2.4. Biểu thức chính quy (Regular Expressions - Regex)

* **Định nghĩa:** Là một "ngôn ngữ thu nhỏ nằm trong ngôn ngữ lập trình" (a tiny language within a language), cung cấp bộ ký hiệu chuyên biệt để mô tả các mẫu chuỗi (patterns) phục vụ việc tìm kiếm, kiểm tra định dạng, tách và thay thế văn bản *(Mục "Regular Expressions", tr. 245–246)*.
* **Hai lớp cốt lõi trong `java.util.regex` *(tr. 252–255; Index, tr. 519, 521)*:**
  * **`Pattern`:** Đại diện cho một biểu thức chính quy đã được biên dịch (compiled representation), giúp tái sử dụng hiệu quả khi so khớp nhiều lần.
  * **`Matcher`:** Bộ máy (engine) thực hiện các thao tác đối chiếu mẫu `Pattern` trên một chuỗi ký tự đầu vào cụ thể (qua các phương thức như `matches()`, `lookingAt()`, `find()`).

### 2.5. Tiện ích Toán học (`Math`) và Số học chính xác tùy ý (`BigInteger`, `BigDecimal`)

* **`java.lang.Math`:** Lớp tiện ích chứa các hằng số toán học (như `Math.PI`, `Math.E`) và các phương thức tĩnh (`static`) thực hiện phép tính số học, lượng giác, mũ/logarit, làm tròn. Lớp này **không thể khởi tạo đối tượng** (`new Math()` gây lỗi biên dịch) và được tự động nhập (`import`) thông qua gói `java.lang` *(Chương 5 Footnote 4, tr. 147; Chương 8, tr. 258; Phụ lục B, tr. 483)*.
* **`BigInteger` và `BigDecimal`:** Các lớp thuộc gói `java.math` hỗ trợ **toán học chính xác tùy ý (arbitrary-precision math)**, khắc phục giới hạn tràn số của `long` và sai số dấu phẩy động chuẩn IEEE 754 của `float`/`double` *(Chương 4, tr. 95; Chương 8, tr. 261; Index, tr. 510)*.

### 2.6. API Ngày và Giờ (`java.time`)

* **Định nghĩa:** Gói `java.time` là bộ API hiện đại thay thế cho lớp cũ `java.util.Date` và `DateFormat`, cung cấp các lớp bất biến và an toàn luồng để biểu diễn ngày, giờ, múi giờ, dấu thời gian và khoảng thời gian *(tr. 262–270; Phụ lục B, tr. 483)*:
  * **Ngày/Giờ cục bộ (không chứa múi giờ):** `LocalDate`, `LocalTime`, `LocalDateTime` *(tr. 263)*.
  * **Ngày/Giờ gắn múi giờ:** `ZonedDateTime`, `OffsetDateTime`, `ZoneId` *(tr. 265)*.
  * **Dấu thời gian máy (Timestamps):** `Instant` (biểu diễn điểm thời gian tính từ mốc Epoch `1970-01-01T00:00:00Z`) *(tr. 270; Index, tr. 517)*.
  * **Định dạng & Phân tích:** `DateTimeFormatter` (dùng `ofPattern()`, `format()`, `parse()`) *(tr. 266–269)*.

---

## 3. Giải thích nguyên lý hoạt động từng bước

### 3.1. Nguyên lý hoạt động của `String` và So sánh chuỗi trong bộ nhớ

1. **Bước 1 — Khởi tạo hằng chuỗi (String Literal):** Khi viết `String foo1 = "foo";`, trình biên dịch và JVM lưu chuỗi `"foo"` vào vùng nhớ dùng chung (String Pool) và gán tham chiếu cho `foo1` *(tr. 240, 242)*.
2. **Bước 2 — Khởi tạo đối tượng chuỗi mới trên Heap:** Khi tạo chuỗi từ mảng ký tự `String foo2 = String.valueOf(new char[] { 'f', 'o', 'o' });` hoặc `new String(data)`, JVM cấp phát một đối tượng `String` mới độc lập trên bộ nhớ Heap *(tr. 238, 240)*.
3. **Bước 3 — Kiểm tra bằng `==` và `equals()`:**
   * Biểu thức `foo1 == foo2` so sánh 2 địa chỉ tham chiếu -> trả về `false` vì trỏ tới 2 đối tượng khác nhau *(tr. 240)*.
   * Biểu thức `foo1.equals(foo2)` duyệt so sánh từng ký tự Unicode bên trong hai chuỗi -> trả về `true` vì nội dung đều là `"foo"` *(tr. 240)*.

### 3.2. Nguyên lý xử lý Biểu thức chính quy (`java.util.regex`)

Quy trình chuẩn khi dùng API `java.util.regex` gồm 3 bước *(tr. 252–256; Index, tr. 519, 521)*:

1. **Bước 1 — Biên dịch mẫu (Compile):** Gọi phương thức tĩnh `Pattern pattern = Pattern.compile(regexString);` để chuyển chuỗi quy tắc regex thành một đối tượng `Pattern` đã tối ưu hóa cấu trúc trạng thái.
2. **Bước 2 — Tạo bộ so khớp (Create Matcher):** Gọi `Matcher matcher = pattern.matcher(inputText);` để gắn mẫu đã biên dịch với chuỗi dữ liệu cần kiểm tra.
3. **Bước 3 — Thực thi đối chiếu (Match / Find):**
   * `matcher.matches()`: Kiểm tra xem **toàn bộ** chuỗi `inputText` có khớp hoàn toàn với mẫu hay không.
   * `matcher.lookingAt()`: Kiểm tra xem mẫu có khớp từ **phần đầu** của chuỗi `inputText` hay không.
   * `matcher.find()`: Quét tìm lần xuất hiện **tiếp theo** của mẫu ở bất kỳ vị trí nào bên trong `inputText` (thường dùng trong vòng lặp `while (matcher.find())` để trích xuất nhiều kết quả).

### 3.3. Nguyên lý Phân tích (Parsing) và Định dạng (Formatting) Ngày/Giờ với `java.time`

1. **Bước 1 — Định nghĩa khuôn mẫu:** Khởi tạo bộ định dạng thông qua `DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");` *(tr. 266)*.
2. **Bước 2 — Chuyển từ Chuỗi sang Đối tượng Thời gian (Parsing):** Gọi `LocalDate date = LocalDate.parse("25/12/2026", formatter);`. Nếu chuỗi đầu vào sai định dạng hoặc ngày không hợp lệ (ví dụ ngày 31/02), hệ thống ném ngoại lệ `DateTimeParseException` *(tr. 266–268)*.
3. **Bước 3 — Thao tác bất biến (Immutable Manipulation):** Mọi phép cộng/trừ ngày giờ như `date.plusDays(7)` hay `date.minus(period)` không làm thay đổi biến `date` gốc mà trả về một thực thể `LocalDate` mới *(tr. 264)*.
4. **Bước 4 — Chuyển từ Đối tượng Thời gian sang Chuỗi (Formatting):** Gọi `String text = date.format(formatter);` để xuất ra chuỗi hiển thị cho người dùng *(tr. 267, 269)*.

---

## 4. Thuật toán, kiến trúc, bảng và sơ đồ quan trọng

### 4.1. Sơ đồ kiến trúc Hệ sinh thái Text & Core Utilities (Chương 8)

```mermaid
graph TD
    A["Text & Core Utilities<br/>(Chương 8 - tr. 237–271)"] --> B["Xử lý Chuỗi (Strings)<br/>java.lang.String"]
    A --> C["Biểu thức chính quy (Regex)<br/>java.util.regex"]
    A --> D["Toán học & Số chính xác<br/>java.lang.Math & java.math"]
    A --> E["Ngày & Giờ (Dates & Times)<br/>java.time"]

    B --> B1["Khởi tạo & Bất biến<br/>(Literals, Text Blocks, char[])"]
    B --> B2["So sánh & Tìm kiếm<br/>(equals, indexOf, contains)"]
    B --> B3["Tách & Chuyển đổi<br/>(split, valueOf, parseInt)"]

    C --> C1["Pattern.compile()"]
    C --> C2["Matcher (matches, lookingAt, find)"]

    D --> D1["Math (PI, sqrt, log, min, max)"]
    D --> D2["BigInteger & BigDecimal"]

    E --> E1["Local: LocalDate, LocalTime, LocalDateTime"]
    E --> E2["Múi giờ & Dấu thời gian: ZonedDateTime, Instant"]
    E --> E3["Định dạng: DateTimeFormatter"]

```

### 4.2. Sơ đồ luồng hoạt động của `Pattern` và `Matcher` (`java.util.regex`)

```mermaid
flowchart LR
    R(["Chuỗi Regex<br/>(String patternStr)"]) --> P["Pattern.compile(patternStr)<br/>Biên dịch thành đối tượng Pattern"]
    I(["Văn bản đầu vào<br/>(CharSequence input)"]) --> M["pattern.matcher(input)<br/>Tạo đối tượng Matcher"]
    P --> M
    M --> C{"Chọn chế độ<br/>đối chiếu"}
    C -- "Toàn bộ chuỗi" --> M1["matcher.matches()<br/>Trả về boolean"]
    C -- "Từ đầu chuỗi" --> M2["matcher.lookingAt()<br/>Trả về boolean"]
    C -- "Tìm mọi vị trí khớp" --> M3["while (matcher.find())<br/>Trích xuất group() / start() / end()"]

```

### 4.3. Bảng tóm tắt các phương thức quan trọng của lớp `String` *(tr. 242)*

*(Tổng hợp trực tiếp từ bảng "String Method Summary" tại trang 242 của giáo trình).*

| Phương thức (Method) | Chức năng theo giáo trình *(tr. 242)* | 
| ----- | ----- | 
| `intern()` | Lấy về một thể hiện duy nhất của chuỗi từ bể chuỗi dùng chung toàn cục (global shared-string pool). | 
| `isBlank()` | Trả về `true` nếu chuỗi có độ dài bằng `$0$` hoặc chỉ chứa các ký tự khoảng trắng (whitespace). | 
| `isEmpty()` | Trả về `true` nếu chuỗi có độ dài bằng `$0$`. | 
| `lastIndexOf()` | Tìm kiếm vị trí xuất hiện cuối cùng của một ký tự hoặc chuỗi con bên trong chuỗi. | 
| `length()` | Trả về độ dài (số lượng ký tự) của chuỗi. | 
| `lines()` | Trả về một luồng (`Stream<String>`) gồm các dòng được phân tách bởi ký tự xuống dòng. | 
| `matches()` | Xác định xem **toàn bộ** chuỗi có khớp với một mẫu biểu thức chính quy (regex) hay không. | 
| `regionMatches()` | Kiểm tra xem một vùng của chuỗi có khớp với vùng chỉ định của chuỗi khác hay không. | 
| `repeat()` | Trả về một chuỗi mới là sự nối lặp lại của chuỗi hiện tại với số lần cho trước. | 
| `replace()` | Thay thế tất cả các lần xuất hiện của một ký tự (hoặc chuỗi con) bằng ký tự/chuỗi mới. | 
| `replaceAll()` | Thay thế tất cả các phân đoạn khớp với mẫu biểu thức chính quy bằng chuỗi thay thế. | 
| `replaceFirst()` | Thay thế phân đoạn **đầu tiên** khớp với mẫu biểu thức chính quy bằng chuỗi thay thế. | 
| `split()` | Tách chuỗi thành một mảng các chuỗi (`String[]`) sử dụng mẫu regex làm dấu phân cách. | 
| `startsWith()` | Kiểm tra xem chuỗi có bắt đầu bằng tiền tố (prefix) chỉ định hay không. | 
| `strip()` | Xóa khoảng trắng ở đầu và cuối chuỗi theo chuẩn Unicode (`Character.isWhitespace()`). | 
| `stripLeading()` | Xóa khoảng trắng ở đầu chuỗi (tương tự `strip()`). | 
| `stripTrailing()` | Xóa khoảng trắng ở cuối chuỗi (tương tự `strip()`). | 
| `substring()` | Trả về một chuỗi con được cắt từ chuỗi gốc. | 
| `toCharArray()` | Chuyển đổi và trả về mảng ký tự (`char[]`) từ chuỗi. | 
| `toLowerCase()` | Chuyển đổi toàn bộ chuỗi sang chữ thường. | 
| `toString()` | Trả về giá trị biểu diễn dạng chuỗi của một đối tượng. | 
| `toUpperCase()` | Chuyển đổi toàn bộ chuỗi sang chữ in hoa. | 
| `trim()` | Xóa khoảng trắng đầu/cuối chuỗi (định nghĩa là mọi ký tự có mã Unicode `$\le 32$` — ký tự dấu cách ASCII). | 
| `valueOf()` | Phương thức tĩnh trả về biểu diễn dạng chuỗi của một giá trị bất kỳ (nguyên thủy hoặc đối tượng). | 

### 4.4. Bảng các ký hiệu Biểu thức chính quy (Regex Notation) tiêu biểu

*(Tổng hợp từ các mục xuất hiện trong Chương 8 & Index tr. 246–251, 510–527, kết hợp `[Kiến thức bổ sung]` để hoàn thiện bảng tra cứu do phần giữa tr. 246–251 bị khuyết trong bản trích xuất).*

| Nhóm ký hiệu | Ký hiệu | Ý nghĩa & Mô tả | Nguồn trích xuất | 
| ----- | ----- | ----- | ----- | 
| **Ký tự thoát (Escapes)** | `\` | Tiền tố thoát ký tự đặc biệt (trong chuỗi Java phải viết là `\\`) | *tr. 246; Index tr. 510, 514* | 
| **Lớp ký tự (Character Classes)** | `[abc]`, `[a-z]` | Khớp một ký tự bất kỳ nằm trong tập hợp hoặc dải ký tự | *tr. 248; Index tr. 511, 517* | 
| **Ký tự số (Digits)** | `\d`, `\D` | `\d`: một chữ số (`[0-9]`); `\D`: không phải chữ số (`[^0-9]`) | *tr. 248; Index tr. 513* | 
| **Ký tự từ & khoảng trắng** | `\w`, `\W`, `\s`, `\S` | `\w`: chữ cái/số/gạch dưới; `\s`: khoảng trắng (space, tab, newline) | `[Kiến thức bổ sung]` | 
| **Lượng từ (Quantifiers)** | `*`, `+`, `?`, `{n,m}` | `*`: lặp `$0$` hoặc nhiều lần; `+`: lặp `$1$` hoặc nhiều lần; `?`: `$0$` hoặc `$1$` lần | *tr. 250; Index tr. 510, 518* | 
| **Hoặc (Alternation)** | `|` | Khớp biểu thức bên trái **hoặc** biểu thức bên phải (ví dụ `cat|dog`) | *tr. 251; Index tr. 510, 527* | 
| **Neo vị trí (Anchors)** | `^`, `$` | `^`: bắt đầu dòng/chuỗi; `$`: kết thúc dòng/chuỗi | `[Kiến thức bổ sung]` | 

---

## 5. Ví dụ code có giải thích từng phần và kết quả mong đợi

### Ví dụ 1: Tạo chuỗi từ mảng ký tự và phân biệt `==` với `equals()` *(tr. 238, 240)*

```
// Trích đoạn từ mục Constructing Strings & Comparing Strings (tr. 238, 240)
char[] data = new char[] { 'L', 'e', 'm', 'm', 'i', 'n', 'g' };
String lemming = new String(data);

String foo1 = "foo";
String foo2 = String.valueOf(new char[] { 'f', 'o', 'o' });

System.out.println("lemming: " + lemming);
System.out.println("foo1 == foo2: " + (foo1 == foo2));
System.out.println("foo1.equals(foo2): " + foo1.equals(foo2));

```

* **Giải thích từng phần:**
  * `new String(data)`: Khởi tạo một đối tượng `String` mới bằng cách sao chép nội dung từ mảng ký tự `data` *(tr. 238)*.
  * `foo1 == foo2`: So sánh địa chỉ tham chiếu của hằng chuỗi `"foo"` (trong String Pool) với đối tượng chuỗi mới tạo qua `String.valueOf(...)` *(tr. 240)*.
  * `foo1.equals(foo2)`: So sánh giá trị từng ký tự của hai chuỗi *(tr. 240)*.
* **Kết quả mong đợi:**
  ```
  lemming: Lemming
  foo1 == foo2: false
  foo1.equals(foo2): true
  
  ```

### Ví dụ 2: Tách chuỗi dữ liệu CSV bằng `String.split()` *(tr. 244–245)*

```
// Dữ liệu mẫu trích từ trang 244, minh họa phương thức split() (tr. 244–245)
String line1 = "Now is the time for all good people";
String[] words = line1.split(" ");

String csvLine = "4231, Java Programming, 1000.00";
// [Kiến thức bổ sung] Dùng regex ",\\s*" để tách dấu phẩy kèm khoảng trắng thừa
String[] fields = csvLine.split(",\\s*");

System.out.println("Số từ dòng 1: " + words.length);
System.out.println("Mã séc: " + fields[0] + " | Mô tả: " + fields[1] + " | Số tiền: " + fields[2]);

```

* **Giải thích từng phần:**
  * `line1.split(" ")`: Tách chuỗi dựa trên dấu cách đơn, trả về mảng `String[]` gồm 8 từ *(tr. 244–245)*.
  * `csvLine.split(",\\s*")`: Sử dụng biểu thức chính quy tách theo dấu phẩy và loại bỏ luôn các khoảng trắng theo sau dấu phẩy.
* **Kết quả mong đợi:**
  ```
  Số từ dòng 1: 8
  Mã séc: 4231 | Mô tả: Java Programming | Số tiền: 1000.00
  
  ```

### Ví dụ 3: Đối chiếu mẫu bằng `Pattern` và `Matcher` `[Kiến thức bổ sung]`

*(Minh họa chi tiết API `java.util.regex` được đề cập ở tr. 252–256 do đoạn code gốc bị cắt).*

```
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RegexDemo {
    public static void main(String[] args) {
        String text = "Liên hệ hỗ trợ: support@example.com hoặc admin@domain.org";
        // Biên dịch mẫu tìm kiếm địa chỉ email cơ bản
        Pattern pattern = Pattern.compile("[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}");
        Matcher matcher = pattern.matcher(text);

        while (matcher.find()) {
            System.out.println("Tìm thấy email: " + matcher.group()
                    + " (tại vị trí " + matcher.start() + "-" + matcher.end() + ")");
        }
    }
}

```

* **Giải thích từng phần:**
  * `Pattern.compile(...)`: Biên dịch chuỗi regex (lưu ý dùng `\\` trong chuỗi Java để biểu diễn ký tự thoát `\` của regex) *(tr. 246, 252)*.
  * `matcher.find()`: Duyệt tìm từng chuỗi con khớp với mẫu trong văn bản đầu vào; `matcher.group()` trích xuất chuỗi vừa khớp được *(tr. 256)*.
* **Kết quả mong đợi:**
  ```
  Tìm thấy email: support@example.com (tại vị trí 17-36)
  Tìm thấy email: admin@domain.org (tại vị trí 42-58)
  
  ```

### Ví dụ 4: Thao tác và Định dạng Ngày/Giờ với `java.time` `[Kiến thức bổ sung]`

*(Minh họa các lớp `LocalDate`, `DateTimeFormatter` và phương thức `ofPattern()`, `parse()`, `plusDays()`, `format()` được liệt kê ở tr. 263–269).*

```
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class DateTimeDemo {
    public static void main(String[] args) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        LocalDate startDate = LocalDate.parse("01/12/2026", fmt);
        LocalDate deadline = startDate.plusDays(14);

        long daysBetween = ChronoUnit.DAYS.between(startDate, deadline);
        System.out.println("Ngày bắt đầu: " + startDate.format(fmt));
        System.out.println("Hạn nộp bài:  " + deadline.format(fmt));
        System.out.println("Khoảng cách:  " + daysBetween + " ngày");
    }
}

```

* **Giải thích từng phần:**
  * `DateTimeFormatter.ofPattern("dd/MM/yyyy")`: Tạo khuôn mẫu định dạng ngày/tháng/năm *(tr. 266)*.
  * `startDate.plusDays(14)`: Trả về một đối tượng `LocalDate` mới cộng thêm 14 ngày (tính chất bất biến) *(tr. 264)*.
  * `ChronoUnit.DAYS.between(...)`: Tính khoảng cách giữa hai mốc ngày *(tr. 264)*.
* **Kết quả mong đợi:**
  ```
  Ngày bắt đầu: 01/12/2026
  Hạn nộp bài:  15/12/2026
  Khoảng cách:  14 ngày
  
  ```

---

## 6. Các lỗi phổ biến và cách tránh

1. **Dùng toán tử `==` để so sánh nội dung hai chuỗi `String` *(tr. 240)*:**
   * *Lỗi:* Viết `if (input == "yes")` hoặc `foo1 == foo2`. Toán tử `==` chỉ kiểm tra xem hai biến có trỏ tới cùng một địa chỉ đối tượng hay không, dẫn đến sai logic khi chuỗi được tạo động từ bàn phím, tệp tin hoặc mạng.
   * *Cách tránh:* Luôn sử dụng `str1.equals(str2)` hoặc `str1.equalsIgnoreCase(str2)` *(tr. 240)*.
2. **Bỏ quên tính bất biến (Immutability) của `String` *(tr. 237)*:**
   * *Lỗi:* Gọi `str.trim();` hoặc `str.toUpperCase();` mà không gán lại kết quả vào biến, khiến giá trị của `str` không hề thay đổi.
   * *Cách tránh:* Luôn gán lại giá trị trả về: `str = str.strip();` (hoặc dùng `StringBuilder` nếu cần nối chuỗi lặp đi lặp lại trong vòng lặp lớn `[Kiến thức bổ sung]`).
3. **Thiếu dấu gạch chéo ngược kép `\\` trong chuỗi Regex của Java *(tr. 246)*:**
   * *Lỗi:* Viết `Pattern.compile("\d+")` gây lỗi biên dịch `illegal escape character` vì trình biên dịch Java diễn giải `\d` trước khi truyền cho bộ máy Regex.
   * *Cách tránh:* Viết hai dấu gạch chéo ngược `\\` cho mọi ký tự thoát regex trong chuỗi Java (ví dụ: `"\\d+"`, `"\\s+"`, `"\\."`).
4. **Cố tình khởi tạo đối tượng từ lớp `java.lang.Math` *(Chương 5 Footnote 4, tr. 147; Chương 8, tr. 258)*:**
   * *Lỗi:* Viết `Math m = new Math();` gây lỗi biên dịch vì constructor của `Math` là `private`.
   * *Cách tránh:* Gọi trực tiếp các hằng số và phương thức qua tên lớp: `Math.PI`, `Math.sqrt(...)`, `Math.max(...)`.
5. **Dùng `double` / `float` cho các phép tính tài chính, tiền tệ *(tr. 95, 261)*:**
   * *Lỗi:* Số thực dấu phẩy động chuẩn IEEE 754 gây ra sai số làm tròn nhị phân (ví dụ `0.1 + 0.2 = 0.30000000000000004`).
   * *Cách tránh:* Sử dụng lớp `java.math.BigDecimal` (khởi tạo từ chuỗi `new BigDecimal("0.1")`) cho các bài toán tiền tệ hoặc yêu cầu độ chính xác tuyệt đối.
6. **Không bắt ngoại lệ khi phân tích số hoặc ngày giờ từ chuỗi đầu vào *(tr. 244, 268)*:**
   * *Lỗi:* Gọi `Integer.parseInt(userInput)` hoặc `LocalDate.parse(dateStr, formatter)` trực tiếp trên dữ liệu người dùng nhập mà không kiểm tra, làm chương trình sập với `NumberFormatException` hoặc `DateTimeParseException`.
   * *Cách tránh:* Luôn bọc lời gọi `parse` trong khối `try/catch` để thông báo lỗi thân thiện và yêu cầu nhập lại.
7. **Nhầm lẫn giữa `trim()` và `strip()` *(Bảng tr. 242)*:**
   * *Lỗi:* Dùng `trim()` trên văn bản quốc tế chứa các ký tự khoảng trắng Unicode đặc biệt (như non-breaking space `\u00A0` hoặc ideographic space `\u3000`), dẫn đến không xóa được khoảng trắng vì `trim()` chỉ xóa ký tự có mã Unicode `$\le 32$`.
   * *Cách tránh:* Ưu tiên dùng `strip()`, `stripLeading()`, `stripTrailing()` (hỗ trợ đầy đủ chuẩn Unicode `Character.isWhitespace()`).

---

## 7. So sánh các công nghệ hoặc phương pháp liên quan

### 7.1. So sánh `String.matches()` vs. `Pattern` & `Matcher` *(tr. 242, 252–256)*

| Tiêu chí | `String.matches(regex)` | `Pattern.compile(regex)` + `Matcher` |
| :--- | :--- | :--- |
| **Cách dùng** | Gọi trực tiếp trên đối tượng `String`, ngắn gọn 1 dòng *(tr. 242)*. | Biên dịch trước thành `Pattern`, sau đó tạo `Matcher` cho từng chuỗi *(tr. 252–255)*. |
| **Hiệu năng** | Biên dịch lại biểu thức regex **mỗi lần gọi**, chậm nếu đặt trong vòng lặp. | Biên dịch **1 lần duy nhất**, tái sử dụng `Pattern` nhiều lần với tốc độ cao. |
| **Phạm vi khớp** | Luôn ép khớp **toàn bộ** chuỗi (tương đương `Matcher.matches()`) *(tr. 242)*. | Linh hoạt: khớp toàn bộ (`matches()`), khớp đầu (`lookingAt()`), hoặc tìm nhiều vị trí (`find()`) *(tr. 255–256)*. |

### 7.2. So sánh `double` (Nguyên thủy) vs. `BigDecimal` (Lớp tiện ích) *(tr. 94–95, 261)*

| Tiêu chí | `double` (`primitive`) | `java.math.BigDecimal` |
| :--- | :--- | :--- |
| **Độ chính xác** | Hữu hạn ($15$ chữ số thập phân có nghĩa, chuẩn IEEE 754) *(tr. 94)*. | Chính xác tùy ý (arbitrary-precision), không sai số thập phân *(tr. 261)*. |
| **Tốc độ xử lý** | Rất nhanh, thực thi trực tiếp trên phần cứng FPU *(tr. 94)*. | Chậm hơn đáng kể do tính toán bằng phần mềm trên đối tượng. |
| **Cú pháp toán học** | Dùng toán tử trực tiếp (`+`, `-`, `*`, `/`). | Phải gọi phương thức (`add()`, `subtract()`, `multiply()`, `divide()`). |
| **Ứng dụng phù hợp** | Đồ họa, game (tọa độ vật lý), tính toán khoa học kỹ thuật. | Kế toán, ngân hàng, thanh toán tài chính, thuế. |

### 7.3. So sánh API Ngày/Giờ cũ (`java.util.Date`) vs. API mới (`java.time`) *(tr. 262–270; Phụ lục B tr. 483)*

| Đặc điểm | `java.util.Date` & `DateFormat` (Cũ) | `java.time` (`LocalDate`, `ZonedDateTime`, `DateTimeFormatter`) |
| :--- | :--- | :--- |
| **Tính bất biến (Immutability)** | Có thể thay đổi trạng thái (mutable), dễ gây lỗi khi truyền tham chiếu. | **Bất biến hoàn toàn (immutable)** và an toàn đa luồng (thread-safe). |
| **Thiết kế API** | Lẫn lộn giữa ngày, giờ và múi giờ; tháng đánh số từ `$0$` (0 = tháng 1). | Tách bạch rõ ràng: `LocalDate`, `LocalTime`, `ZonedDateTime`, `Instant`; tháng đánh số chuẩn từ `$1$` đến `$12$`. |
| **Định dạng & Phân tích** | `SimpleDateFormat` không an toàn luồng (not thread-safe). | `DateTimeFormatter` bất biến, dùng chung an toàn giữa nhiều luồng *(tr. 266)*. |

---

## 8. 10 câu hỏi ôn tập kèm đáp án

> *Ghi chú: Câu 1 và Câu 2 được trích trực tiếp từ mục Review Questions (tr. 271) và Phụ lục B (tr. 483) của giáo trình (đây là 2 câu duy nhất có trong Phụ lục B cho Chương 8; Câu 7 ở tr. 271 có đề bài nhưng thiếu đáp án trong Phụ lục B nên được giải thích bổ sung). Câu 3 đến Câu 10 là **`[Kiến thức bổ sung - Giảng viên biên soạn]`** bám sát trọng tâm Chương 8.*

**Câu 1 *(Giáo trình — tr. 271, đáp án tr. 483)*:** Lớp nào chứa hằng số `$\pi$` (`PI`)? Bạn có cần phải nhập (`import`) lớp đó để sử dụng `$\pi$` hay không?
* **Đáp án:** Lớp `java.lang.Math` chứa hằng số `PI` (`Math.PI`). Tất cả các lớp trong gói `java.lang` đều được tự động nhập mặc định nên không cần câu lệnh `import` tường minh.

**Câu 2 *(Giáo trình — tr. 271, đáp án tr. 483)*:** Gói (package) nào chứa các lớp thay thế mới và tốt hơn cho lớp nguyên thủy `java.util.Date` ban đầu?
* **Đáp án:** Gói **`java.time`** chứa các lớp hiện đại, chất lượng cao để xử lý ngày (`LocalDate`), giờ (`LocalTime`), dấu thời gian (`Instant`), múi giờ (`ZonedDateTime`) và khoảng thời gian.

**Câu 3 *(Đề bài từ tr. 271; Giải thích `[Kiến thức bổ sung]`)*:** Toán tử nào dùng để nối chuỗi (`concatenate strings`) trong Java?
* **Đáp án:** Toán tử cộng **`+`** (và toán tử gán kết hợp `+=`). Khi một trong hai toán hạng là `String`, Java sẽ tự động chuyển toán hạng còn lại sang chuỗi và ghép chúng lại thành một đối tượng `String` mới *(tr. 101, 114)*.

**Câu 4 `[Kiến thức bổ sung]`:** Giải thích sự khác biệt giữa `str.isEmpty()` và `str.isBlank()` trong lớp `String` *(Bảng tr. 242)*.
* **Đáp án:** `str.isEmpty()` chỉ trả về `true` khi độ dài chuỗi bằng `$0$` (`""`). Trong khi đó, `str.isBlank()` trả về `true` khi chuỗi rỗng (`""`) **hoặc** chỉ chứa các ký tự khoảng trắng (như `"   "`, `"\t\n"`).

**Câu 5 `[Kiến thức bổ sung]`:** Tại sao đoạn mã `String s = "Java"; s.toUpperCase(); System.out.println(s);` vẫn in ra `"Java"` thay vì `"JAVA"`?
* **Đáp án:** Vì đối tượng `String` trong Java có tính **bất biến (immutability)** *(tr. 237)*. Lời gọi `s.toUpperCase()` tạo ra một đối tượng `String` mới mang giá trị `"JAVA"` nhưng không làm thay đổi đối tượng gốc mà biến `s` đang trỏ tới. Muốn cập nhật, phải viết `s = s.toUpperCase();`.

**Câu 6 `[Kiến thức bổ sung]`:** Trong gói `java.util.regex`, sự khác nhau cơ bản giữa `matcher.matches()` và `matcher.find()` là gì *(tr. 255–256)*?
* **Đáp án:** `matcher.matches()` yêu cầu **toàn bộ** chuỗi đầu vào từ đầu đến cuối phải khớp với biểu thức chính quy; còn `matcher.find()` tìm kiếm **bất kỳ chuỗi con nào** bên trong chuỗi đầu vào khớp với biểu thức chính quy (và có thể gọi lặp lại để tìm tất cả các vị trí khớp).

**Câu 7 `[Kiến thức bổ sung]`:** Khi viết biểu thức chính quy trong mã nguồn Java để khớp với dấu chấm thập phân `.` (ví dụ trong số `3.14`), tại sao ta phải viết `"\\."` thay vì `"."`?
* **Đáp án:** Trong regex, dấu chấm đơn `.` là ký tự đại diện khớp với **mọi ký tự bất kỳ**. Để khớp đúng ký tự dấu chấm theo nghĩa đen, ta phải thoát nó bằng `\.` trong regex; và vì dấu `\` cũng là ký tự thoát của chuỗi Java nên phải viết gấp đôi thành `"\\."` *(tr. 246)*.

**Câu 8 `[Kiến thức bổ sung]`:** Sự khác biệt giữa `LocalDateTime` và `ZonedDateTime` trong gói `java.time` là gì *(tr. 263, 265)*?
* **Đáp án:** `LocalDateTime` chỉ lưu trữ ngày và giờ cục bộ mà **không gắn thông tin múi giờ** (ví dụ: ngày sinh nhật, giờ mở cửa hàng). Ngược lại, `ZonedDateTime` gắn liền với một múi giờ cụ thể (`ZoneId`, ví dụ `Asia/Ho_Chi_Minh`), giúp tính toán chính xác giờ chuyển đổi giữa các quốc gia và quy tắc giờ mùa hè (DST).

**Câu 9 `[Kiến thức bổ sung]`:** Điều gì xảy ra nếu bạn cố gắng truyền một chuỗi `"abc"` vào phương thức `Integer.parseInt("abc")` *(tr. 244)*?
* **Đáp án:** Chương trình sẽ ném ra ngoại lệ không kiểm tra (unchecked exception) loại **`NumberFormatException`** tại thời điểm chạy *(Chương 6, tr. 192)*.

**Câu 10 `[Kiến thức bổ sung]`:** Tại sao phương thức `trim()` bị coi là lỗi thời so với `strip()` khi xử lý văn bản Unicode hiện đại *(Bảng tr. 242)*?
* **Đáp án:** Vì `trim()` chỉ loại bỏ các ký tự ở đầu/cuối có mã Unicode nhỏ hơn hoặc bằng `$32$` (chỉ bao gồm dấu cách ASCII và các ký tự điều khiển cơ bản), trong khi `strip()` nhận diện và loại bỏ toàn bộ các ký tự khoảng trắng theo tiêu chuẩn Unicode hiện hành (`Character.isWhitespace()`).

---

## 9. 5 bài tập thực hành tăng dần độ khó

### Bài 1 (Mức độ 1 — Cơ bản): Xử lý tham số dòng lệnh nâng cấp `HelloChapter8` *(Giáo trình — Code Exercises, tr. 271–272)*

Mã thực hành: [HelloChapter8.java](HelloChapter8.java).

* **Đề bài:** Xây dựng lớp `HelloChapter8` nhận `0`, `1` hoặc `2` tham số từ mảng `String[] args` của phương thức `main()`:
  * `0` tham số: Hiển thị thông báo `"Hello, utilities!"` ở vị trí mặc định (giữa cửa sổ hoặc in kèm tọa độ mặc định).
  * `1` tham số: Dùng tham số thứ nhất (`args[0]`) làm nội dung thông báo.
  * `2` tham số: Dùng `args[0]` làm thông báo; dùng `args[1]` có dạng `"x,y"` (ví dụ `"20,20"`), sử dụng `String.split(",")` và `Integer.parseInt()` để tách và chuyển thành hai tọa độ nguyên `x` và `y`.
  * Từ `3` tham số trở lên: In thông báo lỗi ra `System.err` và thoát chương trình (`System.exit(1)`).
* **Gợi ý:** Bắt ngoại lệ `NumberFormatException` nếu tham số thứ hai không đúng định dạng `"x,y"`.

### Bài 2 (Mức độ 2 — Trung bình thấp): Chuẩn hóa văn bản và thống kê từ khóa `[Kiến thức bổ sung]`

Mã thực hành: [TextKeywordStatistics.java](TextKeywordStatistics.java).

* **Đề bài:** Cho một đoạn văn bản thô có nhiều khoảng trắng thừa ở đầu, cuối và giữa các từ (ví dụ: `"   Java   21   is   powerful   and   modern!  "`). Hãy viết chương trình:
  1. Xóa khoảng trắng hai đầu bằng `strip()`.
  2. Tách thành mảng các từ bằng `split("\\s+")` và in ra tổng số từ.
  3. Đếm số lần xuất hiện của từ `"java"` (không phân biệt chữ hoa/thường).
* **Gợi ý:** Kết hợp `toLowerCase()` và `equals("java")` khi duyệt mảng kết quả.

### Bài 3 (Mức độ 3 — Trung bình): Trích xuất thông tin hóa đơn bằng `Pattern` và `Matcher` `[Kiến thức bổ sung]`

Mã thực hành: [InvoiceExtractor.java](InvoiceExtractor.java).

* **Đề bài:** Cho một chuỗi nhật ký giao dịch:
  `"Mã ĐH: #ORD-2026-001 | Số tiền: 1250.50 USD; Mã ĐH: #ORD-2026-042 | Số tiền: 89.00 USD"`.
  Sử dụng `Pattern` và `Matcher` với nhóm bắt giữ (capturing groups `(...)`) để trích xuất và in ra từng cặp **(Mã đơn hàng, Số tiền)**, đồng thời tính tổng số tiền của tất cả đơn hàng bằng `BigDecimal`.
* **Gợi ý:** Mẫu regex gợi ý: `"#(ORD-\\d{4}-\\d{3})\\s*\\|\\s*Số tiền:\\s*(\\d+\\.\\d{2})"`, dùng `matcher.group(1)` và `matcher.group(2)`.

### Bài 4 (Mức độ 4 — Trung bình khá): Máy tính đếm ngược & Chuyển đổi múi giờ sự kiện `[Kiến thức bổ sung]`

Mã thực hành: [EventCountdown.java](EventCountdown.java).

* **Đề bài:** Viết chương trình nhận vào một chuỗi ngày giờ diễn ra hội thảo quốc tế theo định dạng `"dd/MM/yyyy HH:mm"` tại múi giờ `"Asia/Ho_Chi_Minh"`.
  1. Phân tích chuỗi thành `LocalDateTime` bằng `DateTimeFormatter`, sau đó gắn múi giờ Việt Nam để tạo `ZonedDateTime`.
  2. Quy đổi thời điểm đó sang múi giờ `"America/New_York"` và `"Europe/London"`, in ra định dạng dễ đọc.
  3. Tính xem từ thời điểm hiện tại (`ZonedDateTime.now()`) còn bao nhiêu ngày và giờ nữa thì sự kiện bắt đầu (hoặc báo sự kiện đã diễn ra nếu ở quá khứ).
* **Gợi ý:** Sử dụng `ZonedDateTime.of(localDateTime, ZoneId.of("Asia/Ho_Chi_Minh"))`, phương thức `.withZoneSameInstant(...)` và `ChronoUnit.HOURS.between(...)`.

### Bài 5 (Mức độ 5 — Nâng cao): Bộ phân tích & kiểm thử độ mạnh mật khẩu đa tiêu chí `[Kiến thức bổ sung]`

Mã thực hành: [PasswordValidator.java](PasswordValidator.java).

* **Đề bài:** Xây dựng lớp `PasswordValidator` kiểm tra một danh sách mật khẩu đầu vào dựa trên 5 quy tắc sử dụng `String` và `java.util.regex`:
  1. Độ dài từ `$8$` đến `$32$` ký tự (`length()`).
  2. Không chứa khoảng trắng (`!password.matches(".*\\s.*")`).
  3. Có ít nhất `$1$` chữ cái in hoa (`[A-Z]`), `$1$` chữ cái thường (`[a-z]`), `$1$` chữ số (`\\d`) và `$1$` ký tự đặc biệt (`[!@#$%^&*]`).
  4. Không chứa chuỗi con `"password"` hoặc `"123456"` (không phân biệt hoa/thường).
  In ra báo cáo chi tiết mật khẩu nào đạt chuẩn (`VALID`) và liệt kê cụ thể các lỗi vi phạm của mật khẩu không đạt (`INVALID`).

---

## 10. Mini Project áp dụng kiến thức của chương `[Kiến thức bổ sung]`

### Tên dự án: Hệ thống Phân tích Nhật ký Giao dịch & Báo cáo Tài chính (`TransactionLogParser`)

Mã thực hành: [TransactionLogParser.java](TransactionLogParser.java). Bản thực hành dùng `ResolverStyle.STRICT` và mẫu năm `uuuu` để từ chối ngày không hợp lệ, đồng thời xử lý nhật ký rỗng và giao dịch có giá trị `0.00`.

* **Mục tiêu:** Tổng hợp toàn bộ kiến thức Chương 8 (`String`, `split()`, `strip()`, `Pattern`/`Matcher`, `BigDecimal`, `Math`, `LocalDateTime`, `DateTimeFormatter`, `ChronoUnit`) để phân tích dữ liệu nhật ký giao dịch thô, phát hiện dòng lỗi định dạng, tính toán doanh thu chính xác tuyệt đối và thống kê thời gian xử lý.

### Kiến trúc luồng xử lý (Mermaid Flowchart)

```mermaid
flowchart TD
    A(["Dữ liệu nhật ký thô<br/>(Multi-line Text Block)"]) --> B["Tách từng dòng bằng<br/>rawLogs.lines() / split()"]
    B --> C["Đối chiếu cấu trúc dòng bằng<br/>Pattern & Matcher"]
    C --> D{"Dòng hợp lệ?"}
    D -- "Không khớp Regex / Lỗi ngày" --> E["Ghi nhận vào danh sách<br/>Dòng lỗi (Malformed Logs)"]
    D -- "Hợp lệ" --> F["Parse thời gian (DateTimeFormatter)<br/>& Parse số tiền (BigDecimal)"]
    F --> G["Cộng dồn doanh thu chính xác<br/>& Tìm giao dịch lớn nhất"]
    E --> H{"Còn dòng tiếp theo?"}
    G --> H
    H -- "Có" --> C
    H -- "Không" --> I(["Xuất Báo cáo Tổng hợp & Cảnh báo"])

```

### Mã nguồn đầy đủ (`TransactionLogParser.java`)

```
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Mini Project Chương 8: Hệ thống Phân tích Nhật ký Giao dịch & Báo cáo Tài chính
 * Áp dụng: Text Blocks, String methods, Pattern/Matcher, BigDecimal,
 * Math, LocalDateTime và DateTimeFormatter.
 */
public class TransactionLogParser {

    public static void main(String[] args) {
        // 1. Khối văn bản (Text Block - tr. 238) chứa dữ liệu nhật ký giao dịch thô
        String rawLogs = """
                [2026-12-01 08:15:30] TXN-1001 | CUSTOMER: Nguyen Van A | AMOUNT: 1250.75 | STATUS: SUCCESS
                [2026-12-01 09:42:10] TXN-1002 | CUSTOMER: Tran Thi B   | AMOUNT: 340.20  | STATUS: SUCCESS
                [2026-12-01 10:05:00] TXN-1003 | CUSTOMER: Le Van C     | AMOUNT: 500.00  | STATUS: FAILED
                [2026-12-01 11:30:45] TXN-1004 | CUSTOMER: Pham Minh D  | AMOUNT: 2890.05 | STATUS: SUCCESS
                [INVALID-DATE-LINE]   TXN-9999 | CORRUPTED DATA RECORD
                [2026-12-01 14:20:15] TXN-1005 | CUSTOMER: Hoang Thi E  | AMOUNT: 719.00  | STATUS: SUCCESS
                """;

        // 2. Biên dịch biểu thức chính quy trích xuất 5 trường dữ liệu (tr. 252)
        String regex = "^\\[(\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2})\\]\\s+(TXN-\\d+)\\s+\\|\\s+CUSTOMER:\\s+(.+?)\\s+\\|\\s+AMOUNT:\\s+(\\d+\\.\\d{2})\\s+\\|\\s+STATUS:\\s+(SUCCESS|FAILED)$";
        Pattern logPattern = Pattern.compile(regex);
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        // 3. Khởi tạo các biến thống kê chính xác cao với BigDecimal (tr. 261)
        BigDecimal totalRevenue = BigDecimal.ZERO;
        BigDecimal maxTransaction = BigDecimal.ZERO;
        String topCustomer = "N/A";
        int successCount = 0;
        int failedCount = 0;
        int corruptedCount = 0;

        LocalDateTime firstTimestamp = null;
        LocalDateTime lastTimestamp = null;

        System.out.println("=== BẮT ĐẦU PHÂN TÍCH NHẬT KÝ GIAO DỊCH ===\n");

        // 4. Tách từng dòng và phân tích
        String[] lines = rawLogs.strip().split("\\R");
        for (int i = 0; i < lines.length; i++) {
            String cleanLine = lines[i].strip();
            if (cleanLine.isEmpty()) {
                continue;
            }

            Matcher matcher = logPattern.matcher(cleanLine);
            if (!matcher.matches()) {
                corruptedCount++;
                System.out.println("[CẢNH BÁO] Dòng #" + (i + 1) + " sai định dạng: " + cleanLine);
                continue;
            }

            try {
                // Trích xuất từng nhóm từ Regex
                LocalDateTime timestamp = LocalDateTime.parse(matcher.group(1), timeFormatter);
                String txnId = matcher.group(2);
                String customer = matcher.group(3).strip();
                BigDecimal amount = new BigDecimal(matcher.group(4));
                String status = matcher.group(5);

                // Cập nhật mốc thời gian đầu và cuối
                if (firstTimestamp == null || timestamp.isBefore(firstTimestamp)) {
                    firstTimestamp = timestamp;
                }
                if (lastTimestamp == null || timestamp.isAfter(lastTimestamp)) {
                    lastTimestamp = timestamp;
                }

                // Xử lý nghiệp vụ theo trạng thái giao dịch
                if ("SUCCESS".equals(status)) {
                    successCount++;
                    totalRevenue = totalRevenue.add(amount);

                    if (amount.compareTo(maxTransaction) > 0) {
                        maxTransaction = amount;
                        topCustomer = customer + " (" + txnId + ")";
                    }
                } else {
                    failedCount++;
                }

            } catch (DateTimeParseException | NumberFormatException e) {
                corruptedCount++;
                System.out.println("[LỖI DỮ LIỆU] Dòng #" + (i + 1) + ": " + e.getMessage());
            }
        }

        // 5. Tính giá trị trung bình và khoảng thời gian hoạt động
        BigDecimal averageRevenue = (successCount > 0)
                ? totalRevenue.divide(BigDecimal.valueOf(successCount), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        long activeMinutes = (firstTimestamp != null && lastTimestamp != null)
                ? ChronoUnit.MINUTES.between(firstTimestamp, lastTimestamp)
                : 0;

        // 6. Xuất báo cáo tổng hợp
        System.out.println("\n=== BÁO CÁO TỔNG HỢP TÀI CHÍNH ===");
        System.out.println("- Giao dịch thành công: " + successCount + " | Thất bại: " + failedCount + " | Lỗi định dạng: " + corruptedCount);
        System.out.println("- Tổng doanh thu (chính xác tuyệt đối): $" + totalRevenue);
        System.out.println("- Giá trị trung bình mỗi giao dịch:     $" + averageRevenue);
        System.out.println("- Giao dịch giá trị cao nhất:          $" + maxTransaction + " - " + topCustomer);
        System.out.println("- Tổng thời gian ghi nhận nhật ký:     " + activeMinutes + " phút (" + Math.round(activeMinutes / 60.0 * 10.0) / 10.0 + " giờ)");
    }
}

```

### Kết quả đầu ra mong đợi

```
=== BẮT ĐẦU PHÂN TÍCH NHẬT KÝ GIAO DỊCH ===

[CẢNH BÁO] Dòng #5 sai định dạng: [INVALID-DATE-LINE]   TXN-9999 | CORRUPTED DATA RECORD

=== BÁO CÁO TỔNG HỢP TÀI CHÍNH ===
- Giao dịch thành công: 4 | Thất bại: 1 | Lỗi định dạng: 1
- Tổng doanh thu (chính xác tuyệt đối): $5200.00
- Giá trị trung bình mỗi giao dịch:     $1300.00
- Giao dịch giá trị cao nhất:          $2890.05 - Pham Minh D (TXN-1004)
- Tổng thời gian ghi nhận nhật ký:     364 phút (6.1 giờ)

```
