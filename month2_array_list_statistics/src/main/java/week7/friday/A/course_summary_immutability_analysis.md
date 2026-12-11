# Phân Tích Bất Biến & Bản Sao Phòng Vệ: `CourseSummary` với `List.copyOf`

> Mã nguồn kiểm chứng:
> - Record bất biến chính: [CourseSummary.java](CourseSummary.java)
> - Lớp học viên khả biến đối chứng: [MutableStudent.java](MutableStudent.java)
> - Chương trình kiểm chứng: [CourseSummaryDemo.java](CourseSummaryDemo.java)
>
> Tham chiếu lý thuyết:
> - Chương 8 — `record` & *compact constructor*: [Custom Class.md](../../Custom%20Class.md) (Mục 8.20)
> - Effective Java — Items 15–17, Item 50 & *Shallow vs. Deep Immutability*: [immutability-defensive-copy.md](../../immutability-defensive-copy.md)

---

## 1. Tại sao `CourseSummary` an toàn với `List<String>`?

Trong `CourseSummary`:

```java
public record CourseSummary(String courseName, List<String> studentNames) {
    public CourseSummary {
        // ... validate courseName, studentNames != null ...
        List<String> defensiveCopy = List.copyOf(studentNames);
        // kiểm tra phần tử trên defensiveCopy (copy trước, check sau -> chống TOCTOU)
        studentNames = defensiveCopy;
    }
}
```

1. **Sửa list gốc sau khi tạo không làm đổi `CourseSummary`**:
   - `List.copyOf(studentNames)` tạo một **bản sao độc lập mới** (không phải lớp bọc *view* như `Collections.unmodifiableList(list)`).
   - Khi bên gọi thay đổi `originalNames` (`add`, `set`, `remove`, `clear`), thay đổi đó chỉ tác động lên `ArrayList` gốc của bên gọi; mảng nội bộ của `CourseSummary` hoàn toàn tách biệt.
2. **Thử sửa list từ accessor `studentNames()` bị từ chối**:
   - Bản sao do `List.copyOf` tạo ra là một *unmodifiable list*. Mọi thao tác làm biến đổi cấu trúc (`add`, `set`, `remove`, `clear`) trên kết quả trả về từ `summary.studentNames()` đều ném `UnsupportedOperationException`.
3. **Chống lỗi TOCTOU (Effective Java Item 50)**:
   - `CourseSummary` gọi `List.copyOf(studentNames)` **trước** khi duyệt kiểm tra tên học viên bị rỗng (`isBlank()`), đảm bảo một luồng khác không thể chèn chuỗi rỗng vào giữa lúc kiểm tra và lúc sao chép.
4. **Đạt bất biến sâu (Deep Immutability) vì phần tử là `String`**:
   - Bản thân `String` là lớp bất biến (`final`, không có mutator), nên không tồn tại cách nào để thay đổi nội dung một chuỗi đã nằm trong danh sách.

---

## 2. Vì sao phần tử `mutable` vẫn cần xử lý thêm? (Bất biến nông vs. Bất biến sâu)

`List.copyOf(...)` chỉ thực hiện **sao chép nông (shallow copy)**: nó tạo ra một danh sách mới không thể thêm/xóa/thay thế phần tử, **nhưng vẫn sao chép nguyên các tham chiếu trỏ tới cùng những đối tượng phần tử trên Heap**.

Nếu thay `List<String>` bằng `List<MutableStudent>` (hoặc `List<Date>`, `List<StringBuilder>`), trạng thái bên trong đối tượng vẫn bị xuyên thủng theo **2 con đường**:

```mermaid
flowchart LR
    subgraph ClientSide ["Mã gọi (Client)"]
        RawList["rawList (ArrayList)"]
        OrigRef["alice (tham chiếu gốc)"]
    end

    subgraph SummarySide ["ShallowMutableCourseSummary (chỉ dùng List.copyOf)"]
        CopyList["Unmodifiable List (bản sao cấu trúc)"]
    end

    subgraph Heap ["Đối tượng khả biến trên Heap"]
        AliceObj["MutableStudent S01: Alice"]
    end

    RawList -->|phần tử 0| AliceObj
    OrigRef -->|trỏ trực tiếp| AliceObj
    CopyList -->|dùng chung tham chiếu| AliceObj
    OrigRef -. "Lỗ hổng 1: alice.setName(...)" .-> AliceObj
    CopyList -. "Lỗ hổng 2: summary.students().get(0).setName(...)" .-> AliceObj
```

| Tình huống kiểm chứng | `CourseSummary` (`List<String>` + `List.copyOf`) | `ShallowMutableCourseSummary` (`List<MutableStudent>` + `List.copyOf`) | `DeepMutableCourseSummary` (`List<MutableStudent>` + Deep Copy 2 đầu) |
| :--- | :---: | :---: | :---: |
| Sửa cấu trúc list gốc (`rawList.add/clear`) | An toàn (không đổi) | An toàn (không đổi) | An toàn (không đổi) |
| Sửa cấu trúc từ accessor (`list.add/set/remove`) | Bị từ chối (`UnsupportedOperationException`) | Bị từ chối (`UnsupportedOperationException`) | Bị từ chối (`UnsupportedOperationException`) |
| Sửa trạng thái phần tử qua tham chiếu gốc (`alice.setName(...)`) | Không thể (`String` bất biến) | **Bị rò rỉ (trạng thái bị đổi!)** | An toàn (đã copy ở constructor) |
| Sửa trạng thái phần tử qua accessor (`get(0).setName(...)`) | Không thể (`String` bất biến) | **Bị rò rỉ (trạng thái bị đổi!)** | An toàn (đã copy ở accessor) |
| Mức độ bất biến | **Bất biến sâu** | **Bất biến nông** | **Bất biến sâu** |

---

## 3. Hai cách xử lý chuẩn khi danh sách chứa phần tử `mutable`

1. **Ưu tiên số 1 — Chuyển phần tử sang kiểu bất biến (Item 17)**:
   - Thay `MutableStudent` bằng `record StudentInfo(String id, String name) {}` (hoặc `String`, `Instant`, `LocalDate`, `BigDecimal`).
   - Khi phần tử đã bất biến, chỉ cần một lệnh `List.copyOf(...)` trong constructor là đủ đạt bất biến sâu, không tốn chi phí sao chép mỗi lần gọi accessor.
2. **Khi bắt buộc phải dùng kiểu phần tử khả biến (Item 50)**:
   - **Đầu vào (Constructor)**: sao chép từng phần tử bằng *copy constructor* hoặc *static factory* (tránh `clone()` nếu lớp không `final`) rồi mới bọc vào `List.copyOf(...)`.
   - **Đầu ra (Accessor)**: ghi đè accessor để trả về danh sách bất biến chứa **bản sao mới** của từng phần tử (`students.stream().map(MutableStudent::new).toList()`). Nếu chỉ deep copy ở constructor mà quên ở accessor, bên gọi vẫn sửa được trạng thái nội bộ thông qua `summary.students().get(0).setName(...)`.
