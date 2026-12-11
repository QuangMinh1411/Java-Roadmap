# Thiết Kế `Address` Bất Biến & `CustomerSnapshot` — Khi Nào Không Cần và Khi Nào Cần Deep Copy

> Mã nguồn kiểm chứng:
> - Địa chỉ bất biến: [Address.java](Address.java)
> - Đối tượng nguồn khả biến: [Customer.java](Customer.java)
> - Ảnh chụp bất biến: [CustomerSnapshot.java](CustomerSnapshot.java)
> - Địa chỉ khả biến đối chứng: [MutableAddress.java](MutableAddress.java)
> - Chương trình kiểm chứng: [CustomerSnapshotDemo.java](CustomerSnapshotDemo.java)
>
> Tham chiếu lý thuyết:
> - Chương 8 — Composition (*has-a*, Mục 8.13) & `record` (Mục 8.20): [Custom Class.md](../../Custom%20Class.md)
> - Effective Java — Items 15–17 (*Immutable classes can be shared freely*) & Item 50 (*Defensive copies*): [immutability-defensive-copy.md](../../immutability-defensive-copy.md)

---

## 1. Sơ đồ lớp (UML Class Diagram — Composition *has-a*)

```mermaid
classDiagram
    class Address {
        <<record / deeply immutable>>
        -street : String
        -city : String
        -postalCode : String
        +Address(street : String, city : String, postalCode : String)
        +withStreet(newStreet : String) : Address
        +withCity(newCity : String) : Address
        +withPostalCode(newPostalCode : String) : Address
        +format() : String
    }

    class Customer {
        <<mutable source>>
        -id : String
        -fullName : String
        -address : Address
        +setFullName(fullName : String) : void
        +setAddress(address : Address) : void
        +toSnapshot() : CustomerSnapshot
    }

    class CustomerSnapshot {
        <<record / deeply immutable>>
        -customerId : String
        -fullName : String
        -address : Address
        +CustomerSnapshot(customerId : String, fullName : String, address : Address)
        +from(source : Customer)$ : CustomerSnapshot
    }

    Customer "0..*" --> "1" Address : has-a (trỏ tới Address mới khi đổi)
    CustomerSnapshot "0..*" --> "1" Address : has-a (chia sẻ an toàn)
    Customer ..> CustomerSnapshot : tạo ảnh chụp toSnapshot()
```

---

## 2. Tại sao sửa đối tượng nguồn `Customer` KHÔNG làm `CustomerSnapshot` đổi?

### Cơ chế bộ nhớ (Heap) khi `Address` là bất biến

```mermaid
flowchart LR
    subgraph Before ["Thời điểm T0 (vừa chụp snapshot)"]
        C0["Customer (nguồn)"]
        S0["CustomerSnapshot T0"]
        A0["Address A0 (45 Nguyễn Huệ, TP.HCM)"]
        C0 -->|address| A0
        S0 -->|chia sẻ trực tiếp| A0
    end

    subgraph After ["Thời điểm T1 (sửa Customer nguồn)"]
        C1["Customer (đã đổi tên & địa chỉ)"]
        S1["CustomerSnapshot T0 (KHÔNG ĐỔI)"]
        A0_after["Address A0 (45 Nguyễn Huệ, TP.HCM)"]
        A1["Address A1 (99 Trần Hưng Đạo, Đà Nẵng)"]
        C1 -->|gán tham chiếu mới| A1
        S1 -->|vẫn giữ nguyên| A0_after
    end
```

1. **Chia sẻ tự do không cần deep copy (Effective Java Item 17, tr. 83)**:
   - `Address` là `record` (`final`, mọi trường `private final String`, không có setter). Không tồn tại cách nào để thay đổi nội dung bên trong đối tượng `Address A0` trên Heap.
   - Do đó, tại thời điểm `T0`, `CustomerSnapshot` có thể lưu trực tiếp tham chiếu `A0` (`snapshot.address() == customer.getAddress()`) mà **không tốn chi phí tạo bản sao phòng vệ**.
2. **Thay đổi trên `Customer` chỉ thay đổi tham chiếu, không làm biến đổi `A0`**:
   - Khi `Customer` đổi địa chỉ (`customer.setAddress(oldAddr.withCity("Đà Nẵng"))`), phương thức `withCity` tạo ra một đối tượng `Address A1` **mới** (hướng tiếp cận hàm — Item 17).
   - `Customer` trỏ trường `address` sang `A1`, còn `CustomerSnapshot T0` vẫn giữ tham chiếu tới `A0` nguyên vẹn.

---

## 3. Khi nào BẮT BUỘC phải dùng Deep Copy?

Nếu thành phần địa chỉ được thiết kế là lớp **khả biến** (`MutableAddress` có `setStreet`, `setCity`), việc chia sẻ tham chiếu sẽ phá vỡ tính bất biến của snapshot:

- **Lỗ hổng 1 (từ đối tượng nguồn)**: `sourceAddr.setCity("Hải Phòng")` thay đổi trực tiếp trạng thái đối tượng trên Heap mà `ShallowMutableSnapshot` đang dùng chung.
- **Lỗ hổng 2 (từ accessor)**: `shallowSnapshot.address().setStreet("88 Lạch Tray")` thay đổi trực tiếp trường nội bộ của snapshot thông qua đối tượng trả về từ accessor.

Để khắc phục khi buộc phải dùng thành phần khả biến (Effective Java Item 50), cần **deep copy ở cả 2 biên**:
1. **Biên đầu vào (Constructor)**: sao chép bằng *copy constructor* `address = new MutableAddress(address)` (không dùng `clone()` nếu lớp không `final`).
2. **Biên đầu ra (Accessor)**: ghi đè `address()` trả về `new MutableAddress(address)` để không bao giờ rò rỉ tham chiếu nội bộ ra ngoài.

---

## 4. Bảng tổng kết so sánh 3 cách thiết kế

| Tiêu chí | `CustomerSnapshot` + `Address` bất biến | `ShallowMutableSnapshot` + `MutableAddress` | `DeepCopiedSnapshot` + `MutableAddress` |
| :--- | :--- | :--- | :--- |
| Sửa đối tượng nguồn (`Customer` / `sourceAddr`) | Snapshot **không đổi** | Snapshot **bị đổi ngầm** | Snapshot **không đổi** |
| Thử sửa qua accessor (`snapshot.address()`) | Không có mutator (`with...` tạo mới) | Snapshot **bị đổi ngầm** | Snapshot **không đổi** |
| Cần deep copy ở constructor & accessor? | **Không** (chia sẻ tham chiếu an toàn) | Thiếu (lỗi thiết kế) | **Có** (bắt buộc ở cả 2 biên) |
| Hiệu năng & bộ nhớ | Tối ưu nhất (zero-copy sharing) | Không an toàn | Tốn cấp phát bản sao mỗi lần tạo & gọi accessor |
| Khuyến nghị (Item 17 & Item 50) | **Ưu tiên số 1** | Tuyệt đối tránh | Chỉ dùng khi không thể đổi kiểu thành phần sang bất biến |
