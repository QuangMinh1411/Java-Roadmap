package week9.tuesday;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class QuantityParserTest {
    @Test
    void reportsInvalidFormatAndPreservesCause() {
        InvalidQuantityException error = assertThrows(InvalidQuantityException.class,
                () -> QuantityParser.parse("abc"));

        assertEquals("Trường quantity phải là số nguyên. Đầu vào: 'abc'.", error.getMessage());
        assertInstanceOf(NumberFormatException.class, error.getCause());
    }

    @Test
    void reportsNegativeQuantityWithoutCause() {
        InvalidQuantityException error = assertThrows(InvalidQuantityException.class,
                () -> QuantityParser.parse("-1"));

        assertEquals("Trường quantity không được âm. Đầu vào: '-1'.", error.getMessage());
        assertNull(error.getCause());
    }
}
