package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.DateUtilities;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URI;
import java.net.URL;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;

import static org.junit.Assert.*;

public class MapConversionsTest {

    /* -------------------------------------------------
     * Helper to obtain a basic Converter instance.
     * ------------------------------------------------- */
    private static Converter newConverter() {
        // The library provides a public constructor that takes a ConverterOptions.
        // An empty options object is sufficient for the tests.
        return new Converter(new ConverterOptions());
    }

    /* -------------------------------------------------
     * 1. Basic tests for simple scalar conversions.
     * ------------------------------------------------- */
    @Test
    public void testToByte() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("_v", (byte) 7);
        Byte result = MapConversions.toByte(map, c);
        assertEquals(Byte.valueOf((byte) 7), result);
    }

    @Test
    public void testToShort() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("value", (short) 123);
        Short result = MapConversions.toShort(map, c);
        assertEquals(Short.valueOf((short) 123), result);
    }

    @Test
    public void testToInt() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("_v", "42");
        Integer result = MapConversions.toInt(map, c);
        assertEquals(Integer.valueOf(42), result);
    }

    @Test
    public void testToLong() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("value", 123456789L);
        Long result = MapConversions.toLong(map, c);
        assertEquals(Long.valueOf(123456789L), result);
    }

    @Test
    public void testToFloat() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("_v", "3.14");
        Float result = MapConversions.toFloat(map, c);
        assertEquals(Float.valueOf(3.14f), result);
    }

    @Test
    public void testToDouble() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("value", 2.718);
        Double result = MapConversions.toDouble(map, c);
        assertEquals(Double.valueOf(2.718), result);
    }

    @Test
    public void testToBoolean() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("_v", "true");
        Boolean result = MapConversions.toBoolean(map, c);
        assertTrue(result);
    }

    @Test
    public void testToBigDecimal() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("value", "12345.6789");
        BigDecimal result = MapConversions.toBigDecimal(map, c);
        assertEquals(new BigDecimal("12345.6789"), result);
    }

    @Test
    public void testToBigInteger() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("_v", "9876543210");
        BigInteger result = MapConversions.toBigInteger(map, c);
        assertEquals(new BigInteger("9876543210"), result);
    }

    @Test
    public void testToString() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("value", 12345);
        String result = MapConversions.toString(map, c);
        assertEquals("12345", result);
    }

    @Test
    public void testToStringBuilder() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("_v", "hello");
        StringBuilder sb = MapConversions.toStringBuilder(map, c);
        assertEquals("hello", sb.toString());
    }

    @Test
    public void testToCharacter() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("value", "Z");
        Character ch = MapConversions.toCharacter(map, c);
        assertEquals(Character.valueOf('Z'), ch);
    }

    @Test
    public void testToAtomicInteger() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("_v", 5);
        AtomicInteger ai = MapConversions.toAtomicInteger(map, c);
        assertEquals(5, ai.get());
    }

    @Test
    public void testToAtomicLong() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("value", 123L);
        AtomicLong al = MapConversions.toAtomicLong(map, c);
        assertEquals(123L, al.get());
    }

    @Test
    public void testToAtomicBoolean() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("_v", false);
        AtomicBoolean ab = MapConversions.toAtomicBoolean(map, c);
        assertFalse(ab.get());
    }

    /* -------------------------------------------------
     * 2. UUID conversion (direct UUID string, most/least bits, and error case).
     * ------------------------------------------------- */
    @Test
    public void testToUUID_FromString() {
        Converter c = newConverter();
        UUID uuid = UUID.randomUUID();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("UUID", uuid.toString());
        Object result = MapConversions.toUUID(map, c);
        assertTrue(result instanceof UUID);
        assertEquals(uuid, result);
    }

    @Test
    public void testToUUID_FromMostLeastBits() {
        Converter c = newConverter();
        long most = 0x0123456789ABCDEFL;
        long least = 0xFEDCBA9876543210L;
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("mostSigBits", most);
        map.put("leastSigBits", least);
        UUID result = (UUID) MapConversions.toUUID(map, c);
        assertEquals(new UUID(most, least), result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToUUID_MissingData() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>(); // empty map
        MapConversions.toUUID(map, c);
    }

    /* -------------------------------------------------
     * 3. Date / Timestamp conversion (epochMillis, date+time+zone, and missing keys).
     * ------------------------------------------------- */
    @Test
    public void testToDate_FromEpochMillis() {
        Converter c = newConverter();
        long epoch = System.currentTimeMillis();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("epochMillis", epoch);
        Date d = MapConversions.toDate(map, c);
        assertEquals(epoch, d.getTime());
    }

    @Test
    public void testToTimestamp_FromEpochAndNanos() {
        Converter c = newConverter();
        long epoch = 1609459200000L; // 2021-01-01T00:00:00Z
        int nanos = 123_456_789;
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("epochMillis", epoch);
        map.put("nanos", nanos);
        Timestamp ts = MapConversions.toTimestamp(map, c);
        assertEquals(epoch, ts.getTime());
        assertEquals(nanos, ts.getNanos());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToTimestamp_MissingAll() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        // No epochMillis nor any date/time keys
        MapConversions.toTimestamp(map, c);
    }

    /* -------------------------------------------------
     * 4. Calendar conversion (epochMillis, date+time+zone, time only, and error case).
     * ------------------------------------------------- */
    @Test
    public void testToCalendar_FromEpochMillis() {
        Converter c = newConverter();
        long epoch = 1622505600000L; // 2021-06-01T00:00:00Z
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("epochMillis", epoch);
        Calendar cal = MapConversions.toCalendar(map, c);
        assertEquals(epoch, cal.getTimeInMillis());
    }

    @Test
    public void testToCalendar_FromDateTimeAndZone() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("date", "2022-03-15");
        map.put("time", "13:45:30");
        map.put("zone", "America/New_York");
        Calendar cal = MapConversions.toCalendar(map, c);
        ZonedDateTime zdt = ZonedDateTime.of(
                LocalDate.of(2022, 3, 15),
                LocalTime.of(13, 45, 30),
                ZoneId.of("America/New_York"));
        assertEquals(zdt.toInstant().toEpochMilli(), cal.getTimeInMillis());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToCalendar_InvalidCombination() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        // Only time, but no zone and no date – this is allowed (time only) but
        // we deliberately pass an unparsable time string to trigger failure inside
        // DateUtilities.parseDate.
        map.put("time", "not-a-time");
        MapConversions.toCalendar(map, c);
    }

    /* -------------------------------------------------
     * 5. Locale conversion – valid locale, missing language, and invalid language.
     * ------------------------------------------------- */
    @Test
    public void testToLocale_Full() {
        Converter c = newConverter();
        Map<String, String> map = new CompactLinkedMap<>();
        map.put("language", "en");
        map.put("country", "US");
        map.put("variant", "POSIX");
        Locale loc = MapConversions.toLocale(map, c);
        assertEquals(Locale.forLanguageTag("en-US-POSIX"), loc);
    }

    @Test
    public void testToLocale_MissingLanguageFallsBackToMapValue() {
        Converter c = newConverter();
        Map<String, String> map = new CompactLinkedMap<>();
        map.put("_v", Locale.CANADA_FRENCH);
        Locale result = MapConversions.toLocale(map, c);
        assertEquals(Locale.CANADA_FRENCH, result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocale_InvalidLanguage() {
        Converter c = newConverter();
        Map<String, String> map = new CompactLinkedMap<>();
        map.put("language", "invalid-lang");
        MapConversions.toLocale(map, c);
    }

    /* -------------------------------------------------
     * 6. LocalDate conversion – via components and via string.
     * ------------------------------------------------- */
    @Test
    public void testToLocalDate_FromComponents() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("year", 2020);
        map.put("month", 2);
        map.put("day", 29);
        LocalDate ld = MapConversions.toLocalDate(map, c);
        assertEquals(LocalDate.of(2020, 2, 29), ld);
    }

    @Test
    public void testToLocalDate_FromString() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("value", "2021-12-31");
        LocalDate ld = MapConversions.toLocalDate(map, c);
        assertEquals(LocalDate.of(2021, 12, 31), ld);
    }

    /* -------------------------------------------------
     * 7. LocalTime conversion – components and string, with optional nanos.
     * ------------------------------------------------- */
    @Test
    public void testToLocalTime_FromComponents() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("hour", 10);
        map.put("minute", 15);
        map.put("second", 30);
        map.put("nanos", 500);
        LocalTime lt = MapConversions.toLocalTime(map, c);
        assertEquals(LocalTime.of(10, 15, 30, 500), lt);
    }

    @Test
    public void testToLocalTime_FromString() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("_v", "23:59:59.123456789");
        LocalTime lt = MapConversions.toLocalTime(map, c);
        assertEquals(LocalTime.of(23, 59, 59, 123456789), lt);
    }

    /* -------------------------------------------------
     * 8. OffsetTime conversion – components with offset, string, and invalid offset.
     * ------------------------------------------------- */
    @Test
    public void testToOffsetTime_FromComponentsAndOffset() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("hour", 9);
        map.put("minute", 30);
        map.put("second", 0);
        map.put("nanos", 0);
        map.put("offsetHour", -5);
        map.put("offsetMinute", 0);
        OffsetTime ot = MapConversions.toOffsetTime(map, c);
        assertEquals(OffsetTime.of(9, 30, 0, 0, ZoneOffset.ofHours(-5)), ot);
    }

    @Test
    public void testToOffsetTime_FromString() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("time", "12:00+02:00");
        OffsetTime ot = MapConversions.toOffsetTime(map, c);
        assertEquals(OffsetTime.of(12, 0, 0, 0, ZoneOffset.ofHours(2)), ot);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToOffsetTime_InvalidOffset() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("hour", 1);
        map.put("minute", 0);
        map.put("offsetHour", 25); // invalid hour offset
        map.put("offsetMinute", 0);
        MapConversions.toOffsetTime(map, c);
    }

    /* -------------------------------------------------
     * 9. OffsetDateTime conversion – with date, without date, and error case.
     * ------------------------------------------------- */
    @Test
    public void testToOffsetDateTime_WithDate() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("date", "2022-01-01");
        map.put("time", "10:15:30");
        map.put("offset", "+03:00");
        OffsetDateTime odt = MapConversions.toOffsetDateTime(map, c);
        assertEquals(OffsetDateTime.of(
                LocalDate.of(2022, 1, 1),
                LocalTime.of(10, 15, 30),
                ZoneOffset.ofHours(3)), odt);
    }

    @Test
    public void testToOffsetDateTime_WithoutDate() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("time", "2022-02-02T08:00:00");
        map.put("offset", "-04:00");
        OffsetDateTime odt = MapConversions.toOffsetDateTime(map, c);
        assertEquals(OffsetDateTime.of(
                LocalDateTime.of(2022, 2, 2, 8, 0, 0),
                ZoneOffset.ofHours(-4)), odt);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToOffsetDateTime_MissingAll() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        // No relevant keys
        MapConversions.toOffsetDateTime(map, c);
    }

    /* -------------------------------------------------
     * 10. ZonedDateTime conversion – epochMillis, full map, and partial map.
     * ------------------------------------------------- */
    @Test
    public void testToZonedDateTime_FromEpochMillis() {
        Converter c = newConverter();
        long epoch = 1630454400000L; // 2021-09-01T00:00:00Z
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("epochMillis", epoch);
        ZonedDateTime zdt = MapConversions.toZonedDateTime(map, c);
        assertEquals(Instant.ofEpochMilli(epoch).atZone(ZoneId.systemDefault()), zdt);
    }

    @Test
    public void testToZonedDateTime_FullComponents() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("date", "2020-05-20");
        map.put("time", "14:22:33");
        map.put("zone", "Europe/Paris");
        ZonedDateTime zdt = MapConversions.toZonedDateTime(map, c);
        assertEquals(ZonedDateTime.of(
                LocalDate.of(2020, 5, 20),
                LocalTime.of(14, 22, 33),
                ZoneId.of("Europe/Paris")), zdt);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToZonedDateTime_InvalidCombination() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        // Only zone provided – insufficient for conversion
        map.put("zone", "UTC");
        MapConversions.toZonedDateTime(map, c);
    }

    /* -------------------------------------------------
     * 11. Class conversion – simple class name string.
     * ------------------------------------------------- */
    @Test
    public void testToClass() throws ClassNotFoundException {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("_v", "java.lang.String");
        Class<?> clazz = MapConversions.toClass(map, c);
        assertEquals(String.class, clazz);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToClass_InvalidName() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("_v", "non.existent.ClassName");
        MapConversions.toClass(map, c);
    }

    /* -------------------------------------------------
     * 12. Duration conversion – seconds + optional nanos, and missing seconds.
     * ------------------------------------------------- */
    @Test
    public void testToDuration_WithNanos() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("seconds", 5L);
        map.put("nanos", 250);
        Duration d = MapConversions.toDuration(map, c);
        assertEquals(Duration.ofSeconds(5, 250), d);
    }

    @Test
    public void testToDuration_FromString() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("_v", "PT2H30M"); // ISO-8601 format
        Duration d = MapConversions.toDuration(map, c);
        assertEquals(Duration.ofHours(2).plusMinutes(30), d);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToDuration_MissingAll() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        MapConversions.toDuration(map, c);
    }

    /* -------------------------------------------------
     * 13. Instant conversion – seconds + nanos, and string fallback.
     * ------------------------------------------------- */
    @Test
    public void testToInstant_WithNanos() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("seconds", 1625097600L); // 2021-07-01T00:00:00Z
        map.put("nanos", 123456789);
        Instant instant = MapConversions.toInstant(map, c);
        assertEquals(Instant.ofEpochSecond(1625097600L, 123456789), instant);
    }

    @Test
    public void testToInstant_FromString() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("_v", "2021-08-15T12:34:56Z");
        Instant instant = MapConversions.toInstant(map, c);
        assertEquals(Instant.parse("2021-08-15T12:34:56Z"), instant);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToInstant_MissingAll() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        MapConversions.toInstant(map, c);
    }

    /* -------------------------------------------------
     * 14. MonthDay conversion – components and fallback.
     * ------------------------------------------------- */
    @Test
    public void testToMonthDay_FromComponents() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("month", 2);
        map.put("day", 29);
        MonthDay md = MapConversions.toMonthDay(map, c);
        assertEquals(MonthDay.of(2, 29), md);
    }

    @Test
    public void testToMonthDay_FromString() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("_v", "--12-25");
        MonthDay md = MapConversions.toMonthDay(map, c);
        assertEquals(MonthDay.of(12, 25), md);
    }

    /* -------------------------------------------------
     * 15. YearMonth conversion – components and fallback.
     * ------------------------------------------------- */
    @Test
    public void testToYearMonth_FromComponents() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("year", 2023);
        map.put("month", 4);
        YearMonth ym = MapConversions.toYearMonth(map, c);
        assertEquals(YearMonth.of(2023, 4), ym);
    }

    @Test
    public void testToYearMonth_FromString() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("_v", "2025-11");
        YearMonth ym = MapConversions.toYearMonth(map, c);
        assertEquals(YearMonth.of(2025, 11), ym);
    }

    /* -------------------------------------------------
     * 16. Period conversion – value map, component map, and zero default.
     * ------------------------------------------------- */
    @Test
    public void testToPeriod_FromComponents() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("years", 1);
        map.put("months", 2);
        map.put("days", 15);
        Period p = MapConversions.toPeriod(map, c);
        assertEquals(Period.of(1, 2, 15), p);
    }

    @Test
    public void testToPeriod_FromValueKey() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("value", "P3Y6M4D"); // ISO-8601 period
        Period p = MapConversions.toPeriod(map, c);
        assertEquals(Period.of(3, 6, 4), p);
    }

    @Test
    public void testToPeriod_MissingAllDefaultsToZero() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        Period p = MapConversions.toPeriod(map, c);
        assertEquals(Period.of(0, 0, 0), p);
    }

    /* -------------------------------------------------
     * 17. ZoneId conversion – via "zone" key, via "id", and failure.
     * ------------------------------------------------- */
    @Test
    public void testToZoneId_FromZoneKey() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("zone", "Asia/Tokyo");
        ZoneId zid = MapConversions.toZoneId(map, c);
        assertEquals(ZoneId.of("Asia/Tokyo"), zid);
    }

    @Test
    public void testToZoneId_FromIdKey() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("id", "UTC");
        ZoneId zid = MapConversions.toZoneId(map, c);
        assertEquals(ZoneId.of("UTC"), zid);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToZoneId_Invalid() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("_v", "invalid/zone");
        MapConversions.toZoneId(map, c);
    }

    /* -------------------------------------------------
     * 18. ZoneOffset conversion – via hours/minutes/seconds and fallback.
     * ------------------------------------------------- */
    @Test
    public void testToZoneOffset_WithAllFields() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("hours", -3);
        map.put("minutes", 30);
        map.put("seconds", 0);
        ZoneOffset zo = MapConversions.toZoneOffset(map, c);
        assertEquals(ZoneOffset.ofHoursMinutesSeconds(-3, 30, 0), zo);
    }

    @Test
    public void testToZoneOffset_FromString() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("_v", "+02:00");
        ZoneOffset zo = MapConversions.toZoneOffset(map, c);
        assertEquals(ZoneOffset.ofHours(2), zo);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToZoneOffset_InvalidHours() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("hours", 30); // invalid hour offset (>18)
        MapConversions.toZoneOffset(map, c);
    }

    /* -------------------------------------------------
     * 19. Year conversion – simple key.
     * ------------------------------------------------- */
    @Test
    public void testToYear() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("year", 1999);
        Year y = MapConversions.toYear(map, c);
        assertEquals(Year.of(1999), y);
    }

    /* -------------------------------------------------
     * 20. URL conversion – valid string and error case.
     * ------------------------------------------------- */
    @Test
    public void testToURL_FromString() throws Exception {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("URL", "https://example.com/path");
        URL url = MapConversions.toURL(map, c);
        assertEquals(new URL("https://example.com/path"), url);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToURL_Invalid() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("URL", "ht!tp://bad url");
        MapConversions.toURL(map, c);
    }

    /* -------------------------------------------------
     * 21. URI conversion – valid string and error case.
     * ------------------------------------------------- */
    @Test
    public void testToURI_FromString() throws Exception {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("URI", "urn:example:test");
        URI uri = MapConversions.toURI(map, c);
        assertEquals(new URI("urn:example:test"), uri);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToURI_Invalid() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("URI", "://missing-scheme");
        MapConversions.toURI(map, c);
    }

    /* -------------------------------------------------
     * 22. Throwable conversion – simple exception, with cause, and malformed map.
     * ------------------------------------------------- */
    @Test
    public void testToThrowable_SimpleException() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("class", IllegalArgumentException.class.getName());
        map.put("message", "bad argument");
        Throwable t = MapConversions.toThrowable(map, c);
        assertTrue(t instanceof IllegalArgumentException);
        assertEquals("bad argument", t.getMessage());
        assertNull(t.getCause());
    }

    @Test
    public void testToThrowable_WithCause() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("class", RuntimeException.class.getName());
        map.put("message", "outer");
        map.put("cause", IllegalStateException.class.getName());
        map.put("causeMessage", "inner");
        Throwable t = MapConversions.toThrowable(map, c);
        assertTrue(t instanceof RuntimeException);
        assertEquals("outer", t.getMessage());
        assertNotNull(t.getCause());
        assertTrue(t.getCause() instanceof IllegalStateException);
        assertEquals("inner", t.getCause().getMessage());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToThrowable_MissingClass() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("message", "no class");
        MapConversions.toThrowable(map, c);
    }

    /* -------------------------------------------------
     * 23. initMap – ensures the special _v key is set correctly.
     * ------------------------------------------------- */
    @Test
    public void testInitMap() {
        Converter c = newConverter();
        String payload = "myPayload";
        Map<String, ?> result = MapConversions.initMap(payload, c);
        assertTrue(result.containsKey("_v"));
        assertEquals(payload, result.get("_v"));
    }

    /* -------------------------------------------------
     * 24. fromMap – error message formatting (indirectly exercised via many negative tests above).
     * ------------------------------------------------- */
    @Test
    public void testFromMap_ErrorMessageStructure() {
        Converter c = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        // No recognizable keys for Integer conversion
        try {
            MapConversions.toInt(map, c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            String msg = e.getMessage();
            assertTrue(msg.contains("To convert from Map to"));
            assertTrue(msg.contains("Integer"));
            assertTrue(msg.contains("[value]"));
            assertTrue(msg.contains("[_v]"));
        }
    }
}
