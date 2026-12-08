# Phân Tích `static` Counter, `final id` và Biến Thực Thể `name`

> Mã nguồn kiểm chứng:
> - Lớp mô hình: [Student.java](Student.java)
> - Chương trình chạy kiểm chứng: [StaticCounterStudentDemo.java](StaticCounterStudentDemo.java)

---

## 1. Phân bố bộ nhớ: Biến lớp `static` vs. Biến thực thể (`final id`, `name`)

Theo Chương 5 (*Objects in Java*) và Chương 8 (*Custom Classes* — Mục 8.16 & 8.18):
* **`private static int counter`**: thuộc về **chính lớp `Student`** (chỉ có **một bản sao duy nhất** dùng chung cho mọi lần gọi `new Student(...)`).
* **`private final String id`**: thuộc về **từng đối tượng** trên Heap, được gán **đúng một lần** trong hàm tạo (`"S001"`, `"S002"`) và không thể thay đổi sau khi tạo (trình biên dịch cấm gán lại `this.id = ...`, đồng thời lớp không cung cấp `setId`).
* **`private String name`** (và `score`): thuộc về **vùng trạng thái riêng của từng đối tượng** trên Heap.

```mermaid
flowchart LR
    subgraph ClassArea ["Vùng dữ liệu lớp Student (dùng chung)"]
        StaticCounter["static counter = 2"]
    end

    subgraph Stack ["Stack (Hàm main)"]
        refS1["s1 : Student"]
        refS2["s2 : Student"]
    end

    subgraph Heap ["Heap (Hai vùng trạng thái riêng biệt)"]
        subgraph Obj1 ["Đối tượng #1 (:Student)"]
            id1["final id = 'S001'"]
            name1["name = 'An Trần' (đã đổi)"]
            score1["score = 8.0"]
        end

        subgraph Obj2 ["Đối tượng #2 (:Student)"]
            id2["final id = 'S002'"]
            name2["name = 'Bình' (giữ nguyên)"]
            score2["score = 6.0"]
        end
    end

    refS1 --> Obj1
    refS2 --> Obj2
    StaticCounter -.->|"cấp phát lần 1 -> S001"| id1
    StaticCounter -.->|"cấp phát lần 2 -> S002"| id2
```

---

## 2. Vì sao đổi tên `S001` không ảnh hưởng tới `S002`?

1. **Hai vùng nhớ đối tượng tách biệt (`s1 != s2`):** Hai lệnh `new Student("An", 8.0)` và `new Student("Bình", 6.0)` cấp phát hai đối tượng độc lập trên Heap. Mỗi đối tượng giữ một ô biến `name` riêng.
2. **Tham chiếu `this` chỉ trỏ vào đối tượng nhận lời gọi:** Khi chạy `s1.setName("An Trần")`, tham chiếu `this` bên trong `setName` trỏ duy nhất tới đối tượng #1 (`S001`), nên `this.name = validName;` chỉ ghi đè thuộc tính `name` của `s1`.
3. **`name` không phải biến `static`:** Nếu khai báo nhầm `static String name`, hai sinh viên sẽ dùng chung một ô tên và đổi `s1` sẽ làm đổi luôn `s2`. Vì `name` là biến thực thể thông thường, `s2.getName()` vẫn giữ nguyên `"Bình"`.
4. **`id` bất biến nhờ `final`:** Sau khi `s1` nhận `"S001"` và `s2` nhận `"S002"`, cả khi đổi tên `s1` thì `s1.getId()` vẫn là `"S001"` và không có cách nào sửa `id` của đối tượng đã tạo.

| Đối tượng | Trường | Ban đầu | Sau `s1.setName("An Trần")` | Ghi chú |
| :---: | :---: | :---: | :---: | :--- |
| `s1` | `id` (`final`) | `"S001"` | `"S001"` | Không thể thay đổi sau khi tạo |
| `s1` | `name` | `"An"` | **`"An Trần"`** | Cập nhật trên vùng nhớ của `s1` |
| `s2` | `id` (`final`) | `"S002"` | `"S002"` | Không thể thay đổi sau khi tạo |
| `s2` | `name` | `"Bình"` | **`"Bình"`** | **Không bị ảnh hưởng** |
| `Student` (class) | `static counter` | `2` | `2` | Dùng chung cấp lớp; đổi tên không tăng counter |

---

## 3. Giới hạn của `static counter` khi khởi động lại ứng dụng

1. **Mất trạng thái và reset về `0` khi khởi động lại (Non-persistent):**
   * Biến `static counter` chỉ lưu trong bộ nhớ RAM của tiến trình JVM đang chạy.
   * Khi ứng dụng tắt và khởi động lại, JVM nạp lại lớp `Student` từ đầu nên `counter` quay về `0`.
   * Hai sinh viên tạo mới ở phiên chạy sau sẽ tiếp tục nhận mã **`S001`**, **`S002`**. Nếu phiên trước đã lưu dữ liệu xuống tệp hoặc cơ sở dữ liệu, các mã mới này sẽ **trùng khóa chính (ID collision)** với bản ghi cũ.
2. **Các giới hạn thực tế liên quan trong hệ thống lớn:**
   * **Nhiều tiến trình / nhiều máy chủ (Multi-instance):** Mỗi JVM có một biến `static counter` riêng, nên 2 máy chủ chạy song song sẽ cùng sinh `S001`, `S002`.
   * **Đa luồng (Concurrency):** Phép tăng `counter++` không nguyên tử (non-atomic); nếu nhiều luồng cùng tạo `Student` đồng thời mà không đồng bộ (`AtomicInteger` / `synchronized`), hai đối tượng có thể nhận trùng mã.
   * **Giới hạn định dạng khi vượt `999`:** `String.format("S%03d", counter)` vẫn chạy được khi `counter >= 1000` (cho `"S1000"` — 4 chữ số), làm độ dài chuỗi mã không còn cố định 4 ký tự nếu hệ thống yêu cầu định dạng chặt.
3. **Hướng khắc phục trong ứng dụng thực tế:**
   * Dùng **Database Sequence / `AUTO_INCREMENT`** (CSDL quản lý thứ tự bền vững qua các lần restart).
   * Hoặc dùng định danh toàn cục như **UUID / ULID / Snowflake ID** khi chạy phân tán nhiều máy chủ.
   * Với ứng dụng đơn giản lưu file, cần đọc giá trị `maxId` đã lưu từ file khi khởi động để khôi phục bộ đếm.
