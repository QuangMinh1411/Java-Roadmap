# Kết quả kiểm thử Gradebook

**15/15 ca CLI đạt** trên JDK 25.0.2. Nhập theo thứ tự trong một phiên mới,
mỗi lệnh một dòng. [File đầu vào](demo-input.txt) tái hiện cùng phiên.
Cột thực tế trích các giá trị cần đối chiếu từ console.

| Ca | Lệnh | Kỳ vọng | Thực tế |
|---|---|---|---|
| 01 | `cacmon` → `tim` | 3 môn, 10 sinh viên | JAVA 2, SQL 1, OOP 3 tín chỉ. 10 kết quả |
| 02 | `xem s001` | Tra được mã viết thường, trung bình 22/3 | S001 Nguyễn Minh An, 7.333333, đạt |
| 03 | `tim ÁNH` → `tim anh` | Tìm chuỗi con, giữ dấu | S003 và S009, sau đó chỉ S004 |
| 04 | `hang S001` → `hang` | Báo dư đối số, sau đó xếp giảm dần và ưu tiên mã nhỏ khi hòa | “Lệnh hang không nhận tham số.” S010 đầu, S002 hạng 3 và S007 hạng 4 cùng 8.166667, S008 cuối |
| 05 | `policy tam` → `xem S001` → `policy ba` | Đổi nhãn và giữ nguyên trung bình, sau đó khôi phục chính sách | 7.333333, chưa đạt. Đã chọn policy ba |
| 06 | `sv s001 Tên trùng` | Từ chối mã trùng | Trùng mã sinh viên S001 |
| 07 | `mon sql 2 SQL mới` | Từ chối mã trùng | Trùng mã môn SQL |
| 08 | `mon WEB 0 Web` | Từ chối 0 tín chỉ | Báo tín chỉ phải dương, nhận 0 |
| 09 | `dk S001 java` | Không đăng ký trùng | S001 đã đăng ký JAVA |
| 10 | `diem S001 JAVA -1` | Từ chối điểm âm | Điểm phải hữu hạn và thuộc [0, 10]. |
| 11 | `diem S001 JAVA 11` → `xem S001` | Từ chối 11, giữ điểm 8 và tên cũ | Báo lỗi miền điểm. Nguyễn Minh An, JAVA 8.0, SQL 6.0, trung bình 7.333333 |
| 12 | `diem S001 OOP 8` | Từ chối ghi trước khi đăng ký | S001 chưa đăng ký OOP |
| 13 | `dk S001 OOP` → `xem S001` → `hang` | Thiếu điểm chặn cả trung bình và xếp hạng | OOP chưa có điểm. Cả hai lệnh báo “S001 thiếu điểm OOP” |
| 14 | `diem S001 OOP 0` → `xem S001` → `diem S001 OOP 10` → `xem S001` | Hai biên hợp lệ, lần lượt 22/6 và 52/6 | 3.666667 chưa đạt, sau đó 8.666667 tốt |
| 15 | `sv S011 Đặng Hải Yến` → `mon WEB 2 Lập trình web` → `dk S011 WEB` → `diem S011 WEB 8.5` → `xem S011` → `hang` → `thoat` | Thêm thành công, S011 đứng sau S001 | S011 đạt 8.500000, xếp thứ 4/11, chương trình kết thúc |

**53/53 kiểm tra tự động đạt** khi chạy `project.GradebookChecks`.
Bộ kiểm tra bổ sung các trường hợp Unicode tổ hợp, tên trắng, mã chưa tồn tại,
`NaN`, vô cực, ngưỡng xếp loại, hòa điểm thập phân và bản sao danh sách trước khi cập nhật.
Xem [hướng dẫn chạy](README.md).
