package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.atomic.AtomicLong;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toAtomicLong_Test {

    /**
     * Shared {@link Converter} used by all test cases.
     */
    private static Converter converter;

    /**
     * Default {@link Converter} used when the test does not require a custom mock.
     */
    private static Converter defaultConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // The library now provides a no‑arg constructor that uses default options.
//         converter = new Converter();
//         defaultConverter = new Converter();
    }

    /**
     * Provider for all valid conversions that rely on the default {@link Converter}.
     */
    static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Primitive / wrapper numbers
        Arguments.of(123L, 123L, "Long literal"), Arguments.of(Integer.valueOf(456), 456L, "Integer wrapper"), Arguments.of(Short.valueOf((short) 7), 7L, "Short wrapper"), Arguments.of(Byte.valueOf((byte) 9), 9L, "Byte wrapper"), Arguments.of(Double.valueOf(12.34), 12L, "Double (truncated)"), Arguments.of(Float.valueOf(56.78f), 56L, "Float (truncated)"), Arguments.of(new BigInteger("1234567890123456789"), 1234567890123456789L, "BigInteger within long range"), Arguments.of(new BigDecimal("9876543210.99"), 9876543210L, "BigDecimal truncated to long"), Arguments.of(new AtomicLong(555L), 555L, "AtomicLong re‑wrapped"), // String representations
        Arguments.of("789", 789L, "Decimal string"), Arguments.of("-42", -42L, "Negative decimal string"), Arguments.of("0xFF", 255L, "Hexadecimal string (Long.decode)"), Arguments.of("077", 63L, "Octal string (Long.decode)"), Arguments.of("+123", 123L, "Explicit plus sign"), Arguments.of("  42  ", 42L, "Whitespace‑padded string"), Arguments.of("9223372036854775807", Long.MAX_VALUE, "Long.MAX_VALUE string"), Arguments.of("-9223372036854775808", Long.MIN_VALUE, "Long.MIN_VALUE string"), // Date / time types
        Arguments.of(new Date(1_600_000_000_000L), 1_600_000_000_000L, "java.util.Date epoch millis"), Arguments.of(Instant.ofEpochMilli(1_610_000_000_000L), 1_610_000_000_000L, "Instant epoch millis"), Arguments.of(LocalDateTime.of(2023, 5, 1, 12, 30, 15), 1_682_934_615_000L, "LocalDateTime interpreted as UTC"), Arguments.of(OffsetDateTime.parse("2023-05-01T12:30:15+02:00"), 1_682_927_415_000L, "OffsetDateTime with offset"), Arguments.of(ZonedDateTime.parse("2023-05-01T12:30:15+02:00[Europe/Paris]"), 1_682_927_415_000L, "ZonedDateTime with zone"), Arguments.of(LocalDate.of(2023, 5, 1), 1_682_899_200_000L, "LocalDate interpreted as start‑of‑day UTC"), Arguments.of(java.sql.Date.valueOf("2023-06-01"), 1_685_577_600_000L, "java.sql.Date subclass of java.util.Date"), Arguments.of(new GregorianCalendar(TimeZone.getTimeZone("UTC")) {

            {
                setTimeInMillis(1_620_000_000_000L);
            }
        }, 1_620_000_000_000L, "GregorianCalendar UTC"), Arguments.of(Timestamp.valueOf("2023-06-01 08:15:30.123"), 1_685_607_330_123L, "Timestamp"));
    }

    /**
     * Provider for inputs that should cause an exception during conversion.
     */
    static Stream<Arguments> invalidConversionProvider() {
        return Stream.of(// Unsupported object types
        Arguments.of(new Object(), IllegalArgumentException.class, "Arbitrary Object"), Arguments.of(Boolean.TRUE, IllegalArgumentException.class, "Boolean value"), Arguments.of(new StringBuilder("123"), IllegalArgumentException.class, "StringBuilder (non‑String CharSequence)"), // Temporal types not supported by toLong
        Arguments.of(Duration.ofHours(5), IllegalArgumentException.class, "Duration"), Arguments.of(OffsetTime.parse("12:34:56+02:00"), IllegalArgumentException.class, "OffsetTime"), Arguments.of(LocalTime.of(13, 45, 30), IllegalArgumentException.class, "LocalTime"), // Malformed numeric strings
        Arguments.of("not-a-number", NumberFormatException.class, "Non‑numeric string"), Arguments.of("9223372036854775808", NumberFormatException.class, "Overflow beyond Long.MAX_VALUE"), Arguments.of("-9223372036854775809", NumberFormatException.class, "Underflow below Long.MIN_VALUE"), // BigInteger / BigDecimal overflow (exact conversion expected)
        Arguments.of(new BigInteger("9223372036854775808"), ArithmeticException.class, "BigInteger overflow"), Arguments.of(new BigInteger("-9223372036854775809"), ArithmeticException.class, "BigInteger underflow"), Arguments.of(new BigDecimal("9223372036854775808"), ArithmeticException.class, "BigDecimal overflow"), Arguments.of(new BigDecimal("-9223372036854775809"), ArithmeticException.class, "BigDecimal underflow"));
    }

    @Test
    void toAtomicLong_fromOffsetDateTime_returnsCorrectAtomicLong() {
        // GIVEN an OffsetDateTime instance
        OffsetDateTime odt = OffsetDateTime.of(2023, 1, 2, 3, 4, 5, 0, ZoneOffset.UTC);
        // WHEN converting to AtomicLong
        AtomicLong actual = OffsetDateTimeConversions.toAtomicLong(odt, converter);
        // THEN the value inside the AtomicLong matches the conversion performed by the Converter
        long expected = converter.convert(odt, Long.class);
        assertEquals(expected, actual.get(), "AtomicLong value should equal the long conversion of the OffsetDateTime");
    }

    @Test
    void toAtomicLong_fromStringNumber_returnsCorrectAtomicLong() {
        // GIVEN a numeric string
        String numericString = "123456789";
        // WHEN converting to AtomicLong
        AtomicLong actual = OffsetDateTimeConversions.toAtomicLong(numericString, converter);
        // THEN the value matches the Converter's long conversion of the string
        long expected = converter.convert(numericString, Long.class);
        assertEquals(expected, actual.get(), "AtomicLong value should equal the long conversion of the numeric string");
    }

    @Test
    void toAtomicLong_fromNull_returnsZeroAtomicLong() {
        // GIVEN a null source
        Object source = null;
        // WHEN converting to AtomicLong
        AtomicLong actual = OffsetDateTimeConversions.toAtomicLong(source, converter);
        // THEN the AtomicLong contains zero (the default for a null long conversion)
        assertEquals(0L, actual.get(), "AtomicLong value should be zero when the source object is null");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validConversionProvider")
    void toAtomicLong_validConversions(Object from, long expected, String description) {
        // WHEN converting using the default Converter (may be null)
        AtomicLong result = OffsetDateTimeConversions.toAtomicLong(from, defaultConverter);
        // THEN the AtomicLong contains the expected long value
        assertEquals(expected, result.get(), () -> "Conversion failed for case: " + description);
    }

    @Test
    void toAtomicLong_customConverterReturnsValue() {
        // GIVEN a mock Converter that returns a fixed long value
        Converter mock = mock(Converter.class);
        when(mock.convert(eq("custom-object"), eq(Long.class))).thenReturn(999L);
        // WHEN converting
        AtomicLong result = OffsetDateTimeConversions.toAtomicLong("custom-object", mock);
        // THEN the AtomicLong wraps the value supplied by the mock
        assertEquals(999L, result.get(), "AtomicLong should contain the value returned by the custom Converter");
    }

    @Test
    void toAtomicLong_customConverterThrowsException() {
        // GIVEN a mock Converter that throws an IllegalStateException
        Converter mock = mock(Converter.class);
        when(mock.convert(eq("any"), eq(Long.class))).thenThrow(new IllegalStateException("boom"));
        // WHEN/THEN the exception propagates out of toAtomicLong
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> OffsetDateTimeConversions.toAtomicLong("any", mock));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void toAtomicLong_customConverterReturnsNull_leadsToNPE() {
        // GIVEN a mock Converter that returns null (illegal for primitive conversion)
        Converter mock = mock(Converter.class);
        when(mock.convert(eq("123"), eq(Long.class))).thenReturn(null);
        // WHEN/THEN a NullPointerException is expected
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toAtomicLong("123", mock));
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("invalidConversionProvider")
    void toAtomicLong_invalidConversions(Object from, Class<? extends Throwable> exceptionClass, String description) {
        // WHEN converting we expect the specified exception
        assertThrows(exceptionClass, () -> OffsetDateTimeConversions.toAtomicLong(from, defaultConverter), () -> "Expected " + exceptionClass.getSimpleName() + " for case: " + description);
    }

    @Test
    void toAtomicLong_nullSource_throwsNullPointerException() {
        // WHEN source is null, the conversion logic should raise NPE (as per library contract)
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toAtomicLong(null, defaultConverter));
    }

    @Test
    void toAtomicLong_nullConverter_usesDefaultLogic() {
        // GIVEN a valid source but a null Converter
        String numeric = "123";
        // WHEN converting with a null converter
        AtomicLong result = OffsetDateTimeConversions.toAtomicLong(numeric, null);
        // THEN the conversion still succeeds (the method falls back to internal logic)
        assertEquals(123L, result.get(), "Conversion should succeed even when the Converter argument is null");
    }
}