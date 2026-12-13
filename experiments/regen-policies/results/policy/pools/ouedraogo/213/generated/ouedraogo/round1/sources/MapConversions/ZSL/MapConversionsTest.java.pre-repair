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

    private final Converter converter = new Converter(new ConverterOptions());

    /* ---------------------------------------------------------------------- */
    /* Helper utilities                                                      */
    /* ---------------------------------------------------------------------- */

    private static Map<String, Object> map(Object key, Object value) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put(String.valueOf(key), value);
        return m;
    }

    private static Map<String, Object> map(String k1, Object v1, String k2, Object v2) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put(k1, v1);
        m.put(k2, v2);
        return m;
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for primitive / simple conversions                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testByteConversion_ValueKey() {
        Map<String, Object> m = map(MapConversions.VALUE, (byte) 12);
        assertEquals(Byte.valueOf((byte) 12), MapConversions.toByte(m, converter));
    }

    @Test
    public void testByteConversion_AltKey() {
        Map<String, Object> m = map(MapConversions.V, (byte) -5);
        assertEquals(Byte.valueOf((byte) -5), MapConversions.toByte(m, converter));
    }

    @Test
    public void testShortConversion() {
        Map<String, Object> m = map(MapConversions.VALUE, (short) 1234);
        assertEquals(Short.valueOf((short) 1234), MapConversions.toShort(m, converter));
    }

    @Test
    public void testIntegerConversion() {
        Map<String, Object> m = map(MapConversions.VALUE, 42);
        assertEquals(Integer.valueOf(42), MapConversions.toInt(m, converter));
    }

    @Test
    public void testLongConversion() {
        Map<String, Object> m = map(MapConversions.VALUE, 123456789L);
        assertEquals(Long.valueOf(123456789L), MapConversions.toLong(m, converter));
    }

    @Test
    public void testFloatConversion() {
        Map<String, Object> m = map(MapConversions.VALUE, 3.14f);
        assertEquals(Float.valueOf(3.14f), MapConversions.toFloat(m, converter));
    }

    @Test
    public void testDoubleConversion() {
        Map<String, Object> m = map(MapConversions.VALUE, 2.71828);
        assertEquals(Double.valueOf(2.71828), MapConversions.toDouble(m, converter));
    }

    @Test
    public void testBooleanConversion() {
        Map<String, Object> m = map(MapConversions.VALUE, true);
        assertEquals(Boolean.TRUE, MapConversions.toBoolean(m, converter));
    }

    @Test
    public void testBigDecimalConversion() {
        BigDecimal bd = new BigDecimal("12345.6789");
        Map<String, Object> m = map(MapConversions.VALUE, bd);
        assertEquals(bd, MapConversions.toBigDecimal(m, converter));
    }

    @Test
    public void testBigIntegerConversion() {
        BigInteger bi = new BigInteger("9876543210");
        Map<String, Object> m = map(MapConversions.VALUE, bi);
        assertEquals(bi, MapConversions.toBigInteger(m, converter));
    }

    @Test
    public void testStringConversion() {
        Map<String, Object> m = map(MapConversions.VALUE, "hello world");
        assertEquals("hello world", MapConversions.toString(m, converter));
    }

    @Test
    public void testStringBufferConversion() {
        StringBuffer sb = new StringBuffer("buf");
        Map<String, Object> m = map(MapConversions.VALUE, sb);
        assertEquals(sb, MapConversions.toStringBuffer(m, converter));
    }

    @Test
    public void testStringBuilderConversion() {
        StringBuilder sb = new StringBuilder("builder");
        Map<String, Object> m = map(MapConversions.VALUE, sb);
        assertEquals(sb, MapConversions.toStringBuilder(m, converter));
    }

    @Test
    public void testCharacterConversion() {
        Map<String, Object> m = map(MapConversions.VALUE, 'Z');
        assertEquals(Character.valueOf('Z'), MapConversions.toCharacter(m, converter));
    }

    @Test
    public void testAtomicIntegerConversion() {
        AtomicInteger ai = new AtomicInteger(77);
        Map<String, Object> m = map(MapConversions.VALUE, ai);
        assertEquals(ai, MapConversions.toAtomicInteger(m, converter));
    }

    @Test
    public void testAtomicLongConversion() {
        AtomicLong al = new AtomicLong(999L);
        Map<String, Object> m = map(MapConversions.VALUE, al);
        assertEquals(al, MapConversions.toAtomicLong(m, converter));
    }

    @Test
    public void testAtomicBooleanConversion() {
        AtomicBoolean ab = new AtomicBoolean(true);
        Map<String, Object> m = map(MapConversions.VALUE, ab);
        assertEquals(ab, MapConversions.toAtomicBoolean(m, converter));
    }

    @Test
    public void testPatternConversion() {
        Pattern p = Pattern.compile("\\d+");
        Map<String, Object> m = map(MapConversions.VALUE, p);
        assertEquals(p, MapConversions.toPattern(m, converter));
    }

    @Test
    public void testCurrencyConversion() {
        Currency usd = Currency.getInstance("USD");
        Map<String, Object> m = map(MapConversions.VALUE, "USD");
        assertEquals(usd, MapConversions.toCurrency(m, converter));
    }

    /* ---------------------------------------------------------------------- */
    /* Date / Time related conversions                                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSqlDateConversion() {
        java.sql.Date sqlDate = new java.sql.Date(System.currentTimeMillis());
        Map<String, Object> m = map(MapConversions.VALUE, sqlDate);
        assertEquals(sqlDate, MapConversions.toSqlDate(m, converter));
    }

    @Test
    public void testDateConversion() {
        Date date = new Date();
        Map<String, Object> m = map(MapConversions.VALUE, date);
        assertEquals(date, MapConversions.toDate(m, converter));
    }

    @Test
    public void testTimestampConversion() {
        Timestamp ts = new Timestamp(System.currentTimeMillis());
        Map<String, Object> m = map(MapConversions.VALUE, ts);
        assertEquals(ts, MapConversions.toTimestamp(m, converter));
    }

    @Test
    public void testTimeZoneConversion() {
        TimeZone tz = TimeZone.getTimeZone("UTC");
        Map<String, Object> m = map(MapConversions.VALUE, "UTC");
        assertEquals(tz, MapConversions.toTimeZone(m, converter));
    }

    @Test
    public void testCalendarConversion() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        Map<String, Object> m = map(MapConversions.VALUE, cal);
        assertEquals(cal, MapConversions.toCalendar(m, converter));
    }

    @Test
    public void testLocaleConversion() {
        Locale locale = Locale.US;
        Map<String, Object> m = map(MapConversions.VALUE, "en_US");
        assertEquals(locale, MapConversions.toLocale(m, converter));
    }

    @Test
    public void testLocalDateConversion() {
        LocalDate ld = LocalDate.of(2021, 5, 17);
        Map<String, Object> m = map(MapConversions.VALUE, ld);
        assertEquals(ld, MapConversions.toLocalDate(m, converter));
    }

    @Test
    public void testLocalTimeConversion() {
        LocalTime lt = LocalTime.of(13, 45, 30);
        Map<String, Object> m = map(MapConversions.VALUE, lt);
        assertEquals(lt, MapConversions.toLocalTime(m, converter));
    }

    @Test
    public void testLocalDateTimeConversion() {
        LocalDateTime ldt = LocalDateTime.of(2022, 12, 31, 23, 59, 59);
        Map<String, Object> m = map(MapConversions.VALUE, ldt);
        assertEquals(ldt, MapConversions.toLocalDateTime(m, converter));
    }

    @Test
    public void testOffsetTimeConversion() {
        OffsetTime ot = OffsetTime.of(12, 30, 0, 0, ZoneOffset.ofHours(2));
        Map<String, Object> m = map(MapConversions.VALUE, ot);
        assertEquals(ot, MapConversions.toOffsetTime(m, converter));
    }

    @Test
    public void testOffsetDateTimeConversion() {
        OffsetDateTime odt = OffsetDateTime.of(2020, 1, 1, 10, 0, 0, 0, ZoneOffset.UTC);
        Map<String, Object> m = map(MapConversions.VALUE, odt);
        assertEquals(odt, MapConversions.toOffsetDateTime(m, converter));
    }

    @Test
    public void testZonedDateTimeConversion() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 3, 15, 8, 0, 0, 0, ZoneId.of("America/New_York"));
        Map<String, Object> m = map(MapConversions.VALUE, zdt);
        assertEquals(zdt, MapConversions.toZonedDateTime(m, converter));
    }

    @Test
    public void testClassConversion() {
        Map<String, Object> m = map(MapConversions.VALUE, "java.lang.String");
        assertEquals(String.class, MapConversions.toClass(m, converter));
    }

    @Test
    public void testDurationConversion() {
        Duration dur = Duration.ofSeconds(90);
        Map<String, Object> m = map(MapConversions.VALUE, dur);
        assertEquals(dur, MapConversions.toDuration(m, converter));
    }

    @Test
    public void testInstantConversion() {
        Instant instant = Instant.now();
        Map<String, Object> m = map(MapConversions.VALUE, instant);
        assertEquals(instant, MapConversions.toInstant(m, converter));
    }

    @Test
    public void testMonthDayConversion() {
        MonthDay md = MonthDay.of(2, 29);
        Map<String, Object> m = map(MapConversions.VALUE, md);
        assertEquals(md, MapConversions.toMonthDay(m, converter));
    }

    @Test
    public void testYearMonthConversion() {
        YearMonth ym = YearMonth.of(2025, 12);
        Map<String, Object> m = map(MapConversions.VALUE, ym);
        assertEquals(ym, MapConversions.toYearMonth(m, converter));
    }

    @Test
    public void testPeriodConversion() {
        Period p = Period.of(1, 2, 3);
        Map<String, Object> m = map(MapConversions.VALUE, p);
        assertEquals(p, MapConversions.toPeriod(m, converter));
    }

    @Test
    public void testZoneIdConversion() {
        ZoneId zid = ZoneId.of("Europe/Paris");
        Map<String, Object> m = map(MapConversions.VALUE, "Europe/Paris");
        assertEquals(zid, MapConversions.toZoneId(m, converter));
    }

    @Test
    public void testZoneOffsetConversion() {
        ZoneOffset zo = ZoneOffset.ofHoursMinutes(5, 30);
        Map<String, Object> m = map(MapConversions.VALUE, zo);
        assertEquals(zo, MapConversions.toZoneOffset(m, converter));
    }

    @Test
    public void testYearConversion() {
        Year y = Year.of(1999);
        Map<String, Object> m = map(MapConversions.VALUE, y);
        assertEquals(y, MapConversions.toYear(m, converter));
    }

    @Test
    public void testURLConversion() throws Exception {
        URL url = new URL("http://example.com");
        Map<String, Object> m = map(MapConversions.VALUE, url);
        assertEquals(url, MapConversions.toURL(m, converter));
    }

    @Test
    public void testURIConversion() throws Exception {
        URI uri = new URI("urn:test:12345");
        Map<String, Object> m = map(MapConversions.VALUE, uri);
        assertEquals(uri, MapConversions.toURI(m, converter));
    }

    /* ---------------------------------------------------------------------- */
    /* UUID conversion – both paths                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testUUIDConversion_FromMostAndLeastBits() {
        long most = 0x1234567890ABCDEFL;
        long least = 0x0FEDCBA098765432L;
        Map<String, Object> m = map(MapConversions.MOST_SIG_BITS, most, MapConversions.LEAST_SIG_BITS, least);
        UUID uuid = (UUID) MapConversions.toUUID(m, converter);
        assertEquals(new UUID(most, least), uuid);
    }

    @Test
    public void testUUIDConversion_ValueKey() {
        UUID expected = UUID.randomUUID();
        Map<String, Object> m = map(MapConversions.VALUE, expected);
        assertEquals(expected, MapConversions.toUUID(m, converter));
    }

    /* ---------------------------------------------------------------------- */
    /* ByteBuffer conversion                                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testByteBufferConversionSuccess() {
        byte[] data = new byte[] {10, 20, 30, 40};
        String base64 = Base64.getEncoder().encodeToString(data);
        Map<String, Object> m = map(MapConversions.VALUE, base64);
        ByteBuffer buffer = MapConversions.toByteBuffer(m, converter);
        assertArrayEquals(data, buffer.array());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testByteBufferMissingValue() {
        Map<String, Object> m = new LinkedHashMap<>();
        MapConversions.toByteBuffer(m, converter);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testByteBufferNonStringValue() {
        Map<String, Object> m = map(MapConversions.VALUE, 12345);
        MapConversions.toByteBuffer(m, converter);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testByteBufferInvalidBase64() {
        Map<String, Object> m = map(MapConversions.VALUE, "!!not base64!!");
        MapConversions.toByteBuffer(m, converter);
    }

    /* ---------------------------------------------------------------------- */
    /* CharBuffer conversion                                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCharBufferConversion() {
        CharBuffer cb = CharBuffer.wrap("charbuf");
        Map<String, Object> m = map(MapConversions.VALUE, cb);
        assertEquals(cb, MapConversions.toCharBuffer(m, converter));
    }

    /* ---------------------------------------------------------------------- */
    /* Throwable reconstruction                                                */
    /* ---------------------------------------------------------------------- */

    public static class MyException extends Exception {
        public String extra;

        public MyException() { super(); }

        public MyException(String message) { super(message); }

        public MyException(String message, Throwable cause) { super(message, cause); }
    }

    @Test
    public void testThrowableReconstructionWithCauseAndExtraField() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put(MapConversions.CLASS, MyException.class.getName());
        map.put(MapConversions.MESSAGE, "main message");
        map.put("extra", "extraValue");
        map.put(MapConversions.CAUSE, IllegalArgumentException.class.getName());
        map.put(MapConversions.CAUSE_MESSAGE, "cause message");

        Throwable t = MapConversions.toThrowable(map, converter, Exception.class);
        assertTrue(t instanceof MyException);
        assertEquals("main message", t.getMessage());
        assertNotNull(t.getCause());
        assertTrue(t.getCause() instanceof IllegalArgumentException);
        assertEquals("cause message", t.getCause().getMessage());

        // Verify that the custom field was populated
        assertEquals("extraValue", ((MyException) t).extra);

        // Stack trace should be cleared
        assertEquals(0, t.getStackTrace().length);
    }

    @Test
    public void testThrowableFallbackToTargetWhenClassNotFound() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put(MapConversions.CLASS, "non.existent.ClassName");
        map.put(MapConversions.MESSAGE, "fallback test");

        Throwable t = MapConversions.toThrowable(map, converter, IllegalStateException.class);
        assertTrue(t instanceof IllegalStateException);
        assertEquals("fallback test", t.getMessage());
    }

    /* ---------------------------------------------------------------------- */
    /* initMap – simple wrapper                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testInitMapCreatesMapWithVKey() {
        String payload = "payload";
        Map<String, ?> result = MapConversions.initMap(payload, converter);
        assertTrue(result.containsKey(MapConversions.V));
        assertEquals(payload, result.get(MapConversions.V));
    }

    /* ---------------------------------------------------------------------- */
    /* Private helper methods – accessed via reflection                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testFormatKeysSingle() throws Exception {
        java.lang.reflect.Method m = MapConversions.class.getDeclaredMethod("formatKeys", String[].class);
        m.setAccessible(true);
        String result = (String) m.invoke(null, (Object) new String[]{"single"});
        assertEquals("[single]", result);
    }

    @Test
    public void testFormatKeysTwo() throws Exception {
        java.lang.reflect.Method m = MapConversions.class.getDeclaredMethod("formatKeys", String[].class);
        m.setAccessible(true);
        String result = (String) m.invoke(null, (Object) new String[]{"first", "second"});
        assertEquals("[first] or [second]", result);
    }

    @Test
    public void testFormatKeysThreeOrMore() throws Exception {
        java.lang.reflect.Method m = MapConversions.class.getDeclaredMethod("formatKeys", String[].class);
        m.setAccessible(true);
        String result = (String) m.invoke(null, (Object) new String[]{"a", "b", "c", "d"});
        assertEquals("[a], [b], [c], or [d]", result);
    }

    @Test
    public void testGetValuePrefersFirstNonNull() throws Exception {
        java.lang.reflect.Method m = MapConversions.class.getDeclaredMethod("getValue", Map.class, String[].class);
        m.setAccessible(true);
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("a", null);
        map.put("b", "valueB");
        map.put("c", "valueC");
        String[] keys = {"a", "b", "c"};
        Object result = m.invoke(null, map, keys);
        assertEquals("valueB", result);
    }

    @Test
    public void testGetValueReturnsNullWhenKeyExistsButNull() throws Exception {
        java.lang.reflect.Method m = MapConversions.class.getDeclaredMethod("getValue", Map.class, String[].class);
        m.setAccessible(true);
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("x", null);
        String[] keys = {"x"};
        Object result = m.invoke(null, map, keys);
        // hadKey is recorded, so return map.get(hadKey) which is null
        assertNull(result);
    }

    @Test
    public void testDispatchThrowsWhenKeyMissing() {
        Map<String, Object> empty = new LinkedHashMap<>();
        try {
            // Use reflection to invoke the private dispatch method for a known type
            java.lang.reflect.Method dm = MapConversions.class.getDeclaredMethod(
                    "dispatch", Object.class, Converter.class, Class.class, String[].class);
            dm.setAccessible(true);
            dm.invoke(null, empty, converter, Integer.class, new String[]{MapConversions.VALUE, MapConversions.V});
            fail("Expected IllegalArgumentException");
        } catch (Exception e) {
            Throwable cause = e.getCause(); // reflection wraps
            assertTrue(cause instanceof IllegalArgumentException);
            assertTrue(cause.getMessage().contains("To convert from Map to"));
        }
    }
}
