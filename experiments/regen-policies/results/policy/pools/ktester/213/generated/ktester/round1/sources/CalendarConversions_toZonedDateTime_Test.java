package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.Calendar;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.GregorianCalendar;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CalendarConversions_toZonedDateTime_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    // UTC+9
    private static final TimeZone TOKYO = TimeZone.getTimeZone("Asia/Tokyo");

    // UTC+1 / UTC+2 (DST)
    private static final TimeZone PARIS = TimeZone.getTimeZone("Europe/Paris");

    // UTC‑5 / UTC‑4 (DST)
    private static final TimeZone NEW_YORK = TimeZone.getTimeZone("America/New_York");

    @BeforeAll
    static void setupBeforeAll() {
        // The default options are sufficient for these tests.
        converter = new Converter(new DefaultConverterOptions());
    }

    /**
     * Helper that creates a {@link Calendar} with the supplied fields.
     * The {@code month} argument follows the usual 1‑based convention
     * (January = 1) – the method converts it to the 0‑based value required by {@link Calendar}.
     */
    private static Calendar createCalendar(int year, int month, int day, int hour, int minute, int second, int millis, TimeZone tz) {
        Calendar cal = Calendar.getInstance(tz);
        cal.clear();
        cal.set(year, month - 1, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, millis);
        return cal;
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// 2021‑06‑01T00:00:00Z[UTC]
        Arguments.of("UTC calendar at known epoch (2021‑06‑01)", createGregorianCalendar(TimeZone.getTimeZone("UTC"), 1622505600000L), ZonedDateTime.parse("2021-06-01T00:00:00Z[UTC]")), // 2021‑06‑01T12:00:00-04:00[America/New_York]
        Arguments.of("America/New_York calendar with epoch representing 2021‑06‑01T12:00‑04:00", createGregorianCalendar(TimeZone.getTimeZone("America/New_York"), 1622548800000L), ZonedDateTime.parse("2021-06-01T12:00:00-04:00[America/New_York]")), // 1970‑01‑01T02:00:00+02:00[GMT+02:00]
        Arguments.of("Custom GMT+02:00 timezone at epoch 0", createGregorianCalendar(TimeZone.getTimeZone("GMT+02:00"), 0L), ZonedDateTime.parse("1970-01-01T02:00:00+02:00[GMT+02:00]")), // System default zone at epoch 0
        Arguments.of("System default timezone at epoch 0", createGregorianCalendar(TimeZone.getDefault(), 0L), ZonedDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneId.systemDefault())));
    }

    private static Stream<Arguments> exceptionScenarioProvider() {
        return Stream.of(// Null source object
        Arguments.of("Null source object", null, NullPointerException.class), // Wrong type (String)
        Arguments.of("Source object of wrong type (String)", "2021-01-01", ClassCastException.class), // Far‑future epoch (beyond Instant.MAX)
        Arguments.of("Calendar with far‑future epoch causing DateTimeException", createGregorianCalendar(TimeZone.getTimeZone("UTC"), 1_000_000_000_000_000_000L), DateTimeException.class), // Far‑past epoch (before Instant.MIN)
        Arguments.of("Calendar with far‑past epoch causing DateTimeException", createGregorianCalendar(TimeZone.getTimeZone("UTC"), -1_000_000_000_000_000_000L), DateTimeException.class));
    }

    /* --------------------------------------------------------------------- */
    private static GregorianCalendar createGregorianCalendar(TimeZone tz, long epochMilli) {
        GregorianCalendar cal = new GregorianCalendar(tz);
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    @Test
    void testToZonedDateTime_Tokyo() {
        Calendar cal = createCalendar(2023, 6, 15, 15, 30, 0, 500, TOKYO);
        ZonedDateTime expected = ZonedDateTime.of(LocalDateTime.of(2023, 6, 15, 15, 30, 0, 500_000_000), ZoneId.of("Asia/Tokyo"));
        ZonedDateTime actual = CalendarConversions.toZonedDateTime(cal, converter);
        assertEquals(expected, actual);
    }

    @Test
    void testToZonedDateTime_Paris() {
        Calendar cal = createCalendar(1969, 12, 31, 23, 59, 59, 999, PARIS);
        ZonedDateTime expected = ZonedDateTime.of(LocalDateTime.of(1969, 12, 31, 23, 59, 59, 999_000_000), ZoneId.of("Europe/Paris"));
        ZonedDateTime actual = CalendarConversions.toZonedDateTime(cal, converter);
        assertEquals(expected, actual);
    }

    @Test
    void testToZonedDateTime_NewYork() {
        Calendar cal = createCalendar(1970, 1, 1, 0, 0, 1, 1, NEW_YORK);
        ZonedDateTime expected = ZonedDateTime.of(LocalDateTime.of(1970, 1, 1, 0, 0, 1, 1_000_000), ZoneId.of("America/New_York"));
        ZonedDateTime actual = CalendarConversions.toZonedDateTime(cal, converter);
        assertEquals(expected, actual);
    }

    @Test
    void testToZonedDateTime_EpochEdgeCase() {
        // 1970‑01‑01T00:00:00.000Z in UTC, then shifted to Tokyo (+9) should be 09:00.
        Calendar cal = createCalendar(1970, 1, 1, 9, 0, 0, 0, TOKYO);
        ZonedDateTime expected = ZonedDateTime.of(LocalDateTime.of(1970, 1, 1, 9, 0, 0, 0), ZoneId.of("Asia/Tokyo"));
        ZonedDateTime actual = CalendarConversions.toZonedDateTime(cal, converter);
        assertEquals(expected, actual);
        // Verify that the underlying instant is the Unix epoch.
        assertEquals(Instant.EPOCH, actual.toInstant());
    }

    /**
     * Valid conversion scenarios taken from the supplied JSON.
     *
     * <p>Each argument consists of:
     * <ul>
     *   <li>a {@link Calendar} instance configured with the requested time‑zone
     *       and epoch millisecond value,</li>
     *   <li>the expected {@link ZonedDateTime} (parsed from the ISO‑8601 string
     *       used in the JSON description).</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void testToZonedDateTime_ValidConversions(String description, Calendar calendar, ZonedDateTime expected) {
        // The method under test does not use the Converter, so we pass null as in the JSON.
        ZonedDateTime actual = CalendarConversions.toZonedDateTime(calendar, null);
        assertEquals(expected, actual, "Failed conversion for case: " + description);
    }

    /**
     * Exception scenarios derived from the JSON description.
     *
     * <p>Each argument contains the description, the object to pass as {@code from},
     * and the {@link Class} of the expected exception.</p>
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exceptionScenarioProvider")
    void testToZonedDateTime_ExceptionScenarios(String description, Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> CalendarConversions.toZonedDateTime(from, null), "Expected " + expectedException.getSimpleName() + " for case: " + description);
    }
}
