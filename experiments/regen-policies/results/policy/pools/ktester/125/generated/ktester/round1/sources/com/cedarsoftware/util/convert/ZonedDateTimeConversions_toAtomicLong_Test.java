package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toAtomicLong_Test {

    /**
     * Shared {@code Converter} instance used by all test methods.
     */
    private static Converter converter;

    /**
     * Minimal {@link Converter} implementation that always throws
     * {@link IllegalStateException}. This is used to verify that
     * {@code toAtomicLong} does not swallow exceptions coming from the
     * supplied {@code Converter}.
     */
//     private static class ThrowingConverter extends Converter {

        ThrowingConverter() {
//             super(new ConverterOptions());
        }

//         @Override
//         public Object convert(Object from, Class<?> toClass) {
//             throw new IllegalStateException("forced");
//         }
    }

    /**
     * Simple holder for {@link MethodSource} arguments.
     */
    private static class ArgumentsHolder {

        final Object source;

        // either Long value or Exception class
        final Object expected;

        final String description;

        ArgumentsHolder(Object source, long expected, String description) {
            this.source = source;
            this.expected = expected;
            this.description = description;
        }

        ArgumentsHolder(Object source, Class<? extends Throwable> expectedException, String description) {
            this.source = source;
            this.expected = expectedException;
            this.description = description;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Converter requires a ConverterOptions instance; an anonymous concrete
        // subclass is sufficient for the tests.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // Help GC – not strictly required but keeps the pattern symmetrical.
        converter = null;
    }

    private static Stream<ArgumentsHolder> validConversionProvider() {
        return Stream.of(// primitive / wrapper numbers
        new ArgumentsHolder(123L, 123L, "Primitive Long"), new ArgumentsHolder(456, 456L, "Integer"), new ArgumentsHolder((short) 42, 42L, "Short"), new ArgumentsHolder((byte) -8, -8L, "Byte"), new ArgumentsHolder(12.34d, 12L, "Double (truncates)"), new ArgumentsHolder(12.99f, 12L, "Float (truncates)"), new ArgumentsHolder(new BigDecimal("12345.67"), 12345L, "BigDecimal (floor)"), new ArgumentsHolder(new BigInteger("9876543210"), 9876543210L, "BigInteger"), new ArgumentsHolder(new AtomicInteger(77), 77L, "AtomicInteger"), // Strings
        new ArgumentsHolder("789", 789L, "Numeric String"), new ArgumentsHolder("   321   ", 321L, "String with whitespace"), new ArgumentsHolder("-9223372036854775808", Long.MIN_VALUE, "Long.MIN_VALUE string"), new ArgumentsHolder("9223372036854775807", Long.MAX_VALUE, "Long.MAX_VALUE string"), // Date‑time types
        new ArgumentsHolder(Date.from(Instant.ofEpochMilli(1609459200000L)), 1609459200000L, "java.util.Date"), new ArgumentsHolder(Timestamp.valueOf("2021-01-01 00:00:00"), 1609459200000L, "java.sql.Timestamp"), new ArgumentsHolder(createUtcCalendar(1609459200000L), 1609459200000L, "Calendar (UTC)"), new ArgumentsHolder(Instant.ofEpochMilli(123456789L), 123456789L, "Instant"), new ArgumentsHolder(ZonedDateTime.of(2021, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), 1609459200000L, "ZonedDateTime"));
    }

    private static Stream<ArgumentsHolder> exceptionConversionProvider() {
        return Stream.of(new ArgumentsHolder("", NumberFormatException.class, "Empty string"), new ArgumentsHolder("   ", NumberFormatException.class, "Whitespace‑only string"), new ArgumentsHolder("9223372036854775808", NumberFormatException.class, "String exceeding Long.MAX_VALUE"), new ArgumentsHolder("abc123", NumberFormatException.class, "Non‑numeric string"), new ArgumentsHolder(true, IllegalArgumentException.class, "Boolean value"), new ArgumentsHolder(new Object(), IllegalArgumentException.class, "Unsupported object type"), new ArgumentsHolder(null, NullPointerException.class, "Null source (method defined behaviour)"), new ArgumentsHolder(new BigDecimal("9223372036854775808"), ArithmeticException.class, "BigDecimal overflow"), new ArgumentsHolder(new BigInteger("9223372036854775808"), ArithmeticException.class, "BigInteger overflow"));
    }

    /**
     * Creates a {@link Calendar} set to UTC with the supplied epoch milliseconds.
     */
    private static Calendar createUtcCalendar(long epochMillis) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMillis);
        return cal;
    }

    @Test
    void toAtomicLong_fromZonedDateTime_returnsCorrectAtomicLong() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.now();
        long expected = zdt.toInstant().toEpochMilli();
        // WHEN
        AtomicLong result = ZonedDateTimeConversions.toAtomicLong(zdt, converter);
        // THEN
        assertNotNull(result, "Resulting AtomicLong should not be null");
        assertEquals(expected, result.get(), "AtomicLong value should match the epoch milliseconds of the ZonedDateTime");
    }

    @Test
    void toAtomicLong_fromStringRepresentingEpochMillis_returnsCorrectAtomicLong() {
        // GIVEN
        long epochMillis = 1_642_548_800_000L;
        String source = Long.toString(epochMillis);
        // WHEN
        AtomicLong result = ZonedDateTimeConversions.toAtomicLong(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(epochMillis, result.get(), "AtomicLong should contain the long value parsed from the string");
    }

    @Test
    void toAtomicLong_fromLongNumber_returnsCorrectAtomicLong() {
        // GIVEN
        Long source = 123_456_789L;
        // WHEN
        AtomicLong result = ZonedDateTimeConversions.toAtomicLong(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(source.longValue(), result.get(), "AtomicLong should contain the same value as the source Long");
    }

    @Test
    void toAtomicLong_fromNull_returnsAtomicLongWithZero() {
        // GIVEN
        Object source = null;
        // WHEN
        AtomicLong result = ZonedDateTimeConversions.toAtomicLong(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(0L, result.get(), "Converter returns 0 for null source when converting to a primitive long");
    }

    @ParameterizedTest(name = "{index} ⇒ {2}")
    @MethodSource("validConversionProvider")
    void toAtomicLong_validConversions(Object source, long expected, String description) {
        // WHEN
        AtomicLong result = ZonedDateTimeConversions.toAtomicLong(source, converter);
        // THEN
        assertNotNull(result, "Result must not be null");
        assertEquals(expected, result.get(), () -> "AtomicLong value should match expected for: " + description);
    }

    @ParameterizedTest(name = "{index} ⇒ {2}")
    @MethodSource("exceptionConversionProvider")
    void toAtomicLong_expectedExceptions(Object source, Class<? extends Throwable> expectedException, String description) {
        // WHEN / THEN
        assertThrows(expectedException, () -> ZonedDateTimeConversions.toAtomicLong(source, converter), () -> "Expected " + expectedException.getSimpleName() + " for: " + description);
    }

    @Test
    void toAtomicLong_converterThrows_propagatesException() {
        // GIVEN – a mock Converter that always throws IllegalStateException
        Converter throwingConverter = Mockito.mock(Converter.class);
        Mockito.when(throwingConverter.convert(Mockito.any(), Mockito.any())).thenThrow(new IllegalStateException("forced"));
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ZonedDateTimeConversions.toAtomicLong("123", throwingConverter), "Exception from Converter should propagate unchanged");
        assertEquals("forced", ex.getMessage());
    }
}