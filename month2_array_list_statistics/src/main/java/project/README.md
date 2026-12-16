# Gradebook MVC · Menu console

Gradebook quản lý sinh viên, môn học, lượt đăng ký và điểm bằng menu đánh số.
Chương trình hỏi từng thông tin trên một dòng. Khi khởi động,
[GradebookFixture](fixture/GradebookFixture.java) tạo 10 sinh viên, 3 môn và 29 đăng ký
có điểm. S001 học JAVA và SQL. Chín sinh viên còn lại học thêm OOP.
Dữ liệu được lưu trong bộ nhớ và tạo lại khi mở chương trình.

## Biên dịch và chạy

Cần JDK 25. Từ thư mục gốc JavaRoadmap, chạy trong cùng một terminal.

```sh
cd month2_array_list_statistics
javac -encoding UTF-8 -d target/gradebook-menu -sourcepath src/main/java \
  src/main/java/project/GradebookCli.java \
  src/test/java/project/GradebookChecks.java src/test/java/project/GradebookMvcChecks.java
java -cp target/gradebook-menu project.GradebookCli
```

Trong IntelliJ, chạy `GradebookCli.main()`.

```text
===== MENU GRADEBOOK =====
 1. Thêm sinh viên
 2. Xem danh sách sinh viên
 3. Thêm môn học
 4. Xem danh sách môn học
 5. Đăng ký môn học cho sinh viên
 6. Nhập / cập nhật điểm
 7. Xem bảng điểm sinh viên
 8. Tìm sinh viên theo tên
 9. Xem bảng xếp hạng
10. Đổi chính sách xếp loại
 0. Thoát
```

Chọn số rồi nhấn Enter. Mỗi thao tác hoàn tất sẽ quay lại menu.
Trong biểu mẫu, nhập `/huy` ở bất kỳ trường nào để hủy và quay lại menu.
Tên “Huy” vẫn là tên sinh viên hợp lệ. Điểm `0` là điểm hợp lệ, còn lựa chọn `0`
ở menu chính dùng để thoát. Khi hết đầu vào, phiên kết thúc kể cả lúc đang nhập dở.

## Ví dụ thêm sinh viên, môn học và đăng ký

Dưới đây là các giá trị cần nhập lần lượt, mỗi giá trị trên một dòng.

| Công việc | Các dòng nhập theo thứ tự | Kết quả |
|---|---|---|
| Thêm sinh viên | `1` → `S011` → `Đặng Hải Yến` | Thêm sinh viên S011. |
| Thêm môn | `3` → `WEB` → `Lập trình web` → `2` | Thêm môn WEB, 2 tín chỉ. |
| Đăng ký học | `5` → `S011` → `WEB` | S011 học WEB, điểm đang trống. |
| Nhập điểm | `6` → `S011` → `WEB` → `8.5` | Lưu điểm 8.5. |
| Xem kết quả | `7` → `S011` | Trung bình 8.500000, xếp loại tốt theo chính sách mặc định. |
| Thoát | `0` | Kết thúc chương trình. |

Khi chọn 5, chương trình hiện danh sách sinh viên và môn để tra mã. Nếu chưa có
sinh viên hoặc chưa có môn, chương trình hướng dẫn chọn 1 hoặc 3 trước.
Chọn 6 sẽ hiện các môn mà sinh viên đã đăng ký để chọn môn cần ghi điểm.

Tín chỉ sai như `abc`, `0`, `-1` được hỏi lại ngay ở trường tín chỉ.
Điểm sai như `11`, `-1`, `NaN`, `8,5` cũng được hỏi lại ở trường điểm.
Nhập `8.5` bằng dấu chấm. Để giữ nguyên điểm cũ và trở về menu, nhập `/huy`.
Mã hoặc tên trống sẽ được yêu cầu nhập lại. Mã trùng, mã không tồn tại và đăng ký
trùng được service từ chối, sau đó chương trình quay về menu chính.

## Cấu trúc MVC

```text
project/
├── GradebookCli.java
├── controller/
│   └── GradebookController.java
├── view/
│   ├── GradebookView.java
│   └── ConsoleGradebookView.java
├── model/
│   ├── Student.java
│   ├── Course.java
│   ├── Enrollment.java
│   ├── Evaluation.java
│   ├── RankedStudent.java
│   └── policy/
│       └── GradingPolicy.java
├── service/
│   └── GradebookService.java
├── fixture/
│   └── GradebookFixture.java
├── demo-input.txt
└── visualization/
```

| Thành phần | Trách nhiệm |
|---|---|
| [GradebookCli](GradebookCli.java) | Tạo service có dữ liệu mẫu, view console và controller, rồi gọi `run()`. |
| [GradebookController](controller/GradebookController.java) | Điều phối menu, thu thập dữ liệu biểu mẫu, giữ policy, gọi service và xử lý lỗi. |
| [GradebookView](view/GradebookView.java) | Hợp đồng đọc dòng, hỏi thông tin và hiển thị dữ liệu. |
| [ConsoleGradebookView](view/ConsoleGradebookView.java) | Dùng Scanner, PrintStream, in menu, câu hỏi và kết quả. |
| [GradebookService](service/GradebookService.java) | Lưu trạng thái sổ điểm, bảo vệ đăng ký, cập nhật điểm, tìm kiếm, tính trung bình và xếp hạng. |
| [Student](model/Student.java), [Course](model/Course.java), [Enrollment](model/Enrollment.java) | Mô hình dữ liệu và các bất biến của từng đối tượng. |
| [Evaluation](model/Evaluation.java), [RankedStudent](model/RankedStudent.java) | Các record kết quả để truyền từ service qua controller đến view. |
| [GradingPolicy](model/policy/GradingPolicy.java) | Interface và hai lớp thực hiện thuật toán xếp loại. |
| [GradebookFixture](fixture/GradebookFixture.java) | Tạo dữ liệu mẫu bằng các phương thức service. |

Model trong MVC này bao gồm dữ liệu thuộc `model` và nghiệp vụ thuộc `service`.
Controller nhận service và view qua constructor. Cách truyền đối tượng này là
dependency injection bằng Java thuần. View nhận các đối tượng kết quả để hiển thị.
Service không dùng Scanner, PrintStream hoặc tham chiếu đến view/controller.

```mermaid
flowchart LR
    User[Người dùng] -->|chọn số và nhập từng trường| View[ConsoleGradebookView]
    Controller[GradebookController] -->|showMenu và prompt| View
    View -->|Optional chứa dữ liệu nhập| Controller
    Controller -->|gọi nghiệp vụ khi đủ dữ liệu| Model[GradebookService và model]
    Model -->|dữ liệu hoặc ngoại lệ| Controller
    Controller -->|yêu cầu hiển thị| View
    View -->|kết quả hoặc lỗi| User
```

## Luồng đăng ký theo menu

1. `main()` lắp ghép các đối tượng. `GradebookController.run()` yêu cầu view in menu
   rồi gọi `prompt()` để nhận lựa chọn.
2. Chọn 1 gọi `addStudent()`. Controller đọc mã và họ tên, sau đó mới gọi
   `book.addStudent(id, name)`. Service chuẩn hóa mã, tạo Student và kiểm tra trùng.
3. Chọn 3 gọi `addCourse()`. Controller đọc mã, tên, tín chỉ. `readCredits()` lặp đến
   khi nhận được số nguyên dương hoặc người dùng hủy. Service kiểm tra lại bất biến.
4. Chọn 5 gọi `enrollStudent()`. Controller lấy hai danh sách để view hiển thị,
   đọc mã sinh viên, kiểm tra sinh viên tồn tại, rồi đọc mã môn và gọi `enroll()`.
5. Service tra đối tượng Student và Course. `indexOf()` kiểm tra cặp đã đăng ký.
   Nếu hợp lệ, service thêm Enrollment với `OptionalDouble.empty()`.
6. Controller báo đăng ký thành công, rồi vòng lặp in lại menu.
   Chọn 6 để nhập điểm, chọn 7 để xem kết quả.

Mỗi biểu mẫu hoàn tất việc đọc dữ liệu trước khi gọi phương thức thay đổi trạng thái.
Nếu người dùng nhập `/huy`, controller bắt `CancelledForm` và quay về menu.
Nếu view trả `Optional.empty()`, `EndOfInput` kết thúc phiên. Cả hai trường hợp đều
không gọi thao tác ghi của biểu mẫu đang nhập dở.

## Quan hệ Student–Course–Enrollment

Một sinh viên học nhiều môn và một môn có nhiều sinh viên. Mỗi Enrollment lưu
một cặp sinh viên–môn cùng điểm riêng của cặp đó.

| Sinh viên | Môn | Điểm |
|---|---|---:|
| S001 | JAVA | 8 |
| S001 | SQL | 6 |
| S007 | JAVA | 9 |

Hai dòng đầu cùng tham chiếu đến Student S001. Dòng đầu và dòng cuối cùng dùng
Course JAVA. Điểm nằm trong Enrollment để mỗi sinh viên có điểm riêng cho từng môn.

```mermaid
classDiagram
    class GradebookController {
        -GradebookService book
        -GradebookView view
        -GradingPolicy policy
        +run()
        -execute(choice)
        -enrollStudent()
    }
    class GradebookView {
        <<interface>>
        +showMenu()
        +prompt(label) Optional
        +showStudentDetails(student, enrollments)
        +showEvaluation(evaluation)
    }
    class ConsoleGradebookView {
        -Scanner input
        -PrintStream output
    }
    class GradebookService {
        -Map students
        -Map courses
        -List enrollments
        +addStudent(id, name)
        +addCourse(code, name, credits)
        +enroll(studentId, courseCode)
        +updateScore(studentId, courseCode, score)
        +weightedAverage(studentId) double
        +evaluate(studentId, policy) Evaluation
        +ranking() List
    }
    class Student {
        -String id
        -String name
    }
    class Course {
        -String code
        -String name
        -int credits
    }
    class Enrollment {
        -Student student
        -Course course
        -OptionalDouble score
    }
    class GradingPolicy {
        <<interface>>
        +classify(average) String
    }
    GradebookController --> GradebookView
    GradebookController --> GradebookService
    GradebookController --> GradingPolicy
    GradebookView <|.. ConsoleGradebookView
    GradebookService "1" *-- "0..*" Enrollment
    GradebookService --> Student
    GradebookService --> Course
    Enrollment "0..*" --> "1" Student
    Enrollment "0..*" --> "1" Course
    GradebookService ..> GradingPolicy
    GradingPolicy <|.. ThreeLevels
    GradingPolicy <|.. PassFromEight
```

Service dùng hai `LinkedHashMap` để tra mã và giữ thứ tự thêm. Danh sách
`ArrayList<Enrollment>` lưu các đăng ký. Các phương thức như `enrollmentsOf()`
và `searchByName()` trả danh sách qua `List.copyOf`.

## Trung bình trọng số và đa hình

Chọn `7`, nhập `S001` để theo dõi ví dụ chuẩn.

```mermaid
sequenceDiagram
    actor User as Người dùng
    participant View as ConsoleGradebookView
    participant Controller as GradebookController
    participant Book as GradebookService
    participant Policy as GradingPolicy thực tế
    Controller->>View: showMenu và prompt
    User->>View: 7
    View-->>Controller: "7"
    Controller->>View: prompt mã sinh viên
    User->>View: S001
    View-->>Controller: "S001"
    Controller->>Book: findStudent và enrollmentsOf
    Book-->>Controller: Student và các đăng ký
    Controller->>View: showStudentDetails
    Controller->>Book: evaluate("S001", policy)
    Book->>Book: weightedAverage("S001")
    Book->>Policy: classify(22/3)
    Policy-->>Book: chuỗi xếp loại
    Book-->>Controller: Evaluation
    Controller->>View: showEvaluation
    View-->>User: trung bình và xếp loại
```

S001 có JAVA 8 điểm với 2 tín chỉ và SQL 6 điểm với 1 tín chỉ.
Tổng có trọng số là `8 × 2 + 6 × 1 = 22`, tổng tín chỉ là `3`.
Service chia được `22/3`, rồi view định dạng thành `7.333333`.

```java
public Evaluation evaluate(String studentId, GradingPolicy policy) {
    double average = weightedAverage(studentId);
    return new Evaluation(average, policy.classify(average));
}
```

Controller giữ biến kiểu interface `GradingPolicy`, ban đầu tham chiếu một
`ThreeLevels`. Chọn 10 rồi 2 sẽ gán `new GradingPolicy.PassFromEight()` cho biến này.
Lần chọn 7 tiếp theo truyền đối tượng mới vào `evaluate()`. JVM chọn phương thức
`classify()` theo kiểu thực tế của đối tượng. Cơ chế này gọi là dynamic dispatch.

| Các dòng nhập khi mới mở chương trình | Đối tượng thực hiện classify | Kết quả |
|---|---|---|
| `7` → `S001` | ThreeLevels | 7.333333, đạt |
| `10` → `2` → `7` → `S001` | PassFromEight | 7.333333, chưa đạt |
| `10` → `1` → `7` → `S001` | ThreeLevels | 7.333333, đạt |

Menu chính sách có lựa chọn 0 để quay lại mà giữ nguyên policy. Lựa chọn sai được
hỏi lại. Đổi policy chỉ thay đối tượng dùng cho lần xếp loại sau, giữ nguyên điểm,
tín chỉ, trung bình và bảng xếp hạng. Đây là cách áp dụng Strategy Pattern.

| Trung bình | Ba mức, mặc định | Đạt từ 8 |
|---|---|---|
| Dưới 5 | chưa đạt | chưa đạt |
| Từ 5 đến dưới 8 | đạt | chưa đạt |
| Từ 8 đến 10 | tốt | đạt |

Interface còn giữ `@FunctionalInterface`. Có thể truyền một lambda
`average -> average >= 7.5 ? "đạt" : "chưa đạt"` khi gọi service trực tiếp trong Java.
Muốn chọn thêm policy trên console, bổ sung lựa chọn trong controller và menu trong view.

## Bất biến, OOP và xử lý lỗi

- **Đóng gói**. Các collection của service là private. Constructor Student, Course và
  Enrollment kiểm tra dữ liệu của chính chúng. Service bảo vệ quy tắc liên quan nhiều
  đối tượng như mã duy nhất, tham chiếu tồn tại và không đăng ký trùng.
- **Bất biến**. Student và Enrollment là record, Course có trường private final.
  Khi cập nhật điểm, service tạo Enrollment hợp lệ trước khi thay phần tử trong danh sách.
  Điểm 11 không thể thay thế điểm cũ. Bản sao danh sách lấy trước lần cập nhật vẫn giữ
  các phần tử cũ. `List.copyOf` sao chép nông, các đối tượng bất biến giúp bảo vệ cả dữ liệu bên trong.
- **Trừu tượng hóa**. Controller làm việc qua GradebookView và các phương thức service.
  Chi tiết đọc console và cấu trúc lưu trữ được đóng gói tại nơi phụ trách.
- **Quan hệ chứa**. Service quản lý các Enrollment. Mỗi Enrollment tham chiếu đến
  Student và Course dùng chung trong danh mục.
- **Kế thừa kiểu và đa hình**. Hai lớp policy implements cùng interface và ghi đè
  classify bằng `@Override`. View console cũng triển khai GradebookView.

Mã và tên phải có nội dung. Mã được strip rồi viết hoa với `Locale.ROOT`.
Tên được giữ dấu, bỏ khoảng trắng hai đầu. Nhiều sinh viên có thể cùng tên.
Tín chỉ phải nguyên dương. Điểm phải hữu hạn trong đoạn `[0, 10]`.

Tìm tên ở mục 8 so sánh chuỗi con sau khi chuyển chữ thường và chuẩn hóa Unicode NFC.
Ví dụ “ÁNH” khớp “Ánh” và “Khánh”, còn “anh” khớp “Anh”. Enter ở mục tìm tên trả
toàn bộ sinh viên theo thứ tự thêm. NFC cũng giúp khớp chữ có dấu tổ hợp.

Trung bình chỉ tính các môn đã đăng ký. Thêm môn vào danh mục chưa làm đổi trung bình.
Không có đăng ký hoặc thiếu điểm ở một môn đã đăng ký thì service ném
`IllegalStateException` khi tính trung bình và xếp loại. Mục 7 vẫn hiện chi tiết
đăng ký trước khi báo lỗi thiếu điểm. Mục 9 dừng nếu bất kỳ sinh viên nào chưa đủ điểm.

Xếp hạng theo trung bình giảm dần, hòa điểm thì theo mã tăng dần. Service cộng tích
điểm và tín chỉ bằng BigDecimal, chia bằng DECIMAL128 rồi chuyển sang double để so sánh.
Sáu chữ số thập phân chỉ dùng để hiển thị. S002 và S007 cùng 49/6, nên S002 đứng trước.

Controller kiểm tra đầu vào để hướng dẫn nhập lại ngay tại biểu mẫu.
Model/service vẫn kiểm tra bất biến khi được gọi trực tiếp, như trong kiểm thử.

## Kiểm thử và demo 5 phút

Sau khi biên dịch, chạy từ thư mục module.

```sh
java -cp target/gradebook-menu project.GradebookChecks
java -cp target/gradebook-menu project.GradebookMvcChecks
java -cp target/gradebook-menu project.GradebookCli < src/main/java/project/demo-input.txt
```

[GradebookChecks](../../../test/java/project/GradebookChecks.java) có 53 kiểm tra nghiệp vụ.
[GradebookMvcChecks](../../../test/java/project/GradebookMvcChecks.java) có 98 kiểm tra menu,
nhập lại, hủy, EOF, policy và định dạng view. Cả hai ném AssertionError khi sai kết quả,
không cần bật `-ea`. [TEST_RESULTS.md](TEST_RESULTS.md) ghi 15 ca menu đã chạy,
có đầu vào và expected/actual. [demo-input.txt](demo-input.txt) tái hiện phiên đó.

| Thời gian | Thao tác |
|---|---|
| 0:00–0:45 | Mở chương trình, chọn 2 và 4 để xem sinh viên, môn mẫu. |
| 0:45–2:00 | Chọn 1 thêm S011, chọn 3 thêm WEB, chọn 5 để đăng ký S011 vào WEB. |
| 2:00–2:45 | Chọn 6 nhập 8.5 rồi chọn 7 để xem S011. |
| 2:45–3:30 | Xem S001 bằng mục 7, chọn 10 rồi 2, xem lại để thấy nhãn đổi và trung bình giữ nguyên. |
| 3:30–4:15 | Chọn 6, nhập S001, JAVA, 11. Sau lỗi nhập /huy rồi xem lại điểm 8. |
| 4:15–5:00 | Chọn 0, chạy cả hai bộ kiểm tra, mở sơ đồ MVC và chỉ ra trách nhiệm từng lớp. |

Một quyết định thiết kế là thu thập toàn bộ biểu mẫu trước khi thay đổi dữ liệu.
Nhờ đó /huy hoặc EOF không tạo sinh viên, môn hay đăng ký dở dang. Kiểm thử EOF
cũng kiểm tra trường hợp đã chọn sinh viên và môn nhưng chưa nhập điểm.

## Mô phỏng tương tác của phiên bản trước

[Mô phỏng Gradebook tương tác](visualization/gradebook-interactive.html) giữ snapshot
mã nguồn tại commit `33e134a`, dùng giao diện gõ lệnh trước MVC và trước menu đánh số.
Mô phỏng vẫn giải thích quan hệ đối tượng và cách đổi policy, nhưng đoạn mã CLI và
các thao tác nhập thuộc phiên bản cũ. Ở bản hiện tại, điều phối nằm trong controller,
nhập/xuất nằm trong view, xem điểm bằng mục 7 và đổi policy bằng mục 10.
Xem [ghi chú mô phỏng](visualization/README.md) để đối chiếu phiên bản.

Tài liệu kiến thức liên quan gồm
[Chương 5 về kế thừa](../week8/Inheritance%20-%20Chapter%205.md)
và [kế thừa, đa hình và interface](../week8/Inheritance_Polymorphism-java.md).
