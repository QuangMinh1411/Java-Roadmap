# Ghi Chú Bài Giảng: Chương 7 – Chuỗi, Xử Lý Ngôn Ngữ Tự Nhiên & Biểu Thức Chính Quy (Strings, NLP and Regex: Generative AI Foundations)

> **Tài liệu nguồn:** *Java for Programmers with Generative AI, Fifth Edition* (Paul Deitel & Harvey Deitel) – Chương 7 (Mục 7.1 đến 7.10).
> **Lưu ý từ giảng viên:** Tài liệu này phân tách rõ ràng giữa **Nội dung cốt lõi từ giáo trình** (có dẫn chiếu mục cụ thể) và **Kiến thức bổ sung/Code minh họa mở rộng** (được biên soạn thêm nhằm giúp sinh viên thực hành, do một số đoạn mã trong bản trích xuất của giáo trình bị cắt khuyết).

---

## 1. Mục tiêu học tập và Kiến thức tiên quyết

### 1.1. Mục tiêu học tập (Objectives – Giáo trình, phần mở đầu Chương 7)
Sau khi hoàn thành chương này, sinh viên có khả năng:
* Tạo và thao tác với các đối tượng chuỗi ký tự bất biến (immutable character-string objects) của lớp `String`.
* Tạo và thao tác với các đối tượng chuỗi ký tự có thể thay đổi (mutable character-string objects) của lớp `StringBuilder`.
* Kiểm tra các thuộc tính khác nhau của ký tự bằng các phương thức tĩnh (static methods) của lớp `Character`.
* Phân tách chuỗi thành các đơn vị nhỏ hơn (tokenizing `String`s).
* Nắm bắt khái niệm nhập môn về Xử lý ngôn ngữ tự nhiên (Natural Language Processing - NLP) – nền tảng cốt lõi của AI tạo sinh (Generative AI).
* Áp dụng Biểu thức chính quy (Regular Expressions - Regex) để nhận diện mẫu (pattern matching), xác thực dữ liệu (data validation), biến đổi và trích xuất văn bản nhằm chuẩn bị dữ liệu huấn luyện các mô hình ngôn ngữ (language models).
* Hiểu cách ứng dụng mã hóa khóa bí mật (private-key cryptography) với thuật toán AES (Advanced Encryption Standard) thông qua chuỗi ký tự mã hóa (Mục 7.9).

### 1.2. Kiến thức tiên quyết (Prerequisites)
* **[Giáo trình – Mục 2.8, 3, 4, 5, 6]:** Nắm vững kiểu dữ liệu nguyên thủy (primitive types) như `char`, `int`; kiểu tham chiếu (reference types); cấu trúc điều khiển vòng lặp (`for`, `enhanced for`); cách gọi phương thức và sử dụng mảng một chiều (arrays).
* **[Giáo trình – Mục 6.12]:** Hiểu cơ chế bắt và xử lý ngoại lệ cơ bản với khối lệnh `try ... catch` (đặc biệt là các ngoại lệ vượt quá giới hạn chỉ số như `IndexOutOfBoundsException`).

---

## 2. Các khái niệm quan trọng và Định nghĩa chính xác

* **Hằng ký tự (Character literal) [Giáo trình – Mục 7.2]:** Là một giá trị số nguyên (integer value) được biểu diễn dưới dạng một ký tự đặt trong cặp dấu nháy đơn (ví dụ: `'z'` đại diện cho giá trị nguyên của chữ cái z, `'\t'` đại diện cho ký tự tab).
* **Tính bất biến của `String` (Immutability) [Giáo trình – Mục 7.3, 7.3.6, 7.10]:** Các đối tượng thuộc lớp `String` không thể bị thay đổi nội dung sau khi được khởi tạo. Mọi thao tác có vẻ như đang sửa đổi nội dung của một `String` thực chất đều sao chép nội dung đó, thực hiện chỉnh sửa trên bản sao và trả về một đối tượng `String` mới chứa kết quả.
* **Lớp `StringBuilder` [Giáo trình – Mục 7.4]:** Là lớp dùng để tạo và thao tác với các thông tin chuỗi động có thể thay đổi được (mutable). Mỗi đối tượng `StringBuilder` có khả năng tự động mở rộng sức chứa (capacity) để đáp ứng việc thêm bớt ký tự.
* **Phân tách chuỗi (Tokenizing `String`s) [Giáo trình – Mục 7.6]:** Quá trình chia nhỏ một chuỗi văn bản thành các phần tử có nghĩa gọi là các thẻ/từ tố (tokens), thường được phân cách bởi các ký tự phân tách (delimiters) như khoảng trắng, dấu phẩy hoặc các biểu thức chính quy.
* **Xử lý ngôn ngữ tự nhiên (Natural Language Processing - NLP) [Giáo trình – Mục 7.1, 7.7]:** Một nhánh quan trọng của khoa học dữ liệu và trí tuệ nhân tạo (AI), giúp máy tính hiểu, phân tích và xử lý ngôn ngữ tự nhiên của con người. Đây là nền tảng gốc rễ giúp các mô hình ngôn ngữ lớn (Large Language Models - LLMs) như ChatGPT, Gemini, Claude hiểu câu lệnh (prompts) và tạo ra phản hồi giống con người.
* **Biểu thức chính quy (Regular Expression - Regex) [Giáo trình – Mục 7.8]:** Một chuỗi ký tự đặc biệt định nghĩa một mẫu tìm kiếm (search pattern), được sử dụng để so khớp toàn bộ chuỗi, thay thế chuỗi con hoặc trích xuất dữ liệu từ văn bản.
* **Siêu ký tự (Metacharacters) [Giáo trình – Mục 7.8.1]:** Các ký hiệu đặc biệt trong Regex mang ý nghĩa điều khiển thay vì nghĩa ký tự thông thường, bao gồm: `[] {} () \ * + ^ $ ? . |`.
* **Tiền xử lý / Làm sạch dữ liệu (Data Wrangling / Data Munging) [Giáo trình – Mục 7.8.4]:** Quá trình chuẩn bị, làm sạch và chuyển đổi dữ liệu thô (vốn có thể bị sai định dạng, thừa khoảng trắng hoặc thiếu sót) sang định dạng chuẩn sẵn sàng cho việc phân tích hoặc huấn luyện các mô hình AI/NLP.
* **Mã hóa khóa bí mật (Private-Key / Secret-Key Cryptography) [Giáo trình – High-Level Overview & Mục 7.9]:** Kỹ thuật bảo mật sử dụng cùng một khóa bí mật (secret key) để mã hóa văn bản gốc (plaintext) thành văn bản mã hóa (ciphertext) và giải mã ngược lại (sử dụng thuật toán AES).

---

## 3. Giải thích nguyên lý hoạt động từng bước

### 3.1. Cơ chế xử lý chuỗi bất biến (`String`) vs. Chuỗi khả biến (`StringBuilder`) [Giáo trình – Mục 7.3.6, 7.4, 7.10]
1. **Khi thao tác trên `String` (ví dụ: `s1.concat(s2)`):**
   * *Bước 1:* JVM đọc nội dung của `s1` và `s2` trong bộ nhớ.
   * *Bước 2:* Cấp phát vùng nhớ mới cho một đối tượng `String` hoàn toàn mới.
   * *Bước 3:* Sao chép toàn bộ ký tự của `s1` và nối tiếp ký tự của `s2` vào đối tượng mới.
   * *Bước 4:* Trả về tham chiếu của đối tượng mới; đối tượng `s1` ban đầu giữ nguyên không đổi.
2. **Khi thao tác trên `StringBuilder` (ví dụ: `append`, `insert`, `setCharAt`, `reverse`):**
   * *Bước 1:* Đối tượng `StringBuilder` duy trì một vùng đệm nội bộ với độ dài hiện tại (`length`) và sức chứa tối đa hiện tại (`capacity`).
   * *Bước 2:* Khi thực hiện `setCharAt(index, char)` hoặc `reverse()`, JVM thay đổi trực tiếp dữ liệu trên vùng đệm hiện tại mà không tạo đối tượng mới.
   * *Bước 3:* Khi dùng `append()`, nếu số lượng ký tự mới vượt quá `capacity`, `StringBuilder` sẽ tự động tăng `capacity` lên và chèn thêm dữ liệu vào cuối vùng đệm.

### 3.2. Quy trình tiền xử lý văn bản (Data Wrangling) cho NLP & Generative AI [Giáo trình – Mục 7.8.4]
Để chuẩn bị một kho ngữ liệu văn bản (`corpus`) phục vụ huấn luyện mô hình ngôn ngữ lớn (LLM), chương trình thực hiện tuần tự các bước sau:
1. **Tiếp nhận ngữ liệu thô (Initial Corpus):** Chuỗi văn bản đa dòng (Text Block `"""..."""`) chứa chữ hoa/thường lẫn lộn, dấu câu và nhiều khoảng trắng dư thừa.
2. **Chuẩn hóa chữ thường (Lowercasing) & Loại bỏ ký tự nhiễu:** Chuyển đổi toàn bộ văn bản về dạng chữ thường và dùng Regex để loại bỏ dấu câu hoặc ký tự không cần thiết.
3. **Chuẩn hóa khoảng trắng (Spacing Normalization):** Dùng Regex (như `\s+`) để thay thế các chuỗi khoảng trắng, tab, xuống dòng liên tiếp bằng một dấu cách duy nhất, đồng thời cắt khoảng trắng hai đầu.
4. **Phân tách từ tố (Tokenization):** Tách chuỗi đã chuẩn hóa thành mảng các từ đơn lẻ (`String[] tokenized`) dựa trên khoảng trắng để đưa vào mô hình phân tích.

### 3.3. Quy trình mã hóa đối xứng AES trong Java [Giáo trình – Mục 7.9]
1. **Tạo khóa bí mật (Key Generation):** Nhận chuỗi hạt giống (seed) từ người dùng để tạo khóa bí mật (`SecretKey`) thông qua lớp `KeyGenerator`.
2. **Khởi tạo bộ mã hóa (Cipher Initialization):** Sử dụng lớp `Cipher` với thuật toán AES ở chế độ mã hóa (`ENCRYPT_MODE`) cùng `SecretKey`.
3. **Mã hóa và định dạng Base64:** Chuyển chuỗi văn bản gốc (`plaintext`) thành mảng byte, thực hiện mã hóa thành mảng byte mật mã (`ciphertext`), sau đó mã hóa Base64 để hiển thị dưới dạng chuỗi ký tự đọc được (như chuỗi tiêu đề của Mục 7.9: `pMa5tfEKwk59dTvC04Ft1IFQz9mEXnkfYXZwxk4ujGE=`).
4. **Giải mã (Decryption):** Đảo ngược quy trình bằng `Cipher` ở chế độ giải mã (`DECRYPT_MODE`) với cùng `SecretKey` để khôi phục văn bản gốc.

---

## 4. Kiến trúc, Bảng và Sơ đồ quan trọng

### 4.1. Sơ đồ phân loại các lớp xử lý văn bản và ứng dụng trong Chương 7 (Mermaid)

```mermaid
graph TD
    A[Chương 7: Xử lý Văn bản & Nền tảng GenAI] --> B[Gói java.lang]
    A --> C[Gói java.util.regex]
    A --> D[Gói javax.crypto - Mục 7.9]

    B --> B1[Lớp String: Chuỗi bất biến]
    B --> B2[Lớp StringBuilder: Chuỗi khả biến]
    B --> B3[Lớp Character: Xử lý ký tự đơn]

    B1 --> E[Ứng dụng NLP & Data Wrangling - Mục 7.7 & 7.8.4]
    C --> C1[Lớp Pattern & Matcher]
    C1 --> E

    E --> E1[Chuẩn hóa khoảng trắng & chữ thường]
    E --> E2[So khớp & Thay thế mẫu]
    E --> E3[Phân tách Token - Tokenization]

    D --> D1[Cipher, KeyGenerator, SecretKey]
    D1 --> D2[Mã hóa AES & Chuỗi Base64]
```

### 4.2. Sơ đồ quy trình chuẩn bị dữ liệu văn bản (Data Wrangling Pipeline) [Dựa trên Mục 7.8.4]

```mermaid
flowchart LR
    Input[Văn bản thô / Corpus] --> Step1[Chuẩn hóa chữ thường & Xóa dấu câu]
    Step1 --> Step2[Chuẩn hóa khoảng trắng với Regex]
    Step2 --> Step3[Phân tách chuỗi / Tokenization]
    Step3 --> Output["Mảng Token: String[]"]
    Output --> AI[Huấn luyện mô hình NLP / LLM]
```

### 4.3. Bảng các lớp ký tự định nghĩa sẵn trong Regex [Giáo trình – Mục 7.8.1]

| Lớp ký tự (Character class) | Ý nghĩa so khớp (Matches) |
| :--- | :--- |
| `\d` | Bất kỳ chữ số nào từ `0` đến `9` (Any digit). |
| `\D` | Bất kỳ ký tự nào **không phải** là chữ số. |
| `\s` | Bất kỳ ký tự khoảng trắng nào như dấu cách, tab, xuống dòng (Any whitespace character). |
| `\S` | Bất kỳ ký tự nào **không phải** là khoảng trắng. |
| `\w` | Bất kỳ ký tự từ (word/alphanumeric character) nào: chữ cái hoa/thường, chữ số hoặc dấu gạch dưới `_`. |
| `\W` | Bất kỳ ký tự nào **không phải** là ký tự từ. |

---

## 5. Ví dụ code có giải thích từng phần và kết quả mong đợi

> **Ghi chú minh bạch từ giảng viên:** Trong tài liệu nguồn được cung cấp, một số đoạn code (như Fig. 7.2, Fig. 7.8, Fig. 7.12, Fig. 7.22) chỉ hiển thị một phần hoặc bị cắt khuyết ở lề phải. Dưới đây, tôi trích xuất nguyên vẹn phần hiển thị từ giáo trình ở **Ví dụ 5.1**, và biên soạn bổ sung **Ví dụ 5.2** (hoàn chỉnh) để các bạn có thể biên dịch và chạy thực tế trên máy tính.

### 5.1. Ví dụ trích xuất từ Giáo trình: Các phương thức của `StringBuilder` (Fig. 7.12 – Mục 7.4.3)
*Phần mã nguồn hiển thị được trong giáo trình:*
```java
// Trích đoạn từ Fig. 7.12: StringBuilder methods charAt, setCharAt, getChars and reverse
// (Giả sử buffer được khởi tạo là "hello there" ở các dòng trên)
for (char character : charArray) {
    System.out.print(character);
}

buffer.setCharAt(0, 'H');
buffer.setCharAt(6, 'T');
System.out.printf("%n%nbuffer = %s", buffer.toString());

buffer.reverse();
System.out.printf("%n%nbuffer = %s%n", buffer.toString());
```
* **Giải thích từng phần (theo Mục 7.4.3):**
  * Vòng lặp `enhanced for` duyệt qua mảng `charArray` (đã được trích xuất từ `buffer` trước đó bằng `getChars`) và in từng ký tự ra màn hình.
  * `buffer.setCharAt(0, 'H')` và `buffer.setCharAt(6, 'T')`: Thay thế trực tiếp ký tự tại vị trí chỉ số `0` thành `'H'` và vị trí `6` thành `'T'` ngay trên đối tượng `buffer` mà không tạo đối tượng mới.
  * `buffer.reverse()`: Đảo ngược toàn bộ thứ tự các ký tự hiện có trong đối tượng `StringBuilder`.
* **Kết quả mong đợi (hiển thị trong hình minh họa Fig. 7.12 của giáo trình):**
  ```text
  buffer = hello there
  Character at 0: h
  Character at 4: o
  The characters are: hello there

  buffer = Hello There

  buffer = erehT olleH
  ```

### 5.2. Ví dụ bổ sung hoàn chỉnh: Quy trình Data Wrangling cho NLP với `String` và Regex
*(Code do giảng viên biên soạn dựa trên nguyên lý của Fig. 7.22 – Mục 7.8.4 để sinh viên chạy thực hành)*

```java
import java.util.Arrays;

public class TextWranglingDemo {
    public static void main(String[] args) {
        // 1. Khởi tạo ngữ liệu thô (Text Block) chứa khoảng trắng thừa và dấu câu
        String rawCorpus = """
            In   Java,   int values are   32 bits (4 bytes)!
            NLP   and   Regex   prepare   text   for   Generative AI.
            """;

        // 2. Chuyển về chữ thường và loại bỏ dấu câu bằng Regex
        String cleaned = rawCorpus.toLowerCase().replaceAll("[^a-z0-9\\s]", "");

        // 3. Chuẩn hóa nhiều khoảng trắng liên tiếp (\s+) thành 1 dấu cách và cắt 2 đầu
        String spacingNormalized = cleaned.replaceAll("\\s+", " ").trim();

        // 4. Phân tách chuỗi thành các từ tố (Tokenization)
        String[] tokens = spacingNormalized.split(" ");

        System.out.println("Chuỗi sau làm sạch: " + spacingNormalized);
        System.out.println("Mảng Tokens: " + Arrays.toString(tokens));
    }
}
```
* **Giải thích từng phần:**
  * `.toLowerCase()`: Đưa toàn bộ văn bản về dạng chuẩn chữ thường để tránh việc máy tính coi `"Java"` và `"java"` là hai từ khác nhau.
  * `.replaceAll("[^a-z0-9\\s]", "")`: Dùng lớp ký tự phủ định `[^...]` trong Regex để xóa bỏ mọi ký tự không phải chữ cái thường, chữ số hoặc khoảng trắng (ví dụ: dấu phẩy, dấu ngoặc, dấu chấm than).
  * `.replaceAll("\\s+", " ").trim()`: Gom cụm một hoặc nhiều ký tự khoảng trắng/xuống dòng (`\s+`) thành một dấu cách chuẩn, sau đó dùng `trim()` xóa khoảng trắng thừa ở đầu và cuối chuỗi.
  * `.split(" ")`: Cắt chuỗi tại các dấu cách để thu về mảng các token.
* **Kết quả mong đợi:**
  ```text
  Chuỗi sau làm sạch: in java int values are 32 bits 4 bytes nlp and regex prepare text for generative ai
  Mảng Tokens: [in, java, int, values, are, 32, bits, 4, bytes, nlp, and, regex, prepare, text, for, generative, ai]
  ```

---

## 6. Các lỗi phổ biến và cách tránh

1. **Hiểu nhầm về tính bất biến của `String` [Giáo trình – Mục 7.3.6, 7.10]:**
   * *Lỗi:* Gọi `s1.concat(s2)` hoặc `s1.toUpperCase()` nhưng không gán kết quả trả về cho một biến, dẫn đến việc giá trị của `s1` vẫn giữ nguyên như cũ.
   * *Cách tránh:* Luôn gán kết quả của các phương thức biến đổi `String` vào một biến mới hoặc gán đè lại chính biến đó (ví dụ: `s1 = s1.concat(s2);`).
2. **Truy cập ngoài phạm vi chỉ số chuỗi (`IndexOutOfBoundsException`) [Giáo trình – Mục 7.3.5, 7.4.5]:**
   * *Lỗi:* Truyền chỉ số âm (`< 0`) hoặc chỉ số lớn hơn hoặc bằng độ dài chuỗi (`>= length()`) vào các phương thức như `charAt()`, `substring()`, hoặc `insert()` của `StringBuilder`.
   * *Cách tránh:* Luôn kiểm tra điều kiện biên `0 <= index < str.length()` trước khi truy xuất, hoặc sử dụng khối `try ... catch` để bắt ngoại lệ `IndexOutOfBoundsException`.
3. **Quên thoát ký tự gạch chéo ngược (`\`) trong chuỗi Regex của Java [Kiến thức bổ sung]:**
   * *Lỗi:* Viết `"\d"` hoặc `"\s"` trực tiếp trong chuỗi Java gây ra lỗi biên dịch (compile-time error) vì trình biên dịch Java hiểu `\` là ký tự bắt đầu một escape sequence (như `\n`, `\t`).
   * *Cách tránh:* Luôn dùng hai dấu gạch chéo ngược `"\\d"`, `"\\s"`, `"\\w"` khi viết biểu thức chính quy trong mã nguồn Java.
4. **Cộng chuỗi bằng toán tử `+` trong vòng lặp lớn [Giáo trình – Mục 7.4.4, Generative AI Exercise 1]:**
   * *Lỗi:* Sử dụng `+` để nối chuỗi hàng nghìn lần trong vòng lặp gây lãng phí bộ nhớ và giảm hiệu năng nghiêm trọng do liên tục tạo ra các đối tượng `String` trung gian.
   * *Cách tránh:* Sử dụng lớp `StringBuilder` với phương thức `append()` để nối chuỗi hiệu quả trên cùng một vùng đệm bộ nhớ, sau đó gọi `.toString()` ở bước cuối cùng.
5. **Bỏ qua ngoại lệ bắt buộc khi dùng API Mã hóa (Cryptography API) [Giáo trình – Mục 7.9]:**
   * *Lỗi:* Gọi các phương thức của `Cipher` hoặc `KeyGenerator` mà không xử lý ngoại lệ.
   * *Cách tránh:* Các phương thức mật mã học trong Java ném ra các ngoại lệ kiểm tra (checked exceptions), bắt buộc phải đặt trong khối `try ... catch` hoặc khai báo `throws` (chi tiết xem thêm ở Chương 10).

---

## 7. So sánh các công nghệ và phương pháp liên quan

| Tiêu chí so sánh | Lớp `String` (Mục 7.3) | Lớp `StringBuilder` (Mục 7.4) |
| :--- | :--- | :--- |
| **Tính chất dữ liệu** | **Bất biến (Immutable):** Không thể thay đổi nội dung sau khi tạo. | **Khả biến (Mutable):** Cho phép sửa, chèn, xóa, đảo ngược trực tiếp trên vùng đệm. |
| **Quản lý bộ nhớ** | Mỗi lần chỉnh sửa sẽ tạo ra một đối tượng mới trong bộ nhớ. | Sử dụng chung một vùng đệm nội bộ, tự động tăng `capacity` khi cần thiết. |
| **Hiệu năng nối chuỗi** | Chậm nếu nối chuỗi nhiều lần (đặc biệt trong vòng lặp). | Rất nhanh và tiết kiệm bộ nhớ khi thao tác nối/chèn/xóa liên tục. |
| **Trường hợp sử dụng** | Lưu trữ hằng chuỗi, khóa tra cứu, dữ liệu ít thay đổi, truyền tham số an toàn. | Xây dựng chuỗi động, xử lý văn bản lớn, ghép nối dữ liệu trong vòng lặp. |

| Phương pháp xử lý chuỗi | `String.matches(regex)` (Mục 7.8.1) | `Pattern` và `Matcher` (Mục 7.8.3) |
| :--- | :--- | :--- |
| **Phạm vi so khớp** | Kiểm tra xem **toàn bộ** chuỗi có khớp với mẫu Regex hay không. | Tìm kiếm nhiều lần (multiple matches) các chuỗi con khớp mẫu bên trong một văn bản lớn. |
| **Hiệu năng tái sử dụng** | Biên dịch lại biểu thức chính quy mỗi lần gọi phương thức. | Biên dịch mẫu Regex một lần thành đối tượng `Pattern` và tái sử dụng nhiều lần với `Matcher` (tối ưu hơn). |

---

## 8. 10 Câu hỏi ôn tập kèm đáp án

1. **Câu hỏi:** Tại sao nói các đối tượng của lớp `String` trong Java là bất biến (immutable)? Điều gì xảy ra khi ta gọi phương thức `concat()` trên một đối tượng `String`?
   * **Đáp án:** Vì nội dung của đối tượng `String` không thể bị thay đổi sau khi khởi tạo. Khi gọi `concat()`, JVM sẽ tạo ra một đối tượng `String` mới chứa nội dung đã ghép nối và trả về tham chiếu của đối tượng mới đó, trong khi đối tượng `String` gốc vẫn giữ nguyên giá trị ban đầu (Mục 7.3.6, 7.10).
2. **Câu hỏi:** Sự khác biệt cơ bản nhất giữa `String` và `StringBuilder` là gì?
   * **Đáp án:** `String` là chuỗi bất biến (immutable), còn `StringBuilder` là chuỗi có thể thay đổi nội dung trực tiếp trong bộ nhớ (mutable) thông qua các phương thức như `append()`, `insert()`, `setCharAt()`, `reverse()` (Mục 7.3, 7.4).
3. **Câu hỏi:** Ngoại lệ nào sẽ được ném ra nếu chương trình cố gắng truy cập một ký tự tại vị trí chỉ số âm hoặc vượt quá độ dài của một `String` hay `StringBuilder`?
   * **Đáp án:** Ngoại lệ `IndexOutOfBoundsException` (Mục 7.3.5, 7.4.5).
4. **Câu hỏi:** Phương thức nào của lớp `StringBuilder` dùng để đảo ngược toàn bộ thứ tự các ký tự trong vùng đệm?
   * **Đáp án:** Phương thức `reverse()` (Mục 7.4.3).
5. **Câu hỏi:** Lớp `Character` thuộc gói (package) nào và các phương thức kiểm tra ký tự của nó (như kiểm tra chữ số, chữ cái) được gọi theo cách nào?
   * **Đáp án:** Lớp `Character` thuộc gói `java.lang` và các phương thức của nó là phương thức tĩnh (`static` methods), được gọi trực tiếp thông qua tên lớp `Character` (Mục 7.1, 7.5).
6. **Câu hỏi:** Tokenizing (phân tách chuỗi) là gì và nó có vai trò như thế nào trong Xử lý ngôn ngữ tự nhiên (NLP)?
   * **Đáp án:** Tokenizing là quá trình chia nhỏ một chuỗi văn bản thành các đơn vị nhỏ hơn gọi là token (thường là các từ). Trong NLP và Data Wrangling, đây là bước thiết yếu để tách câu văn thành danh sách các từ riêng lẻ phục vụ phân tích hoặc huấn luyện mô hình ngôn ngữ (Mục 7.6, 7.8.4).
7. **Câu hỏi:** Trong Biểu thức chính quy (Regex), các ký hiệu như `[]`, `{}`, `()`, `\`, `*`, `+`, `^`, `$`, `?`, `.`, `|` được gọi chung là gì?
   * **Đáp án:** Siêu ký tự (Metacharacters) (Mục 7.8.1).
8. **Câu hỏi:** Kể tên và nêu ý nghĩa của 3 lớp ký tự (character classes) bắt đầu bằng dấu `\` trong Regex được trình bày ở Mục 7.8.1.
   * **Đáp án:** `\d` khớp với bất kỳ chữ số nào (0–9); `\s` khớp với bất kỳ ký tự khoảng trắng nào (dấu cách, tab, xuống dòng); `\w` khớp với bất kỳ ký tự từ nào (chữ cái hoa/thường, chữ số hoặc dấu gạch dưới) (Mục 7.8.1).
9. **Câu hỏi:** Theo Mục 7.8.4, các nhà khoa học dữ liệu (data scientists) thường dành khoảng bao nhiêu phần trăm thời gian cho việc chuẩn bị/làm sạch dữ liệu (data wrangling) trước khi phân tích?
   * **Đáp án:** Lên đến 80% thời gian của họ (Mục 7.8.4).
10. **Câu hỏi:** Chuỗi ký tự lạ `pMa5tfEKwk59dTvC04Ft1IFQz9mEXnkfYXZwxk4ujGE=` ở tiêu đề Mục 7.9 thực chất là gì và được tạo ra bằng thuật toán mật mã nào?
    * **Đáp án:** Đó là một chuỗi văn bản đã được mã hóa (ciphertext) hiển thị dưới dạng Base64, được tạo ra bằng kỹ thuật mã hóa khóa bí mật (private-key cryptography) sử dụng thuật toán AES (Advanced Encryption Standard) (Mục 7.9).

---

## 9. 5 Bài tập thực hành tăng dần độ khó

* **Bài 1 (Mức độ Dễ – Thao tác cơ bản với `String`):**
  Viết chương trình nhập vào một câu bất kỳ từ bàn phím. In ra độ dài của câu, ký tự đầu tiên, ký tự cuối cùng, toàn bộ câu ở dạng chữ in hoa và kiểm tra xem câu đó có chứa từ `"Java"` hay không.
* **Bài 2 (Mức độ Trung bình – Thao tác với `StringBuilder`):**
  Viết chương trình nhận một chuỗi từ người dùng, sử dụng `StringBuilder` để loại bỏ toàn bộ nguyên âm (`a, e, i, o, u` không phân biệt hoa thường) khỏi chuỗi, sau đó đảo ngược chuỗi kết quả bằng phương thức `reverse()` và in ra màn hình.
* **Bài 3 (Mức độ Trung bình Khá – Phân tích ký tự với lớp `Character`):**
  Viết một phương thức nhận vào một chuỗi mật khẩu và dùng các phương thức tĩnh của lớp `Character` (như `isUpperCase`, `isLowerCase`, `isDigit`, `isWhitespace`) để đếm số lượng chữ hoa, chữ thường, chữ số, khoảng trắng và ký tự đặc biệt có trong mật khẩu đó.
* **Bài 4 (Mức độ Khá – Xác thực dữ liệu với Regular Expressions):**
  Viết chương trình yêu cầu người dùng nhập vào mã sinh viên và số điện thoại. Sử dụng phương thức `matches()` với biểu thức chính quy để kiểm tra:
  * Mã sinh viên phải bắt đầu bằng 2 chữ cái in hoa, theo sau là đúng 6 chữ số (ví dụ: `IT202601`).
  * Số điện thoại phải bắt đầu bằng số `0` và có tổng cộng 10 chữ số.
* **Bài 5 (Mức độ Nâng cao – Tiền xử lý ngữ liệu NLP & Thống kê tần suất từ):**
  Cho một đoạn văn bản đa dòng (Text Block) chứa nhiều dấu câu, chữ hoa/thường lẫn lộn và khoảng trắng dư thừa. Hãy áp dụng quy trình Data Wrangling (Mục 7.8.4) để làm sạch văn bản, tách thành mảng các token, và sử dụng `ArrayList` (kiến thức Chương 6) để đếm xem mỗi từ xuất hiện bao nhiêu lần trong đoạn văn.

---

## 10. Mini Project: Bộ Tiền Xử Lý & Bảo Vệ Dữ Liệu Văn Bản Cho Pipeline AI (AI Text Sanitizer & Tokenizer)

### 10.1. Bối cảnh & Yêu cầu bài toán
Trước khi gửi dữ liệu văn bản của người dùng lên các mô hình ngôn ngữ lớn (Generative AI / LLM) để phân tích cảm xúc hoặc tóm tắt, hệ thống doanh nghiệp cần thực hiện hai nhiệm vụ sống còn:
1. **Làm sạch & Chuẩn hóa (Data Wrangling – Mục 7.8.4):** Loại bỏ khoảng trắng thừa, chuẩn hóa chữ thường và tách thành danh sách token sạch.
2. **Ẩn danh thông tin nhạy cảm (PII Redaction – Gợi ý từ Bài tập GenAI số 3, Mục 7.8.4):** Tự động phát hiện và che giấu các thông tin nhận dạng cá nhân (Personally Identifiable Information - PII) như địa chỉ email và số điện thoại bằng Regex trước khi dữ liệu rời khỏi hệ thống.

### 10.2. Kiến trúc hệ thống (Mermaid)

```mermaid
flowchart TD
    Raw[Văn bản đầu vào thô của khách hàng] --> Redact[Bước 1: Che giấu PII bằng Regex replaceAll]
    Redact --> Clean[Bước 2: Chuẩn hóa chữ thường & Xóa nhiễu]
    Clean --> NormSpace[Bước 3: Chuẩn hóa khoảng trắng \\s+]
    NormSpace --> Tokenize[Bước 4: Phân tách Token - split]
    Tokenize --> Report[Bước 5: Xuất báo cáo thống kê & Mảng Token sạch]
```

### 10.3. Khung sườn gợi ý triển khai (Java)
*(Sinh viên hoàn thiện phần biểu thức chính quy trong các phương thức `redactPII` và `cleanAndTokenize`)*

```java
import java.util.Arrays;

public class AITextSanitizer {
    public static void main(String[] args) {
        String customerFeedback = """
            Khách hàng Nguyễn Văn A (email: nguyenvana@example.com, SĐT: 0912345678)
            phản hồi:   Sản phẩm   RẤT   tốt!!   Liên hệ lại qua   support@company.vn.
            """;

        System.out.println("--- 1. VĂN BẢN GỐC ---");
        System.out.println(customerFeedback);

        String safeText = redactPII(customerFeedback);
        System.out.println("--- 2. SAU KHI CHE GIẤU THÔNG TIN CÁ NHÂN (PII) ---");
        System.out.println(safeText);

        String[] tokens = cleanAndTokenize(safeText);
        System.out.println("--- 3. DANH SÁCH TOKEN SẴN SÀNG CHO MÔ HÌNH AI ---");
        System.out.println("Tổng số token: " + tokens.length);
        System.out.println(Arrays.toString(tokens));
    }

    // Nhiệm vụ 1: Dùng Regex thay thế Email thành <EMAIL> và SĐT 10 số thành <PHONE>
    public static String redactPII(String text) {
        // Gợi ý: Sử dụng phương thức replaceAll của lớp String
        String noEmail = text.replaceAll("[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}", "<EMAIL>");
        String noPhone = noEmail.replaceAll("\\b0\\d{9}\\b", "<PHONE>");
        return noPhone;
    }

    // Nhiệm vụ 2: Chuẩn hóa khoảng trắng và tách thành mảng Token
    public static String[] cleanAndTokenize(String text) {
        // Loại bỏ dấu câu cơ bản nhưng giữ lại cặp ngoặc nhọn < > của thẻ ẩn danh
        String cleaned = text.toLowerCase().replaceAll("[,.:!()]", " ");
        String normalized = cleaned.replaceAll("\\s+", " ").trim();
        return normalized.split(" ");
    }
}
```

### 10.4. Tiêu chí đánh giá Mini Project
* **Độ chính xác của Regex (40%):** Nhận diện đúng định dạng email và số điện thoại mà không làm hỏng các từ xung quanh.
* **Chất lượng Data Wrangling (30%):** Không còn khoảng trắng thừa ở đầu/cuối hoặc khoảng trắng kép giữa các từ; mảng token không chứa phần tử rỗng (`""`).
* **Tối ưu hiệu năng & Xử lý ngoại lệ (20%):** Xử lý an toàn khi chuỗi đầu vào bị `null` hoặc rỗng; sử dụng `StringBuilder` nếu cần ghép nối báo cáo chi tiết.
* **Mở rộng nâng cao (10% – Tùy chọn):** Tích hợp thêm bước mã hóa chuỗi chứa PII gốc bằng thuật toán AES (tham khảo Mục 7.9) để lưu trữ an toàn vào nhật ký hệ thống (audit log).