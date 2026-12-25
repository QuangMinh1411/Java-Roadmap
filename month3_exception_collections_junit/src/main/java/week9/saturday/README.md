# Bài A — Kiểm chứng ca biên của `ParseError`

Chọn ca parse sai trong [Bài A đã làm](../monday/README.md). Ví dụ gốc dùng `"abc"`. Ca mới chạy cùng [đoạn mã](../monday/ParseError.java) với chuỗi chỉ gồm chữ số và có giá trị vượt `Integer.MAX_VALUE` đúng 1 đơn vị.

| Đầu vào | Kết quả mong đợi | Kết quả thực tế trên JDK 21 |
| --- | --- | --- |
| `"2147483648"` | `Integer.parseInt` ném `NumberFormatException` vì giá trị vượt giới hạn `2147483647`. Không có giá trị được in và chương trình thoát với mã `1`. | `stderr` báo `java.lang.NumberFormatException: For input string: "2147483648"` tại `ParseError.java:6`. `stdout` rỗng và mã thoát là `1`. |

Kết quả khớp kỳ vọng. Ca này kiểm chứng giới hạn giá trị của kiểu `int` ngay tại bước parse.

## Chạy lại từ thư mục gốc

```sh
(
    tmp_dir=$(mktemp -d) || exit 1
    trap 'rm -f "$tmp_dir/ParseError.java"; rmdir "$tmp_dir"' EXIT
    sed 's/"abc"/"2147483648"/' \
        month3_exception_collections_junit/src/main/java/week9/monday/ParseError.java \
        > "$tmp_dir/ParseError.java" || exit 1
    java "$tmp_dir/ParseError.java"
)
```

# Bài B — Rà soát R01 tuần 09

Chọn R01, bài tách phần parse bản ghi sinh viên và tính điểm có trọng số khỏi giao diện. Luồng hợp lệ đi từ `GradebookCli` qua `StudentParser`, lấy kết quả từ `GradebookService` rồi in điểm trung bình. Hai bản ghi sai kiểm tra nhánh báo lỗi của parser qua CLI. [GradebookCli.java](../review/GradebookCli.java)

## Các bước và bằng chứng

1. Từ thư mục gốc, chạy `./mvnw test` với JDK 21 theo hướng dẫn của dự án. Maven báo `BUILD SUCCESS`. Riêng R01 đạt 10/10 ca, gồm 7 ca `StudentParserTest` và 3 ca `GradebookServiceTest`. Ca tính trung bình đối chiếu với kết quả `(8 × 2 + 6 × 1) / 3 = 22/3` ở sai số cho phép `1e-9`. [README dự án](../../../../../../README.md#kiểm-thử) · [StudentParserTest.java](../../../../test/java/week9/review/StudentParserTest.java) · [GradebookServiceTest.java](../../../../test/java/week9/review/GradebookServiceTest.java)
2. Chạy ba lệnh CLI dưới đây từ thư mục gốc. Hai lệnh cuối dự kiến thoát với mã `1`.

   ```sh
   r01_classes=month3_exception_collections_junit/target/classes
   java -cp "$r01_classes" week9.review.GradebookCli 'S1; An; 8' 2 6 1
   java -cp "$r01_classes" week9.review.GradebookCli '   ; An; 8' 2
   java -cp "$r01_classes" week9.review.GradebookCli 'S1; An' 2
   ```

| Ca chạy | Đầu ra quan sát được | Mã thoát |
| --- | --- | --- |
| Điểm 8 với 2 tín chỉ và điểm 6 với 1 tín chỉ | `stdout` in `S1 - An \| Điểm trung bình có trọng số 7.333333`. `stderr` rỗng. | `0` |
| Mã sinh viên chỉ có khoảng trắng | `stdout` rỗng, `stderr` in `Mã sinh viên không được để trống.` | `1` |
| Bản ghi thiếu trường điểm | `stdout` rỗng, `stderr` in `Cần đúng 3 trường (mã, tên, điểm).` | `1` |

## Vấn đề cần giải quyết trước mốc tiếp theo

R01 đã có kiểm thử tự động cho parser và service. Ba ca chạy `GradebookCli` ở trên hiện được kiểm chứng bằng cách gọi lệnh riêng, nên thay đổi làm sai mã thoát hoặc kênh xuất có thể lọt qua `./mvnw test`. Bổ sung kiểm thử tích hợp chạy CLI trong tiến trình riêng và kiểm tra `stdout`, `stderr` cùng mã thoát của ba ca này.
