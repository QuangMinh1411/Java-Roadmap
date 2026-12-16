# M02 — Gradebook OOP

Gradebook quản lý điểm theo từng cặp sinh viên và môn học, tính trung bình theo tín chỉ, xếp hạng và xếp loại. `WeightedGradebook` là service Java lưu dữ liệu trong bộ nhớ. `WeightedGradebookDemo` chạy bằng dữ liệu mẫu và in kết quả ra console.

## Sơ đồ xử lý

![Luồng Gradebook M02 từ ghi điểm đến tính trung bình, xếp hạng và xếp loại](./gradebook-m02.svg)

[Mở sơ đồ tương tác (HTML)](./gradebook-m02.html)

## Đặc tả chức năng

| Thao tác | Đầu vào | Kết quả |
|---|---|---|
| `addStudent` | Mã và tên sinh viên | Thêm một sinh viên vào sổ điểm. |
| `addCourse` | Mã, tên môn và số tín chỉ | Thêm một môn với số tín chỉ làm trọng số. |
| `listCourses` | — | Trả danh sách môn theo thứ tự thêm. Danh sách trả về chỉ đọc. |
| `addScore` | Mã sinh viên, mã môn, điểm | Ghi điểm lần đầu cho sinh viên ở môn đã có trong sổ điểm. |
| `weightedAverage` | Mã sinh viên | Trả điểm trung bình có trọng số dưới dạng `double`. |
| `ranking` | — | Trả danh sách chỉ đọc gồm mã, tên và điểm trung bình của từng sinh viên, theo thứ tự xếp hạng. |
| `classify` | Mã sinh viên và `GradingPolicy` | Trả một mức xếp loại theo policy được truyền vào. |

`Student` chứa các `Enrollment` của mình. Mỗi `Enrollment` gắn một `Course` với điểm của sinh viên ở môn đó. Các sinh viên trong cùng sổ điểm dùng chung danh mục môn và trọng số. [Sơ đồ lớp Student–Course–Enrollment](../../../week7/thursday/composition_enrollment_design.md)

## Quy tắc nghiệp vụ

### Sinh viên, môn học và điểm

- Mã sinh viên và mã môn là bắt buộc. Service bỏ khoảng trắng ở hai đầu và chuyển mã sang chữ hoa theo `Locale.ROOT`. Ví dụ, `" s001 "` và `"S001"` là cùng một mã. Mã phải duy nhất trong danh mục tương ứng.
- Tên sinh viên và tên môn là bắt buộc. Khoảng trắng ở hai đầu được bỏ trước khi lưu. Nhiều sinh viên hoặc môn học có thể cùng tên.
- Số tín chỉ là số nguyên dương. Điểm phải hữu hạn và thuộc đoạn `[0, 10]`, bao gồm cả `0` và `10`.
- Sinh viên và môn phải tồn tại trước khi ghi điểm. Mỗi cặp sinh viên–môn có tối đa một điểm. Khi mã hoặc bản ghi điểm bị trùng, service từ chối thao tác và giữ dữ liệu đã lưu.
- Đầu vào không hợp lệ, mã trùng, mã tham chiếu không tồn tại và ghi điểm trùng đều gây `IllegalArgumentException`.

### Trung bình và xếp hạng

- Sinh viên phải có điểm ở mọi môn hiện có trong sổ điểm. Điểm `0` là điểm hợp lệ. Môn mới thêm cũng cần có điểm cho từng sinh viên trước khi xếp hạng lại.
- Trung bình có trọng số = **tổng (điểm môn × số tín chỉ) / tổng số tín chỉ**. Ví dụ, Java `8` điểm với `2` tín chỉ và SQL `6` điểm với `1` tín chỉ cho `(8 × 2 + 6 × 1) / (2 + 1) = 22/3 ≈ 7.333333`.
- Tính trung bình và xếp loại báo `IllegalStateException` nếu sổ chưa có môn hoặc sinh viên còn thiếu điểm. Khi thiếu điểm, lỗi ghi mã sinh viên và mã môn thiếu đầu tiên theo thứ tự thêm môn.
- Xếp hạng toàn bộ sinh viên theo trung bình giảm dần. Khi bằng điểm, mã sinh viên đã chuẩn hóa được sắp tăng dần theo thứ tự từ điển. Nếu sổ chưa có sinh viên, kết quả là danh sách rỗng. Nếu có sinh viên mà sổ chưa có môn hoặc còn thiếu điểm, phép xếp hạng dừng với `IllegalStateException`.
- Mọi sinh viên có cùng tổng tín chỉ, nên service so sánh tổng điểm có trọng số bằng `BigDecimal` trước khi chuyển trung bình sang `double`. Ví dụ, `0.1 × 2 + 0.1` và `0 × 2 + 0.3` hòa điểm. Sáu chữ số thập phân trong demo chỉ dùng để hiển thị.

### Chính sách xếp loại

| Điểm trung bình | `THREE_LEVELS` | `PASS_FROM_EIGHT` |
|---|---|---|
| `0 ≤ điểm < 5` | chưa đạt | chưa đạt |
| `5 ≤ điểm < 8` | đạt | chưa đạt |
| `8 ≤ điểm ≤ 10` | tốt | đạt |

`classify` báo `NullPointerException` nếu policy là `null`. Service truyền điểm trung bình cho policy trước khi định dạng hiển thị. Hai lần gọi với cùng sinh viên có thể dùng hai policy khác nhau. Ví dụ, `S001` có trung bình `7.166667` khi hiển thị, được xếp **đạt** theo `THREE_LEVELS` và **chưa đạt** theo `PASS_FROM_EIGHT`.

## Dữ liệu mẫu và tiêu chí nghiệm thu

`seed10()` tạo 10 sinh viên (`S001` đến `S010`), 3 môn (`JAVA`, `SQL`, `OOP`) với trọng số lần lượt `2`, `1`, `3` và đủ 30 điểm. Dữ liệu có hai cặp hòa điểm để kiểm tra thứ tự theo mã, trong đó `S002` đứng trước `S007` và `S001` đứng trước `S009`.

| Nội dung | Kỳ vọng đã kiểm chứng |
|---|---|
| Trung bình và xếp hạng | Ví dụ chuẩn cho `22/3`. Seed đủ 10 sinh viên và 3 môn, thứ tự xếp hạng đúng cả khi hòa điểm hoặc khi điểm chỉ khác nhau sau chữ số thập phân thứ sáu. |
| Dữ liệu sai và thiếu | Từ chối mã trùng, ghi điểm trùng, trọng số bằng `0` hoặc âm, điểm ngoài `[0, 10]` hoặc không hữu hạn. Báo lỗi khi thiếu điểm và xếp hạng được sau khi bổ sung. |
| Biên xếp loại ba mức | `4.99` → chưa đạt, `5` → đạt, `7.99` → đạt, `8` → tốt, `10` → tốt. |
| Đổi policy | Xếp loại của `S001` đổi từ đạt sang chưa đạt với cùng điểm trung bình. |

Đã chạy **15/15 ca gradebook** và **6/6 ca policy**. [Bộ kiểm tra gradebook](../../../../../test/java/week8/review/WeightedGradebookChecks.java) · [Bộ kiểm tra policy](../../../../../test/java/week8/review/GradingPolicyChecks.java)

## Chạy demo và kiểm tra

Chạy từ thư mục gốc của repo với JDK 25. Hai bộ kiểm tra có `main()` riêng và được gọi trực tiếp sau khi Maven biên dịch.

```sh
mvn -pl month2_array_list_statistics test-compile
java -cp month2_array_list_statistics/target/classes week8.review.GradeBook.WeightedGradebookDemo
java -cp month2_array_list_statistics/target/classes:month2_array_list_statistics/target/test-classes week8.review.WeightedGradebookChecks
java -cp month2_array_list_statistics/target/classes:month2_array_list_statistics/target/test-classes week8.review.GradingPolicyChecks
```

## Tự chấm theo rubric gốc

M02 yêu cầu tối thiểu 70/100 và hoàn thành mọi yêu cầu bắt buộc. Các chức năng còn thiếu ở service có trọng số gồm tra cứu công khai theo mã, tìm theo tên Unicode và cập nhật điểm đã ghi. [Đề bài và rubric gốc M02](https://app.notion.com/p/40b2e8f94ee5818c808fc6d49b211601)

| Tiêu chí | Điểm tự chấm | Bằng chứng |
|---|---:|---|
| Chức năng | 28/40 | Seed, nhập điểm lần đầu, tính điểm, xếp hạng và hai policy đã chạy được. |
| Test và ca biên | 23/25 | Đạt 21 ca. Ca cập nhật thành điểm `11` rồi kiểm tra điểm cũ còn chờ chức năng cập nhật. |
| Thiết kế | 15/15 | Tái sử dụng ba lớp miền nghiệp vụ, trả danh sách chỉ đọc và truyền policy qua interface. |
| README và demo | 8/10 | Có lệnh tái chạy và demo console. Còn thiếu commit/tag và demo 5 phút. |
| Giải thích | 7/10 | Có giải thích cách thay policy và cách xử lý hòa điểm thập phân. Phần trình bày cá nhân chưa được kiểm chứng. |
| **Tổng** | **81/100** | **Vượt ngưỡng điểm, còn yêu cầu bắt buộc chưa hoàn thành.** |
