# Bài A — Lỗi biên dịch, lỗi lúc chạy và lỗi logic

Ba ví dụ dùng đầu vào cố định trong mã nguồn. Kết quả thực tế bên dưới được ghi lại bằng JDK 25.

| Ca | Đầu vào | Kỳ vọng | Thực tế | Vị trí lỗi |
| --- | --- | --- | --- | --- |
| Sai tên biến | `score = 7` | Khi dùng đúng tên biến, chương trình in `7`. Với tên sai, `javac` phải báo lỗi. | `javac` báo `cannot find symbol` cho biến `scroe` và thoát với mã 1. | Dòng 6, `System.out.println(scroe)`. [VariableNameError.java.txt](VariableNameError.java.txt) |
| Parse chuỗi sai định dạng | `"abc"` | `Integer.parseInt` từ chối chuỗi và ném `NumberFormatException`. | Biên dịch thành công. Khi chạy, chương trình báo `NumberFormatException: For input string: "abc"` và thoát với mã 1. | Dòng 6, `Integer.parseInt(input)`. [ParseError.java](ParseError.java) |
| Tính trung bình bằng phép chia nguyên | `3` và `4` | In `3.5`. | In `3.0` và thoát với mã 0. | Dòng 9, `double average = sum / count`. [AverageLogicError.java](AverageLogicError.java) |

## Vì sao lỗi logic không ném exception?

`sum` và `count` đều là `int`. Java tính `7 / 2` bằng phép chia nguyên và bỏ phần lẻ, thu được `3`. Sau đó phép gán mới chuyển `3` thành `3.0` để lưu vào biến `double`. Mẫu số bằng `2`, nên phép chia hợp lệ và Java hoàn thành phép tính bình thường. Giá trị `3.5` là yêu cầu của bài toán, vì vậy cần so sánh với kết quả mong đợi để phát hiện sai lệch. Ép kiểu một toán hạng trước khi chia, như `(double) sum / count`, sẽ cho `3.5`.

## Chạy lại từ thư mục gốc

Mẫu sai tên biến được lưu với đuôi `.java.txt` để Maven có thể biên dịch các ví dụ còn lại. Sao chép mẫu thành file `.java` trong `target` rồi chạy `javac` riêng.

```sh
module=month3_exception_collections_junit
demo="$module/src/main/java/week9/monday"
output="$module/target/bai-a"
mkdir -p "$output"
cp "$demo/VariableNameError.java.txt" "$output/VariableNameError.java"
javac -d "$output" "$output/VariableNameError.java"
```

Biên dịch module, rồi chạy riêng từng lệnh `java`. Lệnh chạy `ParseError` kết thúc với mã thoát 1 theo thiết kế của bài.

```sh
mvn -pl month3_exception_collections_junit compile
java -cp month3_exception_collections_junit/target/classes week9.monday.ParseError
java -cp month3_exception_collections_junit/target/classes week9.monday.AverageLogicError
```

# Bài B — Phân loại và phát hiện lỗi

| Ca | Loại lỗi | Cách phát hiện |
| --- | --- | --- |
| Truy cập index sai | Lỗi lúc chạy | Chạy với mảng `{7, 9}`. Mảng chỉ có index `0` và `1`. Truy cập `scores[scores.length]` dùng index `2` và ném `ArrayIndexOutOfBoundsException`. Stack trace chỉ đến dòng 6. [ArrayIndexError.java](ArrayIndexError.java) |
| Thiếu dấu chấm phẩy | Lỗi cú pháp khi biên dịch | Chạy `javac`. Compiler báo `';' expected` ở cuối câu lệnh `System.out.println("Hello")` tại dòng 5. [MissingSemicolon.java.txt](MissingSemicolon.java.txt) |
| Tính thuế nhầm hệ số | Lỗi logic | Dùng thuế suất giả định `10%` cho số tiền `1000` và đối chiếu với kết quả tính tay `100`. Chương trình in `80` rồi kết thúc với mã 0 vì dùng `8%` ở dòng 6. [TaxRateLogicError.java](TaxRateLogicError.java) |

## Chạy lại từ thư mục gốc

Mẫu thiếu dấu chấm phẩy có đuôi `.java.txt` để Maven có thể biên dịch module. Sao chép mẫu sang `target` và chạy `javac` riêng. Lệnh này dự kiến thoát với mã 1.

```sh
module=month3_exception_collections_junit
demo="$module/src/main/java/week9/monday"
output="$module/target/bai-b"
mkdir -p "$output"
cp "$demo/MissingSemicolon.java.txt" "$output/MissingSemicolon.java"
javac -d "$output" "$output/MissingSemicolon.java"
```

Biên dịch module rồi chạy riêng từng chương trình. `ArrayIndexError` dự kiến thoát với mã 1.

```sh
mvn -pl month3_exception_collections_junit compile
java -cp month3_exception_collections_junit/target/classes week9.monday.ArrayIndexError
java -cp month3_exception_collections_junit/target/classes week9.monday.TaxRateLogicError
```
