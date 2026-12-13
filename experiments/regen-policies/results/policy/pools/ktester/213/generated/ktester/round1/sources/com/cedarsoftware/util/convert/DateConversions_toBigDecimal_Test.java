package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class DateConversions_toBigDecimal_Test {

    /**
     * Shared ConverterOptions for all tests.
     */
    private static ConverterOptions options;

    /**
     * Converter instance used in the tests (real implementation – no mocking needed).
     */
    private Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a default options object – using an anonymous concrete subclass
        // because ConverterOptions is abstract.
        options = new ConverterOptions() {
        };
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the constructor that requires ConverterOptions.
        converter = new Converter(options);
    }

    private static Stream<Arguments> validDateProvider() {
        return Stream.of(// Valid Date conversions
        arguments("Epoch milliseconds is zero", new Date(0L), "0.000000000"), arguments("Positive epoch milliseconds (1234 ms)", new Date(1234L), "1.234000000"), arguments("Negative epoch milliseconds (-1234 ms)", new Date(-1234L), "-1.234000000"), arguments("Maximum long value for epoch milliseconds", new Date(Long.MAX_VALUE), "9223372036854775.807000000"), // Boundary and edge cases
        arguments("Exact multiple of 1000 ms (1000 ms)", new Date(1000L), "1.000000000"), arguments("Exact negative multiple of 1000 ms (-1000 ms)", new Date(-1000L), "-1.000000000"), arguments("Small negative millisecond value (-1 ms)", new Date(-1L), "-0.001000000"), arguments("Minimum long value for epoch milliseconds", new Date(Long.MIN_VALUE), "-9223372036854775.808000000"), arguments("Timestamp subclass (millis 1234, nanos ignored)", timestampWithNanos(1234L, 987_654_321), "1.234000000"));
    }

    /**
     * Helper to create a {@link Timestamp} with specific nanos (nanos are ignored by getTime()).
     */
    private static Timestamp timestampWithNanos(long millis, int nanos) {
        Timestamp ts = new Timestamp(millis);
        ts.setNanos(nanos);
        return ts;
    }

    @Test
    void toBigDecimal_returnsCorrectValueForDate() {
        // GIVEN a known timestamp
        long epochMillis = 1_234_567_890L;
        Date date = new Date(epochMillis);
        // WHEN
        BigDecimal result = DateConversions.toBigDecimal(date, converter);
        // THEN
        // Expected value is calculated using the same formula the method uses.
        BigDecimal expected = new BigDecimal(epochMillis).divide(BigDecimalConversions.GRAND, 9, RoundingMode.DOWN);
        assertEquals(expected, result, "BigDecimal conversion did not match expected value");
        assertEquals(9, result.scale(), "Resulting BigDecimal should have a scale of 9");
    }

    @Test
    void toBigDecimal_truncatesFractionalNanoseconds() {
        // GIVEN 1 second = 1,000 ms
        long epochMillis = 1_000L;
        Date date = new Date(epochMillis);
        // WHEN
        BigDecimal result = DateConversions.toBigDecimal(date, converter);
        // THEN
        // 1_000 / 1_000_000_000 = 0.000001000 (scale 9, rounded down)
        BigDecimal expected = new BigDecimal(epochMillis).divide(BigDecimalConversions.GRAND, 9, RoundingMode.DOWN);
        assertEquals(expected, result);
    }

    @Test
    void toBigDecimal_nullDate_throwsNullPointerException() {
        // GIVEN
        Date nullDate = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DateConversions.toBigDecimal(nullDate, converter), "Passing a null Date should result in NPE");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validDateProvider")
    void toBigDecimal_validDates(String description, Date input, String expectedString) {
        // WHEN
        BigDecimal result = DateConversions.toBigDecimal(input, converter);
        // THEN
        BigDecimal expected = new BigDecimal(expectedString).setScale(9, RoundingMode.UNNECESSARY);
        assertEquals(expected, result, "Conversion result does not match expected value");
        assertEquals(9, result.scale(), "Resulting BigDecimal should have a scale of 9");
    }

    @Test
    void toBigDecimal_nullFrom_throwsNullPointerException() {
        // GIVEN
        Date nullDate = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DateConversions.toBigDecimal(nullDate, converter), "Passing a null Date should result in NPE");
    }

    @Test
    void toBigDecimal_nonDateFrom_throwsClassCastException() {
        // GIVEN
        String notADate = "2023-01-01";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> DateConversions.toBigDecimal(notADate, converter), "Providing a non‑Date object should cause a ClassCastException");
    }

    @Test
    void toBigDecimal_dateSubclassThrowsException_propagatesIt() {
        // GIVEN: anonymous Date subclass whose getTime() throws IllegalStateException
        Date badDate = new Date() {

            @Override
            public long getTime() {
                throw new IllegalStateException("bad");
            }
        };
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> DateConversions.toBigDecimal(badDate, converter));
        assertEquals("bad", ex.getMessage(), "The IllegalStateException from the subclass should be propagated unchanged");
    }
}
