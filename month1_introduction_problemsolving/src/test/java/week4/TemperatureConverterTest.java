package week4;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TemperatureConverterTest {
    private static final double TOLERANCE = 1e-9;

    @ParameterizedTest
    @CsvSource({"-40, -40", "0, 32", "100, 212"})
    void convertsCelsiusToFahrenheit(double celsius, double fahrenheit) {
        assertEquals(fahrenheit, TemperatureConverter.toFahrenheit(celsius), TOLERANCE);
    }

    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void preservesNonFiniteValues(double celsius) {
        assertEquals(celsius, TemperatureConverter.toFahrenheit(celsius));
    }
}
