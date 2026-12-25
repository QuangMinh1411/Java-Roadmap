# 📚 GHI CHÚ BÀI GIẢNG: JUNIT IN ACTION (CHƯƠNG 1 & CHƯƠNG 2)

> **Lưu ý từ Giảng viên:** 
> * Tài liệu này được biên soạn dựa trên trích đoạn nguồn của giáo trình *JUnit in Action* (phiên bản hướng tới JUnit 5).
> * Do tài liệu nguồn không hiển thị số trang cụ thể, mọi trích dẫn sẽ dẫn theo **số mục (Section)**, **tên Listing**, **Bảng (Table)** hoặc **Hình (Figure)**.
> * Những nội dung nguồn bị khuyết (ví dụ: toàn bộ mã nguồn của *Listing 1.3*, *Listing 2.8*, *Listing 2.9*, hoặc một số hình ảnh như *Figure 1.3*) sẽ được ghi chú rõ ràng là **không có trong đoạn trích nguồn**.
> * **Phân biệt nội dung:** Các phần **[Kiến thức bổ sung]** là kinh nghiệm thực tiễn giảng viên đưa vào để giúp sinh viên dễ hiểu hơn, không nằm trong văn bản gốc của giáo trình.

---

## 1. Mục tiêu học tập và các kiến thức tiên quyết

### 1.1. Mục tiêu học tập (Learning Objectives)
Dựa trên mục giới thiệu đầu **Chương 1** và **Chương 2**:
* **Chương 1 (JUnit jump-start):**
  * Hiểu bản chất và lý do cần sử dụng JUnit (Understanding JUnit).
  * Nắm được cách cài đặt JUnit 5 theo kiến trúc mô-đun (Installing JUnit).
  * Biết cách viết những bài kiểm thử đơn vị đầu tiên (Writing your first tests).
  * Biết cách thực thi bài kiểm thử (Running tests).
* **Chương 2 (Exploring core JUnit):**
  * Hiểu vòng đời của JUnit (Understanding the JUnit life cycle).
  * Làm việc thành thạo với các lớp, phương thức và chú thích cốt lõi của JUnit 5 (Core classes, methods, and annotations).
  * Áp dụng các cơ chế kiểm thử nâng cao: gắn thẻ (tagged tests), tiêm phụ thuộc (dependency injection), kiểm thử lặp lại (repeated tests), kiểm thử tham số hóa (parameterized tests), kiểm thử động (dynamic tests) và bộ khớp lệnh Hamcrest (Hamcrest matchers).

### 1.2. Kiến thức tiên quyết (Prerequisites)
* **[Kiến thức bổ sung]** Lập trình hướng đối tượng (OOP) cơ bản với ngôn ngữ **Java** (từ phiên bản Java 8 trở lên để dùng biểu thức lambda - *Mục 1.3, 2.3*).
* **[Kiến thức bổ sung]** Hiểu cơ bản về chú thích trong Java (Annotations - xuất hiện từ Java 5 - *Mục 1.3*) và cơ chế phản chiếu (Reflection - *Mục 1.2.2*).
* **[Kiến thức bổ sung]** Làm quen với công cụ quản lý dự án và thư viện như **Maven** (*Mục 1.3, 2.1*).

---

## 2. Các khái niệm quan trọng và định nghĩa chính xác

Các định nghĩa dưới đây được trích dịch chính xác từ giáo trình:

1. **Khung làm việc (Framework)** *(Mục 1.1 - DEFINITION)*:
   > Một ứng dụng bán hoàn chỉnh (semicomplete application) cung cấp một cấu trúc chung có thể tái sử dụng để chia sẻ giữa các ứng dụng. Framework khác với bộ công cụ (toolkit) ở chỗ nó cung cấp một cấu trúc mạch lạc thay vì chỉ là tập hợp các lớp tiện ích. Framework định nghĩa bộ khung (skeleton), còn ứng dụng định nghĩa các tính năng riêng để lấp đầy bộ khung đó; mã nguồn của lập trình viên sẽ được framework gọi vào đúng thời điểm.

2. **Kiểm thử đơn vị (Unit test)** *(Mục 1.1 - DEFINITION)*:
   > Một bài kiểm thử khảo sát hành vi của một đơn vị công việc riêng biệt (distinct unit of work). Một *đơn vị công việc* là một tác vụ không phụ thuộc trực tiếp vào việc hoàn thành của bất kỳ tác vụ nào khác. Trong ứng dụng Java, đơn vị công việc thường (nhưng không phải lúc nào cũng vậy) là một phương thức đơn lẻ. Ngược lại, kiểm thử tích hợp (integration tests) và kiểm thử chấp nhận (acceptance tests) khảo sát cách các thành phần khác nhau tương tác.

3. **Hợp đồng API (API contract)** *(Mục 1.1 - DEFINITION)*:
   > Góc nhìn coi một giao diện lập trình ứng dụng (API) như một thỏa thuận chính thức giữa bên gọi (caller) và bên được gọi (callee). Kiểm thử đơn vị thường giúp định nghĩa hợp đồng API bằng cách minh họa hành vi mong đợi.

4. **Bị nhiễm kiểm thử (Test-infected)** *(Chương 1, Chú thích 1)*:
   > Thuật ngữ do Erich Gamma và Kent Beck đặt ra để chỉ những lập trình viên yêu thích việc viết kiểm thử tự động.

5. **Lớp kiểm thử (Test class)** *(Mục 2.1)*:
   > Là một lớp cấp cao nhất (top-level class), lớp thành viên tĩnh (static member class), hoặc lớp nội tại (inner class) được gắn `@Nested` có chứa một hoặc nhiều phương thức kiểm thử. Không được là lớp trừu tượng (`abstract`), phải có duy nhất một hàm khởi tạo (không tham số hoặc được giải quyết qua dependency injection), và chỉ cần phạm vi truy cập tối thiểu là `package-private`.

6. **Phương thức kiểm thử (Test method)** *(Mục 2.1)*:
   > Là phương thức thực thể (instance method) được chú thích bằng `@Test`, `@RepeatedTest`, `@ParameterizedTest`, `@TestFactory`, hoặc `@TestTemplate`. Không được là `abstract` và không được trả về giá trị (kiểu trả về phải là `void`).

7. **Phương thức vòng đời (Life cycle method)** *(Mục 2.1)*:
   > Là phương thức được chú thích bằng `@BeforeAll`, `@AfterAll`, `@BeforeEach`, hoặc `@AfterEach`.

8. **Hamcrest** *(Mục 2.3 - DEFINITION)*:
   > Một framework hỗ trợ viết kiểm thử phần mềm trong JUnit. Nó hỗ trợ tạo ra các bộ khớp khẳng định tùy biến (*matchers* - Hamcrest là phép đảo chữ của *matchers*), cho phép định nghĩa các quy tắc so khớp theo lối khai báo (declarative) và dễ đọc hơn khi kiểm thử thất bại.

---

## 3. Giải thích nguyên lý hoạt động từng bước

### 3.1. Quá trình tiến hóa từ kiểm thử thủ công đến JUnit *(Mục 1.1 - 1.3)*
1. **Kiểm thử thủ công ("Play-test"):** Lập trình viên viết mã, biên dịch, chạy và tự nhấn nút/nhìn màn hình để kiểm tra kết quả. Cách này lặp đi lặp lại và dễ bỏ sót lỗi khi sửa mã.
2. **Tự viết chương trình kiểm thử (Java thuần):** Tạo class có hàm `main()` để gọi hàm cần test và so sánh bằng câu lệnh `if` (*Listing 1.2*). Tuy nhiên, lập trình viên vẫn phải tự theo dõi màn hình console.
3. **Ném ngoại lệ & mô-đun hóa:** Dùng ngoại lệ (Exception) để báo lỗi và tách thành các khối `try/catch`. Nhưng cách này khó bảo trì và dễ bỏ sót bài test (*Mục 1.2.2*).
4. **Dùng JUnit Framework:** JUnit sử dụng khả năng phản chiếu (reflection) / khám phá chú thích (annotations) để tự động tìm các phương thức test, khởi tạo một thực thể lớp (class instance) và trình nạp lớp (class loader) riêng biệt cho từng bài test để đảm bảo tính độc lập, sau đó báo cáo lỗi chi tiết cho từng bài test.

### 3.2. Nguyên lý vòng đời thực thi trong JUnit 5 *(Mục 2.1, 2.6.3, 2.9)*
Mỗi lần thực thi một lớp kiểm thử:
1. `@BeforeAll`: Chạy **một lần duy nhất** trước tất cả các bài test trong lớp.
2. Với mỗi phương thức `@Test` (hoặc mỗi lần lặp của `@RepeatedTest`, hoặc trước/sau phương thức `@TestFactory`):
   * JUnit khởi tạo một instance mới của lớp test.
   * `@BeforeEach`: Chạy trước bài test.
   * Thực thi phương thức test (nếu có tham số như `TestReporter` hay `RepetitionInfo`, JUnit sẽ dùng các `ParameterResolver` tích hợp sẵn để tiêm phụ thuộc vào).
   * `@AfterEach`: Chạy sau bài test.
3. `@AfterAll`: Chạy **một lần duy nhất** sau khi tất cả các bài test hoàn tất.

---

## 4. Thuật toán, kiến trúc, bảng và sơ đồ quan trọng

### 4.1. Ba quy tắc vàng và ba mục tiêu của Unit Testing Framework *(Mục 1.2.1 & 1.2.2)*
* **3 Quy tắc bắt buộc:**
  1. Mỗi bài unit test phải chạy độc lập (independently) với các bài test khác.
  2. Framework phải phát hiện và báo cáo lỗi theo từng bài test (test by test).
  3. Phải dễ dàng định nghĩa những bài test nào sẽ được chạy.
* **3 Mục tiêu thiết kế của JUnit:**
  1. Giúp viết ra các bài kiểm thử hữu ích (useful tests).
  2. Giúp tạo ra các bài kiểm thử giữ nguyên giá trị theo thời gian (retain their value over time).
  3. Giúp giảm chi phí viết kiểm thử nhờ tái sử dụng mã nguồn (reusing code).

### 4.2. Sơ đồ Mermaid minh họa vòng đời JUnit 5 *(Mục 2.1, 2.9)*

```mermaid
flowchart TD
    Start([Bắt đầu Test Suite / Class]) --> BA["@BeforeAll\n(Chạy 1 lần duy nhất)"]
    BA --> LoopCheck{"Còn @Test / @RepeatedTest\n/ @TestFactory nào không?"}
    
    LoopCheck -- Có --> NewInst["Khởi tạo instance mới\ncủa Test Class"]
    NewInst --> BE["@BeforeEach\n(Thiết lập tài nguyên)"]
    BE --> DI["Dependency Injection\n(ParameterResolver tiêm TestReporter, RepetitionInfo...)"]
    DI --> Exec["Thực thi Test Method\n& Assertions / Hamcrest"]
    Exec --> AE["@AfterEach\n(Dọn dẹp tài nguyên)"]
    AE --> LoopCheck
    
    LoopCheck -- Không --> AA["@AfterAll\n(Chạy 1 lần duy nhất)"]
    AA --> End([Kết thúc & Báo cáo kết quả])
```

### 4.3. Bảng các phương thức Static Factory phổ biến của Hamcrest *(Trích nguyên bản Table 2.2 - Mục 2.10)*

| Factory method | Ý nghĩa logic (Logical) |
| :--- | :--- |
| `anything` | Khớp với mọi thứ; giúp câu lệnh assert dễ đọc hơn. |
| `is` | Chỉ dùng để cải thiện khả năng đọc của câu lệnh. |
| `allOf` | Kiểm tra xem TẤT CẢ matchers bên trong có khớp không (giống toán tử `&&`). |
| `anyOf` | Kiểm tra xem BẤT KỲ matcher nào bên trong có khớp không (giống toán tử `\|\|`). |
| `not` | Đảo ngược ý nghĩa của matcher bên trong (giống toán tử `!`). |
| `instanceOf` | Kiểm tra đối tượng có phải là instance của một lớp hay không. |
| `sameInstance` | Kiểm tra định danh đối tượng (cùng tham chiếu bộ nhớ). |
| `nullValue`, `notNullValue` | Kiểm tra giá trị `null` hoặc khác `null`. |
| `hasProperty` | Kiểm tra xem một Java Bean có thuộc tính (property) cụ thể nào đó không. |
| `hasItem`, `hasItems` | Kiểm tra một Collection có chứa phần tử nhất định hay không. |
| `closeTo`, `greaterThan`, `greaterThanOrEqualTo`, `lessThan`, `lessThanOrEqualTo` | So sánh số học (gần bằng, lớn hơn, lớn hơn hoặc bằng, nhỏ hơn, nhỏ hơn hoặc bằng). |
| `equalToIgnoringCase` | So sánh chuỗi không phân biệt hoa thường. |
| `equalToIgnoringWhiteSpace` | So sánh chuỗi bỏ qua khoảng trắng thừa. |
| `containsString`, `endsWith`, `startsWith` | Kiểm tra chuỗi có chứa, kết thúc bằng, hoặc bắt đầu bằng một chuỗi con. |
| `hasEntry`, `hasKey`, `hasValue` | Kiểm tra một `Map` có chứa cặp entry, key, hoặc value nhất định. |

---

## 5. Ví dụ code có giải thích từng phần và kết quả mong đợi

### Ví dụ 1: Kiểm thử cơ bản với JUnit 5 *(Listing 1.1 & Listing 1.6 - Mục 1.2, 1.3)*
**Lớp cần kiểm thử (`Calculator.java`):**
```java
public class Calculator {
    public double add(double number1, double number2) {
        return number1 + number2;
    }
}
```
**Lớp kiểm thử (`CalculatorTest.java`):**
```java
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

public class CalculatorTest { // ①
    @Test // ②
    public void testAdd() {
        Calculator calculator = new Calculator(); // ③
        double result = calculator.add(10, 50); // ④
        assertEquals(60, result, 0); // ⑤
    }
}
```
* **Giải thích từng phần:**
  * `①`: Định nghĩa lớp test. Với JUnit 5, lớp này không bắt buộc kế thừa `TestCase` (như JUnit 3) và không bắt buộc là `public` (có thể là `package-private`).
  * `②`: Chú thích `@Test` báo cho JUnit biết đây là một phương thức kiểm thử.
  * `③`: Khởi tạo đối tượng `Calculator`.
  * `④`: Gọi phương thức `add(10, 50)` và lưu kết quả vào `result`.
  * `⑤`: Gọi `assertEquals(expected, actual, delta)` với `expected = 60`, `actual = result`, và `delta = 0` (vì không có sai số dấu phẩy động khi cộng số nguyên 10 và 50). Nếu sai, JUnit ném ra unchecked exception khiến test thất bại.
* **Kết quả mong đợi:** Test **Pass** (thành công), công cụ build (Maven/IDE) hiển thị thời gian chạy và số bài test đạt (`1/1 passed`). *(Lưu ý: Hình minh họa `Figure 1.3` không hiển thị trong trích đoạn nguồn).*

### Ví dụ 2: Kiểm thử ngoại lệ với `assertThrows` *(Listing 2.14 - Mục 2.3/2.4)*
```java
class AssertThrowsTest {
    private SUT systemUnderTest = new SUT("Our system under test");

    @Test
    @DisplayName("An exception is expected")
    void testExpectedException() {
        assertThrows(NoJobException.class, systemUnderTest::run); // ①
    }

    @Test
    @DisplayName("An exception is caught")
    void testCatchException() {
        Throwable throwable = assertThrows(NoJobException.class,
                () -> systemUnderTest.run(1000)); // ②
        assertEquals("No jobs on the execution list!",
                throwable.getMessage()); // ③
    }
}
```
* **Giải thích từng phần:**
  * `①`: Kiểm chứng việc gọi `systemUnderTest.run()` ném ra đúng ngoại lệ `NoJobException`. (Thay thế cho thuộc tính `expected` của `@Test` trong JUnit 4).
  * `②`: Dùng biểu thức Lambda để gọi `systemUnderTest.run(1000)` và lưu đối tượng ngoại lệ ném ra vào biến `throwable`.
  * `③`: Kiểm tra thông điệp (message) bên trong ngoại lệ khớp với chuỗi mong đợi.
* **Kết quả mong đợi:** Cả 2 bài test đều **Pass** nếu hệ thống ném đúng `NoJobException` và đúng thông báo lỗi.

### Ví dụ 3: Kiểm thử động (Dynamic Tests) *(Mục 2.9)*
```java
@BeforeEach
void setUp() {
    System.out.println("@BeforeEach method");
}

@AfterEach
void tearDown() {
    System.out.println("@AfterEach method");
}

@TestFactory
Iterator<DynamicTest> positiveNumberPredicateTestCases() {
    return asList(
            dynamicTest("negative number", // ⑥
                    () -> assertFalse(predicate.check(-1))),
            dynamicTest("zero", // ⑦
                    () -> assertFalse(predicate.check(0))),
            dynamicTest("positive number", // ⑧
                    () -> assertTrue(predicate.check(1)))
    ).iterator();
}
```
* **Giải thích từng phần:**
  * `@TestFactory` đánh dấu phương thức nhà máy (factory method) sinh ra các bài test tại thời điểm chạy (runtime).
  * Phương thức trả về `Iterator<DynamicTest>`, chứa 3 bài test động với nhãn `"negative number"`, `"zero"`, `"positive number"`.
  * Lưu ý quan trọng: `@BeforeEach` và `@AfterEach` chỉ chạy **một lần** trước và sau toàn bộ phương thức `@TestFactory`, **không** chạy cho từng `DynamicTest` riêng lẻ bên trong.
* **Kết quả mong đợi** *(Theo Figure 2.6)*: Cây kết quả hiển thị `DynamicTestsTest` -> `positiveNumberPredicateTestCases()` -> 3 nhánh con màu xanh lá (`negative number`, `zero`, `positive number`).

---

## 6. Các lỗi phổ biến và cách tránh

1. **Tự kiểm tra bằng mắt thay vì ném ngoại lệ / Assertion:** *(Mục 1.2)*
   * *Lỗi:* In lỗi ra màn hình bằng `System.out.println("Bad result")` khiến bạn phải tự canh chừng màn hình console.
   * *Cách tránh:* Luôn sử dụng các phương thức khẳng định của JUnit (`assertEquals`, `assertTrue`, `assertThrows`...) để framework tự động ném ngoại lệ khi sai.
2. **Bỏ qua sai số dấu phẩy động (`delta`) khi so sánh số thực (`double`):** *(Mục 1.3)*
   * *Lỗi:* So sánh trực tiếp hai số `double` phát sinh từ phép chia hoặc làm tròn mà không có khoảng dung sai `delta`.
   * *Cách tránh:* Truyền tham số `delta` thích hợp vào `assertEquals(expected, actual, delta)`.
3. **Khai báo sai chữ ký phương thức kiểm thử:** *(Mục 2.1)*
   * *Lỗi:* Để phương thức `@Test` có kiểu trả về khác `void` hoặc đánh dấu là `abstract`.
   * *Cách tránh:* Đảm bảo test method luôn là `void`, không `abstract` và là instance method.
4. **Dùng `@Disabled` nhưng không ghi chú lý do:** *(Mục 2.1 - Listing 2.6)*
   * *Lỗi:* Vô hiệu hóa bài test mà không giải thích khiến đồng nghiệp (hoặc chính bạn sau này) không hiểu tại sao.
   * *Cách tránh:* Luôn truyền chuỗi mô tả lý do, ví dụ: `@Disabled("Feature still under construction.")`.
5. **Hiểu sai phạm vi của `@BeforeEach` / `@AfterEach` trong Dynamic Test:** *(Mục 2.9)*
   * *Lỗi:* Nghĩ rằng `@BeforeEach` sẽ chạy lặp lại cho từng `dynamicTest(...)`.
   * *Cách tránh:* Hiểu rõ chúng chỉ bao bọc phương thức `@TestFactory`. Nếu cần thiết lập riêng cho từng test động, hãy đặt logic đó bên trong Lambda của `dynamicTest`.

---

## 7. So sánh các công nghệ hoặc phương pháp liên quan

### 7.1. So sánh JUnit 4 và JUnit 5 *(Mục 1.3, 2.1, 2.3)*

| Tiêu chí | JUnit 4 (Kiến trúc cũ) | JUnit 5 (Kiến trúc mới) |
| :--- | :--- | :--- |
| **Kiến trúc thư viện** | Nguyên khối (Monolithic) - chỉ cần thêm 1 file JAR. | Mô-đun (Modular) - tách rõ nền tảng, API và engine. |
| **Phạm vi lớp Test (Visibility)** | Bắt buộc phải là `public`. | Tối thiểu chỉ cần `package-private`. |
| **Yêu cầu phiên bản Java** | Hỗ trợ Java cũ (từ Java 5+). | Tận dụng tính năng từ **Java 8+** (như Lambda). |
| **Nhóm / Phân loại Test** | Dùng Categories. | Dùng **Tagged tests** (`@Tag`). |
| **Kiểm thử ngoại lệ** | Dùng `ExpectedException` rule hoặc `@Test(expected=...)`. | Dùng `assertThrows(Exception.class, Executable)`. |

### 7.2. So sánh Assertion chuẩn của JUnit và Hamcrest Matchers *(Mục 2.10)*
* **Assertion chuẩn (`assertEquals`, `assertTrue`...):** Ngắn gọn, có sẵn trong JUnit, phù hợp với các phép so sánh đơn giản. Tuy nhiên, khi kiểm tra danh sách phức tạp hoặc điều kiện lồng nhau, mã nguồn khó đọc và thông báo lỗi ít chi tiết (*Figure 2.7*).
* **Hamcrest Matchers (`assertThat` + `Matchers`):** Hỗ trợ lồng ghép điều kiện (composition) linh hoạt như `allOf`, `anyOf`, `is`, `hasItem`. Điểm mạnh nhất là sinh ra **thông báo lỗi rất dễ đọc cho con người** (*Figure 2.8*).

---

## 8. 10 câu hỏi ôn tập kèm đáp án

1. **Câu hỏi:** Ai là hai tác giả đã sáng tạo ra JUnit vào năm 1997 và lấy cảm hứng từ framework nào? *(Mục 1.1)*
   * **Đáp án:** Erich Gamma và Kent Beck. Lấy cảm hứng từ framework **SUnit** của ngôn ngữ Smalltalk.
2. **Câu hỏi:** Trong giáo trình, sự khác biệt chính giữa `Framework` và `Toolkit` là gì? *(Mục 1.1)*
   * **Đáp án:** Framework cung cấp một cấu trúc mạch lạc (bộ khung - skeleton) và gọi lại mã nguồn của lập trình viên; trong khi toolkit chỉ là tập hợp các lớp tiện ích (utility classes).
3. **Câu hỏi:** Nêu 3 quy tắc mà mọi unit testing framework nên tuân theo? *(Mục 1.2.1)*
   * **Đáp án:** (1) Mỗi unit test chạy độc lập; (2) Phát hiện và báo cáo lỗi theo từng bài test; (3) Dễ dàng định nghĩa các bài test sẽ chạy.
4. **Câu hỏi:** Trong JUnit 5, lớp kiểm thử có bắt buộc phải có từ khóa `public` không? *(Mục 1.3, 2.1)*
   * **Đáp án:** Không. Yêu cầu tối thiểu chỉ là `package-private`.
5. **Câu hỏi:** Tham số `delta` trong `assertEquals(double expected, double actual, double delta)` dùng để làm gì? *(Mục 1.3)*
   * **Đáp án:** Để xác định khoảng sai số chấp nhận được khi so sánh số thực dấu phẩy động (`expected - delta` đến `expected + delta`).
6. **Câu hỏi:** Kể tên 4 chú thích vòng đời (life cycle annotations) trong JUnit 5? *(Mục 2.1)*
   * **Đáp án:** `@BeforeAll`, `@AfterAll`, `@BeforeEach`, `@AfterEach`.
7. **Câu hỏi:** Chú thích `@Tag` trong JUnit 5 thay thế cho cơ chế nào của JUnit 4? *(Mục 2.3)*
   * **Đáp án:** Thay thế cho JUnit 4 **Categories**.
8. **Câu hỏi:** Phương thức `assertThrows` thay thế cho những cách kiểm thử ngoại lệ nào của JUnit 4? *(Mục 2.3/2.4)*
   * **Đáp án:** Thay thế cho `ExpectedException` rule và thuộc tính `expected` của `@Test`.
9. **Câu hỏi:** Chú thích nào được dùng để khai báo phương thức sinh ra các bài kiểm thử động tại runtime? *(Mục 2.9)*
   * **Đáp án:** `@TestFactory`.
10. **Câu hỏi:** Ưu điểm lớn nhất của Hamcrest matchers so với standard assertions là gì? *(Mục 2.10)*
    * **Đáp án:** Khả năng lồng ghép các matcher linh hoạt và cung cấp mô tả lỗi rất chi tiết, dễ đọc cho con người khi assertion thất bại.

---

## 9. 5 bài tập thực hành tăng dần độ khó

1. **Mức 1 (Dễ - Chương 1):** Mở rộng lớp `Calculator` (*Listing 1.1*) thêm các phương thức `subtract(double, double)` và `multiply(double, double)`. Viết các bài test JUnit 5 tương ứng bằng `assertEquals`.
2. **Mức 2 (Cơ bản - Chương 2):** Viết một lớp test sử dụng `@DisplayName` cho tên lớp và tên hàm. Thêm một bài test chưa hoàn thiện và vô hiệu hóa nó bằng `@Disabled("Đang phát triển")`.
3. **Mức 3 (Trung bình - Chương 2):** Thêm phương thức `divide(double a, double b)` vào `Calculator` (ném `IllegalArgumentException` nếu `b == 0`). Dùng `assertThrows` (*Mục 2.3/2.4*) để kiểm chứng ngoại lệ và thông báo lỗi.
4. **Mức 4 (Khá - Chương 2):** Tạo một bài kiểm thử lặp lại 5 lần bằng `@RepeatedTest(5)` và tiêm `RepetitionInfo` cùng `TestReporter` để in ra số thứ tự lần lặp hiện tại (*Mục 2.6.3*).
5. **Mức 5 (Nâng cao - Chương 2):** Sử dụng `@TestFactory` để tạo động một danh sách `DynamicTest` kiểm tra tính đúng đắn của một hàm kiểm tra số nguyên dương từ mảng dữ liệu đầu vào `{-10, -1, 0, 1, 100}`, đồng thời dùng Hamcrest `assertThat` với `is(...)` để khẳng định kết quả.

---

## 10. Mini Project: Bộ kiểm thử cho ứng dụng `TestedDataManager`

> **[Kiến thức bổ sung - Đề bài tổng hợp]** Áp dụng toàn bộ kiến thức Chương 1 & 2 vào một bài toán thực tế lấy cảm hứng từ công ty giả định *Tested Data Systems Inc.* trong giáo trình.

* **Mô tả:** Xây dựng một lớp `CustomerService` quản lý danh sách khách hàng (`List<String>`) với các chức năng:
  * `addCustomer(String name)`: Thêm khách hàng (ném `IllegalArgumentException` nếu tên `null` hoặc rỗng).
  * `getCustomers()`: Trả về danh sách khách hàng.
  * `findCustomerByName(String name)`: Trả về `true` nếu tìm thấy.
* **Yêu cầu kiểm thử (`CustomerServiceTest`):**
  1. Thiết lập `CustomerService` mới trước mỗi bài test bằng `@BeforeEach` và dọn dẹp bằng `@AfterEach`.
  2. Gắn thẻ `@Tag("customer")` cho các bài test liên quan đến nghiệp vụ khách hàng.
  3. Dùng `assertThrows` để kiểm tra lỗi khi thêm tên `null` hoặc chuỗi rỗng.
  4. Dùng **Hamcrest Matchers** (`assertThat`, `hasItems`, `not`, `is`) để kiểm tra danh sách khách hàng sau khi thêm nhiều người.
  5. Viết một bài `@TestFactory` sinh động các bài kiểm thử tìm kiếm khách hàng dựa trên dữ liệu mẫu.