package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.ReflectionUtils;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Before;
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

    private Converter converter;

    @Before
    public void setUp() {
        // ConverterOptions has a public no‑arg constructor in the library.
        converter = new Converter(new ConverterOptions());
    }

    /*--------------------------------------------------------------
     *  Helper methods for creating maps used by many tests
     *--------------------------------------------------------------*/
    private static Map<String, Object> map(Object... keyVals) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i < keyVals.length; i += 2) {
            m.put(String.valueOf(keyVals[i]), keyVals[i + 1]);
        }
        return m;
    }

    /*--------------------------------------------------------------
     *  Tests for formatKeys (private static) – accessed via reflection
     *--------------------------------------------------------------*/
    @Test
    public void testFormatKeysSingle() throws Exception {
        java.lang.reflect.Method m = MapConversions.class.getDeclaredMethod("formatKeys", String[].class);
        m.setAccessible(true);
        String result = (String) m.invoke(null, (Object) new String[]{"value"});
        assertEquals("[value]", result);
    }

    @Test
    public void testFormatKeysTwo() throws Exception {
        java.lang.reflect.Method m = MapConversions.class.getDeclaredMethod("formatKeys", String[].class);
        m.setAccessible(true);
        String result = (String) m.invoke(null, (Object) new String[]{"value", "_v"});
        assertEquals("[value] or [_v]", result);
    }

    @Test
    public void testFormatKeysThreeOrMore() throws Exception {
        java.lang.reflect.Method m = MapConversions.class.getDeclaredMethod("formatKeys", String[].class);
        m.setAccessible(true);
        String result = (String) m.invoke(null, (Object) new String[]{"one", "two", "three", "four"});
        assertEquals("[one], [two], [three], or [four]", result);
    }

    /*--------------------------------------------------------------
     *  Tests for getValue (private static) – accessed via reflection
     *--------------------------------------------------------------*/
    @Test
    public void testGetValuePrefersFirstNonEmpty() throws Exception {
        java.lang.reflect.Method m = MapConversions.class.getDeclaredMethod("getValue", Map.class, String[].class);
        m.setAccessible(true);
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("a", "");
        map.put("b", "real");
        Object value = m.invoke(null, map, new String[]{"a", "b"});
        assertEquals("real", value);
    }

    @Test
    public void testGetValueReturnsNullIfKeyExistsButNull() throws Exception {
        java.lang.reflect.Method m = MapConversions.class.getDeclaredMethod("getValue", Map.class, String[].class);
        m.setAccessible(true);
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("a", null);
        Object value = m.invoke(null, map, new String[]{"a"});
        assertNull(value);
    }

    @Test
    public void testGetValueNoMatchReturnsSentinel() throws Exception {
        java.lang.reflect.Method m = MapConversions.class.getDeclaredMethod("getValue", Map.class, String[].class);
        m.setAccessible(true);
        Map<String, Object> map = new LinkedHashMap<>();
        Object value = m.invoke(null, map, new String[]{"missing"});
        // Compare with the private NO_MATCH sentinel via reflection
        java.lang.reflect.Field f = MapConversions.class.getDeclaredField("NO_MATCH");
        f.setAccessible(true);
        Object sentinel = f.get(null);
        assertSame(sentinel, value);
    }

    /*--------------------------------------------------------------
     *  Simple primitive conversions – happy path
     *--------------------------------------------------------------*/
    @Test
    public void testToIntWithValueKey() {
        Map<String, Object> m = map("value", "42");
        Integer result = MapConversions.toInt(m, converter);
        assertEquals(Integer.valueOf(42), result);
    }

    @Test
    public void testToBooleanWithUnderscoreV() {
        Map<String, Object> m = map("_v", true);
        Boolean result = MapConversions.toBoolean(m, converter);
        assertTrue(result);
    }

    @Test
    public void testToBigDecimalFromNumber() {
        Map<String, Object> m = map("value", 123.45);
        BigDecimal result = MapConversions.toBigDecimal(m, converter);
        assertEquals(new BigDecimal("123.45"), result);
    }

    @Test
    public void testToStringBuilder() {
        Map<String, Object> m = map("_v", "hello");
        StringBuilder sb = MapConversions.toStringBuilder(m, converter);
        assertEquals("hello", sb.toString());
    }

    /*--------------------------------------------------------------
     *  Error handling – missing keys should trigger fromMap()
     *--------------------------------------------------------------*/
    @Test(expected = IllegalArgumentException.class)
    public void testToIntMissingKeyThrows() {
        Map<String, Object> empty = new HashMap<>();
        MapConversions.toInt(empty, converter);
    }

    @Test
    public void testToIntMissingKeyMessageContainsKeys() {
        Map<String, Object> empty = new HashMap<>();
        try {
            MapConversions.toInt(empty, converter);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("value"));
            assertTrue(e.getMessage().contains("_v"));
        }
    }

    /*--------------------------------------------------------------
     *  UUID handling – both two‑long form and map‑value form
     *--------------------------------------------------------------*/
    @Test
    public void testToUUIDFromMostAndLeastSigBits() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("mostSigBits", 0x1234567890ABCDEFL);
        m.put("leastSigBits", 0x0FEDCBA987654321L);
        Object result = MapConversions.toUUID(m, converter);
        assertTrue(result instanceof UUID);
        UUID uuid = (UUID) result;
        assertEquals(0x1234567890ABCDEFL, uuid.getMostSignificantBits());
        assertEquals(0x0FEDCBA987654321L, uuid.getLeastSignificantBits());
    }

    @Test
    public void testToUUIDFromStringValue() {
        UUID expected = UUID.randomUUID();
        Map<String, Object> m = map("value", expected.toString());
        UUID result = (UUID) MapConversions.toUUID(m, converter);
        assertEquals(expected, result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToUUIDMissingAllKeysThrows() {
        Map<String, Object> empty = new HashMap<>();
        MapConversions.toUUID(empty, converter);
    }

    /*--------------------------------------------------------------
     *  ByteBuffer conversion – success and failure cases
     *--------------------------------------------------------------*/
    @Test
    public void testToByteBufferValidBase64() {
        byte[] data = new byte[]{1, 2, 3, 4, 5};
        String base64 = Base64.getEncoder().encodeToString(data);
        Map<String, Object> m = map("value", base64);
        ByteBuffer buffer = MapConversions.toByteBuffer(m, converter);
        assertArrayEquals(data, buffer.array());
    }

    @Test
    public void testToByteBufferMissingValue() {
        Map<String, Object> m = new HashMap<>();
        try {
            MapConversions.toByteBuffer(m, converter);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Missing or null"));
        }
    }

    @Test
    public void testToByteBufferNonStringValue() {
        Map<String, Object> m = map("value", 12345);
        try {
            MapConversions.toByteBuffer(m, converter);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Value must be a Base64-encoded String"));
        }
    }

    @Test
    public void testToByteBufferInvalidBase64() {
        Map<String, Object> m = map("value", "!!! not base64 !!!");
        try {
            MapConversions.toByteBuffer(m, converter);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Invalid Base64 encoding"));
        }
    }

    /*--------------------------------------------------------------
     *  CharBuffer conversion – delegating to dispatch()
     *--------------------------------------------------------------*/
    @Test
    public void testToCharBufferFromString() {
        Map<String, Object> m = map("value", "abcde");
        CharBuffer cb = MapConversions.toCharBuffer(m, converter);
        assertEquals("abcde", cb.toString());
    }

    /*--------------------------------------------------------------
     *  Throwable reconstruction – includes cause and field population
     *--------------------------------------------------------------*/
    @Test
    public void testToThrowableSimpleException() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("class", IllegalArgumentException.class.getName());
        m.put("message", "boom");
        Throwable t = MapConversions.toThrowable(m, converter, RuntimeException.class);
        assertTrue(t instanceof IllegalArgumentException);
        assertEquals("boom", t.getMessage());
        assertEquals(0, t.getStackTrace().length);
    }

    @Test
    public void testToThrowableWithCause() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("class", RuntimeException.class.getName());
        m.put("message", "outer");
        m.put("cause", NullPointerException.class.getName());
        m.put("causeMessage", "inner");

        Throwable t = MapConversions.toThrowable(m, converter, RuntimeException.class);
        assertTrue(t instanceof RuntimeException);
        assertEquals("outer", t.getMessage());
        assertNotNull(t.getCause());
        assertTrue(t.getCause() instanceof NullPointerException);
        assertEquals("inner", t.getCause().getMessage());
    }

    @Test
    public void testToThrowablePopulatesCustomField() throws Exception {
        // Define a simple custom exception with a public field
        class MyException extends Exception {
            public String customField;
            public MyException(String msg) { super(msg); }
        }

        // Register the class so that ClassUtilities can find it (uses current class loader)
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("class", MyException.class.getName());
        m.put("message", "msg");
        m.put("customField", "value");

        Throwable t = MapConversions.toThrowable(m, converter, Exception.class);
        assertTrue(t instanceof MyException);
        assertEquals("msg", t.getMessage());
        assertEquals("value", ((MyException) t).customField);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToThrowableInvalidClassName() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("class", "non.existent.ClassName");
        m.put("message", "oops");
        MapConversions.toThrowable(m, converter, Exception.class);
    }

    /*--------------------------------------------------------------
     *  initMap – simple wrapper
     *--------------------------------------------------------------*/
    @Test
    public void testInitMapCreatesMapWithVKey() {
        String source = "payload";
        Map<String, ?> result = MapConversions.initMap(source, converter);
        assertTrue(result.containsKey("_v"));
        assertEquals(source, result.get("_v"));
    }

    /*--------------------------------------------------------------
     *  dispatch via a specific conversion (e.g., toLocalDate)
     *--------------------------------------------------------------*/
    @Test
    public void testToLocalDateFromEpochMillis() {
        long epoch = 1609459200000L; // 2021-01-01T00:00:00Z
        Map<String, Object> m = map("epochMillis", epoch);
        LocalDate ld = MapConversions.toLocalDate(m, converter);
        assertEquals(LocalDate.of(2021, 1, 1), ld);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalDateMissingAllKeys() {
        Map<String, Object> empty = new HashMap<>();
        MapConversions.toLocalDate(empty, converter);
    }

    /*--------------------------------------------------------------
     *  TimeZone conversion – ensure correct key order handling
     *--------------------------------------------------------------*/
    @Test
    public void testToTimeZoneFromId() {
        Map<String, Object> m = map("id", "America/New_York");
        TimeZone tz = MapConversions.toTimeZone(m, converter);
        assertEquals(TimeZone.getTimeZone("America/New_York"), tz);
    }

    @Test
    public void testToTimeZoneFromValue() {
        Map<String, Object> m = map("value", "GMT+2");
        TimeZone tz = MapConversions.toTimeZone(m, converter);
        assertEquals(TimeZone.getTimeZone("GMT+2"), tz);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToTimeZoneMissingAllKeys() {
        MapConversions.toTimeZone(new HashMap<>(), converter);
    }

    /*--------------------------------------------------------------
     *  Year conversion – simple test
     *--------------------------------------------------------------*/
    @Test
    public void testToYearFromValue() {
        Map<String, Object> m = map("value", 2022);
        Year y = MapConversions.toYear(m, converter);
        assertEquals(Year.of(2022), y);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToYearMissingKeys() {
        MapConversions.toYear(new HashMap<>(), converter);
    }

    /*--------------------------------------------------------------
     *  URL conversion – happy path
     *--------------------------------------------------------------*/
    @Test
    public void testToURLFromStringValue() throws Exception {
        String urlStr = "http://example.com";
        Map<String, Object> m = map("value", urlStr);
        URL url = MapConversions.toURL(m, converter);
        assertEquals(new URL(urlStr), url);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToURLMissingKeys() {
        MapConversions.toURL(new HashMap<>(), converter);
    }

    /*--------------------------------------------------------------
     *  URI conversion – happy path
     *--------------------------------------------------------------*/
    @Test
    public void testToURIFromStringValue() throws Exception {
        String uriStr = "urn:example:test";
        Map<String, Object> m = map("value", uriStr);
        URI uri = MapConversions.toURI(m, converter);
        assertEquals(new URI(uriStr), uri);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToURIMissingKeys() {
        MapConversions.toURI(new HashMap<>(), converter);
    }

    /*--------------------------------------------------------------
     *  Duration conversion – simple test
     *--------------------------------------------------------------*/
    @Test
    public void testToDurationFromString() {
        Map<String, Object> m = map("value", "PT15M");
        Duration d = MapConversions.toDuration(m, converter);
        assertEquals(Duration.ofMinutes(15), d);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToDurationMissingKeys() {
        MapConversions.toDuration(new HashMap<>(), converter);
    }

    /*--------------------------------------------------------------
     *  Instant conversion – using epochMillis
     *--------------------------------------------------------------*/
    @Test
    public void testToInstantFromEpochMillis() {
        long epoch = 1622505600000L; // 2021-06-01T00:00:00Z
        Map<String, Object> m = map("epochMillis", epoch);
        Instant i = MapConversions.toInstant(m, converter);
        assertEquals(Instant.ofEpochMilli(epoch), i);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToInstantMissingKeys() {
        MapConversions.toInstant(new HashMap<>(), converter);
    }

    /*--------------------------------------------------------------
     *  Locale conversion – from value string (e.g., "en_US")
     *--------------------------------------------------------------*/
    @Test
    public void testToLocaleFromString() {
        Map<String, Object> m = map("value", "fr_FR");
        Locale loc = MapConversions.toLocale(m, converter);
        assertEquals(Locale.FRANCE, loc);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocaleMissingKeys() {
        MapConversions.toLocale(new HashMap<>(), converter);
    }

    /*--------------------------------------------------------------
     *  Verify that dispatch correctly falls back to fromMap()
     *  (indirectly via a method that we know throws)
     *--------------------------------------------------------------*/
    @Test
    public void testDispatchFallbackThrowsWithCorrectMessage() {
        Map<String, Object> empty = new HashMap<>();
        try {
            MapConversions.toByte(empty, converter);
            fail("Expected exception");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("To convert from Map to 'Byte'"));
            assertTrue(e.getMessage().contains("value"));
            assertTrue(e.getMessage().contains("_v"));
        }
    }

    /*--------------------------------------------------------------
     *  Ensure that toCharBuffer works via dispatch (mirrors toString)
     *--------------------------------------------------------------*/
    @Test
    public void testToCharBufferFromStringValue() {
        Map<String, Object> m = map("value", "hello world");
        CharBuffer cb = MapConversions.toCharBuffer(m, converter);
        assertEquals("hello world", cb.toString());
    }

    /*--------------------------------------------------------------
     *  Verify that initMap returns a map that can be used by dispatch
     *--------------------------------------------------------------*/
    @Test
    public void testInitMapCanBeRoundTrippedThroughDispatch() {
        String payload = "12345";
        Map<String, ?> init = MapConversions.initMap(payload, converter);
        // The map now contains the key "_v"
        Integer result = MapConversions.toInt((Map<String, Object>) init, converter);
        assertEquals(Integer.valueOf(12345), result);
    }
}
