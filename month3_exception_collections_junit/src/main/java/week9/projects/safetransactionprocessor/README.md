# Safe Transaction Processor

Project minh họa [mục 10 của bài Xử lý ngoại lệ chuyên sâu](../../exception_handling_a_deeper_look.md#10-mini-project-trình-đọc--kiểm-duyệt-giao-dịch-tài-chính-an-toàn-safe-transaction-processor). Chương trình đọc từng dòng giao dịch, cộng số tiền hợp lệ bằng `BigDecimal` và ghi lại số dòng cùng lý do cho mỗi giao dịch bị bỏ qua.

## Chạy chương trình

Từ thư mục gốc của repository với JDK 21 trở lên, biên dịch và chạy dữ liệu mẫu có sẵn trong `main`.

```sh
./mvnw -pl month3_exception_collections_junit compile
java -cp month3_exception_collections_junit/target/classes week9.projects.safetransactionprocessor.SafeTransactionProcessor
```

Kết quả với dữ liệu mẫu:

```text
[OK] Dòng 1 (TX001,1500.50) -> 1500.50
[LỖI] Dòng 2 (TX002,-200.00): Số tiền giao dịch không được âm.
[LỖI] Dòng 3 (BAD_RECORD): Cần đúng hai trường ID,Amount và ID phải có giá trị.
[OK] Dòng 4 (TX003,3200.00) -> 3200.00
[LỖI] Dòng 5 (TX004,abc): Amount phải là số thập phân, ví dụ 1500.50.

--- TỔNG KẾT ---
Tổng tiền hợp lệ: 4700.50 | Số dòng lỗi: 3
```

Để dùng dữ liệu riêng, truyền đường dẫn tới tệp UTF-8. Tệp bắt đầu ngay bằng giao dịch, mỗi dòng có dạng `ID,Amount`, ví dụ `TX005,0.25`. `ID` phải có giá trị. `Amount` dùng dấu chấm thập phân và có thể bằng `0`.

```sh
java -cp month3_exception_collections_junit/target/classes week9.projects.safetransactionprocessor.SafeTransactionProcessor transactions.csv
```

## Cách chương trình xử lý lỗi

- `try`-with-resources tự đóng `BufferedReader` khi đọc xong hoặc khi xảy ra `IOException`.
- `parseAmount` ném `MalformedTransactionException` khi cấu trúc dòng hoặc định dạng số sai, và ném `NegativeAmountException` khi số tiền âm. Cả hai đều là checked exception.
- Multi-catch nằm trong vòng lặp, nên chương trình ghi lỗi rồi tiếp tục đọc dòng kế tiếp. Trong dữ liệu mẫu, `TX003` vẫn được cộng vào tổng sau hai dòng lỗi.
- Lỗi mở, đọc hoặc đóng tệp dừng chương trình với mã thoát `1`. Các lỗi dữ liệu từng dòng vẫn cho phép chương trình in tổng kết và kết thúc với mã `0`.
