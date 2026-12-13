package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ClassValueMap;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigInteger;
import java.net.URI;
import java.net.URL;
import java.nio.ByteBuffer;
import java.util.*;

import static org.junit.Assert.*;

public class ConverterTest {

    /* ----------------------------------------------------------------------
     * Simple implementation of ConverterOptions used for all tests.
     * ---------------------------------------------------------------------- */
    private static class SimpleOptions implements ConverterOptions {
        @Override public java.time.ZoneId getZoneId() { return null; }
        @Override public Locale getLocale() { return Locale.US; }
        @Override public java.nio.charset.Charset getCharset() { return java.nio.charset.StandardCharsets.UTF_8; }
        @Override public ClassLoader getClassLoader() { return getClass().getClassLoader(); }
        @Override public <T> T getCustomOption(String name) { return null; }
        @Override public TimeZone getTimeZone() { return TimeZone.getTimeZone("UTC"); }
        @Override public Character trueChar() { return 'T'; }
        @Override public Character falseChar() { return 'F'; }
        @Override public Map<Converter.ConversionPair, Convert<?>> getConverterOverrides() { return Collections.emptyMap(); }
    }

    private final Converter converter = new Converter(new SimpleOptions());

    /* ----------------------------------------------------------------------
     * Helper enum for EnumSet tests.
     * ---------------------------------------------------------------------- */
    private enum Day { MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY }

    /* ----------------------------------------------------------------------
     * 1. Basic option retrieval.
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetOptions() {
        assertNotNull(converter.getOptions());
        assertSame(converter.getOptions().getClass(), SimpleOptions.class);
    }

    /* ----------------------------------------------------------------------
     * 2. Null handling for primitives and objects.
     * ---------------------------------------------------------------------- */
    @Test
    public void testNullHandling() {
        // object type -> null
        assertNull(converter.convert(null, String.class));

        // numeric primitive -> 0
        assertEquals(0, (int) converter.convert(null, int.class));
        assertEquals(0L, (long) converter.convert(null, long.class));
        assertEquals(0.0f, (float) converter.convert(null, float.class), 0.0f);
        assertEquals(0.0d, (double) converter.convert(null, double.class), 0.0d);
        assertEquals((short)0, (short) converter.convert(null, short.class));
        assertEquals((byte)0, (byte) converter.convert(null, byte.class));

        // boolean primitive -> false
        assertFalse(converter.convert(null, boolean.class));

        // char primitive -> '\0'
        assertEquals('\0', converter.convert(null, char.class));
    }

    /* ----------------------------------------------------------------------
     * 3. Simple type conversion (String → Integer, Integer → String, etc.)
     * ---------------------------------------------------------------------- */
    @Test
    public void testSimpleConversions() {
        assertEquals(Integer.valueOf(123), converter.convert("123", Integer.class));
        assertEquals("456", converter.convert(456, String.class));
        assertEquals(Long.valueOf(789L), converter.convert("789", long.class));
        assertEquals(Boolean.TRUE, converter.convert("true", Boolean.class));
        assertEquals(Character.valueOf('A'), converter.convert(65, Character.class));
    }

    /* ----------------------------------------------------------------------
     * 4. Collection conversions (array ↔ List, List ↔ Set, etc.).
     * ---------------------------------------------------------------------- */
    @Test
    public void testArrayToListConversion() {
        String[] source = {"a", "b", "c"};
        List<String> result = converter.convert(source, List.class);
        assertEquals(Arrays.asList("a", "b", "c"), result);
    }

    @Test
    public void testListToArrayConversion() {
        List<Integer> src = Arrays.asList(1, 2, 3);
        Integer[] arr = converter.convert(src, Integer[].class);
        assertArrayEquals(new Integer[]{1,2,3}, arr);
    }

    @Test
    public void testArrayToArrayComponentConversion() {
        // String[] → Integer[]
        String[] src = {"10", "20", "30"};
        Integer[] dest = converter.convert(src, Integer[].class);
        assertArrayEquals(new Integer[]{10,20,30}, dest);
    }

    @Test
    public void testEnumSetConversionFromArray() {
        Object[] src = {Day.MONDAY, "WEDNESDAY", 5 /* FRIDAY (ordinal) */};
        @SuppressWarnings("unchecked")
        EnumSet<Day> set = (EnumSet<Day>)(Object)converter.convert(src, Day.class);
        assertTrue(set.contains(Day.MONDAY));
        assertTrue(set.contains(Day.WEDNESDAY));
        assertTrue(set.contains(Day.FRIDAY));
        assertEquals(3, set.size());
    }

    /* ----------------------------------------------------------------------
     * 5. isCollectionConversionSupported – positive and negative cases.
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsCollectionConversionSupported() {
        // Array → Collection
        assertTrue(Converter.isCollectionConversionSupported(String[].class, List.class));

        // Collection → Array
        assertTrue(Converter.isCollectionConversionSupported(List.class, Integer[].class));

        // Array → Array (different component)
        assertTrue(Converter.isCollectionConversionSupported(String[].class, Integer[].class));

        // EnumSet target should throw IllegalArgumentException
        try {
            Converter.isCollectionConversionSupported(String[].class, EnumSet.class);
            fail("Expected IllegalArgumentException for EnumSet target");
        } catch (IllegalArgumentException ignored) {}

        // Unsupported source/target
        assertFalse(Converter.isCollectionConversionSupported(Integer.class, String.class));
    }

    /* ----------------------------------------------------------------------
     * 6. isSimpleTypeConversionSupported – ensure collection types are excluded.
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsSimpleTypeConversionSupported() {
        assertTrue(converter.isSimpleTypeConversionSupported(String.class, Integer.class));
        assertFalse(converter.isSimpleTypeConversionSupported(List.class, Set.class));
        assertFalse(converter.isSimpleTypeConversionSupported(String[].class, Integer[].class));
    }

    /* ----------------------------------------------------------------------
     * 7. isConversionSupportedFor – deep array component checking.
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsConversionSupportedFor() {
        // Direct simple conversion
        assertTrue(converter.isConversionSupportedFor(String.class, Integer.class));

        // Array to array where components are convertible
        assertTrue(converter.isConversionSupportedFor(String[].class, Integer[].class));

        // Array to array where component conversion is NOT possible (e.g., Boolean[] → Date[])
        assertFalse(converter.isConversionSupportedFor(Boolean[].class, Date[].class));
    }

    /* ----------------------------------------------------------------------
     * 8. addConversion – custom conversion overrides.
     * ---------------------------------------------------------------------- */
    private static class CustomHolder {
        final String value;
        CustomHolder(String v) { this.value = v; }
        @Override public boolean equals(Object o) {
            return (o instanceof CustomHolder) && Objects.equals(value, ((CustomHolder)o).value);
        }
        @Override public int hashCode() { return Objects.hashCode(value); }
    }

    @Test
    public void testAddCustomConversion() {
        Convert<CustomHolder> custom = (from, conv) -> new CustomHolder((String) from);
        Converter.addConversion(String.class, CustomHolder.class, custom);
        CustomHolder result = converter.convert("test-value", CustomHolder.class);
        assertEquals(new CustomHolder("test-value"), result);
    }

    /* ----------------------------------------------------------------------
     * 9. getSupportedConversions – verify a known mapping is present.
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetSupportedConversionsContainsKnownEntry() {
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        assertTrue("String should be a source type", map.containsKey("String"));
        Set<String> targets = map.get("String");
        assertTrue("String→Integer conversion should be listed", targets.contains("Integer"));
        assertTrue("String→URL conversion should be listed", targets.contains("URL"));
    }

    /* ----------------------------------------------------------------------
     * 10. getShortName – custom array name and generic arrays.
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetShortName() {
        // custom name for java.sql.Date[]
        assertEquals("java.sql.Date[]", Converter.getShortName(java.sql.Date[].class));

        // generic primitive array
        assertEquals("int[]", Converter.getShortName(int[].class));

        // object array
        assertEquals("String[]", Converter.getShortName(String[].class));
    }

    /* ----------------------------------------------------------------------
     * 11. name – null and non‑null objects.
     * ---------------------------------------------------------------------- */
    @Test
    public void testNameUtility() {
        assertEquals("null", invokePrivateName(null));

        Integer val = 42;
        String expected = "Integer (42)";
        assertEquals(expected, invokePrivateName(val));
    }

    // Helper to access the private static name(Object) method via reflection.
    private static String invokePrivateName(Object obj) {
        try {
            java.lang.reflect.Method m = Converter.class.getDeclaredMethod("name", Object.class);
            m.setAccessible(true);
            return (String) m.invoke(null, obj);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* ----------------------------------------------------------------------
     * 12. identity – returns the exact instance.
     * ---------------------------------------------------------------------- */
    @Test
    public void testIdentity() {
        String s = "identity-test";
        String result = Converter.identity(s, converter);
        assertSame(s, result);
    }

    /* ----------------------------------------------------------------------
     * 13. Conversion of a few additional built‑in types (URI, URL, ByteBuffer).
     * ---------------------------------------------------------------------- */
    @Test
    public void testUriAndUrlConversions() throws Exception {
        URI uri = new URI("http://example.com");
        String uriStr = converter.convert(uri, String.class);
        assertEquals("http://example.com", uriStr);

        URL url = new URL("http://example.org");
        String urlStr = converter.convert(url, String.class);
        assertEquals("http://example.org", urlStr);
    }

    @Test
    public void testByteBufferToString() {
        ByteBuffer bb = ByteBuffer.wrap("hello".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        String s = converter.convert(bb, String.class);
        assertEquals("hello", s);
    }

    /* ----------------------------------------------------------------------
     * 14. Verify caching does not break subsequent conversions.
     * ---------------------------------------------------------------------- */
    @Test
    public void testRepeatedConversionUsesCache() {
        // First conversion populates cache
        Integer first = converter.convert("100", Integer.class);
        // Second conversion should hit the cache (no exception expected)
        Integer second = converter.convert("200", Integer.class);
        assertEquals(Integer.valueOf(200), second);
        // Ensure values differ to confirm conversion happened again.
        assertNotEquals(first, second);
    }
}
