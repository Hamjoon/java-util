package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toAtomicLong_Test {

    private Converter converter;

    /* --------------------------------------------------------------------- */
    private Converter defaultConverter;

    /* -------------------------------------------------------------------------
 *  Dummy classes used only for the purpose of these tests.
 *  In the real project they already exist; they are re‑declared here to keep
 *  the test file self‑contained.
 * ------------------------------------------------------------------------- */
    static class CustomNumber {

        private final long value;

        CustomNumber(long value) {
            this.value = value;
        }

        public long longValue() {
            return value;
        }
    }

    static class CustomObject {

        private final String ignored;

        CustomObject(String ignored) {
            this.ignored = ignored;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a fresh Converter with default options for each test.
        // ConverterOptions is abstract
        converter = new Converter(new ConverterOptions() {
        });
        defaultConverter = new Converter(new ConverterOptions() {
        });
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        converter = null;
    }

    /* --------------------------------------------------------------------- */
    private static AtomicLong callToAtomicLong(Object from, Converter converter) {
        return ZonedDateTimeConversions.toAtomicLong(from, converter);
    }

    private static Stream<Arguments> successfulConversionProvider() {
        // Re‑use a real Converter for the default cases
        Converter realConverter = new Converter(new ConverterOptions() {
        });
        // Mock converters for the custom scenarios
        Converter customNumberConverter = mock(Converter.class);
        when(customNumberConverter.convert(any(), eq(Long.class))).thenReturn(789L);
        Converter nullReturningConverter = mock(Converter.class);
        when(nullReturningConverter.convert(any(), eq(Long.class))).thenReturn(null);
        // Build the argument list
        return Stream.of(// null source → 0
        Arguments.of("null source with null converter → 0", null, null, 0L), // Long input
        Arguments.of("Long input (123L) → 123", 123L, null, 123L), // String numeric
        Arguments.of("String numeric \"456\" → 456", "456", null, 456L), // java.util.Date
        Arguments.of("java.util.Date epoch 1_600_000_000_000L → 1600000000000", new Date(1_600_000_000_000L), null, 1_600_000_000_000L), // Instant
        Arguments.of("Instant \"2023-01-01T12:34:56Z\" → 1672572896000", Instant.parse("2023-01-01T12:34:56Z"), null, 1_672_572_896_000L), // ZonedDateTime
        Arguments.of("ZonedDateTime \"2023-01-01T12:34:56+02:00[Europe/Paris]\" → 1672569296000", ZonedDateTime.parse("2023-01-01T12:34:56+02:00[Europe/Paris]"), null, 1_672_569_296_000L), // CustomNumber with custom converter
        Arguments.of("CustomNumber with custom converter → 789", new CustomNumber(789), customNumberConverter, 789L), // Integer
        Arguments.of("Integer.valueOf(42) → 42", Integer.valueOf(42), null, 42L), // Short
        Arguments.of("Short.valueOf((short)7) → 7", Short.valueOf((short) 7), null, 7L), // Byte (negative)
        Arguments.of("Byte.valueOf((byte)-5) → -5", Byte.valueOf((byte) -5), null, -5L), // Double integral
        Arguments.of("Double.valueOf(123.0) → 123", Double.valueOf(123.0), null, 123L), // Double non‑integral (truncates)
        Arguments.of("Double.valueOf(123.456) → 123", Double.valueOf(123.456), null, 123L), // Float (truncates)
        Arguments.of("Float.valueOf(99.9f) → 99", Float.valueOf(99.9f), null, 99L), // BigInteger (Long.MAX_VALUE)
        Arguments.of("BigInteger.MAX_VALUE → 9223372036854775807", new BigInteger("9223372036854775807"), null, Long.MAX_VALUE), // BigDecimal (truncates)
        Arguments.of("BigDecimal \"12345.678\" → 12345", new BigDecimal("12345.678"), null, 12_345L), // OffsetDateTime
        Arguments.of("OffsetDateTime \"2023-01-01T12:00:00+03:00\" → 1672563600000", OffsetDateTime.parse("2023-01-01T12:00:00+03:00"), null, 1_672_563_600_000L), // ZonedDateTime with -05:00 offset
        Arguments.of("ZonedDateTime \"2023-01-01T00:00:00-05:00[America/New_York]\" → 1690531200000", ZonedDateTime.parse("2023-01-01T00:00:00-05:00[America/New_York]"), null, 1_690_531_200_000L), // java.sql.Timestamp
        Arguments.of("Timestamp 1600000000000L → 1600000000000", new Timestamp(1_600_000_000_000L), null, 1_600_000_000_000L), // java.sql.Date
        Arguments.of("java.sql.Date 1600000000000L → 1600000000000", new java.sql.Date(1_600_000_000_000L), null, 1_600_000_000_000L), // Calendar (UTC) set to specific instant
        Arguments.of("Calendar set to 1600000000000L (UTC) → 1600000000000", calendarAtUtc(1_600_000_000_000L), null, 1_600_000_000_000L), // CustomObject with null‑returning converter → 0
        Arguments.of("CustomObject with null‑returning converter → 0", new CustomObject("ignored"), nullReturningConverter, 0L));
    }

    /**
     * Helper to create a Calendar instance fixed at the given epoch millis in UTC.
     */
    private static Calendar calendarAtUtc(long epochMilli) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    private static Stream<Arguments> exceptionConversionProvider() {
        // Mock converters for exceptional behaviours
        Converter exceptionThrowingConverter = mock(Converter.class);
        when(exceptionThrowingConverter.convert(any(), eq(Long.class))).thenThrow(new IllegalStateException("forced"));
        Converter nonNumberReturningConverter = mock(Converter.class);
        // Return a String where a Long is expected – will cause a ClassCastException at runtime
        when(nonNumberReturningConverter.convert(any(), eq(Long.class))).thenAnswer(invocation -> (Long) (Object) "not-a-number");
        Converter runtimeExceptionThrowingConverter = mock(Converter.class);
        when(runtimeExceptionThrowingConverter.convert(any(), eq(Long.class))).thenThrow(new NullPointerException("NPE from converter"));
        return Stream.of(// Non‑numeric string → NumberFormatException
        Arguments.of("String \"not-a-number\" → NumberFormatException", "not-a-number", null, NumberFormatException.class), // Unsupported source without converter → IllegalArgumentException
        Arguments.of("Plain Object without converter → IllegalArgumentException", new Object(), null, IllegalArgumentException.class), // Numeric overflow string → NumberFormatException
        Arguments.of("String overflow \"9223372036854775808\" → NumberFormatException", "9223372036854775808", null, NumberFormatException.class), // Converter returns non‑numeric (String) → ClassCastException
        Arguments.of("Converter returns String instead of Number → ClassCastException", "any", nonNumberReturningConverter, ClassCastException.class), // Converter throws IllegalStateException → IllegalStateException
        Arguments.of("Converter throws IllegalStateException → IllegalStateException", new CustomObject("ignored"), exceptionThrowingConverter, IllegalStateException.class), // Converter throws NullPointerException (runtime) → NullPointerException
        Arguments.of("Converter throws NullPointerException → NullPointerException", "123", runtimeExceptionThrowingConverter, NullPointerException.class));
    }

    @Test
    void toAtomicLong_WithLongInput_ReturnsSameValue() {
        // GIVEN
        Long source = 12345L;
        // WHEN
        AtomicLong result = ZonedDateTimeConversions.toAtomicLong(source, converter);
        // THEN
        assertNotNull(result, "Resulting AtomicLong must not be null");
        assertEquals(source.longValue(), result.get(), "AtomicLong value should match the original long value");
    }

    @Test
    void toAtomicLong_WithStringNumber_ReturnsParsedValue() {
        // GIVEN
        String source = "987654321";
        // WHEN
        AtomicLong result = ZonedDateTimeConversions.toAtomicLong(source, converter);
        // THEN
        assertNotNull(result);
        long expected = converter.convert(source, Long.class);
        assertEquals(expected, result.get(), "AtomicLong should contain the numeric value parsed from the string");
    }

    @Test
    void toAtomicLong_WithZonedDateTime_ReturnsEpochMilli() {
        // GIVEN
        ZonedDateTime source = ZonedDateTime.of(2023, 3, 15, 12, 30, 45, 123_000_000, ZoneId.of("UTC"));
        // WHEN
        AtomicLong result = ZonedDateTimeConversions.toAtomicLong(source, converter);
        // THEN
        assertNotNull(result);
        long expected = converter.convert(source, Long.class);
        assertEquals(expected, result.get(), "AtomicLong should contain the epoch‑millis representation of the ZonedDateTime");
    }

    @Test
    void toAtomicLong_WithNullInput_ReturnsZero() {
        // GIVEN
        Object source = null;
        // WHEN
        AtomicLong result = ZonedDateTimeConversions.toAtomicLong(source, converter);
        // THEN
        assertNotNull(result);
        // Converter returns 0 for primitive numeric targets when source is null.
        assertEquals(0L, result.get(), "AtomicLong should be zero when the source object is null");
    }

//     @Test
//     void toAtomicLong_WithUnsupportedType_ThrowsException() {
//         // GIVEN
//         // No conversion to Long is defined for plain Object.
//         Object source = new Object();
//         // WHEN / THEN
//         assertThrows(ConversionException.class, () -> ZonedDateTimeConversions.toAtomicLong(source, converter), "Converting an unsupported type should result in a ConversionException");
//     }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("successfulConversionProvider")
    void toAtomicLong_SuccessfulConversions(String description, Object from, Converter converter, long expected) {
        AtomicLong result = callToAtomicLong(from, converter);
        assertNotNull(result, "Result must not be null");
        assertEquals(expected, result.get(), () -> "AtomicLong value mismatch for case: " + description);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("exceptionConversionProvider")
    void toAtomicLong_ExceptionalConversions(String description, Object from, Converter converter, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> callToAtomicLong(from, converter), () -> "Expected exception for case: " + description);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void toAtomicLong_WithNullConverterAndNullSource_ReturnsZero() {
        AtomicLong result = callToAtomicLong(null, null);
        assertNotNull(result);
        assertEquals(0L, result.get());
    }

    @Test
    void toAtomicLong_WithUnsupportedObjectAndNoConverter_ThrowsIllegalArgumentException() {
        Object source = new Object();
        assertThrows(IllegalArgumentException.class, () -> callToAtomicLong(source, null));
    }
}