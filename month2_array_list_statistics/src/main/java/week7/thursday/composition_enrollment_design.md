# Thiết Kế Quan Hệ Hợp Thành (Composition): `Student` — `Enrollment` — `Course`

> Mã nguồn kiểm chứng:
> - Môn học: [Course.java](Course.java)
> - Lượt đăng ký môn học: [Enrollment.java](Enrollment.java)
> - Sinh viên: [Student.java](Student.java)
> - Chương trình kiểm chứng: [StudentEnrollmentDemo.java](StudentEnrollmentDemo.java)

---

## 1. Sơ đồ lớp (UML Class Diagram — Composition *has-a*)

Áp dụng kiến thức Chương 8 (*Real-World Modeling with Custom Classes* — Mục 8.10, 8.13, 8.18) và Chương 5 (*Objects in Java*):

```mermaid
classDiagram
    class Student {
        -id : String
        -name : String
        -enrollments : List~Enrollment~
        +Student(id : String, name : String)
        +enroll(course : Course, score : double) : Enrollment
        +enroll(enrollment : Enrollment) : Enrollment
        +isEnrolledIn(course : Course) : boolean
        +getEnrollments() : List~Enrollment~
        +getTotalCredits() : int
        +getWeightedScoreSum() : double
        +getWeightedAverage() : double
    }

    class Enrollment {
        -course : Course
        -score : double
        +Enrollment(course : Course, score : double)
        +getCourse() : Course
        +getScore() : double
        +setScore(score : double) : void
        +getWeightedScore() : double
    }

    class Course {
        -code : String
        -name : String
        -credits : int
        +Course(name : String, credits : int)
        +Course(code : String, name : String, credits : int)
        +getCode() : String
        +getName() : String
        +getCredits() : int
    }

    Student "1" *-- "0..*" Enrollment : has-a (Composition)
    Enrollment "0..*" --> "1" Course : has-a (Composition)
```

---

## 2. Các bất biến (Invariants) và Quy tắc nghiệp vụ

| Lớp | Bất biến được bảo vệ | Hành vi khi vi phạm |
| :--- | :--- | :--- |
| **`Course`** | `code`, `name` không rỗng/trắng; `credits >= 1` (số tín chỉ dương). | Ném `IllegalArgumentException` ngay trong hàm tạo. |
| **`Enrollment`** | `course != null`; `score` hữu hạn và thuộc `[0.0, 10.0]`. | Ném `IllegalArgumentException`; khi `setScore` sai, giữ nguyên điểm cũ. |
| **`Student`** | Không đăng ký cùng một môn học hai lần (so sánh theo `Course.equals`, chuẩn hóa mã môn không phân biệt hoa thường). | Ném `IllegalArgumentException` và giữ nguyên danh sách `enrollments`. |
| **`Student`** | Danh sách `enrollments` được đóng gói `private`, `getEnrollments()` trả về `List.copyOf(enrollments)`. | Ném `UnsupportedOperationException` nếu mã ngoài cố gọi `.add(...)` trực tiếp. |
| **`Student`** | Chỉ tính trung bình khi đã có ít nhất 1 môn học (`totalCredits > 0`). | Ném `IllegalStateException` nếu chưa đăng ký môn nào (tránh chia cho 0 ra `NaN`). |

---

## 3. Minh họa phép tính điểm trung bình có trọng số

Công thức:

$$\text{weightedAverage} = \frac{\sum (\text{score}_i \times \text{credits}_i)}{\sum \text{credits}_i}$$

Với dữ liệu kiểm chứng:

| Môn học (`Course`) | Điểm (`score`) | Tín chỉ (`credits`) | Điểm có trọng số (`score * credits`) |
| :--- | :---: | :---: | :---: |
| `Java` | `8.0` | `2` | `16.0` |
| `SQL` | `6.0` | `1` | `6.0` |
| **Tổng cộng** | — | **`3`** | **`22.0`** |

$$\text{weightedAverage} = \frac{8 \times 2 + 6 \times 1}{2 + 1} = \frac{22}{3} \approx 7.333333$$
