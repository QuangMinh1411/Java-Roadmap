# Effective Java — Mục 18 và Mục 20

Nguồn là *Effective Java*, Joshua Bloch, ấn bản thứ ba, Chương 4, trong PDF đã cung cấp.

| Phần giáo trình | Tên mục gốc | Vị trí trong tệp PDF |
| --- | --- | --- |
| Mục 18 | Favor composition over inheritance | Trang PDF 115–122 |
| Mục 20 | Prefer interfaces to abstract classes | Trang PDF 128–133 |

Số trang PDF đếm từ đầu tệp, bao gồm trang bìa. Các dẫn nguồn dưới đây dùng số mục và số trang PDF để tra cứu trực tiếp. Nhãn **Giáo trình** chỉ phần tóm lược hoặc chuyển thể nội dung sách. Nhãn **Bổ sung** chỉ diễn giải sư phạm và nhận xét mở rộng. Các sơ đồ Mermaid được tự soạn từ nội dung đã đọc.

## 1. Mục tiêu học tập và kiến thức tiên quyết

Sau bài học, người học có thể:

- Giải thích vì sao kế thừa hiện thực (implementation inheritance) có thể làm lớp con phụ thuộc vào chi tiết nội bộ của lớp cha, qua lỗi đếm đôi trong `InstrumentedHashSet`. [Giáo trình, Mục 18, PDF 116–118]
- Thiết kế lớp bao (wrapper class) bằng hợp thành (composition) và chuyển tiếp lời gọi (forwarding), đồng thời nhận diện giới hạn của cách này trong cơ chế gọi lại (callback). [Giáo trình, Mục 18, PDF 118–121]
- Chọn giao diện (interface) để định nghĩa kiểu có nhiều hiện thực, kết hợp các khả năng độc lập và cung cấp hành vi dùng chung khi thích hợp. [Giáo trình, Mục 20, PDF 128–130]
- Kết hợp interface với hiện thực khung (skeletal implementation) để vừa giữ lựa chọn hiện thực linh hoạt vừa tái sử dụng mã. [Giáo trình, Mục 20, PDF 130–133]

**Kiến thức tiên quyết — bổ sung sư phạm.** Cần biết `extends`, `implements`, `super`, `@Override`, constructor, tham chiếu đối tượng (object reference), đa hình (polymorphism), kiểu tổng quát (generics), `Set`, `List` và ngoại lệ (exception). Khi đọc `super.addAll`, cần nhớ rằng phương thức lớp cha vẫn có thể gọi một phương thức đã bị lớp con ghi đè.

## 2. Các khái niệm quan trọng, định nghĩa chính xác

| Khái niệm | Định nghĩa, ý nghĩa | Nguồn |
| --- | --- | --- |
| Kế thừa hiện thực (implementation inheritance) | Lớp con `extends` lớp cha để thừa hưởng hiện thực và trở thành kiểu con của lớp cha. Đây là nghĩa của từ inheritance được bàn trong Mục 18. | Mục 18, PDF 116 |
| Kế thừa kiểu qua interface (interface inheritance) | Lớp `implements` interface hoặc interface con `extends` interface khác. Những rủi ro của việc thừa hưởng hiện thực lớp cha trong Mục 18 không tự động áp dụng cho quan hệ này. | Mục 18, PDF 116 |
| Đóng gói (encapsulation) | Giới hạn sự phụ thuộc từ bên ngoài vào chi tiết hiện thực. Lớp con dễ bị ràng buộc vào cách lớp cha tự gọi các phương thức của nó. | Mục 18, PDF 116–118 |
| Hợp thành (composition) | Đối tượng mới giữ một tham chiếu riêng tới đối tượng cung cấp chức năng cần dùng. Trong ví dụ sách, lớp bao giữ một `Set`. | Mục 18, PDF 118–120 |
| Chuyển tiếp (forwarding) | Phương thức trên đối tượng bao gọi phương thức tương ứng trên đối tượng được chứa và trả kết quả. | Mục 18, PDF 118–120 |
| Lớp bao (wrapper), mẫu trang trí (Decorator) | Đối tượng bao giữ đối tượng khác có cùng interface và bổ sung chức năng, như đếm số lần yêu cầu thêm phần tử. | Mục 18, PDF 120 |
| Ủy quyền (delegation) | Sách lưu ý composition kết hợp forwarding thường được gọi lỏng là delegation. Theo nghĩa kỹ thuật mà Mục 18 dùng, wrapper phải truyền chính nó cho đối tượng được bọc mới là delegation. | Mục 18, PDF 120 |
| Hợp đồng interface (interface contract) | Các yêu cầu hành vi mà một hiện thực phải tuân thủ bên cạnh các chữ ký phương thức, ví dụ quy tắc `equals` của `Map.Entry`. Biên dịch thành công chỉ xác nhận một phần các yêu cầu này. | Mục 20, PDF 128, 132. Câu về kiểm tra biên dịch là diễn giải bổ sung |
| Khả năng bổ sung (mixin) | Một kiểu mà lớp có thể hiện thực bên cạnh kiểu chính để công bố khả năng tùy chọn, như `Comparable`. | Mục 20, PDF 128 |
| Phương thức mặc định (default method) | Phương thức thực thể có thân trong interface, cung cấp hiện thực mà lớp có thể dùng hoặc ghi đè. Java hỗ trợ từ phiên bản 8. | Mục 20, PDF 128–130 |
| Thao tác nền tảng (primitive operation) | Thao tác cơ sở dùng để hiện thực các thao tác còn lại. Trong ngữ cảnh này, primitive không chỉ kiểu dữ liệu `int`, `boolean`. | Mục 20, PDF 131–132. Phân biệt thuật ngữ là bổ sung |
| Hiện thực khung (skeletal implementation) | Hiện thực chung xây trên các thao tác nền tảng. Thường đặt trong lớp trừu tượng `AbstractX`, ví dụ `AbstractList`. | Mục 20, PDF 130–132 |

## 3. Giải thích nguyên lý hoạt động từng bước

### 3.1. Mục 18 — lỗi phát sinh từ việc lớp cha tự gọi phương thức

**Giáo trình.** `InstrumentedHashSet` kế thừa `HashSet`, ghi đè cả `add` và `addAll` để đếm số lượt thử thêm phần tử. Với ba phần tử đưa vào `addAll`, sách thu được bộ đếm bằng 6. [Mục 18, PDF 116–117]

1. `InstrumentedHashSet.addAll` cộng kích thước tập đầu vào, tức cộng 3.
2. Phương thức đó gọi `super.addAll`.
3. Trong hiện thực được sách phân tích, `addAll` của lớp cha gọi `add` cho từng phần tử.
4. Cơ chế phân giải lời gọi khi chạy (dynamic dispatch) đưa các lời gọi đó vào `InstrumentedHashSet.add`.
5. Mỗi lời gọi cộng thêm 1. Bộ đếm đạt 6, trong khi tập chỉ có 3 phần tử.

Bỏ phần ghi đè `addAll` có thể cho kết quả đúng trên hiện thực này, nhưng lớp con vẫn phụ thuộc vào chi tiết tự gọi (self-use) của lớp cha. Viết lại `addAll` bằng vòng lặp có thể tốn công, dễ sai và không giải quyết toàn bộ rủi ro khi lớp cha thay đổi. [Mục 18, PDF 117–118]

### 3.2. Mục 18 — giải quyết bằng composition và forwarding

**Giáo trình.** Tách hai trách nhiệm thành `ForwardingSet` và `InstrumentedSet`. [Mục 18, PDF 118–120]

1. `ForwardingSet` hiện thực `Set`, giữ một `Set` trong trường `private final` và chuyển tiếp các thao tác.
2. `InstrumentedSet` kế thừa lớp chuyển tiếp do mình kiểm soát để thêm bộ đếm vào `add` và `addAll`.
3. `InstrumentedSet.addAll` tăng bộ đếm rồi chuyển tiếp thẳng tới `addAll` của tập bên trong.
4. Nếu tập bên trong tự gọi `add`, đối tượng nhận lời gọi là chính tập đó. Lời gọi không quay về `InstrumentedSet.add`.
5. Có thể chọn `HashSet`, `TreeSet` hoặc một `Set` sẵn có làm đối tượng được bọc.

**Bổ sung.** Bộ đếm của ví dụ đo số lượt thử thêm qua wrapper. Phần tử trùng vẫn được tính. Nếu mã khác giữ tham chiếu tới tập gốc và sửa trực tiếp, wrapper không ghi nhận thay đổi đó. Với thao tác thất bại giữa chừng, cách tăng bộ đếm trước lời gọi cũng cần được mô tả rõ trong hợp đồng nghiệp vụ.

### 3.3. Mục 20 — tách định nghĩa kiểu khỏi lựa chọn hiện thực

**Giáo trình.** Một lớp có thể hiện thực nhiều interface dù đã có lớp cha riêng. Sách minh họa hai khả năng `Singer` và `Songwriter`, rồi kết hợp chúng trong `SingerSongwriter`. Điều này hỗ trợ mô hình kiểu không bị ép vào một cây phân cấp cứng. [Mục 20, PDF 128–129]

Quy trình cung cấp hành vi dùng chung được sách mô tả như sau:

1. Đọc hợp đồng của interface và xác định các thao tác nền tảng.
2. Hiện thực các hành vi suy ra được từ chúng bằng `default` trong interface khi phù hợp.
3. Nếu còn hành vi dùng chung chưa thể đặt trong interface, cung cấp lớp trừu tượng hiện thực khung.
4. Lớp cụ thể chọn kế thừa lớp khung hoặc hiện thực interface trực tiếp.
5. Nếu lớp cụ thể đã có lớp cha, nó có thể chuyển tiếp lời gọi tới đối tượng lớp trong riêng tư kế thừa lớp khung. Sách gọi kỹ thuật này là mô phỏng đa kế thừa (simulated multiple inheritance). [Mục 20, PDF 130–133]

Với `Map.Entry`, sách chọn `getKey`, `getValue` và tùy chọn `setValue` làm thao tác cơ sở. Lớp `AbstractMapEntry` cung cấp `equals`, `hashCode`, `toString`, đồng thời cho `setValue` mặc định ném `UnsupportedOperationException`. Quy tắc so sánh xét cả khóa và giá trị. Mã băm kết hợp mã băm khóa và giá trị bằng phép XOR. [Mục 20, PDF 132–133]

## 4. Thuật toán, kiến trúc, bảng và sơ đồ quan trọng

### 4.1. Luồng đếm đôi so với luồng chuyển tiếp

Sơ đồ tự soạn từ Mục 18, PDF 116–120. Nhánh kế thừa mô tả hiện thực `HashSet` được sách phân tích.

```mermaid
flowchart TD
    A["Yêu cầu addAll với 3 phần tử"] --> B{"Thiết kế đang dùng"}
    B -->|Kế thừa HashSet| C["Lớp con cộng 3"]
    C --> D["super.addAll gọi add của lớp con 3 lần"]
    D --> E["Bộ đếm bằng 6"]
    B -->|Wrapper| F["Wrapper cộng 3"]
    F --> G["Chuyển tiếp tới tập bên trong"]
    G --> H["Tập bên trong tự xử lý, bộ đếm bằng 3"]
```

### 4.2. Kiến trúc interface và hiện thực khung

Sơ đồ tự soạn từ Mục 20, PDF 130–131. Mũi tên nét đứt với tam giác biểu diễn hiện thực interface. Mũi tên liền với tam giác biểu diễn kế thừa lớp.

```mermaid
classDiagram
    class List {
        <<interface>>
    }
    class AbstractList {
        <<abstract>>
    }
    class ArrayView
    class DirectList
    List <|.. AbstractList
    AbstractList <|-- ArrayView
    List <|.. DirectList
```

`ArrayView` và `DirectList` là tên minh họa tự đặt. Lựa chọn kế thừa `AbstractList` thuộc về lớp hiện thực, còn bên sử dụng có thể giữ tham chiếu kiểu `List`. [Diễn giải từ Mục 20, PDF 130–131]

| Vấn đề thiết kế | Hướng giải quyết được hai mục hỗ trợ | Nguồn |
| --- | --- | --- |
| Bổ sung chức năng cho nhiều hiện thực `Set` | Lớp bao cùng interface, chứa tập được chọn | Mục 18, PDF 118–120 |
| Tổ hợp nhiều khả năng độc lập | Interface và interface con kết hợp nhiều interface | Mục 20, PDF 128–129 |
| Có `n` khả năng độc lập | Tránh tạo lớp riêng cho mọi tổ hợp, vì có thể có tới 2ⁿ tổ hợp | Mục 20, PDF 129 |
| Chia sẻ mã nhưng vẫn cho phép cách hiện thực riêng | Interface đi kèm `default` và lớp khung tùy chọn | Mục 20, PDF 130–133 |
| Quyết định có nên kế thừa lớp | Kiểm tra quan hệ kiểu con thực sự và việc lớp cha được thiết kế, tài liệu hóa cho kế thừa | Mục 18, PDF 121–122 |

## 5. Ví dụ code có giải thích và kết quả mong đợi

### 5.1. Mục 18 — tái hiện lỗi và sửa bằng wrapper

**Chuyển thể từ giáo trình.** Ví dụ giữ cơ chế `InstrumentedHashSet`, `ForwardingSet` và `InstrumentedSet` ở Mục 18, PDF 116–120. Các lớp được đặt lồng trong một lớp chạy độc lập, bổ sung `main`, dùng `Arrays.asList` để chạy với Java 8, thêm kiểm tra `null` và thử chèn trùng. Tên lớp được rút gọn để dễ đọc.

Lưu mã vào `SetDemo.java`, chạy `javac SetDemo.java` rồi `java SetDemo`.

```java
import java.util.*;

public class SetDemo {
    static class BrokenSet<E> extends HashSet<E> {
        private int attempts;

        @Override public boolean add(E value) {
            attempts++;
            return super.add(value);
        }

        @Override public boolean addAll(Collection<? extends E> values) {
            attempts += values.size();
            return super.addAll(values);
        }
    }

    static class ForwardingSet<E> implements Set<E> {
        private final Set<E> delegate;

        ForwardingSet(Set<E> delegate) {
            this.delegate = Objects.requireNonNull(delegate);
        }

        public int size() { return delegate.size(); }
        public boolean isEmpty() { return delegate.isEmpty(); }
        public boolean contains(Object value) { return delegate.contains(value); }
        public Iterator<E> iterator() { return delegate.iterator(); }
        public Object[] toArray() { return delegate.toArray(); }
        public <T> T[] toArray(T[] array) { return delegate.toArray(array); }
        public boolean add(E value) { return delegate.add(value); }
        public boolean remove(Object value) { return delegate.remove(value); }
        public boolean containsAll(Collection<?> values) {
            return delegate.containsAll(values);
        }
        public boolean addAll(Collection<? extends E> values) {
            return delegate.addAll(values);
        }
        public boolean retainAll(Collection<?> values) {
            return delegate.retainAll(values);
        }
        public boolean removeAll(Collection<?> values) {
            return delegate.removeAll(values);
        }
        public void clear() { delegate.clear(); }
        @Override public boolean equals(Object other) {
            return delegate.equals(other);
        }
        @Override public int hashCode() { return delegate.hashCode(); }
        @Override public String toString() { return delegate.toString(); }
    }

    static class CountingSet<E> extends ForwardingSet<E> {
        private int attempts;

        CountingSet(Set<E> delegate) {
            super(delegate);
        }

        @Override public boolean add(E value) {
            attempts++;
            return super.add(value);
        }

        @Override public boolean addAll(Collection<? extends E> values) {
            attempts += values.size();
            return super.addAll(values);
        }
    }

    public static void main(String[] args) {
        List<String> words = Arrays.asList("Snap", "Crackle", "Pop");
        BrokenSet<String> broken = new BrokenSet<>();
        broken.addAll(words);
        System.out.println("broken=" + broken.attempts);

        CountingSet<String> counted = new CountingSet<>(new HashSet<>());
        counted.addAll(words);
        System.out.println("wrapped=" + counted.attempts);
        System.out.println("size=" + counted.size());
        System.out.println("duplicateAdded=" + counted.add("Snap"));
        System.out.println("attempts=" + counted.attempts);
        System.out.println("size=" + counted.size());
    }
}
```

Kết quả mong đợi trên hiện thực `HashSet` có cơ chế tự gọi được sách phân tích:

```text
broken=6
wrapped=3
size=3
duplicateAdded=false
attempts=4
size=3
```

- `BrokenSet` tăng bộ đếm tại hai điểm trong cùng một chuỗi lời gọi. `super` chọn hiện thực `addAll` của lớp cha, nhưng các lời gọi `add` bên trong vẫn có thể tới phương thức ghi đè.
- `ForwardingSet` hiện thực đầy đủ các phương thức trừu tượng của `Set`, gồm cả `equals` và `hashCode` theo hợp đồng tập hợp. `CountingSet` tập trung vào trách nhiệm bổ sung.
- Đổi đối số constructor thành `new TreeSet<>()` cho phép dùng tập có thứ tự với cùng lớp đếm. Đây là tính linh hoạt sách nêu ở PDF 120.
- Lần thêm `"Snap"` thứ hai trả `false` vì phần tử đã tồn tại. Số lượt thử tăng lên 4 và kích thước giữ ở 3. Phần chạy minh họa trường hợp trùng được bổ sung cho ghi chú.

### 5.2. Mục 20 — dùng hiện thực khung để tạo khung nhìn danh sách

**Chuyển thể từ giáo trình.** Mục 20, PDF 130–131 có `intArrayAsList` dựa trên `AbstractList`. Đoạn dưới đổi tên biến, bọc trong chương trình chạy được và bổ sung các lệnh in kết quả. Dùng `new AbstractList<Integer>()` để tương thích Java 8. Sách lưu ý cú pháp diamond với lớp vô danh trong ví dụ gốc cần Java 9 trở lên.

Lưu mã vào `ArrayViewDemo.java`, chạy `javac ArrayViewDemo.java` rồi `java ArrayViewDemo`.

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

            @Override public Integer set(int index, Integer value) {
                int oldValue = values[index];
                values[index] = value;
                return oldValue;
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

Kết quả mong đợi:

```text
[7, 9]
7
11
[11, 13]
```

- `List<Integer>` là kiểu trả về mà bên gọi sử dụng. Lớp vô danh (anonymous class) kế thừa `AbstractList<Integer>` để dùng lại hành vi chung.
- `get` và `size` cung cấp hai thao tác nền tảng. `set` bổ sung khả năng thay phần tử và trả giá trị cũ. Các thao tác như duyệt và biểu diễn chuỗi có thể dùng hiện thực được thừa hưởng.
- Mảng gốc và danh sách chia sẻ dữ liệu. Thay qua `set` làm mảng đổi, thay trực tiếp mảng cũng hiện ra khi đọc danh sách. Đây là khung nhìn (view).
- Giá trị đi qua quá trình đóng hộp (boxing) và mở hộp (unboxing). Sách cảnh báo chi phí chuyển đổi. [Mục 20, PDF 131]
- **Bổ sung về hành vi biên.** Danh sách có kích thước cố định. `add` ném `UnsupportedOperationException`. Gán `null` qua `set` với chỉ số hợp lệ ném `NullPointerException` khi mở hộp. Ví dụ không cung cấp đồng bộ hóa cho truy cập đồng thời.

## 6. Các lỗi phổ biến và cách tránh

| Lỗi hoặc hiểu nhầm | Cách tránh | Căn cứ |
| --- | --- | --- |
| Ghi đè nhiều phương thức mà không biết chúng tự gọi nhau | Dùng composition và forwarding khi mở rộng một lớp bên ngoài chưa được thiết kế cho kế thừa. Nếu kế thừa, cần đọc cam kết về self-use. | Mục 18, PDF 116–118, 122 |
| Đồng nhất số lượt thử thêm với kích thước tập | Định nghĩa rõ ý nghĩa bộ đếm, thử thêm phần tử trùng và thao tác xóa. | Mục 18, PDF 116–117. Cách kiểm tra là bổ sung |
| Cho rằng wrapper quan sát mọi sửa đổi của tập gốc | Kiểm soát các đường truy cập tới đối tượng được bọc. Tài liệu hóa phạm vi đo là những lời gọi qua wrapper. | Bổ sung từ kiến trúc ở Mục 18, PDF 118–120 |
| Dùng wrapper trong framework callback mà bỏ qua `this` | Kiểm tra đối tượng nào đăng ký tham chiếu cho callback. Nếu đối tượng bên trong truyền chính nó, callback có thể đi vòng qua wrapper. Sách gọi đây là SELF problem. | Mục 18, PDF 120–121 |
| Cho lớp `extends` chỉ để dùng vài phương thức | Kiểm tra quan hệ kiểu con thực sự (is-a) và hợp đồng lớp cha. Có thể giữ đối tượng trong trường riêng nếu nó chỉ là thành phần hiện thực. | Mục 18, PDF 121–122 |
| Cho rằng một lớp phải kế thừa lớp khung để hiện thực interface | Cho phép hiện thực trực tiếp interface hoặc chuyển tiếp tới một đối tượng lớp trong kế thừa lớp khung. | Mục 20, PDF 131 |
| Khai báo `default equals`, `default hashCode`, `default toString` | Đặt hiện thực các phương thức này trong lớp cụ thể hoặc lớp khung. | Mục 20, PDF 130, 132–133 |
| Dùng interface để giữ trạng thái theo từng đối tượng | Đặt trường thực thể (instance field) trong lớp hiện thực hoặc lớp khung. | Mục 20, PDF 130 |
| Cung cấp `default` hoặc lớp khung mà thiếu tài liệu cho việc ghi đè | Mô tả cơ chế hiện thực và các lời gọi có thể bị ghi đè, sử dụng `@implSpec` phù hợp. | Mục 20, PDF 130, 133, dẫn sang Mục 19 |

**Bổ sung về kiểm thử hợp đồng (contract testing).** Khi thay `HashSet` bằng `TreeSet`, cần kiểm tra lại điều kiện đầu vào của tập, như khả năng so sánh các phần tử. Cùng một interface vẫn cho phép các hiện thực có những điều kiện được hợp đồng cho phép. Khi đo lường hoặc kiểm soát truy cập, cần kiểm tra cả phương thức mặc định mới mà API có thể cung cấp và các đường sửa dữ liệu qua iterator.

## 7. So sánh các công nghệ hoặc phương pháp liên quan

| Tiêu chí | Kế thừa lớp (class inheritance) | Hợp thành và chuyển tiếp (composition and forwarding) | Interface và hiện thực khung |
| --- | --- | --- | --- |
| Mối quan hệ | Lớp con là kiểu con của lớp cha | Đối tượng chứa một thành phần và gọi nó | Interface định nghĩa kiểu, lớp khung hỗ trợ tái sử dụng mã |
| Phụ thuộc hiện thực | Có thể phụ thuộc self-use của lớp cha | Chủ yếu dựa vào hợp đồng của đối tượng được chứa | Phụ thuộc lớp khung nếu chọn kế thừa, có thể hiện thực trực tiếp |
| Lựa chọn nền tảng | Gắn với lớp cha trực tiếp | Có thể bọc các hiện thực phù hợp với interface | Có thể có nhiều hiện thực ở nhiều nhánh lớp |
| Dùng chung trạng thái | Qua lớp cha theo quy tắc truy cập | Mỗi đối tượng quản lý trạng thái riêng | Lớp khung có thể có trạng thái, interface không có instance field |
| Trường hợp tiêu biểu | Lớp khung được thiết kế cho kế thừa | `InstrumentedSet` bọc một `Set` | `List` đi kèm `AbstractList` |
| Điểm phải xem xét | Quan hệ is-a, thiết kế và tài liệu cho kế thừa | Công viết forwarding, callback và đường truy cập trực tiếp | Chọn thao tác nền tảng, giới hạn `default`, tài liệu cho lớp khung |
| Nguồn | Mục 18, PDF 116–118, 121–122 | Mục 18, PDF 118–121 | Mục 20, PDF 128–133 |

| Mẫu hoặc cách làm | Mục đích, ví dụ | Nguồn |
| --- | --- | --- |
| Trang trí (Decorator) | Bao một đối tượng cùng interface để thêm chức năng, như bộ đếm cho `Set` | Mục 18, PDF 120 |
| Chuyển đổi (Adapter) | Cho bên gọi dùng đối tượng qua một giao diện khác, như xem `int[]` dưới dạng `List<Integer>` | Mục 20, PDF 131 |
| Phương thức khuôn (Template Method) | Hiện thực hành vi chung trên các thao tác nền tảng mà lớp cụ thể cung cấp | Mục 20, PDF 130–132 |
| Hiện thực đơn giản (simple implementation) | Một lớp cụ thể dùng được ngay và được thiết kế để kế thừa, ví dụ `AbstractMap.SimpleEntry` | Mục 20, PDF 133 |

**Liên hệ hai mục — diễn giải sư phạm.** Interface cung cấp kiểu chung để lớp bao và đối tượng được bọc cùng đáp ứng. Composition giúp bổ sung hành vi quanh nhiều hiện thực của kiểu đó. Lớp khung cung cấp thêm một lựa chọn để tác giả hiện thực dùng lại mã. Việc `InstrumentedSet` kế thừa `ForwardingSet` và lớp bọc mảng kế thừa `AbstractList` minh họa các trường hợp kế thừa có mục đích và cơ chế rõ ràng.

**Tình trạng đọc nguồn.** Đã đọc lớp văn bản của toàn bộ Mục 18 và Mục 20, gồm các đoạn mã được trích xuất. Các ảnh mã được ebook dẫn bằng “Click here to view code image” chưa được xác minh trực quan. Các sơ đồ trong ghi chú là minh họa tự soạn. Hai chương trình Java được chuyển thể và phần kết quả chạy được bổ sung để phục vụ học tập.
