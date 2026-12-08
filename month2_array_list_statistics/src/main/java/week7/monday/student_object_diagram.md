# Object Diagram — Hai Instance `Student` Với Hai Vùng Trạng Thái Riêng

> Mã nguồn kiểm chứng:
> - Lớp mô hình: [Student.java](Student.java)
> - Lớp điều khiển (Driver Class): [StudentDemo.java](StudentDemo.java)

---

## 1. Mục tiêu bài thực hành
* Xây dựng lớp `Student` gồm 3 biến thực thể đóng gói (`private`): `id`, `name`, `score`.
* Tạo hai thực thể độc lập bằng toán tử `new`:
  * `s1`: `id = "S1"`, `name = "An"`, `score = 8.0`
  * `s2`: `id = "S2"`, `name = "Bình"`, `score = 6.0`
* Hiển thị từng đối tượng, sau đó đổi tên của `s1` (`s1.setName("An Nguyễn")`) và chứng minh trạng thái của `s2` **không bị ảnh hưởng** (`name` vẫn giữ nguyên `"Bình"`).

---

## 2. Object Diagram — Trạng thái ban đầu (Sau khi gọi `new` hai lần)

Mỗi lệnh `new Student(...)` cấp phát **một vùng nhớ đối tượng riêng biệt** trên **Heap** chứa bản sao riêng của các biến thực thể (`id`, `name`, `score`). Hai biến tham chiếu `s1` và `s2` trên **Stack** trỏ tới hai vùng trạng thái hoàn toàn độc lập (`s1 != s2`).

```mermaid
flowchart LR
    subgraph Stack ["Stack (Khung hàm main)"]
        refS1["s1 : Student"]
        refS2["s2 : Student"]
    end

    subgraph Heap ["Heap (Hai vùng trạng thái riêng biệt)"]
        subgraph Obj1 ["Vùng trạng thái #1 — :Student (S1)"]
            id1["id = 'S1'"]
            name1["name = 'An'"]
            score1["score = 8.0"]
        end

        subgraph Obj2 ["Vùng trạng thái #2 — :Student (S2)"]
            id2["id = 'S2'"]
            name2["name = 'Bình'"]
            score2["score = 6.0"]
        end
    end

    refS1 -->|"tham chiếu tới"| Obj1
    refS2 -->|"tham chiếu tới"| Obj2
```

---

## 3. Object Diagram — Sau khi gọi `s1.setName("An Nguyễn")`

Khi gọi `s1.setName("An Nguyễn")`, từ khóa `this` bên trong `setName` trỏ duy nhất tới **Vùng trạng thái #1**. Trường `name` của vùng #1 được cập nhật sang `"An Nguyễn"`, trong khi **Vùng trạng thái #2** (`s2`) hoàn toàn không bị đụng chạm.

```mermaid
flowchart LR
    subgraph Stack ["Stack (Khung hàm main)"]
        refS1["s1 : Student"]
        refS2["s2 : Student"]
    end

    subgraph Heap ["Heap (Hai vùng trạng thái riêng biệt)"]
        subgraph Obj1 ["Vùng trạng thái #1 — :Student (S1) (ĐÃ CẬP NHẬT)"]
            id1["id = 'S1'"]
            name1["name = 'An Nguyễn' (mới)"]
            score1["score = 8.0"]
        end

        subgraph Obj2 ["Vùng trạng thái #2 — :Student (S2) (GIỮ NGUYÊN)"]
            id2["id = 'S2'"]
            name2["name = 'Bình' (không đổi)"]
            score2["score = 6.0"]
        end
    end

    refS1 -->|"tham chiếu tới"| Obj1
    refS2 -->|"tham chiếu tới"| Obj2
```

---

## 4. Sơ đồ UML Object Diagram (Dạng văn bản)

```text
TRƯỚC KHI ĐỔI TÊN s1:
+-----------------------------------+      +-----------------------------------+
|            s1 : Student           |      |            s2 : Student           |
+-----------------------------------+      +-----------------------------------+
| id    = "S1"                      |      | id    = "S2"                      |
| name  = "An"                      |      | name  = "Bình"                    |
| score = 8.0                       |      | score = 6.0                       |
+-----------------------------------+      +-----------------------------------+

SAU KHI GỌI s1.setName("An Nguyễn"):
+-----------------------------------+      +-----------------------------------+
|            s1 : Student           |      |            s2 : Student           |
+-----------------------------------+      +-----------------------------------+
| id    = "S1"                      |      | id    = "S2"                      |
| name  = "An Nguyễn"  (đã đổi)     |      | name  = "Bình"       (giữ nguyên) |
| score = 8.0                       |      | score = 6.0                       |
+-----------------------------------+      +-----------------------------------+
```

---

## 5. Bảng đối chiếu trạng thái trước và sau thao tác

| Biến tham chiếu | Trường | Trước `s1.setName(...)` | Sau `s1.setName("An Nguyễn")` | Ghi chú |
| :---: | :---: | :---: | :---: | :--- |
| `s1` | `id` | `"S1"` | `"S1"` | Bất biến (`final`) |
| `s1` | `name` | `"An"` | **`"An Nguyễn"`** | Thay đổi trên vùng trạng thái #1 |
| `s1` | `score` | `8.0` | `8.0` | Không thay đổi |
| `s2` | `id` | `"S2"` | `"S2"` | Bất biến (`final`) |
| `s2` | `name` | `"Bình"` | **`"Bình"`** | **Giữ nguyên** vì nằm ở vùng trạng thái #2 |
| `s2` | `score` | `6.0` | `6.0` | Không thay đổi |

---

## 6. Giải thích ngắn theo giáo trình
1. **Biến thực thể (Instance Variables — Chương 8, Mục 8.2.1):** `id`, `name`, `score` là biến thực thể (không có từ khóa `static`), nên mỗi đối tượng sinh ra bởi `new Student(...)` đều sở hữu một bộ dữ liệu riêng biệt trên bộ nhớ Heap.
2. **Tham chiếu `this` (Chương 5 & Chương 8, Mục 8.9):** Trong lời gọi `s1.setName("An Nguyễn")`, `this` đại diện cho đúng đối tượng mà `s1` đang trỏ tới, do đó `this.name = name.strip();` chỉ ghi lên vùng trạng thái của `s1`.
3. **Độc lập với trường hợp cùng tham chiếu (Aliasing):** Chỉ khi viết `Student s2 = s1;` thì hai biến mới trỏ chung một vùng nhớ. Ở đây ta dùng hai lời gọi `new Student(...)` tách biệt nên `s1 != s2` luôn đúng.
