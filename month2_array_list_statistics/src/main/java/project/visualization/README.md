# Mô phỏng Gradebook trước MVC

Mô phỏng này dùng giao diện gõ lệnh trước MVC và trước menu đánh số, tại commit `33e134a`.
Trong cấu trúc hiện tại, các thao tác `execute`, `showStudent` và trường `policy`
được chuyển từ `GradebookCli` sang `controller/GradebookController`. Nhập/xuất
console thuộc `view/ConsoleGradebookView`. Xem [README hiện tại](../README.md)
để đọc sơ đồ MVC và luồng menu hiện tại. Xem bảng điểm bằng mục 7, đổi policy bằng mục 10. Các đoạn mã trích dẫn trong mô phỏng vẫn là
phiên bản đã gắn commit, nên có thể dùng để so sánh trước và sau khi cấu trúc lại.

Mở [gradebook-interactive.html](gradebook-interactive.html) trực tiếp bằng Chrome, Edge
hoặc Firefox. Tệp HTML chứa sẵn sơ đồ, mã trích dẫn và phần điều khiển, dùng được ngoại tuyến.

- Dùng **Bước tiếp** và **Bước trước**, hoặc phím mũi tên trái/phải.
- Chọn một trong 16 bước để chuyển đến đúng nội dung. Trang tạm dừng khi chọn bước.
- Dùng **Play/Pause** và thanh thời gian để xem tự động hoặc tua.
- Bước 1–4 giải thích fixture, quan hệ lớp, đăng ký và bảo vệ điểm.
- Bước 5–10 theo dõi lệnh xem S001 với ThreeLevels.
- Bước 11–16 đổi sang PassFromEight và so sánh kết quả.
- Bấm biểu tượng sáng/tối để đổi giao diện.

Mỗi bước có đoạn mã Java tương ứng. S001 có JAVA 8 điểm × 2 tín chỉ và SQL 6 điểm
× 1 tín chỉ. Cả hai lần xem đều có trung bình 22/3. Với ThreeLevels, kết quả là
“đạt”. Với PassFromEight, kết quả là “chưa đạt”.

Đây là mô phỏng hướng dẫn theo mã nguồn Java tại commit
`33e134a18e36d490ca3964f65cbac60cce9b80c5`. Trình duyệt phát các bước đã biên soạn,
không thực thi JVM hoặc cập nhật dữ liệu của Gradebook. Các nút chuẩn của Archify
như Play, Replay, Export và phần giao diện Viewer dùng tiếng Anh. Phần hướng dẫn,
các bước và nút trước/tiếp dùng tiếng Việt.

Các góc nhìn có thể mở riêng để chọn và khám phá từng thành phần.

| Tệp | Nội dung |
|---|---|
| [domain.html](domain.html) | GradebookService quản lý Enrollment, mỗi Enrollment tham chiếu một Student và một Course. |
| [policies.html](policies.html) | CLI giữ policy, service phụ thuộc interface và hai lớp triển khai interface. |
| [flow.html](flow.html) | Luồng tính trung bình rồi gọi đúng một nhánh classify theo policy hiện tại. |
| domain.json, policies.json, flow.json | Nguồn sơ đồ Archify kèm đường dẫn và dòng mã đã kiểm chứng. |
| walkthrough.json | Nội dung và thứ tự của 16 bước, các vùng mã trích dẫn và đường đi được tô sáng. |
| gradebook.stage.html | Trình phát do Archify tạo trước khi bổ sung điều khiển đọc từng bước. |
| controls.js, build-controls.mjs | Phần điều khiển bổ sung và script nhúng nó vào HTML độc lập. |

Để dựng lại sau khi sửa nội dung, cần Node.js và skill Archify đã cài.
Chạy từ thư mục gốc JavaRoadmap trong cùng một terminal.

```sh
archify_cli="$HOME/.agents/skills/archify/bin/archify.mjs"
gradebook_visual="month2_array_list_statistics/src/main/java/project/visualization"
node "$archify_cli" story validate "$gradebook_visual/walkthrough.json" --repo-root . --json
node "$archify_cli" story stage "$gradebook_visual/walkthrough.json" "$gradebook_visual/gradebook.stage.html" --repo-root . --theme light --json
node "$gradebook_visual/build-controls.mjs"
```

Các sơ đồ gốc được xuất bằng `finalize class` hoặc `finalize workflow` của Archify,
với `--repo-root . --quality showcase`. Khi sửa sơ đồ gốc, chạy lại finalize cho tệp
JSON tương ứng. Giữ trích dẫn mã và revision khớp nhau. Nếu sửa một tệp HTML đã có
bằng chứng browser-check, dùng một thư mục `--out-dir` mới cho lần kiểm tra tiếp theo.

Đã kiểm tra tự động cả ba sơ đồ trong trình duyệt. Trang có điều khiển bổ sung
đã được kiểm tra đủ 16 bước, phát/tạm dừng, chọn trực tiếp, trước/tiếp, về đầu,
đổi giao diện và chiều rộng di động. Các báo cáo finalize nằm cạnh sơ đồ hoặc trong
thư mục review. Báo cáo tương tác trong `target/gradebook-visual/interaction-check.json`
của module là tệp sinh ra cục bộ. Trang mô phỏng dùng các chữ ký phương thức tiêu biểu,
còn README chính mô tả đầy đủ các chức năng tìm tên và xếp hạng.
