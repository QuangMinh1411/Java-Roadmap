# Kết quả kiểm thử menu Gradebook

Đã chạy **15/15 ca tương tác trên console** theo thứ tự trong một phiên mới.
Các giá trị trong cột đầu vào được nhập trên từng dòng.
[demo-input.txt](demo-input.txt) chạy lại cùng phiên bằng chuyển hướng đầu vào.
Các kết quả dưới đây được trích từ console thực tế trên JDK 25.0.2.

| Ca | Các dòng nhập theo thứ tự | Kỳ vọng | Thực tế |
|---|---|---|---|
| 01 | 2 → 4 → 9 | 10 sinh viên, 3 môn, xếp hạng đúng cả hòa điểm | 10 kết quả. JAVA 2, SQL 1, OOP 3 tín chỉ. S002 hạng 3 và S007 hạng 4 cùng 8.166667. |
| 02 | 1 → s011 → Đặng Hải Yến | Thêm sinh viên, chuẩn hóa mã | Đã thêm sinh viên S011. |
| 03 | 3 → web → Lập trình web → 2 | Thêm môn hai tín chỉ | Đã thêm môn học WEB. |
| 04 | 5 → S011 → WEB | Hiện danh sách để tra mã, tạo đăng ký chưa có điểm | 11 sinh viên, 4 môn. Đã đăng ký S011 vào môn WEB. Điểm đang để trống. |
| 05 | 5 → S011 → WEB | Từ chối đăng ký trùng | Lỗi S011 đã đăng ký WEB. |
| 06 | 6 → S011 → WEB → 8.5 → 7 → S011 | Nhập điểm rồi xem | Trung bình 8.500000, tốt. |
| 07 | 1 → s011 → Tên trùng | Từ chối mã sinh viên trùng | Lỗi Trùng mã sinh viên S011. |
| 08 | 3 → web → Web mới → 1 | Từ chối mã môn trùng | Lỗi Trùng mã môn WEB. |
| 09 | 3 → BAD → Môn lỗi → abc → 0 → -1 → /huy | Hỏi lại tín chỉ ba lần, hủy không tạo môn | Ba lỗi số nguyên dương, sau đó Đã hủy thao tác. BAD không được thêm. |
| 10 | 6 → S001 → JAVA → -1 → /huy → 7 → S001 | Từ chối điểm âm, hủy giữ điểm cũ | JAVA vẫn 8.0, trung bình 7.333333, đạt. |
| 11 | 6 → S001 → JAVA → 11 → /huy → 7 → S001 | Từ chối 11, giữ điểm cũ | JAVA vẫn 8.0, trung bình 7.333333, đạt. |
| 12 | 7 → S001 → 10 → 2 → 7 → S001 → 10 → 1 | Đổi policy giữ trung bình và khôi phục ba mức | Hai lần đều 7.333333. Nhãn từ đạt sang chưa đạt, sau đó chọn lại ba mức. |
| 13 | 5 → S001 → OOP → 7 → S001 → 9 | Thiếu điểm chặn trung bình và xếp hạng | OOP chưa có điểm. Cả mục 7 và mục 9 báo S001 thiếu điểm OOP. |
| 14 | 6 → S001 → OOP → 0 → 7 → S001 → 6 → S001 → OOP → 10 → 7 → S001 → 9 | Hai biên hợp lệ, phục hồi xếp hạng | 0 điểm cho 3.666667, chưa đạt. 10 điểm cho 8.666667, tốt. S001 hạng 3/11. |
| 15 | abc → 99 → 1 → S099 → /huy → 2 → 0 | Lỗi lựa chọn, hủy thêm sinh viên rồi thoát | Hai lỗi chọn số 0..10, Đã hủy thao tác, vẫn 11 sinh viên, Đã thoát Gradebook. |

**53/53 kiểm tra nghiệp vụ đạt** trong `project.GradebookChecks`.
**98/98 kiểm tra menu Gradebook đạt** trong `project.GradebookCliChecks`.

Bộ menu còn kiểm tra các trường hợp sau.

- Nhập lại tín chỉ không phải số, bằng 0, âm, có phần thập phân và vượt miền int.
- Điểm âm, 11, NaN, vô cực, chuỗi sai và dấu phẩy thập phân.
- Hủy ở nhiều biểu mẫu không ghi dở dữ liệu.
- EOF giữa chừng ở thêm sinh viên, thêm môn, đăng ký, cập nhật điểm, xem, tìm và đổi policy.
- Mã không tồn tại, ghi điểm vào môn chưa đăng ký, mã trùng và đăng ký trùng.
- Enter ở tìm tên trả toàn bộ danh sách, chữ tiếng Việt có dấu tổ hợp khớp tên.
- Hai phiên CLI dùng chung service vẫn giữ lựa chọn policy riêng.
- Console hiển thị dấu chấm thập phân cả khi locale mặc định là Đức.
- Menu hoạt động với danh mục rỗng, hướng dẫn thêm dữ liệu trước khi đăng ký.

Xem [README](README.md) để biên dịch, chạy chương trình và tái hiện các kiểm tra.
