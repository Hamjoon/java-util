package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.sql.Timestamp;

@ExtendWith(MockitoExtension.class)
class DateConversions_toBigInteger_Test {

    private Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Force UTC to make epoch‑second calculations deterministic.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @BeforeEach
    void setupBeforeEach() {
        // The Converter requires a ConverterOptions instance; use an anonymous concrete subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    private static Stream<Arguments> standardConversionProvider() {
        return Stream.of(Arguments.of("Convert java.util.Date epoch (0 ms) → 0", new Date(0L), BigInteger.valueOf(0)), Arguments.of("Convert java.sql.Timestamp 1 234 567 890 ms → 1234567890", new Timestamp(1_234_567_890L), BigInteger.valueOf(1_234_567_890L)));
    }

    private static Stream<Arguments> temporalConversionProvider() {
        return Stream.of(Arguments.of("Instant epoch‑seconds 1622548800 → 1622548800", Instant.ofEpochSecond(1_622_548_800L), BigInteger.valueOf(1_622_548_800L)), Arguments.of("LocalDateTime 2021‑06‑1T12:00 (UTC) → 1622558400", LocalDateTime.of(2021, 6, 1, 12, 0), BigInteger.valueOf(1_622_558_400L)), Arguments.of("LocalDate 2021‑06‑1 (midnight UTC) → 1622505600", LocalDate.of(2021, 6, 1), BigInteger.valueOf(1_622_505_600L)), Arguments.of("ZonedDateTime 2021‑06‑1T12:00Z → 1622558400", ZonedDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneId.of("UTC")), BigInteger.valueOf(1_622_558_400L)), Arguments.of("OffsetDateTime 2021‑06‑1T12:00+02:00 → 1622551200", OffsetDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneOffset.ofHours(2)), BigInteger.valueOf(1_622_551_200L)));
    }

    private static Stream<Arguments> numericConversionProvider() {
        return Stream.of(Arguments.of("Long 1622558400 → 1622558400", Long.valueOf(1_622_558_400L), BigInteger.valueOf(1_622_558_400L)), Arguments.of("Double 1622558400.75 → 1622558400 (truncates)", Double.valueOf(1_622_558_400.75), BigInteger.valueOf(1_622_558_400L)), Arguments.of("BigDecimal \"1622558400\" → 1622558400", new BigDecimal("1622558400"), BigInteger.valueOf(1_622_558_400L)), Arguments.of("AtomicLong 1622558400 → 1622558400", new AtomicLong(1_622_558_400L), BigInteger.valueOf(1_622_558_400L)));
    }

    private static Stream<Arguments> unsupportedTemporalProvider() {
        return Stream.of(Arguments.of("LocalTime cannot be converted to an Instant", LocalTime.of(12, 34, 56)), Arguments.of("java.sql.Date (date‑only) is unsupported", new java.sql.Date(0L)), Arguments.of("Generic Map is unsupported", Collections.emptyMap()));
    }

    private static Stream<Arguments> numericEdgeCaseProvider() {
        return Stream.of(Arguments.of("Double.NaN is illegal", Double.NaN, IllegalArgumentException.class), Arguments.of("Double.POSITIVE_INFINITY is illegal", Double.POSITIVE_INFINITY, IllegalArgumentException.class), Arguments.of("BigDecimal exceeding Long.MAX_VALUE triggers overflow", // Long.MAX_VALUE + 1
        new BigDecimal("9223372036854775808"), ArithmeticException.class));
    }

    private static Stream<Arguments> rangeExceptionProvider() {
        return Stream.of(Arguments.of("Date with millis beyond Instant.MAX throws DateTimeException", new Date(Long.MAX_VALUE), DateTimeException.class), Arguments.of("Instant with max seconds + max nanos exceeds range", Instant.ofEpochSecond(Long.MAX_VALUE, 999_999_999L), DateTimeException.class));
    }

    /**
     * Verify that {@code DateConversions.toBigInteger} obtains an {@link Instant}
     * from the supplied value and then delegates to {@link InstantConversions#toBigInteger}.
     */
    @Test
    void toBigInteger_delegatesToInstantConversions() {
        // GIVEN – a concrete Date instance (represents a known instant)
        // 2020‑09‑13T12:26:40Z
        Date date = new Date(1_600_000_000_000L);
        Instant expectedInstant = DateConversions.toInstant(date, converter);
        // AND – a predetermined BigInteger that the static delegate should return
        BigInteger expectedBigInt = new BigInteger("12345678901234567890");
        // Mock the static method in InstantConversions
        try (MockedStatic<InstantConversions> mockedInstantConv = mockStatic(InstantConversions.class)) {
            mockedInstantConv.when(() -> InstantConversions.toBigInteger(expectedInstant, converter)).thenReturn(expectedBigInt);
            // WHEN – the method under test is invoked
            BigInteger actual = DateConversions.toBigInteger(date, converter);
            // THEN – the result is the value supplied by the mocked static method
            assertEquals(expectedBigInt, actual);
            // Verify that the static method was called exactly once with the expected arguments
            mockedInstantConv.verify(() -> InstantConversions.toBigInteger(expectedInstant, converter), times(1));
        }
    }

    /**
     * Verify that a {@code null} source value yields {@code null} (the behaviour of
     * {@link InstantConversions#toBigInteger} for a {@code null} instant is to return {@code null}).
     */
    @Test
    void toBigInteger_nullInputReturnsNull() {
        // Mock the static method to return null when a null Instant is supplied
        try (MockedStatic<InstantConversions> mockedInstantConv = mockStatic(InstantConversions.class)) {
            mockedInstantConv.when(() -> InstantConversions.toBigInteger(null, converter)).thenReturn(null);
            // The DateConversions.toInstant implementation returns null for a null input
            BigInteger result = DateConversions.toBigInteger(null, converter);
            assertNull(result);
            mockedInstantConv.verify(() -> InstantConversions.toBigInteger(null, converter), times(1));
        }
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("standardConversionProvider")
    void toBigInteger_standardConversions(String description, Object from, BigInteger expected) {
        assertEquals(expected, DateConversions.toBigInteger(from, null), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("temporalConversionProvider")
    void toBigInteger_temporalTypes(String description, Object from, BigInteger expected) {
        assertEquals(expected, DateConversions.toBigInteger(from, null), description);
    }

    @Test
    void toBigInteger_calendarConversion() {
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calendar.setTimeInMillis(0L);
        assertEquals(BigInteger.valueOf(0), DateConversions.toBigInteger(calendar, null), "Calendar set to epoch (UTC) should convert to 0");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("numericConversionProvider")
    void toBigInteger_numericTypes(String description, Object from, BigInteger expected) {
        assertEquals(expected, DateConversions.toBigInteger(from, null), description);
    }

    @Test
    void toBigInteger_negativeDate() {
        // Date -1000 ms => instant of -1 second (rounded toward previous whole second)
        Date date = new Date(-1_000L);
        assertEquals(BigInteger.valueOf(-1), DateConversions.toBigInteger(date, null), "Date before epoch should round to previous whole second");
    }

    @Test
    void toBigInteger_maxInstant() {
        Instant max = Instant.ofEpochSecond(Long.MAX_VALUE);
        assertEquals(BigInteger.valueOf(Long.MAX_VALUE), DateConversions.toBigInteger(max, null), "Maximum epoch‑second instant should convert to the same BigInteger value");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedTemporalProvider")
    void toBigInteger_unsupportedTemporalTypes(String description, Object from) {
        assertThrows(IllegalArgumentException.class, () -> DateConversions.toBigInteger(from, null), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("numericEdgeCaseProvider")
    void toBigInteger_numericEdgeCases(String description, Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> DateConversions.toBigInteger(from, null), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("rangeExceptionProvider")
    void toBigInteger_rangeExceptions(String description, Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> DateConversions.toBigInteger(from, null), description);
    }
}
