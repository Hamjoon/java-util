package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.CollectionUtilities;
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

    /** Helper to create a Converter with default options */
    private static Converter newConverter() {
        return new Converter(new ConverterOptions());
    }

    /** ----------------------- BASIC CONVERSION TESTS ----------------------- */

    @Test
    public void testToByte_basic() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.VALUE, (byte) 7);
        Byte result = MapConversions.toByte(map, newConverter());
        assertEquals(Byte.valueOf((byte) 7), result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToByte_missingKey() {
        MapConversions.toByte(Collections.emptyMap(), newConverter());
    }

    @Test
    public void testToShort_basic() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.VALUE, (short) 12);
        Short result = MapConversions.toShort(map, newConverter());
        assertEquals(Short.valueOf((short) 12), result);
    }

    @Test
    public void testToInt_basic() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.VALUE, 42);
        Integer result = MapConversions.toInt(map, newConverter());
        assertEquals(Integer.valueOf(42), result);
    }

    @Test
    public void testToLong_basic() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.VALUE, 123456789L);
        Long result = MapConversions.toLong(map, newConverter());
        assertEquals(Long.valueOf(123456789L), result);
    }

    @Test
    public void testToFloat_basic() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.VALUE, 3.14f);
        Float result = MapConversions.toFloat(map, newConverter());
        assertEquals(Float.valueOf(3.14f), result);
    }

    @Test
    public void testToDouble_basic() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.VALUE, 2.71828);
        Double result = MapConversions.toDouble(map, newConverter());
        assertEquals(Double.valueOf(2.71828), result);
    }

    @Test
    public void testToBoolean_basic() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.VALUE, true);
        Boolean result = MapConversions.toBoolean(map, newConverter());
        assertTrue(result);
    }

    @Test
    public void testToBigDecimal_basic() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.VALUE, new BigDecimal("123.45"));
        BigDecimal result = MapConversions.toBigDecimal(map, newConverter());
        assertEquals(new BigDecimal("123.45"), result);
    }

    @Test
    public void testToBigInteger_basic() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.VALUE, new BigInteger("987654321"));
        BigInteger result = MapConversions.toBigInteger(map, newConverter());
        assertEquals(new BigInteger("987654321"), result);
    }

    @Test
    public void testToString_basic() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.VALUE, "hello");
        String result = MapConversions.toString(map, newConverter());
        assertEquals("hello", result);
    }

    @Test
    public void testToStringBuilder_basic() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.VALUE, "builder");
        StringBuilder result = MapConversions.toStringBuilder(map, newConverter());
        assertEquals("builder", result.toString());
    }

    @Test
    public void testToStringBuffer_basic() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.VALUE, "buffer");
        StringBuffer result = MapConversions.toStringBuffer(map, newConverter());
        assertEquals("buffer", result.toString());
    }

    @Test
    public void testToCharacter_basic() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.VALUE, 'c');
        Character result = MapConversions.toCharacter(map, newConverter());
        assertEquals(Character.valueOf('c'), result);
    }

    @Test
    public void testToAtomicInteger_basic() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.VALUE, 99);
        AtomicInteger result = MapConversions.toAtomicInteger(map, newConverter());
        assertEquals(99, result.get());
    }

    @Test
    public void testToAtomicLong_basic() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.VALUE, 123L);
        AtomicLong result = MapConversions.toAtomicLong(map, newConverter());
        assertEquals(123L, result.get());
    }

    @Test
    public void testToAtomicBoolean_basic() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.VALUE, false);
        AtomicBoolean result = MapConversions.toAtomicBoolean(map, newConverter());
        assertFalse(result.get());
    }

    /** ----------------------- UUID CONVERSIONS ----------------------- */

    @Test
    public void testToUUID_usingUuidString() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        UUID uuid = UUID.randomUUID();
        map.put(MapConversions.UUID, uuid.toString());
        UUID result = (UUID) MapConversions.toUUID(map, newConverter());
        assertEquals(uuid, result);
    }

    @Test
    public void testToUUID_usingMostAndLeastSigBits() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        long most = 0x1234567890ABCDEFL;
        long least = 0x0FEDCBA098765432L;
        map.put(MapConversions.MOST_SIG_BITS, most);
        map.put(MapConversions.LEAST_SIG_BITS, least);
        UUID result = (UUID) MapConversions.toUUID(map, newConverter());
        assertEquals(new UUID(most, least), result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToUUID_missingAllKeys() {
        MapConversions.toUUID(Collections.emptyMap(), newConverter());
    }

    /** ----------------------- DATE/TIME CONVERSIONS ----------------------- */

    @Test
    public void testToDate_fromEpochMillis() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        long now = System.currentTimeMillis();
        map.put(MapConversions.EPOCH_MILLIS, now);
        Date result = MapConversions.toDate(map, newConverter());
        assertEquals(now, result.getTime());
    }

    @Test
    public void testToSqlDate_fromEpochMillis() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        long now = System.currentTimeMillis();
        map.put(MapConversions.EPOCH_MILLIS, now);
        java.sql.Date result = MapConversions.toSqlDate(map, newConverter());
        assertEquals(now, result.getTime());
    }

    @Test
    public void testToTimestamp_epochMillisWithNanos() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        long epoch = 1609459200000L; // 2021-01-01T00:00:00Z
        int nanos = 123456789;
        map.put(MapConversions.EPOCH_MILLIS, epoch);
        map.put(MapConversions.NANOS, nanos);
        Timestamp ts = MapConversions.toTimestamp(map, newConverter());
        assertEquals(epoch, ts.getTime());
        assertEquals(nanos, ts.getNanos());
    }

    @Test
    public void testToTimestamp_timeNumber() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        long epoch = 1620000000000L;
        map.put(MapConversions.TIME, epoch);
        Timestamp ts = MapConversions.toTimestamp(map, newConverter());
        assertEquals(epoch, ts.getTime());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToTimestamp_missingAll() {
        MapConversions.toTimestamp(Collections.emptyMap(), newConverter());
    }

    @Test
    public void testToCalendar_fromEpochMillis() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        long epoch = 1650000000000L;
        map.put(MapConversions.EPOCH_MILLIS, epoch);
        Calendar cal = MapConversions.toCalendar(map, newConverter());
        assertEquals(epoch, cal.getTimeInMillis());
    }

    @Test
    public void testToCalendar_fromDateAndTimeAndZone() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.DATE, LocalDate.of(2022, 3, 14));
        map.put(MapConversions.TIME, LocalTime.of(15, 9, 26));
        map.put(MapConversions.ZONE, ZoneId.of("UTC"));
        Calendar cal = MapConversions.toCalendar(map, newConverter());
        ZonedDateTime expected = ZonedDateTime.of(LocalDate.of(2022, 3, 14),
                LocalTime.of(15, 9, 26), ZoneId.of("UTC"));
        assertEquals(expected.toInstant().toEpochMilli(), cal.getTimeInMillis());
    }

    /** ----------------------- LOCAL DATE/TIME ----------------------- */

    @Test
    public void testToLocalDate_fromComponents() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.YEAR, 2020);
        map.put(MapConversions.MONTH, 2);
        map.put(MapConversions.DAY, 29);
        LocalDate ld = MapConversions.toLocalDate(map, newConverter());
        assertEquals(LocalDate.of(2020, 2, 29), ld);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalDate_missingComponent() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.YEAR, 2021);
        map.put(MapConversions.MONTH, 12);
        // missing DAY
        MapConversions.toLocalDate(map, newConverter());
    }

    @Test
    public void testToLocalTime_fromComponents() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.HOUR, 10);
        map.put(MapConversions.MINUTE, 15);
        map.put(MapConversions.SECOND, 30);
        map.put(MapConversions.NANOS, 500);
        LocalTime lt = MapConversions.toLocalTime(map, newConverter());
        assertEquals(LocalTime.of(10, 15, 30, 500), lt);
    }

    @Test
    public void testToOffsetTime_withOffset() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.HOUR, 9);
        map.put(MapConversions.MINUTE, 45);
        map.put(MapConversions.SECOND, 0);
        map.put(MapConversions.NANOS, 0);
        map.put(MapConversions.OFFSET_HOUR, -5);
        map.put(MapConversions.OFFSET_MINUTE, 0);
        OffsetTime ot = MapConversions.toOffsetTime(map, newConverter());
        assertEquals(OffsetTime.of(9, 45, 0, 0, ZoneOffset.ofHours(-5)), ot);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToOffsetTime_invalidOffset() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.HOUR, 12);
        map.put(MapConversions.MINUTE, 0);
        map.put(MapConversions.OFFSET_HOUR, 25); // invalid hour offset
        map.put(MapConversions.OFFSET_MINUTE, 0);
        MapConversions.toOffsetTime(map, newConverter());
    }

    @Test
    public void testToOffsetDateTime_withDateTimeAndOffset() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.DATE, LocalDate.of(2021, 12, 31));
        map.put(MapConversions.TIME, LocalTime.of(23, 59, 59));
        map.put(MapConversions.OFFSET, ZoneOffset.ofHoursMinutes(2, 30));
        OffsetDateTime odt = MapConversions.toOffsetDateTime(map, newConverter());
        assertEquals(OffsetDateTime.of(2021, 12, 31, 23, 59, 59, 0,
                ZoneOffset.ofHoursMinutes(2, 30)), odt);
    }

    @Test
    public void testToZonedDateTime_fromEpochMillis() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        long epoch = 1672531200000L; // 2023-01-01T00:00:00Z
        map.put(MapConversions.EPOCH_MILLIS, epoch);
        ZonedDateTime zdt = MapConversions.toZonedDateTime(map, newConverter());
        assertEquals(ZonedDateTime.ofInstant(Instant.ofEpochMilli(epoch), ZoneId.systemDefault()), zdt);
    }

    /** ----------------------- PERIOD/DURATION ----------------------- */

    @Test
    public void testToPeriod_fromComponents() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.YEARS, 2);
        map.put(MapConversions.MONTHS, 3);
        map.put(MapConversions.DAYS, 10);
        Period p = MapConversions.toPeriod(map, newConverter());
        assertEquals(Period.of(2, 3, 10), p);
    }

    @Test
    public void testToPeriod_usingValueKey() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.VALUE, "P1Y2M3D");
        Period p = MapConversions.toPeriod(map, newConverter());
        assertEquals(Period.of(1, 2, 3), p);
    }

    @Test
    public void testToDuration_fromSecondsAndNanos() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.SECONDS, 5L);
        map.put(MapConversions.NANOS, 250);
        Duration d = MapConversions.toDuration(map, newConverter());
        assertEquals(Duration.ofSeconds(5, 250), d);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToDuration_missingSeconds() {
        MapConversions.toDuration(Collections.emptyMap(), newConverter());
    }

    /** ----------------------- LOCALE ----------------------- */

    @Test
    public void testToLocale_full() {
        Map<String, String> map = CompactMap.<String, String>builder().insertionOrder().build();
        map.put(MapConversions.LANGUAGE, "en");
        map.put(MapConversions.COUNTRY, "GB");
        map.put(MapConversions.SCRIPT, "Latn");
        map.put(MapConversions.VARIANT, "POSIX");
        Locale locale = MapConversions.toLocale(map, newConverter());
        assertEquals(Locale.forLanguageTag("en-GB-Latn-POSIX"), locale);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocale_missingLanguage() {
        Map<String, String> map = CompactMap.<String, String>builder().insertionOrder().build();
        map.put(MapConversions.COUNTRY, "US");
        MapConversions.toLocale(map, newConverter());
    }

    /** ----------------------- ZONE ID / OFFSET ----------------------- */

    @Test
    public void testToZoneId_byZoneKey() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.ZONE, "Europe/Paris");
        ZoneId zid = MapConversions.toZoneId(map, newConverter());
        assertEquals(ZoneId.of("Europe/Paris"), zid);
    }

    @Test
    public void testToZoneId_byIdKey() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.ID, "America/New_York");
        ZoneId zid = MapConversions.toZoneId(map, newConverter());
        assertEquals(ZoneId.of("America/New_York"), zid);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToZoneId_missingKeys() {
        MapConversions.toZoneId(Collections.emptyMap(), newConverter());
    }

    @Test
    public void testToZoneOffset_full() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.HOURS, -3);
        map.put(MapConversions.MINUTES, 45);
        map.put(MapConversions.SECONDS, 15);
        ZoneOffset offset = MapConversions.toZoneOffset(map, newConverter());
        assertEquals(ZoneOffset.ofHoursMinutesSeconds(-3, 45, 15), offset);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToZoneOffset_missingHours() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.MINUTES, 30);
        MapConversions.toZoneOffset(map, newConverter());
    }

    /** ----------------------- URL & URI ----------------------- */

    @Test
    public void testToURL_basic() throws Exception {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        String urlStr = "http://example.com";
        map.put(MapConversions.URL_KEY, urlStr);
        URL url = MapConversions.toURL(map, newConverter());
        assertEquals(new URL(urlStr), url);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToURL_missingKey() {
        MapConversions.toURL(Collections.emptyMap(), newConverter());
    }

    @Test
    public void testToURI_basic() throws Exception {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        String uriStr = "http://example.com/path";
        map.put(MapConversions.URI_KEY, uriStr);
        URI uri = MapConversions.toURI(map, newConverter());
        assertEquals(new URI(uriStr), uri);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToURI_missingKey() {
        MapConversions.toURI(Collections.emptyMap(), newConverter());
    }

    /** ----------------------- THROWABLE ----------------------- */

    @Test
    public void testToThrowable_withCauseAndMessage() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.CLASS, "java.lang.Exception");
        map.put(MapConversions.MESSAGE, "main exception");
        map.put(MapConversions.CAUSE, "java.lang.IllegalArgumentException");
        map.put(MapConversions.CAUSE_MESSAGE, "root cause");
        Throwable t = MapConversions.toThrowable(map, newConverter(), Exception.class);
        assertTrue(t instanceof Exception);
        assertEquals("main exception", t.getMessage());
        assertNotNull(t.getCause());
        assertTrue(t.getCause() instanceof IllegalArgumentException);
        assertEquals("root cause", t.getCause().getMessage());
        // stack trace should be cleared
        assertEquals(0, t.getStackTrace().length);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToThrowable_invalidClassName() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.CLASS, "non.existent.ClassName");
        MapConversions.toThrowable(map, newConverter(), Exception.class);
    }

    /** ----------------------- MONTHDAY & YEARMONTH ----------------------- */

    @Test
    public void testToMonthDay_full() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.MONTH, 2);
        map.put(MapConversions.DAY, 29);
        MonthDay md = MapConversions.toMonthDay(map, newConverter());
        assertEquals(MonthDay.of(2, 29), md);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToMonthDay_missingDay() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.MONTH, 5);
        MapConversions.toMonthDay(map, newConverter());
    }

    @Test
    public void testToYearMonth_full() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.YEAR, 2024);
        map.put(MapConversions.MONTH, 11);
        YearMonth ym = MapConversions.toYearMonth(map, newConverter());
        assertEquals(YearMonth.of(2024, 11), ym);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToYearMonth_missingMonth() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.YEAR, 2022);
        MapConversions.toYearMonth(map, newConverter());
    }

    /** ----------------------- YEAR ----------------------- */

    @Test
    public void testToYear_basic() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.YEAR, 1999);
        Year y = MapConversions.toYear(map, newConverter());
        assertEquals(Year.of(1999), y);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToYear_missingYear() {
        MapConversions.toYear(Collections.emptyMap(), newConverter());
    }

    /** ----------------------- CLASS ----------------------- */

    @Test
    public void testToClass_basic() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.VALUE, "java.lang.String");
        Class<?> cls = MapConversions.toClass(map, newConverter());
        assertEquals(String.class, cls);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToClass_invalidClass() {
        Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
        map.put(MapConversions.VALUE, "non.existent.Class");
        MapConversions.toClass(map, newConverter());
    }

    /** ----------------------- INIT MAP ----------------------- */

    @Test
    public void testInitMap() {
        Object payload = "someValue";
        Map<String, ?> result = MapConversions.initMap(payload, newConverter());
        assertTrue(result.containsKey(MapConversions.V));
        assertEquals(payload, result.get(MapConversions.V));
    }

    /** ----------------------- PRIVATE HELPER FROM MAP (ERROR MESSAGE) ----------------------- */

    @Test
    public void testFromMap_errorMessageContainsMissingKeys() {
        // Access via reflection because fromMap is private
        try {
            java.lang.reflect.Method m = MapConversions.class.getDeclaredMethod("fromMap", Object.class, Converter.class, Class.class, String[][].class);
            m.setAccessible(true);
            Map<String, Object> map = CompactMap.<String, Object>builder().insertionOrder().build();
            m.invoke(null, map, newConverter(), Integer.class, new String[][]{{"foo", "bar"}});
            fail("Expected IllegalArgumentException");
        } catch (Exception e) {
            Throwable cause = e.getCause();
            assertTrue(cause instanceof IllegalArgumentException);
            assertTrue(cause.getMessage().contains("foo"));
            assertTrue(cause.getMessage().contains("bar"));
        }
    }
}
