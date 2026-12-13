package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DateConversions_toAtomicLong_Test {

    /**
     * The Converter instance used for all tests.
     */
    private static Converter converter;

    /**
     * Simple POJO used for the custom‑converter test.
     */
    static final class CustomObject {
        // No fields required – the converter mock decides what to return.
    }

    /**
     * Dummy ConversionException used for testing when the real class is not available.
     */
    static class ConversionException extends RuntimeException {

        public ConversionException(String message) {
            super(message);
        }
    }

    /**
     * Holder for successful conversion test data.
     */
    static final class ArgumentsHolder {

        final Object from;

        // null means use the default static 'converter'
        final Converter customConverter;

        final long expected;

        final String description;

        ArgumentsHolder(Object from, Converter customConverter, long expected, String description) {
            this.from = from;
            this.customConverter = customConverter;
            this.expected = expected;
            this.description = description;
        }
    }

    /**
     * Holder for exception‑expectation test data.
     */
    static final class ExceptionHolder {

        final Object from;

        final Converter customConverter;

        final Class<? extends Throwable> expectedException;

        final String description;

        ExceptionHolder(Object from, Converter customConverter, Class<? extends Throwable> expectedException, String description) {
            this.from = from;
            this.customConverter = customConverter;
            this.expectedException = expectedException;
            this.description = description;
        }
    }

    /**
     * Holder for tests that involve a specially configured Converter.
     */
    static final class CustomConverterHolder {

        final Object from;

        // null when we expect an exception
        final Long expectedLong;

        // null when we expect success
        final Class<? extends Throwable> expectedException;

        final String description;

        CustomConverterHolder(Object from, long expectedLong, String description) {
            this.from = from;
            this.expectedLong = expectedLong;
            this.expectedException = null;
            this.description = description;
        }

        CustomConverterHolder(Object from, Class<? extends Throwable> expectedException, String description) {
            this.from = from;
            this.expectedLong = null;
            this.expectedException = expectedException;
            this.description = description;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Converter requires a ConverterOptions instance.  We mock the options so that
        // no custom overrides are supplied – the default conversion table is used.
        ConverterOptions mockOptions = org.mockito.Mockito.mock(ConverterOptions.class);
        // The options map is never used in these simple conversions, but we provide an empty map
        // to satisfy the constructor contract.
        org.mockito.Mockito.when(mockOptions.getConverterOverrides()).thenReturn(Collections.emptyMap());
        converter = new Converter(mockOptions);
    }

    /**
     * Conversion scenarios where a valid {@code AtomicLong} is expected.
     */
    static Stream<ArgumentsHolder> conversionScenarios() {
        return Stream.of(// Long instance
        new ArgumentsHolder(123L, null, 123L, "Direct conversion of a Long instance"), // Integer (boxed)
        new ArgumentsHolder(Integer.valueOf(456), null, 456L, "Boxed Integer"), // String number
        new ArgumentsHolder("789", null, 789L, "String containing a valid decimal number"), // Negative string
        new ArgumentsHolder("-42", null, -42L, "String with a negative number"), // java.util.Date (epoch millis)
        new ArgumentsHolder(new Date(1_600_000_000_000L), null, 1_600_000_000_000L, "java.util.Date – epoch milliseconds"), // Calendar (UTC)
        new ArgumentsHolder(createUtcCalendar(1_600_000_000_000L), null, 1_600_000_000_000L, "Calendar – epoch milliseconds"), // BigDecimal (fraction truncated)
        new ArgumentsHolder(new BigDecimal("12345.67"), null, 12_345L, "BigDecimal – fractional part truncated"), // BigInteger
        new ArgumentsHolder(new BigInteger("9876543210"), null, 9_876_543_210L, "BigInteger – direct conversion"), // Instant
        new ArgumentsHolder(Instant.ofEpochMilli(1_600_000_000_000L), null, 1_600_000_000_000L, "Instant – epoch millis"), // LocalDateTime (interpreted as epoch millis in system default zone)
        new ArgumentsHolder(LocalDateTime.of(2020, 9, 13, 12, 26, 40), null, toEpochMilli(LocalDateTime.of(2020, 9, 13, 12, 26, 40)), "LocalDateTime – epoch millis in default zone"), // LocalDate (start‑of‑day epoch millis)
        new ArgumentsHolder(LocalDate.of(2020, 9, 13), null, toEpochMilli(LocalDate.of(2020, 9, 13)), "LocalDate – start‑of‑day epoch millis"), // java.sql.Timestamp
        new ArgumentsHolder(new Timestamp(1_600_000_000_000L), null, 1_600_000_000_000L, "SQL Timestamp – treated like Date"), // Short
        new ArgumentsHolder(Short.valueOf((short) 12), null, 12L, "Short instance"), // Double (fraction truncated)
        new ArgumentsHolder(Double.valueOf(123.99), null, 123L, "Double – fractional part truncated"), // String with whitespace
        new ArgumentsHolder("  42  ", null, 42L, "String with leading/trailing whitespace"), // String with explicit plus sign
        new ArgumentsHolder("+77", null, 77L, "String with explicit plus sign"), // StringBuilder (CharSequence)
        new ArgumentsHolder(new StringBuilder("256"), null, 256L, "StringBuilder – any CharSequence accepted"), // BigDecimal at Long.MAX_VALUE with fractional part
        new ArgumentsHolder(new BigDecimal("9223372036854775807.9"), null, Long.MAX_VALUE, "BigDecimal at Long.MAX_VALUE – fraction truncated"));
    }

    /**
     * Scenarios that are expected to throw an exception.
     */
    static Stream<ExceptionHolder> exceptionScenarios() {
        return Stream.of(// Invalid numeric string
        new ExceptionHolder("notANumber", null, NumberFormatException.class, "Invalid numeric string"), // Null source – the implementation of toLong throws NPE
        new ExceptionHolder(null, null, NullPointerException.class, "Null source object"), // Unsupported Boolean
        new ExceptionHolder(Boolean.TRUE, null, IllegalArgumentException.class, "Boolean is not a supported source type"), // Unsupported Object without a converter
        new ExceptionHolder(new Object(), null, IllegalArgumentException.class, "Generic Object with no converter"), // UUID (unsupported)
        new ExceptionHolder(UUID.randomUUID(), null, IllegalArgumentException.class, "UUID is not supported"), // Map (unsupported)
        new ExceptionHolder(Collections.singletonMap("key", 1), null, IllegalArgumentException.class, "Map is not supported"), // List (unsupported)
        new ExceptionHolder(List.of(1, 2, 3), null, IllegalArgumentException.class, "List is not supported"), // Double.NaN
        new ExceptionHolder(Double.NaN, null, IllegalArgumentException.class, "NaN cannot be represented as a long"), // Double.POSITIVE_INFINITY
        new ExceptionHolder(Double.POSITIVE_INFINITY, null, IllegalArgumentException.class, "Positive infinity not convertible"), // Float.NEGATIVE_INFINITY
        new ExceptionHolder(Float.NEGATIVE_INFINITY, null, IllegalArgumentException.class, "Negative infinity not convertible"), // Malformed CharSequence (non‑numeric)
        new ExceptionHolder(new StringBuilder("abc"), null, NumberFormatException.class, "Non‑numeric CharSequence"), // Whitespace‑only string
        new ExceptionHolder("   ", null, NumberFormatException.class, "String containing only whitespace"), // Hexadecimal notation
        new ExceptionHolder("0xFF", null, NumberFormatException.class, "Hexadecimal string not accepted"), // Scientific notation
        new ExceptionHolder("1e3", null, NumberFormatException.class, "Scientific notation not understood by Long.parseLong"), // Empty string
        new ExceptionHolder("", null, NumberFormatException.class, "Empty string"));
    }

    /**
     * Scenarios that rely on a custom {@link Converter}.
     */
    static Stream<CustomConverterHolder> customConverterScenarios() {
        return Stream.of(// Custom object with a converter that returns 555L
        new CustomConverterHolder(new CustomObject(), 555L, "Custom object converted via provided Converter"), // Converter that throws ConversionException
        new CustomConverterHolder("123", ConversionException.class, "Converter throws ConversionException"));
    }

    private static Calendar createUtcCalendar(long epochMilli) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    /**
     * Convert a {@link LocalDateTime} to epoch milliseconds using the system default zone.
     */
//     private static long toEpochMilli(LocalDateTime ldt) {
//         return ld.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
//     }

    /**
     * Convert a {@link LocalDate} (start of day) to epoch milliseconds using the system default zone.
     */
    private static long toEpochMilli(LocalDate ld) {
        return ld.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    @Test
    void toAtomicLong_fromLong_returnsCorrectAtomicLong() {
        Long source = 42L;
        AtomicLong result = DateConversions.toAtomicLong(source, converter);
        assertNotNull(result, "Resulting AtomicLong should not be null");
        assertEquals(42L, result.get(), "AtomicLong should contain the long value of the source");
    }

    @Test
    void toAtomicLong_fromStringNumber_returnsCorrectAtomicLong() {
        String source = "12345";
        AtomicLong result = DateConversions.toAtomicLong(source, converter);
        assertNotNull(result, "Resulting AtomicLong should not be null");
        assertEquals(12345L, result.get(), "AtomicLong should contain the parsed numeric value from the string");
    }

    @Test
    void toAtomicLong_fromNull_returnsZeroAtomicLong() {
        Object source = null;
        AtomicLong result = DateConversions.toAtomicLong(source, converter);
        assertNotNull(result, "Resulting AtomicLong should not be null even when source is null");
        assertEquals(0L, result.get(), "AtomicLong should be zero when the source object is null");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("conversionScenarios")
    void toAtomicLong_validConversions(ArgumentsHolder holder) {
        Converter used = holder.customConverter != null ? holder.customConverter : converter;
        AtomicLong result = DateConversions.toAtomicLong(holder.from, used);
        assertNotNull(result, "Result must never be null");
        assertEquals(holder.expected, result.get(), () -> "Unexpected AtomicLong value for case: " + holder.description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("exceptionScenarios")
    void toAtomicLong_expectedExceptions(ExceptionHolder holder) {
        Converter used = holder.customConverter != null ? holder.customConverter : converter;
        assertThrows(holder.expectedException, () -> DateConversions.toAtomicLong(holder.from, used), () -> "Expected exception not thrown for case: " + holder.description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("customConverterScenarios")
    void toAtomicLong_customConverter(CustomConverterHolder holder) throws Exception {
        // Create a mock Converter that either returns a long or throws ConversionException.
        Converter mockConverter = mock(Converter.class);
        if (holder.expectedException == null) {
            // Successful conversion – stub the generic convert method.
            when(mockConverter.convert(eq(holder.from), eq(Long.class))).thenReturn(holder.expectedLong);
        } else {
            // Failure – make the mock throw the expected exception.
            when(mockConverter.convert(eq(holder.from), eq(Long.class))).thenThrow(holder.expectedException.getDeclaredConstructor(String.class).newInstance("forced failure"));
        }
        if (holder.expectedException == null) {
            AtomicLong result = DateConversions.toAtomicLong(holder.from, mockConverter);
            assertNotNull(result);
            assertEquals(holder.expectedLong.longValue(), result.get(), "Custom converter should produce the expected long value");
        } else {
            assertThrows(holder.expectedException, () -> DateConversions.toAtomicLong(holder.from, mockConverter), "Custom converter should propagate the expected exception");
        }
    }

    @Test
    @DisplayName("LocalTime conversion yields a non‑negative long (contract unspecified)")
    void toAtomicLong_localTimeProducesNonNegativeValue() {
        LocalTime time = LocalTime.of(12, 26, 40);
        AtomicLong result = DateConversions.toAtomicLong(time, converter);
        assertNotNull(result);
        // The exact value is implementation‑dependent; we only assert that it is a sensible non‑negative number.
        assertTrue(result.get() >= 0, "LocalTime conversion should not produce a negative value");
    }
}