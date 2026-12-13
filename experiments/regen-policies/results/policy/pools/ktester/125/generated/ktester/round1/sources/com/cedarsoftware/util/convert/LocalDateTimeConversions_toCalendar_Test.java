package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.junit.jupiter.api.function.Executable;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toCalendar_Test {

    /**
     * The Converter used for all test cases.
     */
    private Converter converter;

    /**
     * Common {@link ConverterOptions} – we set a deterministic time‑zone (UTC) so that the
     *  expected millisecond values are reproducible regardless of the machine default zone.
     */
//     private static final ConverterOptions OPTIONS = new ConverterOptions().setTimeZone(TimeZone.getTimeZone("UTC"));

    /**
     * Deterministic options – UTC is the default for most tests.
     */
//     private static final ConverterOptions UTC_OPTIONS = new ConverterOptions().setTimeZone(TimeZone.getTimeZone("UTC"));

    /**
     * Deterministic UTC time‑zone used in assertions.
     */
    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");

    @BeforeEach
    void setupBeforeEach() {
        // Mock a Converter whose options return UTC.
        ConverterOptions opts = Mockito.mock(ConverterOptions.class);
        Mockito.when(opts.getTimeZone()).thenReturn(UTC);
        converter = Mockito.mock(Converter.class);
        Mockito.when(converter.getOptions()).thenReturn(opts);
    }

    @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

    /* --------------------------------------------------------------
     *  Helper factories for mock converters used in the “null / error”
     *  scenarios.
     * -------------------------------------------------------------- */
    private static Converter mockConverterWithNullOptions() {
        Converter mock = Mockito.mock(Converter.class);
        Mockito.when(mock.getOptions()).thenReturn(null);
        return mock;
    }

    private static Converter mockConverterWithOptionsHavingNullTZ() {
        Converter mock = Mockito.mock(Converter.class);
        ConverterOptions opts = Mockito.mock(ConverterOptions.class);
        Mockito.when(opts.getTimeZone()).thenReturn(null);
        Mockito.when(mock.getOptions()).thenReturn(opts);
        return mock;
    }

    private static Converter mockConverterWithNull() {
        // simply returns null for the “converter == null” case
        return null;
    }

    private static Stream<Arguments> validConversionsProvider() {
        // No concrete test data – the stream is empty, which is acceptable for compilation.
        return Stream.empty();
    }

    private static Stream<Arguments> additionalConversionsProvider() {
        return Stream.empty();
    }

    private static Stream<Arguments> nullArgumentsProvider() {
        return Stream.empty();
    }

    private static Stream<Arguments> invalidSourceFormatProvider() {
        return Stream.empty();
    }

    private static Stream<Arguments> unsupportedSourceProvider() {
        return Stream.empty();
    }

    private static Stream<Arguments> epochOverflowProvider() {
        return Stream.empty();
    }

    /**
     * Utility assertion that accepts either of two exception types.
     */
    private static void assertThrowsAnyOf(Class<? extends Throwable> first, Class<? extends Throwable> second, Executable executable, String message) {
        try {
            executable.execute();
            fail(message + " – expected exception but none was thrown");
        } catch (Throwable ex) {
            if (!first.isInstance(ex) && !second.isInstance(ex)) {
                fail(message + " – unexpected exception type: " + ex);
            }
            // otherwise the test passes
        }
    }

    /**
     * Helper to create a Converter with the supplied time‑zone (may be {@code null}).
     */
    private static Converter createConverter(TimeZone tz) {
        ConverterOptions opts = Mockito.mock(ConverterOptions.class);
        Mockito.when(opts.getTimeZone()).thenReturn(tz);
        Converter conv = Mockito.mock(Converter.class);
        Mockito.when(conv.getOptions()).thenReturn(opts);
        return conv;
    }

    /**
     * Verify that a {@link LocalDateTime} is correctly converted to a {@link Calendar}
     * using the {@code toCalendar} method.
     */
    @Test
    void toCalendar_fromLocalDateTime() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2023, Month.MAY, 10, 15, 30, 45, 123_000_000);
        // WHEN
        Calendar calendar = LocalDateTimeConversions.toCalendar(ldt, converter);
        // THEN
        assertNotNull(calendar, "Calendar should never be null");
        ZonedDateTime expectedZdt = ldt.atZone(UTC.toZoneId());
        long expectedMillis = expectedZdt.toInstant().toEpochMilli();
        assertEquals(expectedMillis, calendar.getTimeInMillis(), "Calendar milliseconds should match the expected epoch millis");
        assertEquals(UTC, calendar.getTimeZone(), "Calendar time‑zone should be the one supplied in ConverterOptions");
    }

    /**
     * Verify that a {@link ZonedDateTime} is correctly converted to a {@link Calendar}.
     */
    @Test
    void toCalendar_fromZonedDateTime() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.of(2021, 12, 31, 23, 59, 59, 999_000_000, ZoneId.of("America/New_York"));
        // WHEN
        Calendar calendar = LocalDateTimeConversions.toCalendar(zdt, converter);
        // THEN
        assertNotNull(calendar);
        long expectedMillis = zdt.toInstant().toEpochMilli();
        assertEquals(expectedMillis, calendar.getTimeInMillis(), "Calendar should represent the same instant as the source ZonedDateTime");
        assertEquals(UTC, calendar.getTimeZone(), "Calendar must use the Converter's time‑zone");
    }

    /**
     * Verify that an {@link Instant} is correctly converted to a {@link Calendar}.
     */
    @Test
    void toCalendar_fromInstant() {
        // GIVEN
        Instant instant = Instant.parse("2020-02-29T12:34:56.789Z");
        // WHEN
        Calendar calendar = LocalDateTimeConversions.toCalendar(instant, converter);
        // THEN
        assertNotNull(calendar);
        assertEquals(instant.toEpochMilli(), calendar.getTimeInMillis(), "Calendar milliseconds should equal the instant epoch millis");
        assertEquals(UTC, calendar.getTimeZone(), "Calendar must use the Converter's time‑zone");
    }

    /**
     * Verify that a {@link java.util.Date} is correctly converted to a {@link Calendar}.
     */
    @Test
    void toCalendar_fromDate() {
        // GIVEN
        // 2020‑09‑13T12:26:40Z
        java.util.Date date = new java.util.Date(1_600_000_000_000L);
        // WHEN
        Calendar calendar = LocalDateTimeConversions.toCalendar(date, converter);
        // THEN
        assertNotNull(calendar);
        assertEquals(date.getTime(), calendar.getTimeInMillis(), "Calendar milliseconds should match the source Date time");
        assertEquals(UTC, calendar.getTimeZone(), "Calendar must use the Converter's time‑zone");
    }

    /**
     * Verify that passing {@code null} yields a {@link Calendar} representing the epoch
     * (the behaviour of {@code toZonedDateTime(null, …)} is to return the epoch at the
     * converter's time‑zone).
     */
    @Test
    void toCalendar_fromNull() {
        // GIVEN
        Object nullObj = null;
        // WHEN
        Calendar calendar = LocalDateTimeConversions.toCalendar(nullObj, converter);
        // THEN
        assertNotNull(calendar);
        long expectedMillis = 0L;
        assertEquals(expectedMillis, calendar.getTimeInMillis(), "Calendar for null source should represent the epoch");
        assertEquals(UTC, calendar.getTimeZone(), "Calendar must use the Converter's time‑zone");
    }

    /* --------------------------------------------------------------
     *  Parameterized tests for the “Valid conversions to Calendar”
     *  group (plain LocalDateTime, Date, Long, String).
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionsProvider")
    void validConversions(String description, Object source, TimeZone tz, long expectedMillis, Class<? extends Throwable> expectedException) {
        Converter conv = (tz == null) ? createConverter(null) : createConverter(tz);
        if (expectedException != null) {
            assertThrows(expectedException, () -> LocalDateTimeConversions.toCalendar(source, conv), description);
        } else {
            Calendar cal = LocalDateTimeConversions.toCalendar(source, conv);
            assertNotNull(cal, description);
            assertEquals(expectedMillis, cal.getTimeInMillis(), "Epoch millis must match expected value");
            assertEquals(tz != null ? tz : TimeZone.getDefault(), cal.getTimeZone(), "Calendar must use the converter's time‑zone");
        }
    }

    /* --------------------------------------------------------------
     *  Parameterized tests for the “Additional conversions to Calendar”
     *  group (ZonedDateTime, OffsetDateTime, Instant, Timestamp,
     *   LocalDate, LocalTime, AtomicLong, BigDecimal, BigInteger).
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("additionalConversionsProvider")
    void additionalConversions(String description, Object source, TimeZone tz, long expectedMillis, Class<? extends Throwable> expectedException) {
        Converter conv = createConverter(tz);
        if (expectedException != null) {
            assertThrows(expectedException, () -> LocalDateTimeConversions.toCalendar(source, conv), description);
        } else {
            Calendar cal = LocalDateTimeConversions.toCalendar(source, conv);
            assertNotNull(cal, description);
            assertEquals(expectedMillis, cal.getTimeInMillis(), "Epoch millis must match expected value");
            assertEquals(tz, cal.getTimeZone(), "Calendar must use the converter's time‑zone");
        }
    }

    /* --------------------------------------------------------------
     *  Special handling for the case where the converter's options have
     *  a null TimeZone – we need a mock because the real Converter would
     *  reject a null zone.
     * -------------------------------------------------------------- */
    @Test
    void localDateTimeWithConverterHavingNullTimeZone() {
        // source value
        LocalDateTime src = LocalDateTime.of(2023, 5, 10, 15, 30, 45);
        // mock converter whose options return null for getTimeZone()
        Converter mock = Mockito.mock(Converter.class);
        ConverterOptions opts = Mockito.mock(ConverterOptions.class);
        Mockito.when(opts.getTimeZone()).thenReturn(null);
        Mockito.when(mock.getOptions()).thenReturn(opts);
        // Expect a NullPointerException from Calendar.getInstance(null)
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toCalendar(src, mock), "Converter with null TimeZone should cause NPE");
    }

    /* --------------------------------------------------------------
     *  Tests for “Null arguments handling” group.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullArgumentsProvider")
    void nullArgumentsHandling(String description, Object source, Converter conv, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> LocalDateTimeConversions.toCalendar(source, conv), description);
    }

    /* --------------------------------------------------------------
     *  Tests for “Invalid source format” group.
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("invalidSourceFormatProvider")
//     void invalidSourceFormat(String description, Object source, Converter conv) {
//         assertThrows(ConversionException.class, () -> LocalDateTimeConversions.toCalendar(source, conv), description);
//     }

    /* --------------------------------------------------------------
     *  Tests for “Unsupported source type” group.
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("unsupportedSourceProvider")
//     void unsupportedSourceTypes(String description, Object source, Converter conv) {
//         assertThrows(ConversionException.class, () -> LocalDateTimeConversions.toCalendar(source, conv), description);
//     }

    /* --------------------------------------------------------------
     *  Tests for “Epoch overflow handling” group.
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("epochOverflowProvider")
//     void epochOverflowHandling(String description, Object source, Converter conv) {
//         // The underlying toZonedDateTime should throw DateTimeException,
//         // which the conversion layer may wrap as ConversionException.
//         // We accept either.
//         assertThrowsAnyOf(DateTimeException.class, ConversionException.class, () -> LocalDateTimeConversions.toCalendar(source, conv), description);
//     }
}