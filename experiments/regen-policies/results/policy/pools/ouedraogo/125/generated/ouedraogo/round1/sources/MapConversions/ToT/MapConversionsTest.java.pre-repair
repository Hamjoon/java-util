package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.DateUtilities;
import com.cedarsoftware.util.ReflectionUtils;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Before;
import org.junit.Test;

import java.net.URI;
import java.net.URL;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;

import static org.junit.Assert.*;

public class MapConversionsTest {

    private Converter converter;

    @Before
    public void setUp() {
        // ConverterOptions has a public no‑arg constructor in the library – use the default.
        converter = new Converter(new ConverterOptions());
    }

    /* -------------------------------------------------
       UUID conversion tests
       ------------------------------------------------- */

    @Test
    public void testToUUID_WithDirectUUID() {
        UUID expected = UUID.randomUUID();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.UUID, expected);
        Object result = MapConversions.toUUID(map, converter);
        assertTrue(result instanceof UUID);
        assertEquals(expected, result);
    }

    @Test
    public void testToUUID_WithMostAndLeastSigBits() {
        long most = 0x12345678abcdefL;
        long least = 0xfedcba9876543210L;
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.MOST_SIG_BITS, most);
        map.put(MapConversions.LEAST_SIG_BITS, least);
        UUID result = (UUID) MapConversions.toUUID(map, converter);
        assertEquals(new UUID(most, least), result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToUUID_MissingAllKeys_ShouldThrow() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        // No UUID, no most/least bits, no _v – fromMap will throw
        MapConversions.toUUID(map, converter);
    }

    /* -------------------------------------------------
       Timestamp conversion tests
       ------------------------------------------------- */

    @Test
    public void testToTimestamp_EpochMillisWithNanos() {
        long epoch = 1_600_000_000_000L; // some epoch millis
        int nanos = 123_456_789;
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.EPOCH_MILLIS, epoch);
        map.put(MapConversions.NANOS, nanos);
        Timestamp ts = MapConversions.toTimestamp(map, converter);
        assertEquals(epoch, ts.getTime());
        assertEquals(nanos, ts.getNanos());
    }

    @Test
    public void testToTimestamp_ValueNumber() {
        long millis = 1_600_000_001_234L;
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.VALUE, millis);
        Timestamp ts = MapConversions.toTimestamp(map, converter);
        assertEquals(millis, ts.getTime());
    }

    @Test
    public void testToTimestamp_StringNumber() {
        String millisStr = "1600000001234";
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.VALUE, millisStr);
        Timestamp ts = MapConversions.toTimestamp(map, converter);
        assertEquals(Long.parseLong(millisStr), ts.getTime());
    }

    @Test
    public void testToTimestamp_WithDateTimeComponents() {
        // Build a map with date, time and zone that corresponds to a known instant
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.DATE, LocalDate.of(2020, 9, 1));
        map.put(MapConversions.TIME, LocalTime.of(12, 34, 56, 789_000_000));
        map.put(MapConversions.ZONE, ZoneId.of("UTC"));
        Timestamp ts = MapConversions.toTimestamp(map, converter);
        ZonedDateTime zdt = ZonedDateTime.of(LocalDate.of(2020, 9, 1),
                LocalTime.of(12, 34, 56, 789_000_000), ZoneId.of("UTC"));
        assertEquals(zdt.toInstant().toEpochMilli(), ts.getTime());
        assertEquals(789_000_000, ts.getNanos());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToTimestamp_MissingAll_ShouldThrow() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        MapConversions.toTimestamp(map, converter);
    }

    /* -------------------------------------------------
       Locale conversion tests
       ------------------------------------------------- */

    @Test
    public void testToLocale_FullSpecification() {
        Map<String, String> map = CompactMap.<String, String>builder().insertionOrder().build();
        map.put(MapConversions.LANGUAGE, "en");
        map.put(MapConversions.COUNTRY, "US");
        map.put(MapConversions.VARIANT, "POSIX");
        Locale locale = MapConversions.toLocale(map, converter);
        assertEquals(new Locale.Builder().setLanguage("en").setRegion("US").setVariant("POSIX").build(), locale);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocale_MissingLanguage_ShouldThrow() {
        Map<String, String> map = CompactMap.<String, String>builder().insertionOrder().build();
        // No language key
        map.put(MapConversions.COUNTRY, "US");
        MapConversions.toLocale(map, converter);
    }

    /* -------------------------------------------------
       LocalDate conversion tests
       ------------------------------------------------- */

    @Test
    public void testToLocalDate_WithComponents() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.YEAR, 2021);
        map.put(MapConversions.MONTH, 12);
        map.put(MapConversions.DAY, 25);
        LocalDate ld = MapConversions.toLocalDate(map, converter);
        assertEquals(LocalDate.of(2021, 12, 25), ld);
    }

    @Test
    public void testToLocalDate_FromValueKey() {
        LocalDate expected = LocalDate.of(1999, 1, 1);
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.V, expected);
        LocalDate ld = MapConversions.toLocalDate(map, converter);
        assertEquals(expected, ld);
    }

    /* -------------------------------------------------
       LocalTime conversion tests
       ------------------------------------------------- */

    @Test
    public void testToLocalTime_WithAllComponents() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.HOUR, 15);
        map.put(MapConversions.MINUTE, 30);
        map.put(MapConversions.SECOND, 45);
        map.put(MapConversions.NANOS, 123_456_789);
        LocalTime lt = MapConversions.toLocalTime(map, converter);
        assertEquals(LocalTime.of(15, 30, 45, 123_456_789), lt);
    }

    @Test
    public void testToLocalTime_FromValueKey() {
        LocalTime expected = LocalTime.of(9, 15);
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.V, expected);
        LocalTime lt = MapConversions.toLocalTime(map, converter);
        assertEquals(expected, lt);
    }

    /* -------------------------------------------------
       OffsetTime conversion tests
       ------------------------------------------------- */

    @Test
    public void testToOffsetTime_WithOffsetComponents() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.HOUR, 10);
        map.put(MapConversions.MINUTE, 20);
        map.put(MapConversions.SECOND, 30);
        map.put(MapConversions.NANOS, 0);
        map.put(MapConversions.OFFSET_HOUR, -5);
        map.put(MapConversions.OFFSET_MINUTE, 0);
        OffsetTime ot = MapConversions.toOffsetTime(map, converter);
        assertEquals(OffsetTime.of(10, 20, 30, 0, ZoneOffset.ofHours(-5)), ot);
    }

    @Test
    public void testToOffsetTime_FromTimeKey() {
        OffsetTime expected = OffsetTime.now();
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.TIME, expected);
        OffsetTime ot = MapConversions.toOffsetTime(map, converter);
        assertEquals(expected, ot);
    }

    /* -------------------------------------------------
       OffsetDateTime conversion tests
       ------------------------------------------------- */

    @Test
    public void testToOffsetDateTime_WithDateTimeAndOffset() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.DATE, LocalDate.of(2022, 3, 14));
        map.put(MapConversions.TIME, LocalTime.of(1, 2, 3));
        map.put(MapConversions.OFFSET, ZoneOffset.ofHoursMinutes(2, 30));
        OffsetDateTime odt = MapConversions.toOffsetDateTime(map, converter);
        assertEquals(OffsetDateTime.of(LocalDate.of(2022, 3, 14), LocalTime.of(1, 2, 3), ZoneOffset.ofHoursMinutes(2, 30)), odt);
    }

    @Test
    public void testToOffsetDateTime_WithTimeAndOffsetOnly() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.TIME, LocalDateTime.of(2022, 5, 5, 12, 0));
        map.put(MapConversions.OFFSET, ZoneOffset.ofHours(-4));
        OffsetDateTime odt = MapConversions.toOffsetDateTime(map, converter);
        assertEquals(OffsetDateTime.of(LocalDateTime.of(2022, 5, 5, 12, 0), ZoneOffset.ofHours(-4)), odt);
    }

    /* -------------------------------------------------
       ZonedDateTime conversion tests
       ------------------------------------------------- */

    @Test
    public void testToZonedDateTime_EpochMillis() {
        long epoch = 1_600_000_000_000L;
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.EPOCH_MILLIS, epoch);
        ZonedDateTime zdt = MapConversions.toZonedDateTime(map, converter);
        assertEquals(Instant.ofEpochMilli(epoch).atZone(ZoneId.systemDefault()), zdt);
    }

    @Test
    public void testToZonedDateTime_FromComponents() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.DATE, LocalDate.of(2020, 1, 2));
        map.put(MapConversions.TIME, LocalTime.of(3, 4, 5));
        map.put(MapConversions.ZONE, ZoneId.of("Europe/Paris"));
        ZonedDateTime result = MapConversions.toZonedDateTime(map, converter);
        assertEquals(ZonedDateTime.of(LocalDate.of(2020, 1, 2), LocalTime.of(3, 4, 5), ZoneId.of("Europe/Paris")), result);
    }

    /* -------------------------------------------------
       Calendar conversion tests
       ------------------------------------------------- */

    @Test
    public void testToCalendar_EpochMillis() {
        long epoch = 1_600_000_000_000L;
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.EPOCH_MILLIS, epoch);
        Calendar cal = MapConversions.toCalendar(map, converter);
        assertEquals(epoch, cal.getTimeInMillis());
    }

    @Test
    public void testToCalendar_FromDateTimeAndZone() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.DATE, LocalDate.of(2021, 7, 20));
        map.put(MapConversions.TIME, LocalTime.of(14, 15, 16));
        map.put(MapConversions.ZONE, ZoneId.of("America/New_York"));
        Calendar cal = MapConversions.toCalendar(map, converter);
        ZonedDateTime expected = ZonedDateTime.of(LocalDate.of(2021, 7, 20),
                LocalTime.of(14, 15, 16), ZoneId.of("America/New_York"));
        assertEquals(expected.toInstant().toEpochMilli(), cal.getTimeInMillis());
    }

    /* -------------------------------------------------
       Date conversion tests
       ------------------------------------------------- */

    @Test
    public void testToDate_EpochMillis() {
        long epoch = 1_600_000_123_456L;
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.EPOCH_MILLIS, epoch);
        Date date = MapConversions.toDate(map, converter);
        assertEquals(new Date(epoch), date);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToDate_MissingAll_ShouldThrow() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        MapConversions.toDate(map, converter);
    }

    /* -------------------------------------------------
       SQL Date conversion tests
       ------------------------------------------------- */

    @Test
    public void testToSqlDate_EpochMillis() {
        long epoch = 1_600_000_123_456L;
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.EPOCH_MILLIS, epoch);
        java.sql.Date sqlDate = MapConversions.toSqlDate(map, converter);
        assertEquals(new java.sql.Date(epoch), sqlDate);
    }

    /* -------------------------------------------------
       YearMonth, MonthDay, Year conversion tests
       ------------------------------------------------- */

    @Test
    public void testToYearMonth_WithComponents() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.YEAR, 2022);
        map.put(MapConversions.MONTH, 11);
        YearMonth ym = MapConversions.toYearMonth(map, converter);
        assertEquals(YearMonth.of(2022, 11), ym);
    }

    @Test
    public void testToMonthDay_WithComponents() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.MONTH, 4);
        map.put(MapConversions.DAY, 15);
        MonthDay md = MapConversions.toMonthDay(map, converter);
        assertEquals(MonthDay.of(4, 15), md);
    }

    @Test
    public void testToYear_WithValueKey() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.V, 2025);
        Year y = MapConversions.toYear(map, converter);
        assertEquals(Year.of(2025), y);
    }

    /* -------------------------------------------------
       Period conversion tests
       ------------------------------------------------- */

    @Test
    public void testToPeriod_WithExplicitFields() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.YEARS, 2);
        map.put(MapConversions.MONTHS, 3);
        map.put(MapConversions.DAYS, 4);
        Period p = MapConversions.toPeriod(map, converter);
        assertEquals(Period.of(2, 3, 4), p);
    }

    @Test
    public void testToPeriod_WithValueKey() {
        Period expected = Period.of(5, 6, 7);
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.V, expected);
        Period p = MapConversions.toPeriod(map, converter);
        assertEquals(expected, p);
    }

    /* -------------------------------------------------
       Duration and Instant conversion tests
       ------------------------------------------------- */

    @Test
    public void testToDuration_WithSecondsAndNanos() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.SECONDS, 10L);
        map.put(MapConversions.NANOS, 500_000_000);
        Duration d = MapConversions.toDuration(map, converter);
        assertEquals(Duration.ofSeconds(10, 500_000_000), d);
    }

    @Test
    public void testToInstant_WithSecondsAndNanos() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.SECONDS, 12345L);
        map.put(MapConversions.NANOS, 250_000_000L);
        Instant i = MapConversions.toInstant(map, converter);
        assertEquals(Instant.ofEpochSecond(12345L, 250_000_000L), i);
    }

    /* -------------------------------------------------
       ZoneId and ZoneOffset conversion tests
       ------------------------------------------------- */

    @Test
    public void testToZoneId_WithZoneKey() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.ZONE, "Europe/London");
        ZoneId zid = MapConversions.toZoneId(map, converter);
        assertEquals(ZoneId.of("Europe/London"), zid);
    }

    @Test
    public void testToZoneId_WithIdKey() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.ID, "UTC");
        ZoneId zid = MapConversions.toZoneId(map, converter);
        assertEquals(ZoneId.of("UTC"), zid);
    }

    @Test
    public void testToZoneOffset_WithHoursAndMinutes() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.HOURS, -3);
        map.put(MapConversions.MINUTES, 30);
        ZoneOffset zo = MapConversions.toZoneOffset(map, converter);
        assertEquals(ZoneOffset.ofHoursMinutes(-3, 30), zo);
    }

    @Test
    public void testToZoneOffset_WithFullSpec() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.HOURS, 5);
        map.put(MapConversions.MINUTES, 45);
        map.put(MapConversions.SECONDS, 15);
        ZoneOffset zo = MapConversions.toZoneOffset(map, converter);
        assertEquals(ZoneOffset.ofHoursMinutesSeconds(5, 45, 15), zo);
    }

    /* -------------------------------------------------
       Class, URL, URI conversion tests
       ------------------------------------------------- */

    @Test
    public void testToClass_WithValueKey() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.V, String.class);
        Class<?> cls = MapConversions.toClass(map, converter);
        assertEquals(String.class, cls);
    }

    @Test
    public void testToURL_WithString() throws Exception {
        String urlStr = "http://example.com/path";
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.URL_KEY, urlStr);
        URL url = MapConversions.toURL(map, converter);
        assertEquals(new URL(urlStr), url);
    }

    @Test
    public void testToURI_WithString() throws Exception {
        String uriStr = "urn:example:test";
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.URI_KEY, uriStr);
        URI uri = MapConversions.toURI(map, converter);
        assertEquals(new URI(uriStr), uri);
    }

    /* -------------------------------------------------
       Throwable conversion tests
       ------------------------------------------------- */

    @Test
    public void testToThrowable_BasicExceptionWithMessageAndCause() {
        // Build a cause exception map first
        Map<String, Object> causeMap = CompactMap.<String, Object>builder().insertionOrder().build();
        causeMap.put(MapConversions.CLASS, IllegalArgumentException.class.getName());
        causeMap.put(MapConversions.MESSAGE, "inner cause");
        // Main exception map
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.CLASS, RuntimeException.class.getName());
        map.put(MapConversions.MESSAGE, "outer message");
        map.put(MapConversions.CAUSE, IllegalArgumentException.class.getName());
        map.put(MapConversions.CAUSE_MESSAGE, "inner cause");
        // Convert – the utility will instantiate the cause via ClassUtilities.newInstance
        Throwable t = MapConversions.toThrowable(map, converter, RuntimeException.class);
        assertTrue(t instanceof RuntimeException);
        assertEquals("outer message", t.getMessage());
        assertNotNull(t.getCause());
        assertTrue(t.getCause() instanceof IllegalArgumentException);
        assertEquals("inner cause", t.getCause().getMessage());
        // Stack trace should be cleared
        assertEquals(0, t.getStackTrace().length);
    }

    @Test
    public void testToThrowable_WithCustomFields() throws Exception {
        // Define a simple custom exception with an extra public field
        class MyException extends Exception {
            public String extra;
            public MyException(String message) { super(message); }
        }

        // Register the class name so ClassUtilities can find it (it uses the default classloader)
        String className = MyException.class.getName();

        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.CLASS, className);
        map.put(MapConversions.MESSAGE, "my message");
        map.put("extra", "extra field value");

        Throwable t = MapConversions.toThrowable(map, converter, Exception.class);
        assertTrue(t instanceof MyException);
        assertEquals("my message", t.getMessage());
        assertEquals("extra field value", ((MyException) t).extra);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToThrowable_InvalidClass_ShouldThrow() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.CLASS, "non.existent.ClassName");
        MapConversions.toThrowable(map, converter, Exception.class);
    }

    /* -------------------------------------------------
       Primitive wrapper conversion tests (Byte, Short, Integer, Long, Float, Double, Boolean)
       ------------------------------------------------- */

    @Test
    public void testPrimitiveWrappers_FromValueKey() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.V, 42);
        Integer i = MapConversions.toInt(map, converter);
        assertEquals(Integer.valueOf(42), i);

        map.clear();
        map.put(MapConversions.V, (short)7);
        Short s = MapConversions.toShort(map, converter);
        assertEquals(Short.valueOf((short)7), s);

        map.clear();
        map.put(MapConversions.V, (byte)3);
        Byte b = MapConversions.toByte(map, converter);
        assertEquals(Byte.valueOf((byte)3), b);

        map.clear();
        map.put(MapConversions.V, 3.14f);
        Float f = MapConversions.toFloat(map, converter);
        assertEquals(Float.valueOf(3.14f), f);

        map.clear();
        map.put(MapConversions.V, true);
        Boolean bool = MapConversions.toBoolean(map, converter);
        assertTrue(bool);
    }

    /* -------------------------------------------------
       String and StringBuilder/StringBuffer tests
       ------------------------------------------------- */

    @Test
    public void testToString_FromValueKey() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.V, 12345);
        String s = MapConversions.toString(map, converter);
        assertEquals("12345", s);
    }

    @Test
    public void testToStringBuilder_FromValueKey() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.V, "builder");
        StringBuilder sb = MapConversions.toStringBuilder(map, converter);
        assertEquals("builder", sb.toString());
    }

    @Test
    public void testToStringBuffer_FromValueKey() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.V, "buffer");
        StringBuffer sbuf = MapConversions.toStringBuffer(map, converter);
        assertEquals("buffer", sbuf.toString());
    }

    /* -------------------------------------------------
       Atomic types tests
       ------------------------------------------------- */

    @Test
    public void testAtomicTypes_FromValueKey() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.V, 10);
        AtomicInteger ai = MapConversions.toAtomicInteger(map, converter);
        assertEquals(10, ai.get());

        map.clear();
        map.put(MapConversions.V, 123456789L);
        AtomicLong al = MapConversions.toAtomicLong(map, converter);
        assertEquals(123456789L, al.get());

        map.clear();
        map.put(MapConversions.V, true);
        AtomicBoolean ab = MapConversions.toAtomicBoolean(map, converter);
        assertTrue(ab.get());
    }

    /* -------------------------------------------------
       BigDecimal / BigInteger tests
       ------------------------------------------------- */

    @Test
    public void testBigDecimalAndBigInteger_FromValueKey() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();

        map.put(MapConversions.V, "12345.6789");
        BigDecimal bd = MapConversions.toBigDecimal(map, converter);
        assertEquals(new BigDecimal("12345.6789"), bd);

        map.clear();
        map.put(MapConversions.V, "9876543210");
        BigInteger bi = MapConversions.toBigInteger(map, converter);
        assertEquals(new BigInteger("9876543210"), bi);
    }

    /* -------------------------------------------------
       Character conversion test
       ------------------------------------------------- */

    @Test
    public void testToCharacter_FromValueKey() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.V, 'Z');
        Character c = MapConversions.toCharacter(map, converter);
        assertEquals(Character.valueOf('Z'), c);
    }

    /* -------------------------------------------------
       initMap test – ensures _v key is set correctly
       ------------------------------------------------- */

    @Test
    public void testInitMap_SetsVKey() {
        String payload = "payload";
        Map<String, ?> result = MapConversions.initMap(payload, converter);
        assertTrue(result.containsKey(MapConversions.V));
        assertEquals(payload, result.get(MapConversions.V));
    }
}
