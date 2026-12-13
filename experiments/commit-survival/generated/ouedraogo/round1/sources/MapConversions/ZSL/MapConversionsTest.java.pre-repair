package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.DateUtilities;
import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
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

    private final Converter converter = new Converter(new ConverterOptions());

    /* ---------- Helper to build maps ---------- */
    private Map<String, Object> map(Object... keyVals) {
        Map<String, Object> m = new CompactLinkedMap<>();
        for (int i = 0; i < keyVals.length; i += 2) {
            m.put((String) keyVals[i], keyVals[i + 1]);
        }
        return m;
    }

    /* ---------- Primitive and simple type conversions ---------- */
    @Test
    public void testToByte() {
        Map<String, Object> m = map("_v", (int) 12);
        Byte b = MapConversions.toByte(m, converter);
        assertEquals(Byte.valueOf((byte) 12), b);
    }

    @Test
    public void testToShort() {
        Map<String, Object> m = map("_v", (int) 1234);
        Short s = MapConversions.toShort(m, converter);
        assertEquals(Short.valueOf((short) 1234), s);
    }

    @Test
    public void testToInt() {
        Map<String, Object> m = map("_v", 5678);
        Integer i = MapConversions.toInt(m, converter);
        assertEquals(Integer.valueOf(5678), i);
    }

    @Test
    public void testToLong() {
        Map<String, Object> m = map("_v", 123456789L);
        Long l = MapConversions.toLong(m, converter);
        assertEquals(Long.valueOf(123456789L), l);
    }

    @Test
    public void testToFloat() {
        Map<String, Object> m = map("_v", 3.14f);
        Float f = MapConversions.toFloat(m, converter);
        assertEquals(Float.valueOf(3.14f), f);
    }

    @Test
    public void testToDouble() {
        Map<String, Object> m = map("_v", 2.71828);
        Double d = MapConversions.toDouble(m, converter);
        assertEquals(Double.valueOf(2.71828), d);
    }

    @Test
    public void testToBoolean() {
        Map<String, Object> m = map("_v", true);
        Boolean b = MapConversions.toBoolean(m, converter);
        assertTrue(b);
    }

    @Test
    public void testToBigDecimal() {
        Map<String, Object> m = map("_v", "12345.6789");
        BigDecimal bd = MapConversions.toBigDecimal(m, converter);
        assertEquals(new BigDecimal("12345.6789"), bd);
    }

    @Test
    public void testToBigInteger() {
        Map<String, Object> m = map("_v", "9876543210");
        BigInteger bi = MapConversions.toBigInteger(m, converter);
        assertEquals(new BigInteger("9876543210"), bi);
    }

    @Test
    public void testToString() {
        Map<String, Object> m = map("_v", 42);
        String s = MapConversions.toString(m, converter);
        assertEquals("42", s);
    }

    @Test
    public void testToStringBuffer() {
        Map<String, Object> m = map("_v", "abc");
        StringBuffer sb = MapConversions.toStringBuffer(m, converter);
        assertEquals(new StringBuffer("abc").toString(), sb.toString());
    }

    @Test
    public void testToStringBuilder() {
        Map<String, Object> m = map("_v", "def");
        StringBuilder sb = MapConversions.toStringBuilder(m, converter);
        assertEquals(new StringBuilder("def").toString(), sb.toString());
    }

    @Test
    public void testToCharacter() {
        Map<String, Object> m = map("_v", 'Z');
        Character c = MapConversions.toCharacter(m, converter);
        assertEquals(Character.valueOf('Z'), c);
    }

    @Test
    public void testToAtomicInteger() {
        Map<String, Object> m = map("_v", 777);
        AtomicInteger ai = MapConversions.toAtomicInteger(m, converter);
        assertEquals(777, ai.get());
    }

    @Test
    public void testToAtomicLong() {
        Map<String, Object> m = map("_v", 999L);
        AtomicLong al = MapConversions.toAtomicLong(m, converter);
        assertEquals(999L, al.get());
    }

    @Test
    public void testToAtomicBoolean() {
        Map<String, Object> m = map("_v", false);
        AtomicBoolean ab = MapConversions.toAtomicBoolean(m, converter);
        assertFalse(ab.get());
    }

    /* ---------- UUID conversion ---------- */
    @Test
    public void testToUUIDFromString() {
        UUID expected = UUID.randomUUID();
        Map<String, Object> m = map("UUID", expected.toString());
        UUID result = (UUID) MapConversions.toUUID(m, converter);
        assertEquals(expected, result);
    }

    @Test
    public void testToUUIDFromMostLeastBits() {
        long most = 0x1234567890ABCDEFL;
        long least = 0x0FEDCBA098765432L;
        Map<String, Object> m = map("mostSigBits", most, "leastSigBits", least);
        UUID result = (UUID) MapConversions.toUUID(m, converter);
        assertEquals(new UUID(most, least), result);
    }

    /* ---------- Date / Timestamp conversions ---------- */
    @Test
    public void testToTimestampWithEpochAndNanos() {
        long epoch = 1609459200000L; // 2021-01-01T00:00:00Z
        int nanos = 123456789;
        Map<String, Object> m = map("epochMillis", epoch, "nanos", nanos);
        Timestamp ts = MapConversions.toTimestamp(m, converter);
        assertEquals(epoch, ts.getTime());
        assertEquals(nanos, ts.getNanos());
    }

    @Test
    public void testToTimestampFromDateTimeComponents() {
        Map<String, Object> m = map(
                "date", LocalDate.of(2022, 3, 15),
                "time", LocalTime.of(10, 20, 30, 500_000_000),
                "zone", ZoneId.of("UTC")
        );
        Timestamp ts = MapConversions.toTimestamp(m, converter);
        ZonedDateTime zdt = ZonedDateTime.of(LocalDate.of(2022, 3, 15),
                LocalTime.of(10, 20, 30, 500_000_000), ZoneId.of("UTC"));
        assertEquals(zdt.toInstant().toEpochMilli(), ts.getTime());
        assertEquals(500_000_000, ts.getNanos());
    }

    @Test
    public void testToDateFromComponents() {
        Map<String, Object> m = map(
                "date", LocalDate.of(2020, 5, 5),
                "time", LocalTime.of(12, 34, 56, 250_000_000),
                "zone", ZoneId.of("UTC")
        );
        Date d = MapConversions.toDate(m, converter);
        ZonedDateTime zdt = ZonedDateTime.of(LocalDate.of(2020, 5, 5),
                LocalTime.of(12, 34, 56, 250_000_000), ZoneId.of("UTC"));
        assertEquals(zdt.toInstant().toEpochMilli(), d.getTime());
    }

    @Test
    public void testToSqlDateFromEpoch() {
        long epoch = 1622505600000L; // 2021-06-01T00:00:00Z
        Map<String, Object> m = map("epochMillis", epoch);
        java.sql.Date sqlDate = MapConversions.toSqlDate(m, converter);
        assertEquals(epoch, sqlDate.getTime());
    }

    /* ---------- TimeZone and Calendar ---------- */
    @Test
    public void testToTimeZone() {
        Map<String, Object> m = map("zone", "America/New_York");
        TimeZone tz = MapConversions.toTimeZone(m, converter);
        assertEquals(TimeZone.getTimeZone("America/New_York"), tz);
    }

    @Test
    public void testToCalendarFromDateTimeComponents() {
        Map<String, Object> m = map(
                "date", LocalDate.of(2021, 12, 31),
                "time", LocalTime.of(23, 59, 59, 999_000_000),
                "zone", ZoneId.of("UTC")
        );
        Calendar cal = MapConversions.toCalendar(m, converter);
        assertEquals(2021, cal.get(Calendar.YEAR));
        assertEquals(11, cal.get(Calendar.MONTH)); // zero‑based
        assertEquals(31, cal.get(Calendar.DAY_OF_MONTH));
        assertEquals(23, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(59, cal.get(Calendar.MINUTE));
        assertEquals(59, cal.get(Calendar.SECOND));
        assertEquals(999, cal.get(Calendar.MILLISECOND));
    }

    /* ---------- Locale conversion ---------- */
    @Test
    public void testToLocaleFull() {
        Map<String, String> m = map(
                "language", "en",
                "country", "US",
                "script", "Latn",
                "variant", "POSIX"
        );
        Locale locale = MapConversions.toLocale(m, converter);
        assertEquals("en", locale.getLanguage());
        assertEquals("US", locale.getCountry());
        assertEquals("Latn", locale.getScript());
        assertEquals("POSIX", locale.getVariant());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocaleMissingLanguage() {
        Map<String, String> m = map("country", "US");
        // Should fall back to fromMap and throw because required key missing
        MapConversions.toLocale(m, converter);
    }

    /* ---------- LocalDate and LocalTime ---------- */
    @Test
    public void testToLocalDateFromComponents() {
        Map<String, Object> m = map("year", 2022, "month", 8, "day", 15);
        LocalDate ld = MapConversions.toLocalDate(m, converter);
        assertEquals(LocalDate.of(2022, 8, 15), ld);
    }

    @Test
    public void testToLocalTimeFromComponents() {
        Map<String, Object> m = map(
                "hour", 14,
                "minute", 30,
                "second", 45,
                "nanos", 123_456_789
        );
        LocalTime lt = MapConversions.toLocalTime(m, converter);
        assertEquals(LocalTime.of(14, 30, 45, 123_456_789), lt);
    }

    /* ---------- OffsetTime ---------- */
    @Test
    public void testToOffsetTimeWithExplicitOffset() {
        Map<String, Object> m = map(
                "hour", 9,
                "minute", 15,
                "second", 0,
                "nanos", 0,
                "offsetHour", -5,
                "offsetMinute", 0
        );
        OffsetTime ot = MapConversions.toOffsetTime(m, converter);
        assertEquals(OffsetTime.of(9, 15, 0, 0, ZoneOffset.ofHours(-5)), ot);
    }

    @Test
    public void testToOffsetTimeFromString() {
        Map<String, Object> m = map("time", "10:20:30+02:00");
        OffsetTime ot = MapConversions.toOffsetTime(m, converter);
        assertEquals(OffsetTime.of(10, 20, 30, 0, ZoneOffset.ofHours(2)), ot);
    }

    /* ---------- OffsetDateTime ---------- */
    @Test
    public void testToOffsetDateTimeWithDateAndTime() {
        Map<String, Object> m = map(
                "date", LocalDate.of(2023, 1, 1),
                "time", LocalTime.of(12, 0),
                "offset", ZoneOffset.ofHours(3)
        );
        OffsetDateTime odt = MapConversions.toOffsetDateTime(m, converter);
        assertEquals(OffsetDateTime.of(2023, 1, 1, 12, 0, 0, 0, ZoneOffset.ofHours(3)), odt);
    }

    @Test
    public void testToOffsetDateTimeWithTimeOnly() {
        Map<String, Object> m = map(
                "time", LocalTime.of(6, 30),
                "offset", ZoneOffset.ofHoursMinutes(-4, -30)
        );
        OffsetDateTime odt = MapConversions.toOffsetDateTime(m, converter);
        // date defaults to epoch day (1970-01-01)
        assertEquals(OffsetDateTime.of(LocalDate.ofEpochDay(0), LocalTime.of(6, 30), ZoneOffset.ofHoursMinutes(-4, -30)), odt);
    }

    /* ---------- LocalDateTime ---------- */
    @Test
    public void testToLocalDateTimeWithDateAndTime() {
        Map<String, Object> m = map(
                "date", LocalDate.of(2022, 12, 31),
                "time", LocalTime.of(23, 59, 59)
        );
        LocalDateTime ldt = MapConversions.toLocalDateTime(m, converter);
        assertEquals(LocalDateTime.of(2022, 12, 31, 23, 59, 59), ldt);
    }

    @Test
    public void testToLocalDateTimeWithDateOnly() {
        Map<String, Object> m = map("date", LocalDate.of(2020, 2, 29));
        LocalDateTime ldt = MapConversions.toLocalDateTime(m, converter);
        assertEquals(LocalDateTime.of(2020, 2, 29, 0, 0), ldt);
    }

    /* ---------- ZonedDateTime ---------- */
    @Test
    public void testToZonedDateTimeFromComponents() {
        Map<String, Object> m = map(
                "date", LocalDate.of(2021, 7, 4),
                "time", LocalTime.of(15, 45),
                "zone", ZoneId.of("Europe/Paris")
        );
        ZonedDateTime zdt = MapConversions.toZonedDateTime(m, converter);
        assertEquals(ZonedDateTime.of(2021, 7, 4, 15, 45, 0, 0, ZoneId.of("Europe/Paris")), zdt);
    }

    @Test
    public void testToZonedDateTimeFromEpoch() {
        long epoch = 1609459200000L; // 2021‑01‑01T00:00:00Z
        Map<String, Object> m = map("epochMillis", epoch);
        ZonedDateTime zdt = MapConversions.toZonedDateTime(m, converter);
        assertEquals(ZonedDateTime.ofInstant(Instant.ofEpochMilli(epoch), ZoneId.of("UTC")), zdt);
    }

    /* ---------- Class conversion ---------- */
    @Test
    public void testToClass() {
        Map<String, Object> m = map("_v", "java.lang.String");
        Class<?> clazz = MapConversions.toClass(m, converter);
        assertEquals(String.class, clazz);
    }

    /* ---------- Duration and Instant ---------- */
    @Test
    public void testToDuration() {
        Map<String, Object> m = map("seconds", 5L, "nanos", 250);
        Duration d = MapConversions.toDuration(m, converter);
        assertEquals(Duration.ofSeconds(5, 250), d);
    }

    @Test
    public void testToInstant() {
        Map<String, Object> m = map("seconds", 1609459200L, "nanos", 0);
        Instant i = MapConversions.toInstant(m, converter);
        assertEquals(Instant.ofEpochSecond(1609459200L), i);
    }

    /* ---------- MonthDay and YearMonth ---------- */
    @Test
    public void testToMonthDay() {
        Map<String, Object> m = map("month", 2, "day", 29);
        MonthDay md = MapConversions.toMonthDay(m, converter);
        assertEquals(MonthDay.of(2, 29), md);
    }

    @Test
    public void testToYearMonth() {
        Map<String, Object> m = map("year", 2025, "month", 12);
        YearMonth ym = MapConversions.toYearMonth(m, converter);
        assertEquals(YearMonth.of(2025, 12), ym);
    }

    /* ---------- Period ---------- */
    @Test
    public void testToPeriodFromExplicitFields() {
        Map<String, Object> m = map("years", 2, "months", 3, "days", 10);
        Period p = MapConversions.toPeriod(m, converter);
        assertEquals(Period.of(2, 3, 10), p);
    }

    @Test
    public void testToPeriodFromValueKey() {
        Map<String, Object> m = map("value", "P1Y2M3D");
        // The map does not contain the individual fields, so fromMap will be used.
        Period p = MapConversions.toPeriod(m, converter);
        assertEquals(Period.of(1, 2, 3), p);
    }

    /* ---------- ZoneId and ZoneOffset ---------- */
    @Test
    public void testToZoneIdFromString() {
        Map<String, Object> m = map("zone", "Asia/Tokyo");
        ZoneId zid = MapConversions.toZoneId(m, converter);
        assertEquals(ZoneId.of("Asia/Tokyo"), zid);
    }

    @Test
    public void testToZoneIdFromIdKey() {
        Map<String, Object> m = map("id", "UTC");
        ZoneId zid = MapConversions.toZoneId(m, converter);
        assertEquals(ZoneId.of("UTC"), zid);
    }

    @Test
    public void testToZoneOffsetFromHoursOnly() {
        Map<String, Object> m = map("hours", -7);
        ZoneOffset zo = MapConversions.toZoneOffset(m, converter);
        assertEquals(ZoneOffset.ofHours(-7), zo);
    }

    @Test
    public void testToZoneOffsetFull() {
        Map<String, Object> m = map("hours", 5, "minutes", 30, "seconds", 15);
        ZoneOffset zo = MapConversions.toZoneOffset(m, converter);
        assertEquals(ZoneOffset.ofHoursMinutesSeconds(5, 30, 15), zo);
    }

    /* ---------- Year ---------- */
    @Test
    public void testToYear() {
        Map<String, Object> m = map("year", 1999);
        Year y = (Year) MapConversions.toYear(m, converter);
        assertEquals(Year.of(1999), y);
    }

    /* ---------- URL and URI ---------- */
    @Test
    public void testToURL() throws Exception {
        Map<String, Object> m = map("URL", "http://example.com");
        URL url = MapConversions.toURL(m, converter);
        assertEquals(new URL("http://example.com"), url);
    }

    @Test
    public void testToURI() throws Exception {
        Map<String, Object> m = map("URI", "https://openai.com");
        URI uri = MapConversions.toURI(m, converter);
        assertEquals(new URI("https://openai.com"), uri);
    }

    /* ---------- Throwable ---------- */
    @Test
    public void testToThrowableWithCause() {
        Map<String, Object> m = map(
                "class", IllegalArgumentException.class.getName(),
                "message", "main message",
                "cause", NullPointerException.class.getName(),
                "causeMessage", "inner cause"
        );
        Throwable t = MapConversions.toThrowable(m, converter);
        assertTrue(t instanceof IllegalArgumentException);
        assertEquals("main message", t.getMessage());
        assertNotNull(t.getCause());
        assertTrue(t.getCause() instanceof NullPointerException);
        assertEquals("inner cause", t.getCause().getMessage());
    }

    @Test
    public void testToThrowableWithoutCause() {
        Map<String, Object> m = map(
                "class", RuntimeException.class.getName(),
                "message", "simple error"
        );
        Throwable t = MapConversions.toThrowable(m, converter);
        assertTrue(t instanceof RuntimeException);
        assertEquals("simple error", t.getMessage());
        assertNull(t.getCause());
    }

    /* ---------- initMap ---------- */
    @Test
    public void testInitMap() {
        String payload = "testPayload";
        Map<String, ?> result = MapConversions.initMap(payload, converter);
        assertTrue(result.containsKey("_v"));
        assertEquals(payload, result.get("_v"));
    }

    /* ---------- Error handling for missing keys ---------- */
    @Test(expected = IllegalArgumentException.class)
    public void testToByteMissingKeyThrows() {
        Map<String, Object> empty = map();
        MapConversions.toByte(empty, converter);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalDateMissingKeysThrows() {
        Map<String, Object> empty = map();
        MapConversions.toLocalDate(empty, converter);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToZoneIdMissingKeysThrows() {
        Map<String, Object> empty = map();
        MapConversions.toZoneId(empty, converter);
    }
}
