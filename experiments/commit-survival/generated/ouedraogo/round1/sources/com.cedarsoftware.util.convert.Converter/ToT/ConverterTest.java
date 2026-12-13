package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.Map.Entry;

/**
 * Comprehensive JUnit‑4 test suite for {@link Converter}.
 *
 * The tests cover:
 * <ul>
 *   <li>basic {@code convert} behaviour (null handling, primitive targets, identity conversion)</li>
 *   <li>error handling (null target class, unsupported conversion)</li>
 *   <li>direct conversion support queries</li>
 *   <li>inheritance based conversion support (e.g. TreeMap → String via Map → String)</li>
 *   <li>user supplied overrides (via {@link ConverterOptions} and {@code addConversion})</li>
 *   <li>the public introspection methods {@code getSupportedConversions} and {@code allSupportedConversions}</li>
 *   <li>the internal {@code ClassLevel} ordering contract</li>
 * </ul>
 *
 * No external mocking frameworks are used – only the public API of the
 * library and JDK classes are exercised.
 */
public class ConverterTest {

    /** Simple {@link ConverterOptions} implementation that supplies an empty override map. */
    private static class SimpleOptions implements ConverterOptions {
        @Override
        public Map<Entry<Class<?>, Class<?>>, Convert<?>> getConverterOverrides() {
            return new HashMap<>();
        }
    }

    /** Helper to create a {@link Converter} with optional user overrides. */
    private Converter createConverter(Map<Entry<Class<?>, Class<?>>, Convert<?>>, Convert<?>> overrides) {
        return new Converter(new ConverterOptions() {
            @Override
            public Map<Entry<Class<?>, Class<?>>, Convert<?>> getConverterOverrides() {
                return overrides != null ? overrides : Collections.emptyMap();
            }
        });
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertNullTargetClassThrows() {
        Converter c = new Converter(new SimpleOptions());
        c.convert("any", null); // should throw IllegalArgumentException
    }

    @Test
    public void testConvertNullSourceToWrapperReturnsNull() {
        Converter c = new Converter(new SimpleOptions());
        Integer result = c.convert(null, Integer.class);
        assertNull(result);
    }

    @Test
    public void testConvertStringToPrimitiveInt() {
        Converter c = new Converter(new SimpleOptions());
        int result = c.convert("123", int.class);
        assertEquals(123, result);
    }

    @Test
    public void testIdentityConversionReturnsSameObject() {
        Converter c = new Converter(new SimpleOptions());
        Integer src = 42;
        Integer dst = c.convert(src, Integer.class);
        assertSame("Identity conversion should return the same instance", src, dst);
    }

    @Test
    public void testDirectConversionSupported() {
        Converter c = new Converter(new SimpleOptions());
        // Integer → Long is a direct factory conversion
        assertTrue(c.isDirectConversionSupportedFor(Integer.class, Long.class));
        // String → Integer is also a direct conversion
        assertTrue(c.isDirectConversionSupportedFor(String.class, Integer.class));
    }

    @Test
    public void testConversionSupportedViaInheritance() {
        Converter c = new Converter(new SimpleOptions());
        // TreeMap extends Map, and Map → String is defined in the factory DB
        assertTrue("Conversion should be supported via inheritance (TreeMap → String)",
                c.isConversionSupportedFor(TreeMap.class, String.class));

        TreeMap<String, Object> map = new TreeMap<>();
        map.put("key", "value");
        String result = c.convert(map, String.class);
        assertNotNull(result);
        // Map.toString() representation contains the entry we put in
        assertThat(result, containsString("key=value"));
    }

    @Test
    public void testUnsupportedConversionThrows() {
        Converter c = new Converter(new SimpleOptions());
        try {
            c.convert(new Object(), String.class);
            fail("Expected IllegalArgumentException for unsupported conversion");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Unsupported conversion"));
        }
    }

    @Test
    public void testUserOverrideViaOptions() {
        // Create a custom conversion: String → Integer returns the length of the string
        Convert<Integer> lengthConverter = (from, converter) -> ((String) from).length();

        Map<Entry<Class<?>, Class<?>>, Convert<?>> overrides = new HashMap<>();
        overrides.put(Converter.pair(String.class, Integer.class), lengthConverter);

        Converter c = createConverter(overrides);
        Integer result = c.convert("abcd", Integer.class);
        assertEquals(Integer.valueOf(4), result);

        // The override should be visible to the direct‑conversion query
        assertTrue(c.isDirectConversionSupportedFor(String.class, Integer.class));
    }

    @Test
    public void testAddConversionMethod() {
        Converter c = new Converter(new SimpleOptions());

        // Add a conversion that turns a Boolean into the integer 1 or 0
        Convert<Integer> boolToInt = (from, converter) -> ((Boolean) from) ? 1 : 0;
        c.addConversion(Boolean.class, Integer.class, boolToInt);

        assertEquals(Integer.valueOf(1), c.convert(Boolean.TRUE, Integer.class));
        assertEquals(Integer.valueOf(0), c.convert(Boolean.FALSE, Integer.class));

        // Verify that the new conversion is now reported as direct
        assertTrue(c.isDirectConversionSupportedFor(Boolean.class, Integer.class));
    }

    @Test
    public void testGetSupportedConversionsContainsKnownEntry() {
        Converter c = new Converter(new SimpleOptions());
        Map<String, Set<String>> map = c.getSupportedConversions();
        // The factory defines String → Integer
        assertThat(map, hasKey("String"));
        assertThat(map.get("String"), hasItem("Integer"));
    }

    @Test
    public void testAllSupportedConversionsContainsKeyClass() {
        Converter c = new Converter(new SimpleOptions());
        Map<Class<?>, Set<Class<?>>> map = c.allSupportedConversions();
        assertTrue(map.containsKey(String.class));
        assertTrue(map.get(String.class).contains(Integer.class));
    }

    @Test
    public void testClassLevelOrdering() {
        // Level difference
        Converter.ClassLevel levelOne = new Converter.ClassLevel(List.class, 1);
        Converter.ClassLevel levelZero = new Converter.ClassLevel(List.class, 0);
        assertTrue("Lower level should sort before higher level", levelZero.compareTo(levelOne) < 0);

        // Same level, class vs interface: class should come first
        Converter.ClassLevel classLevel = new Converter.ClassLevel(ArrayList.class, 0);
        Converter.ClassLevel interfaceLevel = new Converter.ClassLevel(List.class, 0);
        assertTrue("Class should sort before interface at same level", classLevel.compareTo(interfaceLevel) < 0);
        assertTrue("Interface should sort after class at same level", interfaceLevel.compareTo(classLevel) > 0);

        // Same level, both classes: alphabetical order of class name
        Converter.ClassLevel aLevel = new Converter.ClassLevel(Apple.class, 0);
        Converter.ClassLevel bLevel = new Converter.ClassLevel(Banana.class, 0);
        assertTrue("Apple should sort before Banana alphabetically", aLevel.compareTo(bLevel) < 0);
    }

    // Helper classes for alphabetical ordering test
    private static class Apple {}
    private static class Banana {}

    @Test
    public void testGetInheritedConverterCachesResult() {
        Converter c = new Converter(new SimpleOptions());

        // First conversion uses inheritance (TreeMap → String)
        TreeMap<String, Object> map = new TreeMap<>();
        map.put("a", 1);
        String first = c.convert(map, String.class);
        assertNotNull(first);

        // The internal cache should now contain a direct entry for TreeMap → String.
        // Verify that the direct‑conversion query now returns true.
        assertTrue(c.isDirectConversionSupportedFor(TreeMap.class, String.class));
    }
}
