package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toDuration_Test {

    /**
     * Shared {@link Converter} used by all test cases.
     */
    private static Converter converter;

    /**
     * Shared {@link Converter} used for the “identity” test cases (real implementation).
     */
    private static Converter identityConverter;

    /**
     * Mock that maps the string "ten" → 10L.
     */
    @Mock
    Converter stringToTenConverter;

    /**
     * Mock that maps Boolean.TRUE → 1L.
     */
    @Mock
    Converter booleanToOneConverter;

    /**
     * Mock that returns {@code null} for any conversion (to trigger NPE).
     */
    @Mock
    Converter nullReturningConverter;

    /**
     * Mock that throws a RuntimeException when invoked.
     */
    @Mock
    Converter exceptionThrowingConverter;

    /**
     * Initialise the shared {@link Converter} once for the whole test suite.
     */
    @BeforeAll
    static void setupBeforeAll() {
        // Use the default constructor to obtain a standard Converter instance.
//         converter = new Converter();
//         identityConverter = new Converter();
    }

    @BeforeEach
    void setupCustomMocks() {
        // stringToTenConverter: only handle the exact string "ten"
        when(stringToTenConverter.convert(eq("ten"), eq(Long.class))).thenReturn(10L);
        // booleanToOneConverter: Boolean.TRUE → 1L
        when(booleanToOneConverter.convert(eq(Boolean.TRUE), eq(Long.class))).thenReturn(1L);
        // nullReturningConverter: always returns null
        when(nullReturningConverter.convert(any(), eq(Long.class))).thenReturn(null);
        // exceptionThrowingConverter: always throws a RuntimeException
        when(exceptionThrowingConverter.convert(any(), eq(Long.class))).thenThrow(new RuntimeException("Converter failure"));
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static references – not strictly necessary but keeps the pattern tidy.
        converter = null;
        identityConverter = null;
    }

    /**
     * Supplies the valid conversion data used by {@link #toDuration_validConversions}.
     */
    private static Stream<Arguments> validConversionProvider() {
        return // Long
        Stream.// Long
        of(// String numeric
        Arguments.of("Long value → Duration.ofMillis(123)", 123L, Duration.ofMillis(123L)), // java.util.Date (epoch + 1 000 ms)
        Arguments.of("String numeric → Duration.ofMillis(456)", "456", Duration.ofMillis(456L)), // Instant
        Arguments.of("Date → Duration.ofMillis(1000)", new Date(1000L), Duration.ofMillis(1000L)), // LocalDateTime (epoch + 3 seconds)
        Arguments.of("Instant → Duration.ofMillis(2000)", Instant.ofEpochMilli(2000L), Duration.ofMillis(2000L)), // ZonedDateTime (UTC, epoch + 4 seconds)
        Arguments.of("LocalDateTime → Duration.ofMillis(3000)", LocalDateTime.ofInstant(Instant.ofEpochSecond(3), ZoneOffset.UTC), Duration.ofMillis(3000L)), // AtomicInteger
        Arguments.of("ZonedDateTime → Duration.ofMillis(4000)", ZonedDateTime.ofInstant(Instant.ofEpochSecond(4), ZoneId.of("UTC")), Duration.ofMillis(4000L)), // AtomicLong
        Arguments.of("AtomicInteger → Duration.ofMillis(10)", new AtomicInteger(10), Duration.ofMillis(10L)), // Calendar (epoch + 3000 ms)
        Arguments.of("AtomicLong → Duration.ofMillis(20)", new AtomicLong(20L), Duration.ofMillis(20L)), Arguments.of("Calendar → Duration.ofMillis(3000)", new GregorianCalendar() {

            {
                setTimeInMillis(3000L);
            }
        }, // OffsetDateTime (epoch + 4000 ms)
        Duration.ofMillis(3000L)), // BigDecimal
        Arguments.of("OffsetDateTime → Duration.ofMillis(4000)", OffsetDateTime.ofInstant(Instant.ofEpochMilli(4000L), ZoneOffset.UTC), Duration.ofMillis(4000L)), // BigInteger
        Arguments.of("BigDecimal → Duration.ofMillis(12345)", BigDecimal.valueOf(12345), Duration.ofMillis(12345L)), // Negative numeric string
        Arguments.of("BigInteger → Duration.ofMillis(5678)", BigInteger.valueOf(5678), Duration.ofMillis(5678L)), // Long.MAX_VALUE
        Arguments.of("Negative string → Duration.ofMillis(-15)", "-15", Duration.ofMillis(-15L)), // Long.MIN_VALUE
        Arguments.of("Long.MAX_VALUE → Duration.ofMillis(Long.MAX_VALUE)", Long.MAX_VALUE, Duration.ofMillis(Long.MAX_VALUE)), Arguments.of("Long.MIN_VALUE → Duration.ofMillis(Long.MIN_VALUE)", Long.MIN_VALUE, Duration.ofMillis(Long.MIN_VALUE)));
    }

    /**
     * Verify that a {@link Long} value is interpreted as milliseconds.
     */
    @Test
    void toDuration_fromLong_returnsCorrectDuration() {
        Long source = 1_234L;
        Duration expected = Duration.ofMillis(source);
        Duration actual = NumberConversions.toDuration(source, converter);
        assertEquals(expected, actual, "Duration should be created from the long value directly");
    }

    /**
     * Verify that a {@link Integer} value is correctly converted to milliseconds.
     */
    @Test
    void toDuration_fromInteger_returnsCorrectDuration() {
        Integer source = 5_678;
        Duration expected = Duration.ofMillis(source.longValue());
        Duration actual = NumberConversions.toDuration(source, converter);
        assertEquals(expected, actual);
    }

    /**
     * Verify that a numeric {@link String} is parsed to a long and turned into a {@link Duration}.
     */
    @Test
    void toDuration_fromStringNumber_returnsCorrectDuration() {
        String source = "9_876";
        Duration expected = Duration.ofMillis(9_876L);
        Duration actual = NumberConversions.toDuration(source, converter);
        assertEquals(expected, actual);
    }

    /**
     * Verify that a {@code null} source yields a zero‑length {@link Duration}.
     */
    @Test
    void toDuration_fromNull_returnsZeroDuration() {
        Duration expected = Duration.ofMillis(0);
        Duration actual = NumberConversions.toDuration(null, converter);
        assertEquals(expected, actual);
    }

    /**
     * Verify that a {@link java.math.BigDecimal} is converted correctly.
     */
    @Test
    void toDuration_fromBigDecimal_returnsCorrectDuration() {
        java.math.BigDecimal source = new java.math.BigDecimal("12345");
        Duration expected = Duration.ofMillis(12_345L);
        Duration actual = NumberConversions.toDuration(source, converter);
        assertEquals(expected, actual);
    }

    /**
     * Parameterised test that runs all *valid* conversion scenarios that rely on the
     * default {@link Converter} implementation (i.e. “identity” behaviour).
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validConversionProvider")
    void toDuration_validConversions(String description, Object source, Duration expected) {
        Duration actual = NumberConversions.toDuration(source, identityConverter);
        assertEquals(expected, actual, description);
    }

    @Test
    void toDuration_nullSource_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> NumberConversions.toDuration(null, identityConverter), "Passing a null source should result in NullPointerException");
    }

    @Test
    void toDuration_nonNumericString_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> NumberConversions.toDuration("not-a-number", identityConverter), "A non‑numeric String must cause NumberFormatException");
    }

    @Test
    void toDuration_unsupportedBoolean_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> NumberConversions.toDuration(Boolean.TRUE, identityConverter), "Unsupported Boolean should cause IllegalArgumentException");
    }

    @Test
    void toDuration_emptyString_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> NumberConversions.toDuration("", identityConverter), "Empty string cannot be parsed and must raise NumberFormatException");
    }

    @Test
    void toDuration_NaN_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> NumberConversions.toDuration(Double.NaN, identityConverter), "NaN is not a valid numeric value for conversion to long");
    }

    @Test
    void toDuration_InfiniteFloat_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> NumberConversions.toDuration(Float.POSITIVE_INFINITY, identityConverter), "Infinite floating‑point values must cause IllegalArgumentException");
    }

    @Test
    void toDuration_stringOverflow_throwsNumberFormatException() {
        // Long.MAX_VALUE + 1
        String overflow = "9223372036854775808";
        assertThrows(NumberFormatException.class, () -> NumberConversions.toDuration(overflow, identityConverter), "Parsing a value larger than Long.MAX_VALUE should throw NumberFormatException");
    }

    @Test
    void toDuration_bigDecimalOverflow_throwsIllegalArgumentException() {
        BigDecimal tooBig = BigDecimal.valueOf(Long.MAX_VALUE).add(BigDecimal.ONE);
        assertThrows(IllegalArgumentException.class, () -> NumberConversions.toDuration(tooBig, identityConverter), "BigDecimal exceeding long range must trigger IllegalArgumentException");
    }

    @Test
    void toDuration_unsupportedDurationInstance_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> NumberConversions.toDuration(Duration.ofSeconds(5), identityConverter), "Passing a Duration itself is unsupported and should raise IllegalArgumentException");
    }

    @Test
    void toDuration_arbitraryObject_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> NumberConversions.toDuration(new Object(), identityConverter), "Arbitrary non‑numeric object must cause IllegalArgumentException");
    }

    @Test
    void toDuration_customStringConverter_mapsTenToDuration() {
        Duration actual = NumberConversions.toDuration("ten", stringToTenConverter);
        assertEquals(Duration.ofMillis(10L), actual, "Custom converter should map \"ten\" → 10 ms");
    }

    @Test
    void toDuration_customBooleanConverter_mapsTrueToDuration() {
        Duration actual = NumberConversions.toDuration(Boolean.TRUE, booleanToOneConverter);
        assertEquals(Duration.ofMillis(1L), actual, "Custom converter should map Boolean.TRUE → 1 ms");
    }

    @Test
    void toDuration_converterReturnsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> NumberConversions.toDuration("any", nullReturningConverter), "A converter that returns null must cause NullPointerException inside toDuration");
    }

    @Test
    void toDuration_converterThrowsRuntimeException_propagatesException() {
        RuntimeException ex = assertThrows(RuntimeException.class, () -> NumberConversions.toDuration("123", exceptionThrowingConverter), "RuntimeException from converter should be propagated");
        assertEquals("Converter failure", ex.getMessage());
    }
}