package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.mockito.Mock;
import java.sql.Timestamp;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toAtomicLong_Test {

    /**
     * Converter used for all tests – created once for the whole test suite.
     */
    private static Converter converter;

    /**
     * Converter used for the majority of tests – created once for the whole suite.
     */
    private static Converter defaultConverter;

    @Mock
    Converter faultyConverter; // injected by Mockito

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter can be created with a no‑arg constructor; the default options are sufficient.
//         converter = new Converter();
//         defaultConverter = new Converter();
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
        defaultConverter = null;
    }

    /**
     * Supplies all inputs that should be converted successfully.
     */
    private static Stream<Arguments> provideSuccessfulConversions() {
        // Helper calendar with a known epoch‑millis value
        Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utcCal.setTimeInMillis(987_654_321L);
        return Stream.of(
                // ---------- Numeric conversions ----------
                Arguments.of(123L, 123L),
                Arguments.of(Integer.valueOf(45), 45L),
                Arguments.of("6789", 6_789L),
                Arguments.of(new BigDecimal("12.34"), 12L),
                Arguments.of(new BigInteger("9876543210"), 9_876_543_210L),
                Arguments.of(Double.valueOf("123.456"), 123L),
                Arguments.of(Float.valueOf("78.9"), 78L),
                Arguments.of(Boolean.TRUE, 1L),
                Arguments.of(Boolean.FALSE, 0L),
                Arguments.of(null, 0L),
                // ---------- Date/Time conversions ----------
                // 2020‑12‑31T00:00:00Z
                Arguments.of(new Date(1_609_459_200_000L), 1_609_459_200_000L),
                Arguments.of(new Timestamp(123_456_789L), 123_456_789L),
                Arguments.of(utcCal, 987_654_321L),
                Arguments.of(LocalDate.of(2022, 3, 15), LocalDate.of(2022, 3, 15).toEpochDay()),
                // ---------- String edge cases ----------
                Arguments.of("   42  ", 42L),
                Arguments.of("+99", 99L),
                Arguments.of("-77", -77L),
                Arguments.of("00123", 123L)
        );
    }

    /**
     * Supplies inputs that must cause a specific exception.
     */
    private static Stream<Arguments> provideExceptionConversions() {
        return Stream.of(
                // ---------- String parsing errors ----------
                // scientific notation
                Arguments.of("1e3", NumberFormatException.class),
                // empty string
                Arguments.of("", NumberFormatException.class),
                // > Long.MAX_VALUE
                Arguments.of("9223372036854775808", NumberFormatException.class),
                // < Long.MIN_VALUE
                Arguments.of("-9223372036854775809", NumberFormatException.class),
                // non‑numeric boolean‑like string
                Arguments.of("yes", NumberFormatException.class),
                // misspelled boolean
                Arguments.of("falsee", NumberFormatException.class),
                // ---------- Unsupported source types ----------
                Arguments.of(new Object(), IllegalArgumentException.class),
                Arguments.of(new int[] { 1, 2, 3 }, IllegalArgumentException.class),
                Arguments.of(new HashMap<>(), IllegalArgumentException.class)
        );
    }

    /**
     * Safe string representation for debugging (handles {@code null}).
     */
    private static String safeToString(Object obj) {
        return obj == null ? "null" : obj.toString();
    }

    /**
     * Verify that {@code LocalDateConversions.toAtomicLong} correctly delegates to the
     * {@code Converter} conversion to {@code long} for a variety of source types.
     */
    @Test
    void testToAtomicLongWithVariousSupportedTypes() {
        // Prepare a collection of representative source objects.
        Object[] sources = new Object[]{
                // Long
                123L,
                // Integer
                Integer.valueOf(456),
                // Short
                Short.valueOf((short) 7),
                // Byte
                Byte.valueOf((byte) 3),
                // String that can be parsed as a number
                "789",
                // BigDecimal (fractional part ignored for long)
                new BigDecimal("1011.99"),
                // BigInteger
                new BigInteger("2022"),
                // java.util.Date
                Date.from(Instant.ofEpochMilli(1_600_000_000_000L)),
                // Timestamp
                Timestamp.valueOf(LocalDateTime.of(2020, 5, 15, 12, 30, 45)),
                // Calendar
                Calendar.getInstance(TimeZone.getTimeZone("UTC")),
                // Instant
                Instant.ofEpochSecond(1_600_000_000L),
                // LocalDate (epoch day)
                LocalDate.of(2021, 3, 14),
                // LocalDateTime (epoch second)
                LocalDateTime.of(2021, 3, 14, 9, 26, 53),
                // ZonedDateTime
                ZonedDateTime.of(2021, 3, 14, 9, 26, 53, 0, ZoneOffset.UTC),
                // OffsetDateTime
                OffsetDateTime.of(2021, 3, 14, 9, 26, 53, 0, ZoneOffset.UTC)
        };
        for (Object src : sources) {
            // Expected value using the public Converter API.
            Long expected = converter.convert(src, Long.class);
            // The method under test.
            AtomicLong actual = LocalDateConversions.toAtomicLong(src, converter);
            assertNotNull(actual, "Resulting AtomicLong must not be null for source: " + src);
            assertEquals(expected.longValue(), actual.get(),
                    "Incorrect conversion for source: " + src);
        }
    }

    /**
     * Verify the handling of {@code null} as the source value.
     * According to the Converter contract, a {@code null} source yields {@code 0}
     * for numeric primitive targets.
     */
    @Test
    void testToAtomicLongWithNullSource() {
        AtomicLong result = LocalDateConversions.toAtomicLong(null, converter);
        assertNotNull(result, "Result should never be null even when source is null");
        assertEquals(0L, result.get(), "Null source must be converted to 0");
    }

    @ParameterizedTest(name = "[{index}] from={0} → expected={1}")
    @MethodSource("provideSuccessfulConversions")
    void testToAtomicLongSuccess(Object from, long expected) {
        // Use the default converter (null in JSON means “use the normal converter”)
        AtomicLong result = LocalDateConversions.toAtomicLong(from, defaultConverter);
        assertNotNull(result, "Result must never be null");
        assertEquals(expected, result.get(),
                () -> "Incorrect conversion for source: " + safeToString(from));
    }

    @ParameterizedTest(name = "[{index}] from={0} → throws {1}")
    @MethodSource("provideExceptionConversions")
    void testToAtomicLongExceptions(Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException,
                () -> LocalDateConversions.toAtomicLong(from, defaultConverter),
                () -> "Expected " + expectedException.getSimpleName() + " for source: " + safeToString(from));
    }

    @Test
    void testToAtomicLongPropagatesConverterException() {
        // Simulate a converter that throws a RuntimeException for any conversion request.
        when(faultyConverter.convert(any(), eq(Long.class)))
                .thenThrow(new RuntimeException("Converter failure"));
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> LocalDateConversions.toAtomicLong("123", faultyConverter),
                "The RuntimeException from the faulty converter must be propagated");
        assertEquals("Converter failure", ex.getMessage());
    }
}