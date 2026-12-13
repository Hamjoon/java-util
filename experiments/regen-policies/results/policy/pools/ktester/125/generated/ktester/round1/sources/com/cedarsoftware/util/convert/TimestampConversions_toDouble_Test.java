package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.sql.Timestamp;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TimestampConversions_toDouble_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter now requires a ConverterOptions instance
//         converter = new Converter(new ConverterOptions());
    }

    /**
     * Helper that creates a {@link Calendar} set to UTC with the supplied epoch milliseconds.
     *
     * @param millis epoch milliseconds
     * @return a UTC {@code Calendar} instance
     */
    private static Calendar createUtcCalendar(long millis) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(millis);
        return cal;
    }

    /**
     * Supplies all test cases as {@link Arguments}.  The structure mirrors the JSON
     * specification: each entry contains the source object, the converter (or {@code null}),
     * the expected double value (or {@code null} when an exception is expected), the expected
     * exception type (or {@code null}) and a human‑readable description.
     *
     * @return a stream of arguments for {@link #testToDouble(Object, Converter, Object, Class, String)}
     */
//     private static Stream<Arguments> provideToDoubleCases() {
//         // Default converter used for the majority of cases
//         Converter defaultConverter = new Converter(new ConverterOptions());
//         return Stream.of(// -----------------------------------------------------------------
//         // Null Input
//         // -----------------------------------------------------------------
//         Arguments.of(null, null, null, NullPointerException.class, "Null Input – source is null, converter is null"), // -----------------------------------------------------------------
//         // Duration Input
//         // -----------------------------------------------------------------
//         Arguments.of(Duration.ofSeconds(5, 500_000_000), null, 5.5, null, "Duration Input – 5.5 seconds total"), // -----------------------------------------------------------------
//         // Date Input
//         // -----------------------------------------------------------------
//         Arguments.of(new Date(1500L), null, 1.5, null, "Date Input – 1500 ms after epoch"), Arguments.of(new Date(0L), null, 0.0, null, "Date Input – epoch (0 ms)"), // -----------------------------------------------------------------
//         // Timestamp Input
//         // -----------------------------------------------------------------
//         Arguments.of(Timestamp.valueOf("1970-01-01 00:00:01.250"), null, 1.25, null, "Timestamp Input – 1.250 s after epoch"), // -----------------------------------------------------------------
//         // Long Milliseconds Input
//         // -----------------------------------------------------------------
//         Arguments.of(2500L, null, 2.5, null, "Long Milliseconds Input – 2500 ms"), // -----------------------------------------------------------------
//         // String ISO Duration Input
//         // -----------------------------------------------------------------
//         Arguments.of("PT2.25S", null, 2.25, null, "String ISO Duration Input – PT2.25S"), // -----------------------------------------------------------------
//         // Unsupported Type Input
//         // -----------------------------------------------------------------
//         Arguments.of(new Object(), null, null, ConversionException.class, "Unsupported Type Input – plain Object"), // -----------------------------------------------------------------
//         // Instant Input
//         // -----------------------------------------------------------------
//         Arguments.of(Instant.ofEpochSecond(3, 250_000_000), null, 3.25, null, "Instant Input – 3.250 s"), Arguments.of(Instant.EPOCH, null, 0.0, null, "Instant Input – epoch"), // -----------------------------------------------------------------
//         // LocalDateTime Input (UTC)
//         // -----------------------------------------------------------------
//         Arguments.of(LocalDateTime.of(1970, 1, 1, 0, 0, 4, 750_000_000), null, 4.75, null, "LocalDateTime Input (UTC) – 4.750 s"), // -----------------------------------------------------------------
//         // OffsetDateTime Input
//         // -----------------------------------------------------------------
//         Arguments.of(OffsetDateTime.parse("1970-01-01T00:00:05.125Z"), null, 5.125, null, "OffsetDateTime Input – 5.125 s"), // -----------------------------------------------------------------
//         // ZonedDateTime Input
//         // -----------------------------------------------------------------
//         Arguments.of(ZonedDateTime.parse("1970-01-01T00:00:06.5Z[UTC]"), null, 6.5, null, "ZonedDateTime Input – 6.5 s"), // -----------------------------------------------------------------
//         // Calendar Input (UTC)
//         // -----------------------------------------------------------------
//         Arguments.of(createUtcCalendar(1234L), null, 1.234, null, "Calendar Input – 1.234 s"), // -----------------------------------------------------------------
//         // BigDecimal Input
//         // -----------------------------------------------------------------
//         Arguments.of(new BigDecimal("7.75"), null, 7.75, null, "BigDecimal Input – 7.75"), // -----------------------------------------------------------------
//         // Negative Duration Input
//         // -----------------------------------------------------------------
//         Arguments.of(Duration.ofSeconds(-2, -500_000_000), null, -2.5, null, "Negative Duration Input – -2.5"), // -----------------------------------------------------------------
//         // Large Duration Input
//         // -----------------------------------------------------------------
//         Arguments.of(Duration.ofSeconds(Long.MAX_VALUE, 999_999_999), null, 9.223372036854776e+18, null, "Large Duration Input – near Long.MAX_VALUE seconds"), // -----------------------------------------------------------------
//         // String Numeric Input
//         // -----------------------------------------------------------------
//         Arguments.of("9.125", null, 9.125, null, "String Numeric Input – plain number string"), // -----------------------------------------------------------------
//         // String Invalid Format Input
//         // -----------------------------------------------------------------
//         Arguments.of("not-a-duration", null, null, ConversionException.class, "String Invalid Format Input – unparsable string"), // -----------------------------------------------------------------
//         // Non‑null Converter Parameter
//         // -----------------------------------------------------------------
//         Arguments.of(Duration.ofSeconds(2, 250_000_000), new Converter(new ConverterOptions()), 2.25, null, "Non‑null Converter Parameter – custom converter ignored for Duration"), // -----------------------------------------------------------------
//         // Null Converter With Valid Duration Source
//         // -----------------------------------------------------------------
//         Arguments.of(Duration.ofSeconds(3, 0), null, null, NullPointerException.class, "Null Converter With Valid Duration Source"), // -----------------------------------------------------------------
//         // Null Converter With Non‑Duration Source
//         // -----------------------------------------------------------------
//         Arguments.of(new Date(1000L), null, null, NullPointerException.class, "Null Converter With Non‑Duration Source"), // -----------------------------------------------------------------
//         // Unsupported Map Input
//         // -----------------------------------------------------------------
//         Arguments.of(new HashMap<>(), null, null, ConversionException.class, "Unsupported Map Input – empty HashMap"), // -----------------------------------------------------------------
//         // Unsupported java.sql.Date Input
//         // -----------------------------------------------------------------
//         Arguments.of(java.sql.Date.valueOf("1970-01-01"), null, null, ConversionException.class, "Unsupported java.sql.Date Input"), // -----------------------------------------------------------------
//         // Unsupported LocalDate Input
//         // -----------------------------------------------------------------
//         Arguments.of(java.time.LocalDate.of(1970, 1, 1), null, null, ConversionException.class, "Unsupported LocalDate Input"), // -----------------------------------------------------------------
//         // Empty String Input
//         // -----------------------------------------------------------------
//         Arguments.of("", null, null, ConversionException.class, "Empty String Input"), // -----------------------------------------------------------------
//         // Integer Input
//         // -----------------------------------------------------------------
//         Arguments.of(123, null, null, ConversionException.class, "Integer Input – unsupported numeric type"), // -----------------------------------------------------------------
//         // BigInteger Input
//         // -----------------------------------------------------------------
//         Arguments.of(new BigInteger("1000"), null, null, ConversionException.class, "BigInteger Input – unsupported numeric type"), // -----------------------------------------------------------------
//         // Null Converter With String Numeric Input
//         // -----------------------------------------------------------------
//         Arguments.of("12.34", null, null, NullPointerException.class, "Null Converter With String Numeric Input"), // -----------------------------------------------------------------
//         // Null Converter With Timestamp Input
//         // -----------------------------------------------------------------
//         Arguments.of(Timestamp.valueOf("1970-01-01 00:00:02.500"), null, null, NullPointerException.class, "Null Converter With Timestamp Input"));
//     }

    @Test
    void toDouble_fromTimestamp_returnsSecondsAsDouble() {
        // 1,500,000,000,000 ms = 1,500,000,000 seconds since epoch
        Timestamp ts = new Timestamp(1_500_000_000_000L);
        double result = TimestampConversions.toDouble(ts, converter);
        assertEquals(1_500_000_000.0, result, 1e-9, "Timestamp should be converted to its epoch seconds as a double");
    }

    @Test
    void toDouble_fromDuration_returnsExactDouble() {
        // 123 seconds and 456,000,000 nanoseconds = 123.456 seconds
        Duration duration = Duration.ofSeconds(123, 456_000_000);
        double result = TimestampConversions.toDouble(duration, converter);
        assertEquals(123.456, result, 1e-9, "Duration should be converted to a double representing total seconds");
    }

    @Test
    void toDouble_fromLocalDateTimeUsesSystemZoneOffset() {
        // LocalDateTime at UTC epoch second 2,000,000,000
        LocalDateTime ldt = LocalDateTime.ofEpochSecond(2_000_000_000L, 0, ZoneOffset.UTC);
        double result = TimestampConversions.toDouble(ldt, converter);
        assertEquals(2_000_000_000.0, result, 1e-9, "LocalDateTime should be converted to epoch seconds as a double");
    }

    @Test
    void toDouble_fromMapWithSecondsAndNanos_returnsCorrectDouble() {
        // Map representation that the Converter can turn into a Duration
        Map<String, Object> map = Map.of("seconds", 10L, "nanos", 250_000_000);
        double result = TimestampConversions.toDouble(map, converter);
        assertEquals(10.25, result, 1e-9, "Map with seconds and nanos should be converted to the correct double value");
    }

    @Test
    void toDouble_fromNull_returnsZero() {
        double result = TimestampConversions.toDouble(null, converter);
        assertEquals(0.0, result, 0.0, "Null input should be converted to 0.0 according to Converter's null handling policy");
    }

    /**
     * Parameterized test that runs every scenario described in the JSON test cases.
     *
     * @param from               the source object to convert
     * @param conv               the {@link Converter} to use (may be {@code null})
     * @param expected           expected double result (ignored when an exception is expected)
     * @param expectedException  the exception class that should be thrown, or {@code null}
     * @param description        a short description of the test case (used as the test name)
     */
    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("provideToDoubleCases")
    void testToDouble(Object from, Converter conv, Object expected, Class<? extends Throwable> expectedException, String description) {
        // Use the default converter when the test case does not supply its own and does not
        // explicitly want a null converter.
        Converter effectiveConverter = (conv == null && expectedException == NullPointerException.class) ? null : (conv != null ? conv : converter);
        if (expectedException != null) {
            assertThrows(expectedException, () -> TimestampConversions.toDouble(from, effectiveConverter), description);
        } else {
            double result = TimestampConversions.toDouble(from, effectiveConverter);
            assertEquals(((Number) expected).doubleValue(), result, 1e-9, description);
        }
    }
}