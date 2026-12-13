package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class MapConversions_toCalendar_Test {

    /**
     * The Converter instance used for all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class now requires a ConverterOptions instance.
        // Providing a default options object satisfies the constructor requirement.
//         converter = new Converter(new ConverterOptions());
    }

    private static Stream<Arguments> mapAliasProvider() {
        // 2021‑01‑01T00:00:00Z
        long epoch = 1609459200000L;
        return Stream.of(Arguments.of("calendar", new GregorianCalendar(2021, Calendar.JANUARY, 1), new GregorianCalendar(2021, Calendar.JANUARY, 1).getTimeInMillis()), Arguments.of("value", epoch, epoch), Arguments.of("v", epoch, epoch), Arguments.of("_v", epoch, epoch), Arguments.of("epochMillis", epoch, epoch));
    }

    /**
     * Verify that a map containing a {@code Calendar} under the key {@code "calendar"}
     * is returned unchanged by {@code MapConversions.toCalendar}.
     */
    @Test
    void toCalendar_returnsCalendarFromMapKey() {
        // GIVEN
        Calendar expected = Calendar.getInstance();
        Map<String, Object> map = new HashMap<>();
        // key defined in MapConversions.CALENDAR_KEYS
        map.put("calendar", expected);
        // WHEN
        Calendar actual = MapConversions.toCalendar(map, converter);
        // THEN
        assertSame(expected, actual, "The Calendar instance retrieved from the map should be returned as‑is.");
    }

    /**
     * Verify that a map containing an {@code epochMillis} value is converted into a Calendar
     * whose time matches the supplied epoch milliseconds.
     */
    @Test
    void toCalendar_convertsEpochMillisToCalendar() {
        // GIVEN
        long epochMillis = System.currentTimeMillis();
        Map<String, Object> map = new HashMap<>();
        // another key from CALENDAR_KEYS
        map.put("epochMillis", epochMillis);
        // WHEN
        Calendar calendar = MapConversions.toCalendar(map, converter);
        // THEN
        assertNotNull(calendar, "A Calendar should be created from the epochMillis value.");
        assertEquals(epochMillis, calendar.getTimeInMillis(), "The Calendar's time must match the supplied epochMillis value.");
    }

    @Test
    void toCalendar_returnsSameInstance_whenInputIsCalendar() {
        // GIVEN
        Calendar expected = new GregorianCalendar(2023, Calendar.MARCH, 15, 10, 30, 45);
        // WHEN
        Calendar actual = MapConversions.toCalendar(expected, converter);
        // THEN
        assertSame(expected, actual, "When a Calendar is supplied it must be returned unchanged.");
    }

    @Test
    void toCalendar_convertsDateToCalendar() {
        // GIVEN
        // 2023‑01‑01T00:00:00Z
        Date date = new Date(1672502400000L);
        // WHEN
        Calendar cal = MapConversions.toCalendar(date, converter);
        // THEN
        assertNotNull(cal);
        assertEquals(date.getTime(), cal.getTimeInMillis(), "Calendar should represent the same instant as the supplied Date.");
    }

    @Test
    void toCalendar_convertsLongEpochMillisToCalendar() {
        // GIVEN
        // 2023‑01‑01T00:00:00Z
        long epoch = 1672502400000L;
        // WHEN
        Calendar cal = MapConversions.toCalendar(epoch, converter);
        // THEN
        assertNotNull(cal);
        assertEquals(epoch, cal.getTimeInMillis(), "Calendar time must match the supplied epoch milliseconds.");
    }

    @Test
    void toCalendar_convertsInstantToCalendar() {
        // GIVEN
        Instant instant = Instant.ofEpochMilli(1672502400000L);
        // WHEN
        Calendar cal = MapConversions.toCalendar(instant, converter);
        // THEN
        assertNotNull(cal);
        assertEquals(instant.toEpochMilli(), cal.getTimeInMillis(), "Calendar should have the same epoch millis as the Instant.");
    }

    @Test
    void toCalendar_convertsLocalDateTimeToCalendar() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2022, 12, 31, 23, 59, 59);
        long expectedMillis = ldt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        // WHEN
        Calendar cal = MapConversions.toCalendar(ldt, converter);
        // THEN
        assertNotNull(cal);
        assertEquals(expectedMillis, cal.getTimeInMillis(), "Calendar must represent the same instant as the LocalDateTime in the system default zone.");
    }

    @Test
    void toCalendar_convertsZonedDateTimeToCalendar() {
        // GIVEN
        ZoneId zone = ZoneId.of("America/New_York");
        ZonedDateTime zdt = ZonedDateTime.of(2021, 5, 10, 12, 30, 0, 0, zone);
        long expectedMillis = zdt.toInstant().toEpochMilli();
        // WHEN
        Calendar cal = MapConversions.toCalendar(zdt, converter);
        // THEN
        assertNotNull(cal);
        assertEquals(expectedMillis, cal.getTimeInMillis(), "Calendar must represent the same instant as the ZonedDateTime.");
        assertEquals(TimeZone.getTimeZone(zone), cal.getTimeZone(), "Calendar's time zone should match the ZonedDateTime's zone.");
    }

    @Test
    void toCalendar_convertsTimestampToCalendar() {
        // GIVEN
        Timestamp ts = Timestamp.valueOf("2020-02-29 15:45:30.123");
        long expected = ts.getTime();
        // WHEN
        Calendar cal = MapConversions.toCalendar(ts, converter);
        // THEN
        assertNotNull(cal);
        assertEquals(expected, cal.getTimeInMillis(), "Calendar must have the same epoch millis as the Timestamp.");
    }

    @Test
    void toCalendar_convertsSqlDateToCalendar() {
        // GIVEN
        java.sql.Date sqlDate = java.sql.Date.valueOf("2023-07-04");
        // java.sql.Date stores midnight UTC; conversion should keep that instant.
        long expected = sqlDate.getTime();
        // WHEN
        Calendar cal = MapConversions.toCalendar(sqlDate, converter);
        // THEN
        assertNotNull(cal);
        assertEquals(expected, cal.getTimeInMillis(), "Calendar should represent the start‑of‑day of the java.sql.Date.");
    }

    @Test
    void toCalendar_mapWithCalendarKeyReturnsThatCalendar() {
        // GIVEN
        Calendar expected = Calendar.getInstance();
        Map<String, Object> map = new HashMap<>();
        map.put("calendar", expected);
        map.put("value", 123L);
        map.put("_v", "ignored");
        map.put("epochMillis", 1609459200000L);
        // WHEN
        Calendar actual = MapConversions.toCalendar(map, converter);
        // THEN
        assertSame(expected, actual, "The Calendar stored under the 'calendar' key must be returned.");
    }

    @Test
    void toCalendar_mapWithEpochMillisKeyCreatesCalendar() {
        // GIVEN
        // 2021‑01‑01T00:00:00Z
        long epoch = 1609459200000L;
        Map<String, Object> map = new HashMap<>();
        map.put("epochMillis", epoch);
        // WHEN
        Calendar cal = MapConversions.toCalendar(map, converter);
        // THEN
        assertNotNull(cal);
        assertEquals(epoch, cal.getTimeInMillis(), "Calendar should be built from the epochMillis entry.");
    }

    @Test
    void toCalendar_mapWithValueKeyCreatesCalendar() {
        // GIVEN
        // 2021‑06‑01T00:00:00Z
        long epoch = 1622505600000L;
        Map<String, Object> map = new HashMap<>();
        map.put("value", epoch);
        // WHEN
        Calendar cal = MapConversions.toCalendar(map, converter);
        // THEN
        assertNotNull(cal);
        assertEquals(epoch, cal.getTimeInMillis(), "Calendar should be built from the 'value' entry.");
    }

    @Test
    void toCalendar_mapWithVKeyCreatesCalendar() {
        // GIVEN
        long epoch = 1609459200000L;
        Map<String, Object> map = new HashMap<>();
        // short alias for "value"
        map.put("v", epoch);
        // WHEN
        Calendar cal = MapConversions.toCalendar(map, converter);
        // THEN
        assertNotNull(cal);
        assertEquals(epoch, cal.getTimeInMillis(), "Calendar should be built from the short key 'v'.");
    }

    @Test
    void toCalendar_mapWithVConstantKeyCreatesCalendar() {
        // GIVEN
        long epoch = 1622505600000L;
        Map<String, Object> map = new HashMap<>();
        // constant V
        map.put("_v", epoch);
        // WHEN
        Calendar cal = MapConversions.toCalendar(map, converter);
        // THEN
        assertNotNull(cal);
        assertEquals(epoch, cal.getTimeInMillis(), "Calendar should be built from the constant key '_v'.");
    }

    @Test
    void toCalendar_mapWithEpochMillisStringParsesLong() {
        // GIVEN
        String epochStr = "1672502400000";
        long expected = Long.parseLong(epochStr);
        Map<String, Object> map = new HashMap<>();
        map.put("epochMillis", epochStr);
        // WHEN
        Calendar cal = MapConversions.toCalendar(map, converter);
        // THEN
        assertNotNull(cal);
        assertEquals(expected, cal.getTimeInMillis(), "String epochMillis must be parsed to long.");
    }

    @Test
    void toCalendar_mapWithCalendarAndEpochMillisPrioritisesCalendar() {
        // GIVEN
        Calendar calFromMap = new GregorianCalendar(1999, Calendar.DECEMBER, 31);
        Map<String, Object> map = new HashMap<>();
        map.put("calendar", calFromMap);
        map.put("epochMillis", 0L);
        // WHEN
        Calendar result = MapConversions.toCalendar(map, converter);
        // THEN
        assertSame(calFromMap, result, "When both 'calendar' and 'epochMillis' are present, the Calendar entry wins.");
    }

    @Test
    void toCalendar_mapWithValueHoldingCalendarPrioritisesIt() {
        // GIVEN
        Calendar cal = new GregorianCalendar(1999, Calendar.DECEMBER, 31);
        Map<String, Object> map = new HashMap<>();
        map.put("value", cal);
        map.put("epochMillis", 0L);
        // WHEN
        Calendar result = MapConversions.toCalendar(map, converter);
        // THEN
        assertSame(cal, result, "When 'value' holds a Calendar, it must be returned, ignoring epochMillis.");
    }

    @Test
    void toCalendar_nullSourceThrowsException() {
        assertThrows(NullPointerException.class, () -> MapConversions.toCalendar(null, converter), "A null source should cause NullPointerException.");
    }

    @Test
    void toCalendar_nullConverterThrowsException() {
        Calendar cal = Calendar.getInstance();
        assertThrows(NullPointerException.class, () -> MapConversions.toCalendar(cal, null), "A null Converter argument must cause NullPointerException.");
    }

    @Test
    void toCalendar_unsupportedStringSourceThrowsException() {
        assertThrows(RuntimeException.class, () -> MapConversions.toCalendar("some random string", converter), "Unsupported source types should result in a RuntimeException (ConversionException).");
    }

    @Test
    void toCalendar_unsupportedNumericDoubleThrowsException() {
        Double d = 12345.67;
        assertThrows(RuntimeException.class, () -> MapConversions.toCalendar(d, converter), "Double is not a supported epoch‑millis type.");
    }

    @Test
    void toCalendar_unsupportedNumericFloatThrowsException() {
        Float f = 12345.0f;
        assertThrows(RuntimeException.class, () -> MapConversions.toCalendar(f, converter), "Float is not a supported epoch‑millis type.");
    }

    @Test
    void toCalendar_unsupportedArrayThrowsException() {
        int[] arr = { 1, 2, 3 };
        assertThrows(RuntimeException.class, () -> MapConversions.toCalendar(arr, converter), "Array types are not convertible to Calendar.");
    }

    @Test
    void toCalendar_mapWithNoRecognizableKeysThrowsException() {
        Map<String, Object> map = new HashMap<>();
        map.put("foo", "bar");
        map.put("baz", 42);
        assertThrows(RuntimeException.class, () -> MapConversions.toCalendar(map, converter), "Map lacking any calendar‑related keys must cause a ConversionException.");
    }

    @Test
    void toCalendar_mapWithNonCalendarCalendarKeyThrowsException() {
        Map<String, Object> map = new HashMap<>();
        map.put("calendar", "not a calendar");
        assertThrows(RuntimeException.class, () -> MapConversions.toCalendar(map, converter), "Non‑Calendar value under 'calendar' key should trigger an exception.");
    }

    @Test
    void toCalendar_mapWithNullCalendarEntryThrowsException() {
        Map<String, Object> map = new HashMap<>();
        map.put("calendar", null);
        assertThrows(RuntimeException.class, () -> MapConversions.toCalendar(map, converter), "Null value for 'calendar' key must cause an exception.");
    }

    @Test
    void toCalendar_mapWithUnparsableEpochMillisStringThrowsException() {
        Map<String, Object> map = new HashMap<>();
        map.put("epochMillis", "not-a-number");
        assertThrows(RuntimeException.class, () -> MapConversions.toCalendar(map, converter), "Unparsable epochMillis string should result in NumberFormatException wrapped in ConversionException.");
    }

    @Test
    void toCalendar_mapWithUnsupportedValueTypeThrowsException() {
        Map<String, Object> map = new HashMap<>();
        // Boolean not supported
        map.put("value", true);
        assertThrows(RuntimeException.class, () -> MapConversions.toCalendar(map, converter), "Unsupported type under 'value' key must cause a ConversionException.");
    }

    /**
     * Parameterized test covering several map‑key aliases that should all be
     * interpreted as epoch‑millis sources.
     */
    @ParameterizedTest
    @MethodSource("mapAliasProvider")
    void toCalendar_mapAliasesCreateCalendar(String key, Object value, long expectedEpoch) {
        Map<String, Object> map = new HashMap<>();
        map.put(key, value);
        Calendar cal = MapConversions.toCalendar(map, converter);
        assertNotNull(cal);
        assertEquals(expectedEpoch, cal.getTimeInMillis(), () -> "Key '" + key + "' should produce a Calendar with epoch " + expectedEpoch);
    }
}