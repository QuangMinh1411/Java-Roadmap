# Bài Ôn 5: Sơ Đồ Object `Student` – `Enrollment` – `Course` (2 Sinh Viên Chia Sẻ Cùng `Course`)

> **Tài liệu tham chiếu:**
> - [Custom Class.md](../Custom%20Class.md) — Chương 8 (Mục 8.13 Composition *has-a*, Mục 8.18 `final`, Mục 8.20 `record`).
> - [Objects.md](../Objects.md) — Chương 5 (Đối tượng trên Heap, tham chiếu, tầm nhìn).
> - [immutability-defensive-copy.md](../immutability-defensive-copy.md) — Effective Java Items 15–17, Item 50 (Bất biến, chia sẻ đối tượng, bất biến nông vs. sâu).
> - **Mã nguồn đối chiếu:** [Course.java](Course.java), [Enrollment.java](Enrollment.java), [Student.java](Student.java).

---

## 1. Sơ Đồ Object (Object Diagram) — 2 Sinh Viên Cùng Học Môn `Java`

Giả sử trong `main`:
```java
Course cJava = new Course("JAVA", "Java", 3);
Course cSql  = new Course("SQL", "SQL", 2);

Student s1 = new Student("S1", "An");
Student s2 = new Student("S2", "Bình");

Enrollment e1 = s1.enroll(cJava, 8.5); // s1 đăng ký cJava
Enrollment e2 = s2.enroll(cJava, 7.0); // s2 đăng ký CÙNG đối tượng cJava
Enrollment e3 = s2.enroll(cSql, 9.0);  // s2 đăng ký thêm cSql
```

### 1.1. Sơ đồ bộ nhớ Stack & Heap (Mermaid)

```mermaid
flowchart LR
    subgraph Stack ["Stack (Khung hàm main)"]
        refS1["s1 : Student"]
        refS2["s2 : Student"]
        refJava["cJava : Course"]
        refSql["cSql : Course"]
    end

    subgraph Heap ["Heap (Đồ thị đối tượng thực tế)"]
        subgraph ObjS1 ["s1 : Student (Vùng #1)"]
            s1Id["id = 'S1' (final)"]
            s1Name["name = 'An'"]
            s1List["enrollments : ArrayList #1"]
        end

        subgraph ObjS2 ["s2 : Student (Vùng #2)"]
            s2Id["id = 'S2' (final)"]
            s2Name["name = 'Bình'"]
            s2List["enrollments : ArrayList #2"]
        end

        subgraph ObjE1 ["e1 : Enrollment (riêng của s1)"]
            e1Course["course : Course (final)"]
            e1Score["score = 8.5"]
        end

        subgraph ObjE2 ["e2 : Enrollment (riêng của s2)"]
            e2Course["course : Course (final)"]
            e2Score["score = 7.0"]
        end

        subgraph ObjE3 ["e3 : Enrollment (riêng của s2)"]
            e3Course["course : Course (final)"]
            e3Score["score = 9.0"]
        end

        subgraph ObjJava ["cJava : Course (DÙNG CHUNG — 1 instance duy nhất)"]
            javaCode["code = 'JAVA' (final)"]
            javaName["name = 'Java' (final)"]
            javaCredits["credits = 3 (final)"]
        end

        subgraph ObjSql ["cSql : Course"]
            sqlCode["code = 'SQL' (final)"]
            sqlName["name = 'SQL' (final)"]
            sqlCredits["credits = 2 (final)"]
        end
    end

    refS1 --> ObjS1
    refS2 --> ObjS2
    refJava --> ObjJava
    refSql --> ObjSql

    s1List -->|"[0]"| ObjE1
    s2List -->|"[0]"| ObjE2
    s2List -->|"[1]"| ObjE3

    e1Course -->|"cùng tham chiếu (==)"| ObjJava
    e2Course -->|"cùng tham chiếu (==)"| ObjJava
    e3Course --> ObjSql
```

### 1.2. Sơ đồ UML Object Diagram (Dạng văn bản)

```text
+-----------------------+       +-------------------------+
|     s1 : Student      |       |     e1 : Enrollment     |
+-----------------------+       +-------------------------+
| id   = "S1"           |------>| score = 8.5             |
| name = "An"           |  [0]  | course -----------------+----+
+-----------------------+       +-------------------------+    |
                                                               v
                                                    +-------------------------+
                                                    |     cJava : Course      |
                                                    |   (CHIA SẺ DÙNG CHUNG)  |
                                                    +-------------------------+
                                                    | code    = "JAVA"        |
                                                    | name    = "Java"        |
                                                    | credits = 3             |
                                                    +-------------------------+
                                                               ^
+-----------------------+       +-------------------------+    |
|     s2 : Student      |       |     e2 : Enrollment     |    |
+-----------------------+       +-------------------------+    |
| id   = "S2"           |------>| score = 7.0             |    |
| name = "Bình"         |  [0]  | course -----------------+----+
|                       |       +-------------------------+
|                       |
|                       |       +-------------------------+       +--------------------+
|                       |------>|     e3 : Enrollment     |       |   cSql : Course    |
+-----------------------+  [1]  +-------------------------+       +--------------------+
                           [1]  | score = 9.0             |       | code    = "SQL"    |
                                | course -----------------+------>| name    = "SQL"    |
                                +-------------------------+       | credits = 2        |
                                                                  +--------------------+
```

> **Quan hệ tham chiếu trọng tâm trên Heap:**
> - `s1 != s2` (2 đối tượng `Student` độc lập).
> - `e1 != e2` (2 đối tượng `Enrollment` độc lập vì điểm của An là `8.5` và điểm của Bình là `7.0` thuộc trạng thái riêng từng sinh viên).
> - **`e1.getCourse() == e2.getCourse()` là `true`**: cả hai cùng trỏ tới **đúng một đối tượng `cJava : Course`** trên Heap.

---

## 2. Giải Thích Việc Chia Sẻ Đối Tượng `Course`

### 2.1. Tại sao chia sẻ `Course` nhưng tách riêng `Enrollment`?
1. **Phân tách trạng thái dùng chung và trạng thái riêng (Composition *has-a* — Chương 8, Mục 8.13):**
   - `Course` biểu diễn **thông tin danh mục của môn học** (`code`, `name`, `credits`) — giống nhau với mọi sinh viên học môn đó.
   - `Enrollment` biểu diễn **mối liên kết riêng giữa 1 sinh viên và 1 môn học** (mang theo `score` riêng). Vì vậy `s1` và `s2` bắt buộc phải có hai đối tượng `e1`, `e2` riêng biệt để việc gọi `e1.setScore(9.5)` không làm thay đổi điểm của `s2`.
2. **Lợi ích khi nhiều `Enrollment` cùng tham chiếu tới 1 instance `Course`:**
   - **Tiết kiệm bộ nhớ Heap:** Nếu 500 sinh viên cùng học môn `JAVA`, hệ thống chỉ cấp phát **1 đối tượng `Course`** thay vì nhân bản 500 bản sao giống hệt nhau.
   - **Đảm bảo tính nhất quán dữ liệu (Single Source of Truth):** Mọi sinh viên học cùng môn luôn nhìn thấy cùng `code`, `name`, `credits`.

### 2.2. Điều kiện bắt buộc để chia sẻ `Course` an toàn (Item 17 & Item 50)
Theo *Effective Java* ([immutability-defensive-copy.md](../immutability-defensive-copy.md) — **Item 17: Minimize mutability**):
> **Đối tượng bất biến có thể được chia sẻ tự do mà không cần sao chép phòng vệ (*defensive copy*).**

Ngược lại, nếu `Course` là đối tượng **khả biến (mutable)** (ví dụ có `setCredits(int)` hoặc `setCode(String)`), việc chia sẻ tham chiếu (`aliasing`) sẽ gây ra **3 rủi ro nghiêm trọng**:
1. **Hiệu ứng phụ ngoài ý muốn (Aliasing Bug):** Gọi `cJava.setCredits(4)` từ một nơi khác sẽ âm thầm làm thay đổi `getTotalCredits()` và `getWeightedAverage()` của **cả `s1` lẫn `s2`** dù không hề gọi phương thức nào trên `s1` hay `s2`.
2. **Phá vỡ `equals()` / `hashCode()`:** Nếu `code` bị sửa sau khi `Course` đã dùng làm khóa trong `HashMap`/`HashSet` hoặc dùng để kiểm tra trùng môn trong `Student.isEnrolledIn(course)`, tính nhất quán tìm kiếm sẽ bị phá vỡ.
3. **Bẫy bất biến nông (Shallow Immutability):** Dù `Student.getEnrollments()` đã trả về `List.copyOf(enrollments)` (bất biến về cấu trúc danh sách), nhưng nếu phần tử bên trong (`Course` hoặc `Enrollment`) vẫn có setter thì mã bên ngoài vẫn có thể đột biến trạng thái bên trong qua `s1.getEnrollments().get(0)...`. Do đó, **biến `Course` thành bất biến hoàn toàn** là tuyến phòng thủ quyết định giúp việc chia sẻ vừa gọn bộ nhớ vừa an toàn tuyệt đối.

---

## 3. Phân Tích: Trường Nào Nên Bất Biến, Trường Nào Có Thể Khả Biến?

| Lớp | Trường | Nên bất biến (`private final`)? | Lý do thiết kế (gắn với Chương 8 & Effective Java Items 15–17, 50) |
| :--- | :--- | :---: | :--- |
| **`Course`** | `code` | **Bắt buộc bất biến** | Khóa định danh tự nhiên dùng trong `equals`/`hashCode` và kiểm tra trùng môn; thay đổi sẽ phá vỡ nhận diện môn học. |
| **`Course`** | `credits` | **Bắt buộc bất biến** | Trọng số trực tiếp tính tổng tín chỉ và điểm trung bình có trọng số của mọi sinh viên đang chia sẻ `Course`. |
| **`Course`** | `name` / `title` | **Nên bất biến** | Giúp `Course` đạt **bất biến hoàn toàn (deeply immutable)**, chia sẻ tự do giữa mọi `Enrollment` mà không cần defensive copy. Nên khai báo thêm `final class Course` (hoặc dùng Java `record`) để chặn lớp con giả mạo trạng thái (Item 17 — Quy tắc 2). |
| **`Enrollment`** | `course` | **Bắt buộc bất biến** | Một lượt đăng ký gắn cố định với đúng một môn học (đồng thời làm khóa `equals`/`hashCode`). Đổi môn đồng nghĩa hủy lượt cũ và tạo `Enrollment` mới. |
| **`Enrollment`** | `student`, `enrolledDate` *(nếu có)* | **Bắt buộc bất biến** | Là thông tin lịch sử/định danh của lượt đăng ký (ai đăng ký, ngày nào) — không thay đổi sau khi tạo. |
| **`Enrollment`** | `score` | **Tùy nghiệp vụ** *(khả biến có kiểm soát hoặc bất biến)* | Có thể khả biến qua `setScore(double)` có validation `[0.0, 10.0]` khi cần nhập/phúc khảo điểm. Nếu muốn `Student.getEnrollments()` đạt **bất biến sâu** (tránh lộ mutator), nên để `score` bất biến (`record`) và tạo bản ghi mới khi cập nhật điểm (Item 17 — *functional approach*), hoặc trả ra DTO/snapshot bất biến. |
| **`Student`** | `id` | **Bắt buộc bất biến** | Mã sinh viên là định danh cố định suốt vòng đời thực thể (`equals`/`hashCode`). |
| **`Student`** | `enrollments` | **Tham chiếu `final` + đóng gói kín** | Không cho gán lại tham chiếu danh sách; chỉ cho thêm môn qua `enroll(...)` để cưỡng chế bất biến "không trùng môn"; khi trả ra ngoài qua `getEnrollments()` phải dùng `List.copyOf(enrollments)` (Item 50). |
| **`Student`** | `name` | **Có thể khả biến có kiểm soát** | Tên sinh viên có thể cần chỉnh sửa hợp lệ (sửa chính tả, đổi tên), miễn đi qua `setName(String)` có kiểm tra không `null`/trắng. |

---

## 4. Khuyến Nghị Tinh Gọn Theo Java Hiện Đại (Chương 8 — Mục 8.20)

Với lớp dùng chung như `Course`, dùng **`record`** (hoặc `public final class`) cùng *compact constructor* là lựa chọn tối ưu vì trình biên dịch tự động đảm bảo cả 5 quy tắc bất biến của Item 17 (mọi thành phần đều là `String`/`int` bất biến nên đạt **bất biến sâu**):

```java
public record Course(String code, String name, int credits) {
    public Course {
        if (code == null || code.isBlank() || name == null || name.isBlank()) {
            throw new IllegalArgumentException("code và name không được rỗng/trắng.");
        }
        if (credits < 1) {
            throw new IllegalArgumentException("credits phải >= 1.");
        }
        code = code.strip().toUpperCase(java.util.Locale.ROOT);
        name = name.strip();
    }
}
```
*(Ghi chú đối chiếu trong repo: [week7/thursday/Course.java](Course.java) đã giữ `code`, `name`, `credits` đều `private final`, chỉ cần thêm từ khóa `final` cho lớp — hoặc đổi sang `record` — để chặn kế thừa theo Quy tắc 2 của Item 17; còn [week7/gradebook/Course.java](../gradebook/Course.java) có `setTitle(...)` nên là ví dụ điển hình của trường hợp chia sẻ có thể bị đột biến tên môn nếu gọi `setTitle` trên thực thể dùng chung.)*
