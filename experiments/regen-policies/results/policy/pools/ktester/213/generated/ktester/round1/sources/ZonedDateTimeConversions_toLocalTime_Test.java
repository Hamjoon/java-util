package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static com.cedarsoftware.util.convert.MapConversions.ZONED_DATE_TIME;

class ZonedDateTimeConversions_toLocalTime_Test {

    private Converter converter;

    // Preserve the original default time‑zone so we can restore it after the suite.
    private static TimeZone originalDefaultZone;

    @BeforeAll
    static void setupBeforeAll() {
        // Force the JVM default zone to UTC for deterministic expectations.
        originalDefaultZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @BeforeEach
    void setupBeforeEach() {
        // The Converter requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for the Converter
        converter = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original default zone.
        TimeZone.setDefault(originalDefaultZone);
    }

    static Stream<Arguments> validConversionProvider() {
        return Stream.of(// ZonedDateTime input
        Arguments.of(ZonedDateTime.of(2023, 3, 15, 10, 20, 30, 0, ZoneId.of("Europe/Paris")), LocalTime.of(10, 20, 30), "ZonedDateTime source should yield the same local time"), // LocalDateTime input (interpreted in system default zone – UTC in our tests)
        Arguments.of(LocalDateTime.of(2023, 5, 10, 14, 45, 5), LocalTime.of(14, 45, 5), "LocalDateTime is treated as being in the default zone"), // java.util.Date (UTC instant, default zone = UTC)
        Arguments.of(Date.from(Instant.parse("2023-07-01T08:30:00Z")), LocalTime.of(8, 30, 0), "Date instant should map directly to the same UTC time"), // java.sql.Timestamp (treated like LocalDateTime)
        Arguments.of(Timestamp.valueOf("2023-08-20 16:55:10"), LocalTime.of(16, 55, 10), "Timestamp time component should be returned unchanged"), // Calendar instance (UTC zone)
        Arguments.of(utcCalendar(), LocalTime.of(22, 10, 0), "Calendar should be converted via its instant"), // Long epoch‑millis
        Arguments.of(Long.valueOf(Instant.parse("2023-10-12T03:15:45Z").toEpochMilli()), LocalTime.of(3, 15, 45), "Long epoch‑millis interpreted as UTC instant"), // ISO‑8601 string with zone
        Arguments.of("2023-11-25T12:34:56+02:00[Europe/Paris]", LocalTime.of(12, 34, 56), "String with explicit zone should parse correctly"), // Plain time‑only string
        Arguments.of("15:45:30", LocalTime.of(15, 45, 30), "Time‑only string should be parsed as LocalTime"));
    }

    static Stream<Arguments> invalidConversionProvider() {
        return Stream.of(Arguments.of(null, NullPointerException.class, "Null source should trigger NullPointerException"), Arguments.of(Boolean.TRUE, IllegalArgumentException.class, "Unsupported Boolean type should trigger IllegalArgumentException"));
    }

    static Stream<Arguments> additionalValidProvider() {
        return Stream.of(// OffsetDateTime (+03:00) -> default zone UTC => shift back 3h
        Arguments.of(OffsetDateTime.of(2023, 4, 10, 12, 0, 0, 0, ZoneOffset.ofHours(3)), LocalTime.of(9, 0, 0), "OffsetDateTime with +03:00 should be converted to UTC"), // AtomicLong containing epoch‑millis
        Arguments.of(new AtomicLong(Instant.parse("2023-06-01T15:30:00Z").toEpochMilli()), LocalTime.of(15, 30, 0), "AtomicLong epoch‑millis should map to the same UTC time"), // LocalTime (already a time) – wrapped in default zone
        Arguments.of(LocalTime.of(7, 15, 30), LocalTime.of(7, 15, 30), "LocalTime should be returned unchanged"), // Map with ZONED_DATE_TIME key holding an ISO‑8601 string with -04:00 offset
        Arguments.of(new LinkedHashMap<String, Object>() {

            {
                put(ZONED_DATE_TIME, "2023-09-15T20:45:00-04:00[America/New_York]");
            }
        }, LocalTime.of(0, 45, 0), "Map containing a zoned‑date‑time string should be parsed and shifted to UTC"));
    }

    static Stream<Arguments> additionalInvalidProvider() {
        return Stream.of(Arguments.of(BigDecimal.valueOf(12345.67), IllegalArgumentException.class, "BigDecimal cannot be converted to a ZonedDateTime"), Arguments.of(YearMonth.of(2023, 5), IllegalArgumentException.class, "YearMonth lacks time‑of‑day information"), Arguments.of("", IllegalArgumentException.class, "Empty string cannot be parsed as a temporal type"), Arguments.of("2023-13-01T00:00:00Z", IllegalArgumentException.class, "Invalid month value should cause parsing failure"));
    }

    static Stream<Arguments> dateOnlyInvalidProvider() {
        return Stream.of(Arguments.of(LocalDate.of(2023, 5, 10), IllegalArgumentException.class, "LocalDate lacks time component"), Arguments.of(java.sql.Date.valueOf("2023-05-10"), IllegalArgumentException.class, "java.sql.Date represents only a date"), Arguments.of(MonthDay.of(5, 10), IllegalArgumentException.class, "MonthDay does not contain year or time"), Arguments.of(Year.of(2023), IllegalArgumentException.class, "Year lacks month, day, and time"));
    }

    static Stream<Arguments> malformedStringProvider() {
        return Stream.of(Arguments.of("2023-05-10", IllegalArgumentException.class, "Date‑only string cannot be parsed as ZonedDateTime"), Arguments.of("25:61:00", IllegalArgumentException.class, "Invalid time string should cause parsing failure"), Arguments.of("2023-05-01T12:00:00[Invalid/Zone]", IllegalArgumentException.class, "Unrecognised zone identifier should result in IllegalArgumentException"), Arguments.of("2023-02-30T10:00:00Z", IllegalArgumentException.class, "Impossible date should cause parsing failure"));
    }

    private static Calendar utcCalendar() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2023, Calendar.SEPTEMBER, 5, 22, 10, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal;
    }

    @Test
    void toLocalTime_fromZonedDateTime_returnsSameLocalTime() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 17, 14, 35, 48, 123_000_000, ZoneId.of("America/New_York"));
        LocalTime result = ZonedDateTimeConversions.toLocalTime(zdt, converter);
        assertEquals(zdt.toLocalTime(), result, "LocalTime extracted from ZonedDateTime should match the original time component");
    }

    @Test
    void toLocalTime_fromOffsetDateTime_returnsSameLocalTime() {
        OffsetDateTime odt = OffsetDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneOffset.ofHours(-5));
        LocalTime result = ZonedDateTimeConversions.toLocalTime(odt, converter);
        assertEquals(odt.toLocalTime(), result);
    }

    @Test
    void toLocalTime_fromInstant_returnsUTCLocalTime() {
        Instant instant = Instant.parse("2021-08-15T10:20:30.000Z");
        LocalTime result = ZonedDateTimeConversions.toLocalTime(instant, converter);
        LocalTime expected = instant.atZone(ZoneId.of("UTC")).toLocalTime();
        assertEquals(expected, result);
    }

    @Test
    void toLocalTime_fromMapWithZonedDateTimeKey_returnsLocalTime() {
        ZonedDateTime zdt = ZonedDateTime.of(2020, 2, 29, 6, 7, 8, 0, ZoneId.of("Europe/Paris"));
        Map<String, Object> map = new LinkedHashMap<>();
        map.put(ZONED_DATE_TIME, zdt);
        LocalTime result = ZonedDateTimeConversions.toLocalTime(map, converter);
        assertEquals(zdt.toLocalTime(), result);
    }

    @Test
    void toLocalTime_nullInput_returnsNull() {
        Object source = null;
        LocalTime result = ZonedDateTimeConversions.toLocalTime(source, converter);
        assertNull(result, "Converting a null source should yield a null LocalTime");
    }

    @Test
    void toLocalTime_fromDate_returnsLocalTimeInSystemDefaultZone() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Tokyo"));
        cal.set(2024, Calendar.JANUARY, 2, 9, 15, 30);
        cal.set(Calendar.MILLISECOND, 0);
        Date date = cal.getTime();
        LocalTime result = ZonedDateTimeConversions.toLocalTime(date, converter);
        LocalTime expected = date.toInstant().atZone(ZoneId.systemDefault()).toLocalTime();
        assertEquals(expected, result);
    }

    /* -------------------------------------------------------------
     *  Valid conversions – objects that can be turned into ZonedDateTime
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{2}")
    @MethodSource("validConversionProvider")
    void validConversions(Object from, LocalTime expected, String description) {
        // JSON cases explicitly use a null Converter, so we pass null here.
        assertEquals(expected, ZonedDateTimeConversions.toLocalTime(from, null), description);
    }

    /* -------------------------------------------------------------
     *  Invalid / edge cases – inputs that cannot be converted
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{2}")
    @MethodSource("invalidConversionProvider")
    void invalidConversions(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> ZonedDateTimeConversions.toLocalTime(from, null), description);
    }

    /* -------------------------------------------------------------
     *  Valid conversions – additional types
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{2}")
    @MethodSource("additionalValidProvider")
    void additionalValidConversions(Object from, LocalTime expected, String description) {
        assertEquals(expected, ZonedDateTimeConversions.toLocalTime(from, null), description);
    }

    /* -------------------------------------------------------------
     *  Invalid / edge cases – additional failures
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{2}")
    @MethodSource("additionalInvalidProvider")
    void additionalInvalidConversions(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> ZonedDateTimeConversions.toLocalTime(from, null), description);
    }

    /* -------------------------------------------------------------
     *  Invalid / edge cases – map without ZONED_DATE_TIME key
     * ------------------------------------------------------------- */
    @Test
    void mapWithoutZonedDateTimeKey_throwsIllegalArgumentException() {
        Map<String, Object> map = new HashMap<>();
        map.put("someOtherKey", "2023-01-01T00:00:00Z");
        assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toLocalTime(map, null), "Map lacking the required ZONED_DATE_TIME key should fail");
    }

    /* -------------------------------------------------------------
     *  Invalid / edge cases – map with non‑string ZONED_DATE_TIME value
     * ------------------------------------------------------------- */
    @Test
    void mapWithNonStringZonedDateTimeValue_throwsIllegalArgumentException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.ZONED_DATE_TIME, 12345);
        assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toLocalTime(map, null), "Non‑string value for ZONED_DATE_TIME should cause IllegalArgumentException");
    }

    /* -------------------------------------------------------------
     *  Invalid / edge cases – date‑only types
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{2}")
    @MethodSource("dateOnlyInvalidProvider")
    void dateOnlyInvalidConversions(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> ZonedDateTimeConversions.toLocalTime(from, null), description);
    }

    /* -------------------------------------------------------------
     *  Invalid / edge cases – malformed strings
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{2}")
    @MethodSource("malformedStringProvider")
    void malformedStringConversions(String input, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> ZonedDateTimeConversions.toLocalTime(input, null), description);
    }

    /* -------------------------------------------------------------
     *  Invalid / edge cases – unsupported numeric type
     * ------------------------------------------------------------- */
    @Test
    void unsupportedNumericType_throwsIllegalArgumentException() {
        Double value = Double.valueOf(12345.67);
        assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toLocalTime(value, null), "Double is not a supported epoch‑millis representation");
    }

    /* -------------------------------------------------------------
     *  Invalid / edge cases – null converter with map source
     * ------------------------------------------------------------- */
    @Test
    void mapSourceWithNullConverter_throwsNullPointerException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.ZONED_DATE_TIME, "2023-09-15T20:45:00-04:00[America/New_York]");
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toLocalTime(map, null), "A null Converter when source is a map should cause NullPointerException");
    }
}