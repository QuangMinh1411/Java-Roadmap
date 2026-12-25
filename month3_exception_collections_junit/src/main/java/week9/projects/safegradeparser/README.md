# SafeGradeParser

Project minh họa [mục 10 của bài Xử lý lỗi](../../error_handling_chapter_6_summary.md#10-mini-project-trình-đọc-và-kiểm-tra-dữ-liệu-điểm-sinh-viên-an-toàn-safegradeparser). Chương trình đọc danh sách điểm từ dòng lệnh, ghi lỗi theo từng bản ghi và in điểm trung bình của các điểm hợp lệ trong khoảng `[0, 10]`.

## Chạy chương trình

Từ thư mục gốc của repository, dùng JDK 21 trở lên để biên dịch và chạy với dữ liệu mẫu.

```sh
./mvnw -pl month3_exception_collections_junit compile
java -cp month3_exception_collections_junit/target/classes week9.projects.safegradeparser.SafeGradeParser
```

Truyền mỗi điểm dưới dạng một đối số để dùng dữ liệu riêng.

```sh
java -cp month3_exception_collections_junit/target/classes week9.projects.safegradeparser.SafeGradeParser 0 10 abc 6.5
```

## Kết quả với dữ liệu mẫu

```text
[OK] Bản ghi 1: 8.50
[LỖI ĐỊNH DẠNG] Bản ghi 2 ('abc'): Không đọc được điểm dưới dạng số.
[LỖI GIÁ TRỊ] Bản ghi 3 (12.0): Điểm lớn hơn 10.
[OK] Bản ghi 4: 7.00
[LỖI GIÁ TRỊ] Bản ghi 5 (-1.5): Điểm nhỏ hơn 0.

--- TỔNG KẾT ---
Đã duyệt: 5 | Hợp lệ: 2 | Có lỗi: 3
Điểm trung bình: 7.75
```

## Cách chương trình xử lý lỗi

- `Double.parseDouble` ném `NumberFormatException` khi chuỗi sai định dạng. `parseAndValidate` ném checked exception `InvalidScoreException` khi số nằm ngoài khoảng hoặc là `NaN` hay vô cực. Ngoại lệ tùy chỉnh lưu giá trị qua `getScore()` và lý do qua `getMessage()`.
- Hai khối `catch` nằm trong vòng lặp. Sau khi chương trình báo lỗi ở bản ghi 2 và 3, bản ghi 4 vẫn được tính vào điểm trung bình.
- `finally` tăng bộ đếm cho mỗi bản ghi, kể cả khi dữ liệu sai. Nếu tất cả điểm đều sai, chương trình vẫn in số bản ghi đã duyệt và báo không có điểm hợp lệ để tính trung bình.
