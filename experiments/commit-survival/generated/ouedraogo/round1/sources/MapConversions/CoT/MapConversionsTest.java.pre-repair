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
import java.util.concurrent.atomic.*;

import static org.junit.Assert.*;

public class MapConversionsTest {

    // ------------------------------------------------------------------------
    // Helper to create a simple Converter instance used by all tests
    // ------------------------------------------------------------------------
    private Converter createConverter() {
        // ConverterOptions has a public no‑arg constructor (as per library API)
        return new Converter(new ConverterOptions());
    }

    // ------------------------------------------------------------------------
    // 1. toUUID
    // ------------------------------------------------------------------------
    @Test
    public void testToUUID_WithString() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.UUID, "123e4567-e89b-12d3-a456-426655440000");
        Object result = MapConversions.toUUID(map, conv);
        assertTrue(result instanceof UUID);
        assertEquals(UUID.fromString("123e4567-e89b-12d3-a456-426655440000"), result);
    }

    @Test
    public void testToUUID_WithMostAndLeastSigBits() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.MOST_SIG_BITS, 0x1234567890ABCDEFL);
        map.put(MapConversions.LEAST_SIG_BITS, 0x0FEDCBA987654321L);
        UUID uuid = (UUID) MapConversions.toUUID(map, conv);
        assertEquals(new UUID(0x1234567890ABCDEFL, 0x0FEDCBA987654321L), uuid);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToUUID_MissingKeys() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        // No UUID, no most/least bits -> should fall to fromMap and throw
        MapConversions.toUUID(map, conv);
    }

    // ------------------------------------------------------------------------
    // 2. Primitive wrappers and numeric types
    // ------------------------------------------------------------------------
    @Test
    public void testToByte() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("_v", (byte) 7);
        assertEquals(Byte.valueOf((byte) 7), MapConversions.toByte(map, conv));
    }

    @Test
    public void testToShort() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("_v", (short) 123);
        assertEquals(Short.valueOf((short) 123), MapConversions.toShort(map, conv));
    }

    @Test
    public void testToInt() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("_v", 42);
        assertEquals(Integer.valueOf(42), MapConversions.toInt(map, conv));
    }

    @Test
    public void testToLong() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("_v", 123456789L);
        assertEquals(Long.valueOf(123456789L), MapConversions.toLong(map, conv));
    }

    @Test
    public void testToFloat() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("_v", 3.14f);
        assertEquals(Float.valueOf(3.14f), MapConversions.toFloat(map, conv));
    }

    @Test
    public void testToDouble() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("_v", 2.71828);
        assertEquals(Double.valueOf(2.71828), MapConversions.toDouble(map, conv));
    }

    @Test
    public void testToBoolean() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("_v", true);
        assertEquals(Boolean.TRUE, MapConversions.toBoolean(map, conv));
    }

    @Test
    public void testToBigDecimal() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("_v", new BigDecimal("12345.6789"));
        assertEquals(new BigDecimal("12345.6789"), MapConversions.toBigDecimal(map, conv));
    }

    @Test
    public void testToBigInteger() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("_v", new BigInteger("9876543210"));
        assertEquals(new BigInteger("9876543210"), MapConversions.toBigInteger(map, conv));
    }

    // ------------------------------------------------------------------------
    // 3. String related types
    // ------------------------------------------------------------------------
    @Test
    public void testToString() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("_v", "hello");
        assertEquals("hello", MapConversions.toString(map, conv));
    }

    @Test
    public void testToStringBuffer() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("_v", "buf");
        assertEquals(new StringBuffer("buf").toString(), MapConversions.toStringBuffer(map, conv).toString());
    }

    @Test
    public void testToStringBuilder() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("_v", "builder");
        assertEquals(new StringBuilder("builder").toString(), MapConversions.toStringBuilder(map, conv).toString());
    }

    @Test
    public void testToCharacter() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("_v", 'X');
        assertEquals(Character.valueOf('X'), MapConversions.toCharacter(map, conv));
    }

    // ------------------------------------------------------------------------
    // 4. Atomic types
    // ------------------------------------------------------------------------
    @Test
    public void testToAtomicInteger() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("_v", 5);
        assertEquals(new AtomicInteger(5), MapConversions.toAtomicInteger(map, conv));
    }

    @Test
    public void testToAtomicLong() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("_v", 10L);
        assertEquals(new AtomicLong(10L), MapConversions.toAtomicLong(map, conv));
    }

    @Test
    public void testToAtomicBoolean() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("_v", false);
        assertEquals(new AtomicBoolean(false), MapConversions.toAtomicBoolean(map, conv));
    }

    // ------------------------------------------------------------------------
    // 5. Date / Time conversions
    // ------------------------------------------------------------------------
    @Test
    public void testToDate_FromEpochMillis() {
        Converter conv = createConverter();
        long now = System.currentTimeMillis();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.EPOCH_MILLIS, now);
        Date d = MapConversions.toDate(map, conv);
        assertEquals(now, d.getTime());
    }

    @Test
    public void testToDate_FromDateString() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.DATE, "2023-01-15");
        map.put(MapConversions.TIME, "12:34:56.789");
        map.put(MapConversions.ZONE, "UTC");
        Date d = MapConversions.toDate(map, conv);
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTime(d);
        assertEquals(2023, cal.get(Calendar.YEAR));
        assertEquals(Calendar.JANUARY, cal.get(Calendar.MONTH));
        assertEquals(15, cal.get(Calendar.DAY_OF_MONTH));
        assertEquals(12, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(34, cal.get(Calendar.MINUTE));
        assertEquals(56, cal.get(Calendar.SECOND));
        assertEquals(789, cal.get(Calendar.MILLISECOND));
    }

    @Test
    public void testToSqlDate_FromEpochMillis() {
        Converter conv = createConverter();
        long epoch = 1609459200000L; // 2021‑01‑01 00:00:00 UTC
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.EPOCH_MILLIS, epoch);
        java.sql.Date sqlDate = MapConversions.toSqlDate(map, conv);
        assertEquals(epoch, sqlDate.getTime());
    }

    @Test
    public void testToTimestamp_WithEpochAndNanos() {
        Converter conv = createConverter();
        long epoch = 1622505600123L; // 2021‑06‑01 00:00:00.123 UTC
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.EPOCH_MILLIS, epoch);
        map.put(MapConversions.NANOS, 456789);
        Timestamp ts = MapConversions.toTimestamp(map, conv);
        assertEquals(epoch, ts.getTime());
        assertEquals(456789, ts.getNanos());
    }

    @Test
    public void testToTimestamp_FromDateAndTimeKeys() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.DATE, "2022-02-02");
        map.put(MapConversions.TIME, "10:20:30.123456789");
        map.put(MapConversions.ZONE, "UTC");
        Timestamp ts = MapConversions.toTimestamp(map, conv);
        // Expected epoch millis for the given date‑time
        Instant instant = LocalDateTime.of(2022, 2, 2, 10, 20, 30, 123456789).toInstant(ZoneOffset.UTC);
        assertEquals(instant.toEpochMilli(), ts.getTime());
        assertEquals(123456789, ts.getNanos());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToTimestamp_MissingAllKeys() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        MapConversions.toTimestamp(map, conv);
    }

    @Test
    public void testToTimeZone() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.ZONE, "America/New_York");
        TimeZone tz = MapConversions.toTimeZone(map, conv);
        assertEquals(TimeZone.getTimeZone("America/New_York").getID(), tz.getID());
    }

    @Test
    public void testToCalendar_FromEpochMillis() {
        Converter conv = createConverter();
        long epoch = 1654041600000L; // 2022‑06‑01 00:00:00 UTC
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.EPOCH_MILLIS, epoch);
        Calendar cal = MapConversions.toCalendar(map, conv);
        assertEquals(epoch, cal.getTimeInMillis());
    }

    @Test
    public void testToCalendar_FromDateTimeAndZone() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.DATE, "2020-12-31");
        map.put(MapConversions.TIME, "23:00:00");
        map.put(MapConversions.ZONE, "Europe/Paris");
        Calendar cal = MapConversions.toCalendar(map, conv);
        ZonedDateTime zdt = ZonedDateTime.of(LocalDate.of(2020,12,31), LocalTime.of(23,0,0), ZoneId.of("Europe/Paris"));
        assertEquals(zdt.toInstant().toEpochMilli(), cal.getTimeInMillis());
    }

    // ------------------------------------------------------------------------
    // 6. Locale
    // ------------------------------------------------------------------------
    @Test
    public void testToLocale_Full() {
        Converter conv = createConverter();
        Map<String, String> map = new CompactLinkedMap<>();
        map.put(MapConversions.LANGUAGE, "en");
        map.put(MapConversions.COUNTRY, "US");
        map.put(MapConversions.SCRIPT, "Latn");
        map.put(MapConversions.VARIANT, "POSIX");
        Locale locale = MapConversions.toLocale(map, conv);
        assertEquals("en", locale.getLanguage());
        assertEquals("US", locale.getCountry());
        assertEquals("Latn", locale.getScript());
        assertEquals("POSIX", locale.getVariant());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocale_EmptyLanguage() {
        Converter conv = createConverter();
        Map<String, String> map = new CompactLinkedMap<>();
        map.put(MapConversions.LANGUAGE, "");
        MapConversions.toLocale(map, conv);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocale_InvalidRegion() {
        Converter conv = createConverter();
        Map<String, String> map = new CompactLinkedMap<>();
        map.put(MapConversions.LANGUAGE, "en");
        map.put(MapConversions.COUNTRY, "InvalidCountryCode");
        MapConversions.toLocale(map, conv);
    }

    // ------------------------------------------------------------------------
    // 7. LocalDate / LocalTime / OffsetTime / OffsetDateTime / LocalDateTime / ZonedDateTime
    // ------------------------------------------------------------------------
    @Test
    public void testToLocalDate_FromComponents() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.YEAR, 2021);
        map.put(MapConversions.MONTH, 7);
        map.put(MapConversions.DAY, 15);
        LocalDate ld = MapConversions.toLocalDate(map, conv);
        assertEquals(LocalDate.of(2021, 7, 15), ld);
    }

    @Test
    public void testToLocalDate_FromDateString() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.DATE, "2022-03-04");
        LocalDate ld = MapConversions.toLocalDate(map, conv);
        assertEquals(LocalDate.of(2022, 3, 4), ld);
    }

    @Test
    public void testToLocalTime_FromComponents() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.HOUR, 14);
        map.put(MapConversions.MINUTE, 30);
        map.put(MapConversions.SECOND, 45);
        map.put(MapConversions.NANOS, 123456789);
        LocalTime lt = MapConversions.toLocalTime(map, conv);
        assertEquals(LocalTime.of(14,30,45,123456789), lt);
    }

    @Test
    public void testToLocalTime_FromTimeString() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.TIME, "09:15:00");
        LocalTime lt = MapConversions.toLocalTime(map, conv);
        assertEquals(LocalTime.of(9,15), lt);
    }

    @Test
    public void testToOffsetTime_FromComponentsWithOffset() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.HOUR, 12);
        map.put(MapConversions.MINUTE, 0);
        map.put(MapConversions.SECOND, 0);
        map.put(MapConversions.NANOS, 0);
        map.put(MapConversions.OFFSET_HOUR, -5);
        map.put(MapConversions.OFFSET_MINUTE, 0);
        OffsetTime ot = MapConversions.toOffsetTime(map, conv);
        assertEquals(OffsetTime.of(12,0,0,0, ZoneOffset.ofHours(-5)), ot);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToOffsetTime_InvalidOffset() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.HOUR, 10);
        map.put(MapConversions.MINUTE, 0);
        map.put(MapConversions.OFFSET_HOUR, 30); // invalid hour offset
        map.put(MapConversions.OFFSET_MINUTE, 0);
        MapConversions.toOffsetTime(map, conv);
    }

    @Test
    public void testToOffsetDateTime_FromComponents() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.DATE, "2021-08-01");
        map.put(MapConversions.TIME, "13:45:30");
        map.put(MapConversions.OFFSET, "+02:00");
        OffsetDateTime odt = MapConversions.toOffsetDateTime(map, conv);
        assertEquals(OffsetDateTime.of(LocalDate.of(2021,8,1), LocalTime.of(13,45,30), ZoneOffset.ofHours(2)), odt);
    }

    @Test
    public void testToLocalDateTime_FromDateAndTime() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.DATE, "2020-01-01");
        map.put(MapConversions.TIME, "00:00:00");
        LocalDateTime ldt = MapConversions.toLocalDateTime(map, conv);
        assertEquals(LocalDateTime.of(2020,1,1,0,0,0), ldt);
    }

    @Test
    public void testToZonedDateTime_FromEpochMillis() {
        Converter conv = createConverter();
        long epoch = 1625097600000L; // 2021‑07‑01 00:00:00 UTC
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.EPOCH_MILLIS, epoch);
        ZonedDateTime zdt = MapConversions.toZonedDateTime(map, conv);
        assertEquals(Instant.ofEpochMilli(epoch), zdt.toInstant());
    }

    @Test
    public void testToZonedDateTime_FromComponents() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.DATE, "2022-12-31");
        map.put(MapConversions.TIME, "23:59:59");
        map.put(MapConversions.ZONE, "America/Los_Angeles");
        ZonedDateTime zdt = MapConversions.toZonedDateTime(map, conv);
        assertEquals(ZonedDateTime.of(LocalDate.of(2022,12,31), LocalTime.of(23,59,59), ZoneId.of("America/Los_Angeles")), zdt);
    }

    // ------------------------------------------------------------------------
    // 8. Class, URL, URI
    // ------------------------------------------------------------------------
    @Test
    public void testToClass() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("_v", Integer.class);
        assertEquals(Integer.class, MapConversions.toClass(map, conv));
    }

    @Test
    public void testToURL() throws Exception {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.URL_KEY, "https://example.com");
        URL url = MapConversions.toURL(map, conv);
        assertEquals(new URL("https://example.com"), url);
    }

    @Test
    public void testToURI() throws Exception {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.URI_KEY, "urn:test:123");
        URI uri = MapConversions.toURI(map, conv);
        assertEquals(new URI("urn:test:123"), uri);
    }

    // ------------------------------------------------------------------------
    // 9. Duration, Instant, MonthDay, YearMonth, Period
    // ------------------------------------------------------------------------
    @Test
    public void testToDuration_FromSecondsAndNanos() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.SECONDS, 5L);
        map.put(MapConversions.NANOS, 500_000_000);
        Duration d = MapConversions.toDuration(map, conv);
        assertEquals(Duration.ofSeconds(5, 500_000_000), d);
    }

    @Test
    public void testToInstant_FromSecondsAndNanos() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.SECONDS, 1609459200L); // 2021‑01‑01 00:00:00 UTC
        map.put(MapConversions.NANOS, 123_000_000);
        Instant instant = MapConversions.toInstant(map, conv);
        assertEquals(Instant.ofEpochSecond(1609459200L, 123_000_000), instant);
    }

    @Test
    public void testToMonthDay_FromComponents() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.MONTH, 2);
        map.put(MapConversions.DAY, 29);
        MonthDay md = MapConversions.toMonthDay(map, conv);
        assertEquals(MonthDay.of(2, 29), md);
    }

    @Test
    public void testToYearMonth_FromComponents() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.YEAR, 2025);
        map.put(MapConversions.MONTH, 12);
        YearMonth ym = MapConversions.toYearMonth(map, conv);
        assertEquals(YearMonth.of(2025, 12), ym);
    }

    @Test
    public void testToPeriod_FromComponents() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.YEARS, 2);
        map.put(MapConversions.MONTHS, 3);
        map.put(MapConversions.DAYS, 5);
        Period p = MapConversions.toPeriod(map, conv);
        assertEquals(Period.of(2,3,5), p);
    }

    @Test
    public void testToPeriod_FromValueKey() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.VALUE, "P1Y2M3D"); // ISO‑8601 period string
        Period p = MapConversions.toPeriod(map, conv);
        assertEquals(Period.of(1,2,3), p);
    }

    // ------------------------------------------------------------------------
    // 10. ZoneId, ZoneOffset, Year
    // ------------------------------------------------------------------------
    @Test
    public void testToZoneId_FromZoneKey() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.ZONE, "Europe/Berlin");
        ZoneId zid = MapConversions.toZoneId(map, conv);
        assertEquals(ZoneId.of("Europe/Berlin"), zid);
    }

    @Test
    public void testToZoneId_FromIdKey() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.ID, "UTC");
        ZoneId zid = MapConversions.toZoneId(map, conv);
        assertEquals(ZoneId.of("UTC"), zid);
    }

    @Test
    public void testToZoneOffset_FromHoursMinutesSeconds() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.HOURS, -3);
        map.put(MapConversions.MINUTES, 30);
        map.put(MapConversions.SECONDS, 0);
        ZoneOffset zo = MapConversions.toZoneOffset(map, conv);
        assertEquals(ZoneOffset.ofHoursMinutesSeconds(-3,30,0), zo);
    }

    @Test
    public void testToYear() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.YEAR, 1999);
        Year y = MapConversions.toYear(map, conv);
        assertEquals(Year.of(1999), y);
    }

    // ------------------------------------------------------------------------
    // 11. Throwable reconstruction
    // ------------------------------------------------------------------------
    @Test
    public void testToThrowable_WithCause() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.CLASS, IllegalArgumentException.class.getName());
        map.put(MapConversions.MESSAGE, "outer message");
        map.put(MapConversions.CAUSE, NullPointerException.class.getName());
        map.put(MapConversions.CAUSE_MESSAGE, "inner NPE");
        Throwable t = MapConversions.toThrowable(map, conv);
        assertTrue(t instanceof IllegalArgumentException);
        assertEquals("outer message", t.getMessage());
        assertNotNull(t.getCause());
        assertTrue(t.getCause() instanceof NullPointerException);
        assertEquals("inner NPE", t.getCause().getMessage());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToThrowable_InvalidClassName() {
        Converter conv = createConverter();
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.CLASS, "non.existent.ClassName");
        map.put(MapConversions.MESSAGE, "msg");
        MapConversions.toThrowable(map, conv);
    }

    // ------------------------------------------------------------------------
    // 12. initMap
    // ------------------------------------------------------------------------
    @Test
    public void testInitMap() {
        Converter conv = createConverter();
        String original = "originalValue";
        Map<String, ?> result = MapConversions.initMap(original, conv);
        assertTrue(result.containsKey(MapConversions.V));
        assertEquals(original, result.get(MapConversions.V));
    }
}
