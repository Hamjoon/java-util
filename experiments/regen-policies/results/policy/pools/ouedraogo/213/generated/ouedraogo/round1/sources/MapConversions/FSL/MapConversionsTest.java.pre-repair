package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.ReflectionUtils;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URI;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class MapConversionsTest {

    /** Helper to create a fresh Converter with default options. */
    private static Converter newConverter() {
        return new Converter(new ConverterOptions());
    }

    /** Helper to create a map with a single entry (key -> value). */
    private static Map<String, Object> map(String key, Object value) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put(key, value);
        return m;
    }

    /** Helper to create a map with several entries. */
    private static Map<String, Object> map(Object... pairs) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            m.put((String) pairs[i], pairs[i + 1]);
        }
        return m;
    }

    // -------------------------------------------------------------------------
    // Primitive / simple type conversions
    // -------------------------------------------------------------------------

    @Test
    public void testToByte() {
        Converter c = newConverter();
        Map<String, Object> m = map("value", (byte) 7);
        assertEquals(Byte.valueOf((byte) 7), MapConversions.toByte(m, c));
    }

    @Test
    public void testToShort() {
        Converter c = newConverter();
        Map<String, Object> m = map("_v", "123");
        assertEquals(Short.valueOf((short) 123), MapConversions.toShort(m, c));
    }

    @Test
    public void testToInt() {
        Converter c = newConverter();
        Map<String, Object> m = map("value", "42");
        assertEquals(Integer.valueOf(42), MapConversions.toInt(m, c));
    }

    @Test
    public void testToLong() {
        Converter c = newConverter();
        Map<String, Object> m = map("_v", 1234567890123L);
        assertEquals(Long.valueOf(1234567890123L), MapConversions.toLong(m, c));
    }

    @Test
    public void testToFloat() {
        Converter c = newConverter();
        Map<String, Object> m = map("value", "3.14");
        assertEquals(Float.valueOf(3.14f), MapConversions.toFloat(m, c));
    }

    @Test
    public void testToDouble() {
        Converter c = newConverter();
        Map<String, Object> m = map("_v", "2.71828");
        assertEquals(Double.valueOf(2.71828), MapConversions.toDouble(m, c));
    }

    @Test
    public void testToBoolean() {
        Converter c = newConverter();
        Map<String, Object> m = map("value", "true");
        assertEquals(Boolean.TRUE, MapConversions.toBoolean(m, c));
    }

    @Test
    public void testToBigDecimal() {
        Converter c = newConverter();
        Map<String, Object> m = map("_v", "12345.6789");
        assertEquals(new BigDecimal("12345.6789"), MapConversions.toBigDecimal(m, c));
    }

    @Test
    public void testToBigInteger() {
        Converter c = newConverter();
        Map<String, Object> m = map("value", "9876543210");
        assertEquals(new BigInteger("9876543210"), MapConversions.toBigInteger(m, c));
    }

    @Test
    public void testToString() {
        Converter c = newConverter();
        Map<String, Object> m = map("_v", "hello world");
        assertEquals("hello world", MapConversions.toString(m, c));
    }

    @Test
    public void testToStringBuffer() {
        Converter c = newConverter();
        Map<String, Object> m = map("value", "buffer");
        assertEquals(new StringBuffer("buffer").toString(), MapConversions.toStringBuffer(m, c).toString());
    }

    @Test
    public void testToStringBuilder() {
        Converter c = newConverter();
        Map<String, Object> m = map("_v", "builder");
        assertEquals(new StringBuilder("builder").toString(), MapConversions.toStringBuilder(m, c).toString());
    }

    @Test
    public void testToCharacter() {
        Converter c = newConverter();
        Map<String, Object> m = map("value", "Z");
        assertEquals(Character.valueOf('Z'), MapConversions.toCharacter(m, c));
    }

    @Test
    public void testToAtomicInteger() {
        Converter c = newConverter();
        Map<String, Object> m = map("_v", 55);
        assertEquals(new AtomicInteger(55), MapConversions.toAtomicInteger(m, c));
    }

    @Test
    public void testToAtomicLong() {
        Converter c = newConverter();
        Map<String, Object> m = map("value", 999L);
        assertEquals(new AtomicLong(999L), MapConversions.toAtomicLong(m, c));
    }

    @Test
    public void testToAtomicBoolean() {
        Converter c = newConverter();
        Map<String, Object> m = map("_v", true);
        assertEquals(new AtomicBoolean(true), MapConversions.toAtomicBoolean(m, c));
    }

    @Test
    public void testToPattern() {
        Converter c = newConverter();
        Map<String, Object> m = map("value", "\\d+");
        assertEquals(Pattern.compile("\\d+").pattern(), MapConversions.toPattern(m, c).pattern());
    }

    @Test
    public void testToCurrency() {
        Converter c = newConverter();
        Map<String, Object> m = map("_v", "USD");
        assertEquals(Currency.getInstance("USD"), MapConversions.toCurrency(m, c));
    }

    // -------------------------------------------------------------------------
    // Date / time conversions
    // -------------------------------------------------------------------------

    @Test
    public void testToSqlDateFromEpochMillis() {
        Converter c = newConverter();
        long epoch = 1609459200000L; // 2021-01-01T00:00:00Z
        Map<String, Object> m = map("epochMillis", epoch);
        java.sql.Date d = MapConversions.toSqlDate(m, c);
        assertEquals(epoch, d.getTime());
    }

    @Test
    public void testToDateFromValue() {
        Converter c = newConverter();
        Date now = new Date();
        Map<String, Object> m = map("value", now);
        assertEquals(now, MapConversions.toDate(m, c));
    }

    @Test
    public void testToTimestampFromEpochMillis() {
        Converter c = newConverter();
        long epoch = System.currentTimeMillis();
        Map<String, Object> m = map("epochMillis", epoch);
        Timestamp ts = MapConversions.toTimestamp(m, c);
        assertEquals(epoch, ts.getTime());
    }

    @Test
    public void testToTimeZoneById() {
        Converter c = newConverter();
        Map<String, Object> m = map("id", "GMT");
        TimeZone tz = MapConversions.toTimeZone(m, c);
        assertEquals(TimeZone.getTimeZone("GMT").getID(), tz.getID());
    }

    @Test
    public void testToCalendarFromEpochMillis() {
        Converter c = newConverter();
        long epoch = 1622505600000L; // 2021-06-01T00:00:00Z
        Map<String, Object> m = map("epochMillis", epoch);
        Calendar cal = MapConversions.toCalendar(m, c);
        assertEquals(epoch, cal.getTimeInMillis());
    }

    @Test
    public void testToLocale() {
        Converter c = newConverter();
        Map<String, Object> m = map("value", "en_US");
        Locale loc = MapConversions.toLocale(m, c);
        assertEquals(Locale.US, loc);
    }

    @Test
    public void testToLocalDate() {
        Converter c = newConverter();
        Map<String, Object> m = map("value", "2023-03-15");
        LocalDate ld = MapConversions.toLocalDate(m, c);
        assertEquals(LocalDate.of(2023, 3, 15), ld);
    }

    @Test
    public void testToLocalTime() {
        Converter c = newConverter();
        Map<String, Object> m = map("_v", "12:34:56");
        LocalTime lt = MapConversions.toLocalTime(m, c);
        assertEquals(LocalTime.of(12, 34, 56), lt);
    }

    @Test
    public void testToLocalDateTimeFromValue() {
        Converter c = newConverter();
        Map<String, Object> m = map("value", "2023-03-15T12:34:56");
        LocalDateTime ldt = MapConversions.toLocalDateTime(m, c);
        assertEquals(LocalDateTime.of(2023, 3, 15, 12, 34, 56), ldt);
    }

    @Test
    public void testToOffsetTime() {
        Converter c = newConverter();
        Map<String, Object> m = map("_v", "12:34:56+02:00");
        OffsetTime ot = MapConversions.toOffsetTime(m, c);
        assertEquals(OffsetTime.of(12, 34, 56, 0, ZoneOffset.ofHours(2)), ot);
    }

    @Test
    public void testToOffsetDateTime() {
        Converter c = newConverter();
        Map<String, Object> m = map("value", "2023-03-15T12:34:56+02:00");
        OffsetDateTime odt = MapConversions.toOffsetDateTime(m, c);
        assertEquals(OffsetDateTime.of(2023, 3, 15, 12, 34, 56, 0, ZoneOffset.ofHours(2)), odt);
    }

    @Test
    public void testToZonedDateTime() {
        Converter c = newConverter();
        Map<String, Object> m = map("_v", "2023-03-15T12:34:56+02:00[Europe/Paris]");
        ZonedDateTime zdt = MapConversions.toZonedDateTime(m, c);
        assertEquals(ZonedDateTime.of(2023, 3, 15, 12, 34, 56, 0, ZoneId.of("Europe/Paris")), zdt);
    }

    @Test
    public void testToClassFromValue() {
        Converter c = newConverter();
        Map<String, Object> m = map("value", "java.lang.String");
        Class<?> cls = MapConversions.toClass(m, c);
        assertEquals(String.class, cls);
    }

    @Test
    public void testToDuration() {
        Converter c = newConverter();
        Map<String, Object> m = map("_v", "PT20.5S");
        Duration d = MapConversions.toDuration(m, c);
        assertEquals(Duration.ofMillis(20500), d);
    }

    @Test
    public void testToInstantFromEpochMillis() {
        Converter c = newConverter();
        long epoch = 1650000000000L;
        Map<String, Object> m = map("epochMillis", epoch);
        Instant i = MapConversions.toInstant(m, c);
        assertEquals(Instant.ofEpochMilli(epoch), i);
    }

    @Test
    public void testToMonthDay() {
        Converter c = newConverter();
        Map<String, Object> m = map("value", "--12-31");
        MonthDay md = MapConversions.toMonthDay(m, c);
        assertEquals(MonthDay.of(12, 31), md);
    }

    @Test
    public void testToYearMonth() {
        Converter c = newConverter();
        Map<String, Object> m = map("_v", "2025-07");
        YearMonth ym = MapConversions.toYearMonth(m, c);
        assertEquals(YearMonth.of(2025, 7), ym);
    }

    @Test
    public void testToPeriod() {
        Converter c = newConverter();
        Map<String, Object> m = map("value", "P2Y3M5D");
        Period p = MapConversions.toPeriod(m, c);
        assertEquals(Period.of(2, 3, 5), p);
    }

    @Test
    public void testToZoneIdById() {
        Converter c = newConverter();
        Map<String, Object> m = map("id", "Europe/London");
        ZoneId zid = MapConversions.toZoneId(m, c);
        assertEquals(ZoneId.of("Europe/London"), zid);
    }

    @Test
    public void testToZoneOffset() {
        Converter c = newConverter();
        Map<String, Object> m = map("_v", "+05:30");
        ZoneOffset zo = MapConversions.toZoneOffset(m, c);
        assertEquals(ZoneOffset.ofHoursMinutes(5, 30), zo);
    }

    @Test
    public void testToYear() {
        Converter c = newConverter();
        Map<String, Object> m = map("value", "1999");
        Year y = MapConversions.toYear(m, c);
        assertEquals(Year.of(1999), y);
    }

    @Test
    public void testToURL() throws Exception {
        Converter c = newConverter();
        Map<String, Object> m = map("_v", "http://example.com/");
        URL url = MapConversions.toURL(m, c);
        assertEquals(new URL("http://example.com/"), url);
    }

    @Test
    public void testToURI() throws Exception {
        Converter c = newConverter();
        Map<String, Object> m = map("value", "http://example.com/");
        URI uri = MapConversions.toURI(m, c);
        assertEquals(new URI("http://example.com/"), uri);
    }

    // -------------------------------------------------------------------------
    // UUID conversion (both paths)
    // -------------------------------------------------------------------------

    @Test
    public void testToUUIDFromMostAndLeastSigBits() {
        Converter c = newConverter();
        long most = 0x1234567890ABCDEFL;
        long least = 0x0FEDCBA098765432L;
        Map<String, Object> m = map(MapConversions.MOST_SIG_BITS, most, MapConversions.LEAST_SIG_BITS, least);
        UUID uuid = (UUID) MapConversions.toUUID(m, c);
        assertEquals(new UUID(most, least), uuid);
    }

    @Test
    public void testToUUIDFromStringValue() {
        Converter c = newConverter();
        UUID original = UUID.randomUUID();
        Map<String, Object> m = map("value", original.toString());
        UUID uuid = (UUID) MapConversions.toUUID(m, c);
        assertEquals(original, uuid);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToUUIDMissingKeysThrows() {
        Converter c = newConverter();
        Map<String, Object> m = map(); // empty map
        MapConversions.toUUID(m, c);
    }

    // -------------------------------------------------------------------------
    // ByteBuffer conversion
    // -------------------------------------------------------------------------

    @Test
    public void testToByteBufferValidBase64() {
        Converter c = newConverter();
        // "AQID" = bytes {1,2,3}
        Map<String, Object> m = map("value", "AQID");
        ByteBuffer bb = MapConversions.toByteBuffer(m, c);
        assertArrayEquals(new byte[]{1, 2, 3}, bb.array());
    }

    @Test
    public void testToByteBufferMissingValue() {
        Converter c = newConverter();
        Map<String, Object> m = map(); // no value
        try {
            MapConversions.toByteBuffer(m, c);
            fail("Expected IllegalArgumentException for missing value");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Missing or null 'value' or '_v' field"));
        }
    }

    @Test
    public void testToByteBufferNonStringValue() {
        Converter c = newConverter();
        Map<String, Object> m = map("_v", 123);
        try {
            MapConversions.toByteBuffer(m, c);
            fail("Expected IllegalArgumentException for non‑String value");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Value must be a Base64-encoded String"));
        }
    }

    @Test
    public void testToByteBufferInvalidBase64() {
        Converter c = newConverter();
        Map<String, Object> m = map("value", "!!! not base64 !!!");
        try {
            MapConversions.toByteBuffer(m, c);
            fail("Expected IllegalArgumentException for invalid Base64");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Invalid Base64 encoding"));
        }
    }

    // -------------------------------------------------------------------------
    // CharBuffer conversion
    // -------------------------------------------------------------------------

    @Test
    public void testToCharBuffer() {
        Converter c = newConverter();
        Map<String, Object> m = map("_v", "charbuf");
        CharBuffer cb = MapConversions.toCharBuffer(m, c);
        assertEquals("charbuf", cb.toString());
    }

    // -------------------------------------------------------------------------
    // Throwable reconstruction
    // -------------------------------------------------------------------------

    // Simple custom exception with a public mutable field for verification
    public static class MyException extends Exception {
        public String customField;

        public MyException() { super(); }

        public MyException(String message) { super(message); }

        public MyException(String message, Throwable cause) { super(message, cause); }

        public MyException(Throwable cause) { super(cause); }
    }

    @Test
    public void testToThrowableWithCauseAndCustomField() {
        Converter c = newConverter();

        Map<String, Object> map = new LinkedHashMap<>();
        map.put(MapConversions.CLASS, MyException.class.getName());
        map.put(MapConversions.MESSAGE, "main message");
        map.put(MapConversions.CAUSE, IllegalArgumentException.class.getName());
        map.put(MapConversions.CAUSE_MESSAGE, "root cause");
        map.put("customField", "customValue");

        Throwable t = MapConversions.toThrowable(map, c, Exception.class);

        assertTrue(t instanceof MyException);
        assertEquals("main message", t.getMessage());
        assertNotNull(t.getCause());
        assertTrue(t.getCause() instanceof IllegalArgumentException);
        assertEquals("root cause", t.getCause().getMessage());

        // Verify that the custom field was populated
        assertEquals("customValue", ((MyException) t).customField);
    }

    // -------------------------------------------------------------------------
    // initMap and formatKeys (via exception message)
    // -------------------------------------------------------------------------

    @Test
    public void testInitMapCreatesVEntry() {
        Converter c = newConverter();
        String payload = "payload";
        Map<String, ?> result = MapConversions.initMap(payload, c);
        assertEquals(1, result.size());
        assertTrue(result.containsKey(MapConversions.V));
        assertEquals(payload, result.get(MapConversions.V));
    }

    @Test
    public void testFormatKeysAppearsInExceptionMessage() {
        Converter c = newConverter();
        Map<String, Object> empty = map(); // no keys
        try {
            MapConversions.toInt(empty, c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            String msg = e.getMessage();
            // For Integer conversion the keys are VALUE_KEYS = {"value","_v"}
            assertTrue(msg.contains("[value] or [_v]"));
        }
    }

    // -------------------------------------------------------------------------
    // getValue edge cases (indirectly via toString)
    // -------------------------------------------------------------------------

    @Test
    public void testGetValuePrefersFirstNonEmptyString() {
        Converter c = newConverter();
        Map<String, Object> m = map("value", "", "_v", "second");
        // toString uses VALUE_KEYS order; empty string is ignored, so "_v" wins
        assertEquals("second", MapConversions.toString(m, c));
    }

    @Test
    public void testGetValueReturnsNullWhenKeyPresentButValueNull() {
        Converter c = newConverter();
        Map<String, Object> m = map("value", null);
        assertNull(MapConversions.toString(m, c));
    }

    // -------------------------------------------------------------------------
    // Additional sanity check for dispatch when value not present -> exception
    // -------------------------------------------------------------------------

    @Test
    public void testDispatchThrowsWhenNoMatchingKeyForUUID() {
        Converter c = newConverter();
        Map<String, Object> m = map("someOtherKey", "12345");
        try {
            MapConversions.toUUID(m, c);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // Message should contain the formatted key list for UUID conversion
            assertTrue(e.getMessage().contains("[UUID]"));
        }
    }
}
