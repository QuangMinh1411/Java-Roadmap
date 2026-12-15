# Mục 20 — Hợp đồng interface và thay chính sách

**Nguồn chính.** Joshua Bloch, *Effective Java*, ấn bản thứ ba, Chương 4, Mục 20, *Prefer interfaces to abstract classes* (trang in 99–103, trang PDF 128–133). Số trang PDF trong ghi chú đếm từ đầu tệp. “Hợp đồng interface và thay chính sách” là tên chuyên đề của ghi chú. Mẫu chiến lược (Strategy) được trình bày riêng ở Mục 42, trang in 193, PDF 230.

## 1. Mục tiêu học tập và kiến thức tiên quyết

**Sau khi học**, bạn có thể:

- Phân biệt kiểu (type), hợp đồng hành vi (behavioral contract) và hiện thực (implementation).
- Chọn giao diện (interface) để biểu diễn một kiểu có nhiều hiện thực, rồi quyết định có cần phương thức mặc định (default method) hay lớp hiện thực khung (skeletal implementation) hay không. [Mục 20, PDF 128–133]
- Thay một chính sách (policy) bằng cách truyền hiện thực khác cho cùng một interface. Xác định hành vi nào phải được giữ theo hợp đồng và kết quả nào được phép thay đổi. [Bổ sung từ ví dụ `Comparator` ở Mục 42, PDF 230]

**Kiến thức tiên quyết.** Cú pháp `class`, `interface`, `implements`, `extends`, ghi đè (overriding), đa hình (polymorphism), kiểu tổng quát (generics) ở mức `List<Integer>` và biểu thức lambda (lambda expression) ở Java 8.

## 2. Các khái niệm quan trọng

| Khái niệm | Định nghĩa và vai trò | Căn cứ |
| --- | --- | --- |
| Giao diện (interface) | Định nghĩa một kiểu mà nhiều lớp có thể hiện thực ở những nhánh khác nhau của hệ phân cấp lớp. Lớp cụ thể phải đáp ứng các phương thức bắt buộc và tuân thủ hợp đồng chung. | Mục 20, PDF 128 |
| Lớp trừu tượng (abstract class) | Có thể cung cấp trạng thái theo đối tượng và hành vi dùng chung. Muốn thuộc kiểu do lớp đó định nghĩa, lớp hiện thực phải nằm trong cây kế thừa của nó. Mỗi lớp Java chỉ có một lớp cha trực tiếp. | Mục 20, PDF 128, 130–132 |
| Khả năng bổ sung (mixin) | Kiểu biểu diễn một khả năng mà lớp có thể khai báo bên cạnh kiểu chính. Ví dụ, `Comparable<T>` tuyên bố khả năng so sánh theo thứ tự tự nhiên giữa các đối tượng phù hợp. | Mục 20, PDF 128 |
| Phương thức mặc định (default method) | Phương thức thực thể có thân trong interface, cung cấp cách làm mặc định cho lớp hiện thực khi phương thức ấy không bị ghi đè. Có từ Java 8. | Mục 20, PDF 128–130. Mục 21, PDF 133 |
| Phương thức nền tảng (primitive operation) và hiện thực khung (skeletal implementation) | Phương thức nền tảng là thao tác cơ sở dùng để xây dựng các thao tác khác. Hiện thực khung cung cấp phần hành vi chung dựng trên các thao tác cơ sở ấy. Tên lớp thường có dạng `AbstractX`, như `AbstractList`. | Mục 20, PDF 130–132 |
| Hợp đồng hành vi (behavioral contract) | Cam kết về đầu vào hợp lệ, kết quả và hành vi quan sát được như ngoại lệ hoặc tác dụng phụ. `implements` giúp trình biên dịch kiểm tra yêu cầu về kiểu và phương thức. Tài liệu và kiểm thử giúp xác minh các cam kết về hành vi. | Diễn giải bổ sung từ yêu cầu tuân thủ hợp đồng chung ở Mục 20, PDF 128, và ví dụ `Map.Entry`, PDF 132 |
| Chính sách có thể thay thế (interchangeable policy) | Quy tắc hay thuật toán được đóng gói sau một kiểu chung để bên gọi dùng được nhiều hiện thực. Mỗi hiện thực có thể chọn kết quả khác trong phạm vi hợp đồng. | Bổ sung từ mẫu chiến lược (Strategy), Mục 42, PDF 230 |

## 3. Nguyên lý hoạt động từng bước

### Từ interface đến hiện thực khung — nội dung giáo trình

1. **Định nghĩa kiểu và hành vi chung.** Nếu một lớp sẵn có đáp ứng hợp đồng, có thể bổ sung `implements` và các phương thức còn thiếu. Nhiều khả năng độc lập có thể kết hợp trong cùng một lớp hoặc interface con. Sách minh họa bằng `Singer`, `Songwriter` và `SingerSongwriter`. [Mục 20, PDF 128–129]
2. **Chọn các thao tác nền tảng.** Đọc từng phương thức và xác định thao tác nào cần cách làm riêng theo cấu trúc dữ liệu. Dùng các thao tác đó làm cơ sở để hiện thực những phương thức còn lại. [Mục 20, PDF 131–132]
3. **Đặt hành vi chung vào `default` khi phù hợp.** Nếu có thể viết hành vi dựa trên những thao tác của interface và hành vi đó hợp lệ với các hiện thực, đặt nó ngay trong interface. Ghi rõ cách hiện thực mặc định hoạt động bằng thẻ Javadoc `@implSpec`. [Mục 20, PDF 129–130, 133]
4. **Dùng lớp `AbstractX` cho phần còn lại.** Lớp này có thể chứa trạng thái, hàm hỗ trợ và các hiện thực của `equals`, `hashCode` hoặc `toString`. Với `Map.Entry`, sách lấy `getKey`, `getValue` và tùy chọn `setValue` làm cơ sở. Ví dụ `AbstractMapEntry` của sách tính `equals` và `hashCode` theo hợp đồng của `Map.Entry`. [Mục 20, PDF 130–133]
5. **Để lớp hiện thực chọn cách dùng lại.** Lớp có thể `extends AbstractX`, hiện thực interface trực tiếp hoặc ủy quyền (delegation) cho một đối tượng nội bộ kế thừa `AbstractX` nếu lớp đã có lớp cha khác. Sách gọi lựa chọn ủy quyền này là mô phỏng đa kế thừa (simulated multiple inheritance). [Mục 20, PDF 131]

### Từ hợp đồng đến thay chính sách — kiến thức bổ sung

1. Định nghĩa điểm biến đổi bằng một interface. Ví dụ, `ShippingPolicy` nhận tổng tiền và trả phí giao hàng theo cùng đơn vị.
2. Bên điều phối (client) chọn chính sách và truyền nó vào hàm. Hàm nghiệp vụ gọi phương thức qua interface.
3. Lời gọi được phân giải khi chạy (dynamic dispatch) tới hiện thực đã truyền. Cùng đầu vào có thể cho hai mức phí hợp lệ khi đổi quy tắc. Với bài toán sắp xếp, `Comparator` ở Mục 42 đảm nhận vai trò tương tự cho quy tắc so sánh. [Mục 42, PDF 230]

## 4. Thuật toán, kiến trúc, bảng và sơ đồ

### Quy trình thiết kế hiện thực khung

Sơ đồ diễn giải quy trình ở Mục 20, PDF 130–133.

```mermaid
flowchart TD
    A["Định nghĩa interface và hợp đồng"] --> B["Xác định thao tác nền tảng"]
    B --> C["Đặt hành vi chung phù hợp vào default"]
    C --> D{"Còn phương thức cần hiện thực chung?"}
    D -->|Có| E["Cung cấp lớp AbstractX"]
    D -->|Không| F["Hiện thực trực tiếp interface"]
    E --> G["Kế thừa AbstractX hoặc ủy quyền"]
```

### Luồng gọi khi thay chính sách

Sơ đồ tự soạn cho ví dụ tính phí ở phần 5.2. Cùng `quoteFee` nhận hai hiện thực của `ShippingPolicy` qua hai lời gọi.

```mermaid
sequenceDiagram
    participant C as Bên gọi
    participant Q as quoteFee
    participant S as Phí cố định
    participant F as Miễn phí theo ngưỡng
    C->>Q: 600000, chính sách phí cố định
    Q->>S: feeFor(600000)
    S-->>Q: 30000
    Q-->>C: 30000
    C->>Q: 600000, chính sách theo ngưỡng
    Q->>F: feeFor(600000)
    F-->>Q: 0
    Q-->>C: 0
```

| Mô hình trong sách | Điều cần nhớ | Nguồn |
| --- | --- | --- |
| `Singer` + `Songwriter` | Hai khả năng độc lập có thể kết hợp trong `SingerSongwriter`. Nếu tạo một lớp riêng cho mọi tổ hợp của `n` khả năng độc lập, số tổ hợp có thể lên tới 2ⁿ. | Mục 20, PDF 129 |
| `List` + `AbstractList` | Interface định nghĩa kiểu phía gọi sử dụng. Lớp khung dùng các thao tác cơ sở để cung cấp hành vi chung cho các lớp con. | Mục 20, PDF 130–131 |
| Lớp bao (wrapper class) | Lớp bao hiện thực cùng interface, giữ đối tượng gốc và ủy quyền các lời gọi, đồng thời bổ sung hành vi. | Mục 20, PDF 129. Mục 18 được dẫn trong sách |

## 5. Ví dụ code, giải thích và kết quả mong đợi

### 5.1. Xem mảng `int[]` dưới dạng `List<Integer>`

**Ví dụ chuyển thể từ giáo trình.** Mục 20 có phương thức `intArrayAsList` tạo một bộ chuyển đổi (Adapter) dựa trên `AbstractList`. Đoạn dưới bọc ý tưởng đó trong lớp chạy độc lập, dùng `new AbstractList<Integer>()` để tương thích Java 8 và bổ sung `main` để quan sát kết quả. [Mục 20, PDF 130–131]

Lưu vào `ArrayViewDemo.java`.

```java
import java.util.AbstractList;
import java.util.List;
import java.util.Objects;

public class ArrayViewDemo {
    static List<Integer> asList(int[] values) {
        Objects.requireNonNull(values);
        return new AbstractList<Integer>() {
            @Override public Integer get(int index) {
                return values[index];
            }

            @Override public int size() {
                return values.length;
            }

            @Override public Integer set(int index, Integer newValue) {
                int previousValue = values[index];
                values[index] = newValue;
                return previousValue;
            }
        };
    }

    public static void main(String[] args) {
        int[] numbers = {7, 9};
        List<Integer> view = asList(numbers);
        System.out.println(view);
        System.out.println(view.set(0, 11));
        System.out.println(numbers[0]);
        numbers[1] = 13;
        System.out.println(view);
    }
}
```

- `get` và `size` cung cấp dữ liệu và kích thước để `AbstractList` hỗ trợ các thao tác như duyệt danh sách. Lớp vô danh (anonymous class) ghi đè `set` để cho phép thay phần tử và trả giá trị cũ.
- Danh sách giữ mảng gốc, nên thay đổi phần tử qua một phía sẽ thấy ở phía kia. Kích thước cố định. `add` ném `UnsupportedOperationException`. Truyền `null` làm giá trị mới cho `set` ở chỉ số hợp lệ sẽ ném `NullPointerException` khi Java mở hộp `Integer` thành `int`.
- Khi đọc và ghi, Java có thể phải đóng hộp (boxing) hoặc mở hộp (unboxing). Sách lưu ý chi phí của việc chuyển đổi qua lại. [Mục 20, PDF 131]

Chạy `javac ArrayViewDemo.java` rồi `java ArrayViewDemo`. Kết quả lần lượt là danh sách ban đầu, giá trị cũ do `set` trả về, giá trị mới trong mảng và danh sách sau khi ghi trực tiếp vào mảng.

```text
[7, 9]
7
11
[11, 13]
```

### 5.2. Thay chính sách tính phí giao hàng

**Ví dụ tự soạn.** Đây là ứng dụng của mẫu chiến lược (Strategy). Ví dụ sách ở Mục 42 dùng `Comparator` cho quy tắc sắp xếp. [Mục 42, PDF 230]

Lưu vào `ShippingDemo.java`.

```java
import java.util.Objects;

public class ShippingDemo {
    @FunctionalInterface
    interface ShippingPolicy {
        /** Nhận tổng tiền không âm và trả phí không âm, cùng đơn vị đồng. */
        long feeFor(long subtotalDong);
    }

    static long quoteFee(long subtotalDong, ShippingPolicy policy) {
        if (subtotalDong < 0) {
            throw new IllegalArgumentException("subtotalDong must be nonnegative");
        }
        return Objects.requireNonNull(policy, "policy").feeFor(subtotalDong);
    }

    public static void main(String[] args) {
        ShippingPolicy flatFee = subtotal -> 30_000;
        ShippingPolicy freeAboveThreshold = subtotal -> subtotal >= 500_000 ? 0 : 30_000;

        System.out.println(quoteFee(600_000, flatFee));
        System.out.println(quoteFee(600_000, freeAboveThreshold));
        System.out.println(quoteFee(499_999, freeAboveThreshold));
        System.out.println(quoteFee(500_000, freeAboveThreshold));
    }
}
```

- `ShippingPolicy` là interface hàm (functional interface). `@FunctionalInterface` yêu cầu trình biên dịch kiểm tra rằng interface vẫn phù hợp để dùng với lambda.
- `quoteFee` chặn tổng tiền âm và chính sách `null` trước khi gọi `feeFor`. Mỗi chính sách chịu trách nhiệm trả phí không âm theo đơn vị đã thỏa thuận.
- `flatFee` luôn thu 30.000 đồng. `freeAboveThreshold` miễn phí từ 500.000 đồng, bao gồm đúng ngưỡng. Hai lời gọi đầu dùng cùng tổng tiền để minh họa việc thay chính sách bằng đối số. Hai lời gọi sau kiểm tra ngay dưới ngưỡng và đúng ngưỡng.

Chạy `javac ShippingDemo.java` rồi `java ShippingDemo`. Kết quả mong đợi, theo đơn vị đồng.

```text
30000
0
30000
0
```

## 6. Các lỗi phổ biến và cách tránh

| Lỗi | Cách tránh | Căn cứ |
| --- | --- | --- |
| Coi việc biên dịch được là đã đáp ứng hợp đồng. | Ghi rõ đơn vị, miền đầu vào và kết quả. Dùng cùng một nhóm kiểm thử hợp đồng (contract tests) cho mọi chính sách, rồi bổ sung kiểm thử quy tắc riêng của từng chính sách. | Bổ sung từ Mục 20, PDF 128, 132 |
| Dùng lớp cha trừu tượng để thêm một khả năng cho nhiều lớp đã có lớp cha riêng. | Dùng interface cho khả năng đó. Cung cấp lớp khung tùy chọn nếu có hành vi dùng chung. | Mục 20, PDF 128, 131 |
| Khai báo `default equals`, `default hashCode` hoặc `default toString`. | Viết các phương thức này trong lớp hiện thực hoặc lớp khung. Interface có thể mô tả hợp đồng của chúng. | Mục 20, PDF 130, 132–133 |
| Thêm `default` vào interface đã phát hành và mặc định rằng mọi hiện thực cũ sẽ giữ đúng hành vi. | Xem lại bất biến (invariant) của các hiện thực cũ, như yêu cầu đồng bộ hóa. Sách minh họa bằng `Collection.removeIf` và lớp bao đồng bộ (synchronized wrapper). | Mục 21, PDF 133–135, tham chiếu bổ sung |
| Nhầm `List` bọc mảng là bản sao hoặc danh sách có thể thêm phần tử. | Ghi rõ đây là khung nhìn (view) dùng chung dữ liệu với mảng. Nếu cần kích thước thay đổi độc lập, hãy tạo bản sao, chẳng hạn `new ArrayList<>(view)`. | Ví dụ Adapter ở Mục 20, PDF 130–131. Cách tạo bản sao là bổ sung |
| Chọn chính sách bằng cách ép kiểu (cast) hoặc kiểm tra lớp cụ thể tại mỗi lời gọi nghiệp vụ. | Chọn đối tượng chính sách ở nơi cấu hình hoặc bên gọi. Để hàm nghiệp vụ gọi `feeFor` qua interface. | Ví dụ tự soạn ở phần 5.2, liên hệ Mục 42, PDF 230 |

## 7. So sánh các phương pháp liên quan

| Phương pháp | Cơ chế | Trường hợp phù hợp | Căn cứ |
| --- | --- | --- | --- |
| Interface và `default` | Mọi hiện thực có thể dùng hành vi chuẩn viết trên các thao tác sẵn có trong hợp đồng. | Các lớp thuộc nhiều nhánh kế thừa và có cách làm chuẩn chung. | Mục 20, PDF 128–130 |
| Abstract class làm kiểu chính | Chia sẻ trạng thái và hành vi thông qua một quan hệ lớp cha–lớp con. | Các hiện thực thực sự cùng họ và cần dùng chung trạng thái hoặc hành vi theo cơ chế kế thừa. | Mục 20, PDF 128, 130–132 |
| Interface + skeletal implementation | Bên gọi dùng interface. Lớp hiện thực có thể kế thừa lớp khung để dùng lại mã. Với mẫu phương thức khuôn (Template Method), khung gọi các thao tác nền tảng do lớp con cung cấp. | API có nhiều thao tác dẫn xuất, như `List` với `AbstractList`. | Mục 20, PDF 130–132 |
| Hiện thực đơn giản (simple implementation) | Lớp cụ thể hiện thực interface và dùng được ngay. Sách lấy `AbstractMap.SimpleEntry` làm ví dụ. | Cần một hiện thực cơ bản chạy được, đồng thời có thể kế thừa khi phù hợp. | Mục 20, PDF 133 |
| Strategy qua hợp thành (composition) | Bên gọi truyền đối tượng chính sách. Cùng luồng xử lý có thể dùng các quy tắc khác nhau giữa những lần gọi. | Quy tắc cần thay độc lập với đối tượng sử dụng, như cách so sánh hoặc tính phí. | Mục 42, PDF 230. Ví dụ tính phí là bổ sung |

**Tình trạng nguồn.** Văn bản và các đoạn mã của Mục 20 đọc được từ lớp văn bản của PDF. Các ảnh mã mà ebook dẫn bằng “Click here to view code image” chưa được xác minh trực quan. Hai sơ đồ Mermaid được soạn cho ghi chú này.
