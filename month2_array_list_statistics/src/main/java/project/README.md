# Gradebook OOP · Tháng 2

Sổ điểm chạy trên console, lưu trong bộ nhớ. Mỗi lần mở chương trình,
[GradebookFixture](GradebookFixture.java) tạo lại 10 sinh viên, 3 môn và 29 lượt đăng ký có điểm.
S001 chỉ học JAVA và SQL. Chín sinh viên còn lại học thêm OOP.

## Chạy với JDK 25

Từ thư mục gốc `JavaRoadmap`, chạy trong cùng một terminal.

```sh
cd month2_array_list_statistics
javac -encoding UTF-8 -d target/gradebook -sourcepath src/main/java \
  src/main/java/project/*.java src/test/java/project/GradebookChecks.java
java -cp target/gradebook project.GradebookCli
```

Trong IntelliJ, chạy `GradebookCli.main()`. Nhập mỗi lệnh trên một dòng.
Thử lần lượt các lệnh sau để thấy cùng điểm trung bình `7.333333` đổi từ **đạt** sang **chưa đạt**.

```text
xem S001
policy tam
xem S001
thoat
```

Sau khi thoát, chạy lại 15 ca CLI và bộ kiểm tra tự động từ thư mục module.

```sh
java -cp target/gradebook project.GradebookCli < src/main/java/project/demo-input.txt
java -cp target/gradebook project.GradebookChecks
```

Đối chiếu với [báo cáo kiểm thử](TEST_RESULTS.md). Các lệnh nhập sai trong
[demo-input.txt](demo-input.txt) dùng để kiểm tra khả năng phục hồi của CLI.
[GradebookChecks](../../../test/java/project/GradebookChecks.java) chạy độc lập, ném
`AssertionError` khi sai kết quả và không cần bật `-ea`.

## Đặc tả lệnh

| Lệnh mẫu | Tác dụng |
|---|---|
| `sv S011 Đặng Hải Yến` | Thêm sinh viên, giữ cả họ tên sau mã. |
| `mon WEB 2 Lập trình web` | Thêm môn WEB với 2 tín chỉ. |
| `cacmon` | Liệt kê mã, tên và số tín chỉ từng môn. |
| `dk S011 WEB` | Đăng ký môn, ban đầu chưa có điểm. |
| `diem S011 WEB 8.5` | Ghi lần đầu hoặc cập nhật điểm, dùng dấu chấm thập phân. |
| `xem S011` | Tìm theo mã, in các môn đã đăng ký, điểm và kết quả nếu đủ điểm. |
| `tim ÁNH` | Tìm chuỗi con trong họ tên. Gõ `tim` để xem toàn bộ theo thứ tự thêm. |
| `hang` | Xếp hạng tất cả sinh viên. |
| `policy ba`, `policy tam` | Chọn cách xếp loại cho các lần `xem` tiếp theo. |
| `help`, `thoat` | Xem cú pháp hoặc kết thúc phiên. |

## Sơ đồ lớp

```mermaid
classDiagram
    class Student {
        +String id
        +String name
    }
    class Course {
        -String code
        -String name
        -int credits
    }
    class Enrollment {
        +Student student
        +Course course
        +OptionalDouble score
    }
    class GradebookService {
        +addStudent(id, name)
        +addCourse(code, name, credits)
        +findStudent(id) Student
        +findCourse(code) Course
        +searchByName(keyword) List
        +enroll(studentId, courseCode)
        +updateScore(studentId, courseCode, score)
        +weightedAverage(studentId) double
        +evaluate(studentId, policy) Evaluation
        +ranking() List
    }
    class GradingPolicy {
        <<interface>>
        +classify(average) String
    }
    Student "1" <-- "0..*" Enrollment
    Enrollment "0..*" --> "1" Course
    GradebookService "1" *-- "0..*" Enrollment
    GradebookService --> Student
    GradebookService --> Course
    GradebookService ..> GradingPolicy
    GradingPolicy <|.. ThreeLevels
    GradingPolicy <|.. PassFromEight
    GradebookCli --> GradebookService
    GradebookCli --> GradingPolicy
```

## Quy tắc nghiệp vụ

- Mã và tên bắt buộc có nội dung. Mã được bỏ khoảng trắng hai đầu và viết hoa bằng
  `Locale.ROOT`. Mỗi mã là duy nhất trong danh mục của mình. CLI nhận mã là một từ.
  Hai sinh viên có thể cùng tên.
- Tìm tên theo cách của [tuần 6](../week6/StudentNameSearchDemo.java), không phân biệt
  hoa thường và giữ dấu. Chuẩn hóa Unicode NFC giúp khớp cả chữ có dấu tổ hợp.
  Ví dụ `ÁNH` khớp cả “Ánh” và “Khánh”, còn `anh` khớp “Anh”.
- Dùng lại [Course của tuần 7](../week7/thursday/Course.java) với tín chỉ nguyên dương.
  Chỉ được đăng ký khi cả hai mã tồn tại. Mỗi cặp mã sinh viên và mã môn có tối đa một đăng ký.
- Điểm phải hữu hạn và nằm trong đoạn `[0, 10]`. Điểm 0 được tính bình thường.
  Chưa đăng ký thì không ghi được điểm. Dữ liệu sai gây `IllegalArgumentException`,
  giữ nguyên bản ghi cũ và CLI tiếp tục nhận lệnh.
- Trung bình bằng tổng tích điểm và tín chỉ chia tổng tín chỉ **các môn đã đăng ký**.
  Với S001, `(8 × 2 + 6 × 1) / (2 + 1) = 22/3`. Thêm môn vào danh mục chưa làm thay đổi kết quả.
  Sinh viên chưa đăng ký môn nào hoặc còn thiếu điểm sẽ nhận `IllegalStateException`
  khi tính trung bình hay xếp loại. Khi đó `hang` cũng dừng và báo sinh viên cần bổ sung.
- Xếp theo trung bình giảm dần, hòa điểm thì theo mã tăng dần theo thứ tự từ điển.
  Service cộng điểm bằng `BigDecimal`, chia với `DECIMAL128` rồi so sánh kết quả `double`.
  Sáu chữ số thập phân chỉ dùng khi in.

| Trung bình | `policy ba` mặc định | `policy tam` |
|---|---|---|
| Dưới 5 | chưa đạt | chưa đạt |
| Từ 5 đến dưới 8 | đạt | chưa đạt |
| Từ 8 đến 10 | tốt | đạt |

## Quyết định thiết kế và lỗi đã sửa

[GradebookService](GradebookService.java) quản lý toàn bộ thay đổi. Nếu chỉ sao chép
danh sách, người gọi vẫn có thể sửa điểm qua một phần tử có setter. Vì vậy
[Enrollment](Enrollment.java) là một record bất biến. Khi cập nhật, service tạo bản ghi
mới hợp lệ rồi mới thay phần tử cũ. Nhập 11 không thể ghi đè điểm 8. Danh sách trả về
qua `List.copyOf` vẫn giữ nguyên cả sau lần cập nhật hợp lệ tiếp theo.

Theo bài [đa hình tuần 8](../week8/Inheritance_Polymorphism-java.md), `evaluate` tính
trung bình một lần rồi gọi [GradingPolicy](GradingPolicy.java) qua interface.
Hai lớp triển khai chỉ nhận một con số nên không thể sửa dữ liệu sinh viên.

Khi chạy thử, `hang S001` in cả bảng vì CLI bỏ qua đối số thừa. CLI hiện kiểm tra
đối số của `hang`, `cacmon` và `help` trước khi thực hiện. Ca 4 kiểm tra cả thông báo
lỗi lẫn khả năng chạy tiếp lệnh đúng.

## Demo 5 phút

| Thời gian | Thao tác |
|---|---|
| 0:00–0:45 | Mở sơ đồ, chạy `cacmon` và `tim`. Giải thích một đăng ký nối một sinh viên với một môn. |
| 0:45–1:30 | Chạy `xem S001`, tính tay `22/3`, sau đó thử `tim ÁNH` và `tim anh`. |
| 1:30–2:15 | Chạy `hang`. S007 được thêm trước S002 nhưng đứng sau vì cùng trung bình. |
| 2:15–3:00 | Chạy `policy tam`, `xem S001`, rồi `policy ba` và `xem S001` để so sánh. |
| 3:00–4:00 | Nhập `diem S001 JAVA 11`, xem lại điểm 8. Chạy `dk S001 OOP` rồi `hang` để thấy lỗi thiếu điểm. |
| 4:00–5:00 | Nhập `diem S001 OOP 10`, chạy lại `hang`, gõ `thoat` rồi chạy `GradebookChecks`. |
