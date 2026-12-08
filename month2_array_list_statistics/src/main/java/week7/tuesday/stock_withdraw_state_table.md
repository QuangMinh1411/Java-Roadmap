# Bảng Trạng Thái Trước / Sau — `Stock.withdraw(qty)`

> Mã nguồn kiểm chứng:
> - Lớp mô hình: [Stock.java](Stock.java)
> - Chương trình chạy kiểm thử: [StockWithdrawDemo.java](StockWithdrawDemo.java)

---

## 1. Quy tắc bảo vệ bất biến trong `Stock.withdraw(int qty)`

Phương thức `withdraw(int qty)` kiểm tra đầy đủ điều kiện **trước khi** cập nhật biến thực thể `private int quantity`:

1. Nếu `qty <= 0` → ném `IllegalArgumentException`, **không** trừ `quantity`.
2. Nếu `qty > this.quantity` → ném `IllegalStateException`, **không** trừ `quantity`.
3. Chỉ khi `0 < qty <= this.quantity` mới thực hiện `this.quantity -= qty;`.

Nhờ vậy, mọi lời gọi không hợp lệ đều đảm bảo tính toàn vẹn trạng thái (state remains unchanged).

---

## 2. Bảng trạng thái trước / sau (Khởi tạo `Stock("STK-01", "Laptop Dell", 5)`)

| STT | Thao tác | Tồn trước (`quantity`) | Tồn sau (`quantity`) | Kết quả | Ngoại lệ / Ghi chú |
| :---: | :--- | :---: | :---: | :---: | :--- |
| `1` | `withdraw(6)` | `5` | **`5`** | **Từ chối** | `IllegalStateException`: vượt tồn kho (`6 > 5`), **vẫn giữ nguyên `5`** |
| `2` | `withdraw(0)` | `5` | **`5`** | **Từ chối** | `IllegalArgumentException`: `qty <= 0`, giữ nguyên `5` |
| `3` | `withdraw(-2)` | `5` | **`5`** | **Từ chối** | `IllegalArgumentException`: `qty <= 0`, giữ nguyên `5` |
| `4` | `withdraw(2)` | `5` | **`3`** | **Thành công** | Hợp lệ (`0 < 2 <= 5`), giảm tồn từ `5` xuống `3` |
| `5` | `withdraw(4)` | `3` | **`3`** | **Từ chối** | `IllegalStateException`: vượt tồn hiện tại (`4 > 3`), giữ nguyên `3` |
| `6` | `withdraw(3)` | `3` | **`0`** | **Thành công** | Biên trên hợp lệ (`qty == quantity`), giảm tồn từ `3` xuống `0` |
| `7` | `withdraw(1)` | `0` | **`0`** | **Từ chối** | `IllegalStateException`: hết tồn kho (`1 > 0`), giữ nguyên `0` |
