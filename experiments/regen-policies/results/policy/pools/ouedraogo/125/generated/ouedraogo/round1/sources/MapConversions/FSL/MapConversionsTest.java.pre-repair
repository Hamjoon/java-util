package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.DateUtilities;
import com.cedarsoftware.util.ReflectionUtils;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URI;
import java.net.URL;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;

import static org.junit.Assert.*;

public class MapConversionsTest {

    /** Helper to build a mutable CompactMap in a concise way. */
    private static CompactMap<String, Object> map(Object... keyVals) {
        CompactMap<String, Object> m = new CompactMap<>();
        for (int i = 0; i < keyVals.length; i += 2) {
            m.put((String) keyVals[i], keyVals[i + 1]);
        }
        return m;
    }

    /** Simple Converter instance using default options – sufficient for the built‑in conversions used in the tests. */
    private static final Converter CONVERTER = new Converter(new ConverterOptions());

    /* -------------------------------------------------
       Simple scalar conversions – happy path
       ------------------------------------------------- */

    @Test
    public void testToByte() {
        Byte expected = 7;
        CompactMap<String, Object> m = map("value", expected);
        assertEquals(expected, MapConversions.toByte(m, CONVERTER));
    }

    @Test
    public void testToShort() {
        Short expected = 12;
        CompactMap<String, Object> m = map("value", expected);
        assertEquals(expected, MapConversions.toShort(m, CONVERTER));
    }

    @Test
    public void testToInt() {
        Integer expected = 12345;
        CompactMap<String, Object> m = map("value", expected);
        assertEquals(expected, MapConversions.toInt(m, CONVERTER));
    }

    @Test
    public void testToLong() {
        Long expected = 123456789L;
        CompactMap<String, Object> m = map("value", expected);
        assertEquals(expected, MapConversions.toLong(m, CONVERTER));
    }

    @Test
    public void testToFloat() {
        Float expected = 3.14f;
        CompactMap<String, Object> m = map("value", expected);
        assertEquals(expected, MapConversions.toFloat(m, CONVERTER));
    }

    @Test
    public void testToDouble() {
        Double expected = 2.71828;
        CompactMap<String, Object> m = map("value", expected);
        assertEquals(expected, MapConversions.toDouble(m, CONVERTER));
    }

    @Test
    public void testToBoolean() {
        Boolean expected = Boolean.TRUE;
        CompactMap<String, Object> m = map("value", expected);
        assertEquals(expected, MapConversions.toBoolean(m, CONVERTER));
    }

    @Test
    public void testToBigDecimal() {
        BigDecimal expected = new BigDecimal("12345.6789");
        CompactMap<String, Object> m = map("value", expected);
        assertEquals(expected, MapConversions.toBigDecimal(m, CONVERTER));
    }

    @Test
    public void testToBigInteger() {
        BigInteger expected = new BigInteger("9876543210");
        CompactMap<String, Object> m = map("value", expected);
        assertEquals(expected, MapConversions.toBigInteger(m, CONVERTER));
    }

    @Test
    public void testToString() {
        String expected = "hello world";
        CompactMap<String, Object> m = map("value", expected);
        assertEquals(expected, MapConversions.toString(m, CONVERTER));
    }

    @Test
    public void testToStringBuffer() {
        StringBuffer expected = new StringBuffer("buffer");
        CompactMap<String, Object> m = map("value", expected);
        assertEquals(expected, MapConversions.toStringBuffer(m, CONVERTER));
    }

    @Test
    public void testToStringBuilder() {
        StringBuilder expected = new StringBuilder("builder");
        CompactMap<String, Object> m = map("value", expected);
        assertEquals(expected, MapConversions.toStringBuilder(m, CONVERTER));
    }

    @Test
    public void testToCharacter() {
        Character expected = 'X';
        CompactMap<String, Object> m = map("value", expected);
        assertEquals(expected, MapConversions.toCharacter(m, CONVERTER));
    }

    @Test
    public void testToAtomicInteger() {
        AtomicInteger expected = new AtomicInteger(42);
        CompactMap<String, Object> m = map("value", expected);
        assertEquals(expected, MapConversions.toAtomicInteger(m, CONVERTER));
    }

    @Test
    public void testToAtomicLong() {
        AtomicLong expected = new AtomicLong(123456L);
        CompactMap<String, Object> m = map("value", expected);
        assertEquals(expected, MapConversions.toAtomicLong(m, CONVERTER));
    }

    @Test
    public void testToAtomicBoolean() {
        AtomicBoolean expected = new AtomicBoolean(true);
        CompactMap<String, Object> m = map("value", expected);
        assertEquals(expected, MapConversions.toAtomicBoolean(m, CONVERTER));
    }

    /* -------------------------------------------------
       UUID conversion – three distinct paths
       ------------------------------------------------- */

    @Test
    public void testToUUID_fromUuidKey() {
        UUID uuid = UUID.randomUUID();
        CompactMap<String, Object> m = map("UUID", uuid);
        assertEquals(uuid, MapConversions.toUUID(m, CONVERTER));
    }

    @Test
    public void testToUUID_fromMostAndLeastSigBits() {
        long most = 0x0123456789ABCDEFL;
        long least = 0xFEDCBA9876543210L;
        CompactMap<String, Object> m = map("mostSigBits", most, "leastSigBits", least);
        UUID expected = new UUID(most, least);
        assertEquals(expected, MapConversions.toUUID(m, CONVERTER));
    }

    @Test
    public void testToUUID_fromValueKey() {
        UUID uuid = UUID.randomUUID();
        CompactMap<String, Object> m = map("_v", uuid);
        assertEquals(uuid, MapConversions.toUUID(m, CONVERTER));
    }

    /* -------------------------------------------------
       Date / Timestamp handling
       ------------------------------------------------- */

    @Test
    public void testToSqlDate_fromEpochMillis() {
        long epoch = 1_600_000_000_123L; // arbitrary moment
        CompactMap<String, Object> m = map("epochMillis", epoch);
        java.sql.Date result = MapConversions.toSqlDate(m, CONVERTER);
        assertEquals(new java.sql.Date(epoch), result);
    }

    @Test
    public void testToDate_fromValueKey() {
        Date now = new Date();
        CompactMap<String, Object> m = map("value", now);
        assertEquals(now, MapConversions.toDate(m, CONVERTER));
    }

    @Test
    public void testToTimestamp_withEpochAndNanos() {
        long epoch = 1_600_000_000_000L;
        int nanos = 123_456_789;
        CompactMap<String, Object> m = map("epochMillis", epoch, "nanos", nanos);
        Timestamp ts = MapConversions.toTimestamp(m, CONVERTER);
        assertEquals(epoch, ts.getTime());
        assertEquals(nanos, ts.getNanos());
    }

    @Test
    public void testToTimestamp_fromValueNumber() {
        long epoch = 1_600_000_001_111L;
        CompactMap<String, Object> m = map("value", epoch);
        Timestamp ts = MapConversions.toTimestamp(m, CONVERTER);
        assertEquals(epoch, ts.getTime());
        assertEquals(0, ts.getNanos());
    }

    @Test
    public void testToTimestamp_fromStringNumber() {
        long epoch = 1_600_000_002_222L;
        CompactMap<String, Object> m = map("value", String.valueOf(epoch));
        Timestamp ts = MapConversions.toTimestamp(m, CONVERTER);
        assertEquals(epoch, ts.getTime());
    }

    /* -------------------------------------------------
       TimeZone and Calendar
       ------------------------------------------------- */

    @Test
    public void testToTimeZone() {
        TimeZone tz = TimeZone.getTimeZone("UTC");
        CompactMap<String, Object> m = map("zone", "UTC");
        assertEquals(tz, MapConversions.toTimeZone(m, CONVERTER));
    }

    @Test
    public void testToCalendar_fromEpochMillis() {
        long epoch = 1_600_000_003_333L;
        CompactMap<String, Object> m = map("epochMillis", epoch);
        Calendar cal = MapConversions.toCalendar(m, CONVERTER);
        assertEquals(epoch, cal.getTimeInMillis());
    }

    @Test
    public void testToCalendar_fromDateAndTimeAndZone() {
        CompactMap<String, Object> m = map(
                "date", LocalDate.of(2020, 5, 20),
                "time", LocalTime.of(15, 30, 45, 123_000_000),
                "zone", ZoneId.of("America/New_York"));
        Calendar cal = MapConversions.toCalendar(m, CONVERTER);
        ZonedDateTime zdt = ZonedDateTime.of(
                LocalDate.of(2020, 5, 20),
                LocalTime.of(15, 30, 45, 123_000_000),
                ZoneId.of("America/New_York"));
        assertEquals(zdt.toInstant().toEpochMilli(), cal.getTimeInMillis());
    }

    /* -------------------------------------------------
       Locale conversion
       ------------------------------------------------- */

    @Test
    public void testToLocale_languageOnly() {
        CompactMap<String, Object> m = map("language", "fr");
        Locale locale = MapConversions.toLocale(m, CONVERTER);
        assertEquals(Locale.FRENCH, locale);
    }

    @Test
    public void testToLocale_fullSpecification() {
        CompactMap<String, Object> m = map(
                "language", "en",
                "country", "US",
                "script", "Latn",
                "variant", "POSIX");
        Locale locale = MapConversions.toLocale(m, CONVERTER);
        assertEquals("en", locale.getLanguage());
        assertEquals("US", locale.getCountry());
        assertEquals("Latn", locale.getScript());
        assertEquals("POSIX", locale.getVariant());
    }

    @Test
    public void testToLocale_invalidLanguageThrows() {
        CompactMap<String, Object> m = map("language", "!!!");
        try {
            MapConversions.toLocale(m, CONVERTER);
            fail("Expected IllegalArgumentException for invalid language");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Locale language"));
        }
    }

    /* -------------------------------------------------
       LocalDate / LocalTime / OffsetTime / OffsetDateTime / ZonedDateTime
       ------------------------------------------------- */

    @Test
    public void testToLocalDate_fromComponents() {
        CompactMap<String, Object> m = map("year", 2021, "month", 12, "day", 31);
        LocalDate ld = MapConversions.toLocalDate(m, CONVERTER);
        assertEquals(LocalDate.of(2021, 12, 31), ld);
    }

    @Test
    public void testToLocalTime_fromComponents() {
        CompactMap<String, Object> m = map(
                "hour", 14,
                "minute", 22,
                "second", 33,
                "nanos", 444_555_666);
        LocalTime lt = MapConversions.toLocalTime(m, CONVERTER);
        assertEquals(LocalTime.of(14, 22, 33, 444_555_666), lt);
    }

    @Test
    public void testToOffsetTime_withExplicitOffset() {
        CompactMap<String, Object> m = map(
                "hour", 9,
                "minute", 15,
                "second", 0,
                "nanos", 0,
                "offsetHour", -5,
                "offsetMinute", 0);
        OffsetTime ot = MapConversions.toOffsetTime(m, CONVERTER);
        assertEquals(OffsetTime.of(9, 15, 0, 0, ZoneOffset.ofHours(-5)), ot);
    }

    @Test
    public void testToOffsetDateTime_withDateTimeAndOffset() {
        CompactMap<String, Object> m = map(
                "date", LocalDate.of(2022, 3, 14),
                "time", LocalTime.of(10, 0),
                "offset", ZoneOffset.ofHoursMinutes(2, 30));
        OffsetDateTime odt = MapConversions.toOffsetDateTime(m, CONVERTER);
        assertEquals(OffsetDateTime.of(2022, 3, 14, 10, 0, 0, 0, ZoneOffset.ofHoursMinutes(2, 30)), odt);
    }

    @Test
    public void testToLocalDateTime_withDateOnly() {
        CompactMap<String, Object> m = map("date", LocalDate.of(2020, 1, 1));
        LocalDateTime ldt = MapConversions.toLocalDateTime(m, CONVERTER);
        assertEquals(LocalDateTime.of(2020, 1, 1, 0, 0), ldt);
    }

    @Test
    public void testToZonedDateTime_fromEpochMillis() {
        long epoch = 1_600_000_004_444L;
        CompactMap<String, Object> m = map("epochMillis", epoch);
        ZonedDateTime zdt = MapConversions.toZonedDateTime(m, CONVERTER);
        assertEquals(Instant.ofEpochMilli(epoch).atZone(ZoneId.systemDefault()), zdt);
    }

    @Test
    public void testToZonedDateTime_fromComponents() {
        CompactMap<String, Object> m = map(
                "date", LocalDate.of(2021, 6, 15),
                "time", LocalTime.of(12, 34, 56),
                "zone", ZoneId.of("Europe/Paris"));
        ZonedDateTime zdt = MapConversions.toZonedDateTime(m, CONVERTER);
        assertEquals(ZonedDateTime.of(
                LocalDate.of(2021, 6, 15),
                LocalTime.of(12, 34, 56),
                ZoneId.of("Europe/Paris")), zdt);
    }

    /* -------------------------------------------------
       Class, URL, URI
       ------------------------------------------------- */

    @Test
    public void testToClass() {
        CompactMap<String, Object> m = map("value", String.class);
        assertEquals(String.class, MapConversions.toClass(m, CONVERTER));
    }

    @Test
    public void testToURL() throws Exception {
        String urlStr = "https://example.com/test";
        CompactMap<String, Object> m = map("URL", urlStr);
        URL url = MapConversions.toURL(m, CONVERTER);
        assertEquals(new URL(urlStr), url);
    }

    @Test
    public void testToURI() throws Exception {
        String uriStr = "urn:test:12345";
        CompactMap<String, Object> m = map("URI", uriStr);
        URI uri = MapConversions.toURI(m, CONVERTER);
        assertEquals(new URI(uriStr), uri);
    }

    /* -------------------------------------------------
       Duration, Instant, MonthDay, YearMonth, Period
       ------------------------------------------------- */

    @Test
    public void testToDuration_withSecondsAndNanos() {
        CompactMap<String, Object> m = map("seconds", 5L, "nanos", 250);
        Duration d = MapConversions.toDuration(m, CONVERTER);
        assertEquals(Duration.ofSeconds(5, 250), d);
    }

    @Test
    public void testToInstant_withSecondsAndNanos() {
        CompactMap<String, Object> m = map("seconds", 10L, "nanos", 500L);
        Instant i = MapConversions.toInstant(m, CONVERTER);
        assertEquals(Instant.ofEpochSecond(10, 500), i);
    }

    @Test
    public void testToMonthDay() {
        CompactMap<String, Object> m = map("month", 2, "day", 29);
        MonthDay md = MapConversions.toMonthDay(m, CONVERTER);
        assertEquals(MonthDay.of(2, 29), md);
    }

    @Test
    public void testToYearMonth() {
        CompactMap<String, Object> m = map("year", 2023, "month", 7);
        YearMonth ym = MapConversions.toYearMonth(m, CONVERTER);
        assertEquals(YearMonth.of(2023, 7), ym);
    }

    @Test
    public void testToPeriod_withExplicitComponents() {
        CompactMap<String, Object> m = map("years", 2, "months", 3, "days", 4);
        Period p = MapConversions.toPeriod(m, CONVERTER);
        assertEquals(Period.of(2, 3, 4), p);
    }

    @Test
    public void testToPeriod_fromValueKey() {
        Period expected = Period.of(1, 0, 0);
        CompactMap<String, Object> m = map("value", expected);
        Period p = MapConversions.toPeriod(m, CONVERTER);
        assertEquals(expected, p);
    }

    /* -------------------------------------------------
       ZoneId / ZoneOffset / Year
       ------------------------------------------------- */

    @Test
    public void testToZoneId_fromZoneKey() {
        CompactMap<String, Object> m = map("zone", "Asia/Tokyo");
        ZoneId zid = MapConversions.toZoneId(m, CONVERTER);
        assertEquals(ZoneId.of("Asia/Tokyo"), zid);
    }

    @Test
    public void testToZoneId_fromIdKey() {
        CompactMap<String, Object> m = map("id", "Europe/London");
        ZoneId zid = MapConversions.toZoneId(m, CONVERTER);
        assertEquals(ZoneId.of("Europe/London"), zid);
    }

    @Test
    public void testToZoneOffset_fromHoursOnly() {
        CompactMap<String, Object> m = map("hours", -3);
        ZoneOffset zo = MapConversions.toZoneOffset(m, CONVERTER);
        assertEquals(ZoneOffset.ofHours(-3), zo);
    }

    @Test
    public void testToYear() {
        CompactMap<String, Object> m = map("year", 1999);
        Year y = MapConversions.toYear(m, CONVERTER);
        assertEquals(Year.of(1999), y);
    }

    /* -------------------------------------------------
       Throwable reconstruction
       ------------------------------------------------- */

    @Test
    public void testToThrowable_simpleException() {
        CompactMap<String, Object> m = map(
                "class", IllegalArgumentException.class.getName(),
                "message", "bad argument");
        Throwable t = MapConversions.toThrowable(m, CONVERTER, RuntimeException.class);
        assertTrue(t instanceof IllegalArgumentException);
        assertEquals("bad argument", t.getMessage());
    }

    @Test
    public void testToThrowable_withCauseAndCustomFields() throws Exception {
        // Build a map that includes a cause and a custom public field
        CompactMap<String, Object> inner = map(
                "class", NullPointerException.class.getName(),
                "message", "inner cause");
        CompactMap<String, Object> m = map(
                "class", RuntimeException.class.getName(),
                "message", "outer",
                "cause", NullPointerException.class.getName(),
                "causeMessage", "inner cause",
                "detailMessage", "ignored because we use message",
                "customField", "customValue"); // this field does not exist – will be ignored

        Throwable t = MapConversions.toThrowable(m, CONVERTER, RuntimeException.class);
        assertTrue(t instanceof RuntimeException);
        assertEquals("outer", t.getMessage());
        assertNotNull(t.getCause());
        assertTrue(t.getCause() instanceof NullPointerException);
        assertEquals("inner cause", t.getCause().getMessage());
        // Ensure stack trace is cleared
        assertEquals(0, t.getStackTrace().length);
    }

    /* -------------------------------------------------
       initMap – wrapper that stores the original value under "_v"
       ------------------------------------------------- */

    @Test
    public void testInitMap() {
        String original = "original";
        Map<String, ?> result = MapConversions.initMap(original, CONVERTER);
        assertTrue(result.containsKey("_v"));
        assertEquals(original, result.get("_v"));
    }

    /* -------------------------------------------------
       Negative tests – verify that missing required keys produce clear exceptions
       ------------------------------------------------- */

    @Test
    public void testToByte_missingKeyThrows() {
        CompactMap<String, Object> empty = new CompactMap<>();
        try {
            MapConversions.toByte(empty, CONVERTER);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("To convert from Map to 'Byte'"));
        }
    }

    @Test
    public void testToLocalDate_missingComponentsFallsBackToValue() {
        // No year/month/day – should look for "value" key
        LocalDate today = LocalDate.now();
        CompactMap<String, Object> m = map("value", today);
        assertEquals(today, MapConversions.toLocalDate(m, CONVERTER));
    }

    @Test
    public void testToZoneOffset_missingHoursThrows() {
        CompactMap<String, Object> empty = new CompactMap<>();
        try {
            MapConversions.toZoneOffset(empty, CONVERTER);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("To convert from Map to 'ZoneOffset'"));
        }
    }
}
