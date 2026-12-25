package week9.thursday;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PriceTest {
    @Test
    void multipliesUnitPriceByQuantity() {
        Price price = new Price();

        assertEquals(60_000L, price.totalInDong(20_000, 3));
    }
}
