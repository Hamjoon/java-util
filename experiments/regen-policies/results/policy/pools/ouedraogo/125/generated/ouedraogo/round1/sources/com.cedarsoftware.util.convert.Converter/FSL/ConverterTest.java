package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import java.lang.reflect.Method;
import java.net.URI;
import java.net.URL;
import java.nio.ByteBuffer;
import java.time.*;
import java.util.*;

import static org.junit.Assert.*;

public class ConverterTest {

    /** Minimal stub implementation of ConverterOptions – all methods return defaults. */
    private static class StubOptions implements ConverterOptions {
        @Override public ZoneId getZoneId() { return null; }
        @Override public Locale getLocale() { return null; }
        @Override public java.nio.charset.Charset getCharset() { return null; }
        @Override public ClassLoader getClassLoader() { return null; }
        @Override public <T> T getCustomOption(String name) { return null; }
        @Override public TimeZone getTimeZone() { return null; }
        @Override public Character trueChar() { return null; }
        @Override public Character falseChar() { return null; }
        @Override public Map<Converter.ConversionPair, Convert<?>> getConverterOverrides() {
            return new HashMap<>();
        }
    }

    /** Simple enum used for EnumSet related tests. */
    private enum Color { RED, GREEN, BLUE }

    /** Dummy class used for custom conversion testing. */
    private static class Dummy {
        final String value;
        Dummy(String v) { this.value = v; }
        @Override public boolean equals(Object o) {
            return o instanceof Dummy && Objects.equals(value, ((Dummy) o).value);
        }
    }

    @Test
    public void testGetOptions() {
        StubOptions options = new StubOptions();
        Converter conv = new Converter(options);
        assertSame(options, conv.getOptions());
    }

    @Test
    public void testSimpleConversions() {
        Converter conv = new Converter(new StubOptions());

        // String -> Integer
        Integer i = conv.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), i);

        // Boolean -> Integer (true -> 1)
        Integer i2 = conv.convert(Boolean.TRUE, Integer.class);
        assertEquals(Integer.valueOf(1), i2);

        // Integer -> Character (65 -> 'A')
        Character c = conv.convert(65, Character.class);
        assertEquals(Character.valueOf('A'), c);

        // Null handling – primitive int returns 0
        int zero = conv.convert(null, int.class);
        assertEquals(0, zero);

        // Null handling – primitive boolean returns false
        boolean bool = conv.convert(null, boolean.class);
        assertFalse(bool);

        // Null handling – object type returns null
        String s = conv.convert(null, String.class);
        assertNull(s);
    }

    @Test
    public void testMapToUUIDConversion() {
        Converter conv = new Converter(new StubOptions());
        Map<String, Object> map = new HashMap<>();
        map.put("mostSigBits", 0x0123456789ABCDEFL);
        map.put("leastSigBits", 0xFEDCBA9876543210L);
        UUID uuid = conv.convert(map, UUID.class);
        assertEquals(new UUID(0x0123456789ABCDEFL, 0xFEDCBA9876543210L), uuid);
    }

    @Test
    public void testEnumSetConversionFromArray() {
        Converter conv = new Converter(new StubOptions());
        Object[] source = { Color.RED, "GREEN", 2 }; // 2 -> BLUE (ordinal)
        @SuppressWarnings("unchecked")
        EnumSet<Color> set = (EnumSet<Color>) (Object) conv.convert(source, Color.class);
        assertTrue(set.contains(Color.RED));
        assertTrue(set.contains(Color.GREEN));
        assertTrue(set.contains(Color.BLUE));
        assertEquals(3, set.size());
    }

    @Test
    public void testArrayToListAndBack() {
        Converter conv = new Converter(new StubOptions());
        String[] arr = {"a", "b", "c"};
        // array -> List
        List<String> list = conv.convert(arr, List.class);
        assertEquals(Arrays.asList("a","b","c"), list);
        // List -> array
        String[] back = conv.convert(list, String[].class);
        assertArrayEquals(arr, back);
    }

    @Test
    public void testEnumSetToArrayAndCollection() {
        Converter conv = new Converter(new StubOptions());
        EnumSet<Color> set = EnumSet.of(Color.RED, Color.BLUE);
        // EnumSet -> array
        Color[] arr = conv.convert(set, Color[].class);
        assertArrayEquals(new Color[]{Color.RED, Color.BLUE}, arr);
        // EnumSet -> Collection (List)
        List<Color> list = conv.convert(set, List.class);
        assertTrue(list.contains(Color.RED));
        assertTrue(list.contains(Color.BLUE));
        assertEquals(2, list.size());
    }

    @Test
    public void testIsCollectionConversionSupported() {
        Converter conv = new Converter(new StubOptions());

        // array -> List
        assertTrue(conv.isCollectionConversionSupported(String[].class, List.class));

        // List -> array
        assertTrue(conv.isCollectionConversionSupported(ArrayList.class, Integer[].class));

        // EnumSet target should throw IllegalArgumentException
        try {
            conv.isCollectionConversionSupported(String[].class, EnumSet.class);
            fail("Expected IllegalArgumentException for EnumSet target");
        } catch (IllegalArgumentException ignored) { }

        // Enum target conversion (array to EnumSet via Enum type)
        assertTrue(conv.isCollectionConversionSupported(String[].class, Color.class));

        // EnumSet source to Collection
        assertTrue(conv.isCollectionConversionSupported(EnumSet.class, List.class));
    }

    @Test
    public void testIsSimpleTypeConversionSupported() {
        Converter conv = new Converter(new StubOptions());

        // Simple supported conversion
        assertTrue(conv.isSimpleTypeConversionSupported(String.class, Integer.class));

        // Simple unsupported (collection involved)
        assertFalse(conv.isSimpleTypeConversionSupported(List.class, Set.class));

        // Direct source Number case (Number -> Long)
        assertTrue(conv.isSimpleTypeConversionSupported(Number.class, Long.class));
    }

    @Test
    public void testIsDirectConversionSupported() {
        Converter conv = new Converter(new StubOptions());

        // Direct primitive wrapper conversion
        assertTrue(conv.isDirectConversionSupported(Integer.class, Long.class));

        // Collection conversion (array to List)
        assertTrue(conv.isDirectConversionSupported(String[].class, List.class));

        // Array-to-array with component conversion (String[] -> Integer[])
        assertTrue(conv.isDirectConversionSupported(String[].class, Integer[].class));

        // False case: unrelated types
        assertFalse(conv.isDirectConversionSupported(String.class, Date.class));
    }

    @Test
    public void testIsConversionSupportedFor() {
        Converter conv = new Converter(new StubOptions());

        // Simple conversion
        assertTrue(conv.isConversionSupportedFor(String.class, Integer.class));

        // Array conversion where component conversion is supported
        assertTrue(conv.isConversionSupportedFor(String[].class, Integer[].class));

        // Array conversion where component conversion is NOT supported
        assertFalse(conv.isConversionSupportedFor(String[].class, Date[].class));

        // Collection conversion
        assertTrue(conv.isConversionSupportedFor(List.class, Set.class));
    }

    @Test
    public void testAddCustomConversionOverrides() {
        StubOptions opts = new StubOptions();
        Converter conv = new Converter(opts);

        // Register a custom conversion: String -> Dummy
        conv.addConversion(String.class, Dummy.class, (from, c) -> new Dummy((String) from));

        Dummy d = conv.convert("hello", Dummy.class);
        assertEquals(new Dummy("hello"), d);
    }

    @Test
    public void testGetShortNameAndNameMethods() throws Exception {
        // java.sql.Date[] has a custom name
        Class<?> sqlDateArray = java.sql.Date[].class;
        String shortName = Converter.getShortName(sqlDateArray);
        assertEquals("java.sql.Date[]", shortName);

        // Regular array
        String shortName2 = Converter.getShortName(Integer[].class);
        assertEquals("Integer[]", shortName2);

        // Non‑array class
        String shortName3 = Converter.getShortName(URI.class);
        assertEquals("URI", shortName3);

        // Test private static name(Object) via reflection
        Method nameMethod = Converter.class.getDeclaredMethod("name", Object.class);
        nameMethod.setAccessible(true);
        String nameResult = (String) nameMethod.invoke(null, "xyz");
        assertEquals("String (xyz)", nameResult);
        String nullResult = (String) nameMethod.invoke(null, new Object[]{null});
        assertEquals("null", nullResult);
    }

    @Test
    public void testAllSupportedConversionsAndGetSupportedConversions() {
        Converter conv = new Converter(new StubOptions());

        Map<Class<?>, Set<Class<?>>> map = conv.allSupportedConversions();
        // Spot‑check that a known conversion exists: String -> Integer
        assertTrue(map.getOrDefault(String.class, Collections.emptySet()).contains(Integer.class));

        Map<String, Set<String>> nameMap = conv.getSupportedConversions();
        // Spot‑check using short names
        assertTrue(nameMap.getOrDefault("String", Collections.emptySet()).contains("Integer"));
    }

    @Test
    public void testIdentityAndUnsupported() {
        // Identity should return the exact same instance
        String original = "test";
        String identity = Converter.identity(original, null);
        assertSame(original, identity);

        // Unsupported returns null
        String unsupported = (String) invokeUnsupported("anything");
        assertNull(unsupported);
    }

    /** Helper to invoke the private static unsupported method via reflection. */
    private static Object invokeUnsupported(Object from) {
        try {
            Method m = Converter.class.getDeclaredMethod("unsupported", Object.class, Converter.class);
            m.setAccessible(true);
            return m.invoke(null, from, null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
