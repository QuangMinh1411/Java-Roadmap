# Chương 5 — Kế thừa (Inheritance)

**Giáo trình** · Cay S. Horstmann, *Core Java, Volume I — Fundamentals*, ấn bản 14, chương 5, “Inheritance”. Ghi chú dựa trên bản EPUB đã lấy từ thư mục Google Drive ở yêu cầu trước. [Tài liệu nguồn](https://drive.google.com/file/d/11yYRkppN12CR5WpKGiPQ3CDo_WjL3HvN/view)

**Cách đọc ghi chú** · Nhãn **[GT]** chỉ nội dung được diễn giải từ giáo trình, kèm số mục. Nhãn **[BS]** chỉ giải thích sư phạm, ví dụ, bài tập hoặc thiết kế bổ sung do người soạn xây dựng. Mọi đoạn code trong ghi chú đều là ví dụ tự biên soạn, có chỉ rõ mục kiến thức làm cơ sở.

**Dẫn nguồn và khả năng đọc** · EPUB có bố cục co giãn nên không có số trang cố định để đối chiếu. Ghi chú dùng số mục 5.x, số hình và số bảng của nguồn. Đã đọc được văn bản, ba sơ đồ kế thừa ở Hình 5.1–5.3 và ảnh hộp thoại tài nguyên ở Hình 5.4. Các sơ đồ Mermaid dưới đây được vẽ lại hoặc thiết kế thêm và có nhãn tương ứng. Một số lỗi trong ví dụ nguồn được nêu ở phần 6.

**Môi trường ví dụ** · JDK 25, dùng các tính năng đã chính thức phát hành. Giáo trình còn đề cập mẫu kiểu nguyên thủy (primitive type patterns) dạng thử nghiệm (preview) ở mục 5.9. Các ví dụ dưới đây dùng mẫu kiểu tham chiếu. Mỗi ví dụ là một tệp độc lập, tên tệp ghi ngay trước code.

## 1. Mục tiêu học tập và kiến thức tiên quyết

### 1.1. Mục tiêu học tập

**[BS — mục tiêu được hệ thống hóa từ chương]** Sau khi học, người học có thể thực hiện các việc sau.

| Năng lực cần đạt | Minh chứng quan sát được | Mục nguồn làm cơ sở |
| --- | --- | --- |
| Thiết kế cây kế thừa hợp lý | Phân biệt quan hệ “là một” (is-a) với quan hệ “có một” (has-a), giải thích khả năng thay thế lớp cha | 5.1.1, 5.1.4–5.1.5, 5.11 |
| Dự đoán phương thức được gọi | Chỉ ra kiểu khai báo, kiểu thực tế, nạp chồng và ghi đè tại một lời gọi | 5.1.2–5.1.6 |
| Kiểm soát việc mở rộng | Chọn `abstract`, `final`, `sealed`, `non-sealed` theo yêu cầu | 5.1.7, 5.6, 5.8 |
| Xây dựng đối tượng có ngữ nghĩa rõ | Viết `equals`, `hashCode`, `toString` nhất quán | 5.2.2–5.2.5 |
| Dùng danh sách có kiểu | Phân biệt số phần tử với sức chứa, tránh ép kiểu và kiểu thô không cần thiết | 5.3–5.4 |
| Phân tích dữ liệu theo kiểu | Viết `instanceof` và `switch` có mẫu, xử lý `null`, thứ tự và tính bao quát | 5.1.9, 5.9 |
| Đọc cấu trúc kiểu tại thời gian chạy | Lấy `Class`, tra phương thức, tạo đối tượng hoặc mảng bằng phản chiếu | 5.10 |

### 1.2. Kiến thức tiên quyết

**[GT]** Chương 5 tiếp nối kiến thức lớp và đối tượng của chương 4. Cần nắm hàm tạo (constructor), trường dữ liệu (field), phương thức (method), `this`, đóng gói (encapsulation), phạm vi truy cập (access control), gói (package), bản ghi (record) và việc Java truyền tham số theo giá trị (pass-by-value). Phần kiểu dữ liệu, mảng, vòng lặp, `switch` và chuỗi của chương 3 cũng được sử dụng. [Nguồn — mở đầu chương 5, mục 5.1, 5.2, 5.4, 5.9]

**[BS]** Tự kiểm tra trước khi học bằng ba yêu cầu nhỏ. Giải thích được hai biến cùng trỏ đến một đối tượng. Viết được một lớp có trường `private` và hàm tạo khởi tạo trường đó. Duyệt được một mảng đối tượng và gọi phương thức trên từng phần tử. Nếu còn lúng túng, ôn chương 3–4 trước phần liên kết động.

## 2. Các khái niệm quan trọng và định nghĩa chính xác

### 2.1. Kế thừa, kiểu và hành vi

| Khái niệm | Định nghĩa và điểm cần phân biệt | Nguồn [GT] |
| --- | --- | --- |
| Kế thừa (inheritance) | Xây dựng lớp mới từ lớp có sẵn, bổ sung thành phần hoặc ghi đè phương thức. Java dùng `extends` và mỗi lớp có một lớp cha trực tiếp. | 5.1.1, 5.1.4 |
| Lớp cha / lớp con (superclass / subclass) | Lớp con là dạng chuyên biệt của lớp cha. Mỗi đối tượng lớp con vẫn mang phần trạng thái do lớp cha quản lý. | 5.1.1 |
| Kiểu khai báo (declared type) | Kiểu của biến hoặc biểu thức mà trình biên dịch dùng để xác định các thành viên được phép gọi. | 5.1.5–5.1.6 |
| Kiểu thực tế (actual type) | Lớp của đối tượng mà tham chiếu trỏ đến khi chương trình chạy. Kiểu này tham gia lựa chọn phương thức ghi đè. | 5.1.5–5.1.6 |
| Đa hình kiểu con (subtype polymorphism) | Biến kiểu cha có thể tham chiếu đối tượng thuộc nhiều lớp con. Việc gọi phương thức phù hợp với đối tượng thực tế được hỗ trợ bởi liên kết động. | 5.1.5–5.1.6 |
| Ghi đè (overriding) | Lớp con cung cấp cách thực hiện cho phương thức đối tượng có cùng chữ ký với phương thức lớp cha. Kiểu trả về phải tương thích, có thể là kiểu con đối với kiểu tham chiếu. | 5.1.2, 5.1.6 |
| Nạp chồng (overloading) | Các phương thức cùng tên có danh sách kiểu tham số khác nhau. Trình biên dịch giải quyết nạp chồng dựa trên các kiểu đã biết khi biên dịch. | 5.1.6 |
| Chữ ký phương thức (method signature) | Trong các ví dụ phương thức thông thường của chương, gồm tên và danh sách kiểu tham số. Kiểu trả về không phân biệt được hai bản nạp chồng. | 5.1.6 |
| Nguyên lý thay thế (substitution principle) | Đối tượng lớp con dùng được tại nơi cần đối tượng lớp cha, với hành vi phù hợp hợp đồng đã thiết kế. | 5.1.5, 5.11 |
| Ép kiểu xuống (downcasting) | Chuyển cách nhìn một tham chiếu từ kiểu cha sang kiểu con. Phép chuyển được kiểm tra khi chạy và có thể gây `ClassCastException`. | 5.1.8 |

**[GT]** Trường `private` của lớp cha không thể được truy cập trực tiếp từ lớp con. Đối tượng lớp con vẫn có phần trạng thái đó, nhưng đặc tả Java dùng từ “kế thừa” theo nghĩa hẹp nên không xem thành viên `private` là thành viên được thừa kế. Truy cập dữ liệu qua hành vi mà lớp cha cung cấp. [Nguồn — mục 5.1.1–5.1.3]

### 2.2. Các từ khóa điều khiển thiết kế

| Thành phần | Ý nghĩa | Nguồn [GT] |
| --- | --- | --- |
| `super.method()` | Yêu cầu gọi cách thực hiện từ lớp cha. `super` là từ khóa đặc biệt và không phải một biến tham chiếu để gán sang biến khác. | 5.1.2 |
| `super(...)` | Gọi hàm tạo lớp cha để khởi tạo phần trạng thái của lớp cha. | 5.1.3 |
| `final class` | Cấm tạo lớp con. Các trường trong lớp vẫn có thể thay đổi nếu bản thân chúng không được giới hạn phù hợp. | 5.1.7 |
| `final method` | Cấm lớp con ghi đè phương thức đó. | 5.1.7 |
| `abstract class` | Không thể tạo đối tượng trực tiếp. Có thể có trường, hàm tạo, phương thức có thân và phương thức trừu tượng. | 5.6 |
| `abstract method` | Khai báo yêu cầu hành vi mà không cung cấp thân phương thức. Lớp con cụ thể phải thực hiện các phương thức trừu tượng còn thiếu. | 5.6 |
| `enum` | Một lớp có tập thể hiện được xác định bởi các hằng liệt kê. Có thể có trường, phương thức, hàm tạo và thân riêng cho từng hằng. | 5.7 |
| `sealed` + `permits` | Giới hạn các lớp con trực tiếp được phép có. Lớp con trực tiếp phải tiếp tục xác định chính sách bằng `final`, `sealed` hoặc `non-sealed`. | 5.8 |
| Đối sánh mẫu (pattern matching) | Kiểm tra một giá trị theo mẫu kiểu hoặc mẫu bản ghi, đồng thời gắn biến để dùng khi khớp. | 5.1.9, 5.9 |
| Điều kiện bảo vệ (guard) | Điều kiện bổ sung sau `when`. Nhánh chỉ được chọn nếu mẫu khớp và điều kiện đúng. | 5.9.2 |
| Tính bao quát (exhaustiveness) | Các nhánh bao phủ những trường hợp kiểu hoặc giá trị mà trình biên dịch yêu cầu. Một `switch` bao quát vẫn có thể thiếu xử lý `null`. | 5.9.3 |
| Quan hệ chi phối (dominance) | Nhánh đặt trước bao phủ hết trường hợp của nhánh sau khiến nhánh sau không thể được chọn. Các trường hợp chi phối mà trình biên dịch nhận diện sẽ gây lỗi biên dịch. | 5.9.4 |

**[GT]** Trong mô-đun không tên (unnamed module), các lớp con được cho phép của lớp `sealed` phải ở cùng gói. Trong mô-đun có tên (named module), chúng phải ở cùng mô-đun. Khi bỏ `permits`, các lớp con trực tiếp được suy ra phải nằm trong cùng tệp nguồn. [Nguồn — mục 5.8]

**[GT]** Các API quan trọng của kiểu liệt kê gồm `name()` trả tên hằng, `values()` trả mảng các hằng, `valueOf(...)` tìm hằng theo tên và `ordinal()` trả vị trí khai báo tính từ 0. `toString()` mặc định trả tên nhưng có thể được ghi đè, còn `name()` giữ tên khai báo. Hàm tạo của `enum` là `private` và chỉ được dùng khi các hằng được tạo. Có thể so sánh các hằng cùng kiểu bằng `==`. Người dùng không thể tùy ý tạo lớp con của `enum`, nhưng một hằng có thân riêng có thể được triển khai bằng lớp con ẩn danh. [Nguồn — mục 5.7]

### 2.3. Hợp đồng đối tượng và công cụ thời gian chạy

| Khái niệm | Ý nghĩa | Nguồn [GT] |
| --- | --- | --- |
| `Object` | Lớp gốc của hệ thống lớp Java. Mảng cũng là đối tượng, kể cả mảng kiểu nguyên thủy. | 5.2–5.2.1 |
| `equals(Object)` | Kiểm tra sự bằng nhau theo ngữ nghĩa mà lớp quy định. Cài đặt mặc định trong `Object` kiểm tra đồng nhất đối tượng. | 5.2.2–5.2.3 |
| `hashCode()` | Mã số nguyên hỗ trợ cấu trúc băm. Hai đối tượng bằng nhau theo `equals` phải có cùng mã băm. Chiều ngược lại không được bảo đảm. | 5.2.4 |
| `toString()` | Biểu diễn đối tượng thành chuỗi, hữu ích khi kiểm tra trạng thái hoặc in thông tin. | 5.2.5 |
| `ArrayList<E>` | Danh sách dùng mảng nội bộ, tự điều chỉnh sức chứa. Tham số kiểu `E` hỗ trợ kiểm tra kiểu khi biên dịch. | 5.3 |
| Đóng hộp / mở hộp (boxing / unboxing) | Chuyển giữa kiểu nguyên thủy và lớp bao tương ứng, như `int` và `Integer`. Trình biên dịch chèn các lời gọi cần thiết. | 5.4 |
| Tham số biến thiên (varargs) | Tham số dạng `T...` nhận số đối số thay đổi, được xử lý như `T[]` trong thân phương thức. | 5.5 |
| Phản chiếu (reflection) | Truy vấn hoặc thao tác cấu trúc kiểu và thành viên tại thời gian chạy bằng `Class`, `Field`, `Method`, `Constructor` và các API liên quan. | 5.10 |
| Tài nguyên (resource) | Tệp dữ liệu đi kèm mã chương trình, có thể nằm trong JAR và được tìm qua lớp hoặc bộ nạp lớp. | 5.10.3 |

**[GT]** Tám cặp kiểu nguyên thủy và lớp bao (wrapper) tương ứng là `byte`–`Byte`, `short`–`Short`, `int`–`Integer`, `long`–`Long`, `float`–`Float`, `double`–`Double`, `char`–`Character`, `boolean`–`Boolean`. Các lớp bao là bất biến và không thể có lớp con. Tham số kiểu của `ArrayList` cần kiểu tham chiếu, vì vậy dùng `ArrayList<Integer>` để giữ các số nguyên có đóng hộp. [Nguồn — mục 5.4]

**[BS — bổ sung quy tắc cú pháp]** Một phương thức chỉ có tối đa một tham số biến thiên và tham số đó phải đứng cuối danh sách tham số. Chẳng hạn, phương thức nhận tên báo cáo trước rồi nhận `int... scores` ở cuối là một cách dùng hợp lệ.

## 3. Giải thích nguyên lý hoạt động từng bước

### 3.1. Tạo đối tượng lớp con

**[GT — mục 5.1.3, 5.1.7]** Với hàm tạo thông thường có `super(...)` ở đầu, có thể đọc trình tự như sau.

1. Chương trình yêu cầu tạo đối tượng lớp con, chẳng hạn `Manager`.
2. Hàm tạo lớp con gọi hàm tạo lớp cha với các đối số tương ứng.
3. Phần khởi tạo của lớp cha được thực hiện trước khi phần còn lại của hàm tạo lớp con chạy.
4. Lớp con hoàn tất việc khởi tạo trạng thái riêng như tiền thưởng.
5. Đối tượng hoàn chỉnh có thể được tham chiếu qua biến kiểu `Manager` hoặc `Employee`.

**[GT]** Nếu không viết lời gọi hàm tạo cha tường minh và không chuyển tiếp sang hàm tạo khác của cùng lớp, Java cần hàm tạo cha không tham số phù hợp. Hàm tạo không được kế thừa như phương thức. Java 25 cho phép một số câu lệnh đứng trước `super(...)` trong ngữ cảnh thực thi sớm (early execution context), với giới hạn truy cập đối tượng đang khởi tạo. Vì vậy quy tắc tuyệt đối “`super` luôn phải là câu lệnh đầu tiên” không còn đúng cho Java 25. [Nguồn — mục 5.1.3]

**[GT]** Nếu hàm tạo lớp cha gọi một phương thức có thể bị ghi đè, liên kết động có thể chạy code lớp con trước khi trường của lớp con được khởi tạo xong. Giáo trình minh họa nguy cơ đọc một trường còn `null`. Tránh gọi hành vi có thể bị ghi đè trong hàm tạo. [Nguồn — mục 5.1.7]

### 3.2. Giải quyết một lời gọi phương thức

**[GT — mục 5.1.6]** Xét `Employee e = new Manager(...); e.getSalary();`.

1. Trình biên dịch xét kiểu khai báo `Employee` để kiểm tra có phương thức truy cập được tên `getSalary` hay không.
2. Nếu tên phương thức được nạp chồng, các kiểu đối số được dùng để chọn chữ ký phù hợp khi biên dịch.
3. Với phương thức đối tượng có thể ghi đè, mã chạy cần tìm cách thực hiện dựa trên lớp thực tế của đối tượng.
4. Vì đối tượng là `Manager`, cách thực hiện `Manager.getSalary()` được chọn.
5. Nếu phương thức đó gọi `super.getSalary()`, lời gọi này dùng cách thực hiện lớp cha để lấy lương cơ bản.

**[GT]** Giáo trình giải thích bước tìm cách thực hiện bằng bảng phương thức (method table). Đây là mô hình để hiểu cơ chế, còn JVM có thể tối ưu lời gọi bằng biên dịch tức thời (just-in-time compilation, JIT). Các phương thức `static`, `private`, `final` và hàm tạo không dùng lựa chọn ghi đè theo kiểu thực tế như ví dụ trên. [Nguồn — mục 5.1.6–5.1.7]

**[BS]** Phép gán vào biến kiểu cha chỉ đổi cách chương trình được phép sử dụng tham chiếu. Nó không cắt bỏ trường tiền thưởng và không biến đối tượng `Manager` thành một đối tượng `Employee` mới.

### 3.3. Kiểm tra kiểu và đối sánh mẫu

**[GT — mục 5.1.8–5.1.9, 5.9]** Với `value instanceof Manager manager`, Java kiểm tra giá trị có khác `null` và tương thích với `Manager` hay không. Nếu đúng, biến `manager` được gắn với đối tượng đã kiểm tra. Trong `switch` có mẫu, chương trình xét các nhánh theo thứ tự và chọn nhánh phù hợp đầu tiên. Nếu có `when`, điều kiện này cũng phải đúng.

**[GT]** Biến do mẫu tạo ra chỉ dùng được tại nơi luồng điều khiển bảo đảm mẫu đã khớp. Vì vậy, `x instanceof Manager m && m.getSalary() > 0` hợp lệ. Thay `&&` bằng `||` có thể làm vế phải chạy khi `m` chưa được gắn. Đối với mẫu bản ghi (record pattern), các giá trị thành phần được lấy qua phương thức truy cập (accessor). [Nguồn — mục 5.1.9, 5.9.2, 5.9.6]

### 3.4. Bảo đảm hợp đồng bằng nhau

**[GT — mục 5.2.2–5.2.4]** Quy trình thiết kế và thực hiện `equals`.

1. Xác định “bằng nhau” trong miền nghiệp vụ, chẳng hạn cùng mã định danh hoặc cùng toàn bộ trạng thái.
2. Nếu cần, trả về `true` sớm khi hai tham chiếu là một. Đây là lựa chọn tối ưu hóa, không bắt buộc cho mọi lớp.
3. Xử lý `null` để trả về `false`.
4. Kiểm tra tương thích kiểu theo chính sách bằng nhau đã chọn.
5. So sánh các trường tham gia định nghĩa bằng nhau, dùng `Objects.equals` cho trường tham chiếu có thể `null`.
6. Viết `hashCode` theo cùng các thành phần quyết định sự bằng nhau.

**[GT]** Hợp đồng `equals` gồm tính phản xạ (reflexive), đối xứng (symmetric), bắc cầu (transitive), nhất quán (consistent) khi trạng thái liên quan không đổi, và trả về `false` khi đối số là `null`. Nếu lớp con bổ sung trạng thái vào ngữ nghĩa bằng nhau, ví dụ tiền thưởng, việc lớp cha chấp nhận mọi lớp con bằng `instanceof` dễ phá tính đối xứng. Giáo trình đề xuất kiểm tra `getClass()` cho trường hợp đó. Khi ngữ nghĩa đã cố định cho toàn cây, như cùng mã nhân viên, có thể dùng `instanceof` và khóa hành vi bằng `final equals`. [Nguồn — mục 5.2.3]

### 3.5. Danh sách tự tăng và đóng hộp

**[GT — mục 5.3.1–5.3.2, 5.4]** Khi gọi `list.add(x)`, danh sách kiểm tra vùng chứa nội bộ. Nếu còn chỗ, nó lưu tham chiếu và tăng số phần tử. Khi cần tăng vùng chứa, một mảng lớn hơn được tạo và các phần tử được sao chép sang. `get(i)` đọc phần tử hiện hữu, `set(i, x)` thay phần tử hiện hữu, còn `add(i, x)` chèn và dịch các phần tử phía sau.

**[GT]** Với `ArrayList<Integer>`, lời gọi `add(3)` tương đương việc truyền giá trị được đóng hộp bởi `Integer.valueOf(3)`. Đọc vào biến `int` sẽ mở hộp bằng `intValue()`. Nếu giá trị được mở hộp là `null`, chương trình ném `NullPointerException`. `new ArrayList<Integer>(100)` vẫn có `size()` bằng 0. Sức chứa (capacity) 100 chỉ chuẩn bị nơi lưu. [Nguồn — mục 5.3.1, 5.4]

### 3.6. Phản chiếu và tài nguyên

**[GT — mục 5.10.1–5.10.7]** Một luồng thao tác phản chiếu điển hình.

1. Lấy đối tượng kiểu `Class` bằng `obj.getClass()`, `SomeType.class` hoặc `Class.forName(name)`.
2. Truy vấn trường, phương thức hoặc hàm tạo cùng tên và kiểu tham số cần tìm.
3. Kiểm tra khả năng truy cập trước khi đọc trường, gọi phương thức hoặc tạo đối tượng.
4. Thực hiện bằng `Field.get`, `Method.invoke` hoặc `Constructor.newInstance`.
5. Xử lý ngoại lệ (exception) khi tên, đối số, quyền truy cập hoặc code được gọi có vấn đề.

**[GT]** Phản chiếu mặc định tôn trọng kiểm soát truy cập. `setAccessible(true)` còn chịu giới hạn đóng gói của mô-đun. Ví dụ phân tích sâu đối tượng trong giáo trình cần mở các gói JDK được sử dụng bằng `--add-opens`. Không thể suy ra rằng mọi trường `private` đều đọc hoặc ghi được. Phần ngoại lệ ở chương này mới giới thiệu việc khai báo `throws`, còn xử lý đầy đủ nằm ở chương 7. [Nguồn — mục 5.10.2, 5.10.5]

**[GT]** Để đọc tài nguyên đi kèm lớp, lấy `Class`, gọi `getResource` để lấy URL hoặc `getResourceAsStream` để lấy luồng dữ liệu. Tên tương đối được giải quyết theo gói của lớp, còn tên bắt đầu bằng `/` tính từ gốc tìm tài nguyên. Kiểm tra kết quả `null` nếu tài nguyên không tồn tại. Cách tìm này tiếp tục dùng được khi tài nguyên đã đóng gói trong JAR. [Nguồn — mục 5.10.3]

## 4. Thuật toán, kiến trúc, bảng và sơ đồ quan trọng

### 4.1. Cây kế thừa trong giáo trình

**[GT — vẽ lại Hình 5.1, mục 5.1.4]** Mũi tên tam giác hướng về lớp cha.

```mermaid
classDiagram
    Employee <|-- Manager
    Employee <|-- Secretary
    Employee <|-- Programmer
    Manager <|-- Executive
```

**[GT — vẽ lại Hình 5.2, mục 5.6]** `Person` là lớp trừu tượng dùng chung cho nhân viên và sinh viên. Các chữ ký dưới đây tóm lược code trong mục 5.6.

```mermaid
classDiagram
    class Person {
        <<abstract>>
        -String name
        +getName() String
        +getDescription() String
    }
    Person <|-- Employee
    Person <|-- Student
```

### 4.2. Bảng phương thức và luồng gọi

**[GT — tóm lược bảng minh họa trong mục 5.1.6]** Bỏ qua các phương thức từ `Object` để tập trung vào ví dụ.

| Chữ ký | Cách thực hiện trên `Employee` | Cách thực hiện trên `Manager` |
| --- | --- | --- |
| `getName()` | `Employee.getName` | `Employee.getName` |
| `getSalary()` | `Employee.getSalary` | `Manager.getSalary` |
| `raiseSalary(double)` | `Employee.raiseSalary` | `Employee.raiseSalary` |
| `setBonus(double)` | Không có | `Manager.setBonus` |

**[BS — sơ đồ hóa cơ chế của mục 5.1.6]**

```mermaid
sequenceDiagram
    participant C as Code gọi
    participant T as Trình biên dịch
    participant J as JVM
    participant M as Manager
    participant E as Employee
    C->>T: e.getSalary(), e khai báo là Employee
    T->>T: Kiểm tra truy cập và chọn chữ ký getSalary()
    Note over C,J: Khi chương trình chạy
    C->>J: Gọi getSalary() trên e
    J->>J: Xác định đối tượng thực tế là Manager
    J->>M: Chạy cách thực hiện được ghi đè
    M->>E: super.getSalary()
    E-->>M: Lương cơ bản
    M-->>C: Lương cơ bản cộng thưởng
```

### 4.3. Cây kiểu niêm phong cho JSON

**[GT — vẽ lại quan hệ ở Hình 5.3, mục 5.8]** Sơ đồ biểu diễn quan hệ kiểu. Phần giải thích của giáo trình dùng lớp trừu tượng, còn Listing 5.12 triển khai các kiểu cha dưới dạng giao diện (interface) để bản ghi và kiểu liệt kê có thể tham gia.

```mermaid
classDiagram
    JSONValue <|-- JSONObject
    JSONValue <|-- JSONArray
    JSONValue <|-- JSONPrimitive
    JSONPrimitive <|-- JSONString
    JSONPrimitive <|-- JSONNumber
    JSONPrimitive <|-- JSONBoolean
    JSONPrimitive <|-- JSONNull
```

### 4.4. Quy trình `switch` với mẫu

**[BS — sơ đồ hóa mục 5.9.1–5.9.4]** Ví dụ phân loại quản lý, có nhánh thưởng cao và nhánh quản lý thông thường. Thứ tự cụ thể trước, tổng quát sau giúp tránh nhánh bị chi phối.

```mermaid
flowchart TD
    A[Nhận tham chiếu Employee] --> B{Giá trị là null?}
    B -- Có --> N[Chọn case null]
    B -- Không --> C{Khớp Manager?}
    C -- Không --> E[Chọn nhánh Employee còn lại]
    C -- Có --> G{Điều kiện when đúng?}
    G -- Có --> H[Chọn nhánh Manager có điều kiện]
    G -- Không --> M[Chọn nhánh Manager tổng quát]
    N --> R[Trả kết quả switch]
    E --> R
    H --> R
    M --> R
```

### 4.5. Sao chép mảng giữ đúng kiểu thực tế

**[GT — thuật toán ở mục 5.10.6]** Nhận một đối tượng mảng và độ dài mới. Lấy lớp thực tế, xác nhận `isArray()`, lấy `getComponentType()`, tạo mảng bằng `Array.newInstance`, rồi dùng `System.arraycopy` với số phần tử bằng giá trị nhỏ hơn giữa độ dài cũ và độ dài mới. Cách này xử lý được cả `int[]` nếu đầu vào khai báo là `Object`.

**[GT]** Tạo `new Object[n]` rồi ép về `Employee[]` sẽ thất bại vì kiểu mảng thực tế đã là `Object[]`. Ngược lại, một mảng `Employee[]` có thể được giữ trong biến `Object` và ép trở lại đúng kiểu của nó. [Nguồn — mục 5.10.6]

**[GT]** `int[]` là một đối tượng nên gán được vào biến `Object`, nhưng không phải `Object[]`. Vì vậy hàm phản chiếu dùng chung cho mảng nguyên thủy và mảng tham chiếu nhận đầu vào kiểu `Object`. [Nguồn — mục 5.2.1, 5.10.6]

**[BS]** Với API tự thiết kế, cần quy định rõ xử lý đầu vào `null`, đối tượng không phải mảng và độ dài âm. Khi chỉ cần sao chép mảng thông thường, dùng API `Arrays.copyOf` có sẵn giúp giảm code phải tự duy trì.

### 4.6. Bảng truy cập và API phản chiếu

**[GT — mục 5.1.10]** Bảng sau áp dụng cho thành viên của lớp.

| Mức truy cập | Trong lớp | Cùng gói | Lớp con khác gói | Bên ngoài còn lại |
| --- | --- | --- | --- | --- |
| `private` | Có | Không | Không | Không |
| Không ghi từ khóa (package access) | Có | Có | Không | Không |
| `protected` | Có | Có | Có, theo giới hạn của truy cập `protected` | Không |
| `public` | Có | Có | Có | Có |

**[GT]** Với thành viên đối tượng `protected` được truy cập từ lớp con khác gói, lớp con không được tùy ý dùng một tham chiếu kiểu cha để nhìn vào mọi đối tượng cha. Giáo trình minh họa lớp `Administrator` chỉ truy cập trường đó theo quan hệ phù hợp với `Administrator`, thay vì qua một đối tượng `Employee` bất kỳ. [Nguồn — mục 5.1.10]

| API | Phạm vi kết quả | Nguồn [GT] |
| --- | --- | --- |
| `getFields()`, `getMethods()` | Thành viên `public`, kể cả thành viên được kế thừa | 5.10.4 |
| `getDeclaredFields()`, `getDeclaredMethods()` | Thành viên khai báo ngay trong lớp, ở mọi mức truy cập | 5.10.4 |
| `getConstructors()` | Các hàm tạo `public` của chính lớp | 5.10.4 |
| `getDeclaredConstructors()` | Các hàm tạo khai báo trong lớp, ở mọi mức truy cập | 5.10.4 |

**[BS]** Tìm thấy một thành viên qua `getDeclared...` và được phép sử dụng nó là hai bước riêng. Hàm tạo không được kế thừa, nên hàng `getConstructors()` cần được đọc với giới hạn đó.

## 5. Ví dụ code, giải thích từng phần và kết quả mong đợi

**[BS]** Toàn bộ code của phần này được tự biên soạn. Các ví dụ áp dụng những nguyên lý có dẫn mục nguồn, không phải bản chép các Listing của sách. Chạy từng ví dụ bằng `java TenTep.java` trên JDK 25.

### 5.1. Ghi đè, `super` và đa hình

**[BS — dựa trên mục 5.1.1–5.1.6]** Lưu thành `DispatchDemo.java`.

```java
public class DispatchDemo {
    static class Employee {
        private final String name;
        private final int baseSalary;

        Employee(String name, int baseSalary) {
            this.name = name;
            this.baseSalary = baseSalary;
        }

        public String getName() {
            return name;
        }

        public int getSalary() {
            return baseSalary;
        }
    }

    static final class Manager extends Employee {
        private final int bonus;

        Manager(String name, int baseSalary, int bonus) {
            super(name, baseSalary);
            this.bonus = bonus;
        }

        @Override
        public int getSalary() {
            return super.getSalary() + bonus;
        }
    }

    public static void main(String[] args) {
        Employee[] staff = {
            new Employee("An", 100),
            new Manager("Binh", 200, 50)
        };
        for (Employee employee : staff) {
            System.out.println(employee.getName() + "=" + employee.getSalary());
        }
    }
}
```

**Giải thích [BS]** `private` giữ dữ liệu gốc trong `Employee`. Hàm tạo `Manager` chuyển tên và lương cơ bản cho lớp cha. `@Override` giúp trình biên dịch phát hiện sai chữ ký. `super.getSalary()` lấy lương cơ bản mà không gọi đệ quy lại chính phương thức ghi đè. Vòng lặp dùng biến kiểu `Employee` nhưng vẫn tính được tiền thưởng của `Manager`. Lương ở đây là số nguyên minh họa, không phải mô hình bảng lương nghiệp vụ.

Kết quả mong đợi.

```text
An=100
Binh=250
```

### 5.2. `equals`, `hashCode` và `toString` cùng một ngữ nghĩa

**[BS — dựa trên mục 5.2.2–5.2.5]** Lưu thành `EqualityDemo.java`.

```java
import java.util.Objects;

public class EqualityDemo {
    static final class CourseCode {
        private final String value;

        CourseCode(String value) {
            this.value = Objects.requireNonNull(value);
        }

        @Override
        public boolean equals(Object otherObject) {
            return otherObject instanceof CourseCode other
                && value.equals(other.value);
        }

        @Override
        public int hashCode() {
            return value.hashCode();
        }

        @Override
        public String toString() {
            return "CourseCode[" + value + "]";
        }
    }

    public static void main(String[] args) {
        CourseCode first = new CourseCode("JAVA101");
        CourseCode second = new CourseCode("JAVA101");
        System.out.println(first == second);
        System.out.println(first.equals(second));
        System.out.println(first.hashCode() == second.hashCode());
        System.out.println(first.equals(null));
        System.out.println(first);
    }
}
```

**Giải thích [BS]** Lớp `final` khóa khả năng xuất hiện lớp con thay đổi ngữ nghĩa bằng nhau. `instanceof` vừa loại `null` vừa gắn biến `other`. Mã khóa bất biến `value` quyết định cả `equals` lẫn `hashCode`. Hai lần `new` tạo hai đối tượng khác nhau dù cùng giá trị. Việc kiểm tra `requireNonNull` là điều kiện đầu vào do ví dụ bổ sung đặt ra.

```text
false
true
true
false
CourseCode[JAVA101]
```

### 5.3. `ArrayList`, đóng hộp, `enum` và tham số biến thiên

**[BS — dựa trên mục 5.3–5.5, 5.7]** Lưu thành `ListDemo.java`.

```java
import java.util.ArrayList;

public class ListDemo {
    enum Level {
        BASIC, ADVANCED
    }

    static int sum(int... values) {
        int total = 0;
        for (int value : values) {
            total += value;
        }
        return total;
    }

    public static void main(String[] args) {
        ArrayList<Integer> scores = new ArrayList<>(10);
        System.out.println("size=" + scores.size());
        scores.add(7);
        scores.add(9);
        scores.set(0, 8);
        int first = scores.get(0);
        System.out.println(scores);
        System.out.println("sum=" + sum(first, scores.get(1)));
        System.out.println(Level.valueOf("ADVANCED") == Level.ADVANCED);
    }
}
```

**Giải thích [BS]** Tham số 10 chỉ đặt sức chứa ban đầu. `add` tạo phần tử hiện hữu trước khi `set` thay thế phần tử. Giá trị nguyên được tự đóng hộp khi đưa vào danh sách, và được mở hộp khi gán vào `first` hoặc truyền cho `sum`. `int...` cho phép gọi với hai số, một mảng `int[]` hoặc không có số nào. `sum()` trả về 0 theo code của ví dụ. `Level.valueOf` tìm hằng đúng tên và phép `==` phù hợp cho hằng `enum`.

```text
size=0
[8, 9]
sum=17
true
```

### 5.4. Mẫu bản ghi, `when` và `null`

**[BS — dựa trên mục 5.1.9, 5.9.1–5.9.4]** Lưu thành `PatternDemo.java`. Bản ghi `Point` sử dụng kiến thức chương 4 và được chương 5 áp dụng vào mẫu bản ghi.

```java
public class PatternDemo {
    record Point(int x, int y) {}

    static String locate(Point point) {
        return switch (point) {
            case null -> "missing";
            case Point(var x, var y) when x == 0 && y == 0 -> "origin";
            case Point(var x, var y) when y == 0 -> "x-axis";
            case Point(var x, var y) when x == 0 -> "y-axis";
            case Point(var x, var y) -> "off-axis";
        };
    }

    public static void main(String[] args) {
        System.out.println(locate(new Point(0, 0)));
        System.out.println(locate(new Point(2, 0)));
        System.out.println(locate(new Point(0, 3)));
        System.out.println(locate(new Point(2, 3)));
        System.out.println(locate(null));
    }
}
```

**Giải thích [BS]** Nhánh gốc tọa độ đứng trước hai nhánh trục vì nó thỏa cả `x == 0` và `y == 0`. Nhánh cuối không có `when` bao quát các điểm còn lại. `case null` xử lý riêng giá trị vắng mặt. Với tọa độ Descartes, điểm có `y == 0` nằm trên trục x, còn điểm có `x == 0` nằm trên trục y. Ví dụ đã hiệu chỉnh việc gán nhãn trục bị đảo trong nguồn, được nêu ở phần 6.

```text
origin
x-axis
y-axis
off-axis
missing
```

### 5.5. Gọi phương thức, hàm tạo và tạo mảng bằng phản chiếu

**[BS — dựa trên mục 5.10.1, 5.10.6–5.10.7]** Lưu thành `ReflectionDemo.java`.

```java
import java.lang.reflect.Array;
import java.math.BigInteger;

public class ReflectionDemo {
    public static void main(String[] args) throws ReflectiveOperationException {
        var squareRoot = Math.class.getMethod("sqrt", double.class);
        double result = (Double) squareRoot.invoke(null, 81.0);
        System.out.println(result);

        var constructor = BigInteger.class.getConstructor(String.class);
        BigInteger number = constructor.newInstance("12345678901234567890");
        System.out.println(number);

        int[] original = {2, 4};
        Class<?> componentType = original.getClass().getComponentType();
        Object expanded = Array.newInstance(componentType, 4);
        System.arraycopy(original, 0, expanded, 0, original.length);
        System.out.println(expanded.getClass() == int[].class);
        System.out.println(Array.getInt(expanded, 1));
        System.out.println(Array.getInt(expanded, 3));
    }
}
```

**Giải thích [BS]** `getMethod` dùng `double.class` để tìm đúng chữ ký `sqrt(double)`. Đối số thứ nhất của `invoke` là `null` vì đây là phương thức tĩnh. Giá trị trả về được đóng hộp thành `Double`, sau đó mở hộp để gán vào `double`. Hàm tạo `BigInteger(String)` được tra bằng kiểu tham số. Cuối cùng, `Array.newInstance(int.class, 4)` tạo đúng một mảng `int[]`; phần tử mới có giá trị mặc định 0. Ví dụ chỉ dùng các thành viên công khai nên không cần mở gói JDK.

```text
9.0
12345678901234567890
true
4
0
```

## 6. Các lỗi phổ biến và cách tránh

| Lỗi hoặc ngộ nhận | Hậu quả | Cách tránh | Cơ sở |
| --- | --- | --- | --- |
| Gọi lại `getSalary()` ngay trong chính phương thức ghi đè để lấy lương cha | Đệ quy không dừng, có thể dẫn đến `StackOverflowError` | Gọi `super.getSalary()` | [GT] 5.1.2 |
| Truy cập trực tiếp trường `private` lớp cha | Lỗi biên dịch | Dùng phương thức phù hợp do lớp cha cung cấp | [GT] 5.1.1–5.1.3 |
| Thu hẹp quyền truy cập khi ghi đè phương thức `public` | Lỗi biên dịch | Giữ hoặc mở rộng mức truy cập và thêm `@Override` | [GT] 5.1.6, 5.2.3 |
| Gọi phương thức có thể bị ghi đè trong hàm tạo | Chạy code trên đối tượng khởi tạo dở | Thiết kế hàm tạo tránh lời gọi đó | [GT] 5.1.7 |
| Ép mọi `Employee` thành `Manager` | `ClassCastException` | Dùng hành vi đa hình, hoặc kiểm tra bằng mẫu `instanceof` khi thực sự cần hành vi riêng | [GT] 5.1.8–5.1.9 |
| Gán `Manager[]` vào `Employee[]` rồi thêm `Employee` thường | `ArrayStoreException` khi ghi | Chú ý kiểu thực tế của mảng | [GT] 5.1.5 |
| Viết `equals(MyType)` | Tạo nạp chồng và để nguyên `Object.equals` | Dùng đúng `equals(Object)` với `@Override` | [GT] 5.2.3 |
| Viết `equals` nhưng bỏ `hashCode` tương ứng | Vi phạm hợp đồng của đối tượng dùng trong cấu trúc băm | Dùng cùng chính sách bằng nhau cho cả hai | [GT] 5.2.4 |
| Cho lớp cha chấp nhận lớp con trong `equals` nhưng lớp con so thêm trường | Có thể phá tính đối xứng | Xác định chính sách cho cả cây và chọn `getClass` hoặc ngữ nghĩa chung cố định | [GT] 5.2.3 |
| Dùng `set(0, x)` trên danh sách chỉ mới đặt sức chứa | `IndexOutOfBoundsException` | `add` phần tử trước rồi mới `set` | [GT] 5.3.1–5.3.2 |
| Dùng kiểu thô (raw type), hoặc cho rằng ép về `ArrayList<Employee>` kiểm tra mọi phần tử | Lỗi kiểu phát hiện muộn | Dùng kiểu có tham số, kiểm tra đường dữ liệu từ code cũ và cảnh báo `unchecked` | [GT] 5.3.3 |
| Dùng `==` để so giá trị của hai `Integer` | Kết quả phụ thuộc đồng nhất đối tượng và bộ nhớ đệm | Dùng `equals`, hoặc so giá trị nguyên sau khi kiểm tra `null` | [GT] 5.4 |
| Mở hộp một lớp bao đang `null` | `NullPointerException` | Quy định và kiểm tra dữ liệu vắng mặt | [GT] 5.4 |
| Đặt mẫu tổng quát trước mẫu chuyên biệt | Nhánh sau bị chi phối | Đặt nhánh cụ thể trước và kiểm tra điều kiện `when` | [GT] 5.9.4 |
| Cho rằng `default` xử lý cả `null` | `NullPointerException` khi selector là `null` | Dùng `case null` khi có thể nhận `null` | [GT] 5.9.1–5.9.3 |
| Tạo `Object[]` rồi ép thành `int[]` hoặc `Employee[]` | `ClassCastException` | Tạo đúng kiểu mảng bằng API phù hợp | [GT] 5.10.6 |
| Cho rằng `getDeclaredMethods` chỉ trả phương thức gọi được ngay | Lỗi truy cập khi sử dụng | Tách tra cứu metadata và kiểm tra quyền truy cập | [GT] 5.10.4–5.10.5 |
| Kế thừa chỉ để tiết kiệm vài trường | Lớp con phải nhận hành vi không phù hợp | Kiểm tra quan hệ is-a và toàn bộ hợp đồng lớp cha | [GT] 5.11 |

### 6.1. Hiệu chỉnh một số ví dụ trong bản nguồn

**[BS — nhận xét đối chiếu trực tiếp với EPUB]** Các điểm sau là lỗi trong ví dụ nguồn được đọc, không phải quy tắc Java cần học theo.

- **Mục 5.9.2 và Listing 5.14** gắn nhãn `x == 0` với trục x và `y == 0` với trục y. Theo hệ tọa độ Descartes, hai nhãn này cần đổi chỗ. Ví dụ 5.4 của ghi chú đã dùng nhãn đúng.
- **Mục 5.4** có dòng `int largest = -Double.MAX_VALUE` trong phần tìm giá trị dấu phẩy động lớn nhất. Kiểu biến phù hợp phải là `double`. Đồng thời, `Double.MIN_VALUE` là số dương nhỏ nhất khác 0 của kiểu `double`, nên không dùng làm mốc nhỏ nhất cho tập dữ liệu có thể toàn số âm.
- **Một số đoạn ở mục 5.1.9 và 5.9.2** viết `getLength()` cho một giá trị `String`. Phương thức cần dùng là `length()` như code hoàn chỉnh trong Listing 5.13.

**[BS — làm rõ cách đọc]** Mục 5.10.4 mô tả chung các API lấy thành viên có kế thừa. Khi áp dụng cho hàm tạo, phải nhớ rằng hàm tạo không được kế thừa. Bảng ở phần 4.6 đã tách trường hợp này. Với `hashCode` mặc định, nên hiểu đây là mã đồng nhất do JVM quản lý, không dùng nó như một địa chỉ bộ nhớ có thể suy ngược.

## 7. So sánh các công nghệ và phương pháp liên quan

| Lựa chọn | Cơ chế và lợi thế | Giới hạn hoặc tình huống cần cân nhắc | Phân loại và nguồn |
| --- | --- | --- | --- |
| Ghi đè (overriding) | Chọn cách thực hiện theo đối tượng thực tế, hỗ trợ mở rộng cây kiểu | Cần giữ hợp đồng hành vi lớp cha | [GT] 5.1.6, 5.11 |
| Nạp chồng (overloading) | Chọn chữ ký phù hợp khi biên dịch | Khai báo thêm bản nạp chồng không tự làm lời gọi chọn lại theo kiểu đối số lúc chạy | [GT] 5.1.6 |
| Lớp trừu tượng (abstract class) | Chia sẻ trạng thái và hành vi chung, yêu cầu lớp con bổ sung phần thiếu | Không thể khởi tạo trực tiếp, vẫn chịu giới hạn một lớp cha | [GT] 5.1.4, 5.6 |
| Giao diện (interface) | Mô tả hợp đồng kiểu, giúp record và enum cùng tham gia một hệ thống kiểu như JSON | Chi tiết cơ chế là nội dung chương 6 | [GT] 5.8, Listing 5.12; so sánh rộng hơn là [BS] |
| `final` | Khóa mọi mở rộng lớp hoặc khóa ghi đè một phương thức | Không biểu đạt được tập lớp con được phép có nhiều thành viên | [GT] 5.1.7 |
| `sealed` | Quy định tập lớp con trực tiếp, hỗ trợ kiểm tra bao quát | Cần quản lý tập biến thể và chính sách mở rộng của từng nhánh | [GT] 5.8–5.9 |
| `enum` | Tập hằng thể hiện cố định, có thể gắn dữ liệu và hành vi | Một giá trị enum không biểu diễn tùy ý nhiều đối tượng với dữ liệu đầu vào khác nhau | [GT] 5.7; cách diễn giải tình huống là [BS] |
| `ArrayList<E>` | Số phần tử linh hoạt, kiểm tra kiểu phần tử khi biên dịch | Dữ liệu kiểu nguyên thủy cần lớp bao, chèn giữa cần dịch chuyển | [GT] 5.3–5.4 |
| Mảng (array) | Truy cập chỉ số trực tiếp, có thể chứa kiểu nguyên thủy | Độ dài cố định sau khi tạo, cần chú ý kiểm tra kiểu khi ghi vào mảng tham chiếu | [GT] 5.1.5, 5.3, 5.10.6 |
| Gọi trực tiếp / đa hình | Trình biên dịch kiểm tra kiểu, dễ theo dõi hợp đồng hành vi | Cần mô hình kiểu hoặc hợp đồng phù hợp | [GT] 5.1.6, 5.11 |
| Phản chiếu (reflection) | Hữu ích khi tên kiểu và thành viên chỉ biết khi chạy, phục vụ công cụ tổng quát | Nhiều lỗi bị dời sang thời gian chạy, chịu quyền truy cập và có chi phí bổ sung | [GT] 5.10, 5.11 |

**[BS — mở rộng từ lưu ý thiết kế ở mục 5.1 và 5.11]** Kế thừa phù hợp khi quan hệ is-a ổn định và toàn bộ hành vi cha có ý nghĩa trên con. Kết hợp đối tượng (composition) phù hợp với thành phần hoặc vai trò có thể thay đổi. Giáo trình lưu ý mô hình `Manager extends Employee` là ví dụ dạy học. Trong hệ thống nhân sự thực tế, một người có thể nhận hoặc thôi vai trò quản lý, nên có thể mô hình vai trò bằng một đối tượng được nhân viên nắm giữ.

**[GT]** Với cây mở, đa hình thường giúp bổ sung kiểu mới mà giảm thay đổi code gọi. Với tập biến thể cố định được mô hình bằng `sealed`, đặt các nhánh trong cùng một `switch` có thể thuận tiện. Hai cách này đều xuất hiện trong chương. [Nguồn — mục 5.1.6, 5.8, 5.11]

**[BS — phân tích đánh đổi]** Khi thêm một phép xử lý mới cho mọi biến thể của cây đóng, một hàm `switch` tập trung thường dễ kiểm tra. Khi thường xuyên thêm kiểu mới có cùng bộ hành vi, phương thức đa hình đặt trong mỗi lớp thường phù hợp hơn. Quyết định dựa trên chiều thay đổi chính của bài toán.

## 8. Mười câu hỏi ôn tập kèm đáp án

**[BS]** Câu hỏi và đáp án do người soạn xây dựng, dựa trên các mục được dẫn.

1. **Với `Employee e = new Manager(...)`, biến `e` có kiểu gì và đối tượng có kiểu gì?**  
   Biến có kiểu khai báo `Employee`, đối tượng có kiểu thực tế `Manager`. Lời gọi phương thức phải hợp lệ trên kiểu khai báo, còn cách thực hiện ghi đè được chọn theo đối tượng thực tế. [Cơ sở — 5.1.5–5.1.6]

2. **Vì sao lớp con không đọc trực tiếp được lương `private` của lớp cha?**  
   `private` giới hạn truy cập trong lớp khai báo. Lớp con làm việc qua API của cha, ví dụ `super.getSalary()`. Phần trạng thái lương vẫn tồn tại trong đối tượng. [Cơ sở — 5.1.1–5.1.3]

3. **Thêm phương thức `equals(CourseCode other)` có ghi đè `Object.equals` không?**  
   Không. Nó tạo một phương thức nạp chồng. Để ghi đè phải dùng `equals(Object other)` và nên thêm `@Override`. [Cơ sở — 5.2.3]

4. **Hai đối tượng có cùng mã băm có chắc bằng nhau không?**  
   Không, có thể có va chạm băm (hash collision). Điều bắt buộc là nếu chúng bằng nhau theo `equals`, chúng có cùng mã băm. [Cơ sở — 5.2.4]

5. **`new ArrayList<Employee>(100)` chứa bao nhiêu phần tử ngay sau khi tạo?**  
   Có 0 phần tử. Tham số 100 chỉ đặt sức chứa ban đầu. Phải `add` trước khi `set` một vị trí. [Cơ sở — 5.3.1–5.3.2]

6. **Vì sao `Integer n = null; int x = n;` thất bại?**  
   Phép gán cần mở hộp, tương đương gọi `n.intValue()`. Vì `n` là `null`, chương trình ném `NullPointerException`. [Cơ sở — 5.4]

7. **Lớp `abstract` có cần chứa phương thức `abstract` không? Lớp `final` có bảo đảm bất biến không?**  
   Lớp `abstract` có thể không có phương thức trừu tượng. `final class` cấm lớp con, còn tính bất biến phụ thuộc cách quản lý trạng thái của lớp. [Cơ sở — 5.6, 5.1.7]

8. **Một `switch` bao quát mọi lớp con của kiểu `sealed` đã xử lý được `null` chưa?**  
   Chưa chắc. Tính bao quát không bắt buộc nhánh `null`. Nếu đầu vào có thể `null`, cần xử lý tường minh. [Cơ sở — 5.8, 5.9.1–5.9.3]

9. **Vì sao đặt `case Employee e` trước `case Manager m` gây vấn đề?**  
   Mọi `Manager` đều khớp mẫu `Employee`. Nhánh tổng quát chi phối nhánh quản lý, khiến nhánh sau không thể được chọn và bị trình biên dịch từ chối. [Cơ sở — 5.9.4]

10. **Khác nhau giữa `getMethods()` và `getDeclaredMethods()` là gì? Khi gọi `Math.sqrt` bằng phản chiếu, đối tượng đích truyền cho `invoke` là gì?**  
    `getMethods()` lấy phương thức `public`, gồm cả kế thừa. `getDeclaredMethods()` lấy phương thức khai báo ngay trong lớp ở mọi mức truy cập. Với phương thức tĩnh như `Math.sqrt`, truyền `null` làm đối tượng đích. [Cơ sở — 5.10.4, 5.10.7]

## 9. Năm bài tập thực hành tăng dần độ khó

**[BS]** Toàn bộ đề bài và dữ liệu nghiệm thu dưới đây do người soạn xây dựng.

### Bài 1 · Ghi đè một hành vi đơn giản

Tạo lớp `Vehicle` có `description()`, sau đó tạo `Bicycle` và `Bus` ghi đè phương thức. Duyệt một mảng `Vehicle[]` chứa hai loại xe và in mô tả. Giữ trường dữ liệu là `private`, dùng `@Override` và không dùng `instanceof` để chọn mô tả. [Kiến thức áp dụng — 5.1.1–5.1.6]

**Nghiệm thu** · In được hai mô tả khác nhau. Giải thích được tại sao biến vòng lặp kiểu `Vehicle` gọi được đúng phương thức. Thử đổi tên một phương thức ghi đè để quan sát lỗi do `@Override` phát hiện.

### Bài 2 · Thiết kế giá trị định danh

Tạo lớp bất biến `ProductCode` chứa chuỗi mã không rỗng. Viết `equals`, `hashCode`, `toString` với quy ước phân biệt hoa thường. Dùng ba mã `P01`, `P01`, `P02` và thêm đối số `null` vào các phép kiểm tra. [Kiến thức áp dụng — 5.2.2–5.2.5]

**Nghiệm thu** · Hai đối tượng `P01` khác tham chiếu vẫn bằng nhau và có cùng mã băm. `P01` khác `P02`. So với `null` trả `false`. Thử tính đối xứng theo cả hai chiều. Điều kiện mã không rỗng là yêu cầu bổ sung của bài.

### Bài 3 · Danh sách điểm và kiểu liệt kê

Dùng `ArrayList<Integer>` chứa điểm trong khoảng 0–10. Viết `addScores(int... values)` để thêm nhiều điểm và `classify()` trả `enum Result { PASS, FAIL }` theo điểm trung bình từ 5 trở lên. Quy định danh sách rỗng chưa có kết quả và được báo bằng thông báo riêng. [Kiến thức áp dụng — 5.3–5.5, 5.7]

**Nghiệm thu** · `[4, 6, 8]` có trung bình 6 và `PASS`. `[2, 4]` có trung bình 3 và `FAIL`. Từ chối điểm ngoài khoảng. Tránh chia nguyên khi tính trung bình. Kiểm tra đối số hợp lệ trước khi sửa danh sách để lần gọi có điểm sai không thêm dở một phần dữ liệu.

### Bài 4 · Cây kiểu đóng và đối sánh mẫu

Tạo lớp trừu tượng niêm phong `Message` cho phép `TextMessage` và `ImageMessage`, hai lớp con là `final`. Viết hàm phân loại bằng `switch`. Với `TextMessage`, dùng một nhánh có `when` cho nội dung rỗng và một nhánh tổng quát. Xử lý đầu vào `null`. [Kiến thức áp dụng — 5.6, 5.8–5.9]

**Nghiệm thu** · Phân biệt được văn bản rỗng, văn bản có nội dung, hình ảnh và thông điệp vắng mặt. Thử thêm lớp con `AudioMessage` hợp lệ vào `permits`, rồi quan sát yêu cầu cập nhật `switch` để bao quát. Quy định chuỗi bên trong thông điệp khác `null`.

### Bài 5 · Công cụ khảo sát kiểu

Viết chương trình nhận tên lớp, lấy `Class.forName`, in tên lớp cha, các hàm tạo và phương thức khai báo trong lớp. Sắp xếp đầu ra để kết quả ổn định. Thêm một hàm sao chép mảng giữ kiểu thực tế, hỗ trợ cả `int[]` và `String[]`. [Kiến thức áp dụng — 5.10.1–5.10.7]

**Nghiệm thu** · Khảo sát được `java.lang.String`. Tên lớp sai được báo rõ. Sao chép `[1, 2]` sang độ dài 4 cho `[1, 2, 0, 0]` và giữ kiểu `int[]`. Đầu vào không phải mảng hoặc độ dài âm được xử lý theo hợp đồng đã công bố. Phần báo lỗi và sắp xếp là yêu cầu bổ sung.

## 10. Mini project · Bộ tính biểu thức với cây kế thừa đóng

**[BS — toàn bộ thiết kế và code tự biên soạn]** Xây một bộ tính biểu thức có số nguyên, phép cộng và phép nhân. Biểu thức được lưu thành cây đối tượng. Mỗi nút tự tính giá trị bằng đa hình. Một hàm `switch` tạo chuỗi biểu diễn để thực hành kiểu `sealed` và đối sánh mẫu.

### 10.1. Phạm vi và kiến trúc

| Thành phần | Trách nhiệm | Kiến thức chương áp dụng |
| --- | --- | --- |
| `Expr` | Lớp cha trừu tượng, niêm phong tập nút hợp lệ, khai báo `eval()` | 5.6, 5.8 |
| `Literal` | Lưu số nguyên và trả về giá trị đó | 5.1.1–5.1.2 |
| `Add`, `Multiply` | Giữ hai biểu thức con và thực hiện phép toán | 5.1.5–5.1.6 |
| `render(Expr)` | Đối sánh kiểu để biểu diễn cây thành chuỗi có ngoặc | 5.9 |
| `ArrayList<Expr>` | Lưu nhiều biểu thức cùng kiểu cha | 5.3 |
| `Mode` | Tập hai chế độ hiển thị `VALUE`, `DETAIL` | 5.7 |

**[BS]** Cấu trúc cây cú pháp trừu tượng (abstract syntax tree, AST), cách duyệt đệ quy (recursion), kiểm tra tràn số bằng `Math.addExact` và `Math.multiplyExact` là phần bổ sung. Chương 5 cung cấp cơ chế kiểu, kế thừa và đối sánh mẫu làm nền tảng. Code tạo cây trực tiếp từ đối tượng, nên chức năng phân tích chuỗi biểu thức là một bài mở rộng riêng.

```mermaid
classDiagram
    class Expr {
        <<abstract>>
        +eval() int
    }
    class Literal {
        -int value
    }
    class Add {
        -Expr left
        -Expr right
    }
    class Multiply {
        -Expr left
        -Expr right
    }
    Expr <|-- Literal
    Expr <|-- Add
    Expr <|-- Multiply
    Add --> Expr : left và right
    Multiply --> Expr : left và right
```

### 10.2. Mã chạy độc lập

Lưu thành `ExpressionProject.java`, rồi chạy `java ExpressionProject.java`.

```java
import java.util.ArrayList;
import java.util.Objects;

public class ExpressionProject {
    enum Mode {
        VALUE, DETAIL
    }

    abstract static sealed class Expr permits Literal, Add, Multiply {
        public abstract int eval();
    }

    static final class Literal extends Expr {
        private final int value;

        Literal(int value) {
            this.value = value;
        }

        @Override
        public int eval() {
            return value;
        }
    }

    static final class Add extends Expr {
        private final Expr left;
        private final Expr right;

        Add(Expr left, Expr right) {
            this.left = Objects.requireNonNull(left);
            this.right = Objects.requireNonNull(right);
        }

        @Override
        public int eval() {
            return Math.addExact(left.eval(), right.eval());
        }
    }

    static final class Multiply extends Expr {
        private final Expr left;
        private final Expr right;

        Multiply(Expr left, Expr right) {
            this.left = Objects.requireNonNull(left);
            this.right = Objects.requireNonNull(right);
        }

        @Override
        public int eval() {
            return Math.multiplyExact(left.eval(), right.eval());
        }
    }

    static String render(Expr expression) {
        return switch (expression) {
            case Literal number -> Integer.toString(number.value);
            case Add addition -> "(" + render(addition.left)
                + " + " + render(addition.right) + ")";
            case Multiply product -> "(" + render(product.left)
                + " * " + render(product.right) + ")";
        };
    }

    public static void main(String[] args) {
        Mode mode = Mode.DETAIL;
        var expressions = new ArrayList<Expr>();
        expressions.add(new Add(new Literal(2), new Literal(3)));
        expressions.add(new Multiply(
            new Add(new Literal(2), new Literal(3)), new Literal(4)));

        for (Expr expression : expressions) {
            String output = switch (mode) {
                case VALUE -> Integer.toString(expression.eval());
                case DETAIL -> render(expression) + " = " + expression.eval();
            };
            System.out.println(output);
        }
    }
}
```

**Giải thích [BS]** `Expr` khai báo hành vi mà mọi nút phải cung cấp. Mỗi lớp con `final` hoàn tất chính sách mở rộng của lớp niêm phong. `Add` và `Multiply` chứa các biểu thức con, gọi `eval()` trên chúng rồi kết hợp kết quả. `render` dùng mẫu kiểu và bao phủ đủ ba lớp con nên không cần `default`. Các trường lồng nhau được truy cập từ lớp bao của chúng trong cùng cấu trúc lớp lồng. `requireNonNull` bảo đảm hai nhánh không thiếu khi xây nút, còn các phép `Exact` ném `ArithmeticException` nếu vượt miền `int`.

Kết quả mong đợi.

```text
(2 + 3) = 5
((2 + 3) * 4) = 20
```

### 10.3. Nguyên lý đánh giá biểu thức

**[BS]** Với `(2 + 3) * 4`, có thể theo dõi đệ quy theo thứ tự sau.

1. Gọi `eval()` trên nút `Multiply`.
2. Nút này gọi `eval()` trên con trái là `Add`.
3. `Add` lần lượt lấy giá trị hai nút `Literal` là 2 và 3, rồi trả 5.
4. `Multiply` lấy giá trị con phải là 4.
5. `Multiply` trả tích 20. Kiểu khai báo `Expr` vẫn chọn đúng cách thực hiện của từng nút.

```mermaid
flowchart TD
    M[Multiply] --> A[Add]
    M --> L4[Literal 4]
    A --> L2[Literal 2]
    A --> L3[Literal 3]
    L2 -. trả 2 .-> A
    L3 -. trả 3 .-> A
    A -. trả 5 .-> M
    L4 -. trả 4 .-> M
    M -. trả 20 .-> R[Kết quả]
```

**[BS]** Với cây có `n` nút và chiều cao `h`, cả `eval` và việc duyệt để biểu diễn đều thăm các nút của cây. `eval` có thời gian O(n) và ngăn xếp gọi O(h). Việc ghép chuỗi bất biến trong `render` còn có chi phí sao chép chuỗi, nên không nên khẳng định toàn bộ việc tạo chuỗi luôn O(n). Cây quá sâu cũng có thể làm tràn ngăn xếp.

### 10.4. Các bước thực hiện và tiêu chí nghiệm thu

**[BS]** Thực hiện theo thứ tự. Tạo `Expr` và `Literal` trước để chạy một nút lá. Bổ sung hai phép toán để kiểm tra đa hình. Viết `render` để tập đối sánh kiểu và tính bao quát. Cuối cùng thêm danh sách và chế độ hiển thị.

| Ca nghiệm thu | Kết quả mong đợi |
| --- | --- |
| Nút `Literal(7)` | `eval()` trả 7 |
| Cây `Add(2, 3)` | `eval()` trả 5 |
| Cây `Multiply(Add(2, 3), 4)` | `eval()` trả 20, chuỗi là `((2 + 3) * 4)` |
| Cây có số âm `Add(-2, 3)` | Trả 1 |
| Khởi tạo phép cộng với con `null` | Bị từ chối bằng `NullPointerException` từ kiểm tra đầu vào |
| Cây `Add(Integer.MAX_VALUE, 1)` | Ném `ArithmeticException` |
| Đổi chế độ sang `VALUE` với hai cây trong `main` | In lần lượt 5 và 20 |

**[BS]** Bài mở rộng sau khi hoàn thành gồm thêm lớp con `Subtract`, cập nhật `permits` và quan sát lỗi thiếu nhánh trong `render`. Có thể bổ sung phản chiếu để in các lớp con được cho phép, hoặc dùng một tài nguyên trong JAR chứa hướng dẫn sử dụng. Nếu phát triển phần nhập chuỗi thành cây, cần học thêm phân tích cú pháp (parsing) ngoài phạm vi chương này.
