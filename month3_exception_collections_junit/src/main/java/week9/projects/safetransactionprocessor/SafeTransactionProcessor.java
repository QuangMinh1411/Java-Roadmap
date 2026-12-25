package week9.projects.safetransactionprocessor;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.regex.Pattern;

public final class SafeTransactionProcessor {
    private static final String SAMPLE_DATA = """
            TX001,1500.50
            TX002,-200.00
            BAD_RECORD
            TX003,3200.00
            TX004,abc
            """;
    private static final Pattern DECIMAL_AMOUNT = Pattern.compile("[+-]?[0-9]+(?:\\.[0-9]+)?");

    private SafeTransactionProcessor() {
    }

    public static void main(String[] args) {
        if (args.length > 1) {
            System.err.println("Cách dùng: SafeTransactionProcessor [đường-dẫn-tệp-csv]");
            System.exit(2);
        }

        try {
            process(args);
        } catch (IOException | InvalidPathException exception) {
            System.err.println("[LỖI ĐẦU VÀO] " + exception.getMessage());
            System.exit(1);
        }
    }

    private static void process(String[] args) throws IOException {
        BigDecimal total = new BigDecimal("0.00");
        int errorCount = 0;

        try (BufferedReader reader = args.length == 0
                ? new BufferedReader(new StringReader(SAMPLE_DATA))
                : Files.newBufferedReader(Path.of(args[0]), StandardCharsets.UTF_8)) {
            int lineNumber = 0;
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                try {
                    BigDecimal amount = parseAmount(line);
                    total = total.add(amount);
                    System.out.printf("[OK] Dòng %d (%s) -> %s%n", lineNumber, line, amount.toPlainString());
                } catch (MalformedTransactionException | NegativeAmountException exception) {
                    errorCount++;
                    System.out.printf("[LỖI] Dòng %d (%s): %s%n", lineNumber, line, exception.getMessage());
                }
            }
        }

        System.out.printf("%n--- TỔNG KẾT ---%nTổng tiền hợp lệ: %s | Số dòng lỗi: %d%n",
                total.toPlainString(), errorCount);
    }

    private static BigDecimal parseAmount(String line)
            throws MalformedTransactionException, NegativeAmountException {
        // Giữ các trường rỗng cuối dòng để phát hiện dòng có dấu phẩy thừa.
        String[] fields = line.split(",", -1);
        if (fields.length != 2 || fields[0].isBlank()) {
            throw new MalformedTransactionException("Cần đúng hai trường ID,Amount và ID phải có giá trị.");
        }

        String amountText = fields[1].strip();
        if (!DECIMAL_AMOUNT.matcher(amountText).matches()) {
            throw new MalformedTransactionException("Amount phải là số thập phân, ví dụ 1500.50.");
        }

        BigDecimal amount = new BigDecimal(amountText);
        if (amount.signum() < 0) {
            throw new NegativeAmountException("Số tiền giao dịch không được âm.");
        }
        return amount;
    }
}
