package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.DateUtilities;
import com.cedarsoftware.util.ReflectionUtils;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URI;
import java.net.URL;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;

import static org.junit.Assert.*;

public class MapConversionsTest {

    /* -------------------------------------------------------------
       Helper – creates a Converter with default options.
       ------------------------------------------------------------- */
    private static Converter newConverter() {
        // ConverterOptions is part of the public API; we assume it has a public no‑arg ctor.
        return new Converter(new ConverterOptions());
    }

    /* -------------------------------------------------------------
       1. toUUID – happy paths and error path
       ------------------------------------------------------------- */
    @Test
    public void testToUUID_WithString() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("UUID", "123e4567-e89b-12d3-a456-426655440000");
        Object result = MapConversions.toUUID(map, c);
        assertTrue(result instanceof UUID);
        assertEquals(UUID.fromString("123e4567-e89b-12d3-a456-426655440000"), result);
    }

    @Test
    public void testToUUID_WithMostLeastSigBits() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("mostSigBits", 0x0123456789ABCDEFL);
        map.put("leastSigBits", 0xFEDCBA9876543210L);
        Object result = MapConversions.toUUID(map, c);
        assertTrue(result instanceof UUID);
        UUID expected = new UUID(0x0123456789ABCDEFL, 0xFEDCBA9876543210L);
        assertEquals(expected, result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToUUID_MissingAllKeys() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        // No UUID / mostSigBits / leastSigBits – should hit the generic error path
        MapConversions.toUUID(map, c);
    }

    /* -------------------------------------------------------------
       2. Primitive wrappers – basic conversion and missing key
       ------------------------------------------------------------- */
    @Test
    public void testToInt_Basic() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("_v", "42");
        Integer value = MapConversions.toInt(map, c);
        assertEquals(Integer.valueOf(42), value);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToInt_MissingValue() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        MapConversions.toInt(map, c);
    }

    @Test
    public void testToByte_Basic() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("value", (byte) 7);
        Byte b = MapConversions.toByte(map, c);
        assertEquals(Byte.valueOf((byte)7), b);
    }

    @Test
    public void testToBoolean_Basic() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("_v", "true");
        Boolean bool = MapConversions.toBoolean(map, c);
        assertTrue(bool);
    }

    @Test
    public void testToBigDecimal_Basic() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("value", "12345.6789");
        BigDecimal bd = MapConversions.toBigDecimal(map, c);
        assertEquals(new BigDecimal("12345.6789"), bd);
    }

    @Test
    public void testToStringBuilder_Basic() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("_v", "hello");
        StringBuilder sb = MapConversions.toStringBuilder(map, c);
        assertEquals("hello", sb.toString());
    }

    @Test
    public void testToCharacter_Basic() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("value", "Z");
        Character ch = MapConversions.toCharacter(map, c);
        assertEquals(Character.valueOf('Z'), ch);
    }

    @Test
    public void testToAtomicInteger_Basic() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("value", 123);
        AtomicInteger ai = MapConversions.toAtomicInteger(map, c);
        assertEquals(123, ai.get());
    }

    /* -------------------------------------------------------------
       3. Date / Timestamp conversions
       ------------------------------------------------------------- */
    @Test
    public void testToDate_EpochMillis() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("epochMillis", 1_600_000_000_000L); // 2020‑09‑13T12:26:40Z
        Date d = MapConversions.toDate(map, c);
        assertEquals(new Date(1_600_000_000_000L), d);
    }

    @Test
    public void testToSqlDate_EpochMillis() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("epochMillis", 1_600_000_000_123L);
        java.sql.Date d = MapConversions.toSqlDate(map, c);
        // java.sql.Date drops the time‑portion, leaving only the day.
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(1_600_000_000_123L);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        assertEquals(new java.sql.Date(cal.getTimeInMillis()), d);
    }

    @Test
    public void testToTimestamp_EpochMillisWithNanos() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("epochMillis", 1_600_000_000_000L);
        map.put("nanos", 555_000_000);
        Timestamp ts = MapConversions.toTimestamp(map, c);
        assertEquals(1_600_000_000_000L, ts.getTime());
        assertEquals(555_000_000, ts.getNanos());
    }

    @Test
    public void testToTimestamp_ValueNumber() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("_v", 1_600_000_000_000L);
        Timestamp ts = MapConversions.toTimestamp(map, c);
        assertEquals(1_600_000_000_000L, ts.getTime());
    }

    @Test
    public void testToTimestamp_ValueStringNumeric() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("_v", "1600000000000");
        Timestamp ts = MapConversions.toTimestamp(map, c);
        assertEquals(1_600_000_000_000L, ts.getTime());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToTimestamp_MissingAll() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        MapConversions.toTimestamp(map, c);
    }

    /* -------------------------------------------------------------
       4. TimeZone and Calendar
       ------------------------------------------------------------- */
    @Test
    public void testToTimeZone_Basic() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("zone", "UTC");
        TimeZone tz = MapConversions.toTimeZone(map, c);
        assertEquals(TimeZone.getTimeZone("UTC"), tz);
    }

    @Test
    public void testToCalendar_EpochMillis() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("epochMillis", 1_600_000_000_000L);
        Calendar cal = MapConversions.toCalendar(map, c);
        assertEquals(1_600_000_000_000L, cal.getTimeInMillis());
    }

    @Test
    public void testToCalendar_DateTimeZone() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("date", "2020-09-13");
        map.put("time", "12:30:15");
        map.put("zone", "UTC");
        Calendar cal = MapConversions.toCalendar(map, c);
        ZonedDateTime zdt = ZonedDateTime.of(LocalDate.of(2020, 9, 13),
                                            LocalTime.of(12, 30, 15),
                                            ZoneId.of("UTC"));
        assertEquals(zdt.toInstant().toEpochMilli(), cal.getTimeInMillis());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToCalendar_MissingAll() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        MapConversions.toCalendar(map, c);
    }

    /* -------------------------------------------------------------
       5. Locale
       ------------------------------------------------------------- */
    @Test
    public void testToLocale_Full() {
        Converter c = newConverter();
        Map<String, String> map = CompactMap.<String, String>builder().insertionOrder().build();
        map.put("language", "en");
        map.put("country", "US");
        map.put("script", "Latn");
        map.put("variant", "POSIX");
        Locale locale = MapConversions.toLocale(map, c);
        assertEquals(Locale.forLanguageTag("en-US-Latn-POSIX"), locale);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocale_MissingLanguage() {
        Converter c = newConverter();
        Map<String, String> map = CompactMap.<String, String>builder().insertionOrder().build();
        // No language entry – should trigger the generic error message
        MapConversions.toLocale(map, c);
    }

    /* -------------------------------------------------------------
       6. LocalDate / LocalTime / OffsetTime
       ------------------------------------------------------------- */
    @Test
    public void testToLocalDate_YearMonthDay() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("year", 2021);
        map.put("month", 12);
        map.put("day", 31);
        LocalDate ld = MapConversions.toLocalDate(map, c);
        assertEquals(LocalDate.of(2021, 12, 31), ld);
    }

    @Test
    public void testToLocalTime_HourMinuteSecondNanos() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("hour", 23);
        map.put("minute", 59);
        map.put("second", 58);
        map.put("nanos", 123_456_789);
        LocalTime lt = MapConversions.toLocalTime(map, c);
        assertEquals(LocalTime.of(23, 59, 58, 123_456_789), lt);
    }

    @Test
    public void testToOffsetTime_WithOffset() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("hour", 10);
        map.put("minute", 15);
        map.put("second", 30);
        map.put("nanos", 0);
        map.put("offsetHour", -5);
        map.put("offsetMinute", 0);
        OffsetTime ot = MapConversions.toOffsetTime(map, c);
        assertEquals(OffsetTime.of(10, 15, 30, 0, ZoneOffset.ofHours(-5)), ot);
    }

    @Test
    public void testToOffsetTime_FromString() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("time", "10:15:30+02:00");
        OffsetTime ot = MapConversions.toOffsetTime(map, c);
        assertEquals(OffsetTime.parse("10:15:30+02:00"), ot);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToOffsetTime_MissingAll() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        MapConversions.toOffsetTime(map, c);
    }

    /* -------------------------------------------------------------
       7. OffsetDateTime
       ------------------------------------------------------------- */
    @Test
    public void testToOffsetDateTime_TimeAndOffsetOnly() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("time", "2020-09-13T12:30:15");
        map.put("offset", "+02:00");
        OffsetDateTime odt = MapConversions.toOffsetDateTime(map, c);
        assertEquals(OffsetDateTime.of(LocalDateTime.parse("2020-09-13T12:30:15"), ZoneOffset.ofHours(2)), odt);
    }

    @Test
    public void testToOffsetDateTime_FullDateTimeOffset() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("date", "2020-09-13");
        map.put("time", "12:30:15");
        map.put("offset", "-04:00");
        OffsetDateTime odt = MapConversions.toOffsetDateTime(map, c);
        assertEquals(OffsetDateTime.of(LocalDate.of(2020,9,13), LocalTime.of(12,30,15), ZoneOffset.ofHours(-4)), odt);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToOffsetDateTime_MissingAll() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        MapConversions.toOffsetDateTime(map, c);
    }

    /* -------------------------------------------------------------
       8. LocalDateTime
       ------------------------------------------------------------- */
    @Test
    public void testToLocalDateTime_WithDateAndTime() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("date", "2021-03-15");
        map.put("time", "08:45:30");
        LocalDateTime ldt = MapConversions.toLocalDateTime(map, c);
        assertEquals(LocalDateTime.of(2021,3,15,8,45,30), ldt);
    }

    @Test
    public void testToLocalDateTime_DateOnlyMidnight() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("date", "2021-03-15");
        LocalDateTime ldt = MapConversions.toLocalDateTime(map, c);
        assertEquals(LocalDateTime.of(2021,3,15,0,0), ldt);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalDateTime_MissingAll() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        MapConversions.toLocalDateTime(map, c);
    }

    /* -------------------------------------------------------------
       9. ZonedDateTime
       ------------------------------------------------------------- */
    @Test
    public void testToZonedDateTime_EpochMillis() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("epochMillis", 1_600_000_000_000L);
        ZonedDateTime zdt = MapConversions.toZonedDateTime(map, c);
        assertEquals(Instant.ofEpochMilli(1_600_000_000_000L).atZone(ZoneId.systemDefault()), zdt);
    }

    @Test
    public void testToZonedDateTime_Full() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("date", "2020-09-13");
        map.put("time", "12:30:15");
        map.put("zone", "Europe/Paris");
        ZonedDateTime zdt = MapConversions.toZonedDateTime(map, c);
        assertEquals(ZonedDateTime.of(LocalDate.of(2020,9,13), LocalTime.of(12,30,15), ZoneId.of("Europe/Paris")), zdt);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToZonedDateTime_MissingAll() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        MapConversions.toZonedDateTime(map, c);
    }

    /* -------------------------------------------------------------
       10. Class conversion (simple)
       ------------------------------------------------------------- */
    @Test
    public void testToClass_FromValue() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("_v", String.class);
        Class<?> clazz = MapConversions.toClass(map, c);
        assertEquals(String.class, clazz);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToClass_MissingAll() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        MapConversions.toClass(map, c);
    }

    /* -------------------------------------------------------------
       11. Duration & Instant
       ------------------------------------------------------------- */
    @Test
    public void testToDuration_WithSecondsAndNanos() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("seconds", 5L);
        map.put("nanos", 250);
        Duration d = MapConversions.toDuration(map, c);
        assertEquals(Duration.ofSeconds(5, 250), d);
    }

    @Test
    public void testToInstant_WithSecondsAndNanos() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("seconds", 1_600_000_000L);
        map.put("nanos", 123_456_789);
        Instant i = MapConversions.toInstant(map, c);
        assertEquals(Instant.ofEpochSecond(1_600_000_000L, 123_456_789), i);
    }

    /* -------------------------------------------------------------
       12. MonthDay, YearMonth, Period
       ------------------------------------------------------------- */
    @Test
    public void testToMonthDay_Basic() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("month", 2);
        map.put("day", 29);
        MonthDay md = MapConversions.toMonthDay(map, c);
        assertEquals(MonthDay.of(2, 29), md);
    }

    @Test
    public void testToYearMonth_Basic() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("year", 2022);
        map.put("month", 7);
        YearMonth ym = MapConversions.toYearMonth(map, c);
        assertEquals(YearMonth.of(2022, 7), ym);
    }

    @Test
    public void testToPeriod_WithComponents() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("years", 1);
        map.put("months", 2);
        map.put("days", 3);
        Period p = MapConversions.toPeriod(map, c);
        assertEquals(Period.of(1,2,3), p);
    }

    @Test
    public void testToPeriod_WithValueKey() {
        // When map contains "value" or "_v", the method forwards to fromMap which will throw
        // because we have not supplied any of the expected keys. This verifies the error path.
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("value", "P1Y2M3D");
        try {
            MapConversions.toPeriod(map, c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("To convert from Map to 'Period'"));
        }
    }

    /* -------------------------------------------------------------
       13. ZoneId & ZoneOffset
       ------------------------------------------------------------- */
    @Test
    public void testToZoneId_ByZone() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("zone", "America/New_York");
        ZoneId zid = MapConversions.toZoneId(map, c);
        assertEquals(ZoneId.of("America/New_York"), zid);
    }

    @Test
    public void testToZoneId_ById() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("id", "UTC");
        ZoneId zid = MapConversions.toZoneId(map, c);
        assertEquals(ZoneId.of("UTC"), zid);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToZoneId_MissingAll() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        MapConversions.toZoneId(map, c);
    }

    @Test
    public void testToZoneOffset_WithHoursMinutesSeconds() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("hours", -5);
        map.put("minutes", 30);
        map.put("seconds", 0);
        ZoneOffset zo = MapConversions.toZoneOffset(map, c);
        assertEquals(ZoneOffset.ofHoursMinutesSeconds(-5,30,0), zo);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToZoneOffset_MissingAll() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        MapConversions.toZoneOffset(map, c);
    }

    /* -------------------------------------------------------------
       14. Year
       ------------------------------------------------------------- */
    @Test
    public void testToYear_Basic() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("year", 1999);
        Year y = MapConversions.toYear(map, c);
        assertEquals(Year.of(1999), y);
    }

    /* -------------------------------------------------------------
       15. URL
       ------------------------------------------------------------- */
    @Test
    public void testToURL_Basic() throws Exception {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("URL", "https://example.com/test");
        URL url = MapConversions.toURL(map, c);
        assertEquals(new URL("https://example.com/test"), url);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToURL_MissingAll() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        MapConversions.toURL(map, c);
    }

    /* -------------------------------------------------------------
       16. URI
       ------------------------------------------------------------- */
    @Test
    public void testToURI_Basic() throws Exception {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("URI", "urn:test:1234");
        URI uri = MapConversions.toURI(map, c);
        assertEquals(new URI("urn:test:1234"), uri);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToURI_MissingAll() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        MapConversions.toURI(map, c);
    }

    /* -------------------------------------------------------------
       17. Throwable reconstruction (simple case)
       ------------------------------------------------------------- */
    @Test
    public void testToThrowable_SimpleException() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("class", "java.lang.IllegalArgumentException");
        map.put("message", "boom");
        Throwable t = MapConversions.toThrowable(map, c, Exception.class);
        assertTrue(t instanceof IllegalArgumentException);
        assertEquals("boom", t.getMessage());
        // Stack trace should be cleared
        assertEquals(0, t.getStackTrace().length);
    }

    @Test
    public void testToThrowable_WithCause() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("class", "java.lang.Exception");
        map.put("message", "outer");
        map.put("cause", "java.lang.RuntimeException");
        map.put("causeMessage", "inner cause");
        Throwable t = MapConversions.toThrowable(map, c, Exception.class);
        assertTrue(t instanceof Exception);
        assertEquals("outer", t.getMessage());
        assertNotNull(t.getCause());
        assertTrue(t.getCause() instanceof RuntimeException);
        assertEquals("inner cause", t.getCause().getMessage());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToThrowable_InvalidClassName() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put("class", "non.existent.FakeException");
        map.put("message", "oops");
        MapConversions.toThrowable(map, c, Exception.class);
    }

    /* -------------------------------------------------------------
       18. initMap – simple verification
       ------------------------------------------------------------- */
    @Test
    public void testInitMap() {
        Converter c = newConverter();
        Map<String, ?> result = MapConversions.initMap("myValue", c);
        assertTrue(result.containsKey("_v"));
        assertEquals("myValue", result.get("_v"));
    }

    /* -------------------------------------------------------------
       19. fromMap – error message correctness (sample)
       ------------------------------------------------------------- */
    @Test
    public void testFromMap_ErrorMessage() {
        Converter c = newConverter();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        // No recognized keys for Integer conversion
        try {
            MapConversions.toInt(map, c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("To convert from Map to 'Integer'"));
            assertTrue(e.getMessage().contains("[value]"));
            assertTrue(e.getMessage().contains("[_v]"));
        }
    }
}
