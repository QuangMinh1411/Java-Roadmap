# Bài A — List, Set và Map với dữ liệu trùng

[CollectionDuplicatesDemo.java](CollectionDuplicatesDemo.java) đưa cùng dữ liệu `B1, B2, B1` lần lượt vào ba cấu trúc. Dữ liệu là chuỗi mã; với `Map<String, String>`, khóa và giá trị đều là mã.

| Cấu trúc | Kích thước | Nội dung | Chính sách trùng |
| --- | --- | --- | --- |
| `List<String>` / `ArrayList` | 3 | `[B1, B2, B1]` | Giữ cả hai lần xuất hiện của `B1`, giữ thứ tự thêm. |
| `Set<String>` / `HashSet` | 2 | Chứa `B1`, `B2` | `String.equals()` so sánh nội dung, `hashCode()` hỗ trợ tra cứu bằng băm. Thêm `B1` lần hai không đổi tập hợp; `add` trả về `false`. |
| `Map<String, String>` / `HashMap` | 2 | `B1 → B1`, `B2 → B2` | Khóa duy nhất theo mã. `put` với khóa `B1` lần hai thay giá trị cũ, không tăng kích thước. Trong dữ liệu này giá trị mới giống giá trị cũ. |

`Map.size()` đếm số cặp khóa–giá trị. Giá trị của các khóa khác nhau vẫn có thể trùng nhau.

Không dựa vào thứ tự duyệt của `HashSet` hoặc `HashMap` khi so đầu ra. Chương trình tạo bản sao `TreeSet` và `TreeMap` để in theo thứ tự mã; cấu trúc lưu ban đầu vẫn là `HashSet` và `HashMap`. Khi so nội dung bằng mã Java, có thể dùng `set.equals(Set.of("B1", "B2"))` và `byCode.equals(Map.of("B1", "B1", "B2", "B2"))`; hai phép so sánh này không phụ thuộc thứ tự duyệt.

## Chạy từ thư mục gốc

```sh
./mvnw -pl month3_exception_collections_junit compile
java -cp month3_exception_collections_junit/target/classes week10.monday.CollectionDuplicatesDemo
```

Đầu ra:

```text
Loai | Kich thuoc | Du lieu | Chinh sach trung
List | 3 | [B1, B2, B1] | Giu moi lan xuat hien
Set | 2 | [B1, B2] | Bo qua phan tu bang nhau
Map | 2 | {B1=B1, B2=B2} | Cung ma: gia tri sau thay gia tri truoc
```

# Bài B — Loại mã trùng, giữ lần xuất hiện đầu

[FirstOccurrenceDemo.java](FirstOccurrenceDemo.java) dùng `LinkedHashSet<String>` để chuyển `B2, B1, B2, B3` thành `[B2, B1, B3]`.

`LinkedHashSet` không chứa phần tử trùng và giữ thứ tự thêm lần đầu khi duyệt. Với mã kiểu `String`, hai mã có cùng nội dung được coi là bằng nhau.

| Mã được thêm | Kết quả sau khi thêm | Giải thích |
| --- | --- | --- |
| `B2` | `[B2]` | Xuất hiện đầu tiên, thêm vào tập hợp. |
| `B1` | `[B2, B1]` | Mã mới, thêm sau `B2`. |
| `B2` | `[B2, B1]` | Đã tồn tại, `add` trả về `false`; `B2` giữ nguyên vị trí đầu. |
| `B3` | `[B2, B1, B3]` | Mã mới, thêm cuối. |

Thứ tự kết quả là thứ tự xuất hiện đầu tiên trong dữ liệu, không phải thứ tự sắp xếp theo mã. `HashSet` không bảo đảm thứ tự duyệt; `TreeSet` sẽ sắp xếp thành `[B1, B2, B3]`, nên cả hai không đáp ứng yêu cầu giữ thứ tự này. Không sắp xếp lại kết quả Bài B khi hiển thị hoặc kiểm tra.

## Chạy từ thư mục gốc

```sh
./mvnw -pl month3_exception_collections_junit compile
java -cp month3_exception_collections_junit/target/classes week10.monday.FirstOccurrenceDemo
```

Đầu ra:

```text
[B2, B1, B3]
```
