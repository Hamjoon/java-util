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

import static org.junit.Assert.*;

public class MapConversionsTest {

    /** Helper to obtain a default Converter instance (no special options needed). */
    private static Converter newConverter() {
        return new Converter(new ConverterOptions());
    }

    /** --------------------------------------------------------------------- *
     *  BASIC POSITIVE TESTS – each conversion method is exercised with the   *
     *  simplest valid map (a single “value” key).                           *
     *  --------------------------------------------------------------------- */
    @Test
    public void testToByte() {
        Map<String, Object> map = Collections.singletonMap("value", (byte) 7);
        Byte result = MapConversions.toByte(map, newConverter());
        assertEquals(Byte.valueOf((byte) 7), result);
    }

    @Test
    public void testToShort() {
        Map<String, Object> map = Collections.singletonMap("value", (short) 12);
        Short result = MapConversions.toShort(map, newConverter());
        assertEquals(Short.valueOf((short) 12), result);
    }

    @Test
    public void testToInt() {
        Map<String, Object> map = Collections.singletonMap("value", 42);
        Integer result = MapConversions.toInt(map, newConverter());
        assertEquals(Integer.valueOf(42), result);
    }

    @Test
    public void testToLong() {
        Map<String, Object> map = Collections.singletonMap("value", 123L);
        Long result = MapConversions.toLong(map, newConverter());
        assertEquals(Long.valueOf(123L), result);
    }

    @Test
    public void testToFloat() {
        Map<String, Object> map = Collections.singletonMap("value", 3.14f);
        Float result = MapConversions.toFloat(map, newConverter());
        assertEquals(Float.valueOf(3.14f), result);
    }

    @Test
    public void testToDouble() {
        Map<String, Object> map = Collections.singletonMap("value", 2.718);
        Double result = MapConversions.toDouble(map, newConverter());
        assertEquals(Double.valueOf(2.718), result);
    }

    @Test
    public void testToBoolean() {
        Map<String, Object> map = Collections.singletonMap("value", true);
        Boolean result = MapConversions.toBoolean(map, newConverter());
        assertTrue(result);
    }

    @Test
    public void testToBigDecimal() {
        Map<String, Object> map = Collections.singletonMap("value", new BigDecimal("10.5"));
        BigDecimal result = MapConversions.toBigDecimal(map, newConverter());
        assertEquals(new BigDecimal("10.5"), result);
    }

    @Test
    public void testToBigInteger() {
        Map<String, Object> map = Collections.singletonMap("value", new BigInteger("123456"));
        BigInteger result = MapConversions.toBigInteger(map, newConverter());
        assertEquals(new BigInteger("123456"), result);
    }

    @Test
    public void testToString() {
        Map<String, Object> map = Collections.singletonMap("value", "hello");
        String result = MapConversions.toString(map, newConverter());
        assertEquals("hello", result);
    }

    @Test
    public void testToStringBuffer() {
        Map<String, Object> map = Collections.singletonMap("value", "buf");
        StringBuffer result = MapConversions.toStringBuffer(map, newConverter());
        assertEquals(new StringBuffer("buf").toString(), result.toString());
    }

    @Test
    public void testToStringBuilder() {
        Map<String, Object> map = Collections.singletonMap("value", "builder");
        StringBuilder result = MapConversions.toStringBuilder(map, newConverter());
        assertEquals(new StringBuilder("builder").toString(), result.toString());
    }

    @Test
    public void testToCharacter() {
        Map<String, Object> map = Collections.singletonMap("value", 'x');
        Character result = MapConversions.toCharacter(map, newConverter());
        assertEquals(Character.valueOf('x'), result);
    }

    @Test
    public void testToAtomicInteger() {
        Map<String, Object> map = Collections.singletonMap("value", 5);
        AtomicInteger result = MapConversions.toAtomicInteger(map, newConverter());
        assertEquals(5, result.get());
    }

    @Test
    public void testToAtomicLong() {
        Map<String, Object> map = Collections.singletonMap("value", 9L);
        AtomicLong result = MapConversions.toAtomicLong(map, newConverter());
        assertEquals(9L, result.get());
    }

    @Test
    public void testToAtomicBoolean() {
        Map<String, Object> map = Collections.singletonMap("value", true);
        AtomicBoolean result = MapConversions.toAtomicBoolean(map, newConverter());
        assertTrue(result.get());
    }

    @Test
    public void testToPattern() {
        Map<String, Object> map = Collections.singletonMap("value", "\\d+");
        Pattern result = MapConversions.toPattern(map, newConverter());
        assertTrue(result.matcher("123").matches());
    }

    @Test
    public void testToCurrency() {
        Map<String, Object> map = Collections.singletonMap("value", "USD");
        Currency result = MapConversions.toCurrency(map, newConverter());
        assertEquals(Currency.getInstance("USD"), result);
    }

    @Test
    public void testToSqlDate() {
        long millis = System.currentTimeMillis();
        Map<String, Object> map = Collections.singletonMap("epochMillis", millis);
        java.sql.Date result = MapConversions.toSqlDate(map, newConverter());
        assertEquals(millis, result.getTime());
    }

    @Test
    public void testToDate() {
        long millis = System.currentTimeMillis();
        Map<String, Object> map = Collections.singletonMap("epochMillis", millis);
        Date result = MapConversions.toDate(map, newConverter());
        assertEquals(millis, result.getTime());
    }

    @Test
    public void testToTimestamp() {
        long millis = System.currentTimeMillis();
        Map<String, Object> map = Collections.singletonMap("epochMillis", millis);
        Timestamp result = MapConversions.toTimestamp(map, newConverter());
        assertEquals(millis, result.getTime());
    }

    @Test
    public void testToTimeZone() {
        Map<String, Object> map = Collections.singletonMap("ID", "UTC");
        TimeZone result = MapConversions.toTimeZone(map, newConverter());
        assertEquals(TimeZone.getTimeZone("UTC"), result);
    }

    @Test
    public void testToCalendar() {
        long millis = System.currentTimeMillis();
        Map<String, Object> map = Collections.singletonMap("epochMillis", millis);
        Calendar result = MapConversions.toCalendar(map, newConverter());
        assertEquals(millis, result.getTimeInMillis());
    }

    @Test
    public void testToLocale() {
        Map<String, Object> map = Collections.singletonMap("value", "en_US");
        Locale result = MapConversions.toLocale(map, newConverter());
        assertEquals(Locale.US, result);
    }

    @Test
    public void testToLocalDate() {
        LocalDate today = LocalDate.now();
        Map<String, Object> map = Collections.singletonMap("value", today.toString());
        LocalDate result = MapConversions.toLocalDate(map, newConverter());
        assertEquals(today, result);
    }

    @Test
    public void testToLocalTime() {
        LocalTime now = LocalTime.now().withNano(0); // truncate nanos for easier compare
        Map<String, Object> map = Collections.singletonMap("value", now.toString());
        LocalTime result = MapConversions.toLocalTime(map, newConverter());
        assertEquals(now, result);
    }

    @Test
    public void testToLocalDateTime() {
        LocalDateTime ldt = LocalDateTime.now().withNano(0);
        Map<String, Object> map = Collections.singletonMap("value", ldt.toString());
        LocalDateTime result = MapConversions.toLocalDateTime(map, newConverter());
        assertEquals(ldt, result);
    }

    @Test
    public void testToOffsetTime() {
        OffsetTime ot = OffsetTime.now().withNano(0);
        Map<String, Object> map = Collections.singletonMap("value", ot.toString());
        OffsetTime result = MapConversions.toOffsetTime(map, newConverter());
        assertEquals(ot, result);
    }

    @Test
    public void testToOffsetDateTime() {
        OffsetDateTime odt = OffsetDateTime.now().withNano(0);
        Map<String, Object> map = Collections.singletonMap("value", odt.toString());
        OffsetDateTime result = MapConversions.toOffsetDateTime(map, newConverter());
        assertEquals(odt, result);
    }

    @Test
    public void testToZonedDateTime() {
        ZonedDateTime zdt = ZonedDateTime.now().withNano(0);
        Map<String, Object> map = Collections.singletonMap("value", zdt.toString());
        ZonedDateTime result = MapConversions.toZonedDateTime(map, newConverter());
        assertEquals(zdt, result);
    }

    @Test
    public void testToClass() {
        Map<String, Object> map = Collections.singletonMap("value", "java.lang.String");
        Class<?> result = MapConversions.toClass(map, newConverter());
        assertEquals(String.class, result);
    }

    @Test
    public void testToDuration() {
        Duration dur = Duration.ofHours(2);
        Map<String, Object> map = Collections.singletonMap("value", dur.toString());
        Duration result = MapConversions.toDuration(map, newConverter());
        assertEquals(dur, result);
    }

    @Test
    public void testToInstant() {
        Instant instant = Instant.now();
        Map<String, Object> map = Collections.singletonMap("value", instant.toString());
        Instant result = MapConversions.toInstant(map, newConverter());
        assertEquals(instant, result);
    }

    @Test
    public void testToMonthDay() {
        MonthDay md = MonthDay.of(5, 20);
        Map<String, Object> map = Collections.singletonMap("value", md.toString());
        MonthDay result = MapConversions.toMonthDay(map, newConverter());
        assertEquals(md, result);
    }

    @Test
    public void testToYearMonth() {
        YearMonth ym = YearMonth.of(2023, 12);
        Map<String, Object> map = Collections.singletonMap("value", ym.toString());
        YearMonth result = MapConversions.toYearMonth(map, newConverter());
        assertEquals(ym, result);
    }

    @Test
    public void testToPeriod() {
        Period p = Period.of(1, 2, 3);
        Map<String, Object> map = Collections.singletonMap("value", p.toString());
        Period result = MapConversions.toPeriod(map, newConverter());
        assertEquals(p, result);
    }

    @Test
    public void testToZoneId() {
        Map<String, Object> map = Collections.singletonMap("ID", "Europe/Paris");
        ZoneId result = MapConversions.toZoneId(map, newConverter());
        assertEquals(ZoneId.of("Europe/Paris"), result);
    }

    @Test
    public void testToZoneOffset() {
        Map<String, Object> map = Collections.singletonMap("value", "+02:00");
        ZoneOffset result = MapConversions.toZoneOffset(map, newConverter());
        assertEquals(ZoneOffset.ofHours(2), result);
    }

    @Test
    public void testToYear() {
        Map<String, Object> map = Collections.singletonMap("value", "2025");
        Year result = MapConversions.toYear(map, newConverter());
        assertEquals(Year.of(2025), result);
    }

    @Test
    public void testToURL() throws Exception {
        URL url = new URL("http://example.com");
        Map<String, Object> map = Collections.singletonMap("value", url.toString());
        URL result = MapConversions.toURL(map, newConverter());
        assertEquals(url, result);
    }

    @Test
    public void testToURI() throws Exception {
        URI uri = new URI("urn:test");
        Map<String, Object> map = Collections.singletonMap("value", uri.toString());
        URI result = MapConversions.toURI(map, newConverter());
        assertEquals(uri, result);
    }

    @Test
    public void testToByteBuffer() {
        String base64 = Base64.getEncoder().encodeToString("hello".getBytes());
        Map<String, Object> map = Collections.singletonMap("value", base64);
        ByteBuffer buffer = MapConversions.toByteBuffer(map, newConverter());
        byte[] bytes = new byte[buffer.remaining()];
        buffer.get(bytes);
        assertArrayEquals("hello".getBytes(), bytes);
    }

    @Test
    public void testToCharBuffer() {
        Map<String, Object> map = Collections.singletonMap("value", "abc");
        CharBuffer result = MapConversions.toCharBuffer(map, newConverter());
        assertEquals("abc", result.toString());
    }

    @Test
    public void testToThrowable() {
        // Build a map that represents an IllegalArgumentException with a cause
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("class", IllegalArgumentException.class.getName());
        map.put("message", "top level");
        map.put("cause", NullPointerException.class.getName());
        map.put("causeMessage", "null cause");

        Throwable t = MapConversions.toThrowable(map, newConverter(), RuntimeException.class);
        assertTrue(t instanceof IllegalArgumentException);
        assertEquals("top level", t.getMessage());
        assertNotNull(t.getCause());
        assertTrue(t.getCause() instanceof NullPointerException);
        assertEquals("null cause", t.getCause().getMessage());
    }

    @Test
    public void testInitMap() {
        Map<String, ?> result = MapConversions.initMap("payload", newConverter());
        assertTrue(result.containsKey("_v"));
        assertEquals("payload", result.get("_v"));
    }

    /** --------------------------------------------------------------------- *
     *  EDGE CASES & EXCEPTION TESTS                                           *
     *  --------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testMissingValueKeyThrows() {
        // No "value" nor "_v" entry – dispatch will invoke fromMap and throw
        Map<String, Object> empty = Collections.emptyMap();
        MapConversions.toInt(empty, newConverter());
    }

    @Test
    public void testFormatKeysVariousLengths() throws Exception {
        // Use reflection to access the private static method formatKeys
        java.lang.reflect.Method fmt = MapConversions.class.getDeclaredMethod("formatKeys", String[].class);
        fmt.setAccessible(true);

        assertEquals("", fmt.invoke(null, (Object) new String[0]));

        assertEquals("[one]", fmt.invoke(null, (Object) new String[]{"one"}));

        assertEquals("[one] or [two]", fmt.invoke(null, (Object) new String[]{"one", "two"}));

        assertEquals("[one], [two], or [three]",
                fmt.invoke(null, (Object) new String[]{"one", "two", "three"}));
    }

    @Test
    public void testGetValuePrefersFirstNonEmpty() throws Exception {
        java.lang.reflect.Method gv = MapConversions.class.getDeclaredMethod("getValue", Map.class, String[].class);
        gv.setAccessible(true);

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("a", "");           // empty string – not chosen, but key recorded
        map.put("b", "valueB");
        map.put("c", "valueC");

        String[] keys = {"a", "b", "c"};
        Object result = gv.invoke(null, map, keys);
        assertEquals("valueB", result);
    }

    @Test
    public void testGetValueReturnsEmptyWhenAllEmptyButKeyPresent() throws Exception {
        java.lang.reflect.Method gv = MapConversions.class.getDeclaredMethod("getValue", Map.class, String[].class);
        gv.setAccessible(true);

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("x", "");   // empty string, hasContent == false
        String[] keys = {"x"};
        Object result = gv.invoke(null, map, keys);
        // hadKey will be set, so the empty string is returned
        assertEquals("", result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToByteBufferMissingValueThrows() {
        Map<String, Object> map = new HashMap<>(); // no value key at all
        MapConversions.toByteBuffer(map, newConverter());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToByteBufferNonStringValueThrows() {
        Map<String, Object> map = Collections.singletonMap("value", 12345);
        MapConversions.toByteBuffer(map, newConverter());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToByteBufferInvalidBase64Throws() {
        Map<String, Object> map = Collections.singletonMap("value", "not@@base64!!");
        MapConversions.toByteBuffer(map, newConverter());
    }

    @Test
    public void testToUUIDWithMostAndLeastSigBits() {
        Map<String, Object> map = new HashMap<>();
        map.put("mostSigBits", 0x0123456789ABCDEFL);
        map.put("leastSigBits", 0xFEDCBA9876543210L);
        Object result = MapConversions.toUUID(map, newConverter());
        assertTrue(result instanceof UUID);
        UUID uuid = (UUID) result;
        assertEquals(0x0123456789ABCDEFL, uuid.getMostSignificantBits());
        assertEquals(0xFEDCBA9876543210L, uuid.getLeastSignificantBits());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToUUIDDispatchFailure() {
        // No UUID, no value, no most/least bits – should trigger fromMap
        Map<String, Object> empty = Collections.emptyMap();
        MapConversions.toUUID(empty, newConverter());
    }

    /** --------------------------------------------------------------------- *
     *  PRIVATE METHOD INVOCATION – fromMap is exercised indirectly via   *
     *  a conversion that lacks required keys.                               *
     *  --------------------------------------------------------------------- */
    @Test
    public void testFromMapMessageContainsAllKeys() {
        try {
            Map<String, Object> empty = Collections.emptyMap();
            MapConversions.toByte(empty, newConverter());
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // The message must list the possible keys: [value] or [_v]
            assertTrue(e.getMessage().contains("[value] or [_v]"));
        }
    }
}
