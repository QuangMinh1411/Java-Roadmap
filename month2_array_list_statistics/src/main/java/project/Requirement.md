Đề bài và sản phẩm: Mảng, chuỗi và OOP. 
Xây Gradebook OOP với phạm vi và các bước dưới đây. Áp dụng bài tập ngày và module trước tạo các Class tương tự ; 
giữ phạm vi nhỏ để tập trung kiến thức tháng.



Các bước thực hiện
1. Vẽ Student–Course–Enrollment; xác định id, điểm0..10, tín chỉ dương và quy tắc không đăng ký trùng.
2. Tạo dữ liệu 10 sinh viên/3 môn; chức năng thêm, tìm mã, cập nhật điểm chỉ qua service.
3. Tính trung bình trọng số, tìm kiếm tên Unicode và xếp hạng có tie-break id.
4. Cài hai GradingPolicy qua interface; bảo vệ collection bằng copy và không lộ setter phá invariant.
5. Chạy 15 ca thủ công, gồm mã trùng/điểm âm/thiếu điểm; nộp sơ đồ lớp, source và demo đổi policy.

Tiêu chí nghiệm thu
Điểm8/tín chỉ2 và6/tín chỉ 1 →22/3; điểm11 bị từ chối, dữ liệu cũ giữ nguyên; đổi policy không đổi phép tính trung bình.

• Code hoặc tài liệu đúng phạm vi, chạy lại được từ README.
• Có fixture, expected/actual hoặc test report cho luồng đúng, ca biên và lỗi.
• Có commit/tag, hướng dẫn chạy và demo 5 phút.
• Tự giải thích một quyết định thiết kế và một lỗi đã sửa.

Có file README.md mô tả specs và business rule.