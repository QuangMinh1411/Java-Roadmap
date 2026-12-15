# Chương 9 · Mô hình hóa bằng kế thừa, đa hình và giao diện trong Java

**Tài liệu nguồn** — Paul Deitel và Harvey Deitel, *Java for Programmers with Generative AI*, ấn bản thứ 5, Pearson, 2025. Chương 9, *Real-World Modeling with Inheritance, Polymorphism & Interfaces*, nằm ở trang **1005–1154** của tệp PDF. Số trang trong ghi chú là số thứ tự trang trong PDF, tính từ 1.

**Xuất xứ nội dung** — Nhãn **Giáo trình** dùng cho nội dung diễn giải từ sách. Nhãn **Bổ sung** dùng cho phần làm rõ quy tắc Java, sơ đồ dựng lại từ mô tả, mã minh họa và bài tự luyện. Các đoạn mã chạy được trong ghi chú đều được soạn cho tài liệu này.

**Khả năng đọc nguồn** — Đọc được phần văn bản, mô tả các hình và những kết quả đầu ra được dẫn dưới đây. Không xem trực tiếp được ảnh của sơ đồ UML về thành viên trường và hình học (§9.2, PDF 1016–1019), sơ đồ/bảng hành vi của hệ thống lương (§9.8, PDF 1064–1065) và sơ đồ `Payable` (§9.11.1, PDF 1095–1097). Bản trích xuất cũng cắt mép phải nhiều dòng mã, chẳng hạn Hình 9.9 và 9.20. Các sơ đồ Mermaid dựa trên lời mô tả đọc được, và các ô mã bên dưới là ví dụ độc lập.

## 1. Mục tiêu học tập và kiến thức tiên quyết

**Giáo trình** · Mục tiêu ở PDF 1005–1006 và tổng kết ở §9.17, PDF 1150–1153.

- Dùng `extends` để mô hình hóa quan hệ *là một* (is-a). Giải thích cách hàm tạo (constructor) của lớp con khởi tạo phần trạng thái do lớp cha quản lý và cách dùng `super`.
- Phân biệt kiểu khai báo (declared type) với kiểu thực tế lúc chạy (runtime type). Dự đoán phương thức được gọi khi xử lý đa hình (polymorphic processing).
- Dùng lớp trừu tượng (abstract class) cho trạng thái và hành vi chung, và dùng giao diện (interface) để biểu diễn hợp đồng mà nhiều lớp có thể thực hiện.
- Thiết kế đối tượng có thể đổi cách tính lương bằng kết hợp đối tượng (composition) và tiêm phụ thuộc (dependency injection). Kiểm soát khả năng mở rộng với `final` và `sealed`.

**Bổ sung · Kiến thức nên ôn trước**

| Kiến thức | Mức cần đạt | Chỗ ôn trong sách |
|---|---|---|
| Lớp, đối tượng, tham chiếu (class, object, reference) | Đọc được khai báo lớp, `new`, trường (field), phương thức (method) và `this` | §1.4, Ch. 8 |
| Đóng gói (encapsulation) | Hiểu `private`, `public`, hàm lấy/đặt (getter/setter), kiểm tra dữ liệu và hàm tạo | Ch. 8, nhất là §8.10, §8.19 |
| Mảng, danh sách và vòng lặp tăng cường (enhanced `for`) | Duyệt mảng tham chiếu hoặc `ArrayList` | Ch. 6, §9.5 |
| Biểu thức `switch` (switch expression) | Đọc được `case ... ->` và nhận ra `yield` trong một nhánh có khối lệnh | §5.5, §9.14 |
| Số thập phân chính xác (decimal arithmetic) | Đọc được `BigDecimal`, `add`, `multiply`, `compareTo` và `setScale` | §9.3.1–9.3.2, §9.8.4 |

## 2. Các khái niệm quan trọng

**Giáo trình · Diễn giải các định nghĩa**

| Khái niệm | Định nghĩa và dấu hiệu nhận biết | Nguồn |
|---|---|---|
| Lớp cha và lớp con (superclass, subclass) | Một lớp Java có một lớp cha trực tiếp. Quan hệ *is-a* truyền lên toàn bộ chuỗi lớp cha. `Object` là lớp gốc của hệ phân cấp lớp. | §9.2, PDF 1014–1020 · §9.4, PDF 1046–1048 |
| Kết hợp đối tượng (composition) | Một đối tượng giữ tham chiếu đến đối tượng khác để biểu diễn quan hệ *có một* (has-a), như `Employee` giữ một `CompensationModel`. | §9.1–9.2, PDF 1011, 1019–1020 · §9.13.2, PDF 1122–1125 |
| Ghi đè (overriding) | Lớp con cung cấp cách thực hiện riêng cho một phương thức đối tượng (instance method) kế thừa. `@Override` yêu cầu trình biên dịch kiểm tra quan hệ ghi đè. `super.method(...)` gọi phiên bản của lớp cha. | §9.3.1–9.3.2, PDF 1026–1028, 1040–1041 |
| Đa hình và liên kết động (polymorphism, dynamic binding) | Một lời gọi qua kiểu chung có thể chạy các bản triển khai khác nhau. Kiểu khai báo xác định phương thức nào có thể gọi. Kiểu thực tế của đối tượng xác định bản triển khai của phương thức đối tượng ghi đè. | §9.5–9.6, PDF 1048–1057 |
| Ép kiểu lên và xuống (upcasting, downcasting) | Ép kiểu lên là dùng tham chiếu dưới kiểu cha hoặc giao diện tương thích. Ép kiểu xuống là dùng tham chiếu dưới kiểu cụ thể hơn. `instanceof T t` kiểm tra đối tượng và cung cấp biến `t` kiểu `T` khi khớp. Đối tượng giữ nguyên danh tính. | §9.6, PDF 1050–1057 · §9.8.4, PDF 1080–1085 |
| Lớp trừu tượng và lớp cụ thể (abstract class, concrete class) | `abstract class` có thể có trường, hàm tạo, phương thức có thân và phương thức `abstract` không có thân. Lớp trừu tượng có thể có 0 phương thức trừu tượng. Lớp cụ thể cung cấp hoặc kế thừa bản triển khai cho mọi phương thức trừu tượng còn lại và có thể được khởi tạo. | §9.7, PDF 1057–1063 |
| Giao diện (interface) | Kiểu biểu diễn một hợp đồng (contract). Lớp có thể `implements` nhiều giao diện. Giao diện có thể `extends` các giao diện khác. Các trường khai báo trong giao diện mặc định là `public static final`. | §9.11, PDF 1090–1105 · §9.13.6, PDF 1136–1137 |
| Tiêm phụ thuộc (dependency injection) | Mã bên ngoài cung cấp đối tượng phụ thuộc. §9.13 đưa mô hình tính lương vào `Employee` qua hàm tạo (constructor injection), rồi cho phép thay mô hình qua setter (property injection). `Employee` gọi tiếp mô hình để tính lương (delegation). | §9.13.1–9.13.5, PDF 1120–1136 |
| `final`, `sealed`, `non-sealed` | `final` trên lớp chặn kế thừa, còn `final` trên phương thức đối tượng chặn ghi đè. `sealed` giới hạn các kiểu con trực tiếp (direct subtypes). Một lớp con trực tiếp được phép có thể đóng kín (`final`), giới hạn tiếp (`sealed`) hoặc mở rộng tự do (`non-sealed`). Giao diện con trực tiếp dùng `sealed` hoặc `non-sealed`. | §9.9, PDF 1086–1088 · §9.14, PDF 1138–1142 |
| Thành viên `protected` (protected member) | Mã trong cùng gói (package) truy cập được. Lớp con ở gói khác có quyền truy cập theo quy tắc dành cho lớp con. Ưu tiên trường `private` và phương thức kiểm soát truy cập để bảo vệ trạng thái. | §9.16, PDF 1146–1150 |
| Hàm tạo `private` (private constructor) | Có thể chặn mã khách tạo trực tiếp đối tượng, chia sẻ phần khởi tạo qua `this(...)`, hoặc buộc mã khách đi qua phương thức tạo đối tượng (factory method). | §9.15, PDF 1145–1146 |

**Giáo trình · Những phương thức của `Object`**. `toString()` biểu diễn đối tượng dưới dạng chuỗi. `getClass()` trả về đối tượng `Class` mô tả kiểu thực tế. `equals()` mặc định dựa trên danh tính tham chiếu. Khi ghi đè `equals()`, cần duy trì quy ước hai đối tượng bằng nhau có cùng `hashCode()`. `clone()` mặc định sao chép nông (shallow copy) khi phép sao chép được hỗ trợ. Nhóm `wait()`, `notify()` và `notifyAll()` dùng trong lập trình đồng thời (concurrency). (§9.4, PDF 1046–1048.)

**Giáo trình · Các dạng phương thức trong giao diện**. Phương thức thông thường chỉ có chữ ký là `public abstract`. `default` có thân, được thừa hưởng và có thể ghi đè. `static` gọi qua tên giao diện. `private` và `private static` dùng lại mã bên trong giao diện. Giao diện hàm (functional interface, hay SAM) có một hợp đồng phương thức trừu tượng và có thể được triển khai bằng biểu thức lambda (lambda expression). Giao diện đánh dấu (marker interface), ví dụ `Serializable`, dùng để đánh dấu một khả năng. (§9.11, PDF 1093–1094, 1097–1098 · §9.12, PDF 1113–1117.)

## 3. Nguyên lý hoạt động từng bước

### 3.1 Từ khởi tạo đến lời gọi đa hình

**Giáo trình** · §9.3, PDF 1021–1045 · §9.6, PDF 1050–1057 · §9.10, PDF 1088–1090.

1. Khai báo `SalariedCommissionEmployee extends SalariedEmployee`. Phần trạng thái chung như `name` và `salary` do lớp cha quản lý. Lớp con khai báo thêm doanh số và tỷ lệ hoa hồng.
2. Khi tạo đối tượng lớp con, `super(...)` chuyển dữ liệu khởi tạo cho hàm tạo lớp cha. Nếu lược lời gọi hàm tạo tường minh, Java chèn lời gọi hàm tạo không tham số của lớp cha, với điều kiện hàm tạo đó tồn tại và truy cập được. Hàm tạo thuộc về lớp khai báo nó.
3. Gán đối tượng lớp con đã tạo vào biến kiểu `SalariedEmployee`. Khi biên dịch `employee.calculateEarnings()`, trình biên dịch kiểm tra phương thức qua kiểu `SalariedEmployee`.
4. Lúc chạy, JVM chọn bản ghi đè theo lớp thực tế. Bản ghi đè của `SalariedCommissionEmployee` gọi `super.calculateEarnings()` để lấy lương cơ bản rồi cộng hoa hồng.
5. Khi cần hành vi riêng của lớp con, dùng `instanceof` với biến mẫu (pattern variable). Trong các lời gọi có chung hợp đồng, gọi đa hình trực tiếp qua kiểu chung. (§9.8.4, PDF 1080–1085.)

### 3.2 Từ duyệt bảng lương đến xử lý khoản chi

**Giáo trình** · §9.8, PDF 1063–1085 · §9.11.1–9.11.5, PDF 1094–1109.

1. Thiết kế bảng lương ban đầu dùng `Employee[]`. Mỗi phần tử trỏ đến một `SalariedEmployee` hoặc `CommissionEmployee`. Vòng lặp gọi `calculateEarnings()` cho từng người.
2. Quy tắc riêng của kỳ lương trong sách tăng lương cố định 10%. Vòng lặp dùng `instanceof SalariedEmployee employee` để lấy và cập nhật lương trước khi tính thu nhập. Sau đó, `getClass().getName()` cho biết tên lớp thực tế.
3. Khi cần xử lý thêm hóa đơn, khai báo `Payable.calculatePayment()`. `Invoice` trả về số lượng nhân đơn giá. `Employee.calculatePayment()` gọi `calculateEarnings()` và bản triển khai của lớp con tính ra số tiền.
4. Duyệt `Payable[]` và gọi cùng một phương thức cho hóa đơn và nhân viên. Kiểu chung ở đây mô tả khả năng được thanh toán.

### 3.3 Từ phân cấp nhân viên đến mô hình lương có thể thay thế

**Giáo trình** · §9.13, PDF 1117–1138 · §9.14, PDF 1138–1144.

1. Tách phép tính vào `CompensationModel.calculateEarnings()` và tạo hai bản triển khai `Salaried`, `Commission`.
2. Tạo mô hình phù hợp và truyền vào hàm tạo của `Employee`. Trong thiết kế này, `Employee` là lớp `final` và lưu tham chiếu kiểu `CompensationModel`.
3. Mỗi khi được hỏi thu nhập, `Employee` ủy quyền cho mô hình hiện tại. Khi chính sách thay đổi, truyền mô hình mới qua `setCompensationModel(...)`. Trong Hình 9.18, quy tắc tăng 10% tạo một `Salaried` mới rồi gắn lại vào cùng đối tượng `Employee`.
4. Hình 9.19 khóa danh sách triển khai trực tiếp bằng `sealed ... permits Salaried, Commission`. Hình 9.20 dùng `switch` khớp mẫu (pattern matching) với nhánh bao phủ cả hai kiểu, rồi trả về số tiền. Nhánh `Salaried` dùng khối lệnh và `yield` vì cần thay mô hình trước khi trả kết quả.

## 4. Thuật toán, kiến trúc, bảng và sơ đồ quan trọng

### 4.1 Quy tắc tính tiền của các ví dụ trong sách

**Giáo trình** · Các hàng thuộc những phiên bản ví dụ độc lập. Chẳng hạn, `SalariedEmployee` ở §9.3 có cấu trúc khác `SalariedEmployee` ở §9.8.

| Phiên bản | Phép tính / thay đổi | Kết quả trong sách | Nguồn |
|---|---|---|---|
| Mở rộng lớp lương cố định | `salary + grossSales × commissionRate` | Hình 9.4 cập nhật thành `500 + 8000 × 0.10 = 1300.00` USD | §9.3.2, PDF 1040–1044 |
| Minh họa liên kết động | Cùng đối tượng `SalariedCommissionEmployee` được gọi qua biến lớp con và biến lớp cha | Hai lời gọi đều cho `500 + 10000 × 0.04 = 900.00` USD | §9.6, Hình 9.5, PDF 1052–1057 |
| Hệ thống lương đa hình | Lương cố định nhân `1.10` trong kỳ này. Lương hoa hồng bằng doanh số nhân tỷ lệ | Sierra `1000.00 → 1100.00` USD. James `10000 × 0.06 = 600.00` USD | §9.8.4, Hình 9.9, PDF 1076–1085 |
| Thanh toán chung | Hóa đơn dùng `quantity × pricePerItem`. Khoản chi cho nhân viên bằng thu nhập | Hai hóa đơn `750.00` và `319.80` USD. Hai nhân viên nhận `1200.00` và `800.00` USD | §9.11.3–9.11.5, Hình 9.11–9.13, PDF 1098–1109 |
| Mô hình được tiêm | Thay `Salaried` bằng mô hình mới rồi tính qua mô hình đang giữ | Cả bản `instanceof` và bản `switch` đều cho Sierra `1100.00`, James `600.00` USD | §9.13.4 và §9.14, Hình 9.18–9.20, PDF 1131–1144 |

**Bổ sung · Mã giả cho luồng ở Hình 9.9**. Duyệt từng `Employee` → nếu khớp `SalariedEmployee`, cập nhật lương cố định bằng `lương hiện tại × 1.10` → gọi đa hình `calculateEarnings()` → định dạng kết quả. Một lượt duyệt mất `O(n)` lần gọi cho `n` nhân viên, nếu coi chi phí mỗi phép tính tiền là cố định. Áp dụng lại lượt cập nhật trên cùng dữ liệu sẽ tăng lương thêm lần nữa. (§9.8.4, PDF 1076–1085.)

### 4.2 Kế thừa lớp và hiện thực giao diện

**Bổ sung · Sơ đồ Mermaid** dựng từ mô tả UML ở §9.8 và §9.11.1–9.11.4, PDF 1064–1068, 1094–1104. Sơ đồ biểu diễn phiên bản đã thêm `Payable`.

```mermaid
classDiagram
    direction TB
    class Payable {
        <<interface>>
        +calculatePayment() BigDecimal
    }
    class Employee {
        <<abstract>>
        +calculateEarnings() BigDecimal
        +calculatePayment() BigDecimal
    }
    Payable <|.. Invoice
    Payable <|.. Employee
    Employee <|-- SalariedEmployee
    Employee <|-- CommissionEmployee
```

### 4.3 JVM chọn phương thức như thế nào?

**Bổ sung · Sơ đồ Mermaid** dựng từ §9.6, PDF 1050–1057. Luồng áp dụng cho lời gọi phương thức đối tượng có thể ghi đè.

```mermaid
flowchart TD
    A["Gọi phương thức qua biến kiểu chung"] --> B{"Kiểu khai báo cho phép lời gọi?"}
    B -->|Không| C["Lỗi biên dịch"]
    B -->|Có| D{"Tham chiếu là null?"}
    D -->|Có| E["NullPointerException"]
    D -->|Không| F["JVM chọn bản triển khai theo kiểu thực tế"]
    F --> G["Thực thi phương thức"]
```

### 4.4 Thiết kế với đối tượng phụ trách cách tính lương

**Bổ sung · Sơ đồ Mermaid** dựng từ §9.13.1–9.13.5, PDF 1122–1136. Mũi tên `has-a` biểu diễn trường tham chiếu, còn mũi tên nét đứt biểu diễn hiện thực giao diện.

```mermaid
classDiagram
    direction TB
    class Employee {
        -CompensationModel model
        +setCompensationModel(model) void
        +calculateEarnings() BigDecimal
    }
    class CompensationModel {
        <<interface>>
        +calculateEarnings() BigDecimal
    }
    Employee --> CompensationModel : has-a
    CompensationModel <|.. Salaried
    CompensationModel <|.. Commission
```

## 5. Ví dụ mã có giải thích và kết quả mong đợi

**Bổ sung · Mã tự soạn.** Mỗi khối Java là một chương trình riêng. Lưu với tên lớp `public`, rồi chạy `javac --release 21 TenLop.java` và `java TenLop`. Dùng JDK 21 trở lên cho cả ba ví dụ. `BigDecimal` nhận số tiền từ chuỗi thập phân để tránh sai số do chuyển từ `double`. Các giá trị minh họa dùng chung một đơn vị tiền giả định.

### A. Kế thừa phí giao hàng và gọi qua kiểu cha

Liên hệ giáo trình · §9.3.2 và §9.6, Hình 9.3–9.5, PDF 1032–1057.

```java
import java.math.BigDecimal;

class StandardDelivery {
    private final BigDecimal baseFee;

    StandardDelivery(BigDecimal baseFee) {
        this.baseFee = baseFee;
    }

    BigDecimal fee() {
        return baseFee;
    }
}

final class ExpressDelivery extends StandardDelivery {
    private final BigDecimal surcharge;

    ExpressDelivery(BigDecimal baseFee, BigDecimal surcharge) {
        super(baseFee);
        this.surcharge = surcharge;
    }

    @Override
    BigDecimal fee() {
        return super.fee().add(surcharge);
    }

    BigDecimal surcharge() {
        return surcharge;
    }
}

public class DeliveryDemo {
    public static void main(String[] args) {
        StandardDelivery delivery = new ExpressDelivery(
                new BigDecimal("20.00"), new BigDecimal("7.50"));
        System.out.println("Fee = " + delivery.fee().toPlainString());

        if (delivery instanceof ExpressDelivery express) {
            System.out.println("Surcharge = " + express.surcharge().toPlainString());
        }
    }
}
```

- `super(baseFee)` khởi tạo phần dữ liệu của lớp cha. Trường `baseFee` vẫn là `private` và lớp con dùng `super.fee()` để lấy phí cơ bản qua phương thức.
- `delivery` có kiểu khai báo `StandardDelivery`, nhưng đối tượng là `ExpressDelivery` nên `fee()` cộng phụ phí. Biến mẫu `express` có kiểu phù hợp để gọi `surcharge()`.

Kết quả mong đợi

```text
Fee = 27.50
Surcharge = 7.50
```

### B. Thanh toán đa hình và thay mô hình tính phí

Liên hệ giáo trình · §9.11.2–9.11.5 và §9.13.1–9.13.5, PDF 1097–1109, 1122–1136. Ví dụ này kết hợp hai ý của chương vào một tình huống thanh toán cho cộng tác viên và hóa đơn.

```java
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

interface Payable {
    BigDecimal calculatePayment();
}

interface RateModel {
    BigDecimal amount();
}

record FlatRate(BigDecimal fee) implements RateModel {
    @Override
    public BigDecimal amount() {
        return fee;
    }
}

record HourlyRate(int hours, BigDecimal rate) implements RateModel {
    @Override
    public BigDecimal amount() {
        return rate.multiply(BigDecimal.valueOf(hours));
    }
}

final class Contractor implements Payable {
    private RateModel model;

    Contractor(RateModel model) {
        this.model = Objects.requireNonNull(model);
    }

    void setRateModel(RateModel model) {
        this.model = Objects.requireNonNull(model);
    }

    @Override
    public BigDecimal calculatePayment() {
        return model.amount();
    }
}

record Invoice(int quantity, BigDecimal unitPrice) implements Payable {
    @Override
    public BigDecimal calculatePayment() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}

public class BillingDemo {
    public static void main(String[] args) {
        var contractor = new Contractor(new FlatRate(new BigDecimal("100.00")));
        Payable[] payments = {contractor, new Invoice(3, new BigDecimal("19.95"))};
        printPayments(payments);

        contractor.setRateModel(new HourlyRate(8, new BigDecimal("15.00")));
        printPayments(payments);
    }

    private static void printPayments(Payable[] payments) {
        for (Payable payment : payments) {
            BigDecimal amount = payment.calculatePayment().setScale(2, RoundingMode.HALF_EVEN);
            System.out.println(payment.getClass().getSimpleName() + " = " + amount.toPlainString());
        }
    }
}
```

- `Payable[]` chứa hai loại đối tượng. Mỗi lượt gọi `calculatePayment()` chạy phép tính phù hợp với đối tượng hiện tại.
- `Contractor` nhận mô hình khi khởi tạo rồi ủy quyền cho `model.amount()`. Setter đổi mô hình sang tính theo giờ. Phần tử trong mảng vẫn tham chiếu đến cùng cộng tác viên.
- `printPayments` định dạng số tiền ở đầu ra với hai chữ số thập phân. Mã demo nhận dữ liệu số cố định. Phần thực hành ở mục 9 yêu cầu bổ sung kiểm tra giá trị âm và các biên.

Kết quả mong đợi

```text
Contractor = 100.00
Invoice = 59.85
Contractor = 120.00
Invoice = 59.85
```

### C. `switch` bao phủ một giao diện `sealed`

Liên hệ giáo trình · §9.14, Hình 9.19–9.20, PDF 1138–1144. Ví dụ áp dụng cho hai phương thức nhận hàng.

```java
sealed interface Fulfillment permits Pickup, Courier {}

record Pickup(String store) implements Fulfillment {}
record Courier(String address) implements Fulfillment {}

public class FulfillmentDemo {
    static String label(Fulfillment fulfillment) {
        return switch (fulfillment) {
            case Pickup p -> "Pickup: " + p.store();
            case Courier c -> "Courier: " + c.address();
        };
    }

    public static void main(String[] args) {
        System.out.println(label(new Pickup("Store A")));
        System.out.println(label(new Courier("10 Main Street")));
    }
}
```

- `permits` nêu hai kiểu triển khai trực tiếp. Hai `record` mặc định là `final`.
- `switch` trả về chuỗi và bao phủ cả hai kiểu đã khai báo. Nếu sau này thêm một kiểu được phép, trình biên dịch yêu cầu phạm vi của các nhánh vẫn đầy đủ. Ví dụ dùng đầu vào khác `null`.

Kết quả mong đợi

```text
Pickup: Store A
Courier: 10 Main Street
```

## 6. Các lỗi phổ biến và cách tránh

| Tình huống | Cách xử lý | Căn cứ |
|---|---|---|
| Viết `tostring()` hoặc thêm nhầm tham số khi định ghi đè `toString()` | Gắn `@Override` để trình biên dịch phát hiện chữ ký (signature) sai. Khi hiện thực phương thức giao diện `public`, giữ mức truy cập `public`. | **Giáo trình** · §9.3.1, PDF 1027–1032 · §9.11.2–9.11.3, PDF 1097–1101 |
| Gọi lại chính phương thức đang ghi đè khi cần dùng bản lớp cha | Dùng `super.calculateEarnings()` để gọi đúng phiên bản. Tự gọi đệ quy vô hạn có thể dẫn đến tràn ngăn xếp (`StackOverflowError`). | **Giáo trình** · §9.3.2, PDF 1040–1041 |
| Bỏ `super(...)` trong khi lớp cha chỉ có hàm tạo nhận tham số | Truyền đối số vào `super(...)`. Dùng cú pháp theo phiên bản Java đang biên dịch. | **Giáo trình** · §9.3.1–9.3.2, PDF 1025–1026, 1038–1039 |
| Hàm tạo lớp cha gọi phương thức có thể ghi đè | Phương thức lớp con có thể chạy khi trường của lớp con vẫn mang giá trị mặc định. Tách kiểm tra dùng chung thành hàm `private static`. Một phương thức `private` hoặc `final` chỉ phù hợp nếu chuỗi gọi của nó cũng tránh phương thức có thể ghi đè. | **Giáo trình** · §9.10, PDF 1088–1090 |
| Gọi `getSalary()` trên biến kiểu `Employee` hoặc ép kiểu xuống không kiểm tra | Gọi qua biến mẫu từ `instanceof SalariedEmployee employee` khi thật sự cần thao tác riêng. Ép kiểu sai đối tượng gây `ClassCastException`. | **Giáo trình** · §9.8.4, PDF 1080–1085 |
| Dùng trường `protected` để cho lớp con tự sửa số tiền | Dùng trường `private` và phương thức kiểm tra điều kiện hợp lệ. Đặt quy tắc kiểm tra ở cả các đường tạo và cập nhật đối tượng. | **Giáo trình** · §9.3.1, PDF 1024–1026 · §9.16, PDF 1147–1150 |
| Nhầm `0.06` với `6`, dùng `double` cho tiền hoặc bỏ quên giá trị trả về từ `setScale` | Biểu diễn 6% bằng `new BigDecimal("0.06")`. Dùng kết quả trả về của `multiply` và `setScale`. Xác định rõ điểm và chế độ làm tròn (rounding mode). | **Bổ sung** · Liên hệ cách sách dùng `BigDecimal` và `HALF_EVEN` ở §9.8.4, PDF 1076–1079 |
| Quy tắc tăng lương bị chạy lại khi in báo cáo | Tách thao tác cập nhật chính sách khỏi phần đọc và hiển thị. Kiểm thử việc in lại để phát hiện tăng lương lặp. | **Bổ sung** · Phân tích vòng lặp ở Hình 9.9 và 9.18, PDF 1076–1082, 1131–1134 |

**Bổ sung · Làm rõ vài chi tiết trong nguồn**

- §9.9, PDF 1086–1087, dùng cách nói `static` là “implicitly final”. Theo đặc tả Java, phương thức `static` của lớp có thể bị che khuất (method hiding) bởi phương thức `static` tương thích ở lớp con. Ghi đè áp dụng cho phương thức đối tượng, còn khai báo `static final` cấm việc che khuất phương thức đó. [JLS §8.4.3.3 và §8.4.8.2](https://docs.oracle.com/javase/specs/jls/se25/html/jls-8.html#jls-8.4.8.2)
- Bảng ở §9.11.6, PDF 1109–1111, gộp mảng với `Iterable`. Theo đặc tả, `for` tăng cường có hai trường hợp riêng cho mảng và `Iterable`. `ArrayList` thuộc trường hợp `Iterable`, còn Java hỗ trợ duyệt mảng trực tiếp. Nhóm API trong bảng còn có `Comparable` cho thứ tự tự nhiên (natural ordering), `Runnable` cho tác vụ (task) và `AutoCloseable` cho đóng tài nguyên (resource closing). [JLS §14.14.2](https://docs.oracle.com/javase/specs/jls/se25/html/jls-14.html#jls-14.14.2)
- Với thành viên đối tượng `protected` ở **gói khác**, lớp con `Child` có thể dùng `this.member`, `super.member` hoặc một tham chiếu kiểu `Child` hay lớp con của `Child`. Một biến khai báo kiểu lớp cha chưa đủ điều kiện. (§9.16, PDF 1147–1148.) [JLS §6.6.2.1](https://docs.oracle.com/javase/specs/jls/se25/html/jls-6.html#jls-6.6.2.1)
- §9.3.2, PDF 1038–1039, mô tả quy tắc `super(...)` đứng đầu thân hàm tạo và nhắc đến đề xuất thay đổi. Từ Java 25, thân hàm tạo linh hoạt (flexible constructor bodies) cho phép đặt một số câu lệnh hợp lệ trước lời gọi hàm tạo tường minh, chẳng hạn kiểm tra đối số. Ví dụ A dùng cú pháp tương thích Java 21. [Oracle Java 25 · Flexible Constructor Bodies](https://docs.oracle.com/en/java/javase/25/language/flexible-constructor-bodies.html)
- PDF 1037 diễn giải ngưỡng `grossSales` theo hai cách trong cùng trang, và biểu thức kiểm tra ở PDF 1033–1034 bị cắt bên phải. Vì vậy, ghi chú không khẳng định trường hợp doanh số bằng 0 được xử lý thế nào trong Hình 9.3. Điều kiện biên ở mục 9–10 là yêu cầu tự soạn. Ngoài ra, chú thích Hình 9.2 ở PDF 1032 gọi tên `CommissionEmployee`, trong khi đoạn giới thiệu ở PDF 1030 xác định chương trình minh họa kiểm thử `SalariedEmployee`.

## 7. So sánh các công nghệ và phương pháp liên quan

**Bổ sung · Bảng đối chiếu** tổng hợp các lựa chọn từ giáo trình.

| Lựa chọn | Khi phù hợp | Đổi lại | Liên hệ giáo trình |
|---|---|---|---|
| Kế thừa (inheritance) | Kiểu con có quan hệ *is-a* ổn định và chia sẻ trạng thái hoặc hành vi | Lớp con phụ thuộc vào hợp đồng và cấu trúc mở rộng của lớp cha | §9.2–9.3, PDF 1014–1045 · §9.13, PDF 1118–1119 |
| Kết hợp + tiêm phụ thuộc (composition + dependency injection) | Hành vi có thể đổi độc lập với danh tính, như đổi `CompensationModel` khi thăng chức | Cần mô hình hành vi riêng và một chỗ tạo hoặc truyền đối tượng phụ thuộc | §9.13.2–9.13.5, PDF 1122–1136 |
| Lớp trừu tượng (abstract class) | Các lớp cùng họ cần chia sẻ trường đối tượng, hàm tạo hoặc mã chung | Dùng vị trí lớp cha trực tiếp duy nhất của lớp Java | §9.7, PDF 1057–1062 · §9.13.6, PDF 1136–1137 |
| Giao diện (interface) | Các lớp có thể khác họ nhưng cùng khả năng, như `Invoice` và `Employee` đều là `Payable` | Trạng thái từng đối tượng do lớp triển khai quản lý | §9.11, PDF 1090–1113 · §9.13.6, PDF 1136–1137 |
| Ghi đè (overriding) và nạp chồng (overloading) | Ghi đè thay hành vi theo đối tượng lúc chạy. Nạp chồng dùng cùng tên với các danh sách tham số khác nhau để chọn chữ ký lúc biên dịch | Kiểu khai báo và kiểu đối số chi phối chọn chữ ký. Kiểu thực tế chi phối bản ghi đè của chữ ký đã chọn | §9.3.1, PDF 1027–1028 · §9.6, PDF 1055–1057 · bài AI 9.3, PDF 1153 |
| `instanceof` và `switch` khớp mẫu | `instanceof` phù hợp với một ngoại lệ theo kiểu, như tăng lương riêng. `switch` phù hợp khi cần liệt kê nhánh cho một tập kiểu đã biết | Càng nhiều nơi phân nhánh theo kiểu, càng nhiều chỗ phải xét khi thêm kiểu. Bản `switch` bao phủ đầy đủ (exhaustive) trên hệ `sealed` có kiểm tra độ bao phủ khi biên dịch | §9.8.4, PDF 1080–1085 · §9.14, PDF 1138–1144 |
| Giao diện mở và giao diện `sealed` | Giao diện mở cho phép thêm triển khai độc lập. `sealed` phù hợp khi muốn kiểm soát tập kiểu con trực tiếp | Thêm kiểu mới vào hệ `sealed` có thể yêu cầu cập nhật `permits` và các `switch` liên quan | §9.13.5, PDF 1134–1136 · §9.14, PDF 1138–1144 |

**Bổ sung · Mốc phiên bản**. `instanceof` khớp mẫu hoàn tất ở Java 16 theo §9.8.4 (PDF 1081–1085). `sealed` hoàn tất ở Java 17 và `switch` khớp mẫu hoàn tất ở Java 21. [Oracle Java 17 · Language Changes](https://docs.oracle.com/en/java/javase/17/language/java-language-changes-release.html) · [Oracle Java 21 · Language Changes](https://docs.oracle.com/en/java/javase/21/language/java-language-changes-release.html)

## 8. Mười câu hỏi ôn tập kèm đáp án

**Bổ sung · Câu hỏi và đáp án tự soạn dựa trên các mục được dẫn.**

| # | Câu hỏi | Đáp án | Nguồn |
|---:|---|---|---|
| 1 | `Teacher` có thể dùng ở vị trí nhận `CommunityMember` vì sao? | Quan hệ *is-a* truyền qua chuỗi `Teacher → Faculty → Employee → CommunityMember`. | §9.2, PDF 1016–1018 |
| 2 | Lớp cha chỉ có hàm tạo `Parent(String name)`. Hàm tạo lớp con cần làm gì? | Gọi `super(name)` với giá trị phù hợp hoặc ủy quyền bằng `this(...)` đến hàm tạo lớp con thực hiện lời gọi đó. | §9.3.1–9.3.2, PDF 1025–1026, 1038–1039 |
| 3 | Trong Hình 9.5, biến `SalariedEmployee` trỏ đến `SalariedCommissionEmployee`. Với lương 500, doanh số 10000 và tỷ lệ 0.04, `calculateEarnings()` trả về bao nhiêu? | Bản ghi đè của lớp thực tế trả `500 + 10000 × 0.04 = 900.00`. | §9.6, PDF 1052–1057 |
| 4 | Vì sao `currentEmployee.getSalary()` lỗi khi biến có kiểu `Employee`? | `getSalary()` thuộc `SalariedEmployee`. Trình biên dịch tra phương thức qua kiểu `Employee`. Một biến mẫu kiểu `SalariedEmployee` cho phép gọi sau khi khớp. | §9.8.4, PDF 1081–1085 |
| 5 | Lớp khai báo `abstract` và có toàn phương thức có thân thì có thể gọi `new` trực tiếp không? | Không. `abstract` tự nó cấm khởi tạo trực tiếp. Vẫn có thể khai báo tham chiếu kiểu lớp đó và trỏ đến đối tượng lớp con cụ thể. | §9.7, PDF 1059–1061 |
| 6 | `Payable` cho phép xử lý `Invoice` và `Employee` chung như thế nào? | Cả hai đều đáp ứng hợp đồng `calculatePayment()`. Một vòng lặp trên `Payable[]` gọi đúng cách tính của mỗi đối tượng. | §9.11.1–9.11.5, PDF 1094–1109 |
| 7 | Phương thức `default` khác `static` và `private` trong giao diện thế nào? | `default` là hành vi đối tượng có sẵn và có thể ghi đè. `static` được gọi qua tên giao diện. `private` phục vụ tái sử dụng mã bên trong giao diện. | §9.12, PDF 1113–1117 |
| 8 | Vì sao gọi phương thức có thể ghi đè từ hàm tạo lớp cha gây lỗi khó tìm? | Liên kết động có thể chạy bản lớp con trước khi phần khởi tạo lớp con hoàn tất. Phương thức có thể đọc `null`, `0` hoặc trạng thái chưa sẵn sàng. | §9.10, PDF 1088–1090 |
| 9 | Khi nhân viên đổi từ lương cố định sang hoa hồng ở thiết kế §9.13, cần thay phần nào? | Tạo một `Commission` và tiêm bằng `setCompensationModel(...)`. Tham chiếu đến `Employee` vẫn trỏ đến cùng đối tượng. | §9.13.2, §9.13.5, PDF 1123–1125, 1134–1136 |
| 10 | Khi nào `switch` trên `CompensationModel` ở Hình 9.20 có thể bỏ `default`? | Khi các nhánh bao phủ cả hai kiểu `Salaried` và `Commission` mà giao diện `sealed` cho phép. Nếu bổ sung kiểu con trực tiếp, cần kiểm tra lại độ bao phủ. `null` là trường hợp riêng. | §9.14, PDF 1138–1144 |

## 9. Năm bài thực hành tăng dần độ khó

**Bổ sung · Đề tự soạn.** Phần *Generative AI Exercises* của sách ở PDF 1153–1154 gợi ý tìm hiểu về hai cách tiêm phụ thuộc, phương thức `default`, đa hình lúc biên dịch/lúc chạy và kết hợp đối tượng so với kế thừa. Các bài dưới đây dùng những chủ đề đó để thực hành bằng Java.

| Mức | Bài thực hành | Tiêu chí tự kiểm tra | Điểm tựa trong sách |
|---:|---|---|---|
| 1 | Từ ví dụ A, bổ sung kiểm tra phí và phụ phí không âm. Thêm `toString()` cho `StandardDelivery` và ghi đè trong `ExpressDelivery` bằng `super.toString()`. | `0.00` hợp lệ, `-0.01` gây `IllegalArgumentException`. Chuỗi của giao hàng nhanh có cả phí gốc lẫn phụ phí. | §9.3.1–9.3.2, PDF 1024–1041 |
| 2 | Viết `abstract class Ticket` với `price()`. Triển khai `AdultTicket` giá `120.00` và `StudentTicket` giá `80.00`. Tính tổng bằng một vòng lặp `Ticket[]`. | Một vé mỗi loại cho `200.00`. Thêm `ChildTicket` giá `50.00` cho tổng `250.00` bằng cùng vòng lặp. | §9.7–9.8, PDF 1057–1085 |
| 3 | Mở rộng ví dụ B với `Refund` hiện thực `Payable`, trả giá trị âm theo quy ước bù trừ của bài. Thêm `default String category()` và ghi đè trong `Refund`. | Với cộng tác viên `100.00`, hóa đơn `59.85` và khoản hoàn `-10.00`, tổng ròng `149.85`. Vòng lặp chỉ dùng kiểu `Payable`. | §9.11–9.12, PDF 1090–1117 |
| 4 | Thêm `CommissionRate` vào ví dụ B. Tạo quy tắc thay mô hình qua setter. Kiểm tra doanh số `>= 0`, tỷ lệ `0 < rate < 1` và kiểm tra mô hình `null`. | `2000.00 × 0.075 = 150.00`. Doanh số 0 hợp lệ. Kiểm thử tỷ lệ 0 và 1, giá trị âm, mô hình `null` và việc đổi mô hình trên cùng một đối tượng. | §9.13.1–9.13.5, PDF 1122–1136 |
| 5 | Đổi `RateModel` mở rộng từ bài 4 sang `sealed` với `FlatRate`, `HourlyRate`, `CommissionRate`. Viết `switch` khớp mẫu chỉ để tạo nhãn báo cáo. Thêm `BonusRate` vào `permits`, rồi quan sát và sửa lỗi về độ bao phủ. | Có một ca thử cho từng mô hình. Phép tính tiền vẫn qua `RateModel.amount()`. Khi thêm kiểu mới và chưa cập nhật `switch`, `javac` phát hiện thiếu nhánh. | §9.14, PDF 1138–1144 |

## 10. Mini project · Bảng chi trả cho nhóm dự án

**Bổ sung · Đề dự án tự soạn.** Viết chương trình dòng lệnh (CLI) in bảng chi trả cho nhân sự và hóa đơn của một nhóm dự án. Người dùng có thể chạy kịch bản đổi chính sách trả công cho một nhân sự giữa hai báo cáo. Lấy ý tưởng `Payable` từ §9.11 và mô hình tính lương thay được từ §9.13–9.14 (PDF 1090–1109, 1117–1144).

### Kiến trúc và yêu cầu chức năng

| Thành phần | Trách nhiệm |
|---|---|
| `Payable` | Khai báo `calculatePayment()`. Dùng chung cho `TeamMember` và `PurchaseInvoice`. |
| `TeamMember` | Giữ mã nhân sự và tham chiếu `CompensationModel`. Tiêm mô hình ban đầu bằng hàm tạo, hỗ trợ thay bằng setter, ủy quyền phép tính tiền. |
| `CompensationModel` | Có `FixedPay`, `HourlyPay`, `SalesCommission`. Mỗi kiểu tự giữ và kiểm tra dữ liệu cần cho công thức. |
| `PurchaseInvoice` | Giữ mã, số lượng và đơn giá. Trả số lượng nhân đơn giá. |
| `PayoutReport` | Duyệt `List<Payable>`, gọi `calculatePayment()`, hiển thị từng khoản rồi tổng hợp. Có thể gọi lại báo cáo mà số tiền đã lưu không thay đổi. |

```mermaid
flowchart TD
    R["PayoutReport"] --> P["Danh sách Payable"]
    P --> T["TeamMember"]
    P --> I["PurchaseInvoice"]
    T --> M["CompensationModel"]
    M --> F["FixedPay"]
    M --> H["HourlyPay"]
    M --> S["SalesCommission"]
```

### Mốc triển khai và tiêu chí nghiệm thu

1. Tạo ba mô hình, kiểm thử từng công thức và điều kiện biên. Lương cố định, đơn giá, số giờ, số lượng và doanh số đều `>= 0`. Tỷ lệ hoa hồng thuộc khoảng `(0, 1)`. Mô hình thanh toán của nhân sự phải khác `null`.
2. Cài đặt `TeamMember`, `PurchaseInvoice` và báo cáo đa hình. Dùng `BigDecimal` và quy ước của bài là làm tròn từng khoản đến hai chữ số với `HALF_EVEN` rồi cộng các khoản đã làm tròn. Kiểm tra biên làm tròn `10.005 → 10.00` và `10.015 → 10.02`.
3. Chạy dữ liệu mẫu và đối chiếu tổng bên dưới. Đổi `A01` từ `FixedPay` sang `HourlyPay(10, 120.00)`. Xác nhận chỉ khoản của `A01` đổi, mã của nhân sự vẫn giữ nguyên. In lại báo cáo lần nữa và so sánh kết quả.
4. Mở rộng tùy chọn với `sealed` và một `switch` khớp mẫu để tạo nhãn từng chính sách. Giữ phép tính trong các bản triển khai `CompensationModel`.

| Khoản | Dữ liệu mẫu | Lần đầu | Sau khi đổi mô hình của `A01` |
|---|---|---:|---:|
| `A01` | Lương cố định `1000.00` → `10 × 120.00` | `1000.00` | `1200.00` |
| `B02` | `20` giờ × `25.50` | `510.00` | `510.00` |
| `C03` | `8000.00` doanh số × `0.05` | `400.00` | `400.00` |
| `INV-04` | `4` đơn vị × `79.95` | `319.80` | `319.80` |
| **Tổng** | | **`2229.80`** | **`2429.80`** |
