# Ghi chú bài giảng: Thiết kế API bất biến & Bản sao phòng vệ (Items 15–17, Item 50) — Kiểm chứng tính bất biến nông với `record` và `List`

> **Lưu ý về nguồn tài liệu & phạm vi:**
> Tài liệu gốc được sử dụng là *Effective Java (3rd Edition)* của Joshua Bloch (phạm vi đến Java 9). Trong bản PDF nguồn, một số đoạn code có lỗi ký tự OCR nhẹ (ví dụ dấu `=` bị trích xuất thành `$=$` hoặc một số lớp lược bớt bằng `// Remainder omitted`), toàn bộ nội dung lý thuyết và logic code chính đều đọc được đầy đủ.
> Để đáp ứng yêu cầu bài học về **`record` và `List` như trường hợp kiểm chứng *tính bất biến nông (shallow immutability)*** — vốn là tính năng từ Java 14/16 trở lên không có trong ấn bản Java 9 của sách — tài liệu này **phân tách rõ ràng**:
> - **[Giáo trình]**: Kiến thức, ví dụ và số trang/mục trích trực tiếp từ *Effective Java (3rd Ed.)*.
> - **[Kiến thức bổ sung]**: Phần mở rộng về `record` (Java 14/16), `List.copyOf` (Java 10) và phân tích *tính bất biến nông (shallow immutability)*.

---

## 1. Mục tiêu học tập và các kiến thức tiên quyết

### 1.1. Mục tiêu học tập (Learning Objectives)
Sau khi hoàn thành bài học này, người học có thể:
1. **Áp dụng nguyên tắc *ẩn giấu thông tin (information hiding)*** để thiết kế *giao diện lập trình ứng dụng xuất khẩu (exported API)* tối giản, tách bạch hoàn toàn khỏi chi tiết cài đặt bên trong (Item 15, tr. 73–77).
2. **Loại bỏ việc lộ trường dữ liệu trực tiếp (exposed fields)** trong các lớp `public`, sử dụng *phương thức truy cập (accessor methods)* và *phương thức biến đổi (mutators)* đúng ngữ cảnh (Item 16, tr. 78–79).
3. **Thiết kế lớp bất biến (immutable class)** tuân thủ trọn vẹn 5 quy tắc vàng của Joshua Bloch, đồng thời biết khi nào cần nới lỏng có kiểm soát hoặc dùng *lớp đồng hành khả biến (mutable companion class)* để tối ưu hiệu năng (Item 17, tr. 80–86).
4. **Thực hiện *bản sao phòng vệ (defensive copy)*** đúng thứ tự tại ranh giới constructor, accessor và `readObject` để ngăn chặn *tấn công TOCTOU (Time-Of-Check/Time-Of-Use)* và bảo vệ *bất biến lớp (class invariants)* (Item 50, tr. 231–235; Item 88, tr. 353–358).
5. **[Kiến thức bổ sung]** **Nhận diện và kiểm chứng *tính bất biến nông (shallow immutability)*** trên `record` và `List` (`List.of`, `List.copyOf`, `Collections.unmodifiableList`), từ đó khắc phục triệt để lỗ hổng rò rỉ tham chiếu khả biến.

### 1.2. Kiến thức tiên quyết (Prerequisites)
- Nắm vững cú pháp Java cơ bản: lớp (*class*), giao diện (*interface*), kế thừa (*inheritance*), nạp chồng (*overloading*) và ghi đè (*overriding*).
- Hiểu mô hình bộ nhớ tham chiếu (*object reference*) trong Java (phân biệt biến tham chiếu và đối tượng trên Heap, kiểu nguyên thủy *primitive* và kiểu tham chiếu *reference type*).
- Làm quen với ngoại lệ (*exceptions*) cơ bản như `IllegalArgumentException`, `NullPointerException`, `UnsupportedOperationException` (Item 72, tr. 300–301) và bộ sưu tập (*Collections Framework*) như `List`, `Set`, `Map`.

---

## 2. Các khái niệm quan trọng và định nghĩa chính xác

Dưới đây là các khái niệm cốt lõi được định nghĩa chuẩn xác theo giáo trình và phần mở rộng:

1. **Ẩn giấu thông tin / Đóng gói (Information Hiding / Encapsulation)** *(Giáo trình — Item 15, tr. 73)*:
   Là nguyên tắc thiết kế phần mềm nền tảng [Parnas72], trong đó một thành phần (*component*) che giấu toàn bộ dữ liệu nội bộ và chi tiết cài đặt (*implementation details*) khỏi các thành phần khác, tách bạch rạch ròi giữa *API* và *cài đặt (implementation)*. Các thành phần chỉ giao tiếp qua API và không phụ thuộc vào cơ chế bên trong của nhau.

2. **API xuất khẩu (Exported API)** *(Giáo trình — Chương 1, tr. 4)*:
   Là tập hợp các phần tử API (*API elements*: lớp, giao diện, constructor, thành viên, và dạng tuần tự hóa *serialized form*) có thể truy cập từ bên ngoài *package* định nghĩa API đó (thường gồm các thành viên `public` và `protected` của các lớp/giao diện `public`). Một khi đã công bố, tác giả API phải cam kết hỗ trợ lâu dài để duy trì tính tương thích.

3. **Lớp suy biến (Degenerate Class)** *(Giáo trình — Item 16, tr. 78)*:
   Là lớp chỉ tồn tại để gom nhóm các trường dữ liệu công khai (*public instance fields*) mà không có hành vi đóng gói nào (ví dụ `class Point { public double x; public double y; }`). Loại lớp này phá vỡ *tính đóng gói (encapsulation)* và không nên để `public`.

4. **Lớp bất biến (Immutable Class)** *(Giáo trình — Item 17, tr. 80)*:
   Là lớp mà các thực thể (*instances*) của nó không thể bị sửa đổi sau khi khởi tạo. Toàn bộ thông tin trong mỗi thực thể là cố định suốt vòng đời (*lifetime*) của đối tượng, không một thay đổi trạng thái nào có thể được quan sát từ bên ngoài (ví dụ trong JDK: `String`, các lớp *boxed primitive*, `BigInteger`, `BigDecimal`).

5. **Hướng tiếp cận hàm (Functional Approach)** *(Giáo trình — Item 17, tr. 82)*:
   Là mẫu thiết kế trong đó các phương thức của lớp bất biến thực hiện phép toán và **trả về một thực thể mới** mang kết quả thay vì sửa đổi thực thể hiện tại (*operand*), đối lập với *hướng tiếp cận thủ tục/mệnh lệnh (procedural/imperative approach)*. Tên phương thức thường dùng giới từ (như `plus`, `minus`) thay vì động từ (như `add`) để nhấn mạnh không làm thay đổi trạng thái đối tượng gốc.

6. **Bản sao phòng vệ (Defensive Copy)** *(Giáo trình — Item 50, tr. 231–234)*:
   Là kỹ thuật tạo một bản sao độc lập của đối tượng khả biến (*mutable object*) khi nhận vào từ *client* (trong constructor/method) hoặc trước khi trả về cho *client* (trong accessor), nhằm bảo vệ *bất biến lớp (class invariants)* trước sự cố vô tình hoặc cố ý sửa đổi từ bên ngoài.

7. **Tấn công TOCTOU (Time-Of-Check / Time-Of-Use Attack)** *(Giáo trình — Item 50, tr. 233)*:
   Là lỗ hổng bảo mật/đồng thời xảy ra khi một luồng (*thread*) khác thay đổi giá trị của tham số khả biến trong khoảng thời gian giữa lúc kiểm tra tính hợp lệ (*validity check*) và lúc sao chép (*copy*) tham số đó.

8. **Tính bất biến nông vs. Tính bất biến sâu (Shallow Immutability vs. Deep Immutability)** *(Kiến thức bổ sung)*:
   - **Bất biến nông (Shallow Immutability)**: Các trường (*fields*) của đối tượng là `final` (không thể gán lại tham chiếu khác) hoặc cấu trúc chứa (như `List.of(...)`) không cho thêm/xoá/thay phần tử, **nhưng** các đối tượng được tham chiếu bên trong vẫn là *khả biến (mutable)* và có thể bị thay đổi trạng thái nội tại.
   - **Bất biến sâu (Deep Immutability)**: Bản thân đối tượng và **toàn bộ đồ thị đối tượng (object graph)** mà nó tham chiếu tới đều không thể bị thay đổi trạng thái từ bên ngoài (nhờ dùng hoàn toàn thành phần bất biến hoặc áp dụng *defensive copy* triệt để ở mọi biên).

9. **Java `record`** *(Kiến thức bổ sung — Java 14/16)*:
   Là một dạng lớp đặc biệt (*nominal tuple / data carrier*) trong Java hiện đại dùng để biểu diễn dữ liệu bất biến. Trình biên dịch tự động tạo lớp `final`, các trường `private final`, *canonical constructor*, các *accessor* trùng tên trường, cùng `equals`, `hashCode`, `toString`. Tuy nhiên, `record` **chỉ đảm bảo bất biến nông** nếu thành phần của nó là kiểu khả biến.

---

## 3. Giải thích nguyên lý hoạt động từng bước

Để xây dựng một API bất biến vững chắc theo *Effective Java*, giảng viên khuyến nghị sinh viên thực hiện tuần tự theo 4 bước nguyên lý dưới đây.

### Bước 1: Thu hẹp tối đa phạm vi truy cập và đóng gói trường dữ liệu (Items 15–16)
*Quy tắc vàng (Item 15, tr. 74)*: **"Làm cho mỗi lớp hoặc thành viên ít khả năng truy cập nhất có thể"** (*make each class or member as inaccessible as possible*).
1. Ở cấp *top-level class/interface*, chỉ có hai mức: `package-private` (mặc định) và `public`. Nếu lớp chỉ phục vụ nội bộ gói, hãy để `package-private` để giữ quyền thay đổi hoặc xóa bỏ trong tương lai mà không phá vỡ *client* (tr. 74). Nếu chỉ một lớp duy nhất dùng nó, cân nhắc biến thành `private static nested class` (Item 24, tr. 74).
2. Ở cấp *member* (trường, phương thức, lớp lồng), luôn mặc định đặt `private` trước; chỉ nới lên `package-private` khi lớp khác trong cùng gói thực sự cần; cực kỳ thận trọng khi dùng `protected` vì thành viên `protected` của lớp `public` là một phần của *exported API* và cam kết chi tiết cài đặt vĩnh viễn (tr. 75).
3. Trong lớp `public`, tuyệt đối không để trường khả biến là `public` (Item 16, tr. 78–79). Thay vào đó, đặt trường `private` và cung cấp *accessor* (`getX()` hoặc `x()`). Lưu ý đặc biệt với hằng số `public static final`: chỉ được phép trỏ tới kiểu nguyên thủy hoặc đối tượng bất biến; **mảng khác rỗng luôn khả biến**, nên `public static final Thing[] VALUES` là lỗ hổng bảo mật nghiêm trọng (Item 15, tr. 76).

### Bước 2: Đóng băng trạng thái đối tượng theo 5 quy tắc bất biến (Item 17, tr. 80)
Để một lớp trở nên thực sự bất biến (*immutable*), cần tuân thủ đồng thời 5 quy tắc:
1. **Không cung cấp *mutator* (setter)**: Không có phương thức nào làm thay đổi trạng thái quan sát được của đối tượng.
2. **Đảm bảo lớp không thể bị kế thừa**: Tránh trường hợp lớp con vô ý hoặc cố tình ghi đè phương thức để giả mạo sự thay đổi trạng thái. Cách phổ biến là khai báo lớp `final`, hoặc linh hoạt hơn: đặt mọi constructor là `private`/`package-private` và cung cấp *public static factory methods* (Item 1, tr. 84).
3. **Khai báo mọi trường là `final`**: Thể hiện rõ ý định thiết kế, được trình biên dịch cưỡng chế và đặc biệt cần thiết để đảm bảo *safe publication* trong *Java Memory Model* [JLS, 17.5; Goetz06, 16] khi truyền tham chiếu sang luồng khác mà không cần đồng bộ hóa (tr. 80).
4. **Khai báo mọi trường là `private`**: Ngăn *client* truy cập trực tiếp vào các đối tượng khả biến mà trường trỏ tới.
5. **Đảm bảo độc quyền truy cập đối với mọi thành phần khả biến**: Không bao giờ gán trực tiếp tham chiếu từ *client* vào trường nội bộ, và không bao giờ trả trực tiếp tham chiếu trường khả biến ra ngoài qua *accessor*. Phải thực hiện *defensive copy* tại constructor, accessor và `readObject`.

### Bước 3: Bảo vệ biên đối tượng bằng Defensive Copy và chống TOCTOU (Item 50, tr. 231–235)
Khi lớp bất biến (hoặc lớp có *invariant* chặt chẽ) buộc phải nhận hoặc trả về kiểu dữ liệu khả biến (ví dụ `java.util.Date`, mảng `T[]`, hoặc `List` khả biến):
1. **Tại đầu vào (Constructor / Setter / Method)**:
   - **Sao chép phòng vệ trước, kiểm tra hợp lệ sau**: Tạo bản sao mới của tham số khả biến trước khi thực hiện *validity check* (Item 49) trên **bản sao** chứ không phải bản gốc. Điều này đóng kín "cửa sổ dễ bị tổn thương" (*window of vulnerability*) trước tấn công *TOCTOU* từ luồng khác (tr. 233).
   - **Không dùng `clone()`** nếu kiểu tham số không phải `final` và có thể bị kế thừa bởi bên không tin cậy (ví dụ `java.util.Date` có thể bị subclass độc hại ghi lại tham chiếu `this` vào một danh sách tĩnh khi `clone()` chạy, tr. 233). Thay vào đó, dùng constructor sao chép như `new Date(start.getTime())`.
2. **Tại đầu ra (Accessor)**:
   - Trả về một bản sao phòng vệ mới (`return new Date(start.getTime());`) thay vì trả về trường nội bộ. Tại đây có thể dùng `clone()` vì ta chắc chắn kiểu thực tế của trường nội bộ là `java.util.Date`, nhưng dùng constructor hoặc *static factory* vẫn được ưu tiên hơn (Item 13, tr. 234).
3. **Tại quá trình giải tuần tự hóa (`readObject`)** *(Item 88, tr. 353–358)*:
   - Coi `readObject` như một `public constructor` nhận dòng byte. Phải gọi `s.defaultReadObject()`, sau đó *defensive copy* các trường khả biến rồi mới kiểm tra *invariant*, phòng chống tấn công chèn tham chiếu giả mạo (*rogue object references* như ví dụ `MutablePeriod`).
4. **Ngoại lệ của Defensive Copy** *(Item 50, tr. 234–235)*:
   - Nếu chi phí sao chép quá cao và lớp tin tưởng hoàn toàn bên gọi (ví dụ cùng `package`), hoặc khi phương thức thực hiện **chuyển giao quyền sở hữu (*transfer of control*)** (như *wrapper class* ở Item 18), có thể bỏ qua *defensive copy* nhưng **bắt buộc phải ghi rõ trong Javadoc** trách nhiệm không sửa đổi của *client*.

### Bước 4: Kiểm chứng tính bất biến nông trên `record` và `List` *(Kiến thức bổ sung)*
Khi chuyển sang Java hiện đại (Java 14/16+), nhiều lập trình viên lầm tưởng dùng `record` hoặc `List.of(...)` là tự động đạt được *bất biến hoàn toàn (deep immutability)*. Thực chất:
- `record` chỉ tự động thực thi **Quy tắc 1, 2, 3, 4** của Item 17, **không tự động thực thi Quy tắc 5**. Nếu một `record` chứa `Date`, `int[]`, hoặc `ArrayList`, nó chỉ có **tính bất biến nông**. Để đạt bất biến sâu, lập trình viên phải tự viết *compact constructor* để *defensive copy* đầu vào và ghi đè *accessor* để *defensive copy* đầu ra.
- Tương tự, `Collections.unmodifiableList(list)` chỉ tạo một *lớp bọc chỉ đọc (unmodifiable view)*: nếu *client* giữ tham chiếu tới `list` gốc, *client* vẫn sửa được nội dung qua `list` gốc. Còn `List.of(...)` và `List.copyOf(...)` tạo bản sao bất biến về mặt cấu trúc, nhưng nếu phần tử bên trong là đối tượng khả biến (ví dụ `List<Date>`), người dùng vẫn có thể gọi `list.get(0).setYear(78)` để làm biến đổi trạng thái bên trong danh sách.

---

## 4. Thuật toán, kiến trúc, bảng và sơ đồ quan trọng

### 4.1. Bảng tổng hợp 4 mức độ truy cập thành viên (Item 15, tr. 74–75)

Trước khi thiết kế API bất biến, cần nắm chính xác phạm vi hiển thị của từng *access modifier* trong Java để không vô tình làm rò rỉ chi tiết cài đặt ra *exported API*.

| Mức truy cập (*Access Level*) | Từ khóa (*Modifier*) | Phạm vi truy cập | Thuộc *Exported API* của lớp `public`? | Khuyến nghị sử dụng (Item 15) |
| :--- | :--- | :--- | :--- | :--- |
| Riêng tư (*Private*) | `private` | Chỉ trong *top-level class* khai báo nó | Không | Mặc định cho mọi thành viên nội bộ (trường, helper method) |
| Mặc định gói (*Package-private*) | *(không ghi)* | Mọi lớp trong cùng *package* | Không | Dùng khi các lớp cùng gói thực sự cần cộng tác hoặc phục vụ unit test cùng gói |
| Bảo vệ (*Protected*) | `protected` | Lớp con (kể cả khác gói) và cùng *package* | **Có** | Hạn chế tối đa; cam kết vĩnh viễn chi tiết cài đặt cho lớp con (Item 19) |
| Công khai (*Public*) | `public` | Mọi nơi | **Có** | Chỉ dành cho API tối giản đã thiết kế kỹ và hằng số bất biến `public static final` |

### 4.2. Sơ đồ 1: Quy trình quyết định thiết kế lớp bất biến & Defensive Copy

Sơ đồ dưới đây mô tả luồng ra quyết định từ lúc bắt đầu thiết kế lớp mới cho tới khi xử lý thành phần khả biến.

```mermaid
flowchart TD
    A[Thiết kế lớp mới] --> B{Cần thay đổi trạng thái<br/>sau khi khởi tạo?}
    B -- Không --> C[Áp dụng Item 17:<br/>final class hoặc private ctor + static factory<br/>Mọi field là private final]
    B -- Có --> D[Giới hạn mutability tối đa:<br/>Mọi field có thể thì final<br/>Không expose public mutable field - Item 16]
    C --> E{Có field nào tham chiếu<br/>tới kiểu khả biến?}
    D --> E
    E -- Không<br/>(primitive, String, Instant, enum) --> F[An toàn bất biến:<br/>Không cần Defensive Copy]
    E -- Có<br/>(Date, Array, Collection, POJO mutable) --> G[Áp dụng Item 50:<br/>Defensive Copy ở Constructor TRƯỚC validity check]
    G --> H[Defensive Copy ở Accessor<br/>hoặc trả về Unmodifiable View/Copy]
    H --> I{Có implements<br/>Serializable?}
    I -- Có --> J[Viết readObject defensive copy<br/>hoặc dùng Serialization Proxy - Item 88, 90]
    I -- Không --> K[Hoàn tất API an toàn]
    J --> K
```

### 4.3. Sơ đồ 2: Cơ chế tấn công TOCTOU & Phòng thủ bằng Defensive Copy (Item 50)

Sơ đồ tuần tự (*Sequence Diagram*) dưới đây minh họa sự khác biệt giữa việc kiểm tra hợp lệ trước khi sao chép (dễ bị tấn công *TOCTOU*) và sao chép phòng vệ trước khi kiểm tra hợp lệ (an toàn).

```mermaid
sequenceDiagram
    autonumber
    participant Client as Client / Attacker Thread
    participant Period as Period Constructor
    participant Heap as Date Object (Mutable)

    Note over Client,Heap: KỊCH BẢN LỖI (Check trước, Copy sau hoặc không Copy)
    Client->>Heap: Tạo start (2025), end (2026)
    Client->>Period: new Period(start, end)
    Period->>Heap: Kiểm tra start.compareTo(end) > 0 -> Hợp lệ!
    Client-->>Heap: [Race Condition - TOCTOU] end.setYear(1978)
    Period->>Period: Lưu tham chiếu hoặc copy sau khi check -> Lưu ngày 1978!
    Note right of Period: Invariant bị phá vỡ (start > end)!

    Note over Client,Heap: KỊCH BẢN AN TOÀN (Item 50: Copy trước, Check sau)
    Client->>Period: new Period(start, end)
    Period->>Period: this.start = new Date(start.getTime())<br/>this.end = new Date(end.getTime())
    Period->>Period: Kiểm tra this.start.compareTo(this.end) > 0
    Client-->>Heap: Sửa end gốc thành 1978
    Note right of Period: Bản sao nội bộ của Period không bị ảnh hưởng!
```

### 4.4. Sơ đồ 3: Minh hoạ tính bất biến nông (Shallow Immutability) trên `record` và `List` *(Kiến thức bổ sung)*

Sơ đồ dưới đây cho thấy vì sao một `record` hoặc `List.of(...)` vẫn có thể bị thay đổi dữ liệu ngầm bên trong nếu không sao chép phòng vệ sâu.

```mermaid
graph LR
    subgraph Record_Wrapper ["Record / Unmodifiable List (Bất biến nông)"]
        R["OrderRecord<br/>final items: List&lt;Item&gt;<br/>final createdAt: Date"]
        L["List.of(item1)"]
    end

    subgraph Mutable_Heap ["Đối tượng khả biến trên Heap"]
        D["Date (createdAt)<br/>setTime(...) ĐƯỢC PHÉP!"]
        I["Item (item1)<br/>setPrice(...) ĐƯỢC PHÉP!"]
    end

    R -- "final reference (không gán lại được)" --> D
    R -- "final reference" --> L
    L -- "tham chiếu phần tử khả biến" --> I
    Client["Client giữ tham chiếu gốc<br/>hoặc gọi record.createdAt()"] -. "Sửa trực tiếp trạng thái nội tại" .-> D
    Client -. "list.get(0).setPrice(0)" .-> I
```

---

## 5. Ví dụ code có giải thích từng phần và kết quả mong đợi

### Ví dụ 1 (Giáo trình — Item 15, tr. 76 & Item 16, tr. 78–79): Bảo vệ mảng hằng số và đóng gói trường dữ liệu

Đoạn code dưới đây trích từ Item 15 minh họa lỗi bảo mật phổ biến khi xuất khẩu hằng số dạng mảng:

```java
// Lỗ hổng bảo mật tiềm ẩn! (Item 15, tr. 76)
public static final Thing[] VALUES = { ... };
```

**Giải thích:** Dù `VALUES` là `final`, từ khóa `final` chỉ ngăn việc gán biến `VALUES` sang mảng khác; **nội dung các phần tử bên trong mảng khác rỗng vẫn luôn khả biến**. Bất kỳ *client* nào cũng có thể ghi đè `VALUES[0] = null;`.

**Hai cách khắc phục trong giáo trình (Item 15, tr. 76):**

```java
// Cách 1: Chuyển mảng thành private và xuất khẩu List bất biến (unmodifiable view)
private static final Thing[] PRIVATE_VALUES = { ... };
public static final List<Thing> VALUES =
        Collections.unmodifiableList(Arrays.asList(PRIVATE_VALUES));

// Cách 2: Chuyển mảng thành private và trả về bản sao qua phương thức public
private static final Thing[] PRIVATE_VALUES = { ... };
public static final Thing[] values() {
    return PRIVATE_VALUES.clone();
}
```

- **Cách 1** trả về `List<Thing>` không thể thêm/xóa/thay thế phần tử (nếu gọi `VALUES.set(0, ...)` sẽ ném `UnsupportedOperationException`).
- **Cách 2** trả về một mảng mới thông qua `clone()` mỗi lần gọi, phù hợp nếu *client* cần làm việc với kiểu mảng truyền thống.

Trong Item 16 (tr. 78–79), Joshua Bloch cũng so sánh lớp `Time` để lộ trường `public final` (gây tranh cãi — *questionable*):

```java
// Lớp public để lộ trường bất biến — gây tranh cãi (Item 16, tr. 78-79)
public final class Time {
    private static final int HOURS_PER_DAY    = 24;
    private static final int MINUTES_PER_HOUR = 60;

    public final int hour;
    public final int minute;

    public Time(int hour, int minute) {
        if (hour < 0 || hour >= HOURS_PER_DAY)
            throw new IllegalArgumentException("Hour: " + hour);
        if (minute < 0 || minute >= MINUTES_PER_HOUR)
            throw new IllegalArgumentException("Min: " + minute);
        this.hour = hour;
        this.minute = minute;
    }
}
```

Mặc dù `Time` đảm bảo bất biến `hour` và `minute`, nó đánh mất khả năng thay đổi biểu diễn nội bộ trong tương lai (ví dụ chuyển sang lưu tổng số phút từ nửa đêm) mà không phá vỡ API.

---

### Ví dụ 2 (Giáo trình — Item 17, tr. 81–85): Lớp bất biến `Complex`, biến thể *static factory* và `safeInstance`

Lớp `Complex` minh họa trọn vẹn 5 quy tắc tạo lớp bất biến và *hướng tiếp cận hàm (functional approach)*:

```java
// Lớp số phức bất biến (Item 17, tr. 81-82)
public final class Complex {
    private final double re;
    private final double im;

    public static final Complex ZERO = new Complex(0, 0);
    public static final Complex ONE  = new Complex(1, 0);
    public static final Complex I    = new Complex(0, 1);

    public Complex(double re, double im) {
        this.re = re;
        this.im = im;
    }

    public double realPart()      { return re; }
    public double imaginaryPart() { return im; }

    public Complex plus(Complex c) {
        return new Complex(re + c.re, im + c.im);
    }

    public Complex minus(Complex c) {
        return new Complex(re - c.re, im - c.im);
    }

    public Complex times(Complex c) {
        return new Complex(re * c.re - im * c.im,
                           re * c.im + im * c.re);
    }

    public Complex dividedBy(Complex c) {
        double tmp = c.re * c.re + c.im * c.im;
        return new Complex((re * c.re + im * c.im) / tmp,
                           (im * c.re - re * c.im) / tmp);
    }

    @Override public boolean equals(Object o) {
        if (o == this)
            return true;
        if (!(o instanceof Complex))
            return false;
        Complex c = (Complex) o;
        return Double.compare(c.re, re) == 0
            && Double.compare(c.im, im) == 0;
    }

    @Override public int hashCode() {
        return 31 * Double.hashCode(re) + Double.hashCode(im);
    }

    @Override public String toString() {
        return "(" + re + " + " + im + "i)";
    }
}
```

**Biến thể dùng *static factory* thay cho `final` class (Item 17, tr. 84):**

```java
// Lớp bất biến với static factory thay vì constructor công khai
public class Complex {
    private final double re;
    private final double im;

    private Complex(double re, double im) {
        this.re = re;
        this.im = im;
    }

    public static Complex valueOf(double re, double im) {
        return new Complex(re, im);
    }
    // Phần còn lại giữ nguyên
}
```

**Giải thích từng phần:**
1. `private Complex(...)` + `valueOf(...)`: Chặn kế thừa từ ngoài *package* (*effectively final*) nhưng vẫn cho phép nhiều lớp con `package-private` nội bộ và dễ bổ sung *caching* sau này.
2. `private final double re, im`: Tuân thủ Quy tắc 3 và 4.
3. `plus`, `minus`, `times`, `dividedBy`: Trả về `new Complex(...)`, giữ nguyên thực thể hiện tại (Quy tắc 1).
4. `ZERO`, `ONE`, `I`: Tận dụng lợi thế chia sẻ tự do đối tượng bất biến (tr. 83).

**Kiểm tra lớp con giả mạo (Item 17, tr. 85):** Vì `BigInteger` và `BigDecimal` ra đời trước khi nguyên tắc bất biến được hiểu thấu đáo nên chúng không phải `final`. Nếu API nhận `BigInteger val` từ *client* không tin cậy, phải sao chép phòng vệ:

```java
public static BigInteger safeInstance(BigInteger val) {
    return val.getClass() == BigInteger.class ?
            val : new BigInteger(val.toByteArray());
}
```

---

### Ví dụ 3 (Giáo trình — Item 50, tr. 231–234): Lớp `Period` bị tấn công và cách sửa bằng Defensive Copy

**Phiên bản lỗi (Item 50, tr. 231–232):**

```java
// Lớp Period "bất biến" bị lỗi!
public final class Period {
    private final Date start;
    private final Date end;

    public Period(Date start, Date end) {
        if (start.compareTo(end) > 0)
            throw new IllegalArgumentException(start + " after " + end);
        this.start = start;
        this.end   = end;
    }

    public Date start() { return start; }
    public Date end()   { return end; }
}
```

**Hai cuộc tấn công (Item 50, tr. 232–233):**

```java
// Tấn công 1: Sửa tham số sau khi truyền vào constructor
Date start = new Date();
Date end = new Date();
Period p = new Period(start, end);
end.setYear(78); // Thay đổi nội bộ của p thành năm 1978!

// Tấn công 2: Sửa thông qua accessor
Period p2 = new Period(new Date(), new Date());
p2.end().setYear(78); // Thay đổi trực tiếp field end bên trong p2!
```

**Kết quả trước khi sửa:** `p` và `p2` có `end` bị lùi về năm 1978 (nhỏ hơn `start`), phá vỡ *bất biến lớp* `start <= end`.

**Phiên bản đã sửa (Item 50, tr. 232–234):**

```java
// Constructor đã sửa: defensive copy TRƯỚC khi kiểm tra hợp lệ
public Period(Date start, Date end) {
    this.start = new Date(start.getTime());
    this.end   = new Date(end.getTime());

    if (this.start.compareTo(this.end) > 0)
        throw new IllegalArgumentException(this.start + " after " + this.end);
}

// Accessor đã sửa: trả về defensive copy của trường nội bộ khả biến
public Date start() {
    return new Date(start.getTime());
}

public Date end() {
    return new Date(end.getTime());
}
```

**Kết quả mong đợi sau khi sửa:** Cả hai cuộc tấn công `end.setYear(78)` và `p2.end().setYear(78)` đều chỉ tác động lên đối tượng `Date` bên ngoài; trạng thái `start` và `end` bên trong `Period` hoàn toàn giữ nguyên năm hiện tại. *(Lưu ý của sách, tr. 232: Trong Java 8+, nên dùng `Instant`, `LocalDateTime`, hoặc `ZonedDateTime` vốn đã bất biến để không cần defensive copy).*

---

### Ví dụ 4 (Kiến thức bổ sung — Tự thiết kế minh họa): Kiểm chứng tính bất biến nông trên `record` và `List`

Đoạn code dưới đây minh họa cách một `record` kết hợp `List.of(...)` vẫn bị xuyên thủng tính bất biến nếu phần tử hoặc thành phần bên trong là khả biến:

```java
import java.util.*;

// [Kiến thức bổ sung] Ví dụ kiểm chứng tính bất biến nông trên record & List
public class ShallowImmutabilityDemo {

    // 1. Record BẤT BIẾN NÔNG: Date và List<StringBuilder> đều khả biến
    record ShallowEvent(String name, Date eventDate, List<StringBuilder> tags) {}

    // 2. Record BẤT BIẾN SÂU (tuân thủ Item 17 Quy tắc 5 + Item 50)
    record SafeEvent(String name, Date eventDate, List<String> tags) {
        // Compact constructor: defensive copy trước khi gán
        SafeEvent {
            Objects.requireNonNull(name);
            eventDate = new Date(eventDate.getTime()); // defensive copy Date
            tags = List.copyOf(tags); // tạo bản sao List bất biến (Java 10+), chặn null
        }

        // Override accessor để defensive copy đầu ra cho thành phần khả biến
        @Override
        public Date eventDate() {
            return new Date(eventDate.getTime());
        }
        // tags() không cần override vì List.copyOf trả về Unmodifiable List chứa String (bất biến)
    }

    public static void main(String[] args) {
        Date d = new Date();
        List<StringBuilder> mutableTags = new ArrayList<>();
        mutableTags.add(new StringBuilder("Java"));

        ShallowEvent shallow = new ShallowEvent("Workshop", d, mutableTags);
        // Xuyên thủng bất biến của record nông:
        d.setYear(78);                                // Sửa Date từ ngoài
        mutableTags.add(new StringBuilder("Hacked")); // Sửa List gốc từ ngoài
        shallow.tags().get(0).append("!");            // Sửa nội dung phần tử trong List
        System.out.println("Shallow: " + shallow);

        // Kiểm chứng SafeEvent:
        Date safeDate = new Date();
        List<String> safeTags = new ArrayList<>(List.of("Java", "API"));
        SafeEvent safe = new SafeEvent("Workshop", safeDate, safeTags);
        safeDate.setYear(78);
        safeTags.add("Hacked");
        safe.eventDate().setYear(78);
        System.out.println("Safe: " + safe);
    }
}
```

**Kết quả mong đợi khi chạy chương trình:**
- Dòng `Shallow:` in ra `eventDate` đã bị đổi thành năm `1978` và `tags` biến thành `[Java!, Hacked]` dù `ShallowEvent` là `record`.
- Dòng `Safe:` in ra `eventDate` giữ nguyên ngày giờ hiện tại và `tags` giữ nguyên `[Java, API]`. Nếu thử gọi `safe.tags().add("X")`, JVM sẽ ném `UnsupportedOperationException`.

---

## 6. Các lỗi phổ biến và cách tránh

1. **Lỗi xuất khẩu hằng số mảng `public static final` (Item 15, tr. 76)**:
   - *Nguyên nhân*: Nghĩ rằng `final` làm mảng bất biến.
   - *Cách tránh*: Chuyển mảng thành `private` và xuất khẩu qua `Collections.unmodifiableList(Arrays.asList(...))` hoặc `List.of(...)` (Java 9+), hoặc trả về `PRIVATE_VALUES.clone()`.

2. **Lỗi trả về tham chiếu trường khả biến từ IDE-generated getter (Item 15, tr. 76; Item 50, tr. 233)**:
   - *Nguyên nhân*: IDE tự sinh `public Date getStart() { return start; }` hoặc `public Thing[] getValues() { return values; }`.
   - *Cách tránh*: Luôn kiểm tra kiểu trả về của getter; nếu là kiểu khả biến (mảng, `Date`, `Collection`), phải trả về *defensive copy* hoặc *unmodifiable view/copy*.

3. **Lỗi kiểm tra hợp lệ trước khi sao chép phòng vệ — Lỗ hổng TOCTOU (Item 50, tr. 233)**:
   - *Nguyên nhân*: Viết `if (start.compareTo(end) > 0) throw...` rồi mới sao chép `this.start = new Date(...)`.
   - *Cách tránh*: Luôn thực hiện *defensive copy* ở dòng đầu tiên của constructor, sau đó mới kiểm tra hợp lệ trên các bản sao nội bộ.

4. **Lỗi dùng `clone()` để defensive copy tham số không `final` (Item 50, tr. 233)**:
   - *Nguyên nhân*: Tham số kiểu `Date` (không `final`) có thể là một lớp con độc hại ghi đè `clone()` để rò rỉ tham chiếu.
   - *Cách tránh*: Dùng constructor sao chép hoặc *static factory* thay vì `clone()` tại đầu vào constructor.

5. **Lỗi kế thừa làm hỏng lớp bất biến (Item 17, tr. 80, 85)**:
   - *Nguyên nhân*: Lớp bất biến không khai báo `final` và vẫn có constructor `public`/`protected` (ví dụ lịch sử của `BigInteger`/`BigDecimal`).
   - *Cách tránh*: Khai báo lớp `final` hoặc ẩn constructor (`private`) và dùng *static factory*. Khi nhận `BigInteger`/`BigDecimal` từ nguồn không tin cậy, dùng kiểm tra `val.getClass() == BigInteger.class`.

6. **Lỗi lạm dụng `Collections.unmodifiableList` mà vẫn giữ tham chiếu gốc *(Kiến thức bổ sung)***:
   - *Nguyên nhân*: `Collections.unmodifiableList(list)` chỉ là lớp bọc (*view*) chứ không sao chép dữ liệu.
   - *Cách tránh*: Dùng `List.copyOf(list)` (Java 10+) hoặc `Collections.unmodifiableList(new ArrayList<>(list))` để cắt đứt hoàn toàn tham chiếu với danh sách gốc của *client*.

7. **Lỗi nhầm lẫn `record` là bất biến sâu *(Kiến thức bổ sung)***:
   - *Nguyên nhân*: Tin rằng `record` tự động bảo vệ mọi trường bên trong.
   - *Cách tránh*: Chỉ dùng các kiểu bất biến làm thành phần của `record` (như `String`, `Instant`, `BigDecimal`, `List<String>` qua `List.copyOf`); nếu bắt buộc dùng kiểu khả biến, phải viết *compact constructor* và ghi đè *accessor* để *defensive copy*.

---

## 7. So sánh các công nghệ và phương pháp liên quan

### 7.1. Hai cách ngăn kế thừa cho lớp bất biến (Item 17, tr. 80, 84)

| Tiêu chí | Khai báo `public final class` | Constructor `private` + `public static` factory |
| :--- | :--- | :--- |
| **Cơ chế chặn kế thừa** | Cưỡng chế trực tiếp bởi trình biên dịch (`final`) | Lớp ngoài package không thể kế thừa vì không có constructor `public`/`protected` (*effectively final*) |
| **Độ linh hoạt cài đặt** | Chỉ có 1 lớp cài đặt duy nhất | Có thể trả về nhiều lớp con `package-private` khác nhau tùy ngữ cảnh |
| **Khả năng tối ưu (Caching)** | Hạn chế (constructor luôn tạo đối tượng mới) | Dễ dàng bổ sung *instance caching* (Flyweight, Item 1) sau này mà không đổi API |
| **Khuyến nghị (Item 17)** | Đơn giản, phù hợp đa số lớp giá trị nhỏ | **Lựa chọn linh hoạt nhất** cho các API cần tiến hóa lâu dài |

### 7.2. So sánh các kỹ thuật bảo vệ tập hợp & mảng (Item 15, tr. 76 + Kiến thức bổ sung)

| Phương pháp | Nguồn | Ngăn sửa cấu trúc List? | Độc lập với nguồn gốc (Copy)? | Bảo vệ được phần tử khả biến bên trong? |
| :--- | :--- | :--- | :--- | :--- |
| `PRIVATE_VALUES.clone()` | Giáo trình (Item 15) | Không áp dụng (trả về mảng mới) | **Có** (mảng mới, *shallow copy*) | Không |
| `Collections.unmodifiableList(list)` | Giáo trình (Item 15) | **Có** | **Không** (chỉ là *view*) | Không |
| `List.of(...)` / `List.copyOf(list)` | Java 9 (`List.of`) / Java 10 (`copyOf`, Bổ sung) | **Có** | **Có** | Không (vẫn là *bất biến nông*) |
| Deep copy từng phần tử vào `List.copyOf` | Kiến thức bổ sung | **Có** | **Có** | **Có** (đạt *bất biến sâu*) |

### 7.3. Lớp bất biến truyền thống (Item 17) vs. Java `record` *(Kiến thức bổ sung)*

| Tiêu chí | Lớp bất biến truyền thống (Item 17) | Java `record` (Java 14/16+) |
| :--- | :--- | :--- |
| **Mã nguồn (*Boilerplate*)** | Tự viết `final` class, `private final` fields, constructor, getters, `equals`, `hashCode`, `toString` | Tự động sinh toàn bộ từ phần khai báo header |
| **Kiểm soát bất biến** | Toàn quyền kiểm soát, hỗ trợ cả *lazy caching* (như `hashCode` ẩn, tr. 85) | Không thể khai báo thêm *instance field* không nằm trong header |
| **Xử lý thành phần khả biến** | Tự viết defensive copy trong constructor & getter | Mặc định chỉ **bất biến nông**; vẫn phải tự viết *compact constructor* & override accessor |
| **Phù hợp khi nào** | Đối tượng có logic phức tạp, *static factory* đa hình, hoặc cần *lazy cache* | *Value object / Data carrier* thuần túy, cấu trúc phẳng, thành phần đã bất biến |

### 7.4. Đối tượng bất biến vs. Lớp đồng hành khả biến khi xử lý nhiều bước (Item 17, tr. 83–84)

- **`BigInteger` vs. `BitSet`**: Đổi 1 bit trên `BigInteger` 1 triệu bit (`flipBit(0)`) tốn thời gian và bộ nhớ tỉ lệ thuận với toàn bộ kích thước đối tượng vì phải tạo thực thể mới; trong khi `BitSet.flip(0)` thực hiện trong thời gian hằng số $O(1)$ (tr. 83–84).
- **`String` vs. `StringBuilder`**: Khi ghép chuỗi nhiều bước, tạo `String` trung gian ở mỗi bước gây tốn kém; Java cung cấp *lớp đồng hành khả biến công khai (public mutable companion class)* là `StringBuilder` (thay cho `StringBuffer` lỗi thời) để lắp ghép hiệu quả rồi mới chuyển sang `String` bất biến (tr. 84).

---

## 8. 10 câu hỏi ôn tập kèm đáp án

1. **Câu 1 (Item 15):** Tại sao mức truy cập `protected` trên một thành viên của lớp `public` lại làm tăng đáng kể rủi ro so với `package-private`?
   - **Đáp án:** Vì thành viên `protected` thuộc về *exported API* của lớp và đại diện cho một cam kết công khai về chi tiết cài đặt (*implementation detail*); tác giả phải hỗ trợ nó vĩnh viễn để không làm hỏng lớp con bên ngoài (Item 15, tr. 75).

2. **Câu 2 (Item 15):** Khai báo `public static final Thing[] VALUES = { ... };` có an toàn không? Nêu 2 cách sửa theo giáo trình.
   - **Đáp án:** Không an toàn vì mảng khác rỗng luôn khả biến (*mutable*), *client* có thể thay đổi phần tử trong mảng. Hai cách sửa: (1) chuyển mảng thành `private` và xuất khẩu `Collections.unmodifiableList(Arrays.asList(PRIVATE_VALUES))`; hoặc (2) cung cấp phương thức `public` trả về `PRIVATE_VALUES.clone()` (Item 15, tr. 76).

3. **Câu 3 (Item 16):** Khi nào một lớp được phép để lộ trường dữ liệu (*exposed fields*) trực tiếp thay vì dùng *accessor methods*?
   - **Đáp án:** Khi lớp đó là `package-private` hoặc `private nested class`, vì mọi mã nguồn phụ thuộc đều nằm gói gọn trong package hoặc lớp bao ngoài, có thể sửa đổi biểu diễn nội bộ mà không ảnh hưởng *exported API* (Item 16, tr. 78).

4. **Câu 4 (Item 17):** Liệt kê 5 quy tắc để tạo một lớp bất biến theo Joshua Bloch.
   - **Đáp án:** (1) Không cung cấp *mutators*; (2) Đảm bảo lớp không thể bị kế thừa; (3) Mọi trường đều `final`; (4) Mọi trường đều `private`; (5) Đảm bảo độc quyền truy cập đối với mọi thành phần khả biến (Item 17, tr. 80).

5. **Câu 5 (Item 17):** Vì sao *Java Memory Model* yêu cầu các trường của lớp bất biến nên là `final`?
   - **Đáp án:** Để đảm bảo hành vi đúng đắn khi tham chiếu đến một thực thể mới tạo được truyền từ luồng này sang luồng khác mà không cần đồng bộ hóa tường minh (*safe publication*, Item 17, tr. 80).

6. **Câu 6 (Item 17):** Làm thế nào lớp bất biến vẫn có thể *cache* giá trị `hashCode()` trong một trường không `final` mà không vi phạm tinh thần bất biến?
   - **Đáp án:** Quy tắc cốt lõi là không phương thức nào được gây ra *thay đổi trạng thái quan sát được từ bên ngoài* (*externally visible change*). Do đối tượng bất biến nên kết quả tính `hashCode()` luôn giống nhau; việc tính lười (*lazy initialization*) và lưu vào trường nội bộ không làm thay đổi trạng thái quan sát được (Item 17, tr. 85).

7. **Câu 7 (Item 50):** Tại sao trong constructor của `Period`, ta phải thực hiện *defensive copy* **trước** khi kiểm tra điều kiện `start.compareTo(end) > 0`?
   - **Đáp án:** Để chống tấn công *TOCTOU (Time-Of-Check/Time-Of-Use)*: ngăn luồng khác sửa đổi đối tượng `Date` gốc trong khoảng thời gian giữa lúc kiểm tra hợp lệ và lúc sao chép (Item 50, tr. 233).

8. **Câu 8 (Item 50):** Tại sao không nên dùng `start.clone()` để sao chép phòng vệ tham số `Date` trong constructor của `Period`?
   - **Đáp án:** Vì `java.util.Date` không phải `final`, kẻ tấn công có thể truyền vào một lớp con của `Date` có phương thức `clone()` độc hại (ví dụ tự lưu tham chiếu vào danh sách tĩnh để theo dõi và sửa đổi sau này) (Item 50, tr. 233).

9. **Câu 9 (Kiến thức bổ sung):** Sự khác biệt lớn nhất về mặt tham chiếu giữa `Collections.unmodifiableList(list)` và `List.copyOf(list)` là gì?
   - **Đáp án:** `Collections.unmodifiableList(list)` chỉ trả về một *view* bọc quanh `list` gốc; nếu *client* còn giữ tham chiếu `list` gốc thì vẫn sửa được dữ liệu bên trong. `List.copyOf(list)` tạo một bản sao độc lập mới, cắt đứt liên kết với `list` gốc.

10. **Câu 10 (Kiến thức bổ sung):** Một `record` có trường `List<Date> dates` được khởi tạo bằng `List.copyOf(dates)` có đạt *bất biến sâu* chưa? Tại sao?
    - **Đáp án:** Chưa. Đây vẫn là *bất biến nông* vì `List.copyOf` chỉ ngăn thêm/xóa/thay phần tử trong danh sách, nhưng từng đối tượng `Date` bên trong vẫn khả biến và có thể bị sửa qua `record.dates().get(0).setTime(...)`.

---

## 9. 5 bài tập thực hành tăng dần độ khó

*(Các bài tập dưới đây do giảng viên thiết kế dựa trên nguyên lý của giáo trình và kiến thức bổ sung).*

1. **Bài 1 (Mức Cơ bản — Item 15 & 16):** Cho lớp `public class Config { public String host; public int port; public static final String[] ROLES = {"ADMIN", "USER"}; }`. Hãy tái cấu trúc lớp này theo đúng chuẩn Item 15 và Item 16 (thu hẹp truy cập, dùng accessor, bảo vệ mảng hằng số).
2. **Bài 2 (Mức Trung bình — Item 17):** Thiết kế lớp bất biến `Money` (gồm `BigDecimal amount`, `String currency`) sử dụng *private constructor* + *static factory* `Money.of(...)` và các phép toán theo hướng hàm `plus(Money)`, `minus(Money)` (ném `IllegalArgumentException` nếu khác loại tiền tệ). Nhớ áp dụng `safeInstance` nếu nhận `BigDecimal` từ nguồn bên ngoài.
3. **Bài 3 (Mức Trung bình khá — Item 50):** Viết một lớp `EventWindow` nhận vào `Date start`, `Date end` và mảng `String[] participants`. Áp dụng *defensive copy* chuẩn xác trong constructor (chống TOCTOU) và các accessor, đồng thời viết một đoạn `main` chứng minh mọi nỗ lực thay đổi `Date` hoặc mảng sau khi khởi tạo đều thất bại.
4. **Bài 4 (Mức Khá — Kiến thức bổ sung về `record`):** Định nghĩa `record Invoice(String id, Date issuedAt, List<String> items)` và viết một bài kiểm thử (*unit test* hoặc `main`) chứng minh lỗ hổng *bất biến nông* nếu không có *compact constructor*. Sau đó sửa lại `Invoice` để đạt *bất biến sâu* hoàn toàn.
5. **Bài 5 (Mức Nâng cao — Tổng hợp & `List` chứa phần tử khả biến):** Cho `record TeamSchedule(String teamName, List<Period> slots)` trong đó `Period` là lớp `Period` ở Ví dụ 3 (hoặc tự cài đặt một lớp `MutableTask` có `setTitle()`). Hãy thiết kế `TeamSchedule` sao cho không ai có thể sửa danh sách `slots` lẫn nội dung bên trong từng phần tử của `slots`, ngay cả khi giữ tham chiếu gốc trước khi truyền vào.

---

## 10. Mini Project: Thiết kế Core API bất biến cho Hệ thống Đặt vé & Lịch trình Sự kiện (*Event Ticketing & Schedule API*)

*(Mini project tự thiết kế nhằm áp dụng tổng hợp Items 15–17, Item 50 và kiểm chứng bất biến nông trên `record`/`List`).*

### 10.1. Bối cảnh & Yêu cầu kiến trúc
Xây dựng thư viện lõi `com.eventcore.api` quản lý thông tin sự kiện, khung giờ tổ chức và danh sách hạng vé phát hành. Hệ thống phải chạy an toàn trong môi trường đa luồng (*multithreaded*), không cho phép *client* làm sai lệch dữ liệu giá vé hoặc thời gian sự kiện sau khi khởi tạo.

### 10.2. Các thành phần cần xây dựng
1. **`Money` (Item 17 — Static Factory & Functional Approach)**:
   - Biểu diễn giá vé bất biến (`long amountInCents`, `String currency`), dùng `private constructor` + `Money.of(...)`, cung cấp `ZERO` constant và `plus`, `multiply`.
2. **`EventPeriod` (Item 50 — Defensive Copy & TOCTOU)**:
   - Nhận `Date start` và `Date end` (giả lập tích hợp với hệ thống cũ dùng `java.util.Date`). Bắt buộc *defensive copy* trước khi kiểm tra `start <= end`, và *defensive copy* trong `start()`, `end()`.
3. **`TicketTier` (Kiến thức bổ sung — `record` bất biến)**:
   - `record TicketTier(String tierName, Money price, int quota)` với *compact constructor* kiểm tra `quota >= 0` và `tierName` không rỗng.
4. **`EventSchedule` (`record` kết hợp `List` kiểm chứng bất biến sâu)**:
   - Chứa `String eventId`, `EventPeriod period`, `List<TicketTier> tiers`, và một danh sách tag `List<String> tags`.
   - Sử dụng *compact constructor* với `List.copyOf(...)` để chặn `null` và chặn sửa cấu trúc danh sách từ bên ngoài.
   - Đóng gói mọi lớp hỗ trợ nội bộ bằng `package-private` hoặc `private static nested class` (Item 15).

### 10.3. Bộ kiểm thử nghiệm thu (Acceptance Test Checklist)
1. Truyền `Date` vào `EventPeriod`, sau đó gọi `date.setYear(78)` -> `EventPeriod` không đổi.
2. Lấy `period.end().setYear(78)` -> `EventPeriod` không đổi.
3. Truyền `List<TicketTier>` khả biến vào `EventSchedule`, sau đó gọi `list.clear()` -> `EventSchedule.tiers()` vẫn nguyên vẹn.
4. Gọi `schedule.tiers().add(...)` -> Ném `UnsupportedOperationException`.
5. Gọi `tier.price().plus(...)` -> Tạo `Money` mới, `TicketTier` gốc không đổi giá.
