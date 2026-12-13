package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter.ClassLevel;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URI;
import java.net.URL;
import java.nio.ByteBuffer;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

import static org.junit.Assert.*;

public class ConverterTest {

    /**
     * Minimal {@link ConverterOptions} implementation used for all tests.
     */
    private static final ConverterOptions SIMPLE_OPTIONS = new ConverterOptions() {
        @Override public ZoneId getZoneId() { return null; }
        @Override public Locale getLocale() { return null; }
        @Override public java.nio.charset.Charset getCharset() { return null; }
        @Override public ClassLoader getClassLoader() { return null; }
        @Override public <T> T getCustomOption(String name) { return null; }
        @Override public TimeZone getTimeZone() { return null; }
        @Override public Character trueChar() { return null; }
        @Override public Character falseChar() { return null; }
        @Override public Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> getConverterOverrides() {
            return Collections.emptyMap();
        }
    };

    /**
     * ------------------------------------------------------------------------
     * 1.  Public API extraction – sanity check that all expected public methods
     *     exist with the correct signatures.
     * ------------------------------------------------------------------------
     */
    @Test
    public void testPublicMethodSignatures() throws NoSuchMethodException {
        // getOptions()
        assertNotNull(Converter.class.getMethod("getOptions"));
        // convert(Object,Class)
        assertNotNull(Converter.class.getMethod("convert", Object.class, Class.class));
        // isDirectConversionSupportedFor(Class,Class)
        assertNotNull(Converter.class.getMethod("isDirectConversionSupportedFor", Class.class, Class.class));
        // isConversionSupportedFor(Class,Class)
        assertNotNull(Converter.class.getMethod("isConversionSupportedFor", Class.class, Class.class));
        // allSupportedConversions()
        assertNotNull(Converter.class.getMethod("allSupportedConversions"));
        // getSupportedConversions()
        assertNotNull(Converter.class.getMethod("getSupportedConversions"));
        // addConversion(Class,Class,Convert)
        assertNotNull(Converter.class.getMethod("addConversion", Class.class, Class.class, Convert.class));
    }

    /**
     * ------------------------------------------------------------------------
     * 2.  Basic conversion functionality – a handful of representative
     *     conversions from the built‑in factory map.
     * ------------------------------------------------------------------------
     */
    @Test
    public void testBasicConversions() {
        Converter converter = new Converter(SIMPLE_OPTIONS);

        // String -> Integer
        Integer intValue = converter.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), intValue);

        // String -> Boolean (true for non‑zero)
        Boolean boolTrue = converter.convert("42", Boolean.class);
        assertTrue(boolTrue);
        Boolean boolFalse = converter.convert("0", Boolean.class);
        assertFalse(boolFalse);

        // String -> BigDecimal
        BigDecimal bd = converter.convert("12.34", BigDecimal.class);
        assertEquals(new BigDecimal("12.34"), bd);

        // Long -> Date
        long now = System.currentTimeMillis();
        Date date = converter.convert(now, Date.class);
        assertEquals(new Date(now), date);

        // Map with value key -> Double
        Map<String, Object> map = new HashMap<>();
        map.put("_v", "3.14");
        Double d = converter.convert(map, Double.class);
        assertEquals(Double.valueOf(3.14), d);
    }

    /**
     * ------------------------------------------------------------------------
     * 3.  Edge‑case handling – null arguments, primitive target promotion,
     *     and unsupported conversion detection.
     * ------------------------------------------------------------------------
     */
    @Test(expected = IllegalArgumentException.class)
    public void testConvertNullTargetType() {
        Converter converter = new Converter(SIMPLE_OPTIONS);
        converter.convert("anything", null); // should throw
    }

    @Test
    public void testConvertNullSource() {
        Converter converter = new Converter(SIMPLE_OPTIONS);
        // Null source to wrapper type should yield null
        String s = converter.convert(null, String.class);
        assertNull(s);

        // Null source to primitive wrapper (e.g., Integer) should yield null
        Integer i = converter.convert(null, Integer.class);
        assertNull(i);

        // Null source to primitive int – the factory provides a zero default
        int primitiveInt = converter.convert(null, int.class);
        assertEquals(0, primitiveInt);
    }

    @Test
    public void testPrimitiveTargetPromotion() {
        Converter converter = new Converter(SIMPLE_OPTIONS);
        // Target primitive double – internal promotion to Double wrapper
        double d = converter.convert("2.5", double.class);
        assertEquals(2.5, d, 0.000001);
    }

    @Test
    public void testUnsupportedConversion() {
        Converter converter = new Converter(SIMPLE_OPTIONS);
        // There is no conversion from String to URI in the factory (actually there is),
        // so we use an arbitrary unsupported pair, e.g., String -> Thread
        try {
            converter.convert("foo", Thread.class);
            fail("Expected IllegalArgumentException for unsupported conversion");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Unsupported conversion"));
        }
    }

    /**
     * ------------------------------------------------------------------------
     * 4.  Direct vs. inherited conversion support checks.
     * ------------------------------------------------------------------------
     */
    @Test
    public void testDirectConversionSupported() {
        Converter converter = new Converter(SIMPLE_OPTIONS);
        assertTrue(converter.isDirectConversionSupportedFor(String.class, Integer.class));
        assertFalse(converter.isDirectConversionSupportedFor(String.class, Thread.class));
    }

    @Test
    public void testConversionSupportedViaInheritance() {
        Converter converter = new Converter(SIMPLE_OPTIONS);
        // HashMap is a Map – there is a direct conversion from Map to String,
        // but not from HashMap to String. Inheritance should make it supported.
        assertTrue(converter.isConversionSupportedFor(HashMap.class, String.class));
        // Direct check should be false because HashMap->String is not a direct entry
        assertFalse(converter.isDirectConversionSupportedFor(HashMap.class, String.class));
    }

    /**
     * ------------------------------------------------------------------------
     * 5.  User‑added conversion overrides – ensure they take precedence over
     *     factory conversions and are remembered.
     * ------------------------------------------------------------------------
     */
    @Test
    public void testUserAddedConversionOverridesFactory() {
        Converter converter = new Converter(SIMPLE_OPTIONS);
        // Override String -> Integer to return the length of the string
        Convert<Integer> lengthConverter = (from, c) -> ((String) from).length();
        converter.addConversion(String.class, Integer.class, lengthConverter);

        Integer result = converter.convert("abcd", Integer.class);
        assertEquals(Integer.valueOf(4), result); // length, not numeric parsing

        // The direct‑conversion check must now be true for the overridden mapping
        assertTrue(converter.isDirectConversionSupportedFor(String.class, Integer.class));
    }

    /**
     * ------------------------------------------------------------------------
     * 6.  allSupportedConversions() and getSupportedConversions()
     * ------------------------------------------------------------------------
     */
    @Test
    public void testAllSupportedConversionsStructure() {
        Converter converter = new Converter(SIMPLE_OPTIONS);
        Map<Class<?>, Set<Class<?>>> all = converter.allSupportedConversions();

        // Spot‑check a few expected entries
        assertTrue(all.containsKey(String.class));
        Set<Class<?>> stringTargets = all.get(String.class);
        assertTrue(stringTargets.contains(Integer.class));
        assertTrue(stringTargets.contains(Boolean.class));
        assertTrue(stringTargets.contains(BigDecimal.class));

        // Verify that a user‑added conversion appears
        Convert<Integer> dummy = (from, c) -> 0;
        converter.addConversion(String.class, Integer.class, dummy);
        Map<Class<?>, Set<Class<?>>> allAfter = converter.allSupportedConversions();
        // The set must still contain Integer.class for String.class (no duplicate issue)
        assertTrue(allAfter.get(String.class).contains(Integer.class));
    }

    @Test
    public void testGetSupportedConversionsNames() {
        Converter converter = new Converter(SIMPLE_OPTIONS);
        Map<String, Set<String>> nameMap = converter.getSupportedConversions();

        // Verify that the key for String exists and contains "Integer"
        assertTrue(nameMap.containsKey("String"));
        Set<String> stringTargets = nameMap.get("String");
        assertTrue(stringTargets.contains("Integer"));
        assertTrue(stringTargets.contains("Boolean"));
    }

    /**
     * ------------------------------------------------------------------------
     * 7.  Private static helpers exercised indirectly.
     * ------------------------------------------------------------------------
     */
    @Test
    public void testIdentityFunctionUsedForSameTypeConversion() {
        Converter converter = new Converter(SIMPLE_OPTIONS);
        String original = "test";
        // Converting a String to String should return the same instance (identity)
        String converted = converter.convert(original, String.class);
        assertSame(original, converted);
    }

    /**
     * ------------------------------------------------------------------------
     * 8.  ClassLevel comparison – basic ordering rules.
     * ------------------------------------------------------------------------
     */
    @Test
    public void testClassLevelComparison() {
        ClassLevel level0 = new ClassLevel(String.class, 0);
        ClassLevel level1 = new ClassLevel(Object.class, 1);
        ClassLevel level2 = new ClassLevel(Serializable.class, 1); // interface

        // level0 < level1 because level number is lower
        assertTrue(level0.compareTo(level1) < 0);

        // Same level: class before interface
        assertTrue(level1.compareTo(level2) < 0);

        // Same level and same kind: compare by name
        ClassLevel anotherLevel1 = new ClassLevel(Number.class, 1);
        int cmp = level1.compareTo(anotherLevel1);
        // Object name > Number name alphabetically
        assertTrue(cmp > 0);
    }

    /**
     * ------------------------------------------------------------------------
     * 9.  Verify that the internal cache for super‑classes/interfaces works.
     * ------------------------------------------------------------------------
     */
    @Test
    public void testSuperClassCachePopulation() throws Exception {
        // Force a lookup for a class with a known hierarchy
        Converter converter = new Converter(SIMPLE_OPTIONS);
        // Access the private static method via reflection
        java.lang.reflect.Method method = Converter.class.getDeclaredMethod("getSuperClassesAndInterfaces", Class.class);
        method.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<ClassLevel> result = (Set<ClassLevel>) method.invoke(null, ArrayList.class);
        // Should contain List (interface) and AbstractList (superclass) etc.
        boolean hasList = result.stream().anyMatch(cl -> cl.clazz.equals(List.class));
        boolean hasAbstractList = result.stream().anyMatch(cl -> cl.clazz.equals(AbstractList.class));
        assertTrue(hasList);
        assertTrue(hasAbstractList);
    }

    /**
     * ------------------------------------------------------------------------
     * 10.  Verify that addConversion returns the previous conversion (if any).
     * ------------------------------------------------------------------------
     */
    @Test
    public void testAddConversionReturnsPrevious() {
        Converter converter = new Converter(SIMPLE_OPTIONS);
        Convert<Integer> first = (from, c) -> 1;
        Convert<Integer> second = (from, c) -> 2;
        // First addition – should return null (no previous)
        assertNull(converter.addConversion(String.class, Integer.class, first));
        // Second addition – should return the first conversion
        Convert<?> previous = converter.addConversion(String.class, Integer.class, second);
        assertSame(first, previous);
    }
}
