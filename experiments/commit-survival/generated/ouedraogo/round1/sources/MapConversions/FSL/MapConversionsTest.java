package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.DateUtilities;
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

    private Converter newConverter() {
        return new Converter(new ConverterOptions());
    }

    /* -------------------------------------------------------------
     *  UUID conversion tests
     * ------------------------------------------------------------- */
    @Test
    public void testToUUID_withUuidString() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.UUID, "123e4567-e89b-12d3-a456-426655440000");
        Object result = MapConversions.toUUID(map, converter);
        assertTrue(result instanceof UUID);
        assertEquals(UUID.fromString("123e4567-e89b-12d3-a456-426655440000"), result);
    }

    @Test
    public void testToUUID_withMostAndLeastSigBits() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.MOST_SIG_BITS, 0x0123456789ABCDEFL);
        map.put(MapConversions.LEAST_SIG_BITS, 0xFEDCBA9876543210L);
        UUID uuid = (UUID) MapConversions.toUUID(map, converter);
        assertEquals(new UUID(0x0123456789ABCDEFL, 0xFEDCBA9876543210L), uuid);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToUUID_missingKeys() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        // No UUID, mostSigBits, leastSigBits, nor _v/value
        MapConversions.toUUID(map, converter);
    }

    /* -------------------------------------------------------------
     *  Primitive wrapper conversion tests (Byte as representative)
     * ------------------------------------------------------------- */
    @Test
    public void testToByte_fromValueKey() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.VALUE, (byte) 7);
        Byte b = MapConversions.toByte(map, converter);
        assertEquals(Byte.valueOf((byte) 7), b);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToByte_missingKey() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        MapConversions.toByte(map, converter);
    }

    /* -------------------------------------------------------------
     *  Timestamp conversion tests
     * ------------------------------------------------------------- */
    @Test
    public void testToTimestamp_epochMillisAndNanos() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.EPOCH_MILLIS, 1234L);
        map.put(MapConversions.NANOS, 56789);
        Timestamp ts = MapConversions.toTimestamp(map, converter);
        assertEquals(1234L, ts.getTime());
        assertEquals(56789, ts.getNanos());
    }

    @Test
    public void testToTimestamp_fromDateTimeZone() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.DATE, "2020-01-02");               // ISO local date
        map.put(MapConversions.TIME, "12:34:56.123456789");       // ISO local time with nanos
        map.put(MapConversions.ZONE, "UTC");
        Timestamp ts = MapConversions.toTimestamp(map, converter);
        // Compute expected epoch millis
        ZonedDateTime zdt = ZonedDateTime.of(
                LocalDate.of(2020, 1, 2),
                LocalTime.of(12, 34, 56, 123_456_789),
                ZoneOffset.UTC);
        assertEquals(zdt.toInstant().toEpochMilli(), ts.getTime());
        assertEquals(123_456_789, ts.getNanos());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToTimestamp_missingAll() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        MapConversions.toTimestamp(map, converter);
    }

    /* -------------------------------------------------------------
     *  Calendar conversion tests
     * ------------------------------------------------------------- */
    @Test
    public void testToCalendar_fromEpochMillis() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.EPOCH_MILLIS, 0L);
        Calendar cal = MapConversions.toCalendar(map, converter);
        assertEquals(0L, cal.getTimeInMillis());
    }

    @Test
    public void testToCalendar_fromDateTimeZone() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.DATE, "2021-03-14");
        map.put(MapConversions.TIME, "02:30:00");
        map.put(MapConversions.ZONE, "America/New_York");
        Calendar cal = MapConversions.toCalendar(map, converter);
        // 2021-03-14 02:30 does not exist in NY due to DST jump, DateUtilities handles it.
        // Verify that calendar reflects the parsed instant.
        ZonedDateTime expected = DateUtilities.parseDate("2021-03-14T02:30:00", ZoneId.of("America/New_York"), true);
        assertEquals(expected.toInstant().toEpochMilli(), cal.getTimeInMillis());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToCalendar_missingAll() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        MapConversions.toCalendar(map, converter);
    }

    /* -------------------------------------------------------------
     *  Locale conversion tests
     * ------------------------------------------------------------- */
    @Test
    public void testToLocale_fullSpecification() {
        Converter converter = newConverter();
        Map<String, String> map = new CompactLinkedMap<>();
        map.put(MapConversions.LANGUAGE, "en");
        map.put(MapConversions.COUNTRY, "US");
        map.put(MapConversions.SCRIPT, "Latn");
        map.put(MapConversions.VARIANT, "POSIX");
        Locale locale = MapConversions.toLocale(map, converter);
        assertEquals("en", locale.getLanguage());
        assertEquals("US", locale.getCountry());
        assertEquals("Latn", locale.getScript());
        assertEquals("POSIX", locale.getVariant());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocale_missingLanguage() {
        Converter converter = newConverter();
        Map<String, String> map = new CompactLinkedMap<>();
        // No language key
        MapConversions.toLocale(map, converter);
    }

    /* -------------------------------------------------------------
     *  LocalDate conversion tests
     * ------------------------------------------------------------- */
    @Test
    public void testToLocalDate_components() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.YEAR, 2022);
        map.put(MapConversions.MONTH, 5);
        map.put(MapConversions.DAY, 15);
        LocalDate ld = MapConversions.toLocalDate(map, converter);
        assertEquals(LocalDate.of(2022, 5, 15), ld);
    }

    @Test
    public void testToLocalDate_stringDate() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.DATE, "2022-05-15");
        LocalDate ld = MapConversions.toLocalDate(map, converter);
        assertEquals(LocalDate.of(2022, 5, 15), ld);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalDate_missingAll() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        MapConversions.toLocalDate(map, converter);
    }

    /* -------------------------------------------------------------
     *  LocalTime conversion tests
     * ------------------------------------------------------------- */
    @Test
    public void testToLocalTime_components() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.HOUR, 9);
        map.put(MapConversions.MINUTE, 45);
        map.put(MapConversions.SECOND, 30);
        map.put(MapConversions.NANOS, 123_456_789);
        LocalTime lt = MapConversions.toLocalTime(map, converter);
        assertEquals(LocalTime.of(9, 45, 30, 123_456_789), lt);
    }

    @Test
    public void testToLocalTime_stringTime() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.TIME, "09:45:30.123456789");
        LocalTime lt = MapConversions.toLocalTime(map, converter);
        assertEquals(LocalTime.of(9, 45, 30, 123_456_789), lt);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_missingAll() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        MapConversions.toLocalTime(map, converter);
    }

    /* -------------------------------------------------------------
     *  OffsetTime conversion tests
     * ------------------------------------------------------------- */
    @Test
    public void testToOffsetTime_componentsWithOffset() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.HOUR, 10);
        map.put(MapConversions.MINUTE, 20);
        map.put(MapConversions.SECOND, 0);
        map.put(MapConversions.NANOS, 0);
        map.put(MapConversions.OFFSET_HOUR, -5);
        map.put(MapConversions.OFFSET_MINUTE, 0);
        OffsetTime ot = MapConversions.toOffsetTime(map, converter);
        assertEquals(OffsetTime.of(10, 20, 0, 0, ZoneOffset.ofHours(-5)), ot);
    }

    @Test
    public void testToOffsetTime_stringTime() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.TIME, "10:20+02:00");
        OffsetTime ot = MapConversions.toOffsetTime(map, converter);
        assertEquals(OffsetTime.parse("10:20+02:00"), ot);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToOffsetTime_missingAll() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        MapConversions.toOffsetTime(map, converter);
    }

    /* -------------------------------------------------------------
     *  OffsetDateTime conversion tests
     * ------------------------------------------------------------- */
    @Test
    public void testToOffsetDateTime_timeAndOffsetOnly() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.TIME, "2020-01-01T12:00:00");
        map.put(MapConversions.OFFSET, "+02:00");
        OffsetDateTime odt = MapConversions.toOffsetDateTime(map, converter);
        assertEquals(OffsetDateTime.of(LocalDateTime.of(2020, 1, 1, 12, 0, 0), ZoneOffset.ofHours(2)), odt);
    }

    @Test
    public void testToOffsetDateTime_full() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.DATE, "2020-01-01");
        map.put(MapConversions.TIME, "12:00:00");
        map.put(MapConversions.OFFSET, "+02:00");
        OffsetDateTime odt = MapConversions.toOffsetDateTime(map, converter);
        assertEquals(OffsetDateTime.of(LocalDate.of(2020, 1, 1), LocalTime.of(12, 0, 0), ZoneOffset.ofHours(2)), odt);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToOffsetDateTime_missingAll() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        MapConversions.toOffsetDateTime(map, converter);
    }

    /* -------------------------------------------------------------
     *  ZonedDateTime conversion tests
     * ------------------------------------------------------------- */
    @Test
    public void testToZonedDateTime_fromEpochMillis() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.EPOCH_MILLIS, 0L);
        ZonedDateTime zdt = MapConversions.toZonedDateTime(map, converter);
        // The converter will use default zone from options; we simply assert non‑null.
        assertNotNull(zdt);
    }

    @Test
    public void testToZonedDateTime_fullSpecification() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.DATE, "2022-10-05");
        map.put(MapConversions.TIME, "14:30:15");
        map.put(MapConversions.ZONE, "Europe/Paris");
        ZonedDateTime zdt = MapConversions.toZonedDateTime(map, converter);
        assertEquals(ZonedDateTime.of(
                LocalDate.of(2022, 10, 5),
                LocalTime.of(14, 30, 15),
                ZoneId.of("Europe/Paris")), zdt);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToZonedDateTime_missingAll() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        MapConversions.toZonedDateTime(map, converter);
    }

    /* -------------------------------------------------------------
     *  Duration and Instant conversion tests
     * ------------------------------------------------------------- */
    @Test
    public void testToDuration_secondsAndNanos() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.SECONDS, 5L);
        map.put(MapConversions.NANOS, 200);
        Duration d = MapConversions.toDuration(map, converter);
        assertEquals(Duration.ofSeconds(5, 200), d);
    }

    @Test
    public void testToInstant_secondsAndNanos() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.SECONDS, 10L);
        map.put(MapConversions.NANOS, 123456789L);
        Instant instant = MapConversions.toInstant(map, converter);
        assertEquals(Instant.ofEpochSecond(10L, 123456789L), instant);
    }

    /* -------------------------------------------------------------
     *  MonthDay and YearMonth conversion tests
     * ------------------------------------------------------------- */
    @Test
    public void testToMonthDay_components() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.MONTH, 2);
        map.put(MapConversions.DAY, 29);
        MonthDay md = MapConversions.toMonthDay(map, converter);
        assertEquals(MonthDay.of(2, 29), md);
    }

    @Test
    public void testToYearMonth_components() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.YEAR, 2023);
        map.put(MapConversions.MONTH, 7);
        YearMonth ym = MapConversions.toYearMonth(map, converter);
        assertEquals(YearMonth.of(2023, 7), ym);
    }

    /* -------------------------------------------------------------
     *  Period conversion tests
     * ------------------------------------------------------------- */
    @Test
    public void testToPeriod_fromValueKey() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.VALUE, "P2Y3M5D"); // ISO‑8601 period
        Period p = MapConversions.toPeriod(map, converter);
        assertEquals(Period.of(2, 3, 5), p);
    }

    @Test
    public void testToPeriod_fromComponents() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.YEARS, 1);
        map.put(MapConversions.MONTHS, 2);
        map.put(MapConversions.DAYS, 3);
        Period p = MapConversions.toPeriod(map, converter);
        assertEquals(Period.of(1, 2, 3), p);
    }

    /* -------------------------------------------------------------
     *  ZoneId / ZoneOffset / Year conversion tests
     * ------------------------------------------------------------- */
    @Test
    public void testToZoneId_zoneKey() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.ZONE, "UTC");
        ZoneId zid = MapConversions.toZoneId(map, converter);
        assertEquals(ZoneId.of("UTC"), zid);
    }

    @Test
    public void testToZoneOffset_fromHoursMinutesSeconds() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.HOURS, -5);
        map.put(MapConversions.MINUTES, 30);
        map.put(MapConversions.SECONDS, 15);
        ZoneOffset zo = MapConversions.toZoneOffset(map, converter);
        assertEquals(ZoneOffset.ofHoursMinutesSeconds(-5, 30, 15), zo);
    }

    @Test
    public void testToYear_fromYearKey() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.YEAR, 1999);
        Year y = MapConversions.toYear(map, converter);
        assertEquals(Year.of(1999), y);
    }

    /* -------------------------------------------------------------
     *  URL, URI and Throwable conversion tests
     * ------------------------------------------------------------- */
    @Test
    public void testToURL_validString() throws Exception {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.URL_KEY, "http://example.com");
        URL url = MapConversions.toURL(map, converter);
        assertEquals(new URL("http://example.com"), url);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToURL_missingKey() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        MapConversions.toURL(map, converter);
    }

    @Test
    public void testToURI_validString() throws Exception {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.URI_KEY, "http://example.org/path");
        URI uri = MapConversions.toURI(map, converter);
        assertEquals(new URI("http://example.org/path"), uri);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToURI_missingKey() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        MapConversions.toURI(map, converter);
    }

    @Test
    public void testToThrowable_withoutCause() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.CLASS, IllegalArgumentException.class.getName());
        map.put(MapConversions.MESSAGE, "bad argument");
        Throwable t = MapConversions.toThrowable(map, converter);
        assertTrue(t instanceof IllegalArgumentException);
        assertEquals("bad argument", t.getMessage());
        assertNull(t.getCause());
    }

    @Test
    public void testToThrowable_withCause() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.CLASS, RuntimeException.class.getName());
        map.put(MapConversions.MESSAGE, "outer");
        map.put(MapConversions.CAUSE, IllegalArgumentException.class.getName());
        map.put(MapConversions.CAUSE_MESSAGE, "inner");
        Throwable t = MapConversions.toThrowable(map, converter);
        assertTrue(t instanceof RuntimeException);
        assertEquals("outer", t.getMessage());
        assertNotNull(t.getCause());
        assertTrue(t.getCause() instanceof IllegalArgumentException);
        assertEquals("inner", t.getCause().getMessage());
    }

    /* -------------------------------------------------------------
     *  initMap test
     * ------------------------------------------------------------- */
    @Test
    public void testInitMapCreatesVKey() {
        Converter converter = newConverter();
        String payload = "payload";
        Map<String, ?> result = MapConversions.initMap(payload, converter);
        assertTrue(result.containsKey(MapConversions.V));
        assertEquals(payload, result.get(MapConversions.V));
    }

    /* -------------------------------------------------------------
     *  fromMap error message verification (using Byte conversion as example)
     * ------------------------------------------------------------- */
    @Test
    public void testFromMapErrorMessageContainsExpectedKeys() {
        Converter converter = newConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        // No recognizable keys, expecting an IllegalArgumentException from MapConversions.fromMap
        try {
            MapConversions.toByte(map, converter);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            String msg = e.getMessage();
            assertTrue(msg.contains("value"));
            assertTrue(msg.contains("_v"));
            // The message should also mention the target type name "Byte"
            assertTrue(msg.contains("Byte"));
        }
    }
}
