package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimestampConversions_toBigDecimal_Test {

    /**
     * Converter used for all test cases.
     */
    private final Converter converter = new Converter(new DefaultConverterOptions());

    /**
     * Converter used for most test cases – a real instance with default options.
     */
    private final Converter defaultConverter = new Converter(new DefaultConverterOptions());

    /**
     * Helper that creates a {@link Timestamp} from a date string (ISO‑8601) and a time.
     */
    private Timestamp createTimestamp(String isoDate, int hour, int minute, int second, int nanos) {
        return Timestamp.from(LocalDate.parse(isoDate).atTime(hour, minute, second, nanos).atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * Helper that creates a {@link Timestamp} from a millisecond value.
     */
    private static Timestamp tsOfMillis(long millis) {
        return new Timestamp(millis);
    }

    /**
     * Helper that invokes the package‑private {@code InstantConversions.toBigDecimal} via reflection.
     */
    private static BigDecimal expectedFromInstant(Instant instant, Converter converter) throws Exception {
        Class<?> ic = Class.forName("com.cedarsoftware.util.convert.InstantConversions");
        Method m = ic.getDeclaredMethod("toBigDecimal", Instant.class, Converter.class);
        m.setAccessible(true);
        return (BigDecimal) m.invoke(null, instant, converter);
    }

    /**
     * Parameter source for successful conversion scenarios.
     *
     * Each {@link Arguments} entry contains:
     * <ul>
     *   <li>a {@link Timestamp} instance (may have custom nanoseconds),</li>
     *   <li>a {@link Converter} (or {@code null}),</li>
     *   <li>a description string for readability.</li>
     * </ul>
     */
//     private static Stream<Arguments> successfulConversionProvider() {
//         // Standard timestamp (2021‑06‑01T12:00:00Z) with a null converter.
//         Timestamp tsStandard = new Timestamp(1622548800000L);
//         // Epoch start (1970‑01‑01T00:00:00Z) with a non‑null default converter.
//         Timestamp tsEpoch = new Timestamp(0L);
//         // Negative epoch (one day before 1970‑01‑01).
//         Timestamp tsNegative = new Timestamp(-86_400_000L);
//         // Timestamp with explicit nanoseconds (non‑zero nanos).
//         Timestamp tsNanos = new Timestamp(1622548800123L);
//         tsNanos.setNanos(123_456_789);
//         // Maximum and minimum long values that a Timestamp can hold.
//         Timestamp tsMax = new Timestamp(Long.MAX_VALUE);
//         Timestamp tsMin = new Timestamp(Long.MIN_VALUE);
//         // Timestamp with a custom, non‑interfering converter.
//         Converter customConverter = new Converter(new DefaultConverterOptions());
//         return Stream.of(Arguments.of(tsStandard, null, "Standard conversion with null converter"), Arguments.of(tsEpoch, defaultConverter, "Epoch start with default converter"), Arguments.of(tsNegative, null, "Negative epoch with null converter"), Arguments.of(tsNanos, null, "Timestamp with non‑zero nanoseconds"), Arguments.of(tsMax, null, "Maximum long millisecond value"), Arguments.of(tsMin, null, "Minimum long millisecond value"), Arguments.of(tsEpoch, customConverter, "Epoch with custom non‑null converter"));
//     }

    /**
     * Verify that a {@link Timestamp} is correctly converted to {@link BigDecimal}.
     */
    @Test
    void testTimestampToBigDecimal() {
        // 1 second after epoch
        Timestamp ts1 = createTimestamp("1970-01-01", 0, 0, 1, 0);
        Timestamp ts2 = createTimestamp("2023-06-15", 12, 30, 45, 123_456_789);
        Timestamp ts3 = createTimestamp("2000-02-29", 23, 59, 59, 999_999_999);
        // Expected value is the same as what the Converter would produce for the same input.
        BigDecimal expected1 = converter.convert(ts1, BigDecimal.class);
        BigDecimal expected2 = converter.convert(ts2, BigDecimal.class);
        BigDecimal expected3 = converter.convert(ts3, BigDecimal.class);
        assertEquals(expected1, TimestampConversions.toBigDecimal(ts1, converter));
        assertEquals(expected2, TimestampConversions.toBigDecimal(ts2, converter));
        assertEquals(expected3, TimestampConversions.toBigDecimal(ts3, converter));
    }

    /**
     * A {@code null} source should result in {@code null} for object return types.
     */
    @Test
    void testNullInputReturnsNull() {
        assertNull(TimestampConversions.toBigDecimal(null, converter));
    }

    /**
     * Passing a non‑Timestamp object must result in a {@link ClassCastException}.
     */
    @Test
    void testInvalidSourceThrowsClassCastException() {
        // not a Timestamp
        Instant instant = Instant.now();
        assertThrows(ClassCastException.class, () -> TimestampConversions.toBigDecimal(instant, converter));
    }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("successfulConversionProvider")
//     void testSuccessfulConversions(Timestamp timestamp, Converter converter, String description) throws Exception {
//         // Arrange: obtain the expected BigDecimal by delegating to InstantConversions directly.
//         Instant instant = timestamp.toInstant();
//         BigDecimal expected = expectedFromInstant(instant, conv);
//         // Act: invoke the method under test.
//         BigDecimal actual = TimestampConversions.toBigDecimal(timestamp, conv);
//         // Assert: the result must match the expected value.
//         assertEquals(expected, actual, "Conversion result differs for case: " + description);
//     }

    /**
     * {@code null} source should cause a {@link NullPointerException} (the explicit cast fails).
     */
    @Test
    void testNullFromThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> TimestampConversions.toBigDecimal(null, null));
    }

    /**
     * Passing a non‑Timestamp source must result in a {@link ClassCastException}.
     */
    @Test
    void testNonTimestampSourceThrowsClassCastException() {
        // not a Timestamp
        Instant instant = Instant.now();
        assertThrows(ClassCastException.class, () -> TimestampConversions.toBigDecimal(instant, defaultConverter));
    }

    /**
     * A custom {@link Converter} that deliberately throws an exception must propagate it unchanged.
     */
    @Test
    void testConverterThrowsExceptionIsPropagated() {
        // Mock a Converter that throws IllegalStateException when converting Instant → BigDecimal.
        Converter explodingConverter = mock(Converter.class);
        when(explodingConverter.convert(any(Instant.class), eq(BigDecimal.class))).thenThrow(new IllegalStateException("converter‑error"));
        // For any other conversion delegate to a real converter to avoid NullPointerExceptions.
        when(explodingConverter.convert(any(), any())).thenAnswer(invocation -> {
            Object src = invocation.getArgument(0);
            Class<?> target = invocation.getArgument(1);
            return new Converter(new DefaultConverterOptions()).convert(src, target);
        });
        Timestamp ts = new Timestamp(0L);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> TimestampConversions.toBigDecimal(ts, explodingConverter));
        assertEquals("converter‑error", ex.getMessage());
    }

    /**
     * Verify that a {@link Timestamp} with zero nanoseconds still works with a non‑null converter.
     */
    @Test
    void testZeroNanosWithNonNullConverter() throws Exception {
        Timestamp ts = new Timestamp(123_456_789L);
        ts.setNanos(0);
        Converter conv = new Converter(new DefaultConverterOptions());
        BigDecimal expected = expectedFromInstant(ts.toInstant(), conv);
        BigDecimal actual = TimestampConversions.toBigDecimal(ts, conv);
        assertEquals(expected, actual);
    }
}