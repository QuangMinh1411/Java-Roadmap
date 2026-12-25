# 📚 GHI CHÚ BỔ SUNG: ASSERTION, EXCEPTION TEST & PARAMETERIZED TEST

> **Lưu ý từ Giảng viên về tài liệu nguồn:**
>
> * Trong giáo trình *JUnit in Action*, **Chương 10** có nội dung về **Maven** (cụ thể là *maven-surefire-plugin*, lệnh `mvn clean test`, và tạo báo cáo HTML từ XML).
>
> * Các nội dung bạn yêu cầu (**Assertions**, **Exception tests**, và **dữ liệu cho Parameterized tests**) thực tế được trình bày tại **Chương 2 (Mục 2.4 & 2.8)** và **Chương 4 (Listing 4.20)**.
>
> * Ghi chú dưới đây tổng hợp đầy đủ các kiến thức đó kèm trích dẫn chính xác từ nguồn.

---

## 1. Assertions trong JUnit 5 *(Mục 2.4)*

### 1.1. Khẳng định nhóm với `assertAll`
* Trong **JUnit 4**, nếu bạn đặt nhiều câu lệnh `assert` nối tiếp nhau và một câu bị lỗi, quá trình thực thi sẽ **dừng ngay lập tức** — các câu lệnh phía sau không được chạy.
* Trong **JUnit 5**, phương thức `assertAll` giải quyết triệt để vấn đề này bằng cách luôn chạy **tất cả** các biểu thức kiểm tra (executables) được truyền vào, dù có một hoặc nhiều biểu thức thất bại trước đó.

**Ví dụ code *(Trích Mục 2.4)*:**
```java
systemUnderTest.verify();
assertAll("SUT under current verification",
    () -> assertEquals("Our system under test", systemUnderTest.getSystemName()),
    () -> assertTrue(systemUnderTest.isVerified())
);
```

### 1.2. Khẳng định giới hạn thời gian (Timeout Assertions)
JUnit 5 cung cấp hai phương thức kiểm tra thời gian thực thi với hành vi khác nhau:

| Phương thức | Hành vi khi quá thời gian (Timeout) | Ví dụ thông báo lỗi *(Mục 2.4)* |
| :--- | :--- | :--- |
| **`assertTimeout`** | **Chờ** cho đến khi khối lệnh (executable) chạy xong hoàn toàn rồi mới báo lỗi. | `execution exceeded timeout of 500 ms by 193 ms` |
| **`assertTimeoutPreemptively`** | **Dừng ngay lập tức** (preemptively) khối lệnh khi hết thời gian quy định. | `execution timed out after 500 ms` |

---

## 2. Exception Test với `assertThrows` *(Mục 2.4, Listing 4.20 & Listing 13.4)*

Trong nhiều tình huống, bạn cần kiểm chứng hệ thống sẽ ném ra ngoại lệ (exception) khi gặp điều kiện không hợp lệ (ví dụ: chia cho 0, căn bậc hai số âm, hoặc chạy SUT khi chưa có công việc).

JUnit 5 cung cấp phương thức `assertThrows(Class<T> expectedType, Executable executable)`:
1. Kiểm tra xem khối lệnh bên trong biểu thức Lambda có ném ra đúng kiểu ngoại lệ mong đợi hay không.
2. Trả về đối tượng ngoại lệ (`Throwable`) đó để bạn tiếp tục kiểm tra **thông điệp lỗi (message)** bằng `assertEquals`.

**Ví dụ code *(Trích Listing 4.20 — `JUnit5ExceptionTester`)*:**
```java
public class JUnit5ExceptionTester {
    private Calculator calculator = new Calculator();

    @Test
    public void expectIllegalArgumentException() {
        Throwable throwable = assertThrows(
            IllegalArgumentException.class,
            () -> calculator.sqrt(-1)
        );
        assertEquals("Cannot extract the square root of a negative value",
            throwable.getMessage());
    }

    @Test
    public void expectArithmeticException() {
        Throwable throwable = assertThrows(
            ArithmeticException.class,
            () -> calculator.divide(1, 0)
        );
        assertEquals("Cannot divide by zero",
            throwable.getMessage());
    }
}
```

---

## 3. Dữ liệu cho Parameterized Tests *(Mục 2.8)*

**Parameterized test** cho phép chạy cùng một phương thức kiểm thử nhiều lần với các bộ tham số (arguments) đầu vào khác nhau.
* Phương thức phải được gắn chú thích **`@ParameterizedTest`**.
* Bắt buộc khai báo ít nhất **một nguồn cung cấp dữ liệu (source)**.

Dưới đây là các nguồn dữ liệu được trình bày trong trích đoạn nguồn:

### 3.1. `@ValueSource` *(Listing 2.19)*
Cho phép truyền một mảng đơn các giá trị hằng (literal values). Mỗi phần tử trong mảng sẽ kích hoạt một lần chạy bài test.

```java
class ParameterizedWithValueSourceTest {
    private WordCounter wordCounter = new WordCounter();

    @ParameterizedTest
    @ValueSource(strings = {"Check three parameters", "JUnit in Action"})
    void testWordsInSentence(String sentence) {
        assertEquals(3, wordCounter.countWords(sentence));
    }
}
```
* *Giải thích:* Bài test sẽ chạy **2 lần** tương ứng với 2 chuỗi được khai báo trong mảng `strings`.

### 3.2. `@EnumSource` *(Listing 2.20)*
Cho phép dùng các hằng số của một `enum` làm dữ liệu kiểm thử. Mặc định sẽ lấy **tất cả** giá trị của enum, hoặc bạn có thể lọc bằng tham số `names` và `mode`.

```java
class ParameterizedWithEnumSourceTest {
    private WordCounter wordCounter = new WordCounter();

    // 1. Dùng tất cả giá trị trong enum Sentences
    @ParameterizedTest
    @EnumSource(Sentences.class)
    void testWordsInSentence(Sentences sentence) {
        assertEquals(3, wordCounter.countWords(sentence.value()));
    }

    // 2. Chỉ chọn một số giá trị cụ thể
    @ParameterizedTest
    @EnumSource(value = Sentences.class,
                names = {"JUNIT_IN_ACTION", "THREE_PARAMETERS"})
    void testSelectedWordsInSentence(Sentences sentence) {
        assertEquals(3, wordCounter.countWords(sentence.value()));
    }

    // 3. Loại trừ giá trị cụ thể bằng mode = EXCLUDE
    @ParameterizedTest
    @EnumSource(value = Sentences.class, mode = EXCLUDE,
                names = {"THREE_PARAMETERS"})
    void testExcludedWordsInSentence(Sentences sentence) {
        assertEquals(3, wordCounter.countWords(sentence.value()));
    }

    enum Sentences {
        JUNIT_IN_ACTION("JUnit in Action"),
        SOME_PARAMETERS("Check some parameters"),
        THREE_PARAMETERS("Check three parameters");

        private final String sentence;
        Sentences(String sentence) { this.sentence = sentence; }
        public String value() { return sentence; }
    }
}
```

### 3.3. Các nguồn CSV *(Ghi nhận qua Figure 12.18)*
Ngoài `@ValueSource` và `@EnumSource`, trong trích đoạn nguồn (Hình minh họa kết quả chạy trên Eclipse — *Figure 12.18*) cũng ghi nhận hai lớp kiểm thử tham số hóa từ Chương 2 sử dụng nguồn dữ liệu CSV:
* `ParameterizedWithCsvSourceTest`
* `ParameterizedWithCsvFileSourceTest`
*(Lưu ý: Mã nguồn chi tiết của hai lớp CSV này không hiển thị trong đoạn trích nguồn).*

---

## 4. Ghi chú ngắn về Chương 10 trong giáo trình *(Mục 10.2.2, 10.2.3 & 10.3)*

Nếu bạn cần ôn tập đúng nội dung **Chương 10** của sách gốc:
* **`maven-surefire-plugin`:** Plugin của Maven dùng để chạy unit test (kích hoạt bằng lệnh `mvn clean test` hoặc `mvn clean install`).
* **Cấu hình lọc test:** Có thể dùng thẻ `<includes>**/*Test.java</includes>` trong `pom.xml`.
* **Báo cáo HTML:** `surefire-report-plugin` tự động chuyển đổi kết quả XML trong thư mục `target/surefire-reports/` thành báo cáo HTML đặt tại `target/site/`.