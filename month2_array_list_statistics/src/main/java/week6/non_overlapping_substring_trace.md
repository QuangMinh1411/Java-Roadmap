# Trace Con Trỏ: Đếm Số Lần Xuất Hiện Không Chồng Lấn (`'aa'` trong `'aaaaa'` → `2`)

> Mã nguồn kiểm chứng: [NonOverlappingSubstringCounter.java](NonOverlappingSubstringCounter.java)

---

## 1. Quy tắc thuật toán và điều kiện từ chối

* **Đầu vào:** `text` (chuỗi nguồn) và `query` (chuỗi con cần tìm).
* **Từ chối đầu vào không hợp lệ (`IllegalArgumentException`):**
  * `text == null` hoặc `query == null`.
  * `query.isEmpty()` (`query` là `""`).
  * **Lý do bắt buộc từ chối `query` rỗng:** trong Java, `text.indexOf("", fromIndex)` luôn trả về chính `fromIndex` (với `0 <= fromIndex <= text.length()`). Khi cập nhật con trỏ `fromIndex = foundIndex + query.length()`, do `query.length() == 0` nên `fromIndex` đứng yên mãi mãi → **vòng lặp vô hạn**, đồng thời khái niệm "số lần xuất hiện chuỗi rỗng" cũng mơ hồ về mặt ngữ nghĩa.
  * **Lưu ý phân biệt `isEmpty()` và `isBlank()`** *(theo `TextUtility.md`, mục 4.3 & 8)*: chỉ từ chối `query.isEmpty()`; chuỗi khoảng trắng như `" "` hay `"  "` có `length() > 0` nên vẫn là `query` hợp lệ.
* **Quy tắc dịch chuyển con trỏ không chồng lấn:**
  * Khởi tạo `fromIndex = 0`, `count = 0`.
  * Ở mỗi vòng lặp, gọi `foundIndex = text.indexOf(query, fromIndex)`.
  * Nếu `foundIndex == -1`: dừng vòng lặp và trả về `count`.
  * Nếu `foundIndex != -1`: tăng `count++` và nhảy con trỏ sang `fromIndex = foundIndex + query.length()` để bỏ qua toàn bộ đoạn vừa khớp `[foundIndex, foundIndex + query.length())`.

---

## 2. Trace con trỏ chi tiết cho `'aa'` trong `'aaaaa'`

* `text = "aaaaa"` (`text.length() = 5`), các chỉ số:

```text
index :  0   1   2   3   4
char  : 'a' 'a' 'a' 'a' 'a'
```

* `query = "aa"` (`query.length() = 2`).

### Bảng trace từng bước

| Bước | `fromIndex` (trước tìm) | Phần còn lại `text.substring(fromIndex)` | `foundIndex = text.indexOf("aa", fromIndex)` | Đoạn khớp `[start, end)` | `count` (sau bước) | `nextFromIndex = foundIndex + 2` | Minh họa trên `text` |
| :---: | :---: | :---: | :---: | :---: | :---: | :---: | :--- |
| Khởi tạo | `0` | `"aaaaa"` | — | — | `0` | `0` | Bắt đầu quét từ đầu chuỗi |
| **1** | `0` | `"aaaaa"` | `0` | `[0, 2)` | `1` | `0 + 2 = 2` | `[aa]aaa` — khớp lần 1 |
| **2** | `2` | `"aaa"` | `2` | `[2, 4)` | `2` | `2 + 2 = 4` | `aa[aa]a` — khớp lần 2 |
| **3** | `4` | `"a"` | `-1` | *(không khớp)* | `2` | **DỪNG** | `aaaa│a` — còn 1 ký tự `< 2` → thoát |

### Diễn tiến con trỏ trực quan

```text
Bước 1: fromIndex = 0
  index:   0   1   2   3   4
  text :   a   a   a   a   a
           ^
           [a  a]              -> foundIndex = 0, count = 1, nextFromIndex = 0 + 2 = 2

Bước 2: fromIndex = 2
  index:   0   1   2   3   4
  text :   a   a   a   a   a
                   ^
                   [a  a]      -> foundIndex = 2, count = 2, nextFromIndex = 2 + 2 = 4

Bước 3: fromIndex = 4
  index:   0   1   2   3   4
  text :   a   a   a   a   a
                           ^
                           a   -> foundIndex = -1 -> DỪNG, trả về count = 2
```

---

## 3. So sánh Không chồng lấn vs. Chồng lấn

| Chế độ | Công thức cập nhật `fromIndex` | Các vị trí `foundIndex` với `("aaaaa", "aa")` | Kết quả |
| :--- | :--- | :--- | :---: |
| **Không chồng lấn** *(yêu cầu)* | `fromIndex = foundIndex + query.length()` (`+ 2`) | `0` (`[0,2)`), `2` (`[2,4)`) | **`2`** |
| **Chồng lấn** *(đối chiếu)* | `fromIndex = foundIndex + 1` | `0` (`[0,2)`), `1` (`[1,3)`), `2` (`[2,4)`), `3` (`[3,5)`) | `4` |

---

## 4. Trace bổ sung: trường hợp `foundIndex > fromIndex` (`'aba'` trong `'abababa'` → `2`)

Trường hợp này minh họa hai điểm quan trọng:
1. `foundIndex` có thể **lớn hơn** `fromIndex` khi có ký tự không khớp nằm chen giữa.
2. Khi `nextFromIndex == text.length()`, `String.indexOf(query, text.length())` trả về `-1` an toàn mà không ném `IndexOutOfBoundsException`.

| Bước | `fromIndex` | Phần còn lại | `foundIndex` | Đoạn khớp | `count` | `nextFromIndex` | Minh họa trên `text` |
| :---: | :---: | :---: | :---: | :---: | :---: | :---: | :--- |
| **1** | `0` | `"abababa"` | `0` | `[0, 3)` | `1` | `0 + 3 = 3` | `[aba]baba` |
| **2** | `3` | `"baba"` | `4` | `[4, 7)` | `2` | `4 + 3 = 7` | `abab[aba]` *(bỏ qua `'b'` ở index 3)* |
| **3** | `7` | `""` | `-1` | *(không khớp)* | `2` | **DỪNG** | Hết chuỗi (`fromIndex == len`) → trả về `2` |

---

## 5. Độ phức tạp thuật toán

* **Thời gian:** Với $n = \text{text.length()}$ và $m = \text{query.length()}$, gọi `String.indexOf` lặp trên các đoạn không chồng lấn có độ phức tạp trường hợp xấu nhất là $O(n \cdot m)$ (thực tế trên văn bản thông thường gần $O(n)$).
* **Không gian phụ:** $O(1)$ cho `countNonOverlapping(text, query)` (chỉ dùng các biến nguyên `count`, `fromIndex`, `foundIndex`, `queryLength`); $O(k)$ cho `countWithTrace` với $k \le \lfloor n / m \rfloor + 1$ là số bước trace được lưu.
