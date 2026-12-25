# AGENTS.md — Quy Tắc Phân Tích Ứng Dụng Java Console Thuần

Tài liệu này hướng dẫn AI agent phân tích mã nguồn Java console thuần (không dùng web/GUI framework) và xuất ghi chú học tập chuẩn hóa mà không làm thay đổi mã nguồn gốc.

## 1. Chế độ hoạt động & Giới hạn bắt buộc
- **CHỈ ĐỌC (Read-only):** Tuyệt đối không sửa file `.java`, không ghi đè file dữ liệu (`.txt`, `.csv`, `.json`), không biên dịch sinh file `.class` rác vào thư mục mã nguồn.
- **Đầu ra duy nhất:** Tạo MỘT file Markdown mới tại `docs/STUDY_NOTES_FLOW.md` (nếu đã tồn tại, thêm hậu tố `_v2` thay vì ghi đè).
- **Ngôn ngữ & dẫn chứng:** Viết bằng tiếng Việt dễ hiểu, kèm thuật ngữ tiếng Anh trong ngoặc ở lần xuất hiện đầu. Mọi nhận định phải trích dẫn `đường_dẫn_file:tên_hàm` (kèm số dòng nếu rõ).
- **Trung thực nguồn tin:** Tách bạch logic thật trong code với phần giải thích thêm (`[Kiến thức bổ sung]`) và phần suy đoán (`[Suy đoán]`). Không tự bịa thư viện, class hay tính năng không có trong repo.
- **Tư duy "Tại sao":** Giải thích ngắn gọn lý do đằng sau các lựa chọn kỹ thuật chính (`ArrayList` vs `HashMap`, `static`, `enum`, `record`, `try-with-resources`...).

## 2. Cấu trúc `docs/STUDY_NOTES_FLOW.md` bắt buộc (7 phần)
1. **Tổng quan, Môi trường & Bản đồ Class:** Bài toán giải quyết; trạng thái build tool (`pom.xml`/`build.gradle` hoặc `[Không dùng build tool]` kèm lệnh `javac`/`java`); kiến thức Java Core tiên quyết; điểm khởi chạy `main()` và bảng bản đồ file.
2. **Luồng chạy End-to-End & Dry-Run:** Trình tự từ `main()` → khởi tạo/nạp file → vòng lặp menu (`Scanner`/`BufferedReader`/`args[]`) → parse/validate → xử lý logic → cập nhật `Collection`/file → xuất kết quả. Kèm 2 kịch bản chạy nháp từng bước (1 happy path, 1 error path) nêu rõ thay đổi biến và nhánh rẽ.
3. **Sơ đồ trực quan Mermaid:**
   - `flowchart TD`: Kiến trúc các class/module và chiều dữ liệu (tối đa 12–15 node, chia `subgraph` nếu có từ 2 tầng trở lên).
   - `sequenceDiagram`: Bật `autonumber`, vẽ 1 chức năng cốt lõi gồm happy path và nhánh lỗi `alt/else/end` (tối đa 7 participant), kèm bảng ánh xạ `Bước -> File:hàm`.
   - `classDiagram`: Bắt buộc nếu có từ 2 class/interface/record/enum trở lên (chỉ bổ sung `erDiagram` nếu có nhiều file dữ liệu liên kết theo ID).
   - *An toàn Mermaid:* ID không dấu/số/gạch dưới; mọi nhãn tiếng Việt hoặc chứa `( )`, `/`, `:` bọc trong `"..."`; không dùng thẻ HTML hay dấu `;`.
4. **Cấu trúc dữ liệu, OOP, Xử lý lỗi & Bẫy Java Console:**
   - Phân tích cấu trúc dữ liệu chính, **Big O** của thao tác cốt lõi, thiết kế OOP (mức độ tách `Scanner`/`System.out` khỏi logic, lạm dụng `static`, hợp đồng `equals()`/`hashCode()`/`Comparable`).
   - Soi các bẫy đặc thù nếu có trong code thật: trôi dòng `Scanner`, đóng `System.in` sớm, so sánh `==` vs `.equals()`, `NullPointerException`, `InputMismatchException`, thiếu `try-with-resources`, thiếu `UTF-8`, nuốt lỗi `catch`, dùng `double` tính tiền thay vì `BigDecimal`, nối `String` bằng `+` trong vòng lặp.
5. **Câu hỏi tự kiểm tra (5–7 câu):** Bám sát logic thật của repo, ẩn đáp án trong thẻ `<details><summary>Xem đáp án</summary>...</details>`.
6. **Bài tập tự mở rộng (4 cấp độ):** Mỗi bài gồm *Mục tiêu*, *File cần chỉnh/tạo*, *Gợi ý hướng làm (không viết sẵn code đáp án)* và *Tiêu chí hoàn thành (Acceptance Criteria)*:
   - Mức 1: Khởi động & an toàn nhập liệu (`Scanner`, validation, định dạng in).
   - Mức 2: Thực hành luồng & Java hiện đại (thêm 1 tính năng menu, lọc/sắp xếp, `switch` expression/`record`/`java.time`).
   - Mức 3: Tách lớp & kiểm thử (tách logic khỏi console I/O để viết unit test JUnit 5 hoặc test độc lập).
   - Mức 4: Lưu trữ bền vững / nâng cấp OOP (`java.nio.file.Files` + `try-with-resources` + UTF-8, hoặc tách interface Repository).
7. **Phần chưa xác nhận / Không đọc được:** File nhị phân (`.class`, `.jar`), file dữ liệu mẫu thiếu, phiên bản JDK chưa xác nhận trực tiếp.

## 3. Tự kiểm tra & Phản hồi trên chat
- Kiểm tra đủ cặp khối mở/đóng Mermaid (`subgraph/alt/end`), nhãn đặc biệt bọc `"..."` và ID không dấu. Chạy `mmdc` kiểm thử cú pháp nếu môi trường có sẵn.
- Xác nhận không có file `.java`, dữ liệu hay `.class` mới nào bị sửa/tạo trong thư mục source.
- Trong cửa sổ chat, chỉ tóm tắt ngắn: đường dẫn file đã xuất, danh sách sơ đồ Mermaid và 2–3 phát hiện nổi bật nhất (không dán lặp lại toàn bộ nội dung file).