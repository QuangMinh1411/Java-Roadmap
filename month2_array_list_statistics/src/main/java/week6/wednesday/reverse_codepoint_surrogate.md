# Đảo thứ tự Code Point của `'A😀B'` & Đối chiếu với đảo từng `char`

> Mã chạy kiểm chứng: [CodePointReversalDemo.java](CodePointReversalDemo.java)

---

## 1. Kết quả đối chiếu trực tiếp trên `'A😀B'`

| Phương pháp | Chuỗi kết quả | `length()` (`char`) | `codePointCount()` | Chuỗi các `char` (UTF-16 code unit) | Nhận xét |
| :--- | :---: | :---: | :---: | :--- | :--- |
| **Chuỗi gốc** | `"A😀B"` | `4` | `3` | `[U+0041(A), U+D83D(High), U+DE00(Low), U+0042(B)]` | `'😀'` là 1 cặp surrogate `High + Low`. |
| **Đảo theo code point** (`codePointBefore` + `appendCodePoint`) | `"B😀A"` | `4` | `3` | `[U+0042(B), U+D83D(High), U+DE00(Low), U+0041(A)]` | Giữ nguyên cặp surrogate `U+D83D U+DE00`, emoji `'😀'` nguyên vẹn. |
| **Đảo từng `char`** (`charAt(i)` từ cuối về đầu) | `"B\uDE00\uD83DA"` *(in ra `"B??A"`)* | `4` | `4` | `[U+0042(B), U+DE00(Low), U+D83D(High), U+0041(A)]` | `Low` bị đẩy lên trước `High` → thành 2 surrogate đơn lẻ lỗi. |
| **`StringBuilder.reverse()`** *(bổ sung đối chiếu)* | `"B😀A"` | `4` | `3` | `[U+0042(B), U+D83D(High), U+DE00(Low), U+0041(A)]` | JDK có xử lý giữ nguyên cặp surrogate hợp lệ khi đảo. |

### Điểm khác biệt dễ thấy khi kiểm tra
1. **Số lượng code point (`codePointCount`):**
   * Đảo theo code point giữ nguyên `codePointCount = 3` (`U+0042`, `U+1F600`, `U+0041`).
   * Đảo từng `char` đẩy `U+DE00` ra trước `U+D83D`, nên JVM không ghép được thành `U+1F600`; cả hai bị tính là 2 code point surrogate rời rạc, làm `codePointCount` tăng thành **`4`**.
2. **Khi mã hóa UTF-8 (`getBytes(StandardCharsets.UTF_8)`):**
   * `"B😀A"` cho dãy byte hợp lệ: `42 F0 9F 98 80 41` (`F0 9F 98 80` là 4 byte UTF-8 của `'😀'`).
   * Chuỗi đảo từng `char` có 2 surrogate không hợp lệ ở giữa nên bộ mã hóa UTF-8 mặc định của Java thay bằng byte thay thế `0x3F` (`'?'`): `42 3F 3F 41` (hiển thị thành `"B??A"`).

---

## 2. Giải thích cơ chế Surrogate Pair trong UTF-16 của Java

1. **Giới hạn của kiểu `char` 16-bit:**
   * Kiểu `char` trong Java có kích thước **16 bit** (`0x0000`..`0xFFFF`), chỉ đánh địa chỉ trực tiếp được $65\,536$ code point thuộc mặt phẳng cơ bản **BMP** (*Basic Multilingual Plane*, `U+0000`..`U+FFFF`).
   * Toàn bộ bảng mã Unicode mở rộng đến `U+10FFFF` (hơn $1{,}11$ triệu code point). Những ký tự nằm từ `U+10000` đến `U+10FFFF` gọi là **ký tự bổ sung** (*supplementary characters*), ví dụ emoji `'😀'` (`U+1F600`).
2. **Cách ghép 2 `char` thành Surrogate Pair:**
   * Unicode dành riêng dải `U+D800`..`U+DFFF` trong UTF-16 (không chứa ký tự hiển thị đơn lẻ) để ghép đôi:
     * **High Surrogate (leading):** `U+D800`..`U+DBFF` (lưu 10 bit cao của `cp - 0x10000`).
     * **Low Surrogate (trailing):** `U+DC00`..`U+DFFF` (lưu 10 bit thấp của `cp - 0x10000`).
   * Tính thử cho `'😀'` (`U+1F600`):
     * Trừ phần bù BMP: `0x1F600 - 0x10000 = 0x0F600` (20 bit).
     * 10 bit cao: `0x0F600 >>> 10 = 0x03D` → High Surrogate = `0xD800 + 0x03D = 0xD83D`.
     * 10 bit thấp: `0x0F600 & 0x3FF = 0x200` → Low Surrogate = `0xDC00 + 0x200 = 0xDE00`.
3. **Vì sao thứ tự `High` → `Low` là bắt buộc:**
   * Bộ giải mã UTF-16 chỉ nhận diện một cặp surrogate hợp lệ khi **High Surrogate đứng ngay trước Low Surrogate** (`\uD83D\uDE00`).
   * Khi đảo chuỗi bằng cách duyệt ngược từng `char` (`charAt(i)`), thứ tự bị lật thành `Low` trước `High` (`\uDE00\uD83D`), tạo thành hai *unpaired surrogates* (surrogate mồ côi) không tương ứng với bất kỳ ký tự Unicode hợp lệ nào.
   * Ngược lại, khi duyệt theo **code point** (`codePointBefore` + `appendCodePoint`), toàn bộ cặp `High + Low` được đọc thành một giá trị `int` (`U+1F600`) rồi ghi lại đúng thứ tự `High + Low`, nên `'A😀B'` đảo thành `'B😀A'` hoàn toàn chính xác.
