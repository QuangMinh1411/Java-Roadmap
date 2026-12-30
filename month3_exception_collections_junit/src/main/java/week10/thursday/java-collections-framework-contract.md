# Ghi chú: Java Collections Framework (Java SE 21)

**Nguồn tham khảo:** `java.util` (Java SE 21 & JDK 21)  
**Chủ đề:** Hợp đồng (Contract) về thứ tự (Ordering) và phần tử trùng (Duplicates) của các kiểu trong Collections Framework.

---

## 1. Các Interface gốc & Hợp đồng chung

| Kiểu (Interface) | Thứ tự (Ordering) | Phần tử trùng (Duplicates) | Ghi chú đặc trưng |
| :--- | :--- | :--- | :--- |
| `Collection<E>` | Tùy triển khai | Tùy triển khai | Interface gốc trong hệ thống phân cấp collection. |
| `List<E>` | **Có thứ tự** (theo chỉ số chèn vào) | **Cho phép trùng** | Kiểm soát chính xác vị trí chèn của từng phần tử. |
| `Set<E>` | Tùy triển khai | **Không cho phép trùng** | Không chứa các cặp phần tử bằng nhau (`equals`). |
| `Queue<E>` / `Deque<E>` | FIFO / ưu tiên / 2 đầu tùy lớp | **Cho phép trùng** | Thiết kế để giữ phần tử trước khi xử lý; `Deque` thao tác ở cả 2 đầu. |
| `SequencedCollection<E>` | **Có thứ tự gặp (encounter order)** | Tùy triển khai (`SequencedSet` không trùng) | Mới trong Java 21; hỗ trợ thao tác ở cả 2 đầu và đảo ngược. |
| `Map<K, V>` | Tùy triển khai (`SequencedMap` có encounter order) | **Key không trùng**; **Value được phép trùng** | Ánh xạ cặp key-value. |

---

## 2. Các lớp triển khai phổ biến

### Nhóm `List` (theo chỉ số, cho phép trùng)
* **`ArrayList<E>`**: Mảng động (`Resizable-array`), giữ nguyên thứ tự chèn, cho phép phần tử trùng. Truy cập ngẫu nhiên nhanh (`RandomAccess`).
* **`LinkedList<E>`**: Danh sách liên kết đôi (`Doubly-linked list`), cài đặt cả `List` và `Deque`, giữ thứ tự chèn, cho phép trùng.

### Nhóm `Set` (không cho phép phần tử trùng)
* **`HashSet<E>`**: Dựa trên bảng băm (`HashMap`), **không đảm bảo thứ tự**.
* **`LinkedHashSet<E>`**: Bảng băm kết hợp danh sách liên kết, **giữ nguyên thứ tự chèn (encounter order)**.
* **`TreeSet<E>`**: Dựa trên `NavigableSet` và `TreeMap`, **luôn sắp xếp** theo thứ tự tự nhiên hoặc `Comparator`.
* **`EnumSet<E>`**: Dành riêng cho kiểu `enum`, thứ tự theo khai báo của enum.

### Nhóm `Map` (key không trùng, value được trùng)
* **`HashMap<K, V>`**: Dựa trên bảng băm, **không đảm bảo thứ tự** key.
* **`LinkedHashMap<K, V>`**: Bảng băm kết hợp danh sách liên kết, **giữ thứ tự chèn (encounter order)**.
* **`TreeMap<K, V>`**: Dựa trên `NavigableMap` (cây Đỏ-Đen / Red-Black tree), **sắp xếp key** theo thứ tự tự nhiên hoặc `Comparator`.
* **`IdentityHashMap<K, V>`**: So sánh key bằng tham chiếu (`==`) thay vì `equals()`, nên hai đối tượng khác địa chỉ bộ nhớ vẫn được coi là khác nhau dù nội dung giống nhau.
* **`EnumMap<K, V>`**: Key là kiểu `enum`, không trùng, thứ tự theo khai báo enum.

### Nhóm `Queue` / `Deque` (cho phép trùng)
* **`ArrayDeque<E>`**: Mảng động 2 đầu (`Resizable-array`), giữ thứ tự thêm vào đầu/cuối.
* **`PriorityQueue<E>`**: Hàng đợi ưu tiên dựa trên heap (`priority heap`), phần tử được lấy ra theo **thứ tự ưu tiên**, không theo thứ tự chèn.

---

## 3. Tóm tắt nhanh khi chọn kiểu dữ liệu

1. **Cần giữ thứ tự chèn & cho phép trùng:** Dùng `ArrayList` hoặc `LinkedList`.
2. **Cần loại bỏ trùng lặp, không quan tâm thứ tự:** Dùng `HashSet`.
3. **Cần loại bỏ trùng lặp & giữ thứ tự chèn:** Dùng `LinkedHashSet`.
4. **Cần loại bỏ trùng lặp & luôn sắp xếp:** Dùng `TreeSet`.
5. **Cần ánh xạ Key-Value:**
   * Nhanh, không cần thứ tự → `HashMap`
   * Giữ thứ tự chèn → `LinkedHashMap`
   * Sắp xếp theo Key → `TreeMap`
