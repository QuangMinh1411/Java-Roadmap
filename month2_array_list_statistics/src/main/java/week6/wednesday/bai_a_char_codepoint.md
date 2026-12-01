# Bài A — Đếm từ theo khoảng trắng & Bảng `char` / Code Point cho `'A😀B'`

> Mã chạy kiểm chứng: [WordCountAndCodePointDemo.java](WordCountAndCodePointDemo.java)

---

## 1. Quy ước đếm từ
* **Định nghĩa:** Từ là một nhóm ký tự liên tiếp không chứa khoảng trắng, được phân tách bởi một hoặc nhiều ký tự khoảng trắng (`Character.isWhitespace`, tương thích với `String.strip()` và mẫu `\p{javaWhitespace}+`).
* **Quy ước biên:**
  * `"Học Java vui"` → `["Học", "Java", "vui"]` → **3 từ**.
  * Chuỗi rỗng `""` hoặc chỉ chứa khoảng trắng (`"   \t\n  "`) → **0 từ** (kiểm tra `stripped.isEmpty()` trước khi `split` để tránh sinh phần tử rỗng `""`).
  * Tham số `null` → ném `IllegalArgumentException`.

---

## 2. Phân tích chuỗi `"A😀B"`: `length() == 4` vs `codePointCount == 3`

Trong Java, `String` lưu trữ nội bộ theo mã hóa **UTF-16**:
* `String.length()` đếm số **UTF-16 code unit (`char`, 16-bit)**.
* `String.codePointCount(0, s.length())` đếm số **Unicode code point** (giá trị Unicode nguyên vẹn từ `U+0000` đến `U+10FFFF`).
* Ký tự `'A'` (`U+0041`) và `'B'` (`U+0042`) nằm trong **BMP** (*Basic Multilingual Plane*, $\le \text{U+FFFF}$) nên mỗi ký tự chỉ tốn **1 `char`**.
* Emoji `'😀'` (`U+1F600`) nằm ngoài BMP ($> \text{U+FFFF}$) nên cần **1 cặp surrogate** gồm **2 `char`** (`\uD83D` + `\uDE00`). Vì vậy `length() = 4` nhưng `codePointCount = 3`.

### 2.1. Bảng `char` (UTF-16 code unit) của `"A😀B"`

| Chỉ số (`charAt`) | Giá trị `char` | Mã UTF-16 (Hex) | Decimal | Phân loại UTF-16 |
| :---: | :---: | :---: | :---: | :--- |
| `0` | `'A'` | `U+0041` | `65` | BMP char (1 code unit) |
| `1` | `'\uD83D'` *(surrogate)* | `U+D83D` | `55357` | High Surrogate (`U+D800`..`U+DBFF`) |
| `2` | `'\uDE00'` *(surrogate)* | `U+DE00` | `56832` | Low Surrogate (`U+DC00`..`U+DFFF`) |
| `3` | `'B'` | `U+0042` | `66` | BMP char (1 code unit) |

### 2.2. Bảng Unicode code point của `"A😀B"`

| STT Code Point | Khoảng chỉ số `char` | Số `char` (`charCount`) | Code Point (Hex) | Decimal | Ký tự | Tên chuẩn Unicode |
| :---: | :---: | :---: | :---: | :---: | :---: | :--- |
| `0` | `0` | `1` | `U+0041` | `65` | `A` | `LATIN CAPITAL LETTER A` |
| `1` | `1..2` | `2` | `U+1F600` | `128512` | `😀` | `GRINNING FACE` |
| `2` | `3` | `1` | `U+0042` | `66` | `B` | `LATIN CAPITAL LETTER B` |

---

## 3. Lưu ý quan trọng: Không đồng nhất code point với mọi ký tự hiển thị

Mặc dù với `"A😀B"` ta có `codePointCount = 3` trùng với 3 ký tự nhìn thấy trên màn hình, **không được đồng nhất 1 code point = 1 ký tự hiển thị (grapheme cluster)** trong trường hợp tổng quát:

| Ví dụ | Chuỗi Code Point | `length()` (`char`) | `codePointCount()` | Số ký tự hiển thị | Lý do |
| :--- | :--- | :---: | :---: | :---: | :--- |
| `"e\u0301"` (`é`) | `U+0065` + `U+0301` | `2` | `2` | **1** | Ký tự gốc kết hợp dấu tổ hợp (*combining mark*). |
| `"🇻🇳"` | `U+1F1FB` + `U+1F1F3` | `4` | `2` | **1** | Cặp *Regional Indicator* ghép thành 1 cờ quốc gia. |
| `"👨‍👩‍👧‍👦"` | 4 emoji người + 3 `U+200D` (`ZWJ`) | `11` | `7` | **1** | Chuỗi emoji ghép bằng *Zero-Width Joiner* (`ZWJ`). |

**Kết luận:** `char` đếm đơn vị mã UTF-16, `codePointCount` đếm số Unicode code point, còn "ký tự người dùng nhìn thấy" là **grapheme cluster** (có thể gồm nhiều code point ghép lại). Khi cần xử lý theo ký tự hiển thị đầy đủ (ví dụ cắt chuỗi hoặc đếm ký tự giao diện), cần bộ phân tách grapheme (như `java.text.BreakIterator.getCharacterInstance()`).
