# Bài A và B — Thực hành Map

Mã chạy: [MapExercises.java](MapExercises.java). Dùng lại [Book của thứ Ba](../tuesday/Book.java).

## Đếm từ

`countWords(String)` trả về `Map<String, Integer>`:

1. Dùng `strip()` bỏ khoảng trắng hai đầu và `toLowerCase(Locale.ROOT)` chuẩn hóa chữ thường, độc lập với locale mặc định của máy.
2. Nếu chuỗi sau chuẩn hóa rỗng, trả về map rỗng trước khi gọi `split`, tránh đếm nhầm khóa `""`.
3. Tách bằng `\p{javaWhitespace}+` (một hoặc nhiều khoảng trắng, tab, xuống dòng; cùng định nghĩa khoảng trắng với `strip()`).
4. Dùng `merge(word, 1, Integer::sum)` cộng số lần xuất hiện. Dấu câu được giữ nguyên.

Ví dụ: `" Java java code "` → `{java=2, code=1}`; `""` hoặc `" \t\n "` → `{}`.
`HashMap` không đảm bảo thứ tự khi in các khóa.

## Chỉ mục sách theo mã

`indexBooks(List<Book>)` trả về `Map<String, Book>`, dùng `book.getCode()` làm khóa để tra cứu, ví dụ `index.get("B1")`.

**Mã trùng bị từ chối bằng `IllegalArgumentException`**, kể cả khi lặp lại cùng đối tượng hoặc hai sách cùng mã nhưng khác tên. `putIfAbsent` phát hiện mã đã tồn tại và không ghi đè sách trước đó; hàm ném lỗi, không trả về chỉ mục dở dang. Dùng `put` trực tiếp sẽ âm thầm thay giá trị cũ nên không phù hợp yêu cầu này.

Mã được so sánh chính xác, phân biệt hoa thường. Danh sách rỗng cho map rỗng. Văn bản, danh sách hoặc phần tử sách `null` bị từ chối bằng `NullPointerException`; constructor `Book` đã từ chối mã `null`.

Liên hệ tài liệu: [Chương 12, mục 12.10 — Maps](../Ch12_generic_collections.md) và [Collections and Generics — Map](../collections_and_generics.md).

Chạy kiểm thử từ thư mục gốc dự án:

```shell
mvn -pl month3_exception_collections_junit test
```

Chạy `main` của `week10.wednesday.MapExercises` để xem ví dụ và thông báo `Trùng mã sách: B1`.

## Bài B — Thống kê tổng lượng theo SKU

`totalQuantityBySku(List<SkuQuantity>)` nhận các dòng dữ liệu gồm SKU và số lượng,
trả về `Map<String, Integer>` chứa tổng số lượng của từng SKU.
Ví dụ `A2, B1, A3` được biểu diễn bằng:

```java
List<SkuQuantity> items = List.of(
        new SkuQuantity("A", 2),
        new SkuQuantity("B", 1),
        new SkuQuantity("A", 3));
Map<String, Integer> totals = MapExercises.totalQuantityBySku(items);
// {A=5, B=1}
```

Dòng xử lý chính:

```java
totals.merge(item.sku(), item.quantity(), Integer::sum);
```

- SKU chưa có: lưu số lượng của lần xuất hiện đầu tiên.
- SKU đã có: cộng lượng mới vào tổng cũ. Với A, tổng lần lượt là `2` rồi `2 + 3 = 5`.
- Nếu dùng `put(sku, quantity)` cho mọi dòng, A sẽ chỉ còn `3`, mất lượng `2` ban đầu.

SKU phân biệt hoa thường. Danh sách rỗng trả về map rỗng; danh sách, phần tử hoặc SKU
`null` bị từ chối. `HashMap` không đảm bảo thứ tự khóa khi in kết quả.
