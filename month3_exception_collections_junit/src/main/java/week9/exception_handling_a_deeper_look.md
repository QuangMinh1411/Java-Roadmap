# Ghi Chú Bài Giảng: Chương 10 – Xử Lý Ngoại Lệ Chuyên Sâu (Exception Handling: A Deeper Look)

> **Tài liệu nguồn:** *Java for Programmers with Generative AI, Fifth Edition* (Paul Deitel & Harvey Deitel) – Chương 10 (Mục 10.1 đến 10.14).
> **Lưu ý từ giảng viên:** Trong bản trích xuất nguồn được cung cấp, phần lớn nội dung chi tiết của Chương 10 chỉ hiển thị ở phần **Tổng quan Chương (High-Level Overview)**, phần **Dẫn chiếu từ Mục 7.9** (về yêu cầu *catch or declare* ở Mục 10.4), và tiêu đề **Mục 10.14 Wrap-Up**. Do đó, tài liệu này tuân thủ nghiêm ngặt nguyên tắc minh bạch: **chỉ trích dẫn những chủ đề thực sự xuất hiện trong giáo trình nguồn** và đánh dấu rõ ràng các phần **\[Kiến thức bổ sung của giảng viên\]** (định nghĩa kỹ thuật chuẩn Java, sơ đồ kiến trúc, code minh họa hoàn chỉnh và bài tập) để sinh viên có thể học và thực hành trọn vẹn.

## 1. Mục tiêu học tập và Kiến thức tiên quyết

### 1.1. Mục tiêu học tập (Objectives – Tổng hợp từ Phần Tổng quan Chương 10 trong giáo trình)

Sau khi hoàn thành chương này, sinh viên có khả năng:

* Hiểu tầm quan trọng của xử lý ngoại lệ (exception handling) trong việc xây dựng các ứng dụng **trọng yếu trong kinh doanh (business-critical)** (như thương mại điện tử Amazon/eBay/Shopify, CRM như Salesforce/HubSpot) và các ứng dụng **sống còn/trọng yếu (mission-critical)** (như hệ thống kiểm soát không lưu, thiết bị hỗ trợ sự sống trong bệnh viện, hệ thống điều phối khẩn cấp, hệ thống quân sự).

* Nắm vững cách sử dụng khối lệnh `try` để bắt và xử lý ngoại lệ (catching and handling exceptions) khi chương trình gặp sự cố.

* Hiểu hệ thống phân cấp `Throwable` (`Throwable` hierarchy) trong Java, phân biệt rõ ngoại lệ kiểm tra (checked exceptions) và ngoại lệ không kiểm tra (unchecked exceptions).

* Áp dụng quy tắc "bắt hoặc khai báo" (*catch or declare* requirement – dẫn chiếu từ Mục 7.9 sang Mục 10.4).

* Sử dụng kỹ thuật xâu chuỗi ngoại lệ (chained exceptions), tạo lớp ngoại lệ tùy chỉnh (custom exceptions), và bắt nhiều ngoại lệ với một khối `catch` duy nhất (multi-catch).

* Hiểu và áp dụng tiền điều kiện (preconditions), hậu điều kiện (postconditions) và câu lệnh khẳng định (assertions).

* Sử dụng câu lệnh **`try`-with-resources** để tự động giải phóng tài nguyên (như tệp tin, kết nối mạng, kết nối cơ sở dữ liệu) nhằm ngăn chặn rò rỉ tài nguyên (resource leaks).

### 1.2. Kiến thức tiên quyết (Prerequisites)

* **\[Giáo trình – Mục 6.12\]:** Đã nắm vững cơ chế bắt và xử lý ngoại lệ cơ bản với khối lệnh `try ... catch`.

* **\[Giáo trình – Mục 7.9\]:** Đã tiếp xúc với tình huống thực tế bắt buộc phải đặt mã nguồn trong khối `try ... catch` khi sử dụng các API mật mã học (Cryptography API).

* **\[Giáo trình – Chương 8 & 9\]:** Nắm vững lập trình hướng đối tượng (OOP), đặc biệt là kế thừa (inheritance), lớp trừu tượng và giao diện (interfaces) để hiểu hệ thống phân cấp lớp ngoại lệ và tạo lớp ngoại lệ tùy chỉnh.

## 2. Các khái niệm quan trọng và Định nghĩa chính xác

* **Ứng dụng trọng yếu trong kinh doanh (Business-Critical Applications) \[Giáo trình – Tổng quan Chương 10\]:** Các hệ thống phần mềm mà nếu xảy ra lỗi có thể làm gián đoạn hoạt động của công ty và gây tổn thất tài chính (ví dụ: nền tảng thương mại điện tử, phần mềm CRM).

* **Ứng dụng sống còn (Mission-Critical Applications) \[Giáo trình – Tổng quan Chương 10\]:** Các hệ thống mà nếu thất bại có thể dẫn đến tổn thất tài chính cực lớn, thương tích hoặc thậm chí thiệt hại về tính mạng con người (ví dụ: kiểm soát không lưu, thiết bị y tế hỗ trợ sự sống, hệ thống quân sự).

* **Yêu cầu "Bắt hoặc Khai báo" (Catch or Declare Requirement) \[Giáo trình – Mục 7.9 & 10.4\]:** Quy tắc bắt buộc của trình biên dịch Java đối với các ngoại lệ kiểm tra (checked exceptions): một phương thức có khả năng ném ra ngoại lệ kiểm tra phải đặt đoạn mã đó trong khối `try ... catch` để xử lý (*catch*), hoặc khai báo nó trong mệnh đề `throws` ở tiêu đề phương thức (*declare*).

* **Hệ thống phân cấp `Throwable` (`Throwable` Hierarchy) \[Kiến thức bổ sung dựa trên đề mục giáo trình\]:** Trong Java, mọi lỗi và ngoại lệ đều kế thừa từ lớp gốc `java.lang.Throwable`. Lớp này có hai nhánh con trực tiếp là `Error` (lỗi nghiêm trọng ở mức JVM mà ứng dụng thường không nên bắt) và `Exception` (các sự cố có thể xử lý được).

* **Ngoại lệ kiểm tra (Checked Exceptions) vs. Ngoại lệ không kiểm tra (Unchecked Exceptions) \[Kiến thức bổ sung dựa trên đề mục giáo trình\]:**
  * *Checked exceptions:* Các lớp kế thừa từ `Exception` (nhưng **không** kế thừa từ `RuntimeException`), ví dụ `IOException`. Trình biên dịch bắt buộc phải xử lý (*catch or declare*).
  * *Unchecked exceptions:* Các lớp kế thừa từ `RuntimeException` (như `NullPointerException`, `IndexOutOfBoundsException`, `IllegalArgumentException`) hoặc `Error`. Trình biên dịch không bắt buộc phải xử lý tường minh.

* **Câu lệnh `try`-with-resources \[Giáo trình – Tổng quan Chương 10\]:** Dạng nâng cao của câu lệnh `try` giúp tự động đóng/giải phóng các tài nguyên (như tệp tin, kết nối mạng, kết nối cơ sở dữ liệu) khi khối `try` kết thúc (dù bình thường hay có ngoại lệ xảy ra), giúp ngăn ngừa **rò rỉ tài nguyên (resource leaks)**.

* **Ngoại lệ xâu chuỗi (Chained Exceptions) \[Kiến thức bổ sung dựa trên đề mục giáo trình\]:** Kỹ thuật ném một ngoại lệ mới trong khi vẫn giữ lại nguyên nhân gốc rễ (ngoại lệ ban đầu - cause) bên trong nó, giúp lập trình viên dễ dàng truy vết nguồn gốc lỗi khi gỡ lỗi (debugging).

* **Tiền điều kiện, Hậu điều kiện & Khẳng định (Preconditions, Postconditions & Assertions) \[Kiến thức bổ sung dựa trên đề mục giáo trình\]:**
  * *Precondition:* Điều kiện phải đúng trước khi một phương thức bắt đầu thực thi.
  * *Postcondition:* Điều kiện phải đúng sau khi một phương thức thực thi xong.
  * *Assertion (`assert`):* Câu lệnh kiểm tra một giả định logic trong quá trình phát triển và kiểm thử; nếu điều kiện sai (`false`), chương trình ném ra `AssertionError`.

## 3. Giải thích nguyên lý hoạt động từng bước

### 3.1. Cơ chế xử lý ngoại lệ với `try ... catch ... finally` \[Kiến thức bổ sung\]

1. **Bước 1 – Thực thi khối `try`:** JVM bắt đầu thực thi các câu lệnh bên trong khối `try`.

2. **Bước 2 – Phát sinh ngoại lệ:** Nếu một câu lệnh gặp lỗi (ví dụ: chia cho `0`, đọc tệp không tồn tại), JVM tạo ra một đối tượng ngoại lệ mô tả sự cố và dừng ngay các câu lệnh còn lại trong khối `try`.

3. **Bước 3 – Tìm kiếm khối `catch` phù hợp:** JVM duyệt tuần tự các khối `catch` từ trên xuống dưới để tìm khối có kiểu tham số khớp với đối tượng ngoại lệ (hoặc là lớp cha của nó).

4. **Bước 4 – Xử lý ngoại lệ:** Nếu tìm thấy khối `catch` phù hợp, mã xử lý bên trong khối đó được thực thi.

5. **Bước 5 – Thực thi khối `finally` (nếu có):** Dù có ngoại lệ xảy ra hay không (và dù ngoại lệ có được bắt hay không), khối `finally` vẫn luôn được thực thi để dọn dẹp tài nguyên trước khi chương trình đi tiếp hoặc kết thúc phương thức.

### 3.2. Nguyên lý hoạt động của `try`-with-resources \[Dựa trên Tổng quan Chương 10\]

1. Khai báo và khởi tạo một hoặc nhiều tài nguyên (đối tượng của lớp cài đặt giao diện `AutoCloseable`) ngay bên trong cặp ngoặc đơn của từ khóa `try (...)`.

2. Chương trình thực thi các thao tác chính bên trong thân khối `try { ... }`.

3. Ngay khi khối `try` kết thúc (kể cả khi thoát sớm do `return` hoặc do bị ném ngoại lệ), JVM **tự động gọi phương thức `close()`** trên từng tài nguyên theo thứ tự ngược lại với lúc khởi tạo, đảm bảo không bao giờ bị rò rỉ tài nguyên (resource leak).

## 4. Kiến trúc, Bảng và Sơ đồ quan trọng

### 4.1. Sơ đồ phân cấp lớp Ngoại lệ `Throwable` trong Java (Mermaid) \[Kiến thức bổ sung minh họa đề mục giáo trình\]

```mermaid
classDiagram
    class Throwable {
        +getMessage() String
        +printStackTrace() void
        +getCause() Throwable
    }
    class Error {
        <<Unchecked>>
        OutOfMemoryError
        StackOverflowError
    }
    class Exception {
        <<Checked>>
        IOException
        SQLException
        ClassNotFoundException
    }
    class RuntimeException {
        <<Unchecked>>
        NullPointerException
        IllegalArgumentException
        IndexOutOfBoundsException
        ArithmeticException
    }

    Throwable <|-- Error
    Throwable <|-- Exception
    Exception <|-- RuntimeException
```

### 4.2. Sơ đồ luồng thực thi của `try`-with-resources (Mermaid)

```mermaid
flowchart TD
    Start[Bắt đầu try-with-resources] --> Open[Mở tài nguyên AutoCloseable]
    Open --> Body[Thực thi mã trong khối try]
    Body --> Check{Có xảy ra Exception?}
    Check -- Không --> AutoClose1["JVM tự động gọi close()"]
    Check -- Có --> AutoClose2["JVM tự động gọi close()"]
    AutoClose2 --> Catch[Chuyển sang khối catch phù hợp]
    AutoClose1 --> End[Tiếp tục chương trình]
    Catch --> End
```

### 4.3. Bảng phân loại Checked vs. Unchecked Exceptions

| Tiêu chí | Checked Exception (Kiểm tra) | Unchecked Exception (Không kiểm tra) |
| :--- | :--- | :--- |
| **Lớp cha trực tiếp** | `Exception` (ngoài `RuntimeException`) | `RuntimeException` hoặc `Error` |
| **Thời điểm kiểm tra** | **Lúc biên dịch (Compile-time)** | **Lúc chạy (Runtime)** |
| **Yêu cầu *Catch or Declare*** | **Bắt buộc** (`try-catch` hoặc `throws`) | **Không bắt buộc** |
| **Nguyên nhân thường gặp** | Các lỗi từ môi trường bên ngoài (tệp tin, mạng, CSDL) | Lỗi logic lập trình (chia cho 0, truy cập `null`, sai chỉ số mảng) |
| **Ví dụ điển hình** | `IOException`, `SQLException`, các lỗi Cryptography API (Mục 7.9) | `NullPointerException`, `IllegalArgumentException`, `IndexOutOfBoundsException` |

## 5. Ví dụ code có giải thích từng phần và kết quả mong đợi

> **Ghi chú minh bạch từ giảng viên:** Các đoạn mã nguồn đầy đủ của Chương 10 không có trong bản trích xuất tài liệu nguồn. Đoạn mã dưới đây là **[Kiến thức bổ sung]** do giảng viên biên soạn để minh họa trực tiếp các kỹ thuật cốt lõi được nêu trong phần Tổng quan Chương 10: **ngoại lệ tùy chỉnh (custom exception)**, **multi-catch**, và **`try`-with-resources**.

```java
import java.io.BufferedReader;
import java.io.StringReader;
import java.io.IOException;

// 1. Tạo lớp ngoại lệ tùy chỉnh (Custom Checked Exception)
class InvalidAccountException extends Exception {
    public InvalidAccountException(String message) {
        super(message);
    }
}

public class ExceptionHandlingDemo {
    public static void main(String[] args) {
        String simulatedFileData = "ACC123:5000\nINVALID_LINE\nACC456:-200";

        // 2. Sử dụng try-with-resources để tự động giải phóng tài nguyên BufferedReader
        try (BufferedReader reader = new BufferedReader(new StringReader(simulatedFileData))) {
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    processAccountLine(line);
                } 
                // 3. Bắt nhiều ngoại lệ trong một khối catch (Multi-catch)
                catch (InvalidAccountException | NumberFormatException e) {
                    System.out.println("Cảnh báo dữ liệu lỗi: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Lỗi đọc luồng dữ liệu: " + e.getMessage());
        }
    }

    // 4. Khai báo throws (quy tắc Catch or Declare)
    public static void processAccountLine(String line) throws InvalidAccountException {
        String[] parts = line.split(":");
        if (parts.length != 2) {
            throw new InvalidAccountException("Sai định dạng dòng -> " + line);
        }
        double balance = Double.parseDouble(parts[1]);
        if (balance < 0) {
            throw new InvalidAccountException("Số dư không hợp lệ cho tài khoản " + parts[0]);
        }
        System.out.printf("Đã xử lý thành công: %s | Số dư: %.2f%n", parts[0], balance);
    }
}
```

* **Giải thích từng phần:**
  * `InvalidAccountException extends Exception`: Định nghĩa một checked exception riêng cho nghiệp vụ tài khoản.
  * `try (BufferedReader reader = ...)`: Câu lệnh `try`-with-resources đảm bảo `reader.close()` luôn được gọi tự động sau khi đọc xong, tránh rò rỉ bộ nhớ/tài nguyên.
  * `catch (InvalidAccountException | NumberFormatException e)`: Cú pháp multi-catch gộp chung hai loại ngoại lệ có cùng cách xử lý vào một khối `catch`.
  * `throws InvalidAccountException`: Tuân thủ quy tắc *catch or declare* ở chữ ký phương thức `processAccountLine`.

* **Kết quả mong đợi:**
  ```text
  Đã xử lý thành công: ACC123 | Số dư: 5000.00
  Cảnh báo dữ liệu lỗi: Sai định dạng dòng -> INVALID_LINE
  Cảnh báo dữ liệu lỗi: Số dư không hợp lệ cho tài khoản ACC456
  ```

## 6. Các lỗi phổ biến và cách tránh

1. **Khối `catch` rỗng ("Nuốt ngoại lệ" - Swallowing Exceptions) \[Kiến thức bổ sung\]:**
   * *Lỗi:* Viết `catch (Exception e) {}` mà không ghi log hay xử lý gì, khiến chương trình che giấu lỗi và rất khó gỡ lỗi (debug).
   * *Cách tránh:* Luôn ghi nhận thông tin lỗi tối thiểu qua `e.getMessage()`, log hệ thống hoặc xử lý phục hồi trạng thái an toàn.

2. **Đặt khối `catch` của lớp cha trước lớp con \[Kiến thức bổ sung\]:**
   * *Lỗi:* Đặt `catch (Exception e)` trước `catch (IOException e)`, gây lỗi biên dịch vì khối `catch` phía sau không bao giờ có thể đạt tới (*unreachable code*).
   * *Cách tránh:* Luôn sắp xếp các khối `catch` từ ngoại lệ cụ thể (lớp con) đến ngoại lệ tổng quát (lớp cha).

3. **Quên đóng tài nguyên khi không dùng `try`-with-resources \[Giáo trình – Tổng quan Chương 10\]:**
   * *Lỗi:* Mở tệp tin, kết nối mạng hoặc CSDL rồi quên gọi `close()` khi có ngoại lệ xảy ra, gây **rò rỉ tài nguyên (resource leaks)**.
   * *Cách tránh:* Luôn ưu tiên sử dụng `try`-with-resources cho mọi lớp cài đặt giao diện `AutoCloseable`.

4. **Lạm dụng ngoại lệ để điều khiển luồng chương trình bình thường \[Kiến thức bổ sung\]:**
   * *Lỗi:* Dùng `try ... catch` thay cho câu lệnh kiểm tra `if` (ví dụ: cố tình truy cập mảng vượt quá giới hạn để dừng vòng lặp).
   * *Cách tránh:* Chỉ dùng ngoại lệ cho các tình huống bất thường (exceptional conditions), không dùng thay cho logic điều kiện thông thường.

## 7. So sánh các công nghệ và phương pháp liên quan

| Tiêu chí so sánh | `try ... catch ... finally` truyền thống | `try`-with-resources (Java 7+) |
| :--- | :--- | :--- |
| **Quản lý đóng tài nguyên** | Lập trình viên phải tự viết mã gọi `close()` trong khối `finally` (và thường phải lồng thêm `try-catch`). | **Tự động gọi `close()`** bởi JVM khi thoát khối `try`. |
| **Độ dài & Tính dễ đọc** | Mã nguồn dài dòng, dễ phát sinh lỗi quên kiểm tra `null` trước khi đóng. | Ngắn gọn, sạch sẽ, giảm thiểu tối đa mã khuôn mẫu (boilerplate). |
| **Nguy cơ rò rỉ tài nguyên** | Cao nếu lập trình viên quên đóng tài nguyên trong một nhánh xử lý lỗi. | Gần như bằng 0 (miễn là tài nguyên cài đặt `AutoCloseable`). |

## 8. 10 Câu hỏi ôn tập kèm đáp án

1. **Câu hỏi:** Giáo trình nêu ví dụ nào về các ứng dụng *business-critical* và *mission-critical* cần áp dụng xử lý ngoại lệ?
   * **Đáp án:** *Business-critical:* nền tảng thương mại điện tử (Amazon, eBay, Etsy, Shopify) và phần mềm CRM (Salesforce, HubSpot, Zoho). *Mission-critical:* kiểm soát không lưu, thiết bị hỗ trợ sự sống trong bệnh viện, hệ thống điều phối khẩn cấp (cảnh sát, cứu hỏa, EMT) và hệ thống quân sự (Tổng quan Chương 10).
2. **Câu hỏi:** Quy tắc *"catch or declare"* (Mục 7.9, 10.4) áp dụng cho loại ngoại lệ nào?
   * **Đáp án:** Áp dụng cho **ngoại lệ kiểm tra (checked exceptions)** – trình biên dịch bắt buộc lập trình viên phải bắt bằng `try-catch` hoặc khai báo bằng `throws`.
3. **Câu hỏi:** Lớp gốc cao nhất trong hệ thống phân cấp ngoại lệ của Java là gì?
   * **Đáp án:** Lớp `java.lang.Throwable`.
4. **Câu hỏi:** Sự khác biệt cốt lõi giữa `Error` và `Exception` là gì?
   * **Đáp án:** `Error` biểu thị các lỗi nghiêm trọng ở mức hệ thống/JVM (như hết bộ nhớ) mà ứng dụng thường không nên bắt; `Exception` biểu thị các sự cố mà chương trình có thể dự đoán, bắt và xử lý để tiếp tục hoạt động.
5. **Câu hỏi:** Tại sao nên sử dụng câu lệnh `try`-with-resources thay vì tự đóng tài nguyên bằng tay?
   * **Đáp án:** Để đảm bảo các tài nguyên như tệp tin, kết nối mạng, kết nối CSDL luôn được tự động giải phóng ngay khi khối `try` kết thúc, giúp ngăn ngừa rò rỉ tài nguyên (resource leaks) (Tổng quan Chương 10).
6. **Câu hỏi:** Một lớp phải cài đặt (implement) giao diện nào để có thể sử dụng được trong khối `try`-with-resources?
   * **Đáp án:** Giao diện `java.lang.AutoCloseable` (hoặc giao diện con `java.io.Closeable`).
7. **Câu hỏi:** Cú pháp multi-catch trong Java cho phép làm gì?
   * **Đáp án:** Cho phép bắt và xử lý nhiều loại ngoại lệ khác nhau trong cùng một khối `catch` bằng cách phân tách chúng bởi dấu gạch đứng `|`.
8. **Câu hỏi:** Ngoại lệ xâu chuỗi (chained exceptions) có tác dụng gì trong phát triển phần mềm?
   * **Đáp án:** Giúp bảo toàn thông tin về ngoại lệ gốc (cause) khi ném ra một ngoại lệ mới ở tầng cao hơn, hỗ trợ truy vết lỗi chính xác khi gỡ lỗi.
9. **Câu hỏi:** Tiền điều kiện (precondition) và hậu điều kiện (postcondition) là gì?
   * **Đáp án:** Tiền điều kiện là điều kiện phải đúng trước khi gọi phương thức; hậu điều kiện là điều kiện phải đúng sau khi phương thức thực thi xong.
10. **Câu hỏi:** Câu lệnh `assert` (assertion) ném ra lỗi gì khi biểu thức kiểm tra nhận giá trị `false`?
    * **Đáp án:** Nó ném ra lỗi `java.lang.AssertionError` (khi chế độ assertions được bật bằng cờ `-ea` lúc chạy JVM).

## 9. 5 Bài tập thực hành tăng dần độ khó

* **Bài 1 (Mức độ Dễ – Bắt ngoại lệ cơ bản):** Viết chương trình nhập vào hai số nguyên `a` và `b` rồi tính `a / b`. Sử dụng `try ... catch` để bắt và thông báo thân thiện khi người dùng nhập sai định dạng số (`InputMismatchException`) hoặc chia cho 0 (`ArithmeticException`).
* **Bài 2 (Mức độ Trung bình – Multi-catch):** Viết chương trình nhận vào một mảng chuỗi, ép kiểu phần tử tại chỉ số do người dùng nhập sang số nguyên. Dùng một khối multi-catch để bắt cả `ArrayIndexOutOfBoundsException` và `NumberFormatException`.
* **Bài 3 (Mức độ Trung bình Khá – Custom Exception):** Tạo lớp ngoại lệ tùy chỉnh `InsufficientFundsException` (checked exception). Viết phương thức `withdraw(double amount)` trong lớp `BankAccount` ném ra ngoại lệ này nếu số tiền rút lớn hơn số dư hiện có.
* **Bài 4 (Mức độ Khá – Chained Exceptions):** Mô phỏng hai tầng ứng dụng: tầng đọc dữ liệu (`DataLayer`) ném ra `IOException`, tầng nghiệp vụ (`ServiceLayer`) bắt `IOException` đó và ném tiếp ra ngoại lệ tùy chỉnh `DataLoadException(String message, Throwable cause)` để giữ nguyên dấu vết lỗi gốc.
* **Bài 5 (Mức độ Nâng cao – `try`-with-resources & Tự tạo tài nguyên `AutoCloseable`):** Tạo một lớp `DatabaseConnection` cài đặt giao diện `AutoCloseable` với các phương thức `connect()`, `query()`, và `close()`. Sử dụng `try`-with-resources để chứng minh rằng `close()` luôn được tự động gọi ngay cả khi `query()` ném ra một ngoại lệ.

## 10. Mini Project: Trình Đọc & Kiểm Duyệt Giao Dịch Tài Chính An Toàn (Safe Transaction Processor)

### 10.1. Yêu cầu bài toán
Xây dựng ứng dụng xử lý danh sách giao dịch từ luồng văn bản đầu vào (mô phỏng dữ liệu tệp tin/mạng), kết hợp toàn bộ kỹ thuật của Chương 10:
1. Sử dụng `try`-with-resources để mở và tự động đóng luồng đọc dữ liệu `BufferedReader`.
2. Tạo 2 lớp ngoại lệ tùy chỉnh: `MalformedTransactionException` (sai định dạng dữ liệu) và `NegativeAmountException` (số tiền không hợp lệ).
3. Sử dụng multi-catch để bắt lỗi nghiệp vụ và ghi nhật ký lỗi riêng biệt mà **không làm sập (crash)** toàn bộ quá trình xử lý các giao dịch hợp lệ phía sau.

### 10.2. Kiến trúc luồng xử lý (Mermaid)

```mermaid
flowchart LR
    Stream[Luồng dữ liệu giao dịch] --> TryRes[try-with-resources: BufferedReader]
    TryRes --> Parse[Phân tích từng dòng giao dịch]
    Parse --> Valid{Hợp lệ?}
    Valid -- Có --> Success[Cộng dồn tổng tiền & In thông báo]
    Valid -- Sai định dạng --> Ex1[Ném MalformedTransactionException]
    Valid -- Số tiền âm --> Ex2[Ném NegativeAmountException]
    Ex1 --> MultiCatch[Multi-catch: Ghi log lỗi & Tiếp tục dòng sau]
    Ex2 --> MultiCatch
```

### 10.3. Khung sườn gợi ý triển khai (Java)

```java
import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;

class MalformedTransactionException extends Exception {
    public MalformedTransactionException(String message) { super(message); }
}

class NegativeAmountException extends Exception {
    public NegativeAmountException(String message) { super(message); }
}

public class SafeTransactionProcessor {
    public static void main(String[] args) {
        String data = """
            TX001,1500.50
            TX002,-200.00
            BAD_RECORD
            TX003,3200.00
            TX004,abc
            """;

        double totalValidAmount = 0.0;
        int errorCount = 0;

        try (BufferedReader reader = new BufferedReader(new StringReader(data))) {
            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    double amount = parseTransaction(line.trim());
                    totalValidAmount += amount;
                    System.out.printf("[OK] %s -> %.2f%n", line, amount);
                } catch (MalformedTransactionException | NegativeAmountException | NumberFormatException e) {
                    errorCount++;
                    System.out.println("[LỖI] Bỏ qua dòng '" + line + "': " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Lỗi hệ thống khi đọc luồng dữ liệu: " + e.getMessage());
        }

        System.out.printf("%n--- TỔNG KẾT ---%nTổng tiền hợp lệ: %.2f | Số dòng lỗi: %d%n", totalValidAmount, errorCount);
    }

    public static double parseTransaction(String line)
            throws MalformedTransactionException, NegativeAmountException {
        String[] parts = line.split(",");
        if (parts.length != 2) {
            throw new MalformedTransactionException("Cần đúng 2 trường dữ liệu (ID,Amount)");
        }
        double amount = Double.parseDouble(parts[1]);
        if (amount < 0) {
            throw new NegativeAmountException("Số tiền giao dịch không được âm");
        }
        return amount;
    }
}
```