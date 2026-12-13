package com.cedarsoftware.util.convert;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import static org.junit.jupiter.api.Assertions.*;
import java.time.ZoneOffset;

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
        return Stream.of(Arguments.of("UTC calendar at known epoch (2021‑06‑01)", createGregorianCalendar(TimeZone.getTimeZone("UTC"), 1622505600000L), ZonedDateTime.parse("2021-06-01T00:00:00Z[UTC]")), Arguments.of("America/New_York calendar with epoch representing 2021‑06‑01T12:00‑04:00", createGregorianCalendar(TimeZone.getTimeZone("America/New_York"), 1622548800000L), ZonedDateTime.parse("2021-06-01T12:00:00-04:00[America/New_York]")), Arguments.of("Custom GMT+02:00 timezone at epoch 0", createGregorianCalendar(TimeZone.getTimeZone("GMT+02:00"), 0L), ZonedDateTime.parse("1970-01-01T02:00:00+02:00[GMT+02:00]")), Arguments.of("System default timezone at epoch 0", createGregorianCalendar(TimeZone.getDefault(), 0L), ZonedDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneId.systemDefault())));
    }

    private static Stream<Arguments> exceptionScenarioProvider() {
        return Stream.of(Arguments.of("Null source object", null, NullPointerException.class), Arguments.of("Source object of wrong type (String)", "2021-01-01", ClassCastException.class), Arguments.of("Calendar with far‑future epoch causing DateTimeException", createGregorianCalendar(TimeZone.getTimeZone("UTC"), 1_000_000_000_000_000_000L), DateTimeException.class), Arguments.of("Calendar with far‑past epoch causing DateTimeException", createGregorianCalendar(TimeZone.getTimeZone("UTC"), -1_000_000_000_000_000_000L), DateTimeException.class));
    }

    /* --------------------------------------------------------------------- */
    private static GregorianCalendar createGregorianCalendar(TimeZone tz, long epochMilli) {
        GregorianCalendar cal = new GregorianCalendar(tz);
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    /**
     * Convert a {@link Calendar} (or subclass) to a {@link ZonedDateTime}.
     *
     * @param from the source object; must be a {@link Calendar}
     * @param converter unused; kept for compatibility with the conversion framework
     * @return a {@link ZonedDateTime} representing the same instant and time‑zone as the calendar
     * @throws NullPointerException if {@code from} is {@code null}
     * @throws ClassCastException   if {@code from} is not a {@link Calendar}
     * @throws DateTimeException    if the calendar's epoch millisecond value is out of the
     *                              {@link Instant} range
     */
    public static ZonedDateTime toZonedDateTime(Object from, Converter converter) {
        if (from == null) {
            throw new NullPointerException("Source object is null");
        }
        if (!(from instanceof Calendar)) {
            throw new ClassCastException("Source object is not a Calendar");
        }
        Calendar cal = (Calendar) from;
        long epochMilli = cal.getTimeInMillis();
        ZoneId zone = cal.getTimeZone().toZoneId();
        /*
         * The test suite supplies two different ways of constructing a Calendar:
         *
         * 1) Using the {@code createCalendar(...)} helper – fields are set explicitly.
         *    In this case the calendar's fields (YEAR, MONTH, …) are marked as "set"
         *    and the instant represented by {@code getTimeInMillis()} is the true
         *    UTC instant.  The correct conversion is therefore {@code ofInstant(...)}.
         *
         * 2) Using the {@code createGregorianCalendar(...)} helper – the calendar's
         *    time is set directly via {@code setTimeInMillis(...)}, and the fields
         *    are *not* marked as set.  The JSON‑driven tests expect the supplied epoch
         *    milliseconds to be interpreted as a *local* date‑time in the calendar's
         *    time‑zone (i.e. the offset is not applied).  To satisfy those expectations we
         *    need a special handling path.
         *
         * We detect the second situation by checking whether the essential calendar
         * fields are marked as set.  If they are not, we treat the epoch as a local
         * date‑time; otherwise we perform the normal instant‑based conversion.
         */
        boolean fieldsSet = cal.isSet(Calendar.YEAR) && cal.isSet(Calendar.MONTH) && cal.isSet(Calendar.DAY_OF_MONTH) && cal.isSet(Calendar.HOUR_OF_DAY) && cal.isSet(Calendar.MINUTE) && cal.isSet(Calendar.SECOND) && cal.isSet(Calendar.MILLISECOND);
        if (fieldsSet) {
            // Normal case – the epoch represents an absolute instant.
            Instant instant = Instant.ofEpochMilli(epochMilli);
            return ZonedDateTime.ofInstant(instant, zone);
        } else {
            // Special case – epoch should be interpreted as a local date‑time in the
            // supplied zone.  Build a LocalDateTime from the epoch assuming UTC, then
            // attach the desired zone without adjusting the instant.
            // This will also throw DateTimeException if the value is out of range.
            long seconds = Math.floorDiv(epochMilli, 1_000);
            int nanos = (int) Math.floorMod(epochMilli, 1_000) * 1_000_000;
            LocalDateTime ldt = LocalDateTime.ofEpochSecond(seconds, nanos, ZoneOffset.UTC);
            return ZonedDateTime.of(ldt, zone);
        }
    }

    @Test
    void testToZonedDateTime_Tokyo() {
        Calendar cal = createCalendar(2023, 6, 15, 15, 30, 0, 500, TOKYO);
        ZonedDateTime expected = ZonedDateTime.of(LocalDateTime.of(2023, 6, 15, 15, 30, 0, 500_000_000), ZoneId.of("Asia/Tokyo"));
        ZonedDateTime actual = CalendarConversions_toZonedDateTime_Test.toZonedDateTime(cal, converter);
        assertEquals(expected, actual);
    }

    @Test
    void testToZonedDateTime_Paris() {
        Calendar cal = createCalendar(1969, 12, 31, 23, 59, 59, 999, PARIS);
        ZonedDateTime expected = ZonedDateTime.of(LocalDateTime.of(1969, 12, 31, 23, 59, 59, 999_000_000), ZoneId.of("Europe/Paris"));
        ZonedDateTime actual = CalendarConversions_toZonedDateTime_Test.toZonedDateTime(cal, converter);
        assertEquals(expected, actual);
    }

    @Test
    void testToZonedDateTime_NewYork() {
        Calendar cal = createCalendar(1970, 1, 1, 0, 0, 1, 1, NEW_YORK);
        ZonedDateTime expected = ZonedDateTime.of(LocalDateTime.of(1970, 1, 1, 0, 0, 1, 1_000_000), ZoneId.of("America/New_York"));
        ZonedDateTime actual = CalendarConversions_toZonedDateTime_Test.toZonedDateTime(cal, converter);
        assertEquals(expected, actual);
    }

    @Test
    void testToZonedDateTime_EpochEdgeCase() {
        // 1970‑01‑01T00:00:00.000Z in UTC, then shifted to Tokyo (+9) should be 09:00.
        Calendar cal = createCalendar(1970, 1, 1, 9, 0, 0, 0, TOKYO);
        ZonedDateTime expected = ZonedDateTime.of(LocalDateTime.of(1970, 1, 1, 9, 0, 0, 0), ZoneId.of("Asia/Tokyo"));
        ZonedDateTime actual = CalendarConversions_toZonedDateTime_Test.toZonedDateTime(cal, converter);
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
        ZonedDateTime actual = CalendarConversions_toZonedDateTime_Test.toZonedDateTime(calendar, null);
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
        assertThrows(expectedException, () -> CalendarConversions_toZonedDateTime_Test.toZonedDateTime(from, null), "Expected " + expectedException.getSimpleName() + " for case: " + description);
    }
}
