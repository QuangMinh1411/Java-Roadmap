# Kiến Trúc & Luồng Thực Thi `Menu → Service → Domain` (`GradebookService`)

> Mã nguồn triển khai:
> - **Menu Layer:** [GradebookMenuApp.java](GradebookMenuApp.java)
> - **Service Layer:** [GradebookService.java](GradebookService.java)
> - **Domain Layer:** [Student.java](Student.java), [Course.java](Course.java), [Enrollment.java](Enrollment.java)

---

## 1. Kiến trúc phân tầng (`Menu → Service → Domain`)

| Tầng | Lớp đại diện | Trách nhiệm chính | Điều bị cấm |
| :--- | :--- | :--- | :--- |
| **Menu (UI / Driver)** | `GradebookMenuApp` | Đọc lựa chọn/dữ liệu người dùng, gọi phương thức của `GradebookService`, hiển thị kết quả hoặc thông báo lỗi thân thiện. | Không tự gọi `new Student(...)`, `new Course(...)`, `new Enrollment(...)`; không giữ danh sách dữ liệu hay luật kiểm tra trùng mã. |
| **Service (Business)** | `GradebookService` | Điều phối nghiệp vụ (`addStudent`, `addCourse`, `enroll`, `findStudent`), kiểm tra trùng khóa (`S001`), kiểm tra tồn tại trước khi đăng ký, bảo vệ tập hợp nội bộ bằng `List.copyOf(...)`. | Không đọc `Scanner`, không in `System.out.println`. |
| **Domain (Entities)** | `Student`, `Course`, `Enrollment` | Đóng gói trạng thái (`private`, `final`), tự xác thực bất biến của từng thực thể (`id`/`code` không trắng, `score ∈ [0, 10]`, `credits > 0`, `Enrollment` hợp thành từ `Student` + `Course`). | Không biết về Menu hay cách lưu trữ tập hợp ở Service. |

```mermaid
flowchart LR
    User(["Người dùng"])
    Menu["Tầng Menu\nGradebookMenuApp\n(Chỉ gọi Service)"]
    Service["Tầng Service\nGradebookService\naddStudent / addCourse / enroll / findStudent"]

    subgraph Domain ["Tầng Domain (Thực thể & Hợp thành)"]
        Student["Student\n(id, name, score)"]
        Course["Course\n(code, title, credits)"]
        Enrollment["Enrollment\n(student, course, enrolledDate)"]
    end

    User -->|"Nhập lệnh & dữ liệu"| Menu
    Menu -->|"Gọi phương thức nghiệp vụ"| Service
    Service -->|"Khởi tạo & truy vấn"| Student
    Service -->|"Khởi tạo & truy vấn"| Course
    Service -->|"Tạo quan hệ has-a"| Enrollment
    Enrollment -.->|"has-a"| Student
    Enrollment -.->|"has-a"| Course
```

---

## 2. Biểu đồ tuần tự (Sequence Diagram) cho các kịch bản trọng tâm

### 2.1. Thêm `S001` lần 1 (Thành công) và thêm `S001` lần 2 (Bị từ chối)

```mermaid
sequenceDiagram
    actor U as Người dùng
    participant M as GradebookMenuApp (Menu)
    participant S as GradebookService (Service)
    participant D as Student (Domain)

    Note over U,D: Kịch bản A — Thêm S001 lần đầu
    U->>M: Chọn 1, nhập ("S001", "An", 8.5)
    M->>S: addStudent("S001", "An", 8.5)
    S->>D: new Student("S001", "An", 8.5)
    D-->>S: Trả về Student{id='S001', name='An', score=8.5}
    S->>S: Kiểm tra studentsById.containsKey("S001") -> false
    S->>S: Lưu vào studentsById
    S-->>M: Trả về Student (S001)
    M-->>U: In "[OK] Đã thêm: Student{id='S001', name='An', score=8.5}"

    Note over U,D: Kịch bản B — Thêm S001 lần thứ hai
    U->>M: Chọn 1, nhập ("S001", "An Trùng", 9.0)
    M->>S: addStudent("S001", "An Trùng", 9.0)
    S->>D: new Student("S001", "An Trùng", 9.0)
    D-->>S: Dữ liệu hợp lệ, id chuẩn hóa = "S001"
    S->>S: Kiểm tra studentsById.containsKey("S001") -> true
    S--xM: Ném IllegalArgumentException ("mã 'S001' đã tồn tại")
    M-->>U: Bắt ngoại lệ & in "[TỪ CHỐI] ... mã 'S001' đã tồn tại"
```

### 2.2. Đăng ký môn học (`enroll`) và tìm `S999` không tồn tại (`findStudent`)

```mermaid
sequenceDiagram
    actor U as Người dùng
    participant M as GradebookMenuApp (Menu)
    participant S as GradebookService (Service)
    participant E as Enrollment (Domain)

    Note over U,E: Kịch bản C — Đăng ký S001 vào JAVA101
    U->>M: Chọn 3, nhập ("S001", "JAVA101")
    M->>S: enroll("S001", "JAVA101")
    S->>S: findStudent("S001") -> có Student(S001)
    S->>S: findCourse("JAVA101") -> có Course(JAVA101)
    S->>S: Kiểm tra chưa đăng ký trùng
    S->>E: new Enrollment(student, course, LocalDate.now())
    E-->>S: Trả về Enrollment
    S->>S: Lưu vào enrollments
    S-->>M: Trả về Enrollment
    M-->>U: In "[OK] Đăng ký thành công: ..."

    Note over U,E: Kịch bản D — Tìm S999 không tồn tại
    U->>M: Chọn 4, nhập ("S999")
    M->>S: findStudent("S999")
    S->>S: Tra cứu studentsById.get("S999") -> null
    S-->>M: Trả về Optional.empty()
    M-->>U: In "[KHÔNG CÓ] Không tìm thấy sinh viên có mã 'S999'."
```
