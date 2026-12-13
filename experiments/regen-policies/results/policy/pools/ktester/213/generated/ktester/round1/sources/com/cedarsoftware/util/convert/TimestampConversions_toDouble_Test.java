package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import java.time.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Calendar;
import java.util.Collections;
import java.util.Map;
import java.util.TimeZone;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TimestampConversions_toDouble_Test {

    /**
     * Converter used for all tests – created fresh for each test method.
     */
    private Converter converter;

    /**
     * Default {@link Converter} used for the majority of tests (when a non‑null converter is required).
     */
    private Converter defaultConverter;

    //     @BeforeEach
    void setupBeforeEach() {
        // The default options are sufficient for the conversions we test.
        converter = new Converter(new DefaultConverterOptions());
        defaultConverter = new Converter(new DefaultConverterOptions());
    }

    /**
     * Provides a wide range of source objects together with the expected double value
     * (or expected exception) for {@link TimestampConversions#toDouble(Object, Converter)}.
     */
    private static Stream<Arguments> provideToDoubleCases() {
        // Calendar set to 2500 ms after epoch (UTC)
        Calendar utcCalendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utcCalendar.setTimeInMillis(2500L);
        // Map representing a duration of 7.6 seconds (7 s + 600 ms)
        Map<String, Object> durationMap = Map.of("seconds", 7L, "nanos", 600_000_000L);
        return Stream.of(Arguments.of(Duration.ZERO, 0.0, null, "Zero duration should be converted to double value 0.0."), Arguments.of(Duration.ofSeconds(123), 123.0, null, "Duration with whole seconds only should produce the same numeric value."), Arguments.of(Duration.ofSeconds(5, 500_000_000), 5.5, null, "Duration containing nanoseconds should be reflected as fractional seconds."), Arguments.of(Duration.ofSeconds(-10, -300_000_000), -10.3, null, "Negative duration with nanoseconds should yield a negative double with correct fraction."), Arguments.of(new java.util.Date(1500L), 1.5, null, "java.util.Date representing 1500 ms after epoch should be converted to 1.5 seconds."), Arguments.of(utcCalendar, 2.5, null, "Calendar set to 2500 ms after epoch should produce 2.5 seconds."), Arguments.of(Instant.ofEpochSecond(2, 250_000_000), 2.25, null, "Instant with 2 seconds and 250 ms nanoseconds should be converted to 2.25."), Arguments.of(LocalDateTime.of(1970, 1, 1, 0, 0, 3, 500_000_000), 3.5, null, "LocalDateTime interpreted as UTC offset from epoch should yield 3.5 seconds."), Arguments.of("7.25", 7.25, null, "String containing a decimal number should be parsed and converted to the corresponding double."), Arguments.of(durationMap, 7.6, null, "Map with 'seconds' and 'nanos' keys should be converted to the corresponding double."), // According to the library contract a null source yields 0 for numeric primitives.
        Arguments.of(null, 0.0, null, "Null source should return 0.0 per contract."), Arguments.of(new Object(), null, IllegalArgumentException.class, "An unsupported type should cause an IllegalArgumentException."));
    }

    @Test
    void testTimestampToDouble() {
        // 1970‑01‑01T00:00:01.500000000Z  →  1.5 seconds
        Timestamp ts = Timestamp.from(Instant.ofEpochSecond(1, 500_000_000));
        double result = TimestampConversions.toDouble(ts, converter);
        assertEquals(1.5, result, 1e-12);
    }

    @Test
    void testDurationToDouble() {
        // Directly supply a Duration: 3 seconds + 250 000 000 nanos → 3.25
        Duration duration = Duration.ofSeconds(3, 250_000_000);
        double result = TimestampConversions.toDouble(duration, converter);
        assertEquals(3.25, result, 1e-12);
    }

    @Test
    void testLocalDateTimeToDouble() {
        // 2023‑03‑15T12:30:45.125Z → epoch seconds with fraction
        LocalDateTime ldt = LocalDateTime.of(2023, 3, 15, 12, 30, 45, 125_000_000);
        ZonedDateTime zdt = ldt.atZone(ZoneOffset.UTC);
        Duration expected = Duration.between(Instant.EPOCH, zdt.toInstant());
        double result = TimestampConversions.toDouble(ldt, converter);
        double expectedDouble = expected.getSeconds() + expected.getNano() / 1_000_000_000.0;
        assertEquals(expectedDouble, result, 1e-12);
    }

    @Test
    void testMapRepresentingDurationToDouble() {
        // Map with "seconds" and "nanos" keys.
        Map<String, Object> map = Map.of("seconds", 7L, "nanos", 600_000_000L);
        double result = TimestampConversions.toDouble(map, converter);
        assertEquals(7.6, result, 1e-12);
    }

    @Test
    void testNullInputReturnsZero() {
        double result = TimestampConversions.toDouble(null, converter);
        assertEquals(0.0, result, 0.0);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("provideToDoubleCases")
    void testToDouble(Object from, Double expectedValue, Class<? extends Throwable> expectedException, String description) {
        if (expectedException != null) {
            assertThrows(expectedException, () -> TimestampConversions.toDouble(from, null), description);
        } else {
            double result = TimestampConversions.toDouble(from, null);
            assertEquals(expectedValue, result, 1e-12, description);
        }
    }

    @Test
    void testUnparsableStringThrowsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> TimestampConversions.toDouble("not_a_number", null), "A string that cannot be parsed as a numeric value should cause NumberFormatException.");
    }

    @Test
    void testUnsupportedMapThrowsIllegalArgumentException() {
        Map<String, String> unsupportedMap = Collections.singletonMap("key", "value");
        assertThrows(IllegalArgumentException.class, () -> TimestampConversions.toDouble(unsupportedMap, null), "Passing a Map (which has no direct duration representation) should result in IllegalArgumentException.");
    }

    @Test
    void testConverterThrowsPropagatesException() {
        // A Converter that deliberately throws an IllegalStateException
        Converter explodingConverter = mock(Converter.class);
        when(explodingConverter.convert(any(), any())).thenThrow(new IllegalStateException("converter failure"));
        assertThrows(IllegalStateException.class, () -> TimestampConversions.toDouble(Duration.ZERO, explodingConverter), "If the supplied Converter throws an exception during conversion, toDouble must propagate it unchanged.");
    }

    @Test
    void testNullConverterWithMapThrowsNPE() {
        Map<String, Integer> map = Collections.singletonMap("a", 1);
        assertThrows(NullPointerException.class, () -> TimestampConversions.toDouble(map, null), "When a Map is supplied and the converter argument is null, a NullPointerException is expected.");
    }
}
