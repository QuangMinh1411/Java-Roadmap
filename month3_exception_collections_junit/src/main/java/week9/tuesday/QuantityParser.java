package week9.tuesday;

public final class QuantityParser {
    private QuantityParser() {
    }

    public static int parse(String input) throws InvalidQuantityException {
        int quantity;
        try {
            quantity = Integer.parseInt(input);
        } catch (NumberFormatException cause) {
            throw new InvalidQuantityException(
                    "Trường quantity phải là số nguyên. Đầu vào: '" + input + "'.", cause);
        }

        if (quantity < 0) {
            throw new InvalidQuantityException(
                    "Trường quantity không được âm. Đầu vào: '" + input + "'.");
        }
        return quantity;
    }
}
