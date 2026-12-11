# Sơ Đồ Lớp & 10 Ca Kiểm Thử — `Account` (`BigDecimal`)

> Mã nguồn triển khai:
> - **Domain Entity:** [Account.java](Account.java)
> - **Immutable Record:** [Transaction.java](Transaction.java)
> - **Enum:** [TransactionType.java](TransactionType.java)
> - **Driver / Kiểm thử 10 ca:** [AccountDemo.java](AccountDemo.java)

---

## 1. Sơ đồ lớp UML (Class Diagram)

```mermaid
classDiagram
    class TransactionType {
        <<enumeration>>
        OPEN
        DEPOSIT
        WITHDRAW
        -description : String
        +getDescription() : String
    }

    class Transaction {
        <<record>>
        -type : TransactionType
        -amount : BigDecimal
        -balanceBefore : BigDecimal
        -balanceAfter : BigDecimal
        -timestamp : LocalDateTime
        +type() : TransactionType
        +amount() : BigDecimal
        +balanceBefore() : BigDecimal
        +balanceAfter() : BigDecimal
        +timestamp() : LocalDateTime
        +toString() : String
    }

    class Account {
        +MONEY_SCALE : int$
        +ZERO_BALANCE : BigDecimal$
        -totalAccountsCreated : int$
        -accountNumber : String
        -ownerName : String
        -balance : BigDecimal
        -transactions : List~Transaction~
        +Account(accountNumber : String, ownerName : String)
        +Account(accountNumber : String, ownerName : String, initialBalance : BigDecimal)
        +getAccountNumber() : String
        +getOwnerName() : String
        +setOwnerName(ownerName : String) : void
        +getBalance() : BigDecimal
        +getTransactions() : List~Transaction~
        +getTotalAccountsCreated() : int$
        +deposit(amount : BigDecimal) : void
        +withdraw(amount : BigDecimal) : void
        +equals(o : Object) : boolean
        +hashCode() : int
        +toString() : String
    }

    class AccountDemo {
        +main(args : String[])$ : void
    }

    Account "1" *-- "1..*" Transaction : composition (has-a)
    Transaction --> TransactionType : uses
    AccountDemo ..> Account : verifies 10 cases
```

---

## 2. Nguyên lý thiết kế OOP & Bảo vệ bất biến

1. **Dùng `BigDecimal` cho tiền tệ** *(Custom Class.md – Mục 8.5.2)*: Tránh sai số dấu phẩy động của `double`/`float`, luôn chuẩn hóa thang đo `2` chữ số thập phân (`100.00`, `150.00`, `110.00`, `0.00`) và dùng `compareTo(...)` khi so sánh giá trị.
2. **Đóng gói & Ủy quyền hàm tạo** *(Objects.md & Custom Class.md – Mục 8.8, 8.10, 8.16, 8.18)*:
   - Mọi trường dữ liệu đều `private`; `accountNumber` là `final`; `totalAccountsCreated` là `static`.
   - Hàm tạo 2 tham số `Account(accountNumber, ownerName)` ủy quyền sang hàm tạo 3 tham số qua `this(accountNumber, ownerName, ZERO_BALANCE)`.
3. **Kiểm tra trước khi cập nhật (Atomic State Preservation)**:
   - `deposit(amount)` từ chối `null`, `<= 0` bằng `IllegalArgumentException`.
   - `withdraw(amount)` từ chối `null`, `<= 0` bằng `IllegalArgumentException`, và từ chối `amount > balance` bằng `IllegalStateException`.
   - Mọi ca bị từ chối đều dừng trước khi gán `this.balance` và trước khi thêm vào `this.transactions`, đảm bảo **trạng thái hoàn toàn không đổi**.
4. **Defensive Copy & Bất biến sâu** *(immutability-defensive-copy.md – Items 15, 17, 50)*:
   - Vì `BigDecimal` không phải `final`, `Account` thực hiện `defensiveCopyBigDecimal(...)` khi nhận thực thể thuộc lớp con không tin cậy.
   - `getTransactions()` trả về `List.copyOf(transactions)` chứa các `record Transaction` bất biến sâu, ngăn mã ngoài sửa trực tiếp lịch sử giao dịch.

---

## 3. Bảng 10 ca kiểm thử trạng thái trước / sau

| Ca | Thao tác | Số dư trước | Số dư sau | Kết quả | Ngoại lệ / Ghi chú bảo toàn trạng thái |
| :---: | :--- | :---: | :---: | :---: | :--- |
| `1` | `new Account("ACC-001", "Nguyễn Minh An", 100.00)` | `-` | **`100.00`** | **Thành công** | Khởi tạo số dư ban đầu `100.00`, ghi nhận 1 giao dịch `OPEN` |
| `2` | `deposit(50.00)` | `100.00` | **`150.00`** | **Thành công** | Nạp tiền hợp lệ (`100.00 + 50.00 = 150.00`) |
| `3` | `deposit(0.00)` | `150.00` | **`150.00`** | **Từ chối** | `IllegalArgumentException`: tiền nạp `<= 0`, số dư & lịch sử **không đổi** |
| `4` | `deposit(-25.00)` | `150.00` | **`150.00`** | **Từ chối** | `IllegalArgumentException`: tiền nạp âm, số dư & lịch sử **không đổi** |
| `5` | `withdraw(40.00)` | `150.00` | **`110.00`** | **Thành công** | Rút tiền hợp lệ (`150.00 - 40.00 = 110.00`) |
| `6` | `withdraw(0.00)` | `110.00` | **`110.00`** | **Từ chối** | `IllegalArgumentException`: tiền rút `<= 0`, số dư & lịch sử **không đổi** |
| `7` | `withdraw(-15.00)` | `110.00` | **`110.00`** | **Từ chối** | `IllegalArgumentException`: tiền rút âm, số dư & lịch sử **không đổi** |
| `8` | `withdraw(110.01)` | `110.00` | **`110.00`** | **Từ chối** | `IllegalStateException`: vượt số dư hiện tại (`110.01 > 110.00`), trạng thái **không đổi** |
| `9` | `withdraw(110.00)` | `110.00` | **`0.00`** | **Thành công** | Biên trên hợp lệ: rút toàn bộ số dư (`110.00 - 110.00 = 0.00`) |
| `10` | `withdraw(1.00)` | `0.00` | **`0.00`** | **Từ chối** | `IllegalStateException`: vượt số dư khi tài khoản về `0.00`, trạng thái **không đổi** |
