# Thiết Kế Quan Hệ Hợp Thành (Composition): `Cart` — `CartLine` — `Product`

> Mã nguồn kiểm chứng:
> - Sản phẩm: [Product.java](Product.java)
> - Dòng hàng trong giỏ: [CartLine.java](CartLine.java)
> - Giỏ hàng: [Cart.java](Cart.java)
> - Chương trình kiểm chứng: [CartDemo.java](CartDemo.java)

---

## 1. Sơ đồ lớp (UML Class Diagram — Composition *has-a*)

```mermaid
classDiagram
    class Cart {
        -lines : List~CartLine~
        +addItem(product : Product, quantity : int) : CartLine
        +addLine(line : CartLine) : CartLine
        +getLines() : List~CartLine~
        +getLineCount() : int
        +getTotalQuantity() : int
        +getTotal() : BigDecimal
    }

    class CartLine {
        -product : Product
        -quantity : int
        +CartLine(product : Product, quantity : int)
        +getProduct() : Product
        +getQuantity() : int
        +getLineTotal() : BigDecimal
    }

    class Product {
        -code : String
        -name : String
        -unitPrice : BigDecimal
        +Product(name : String, unitPrice : BigDecimal)
        +Product(code : String, name : String, unitPrice : BigDecimal)
        +getCode() : String
        +getName() : String
        +getUnitPrice() : BigDecimal
    }

    Cart "1" *-- "0..*" CartLine : has-a (Composition)
    CartLine "0..*" --> "1" Product : has-a (Composition)
```

---

## 2. Các bất biến (Invariants) và Xác thực trước khi thêm

| Lớp | Bất biến được bảo vệ | Hành vi khi vi phạm |
| :--- | :--- | :--- |
| **`Product`** | `code`, `name` không rỗng/trắng; `unitPrice != null` và `unitPrice >= 0` (`BigDecimal`). | Ném `IllegalArgumentException` ngay tại hàm tạo. |
| **`CartLine`** | `product != null`; `quantity >= 1` (chặn `0` và số âm); mọi trường đều `private final` (bất biến). | Ném `IllegalArgumentException` ngay tại hàm tạo, không thể tồn tại `CartLine` có `quantity = 0`. |
| **`Cart`** | `addItem(product, quantity)` kiểm tra `quantity >= 1` **trước khi** tạo và thêm vào `lines`; `getLines()` trả về `List.copyOf(lines)`. | Ném `IllegalArgumentException` và giữ nguyên danh sách & tổng tiền của giỏ hàng; chặn sửa trực tiếp danh sách từ bên ngoài (`UnsupportedOperationException`). |

---

## 3. Minh họa phép tính tổng tiền giỏ hàng

| Sản phẩm (`Product`) | Đơn giá (`unitPrice`) | Số lượng (`quantity`) | Thành tiền (`getLineTotal()`) |
| :--- | :---: | :---: | :---: |
| `Sổ tay` (`P01`) | `10` | `2` | `20` |
| `Bút bi` (`P02`) | `5` | `3` | `15` |
| **Tổng cộng (`Cart.getTotal()`)** | — | **`5`** | **`35`** |

$$\text{total} = 10 \times 2 + 5 \times 3 = 20 + 15 = 35$$
