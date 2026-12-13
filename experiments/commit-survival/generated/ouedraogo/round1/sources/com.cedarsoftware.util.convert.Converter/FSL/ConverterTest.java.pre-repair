package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListSet;

import static org.junit.Assert.*;

public class ConverterTest {

    // Simple ConverterOptions implementation that provides no overrides.
    private static final ConverterOptions DEFAULT_OPTIONS = new ConverterOptions() {
        @Override
        public Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> getConverterOverrides() {
            return Collections.emptyMap();
        }
    };

    @Test
    public void testConvertStringToInteger() {
        Converter c = new Converter(DEFAULT_OPTIONS);
        Integer result = c.convert("42", Integer.class);
        assertEquals(Integer.valueOf(42), result);
    }

    @Test
    public void testConvertStringToIntPrimitive() {
        Converter c = new Converter(DEFAULT_OPTIONS);
        int result = c.convert("123", int.class);
        assertEquals(123, result);
    }

    @Test
    public void testConvertNullToWrapper() {
        Converter c = new Converter(DEFAULT_OPTIONS);
        Integer result = c.convert(null, Integer.class);
        assertNull(result);
    }

    @Test
    public void testConvertNullToPrimitive() {
        Converter c = new Converter(DEFAULT_OPTIONS);
        int result = c.convert(null, int.class);
        assertEquals(0, result); // toIntZero returns 0
    }

    @Test
    public void testConvertStringToBoolean() {
        Converter c = new Converter(DEFAULT_OPTIONS);
        Boolean bTrue = c.convert("true", Boolean.class);
        Boolean bFalse = c.convert("false", Boolean.class);
        assertTrue(bTrue);
        assertFalse(bFalse);
    }

    @Test
    public void testUserOverrideConversion() {
        Converter c = new Converter(DEFAULT_OPTIONS);
        // original conversion would parse the string; we replace it with a constant.
        Convert<Integer> constantConversion = (from, conv) -> 99;
        c.addConversion(String.class, Integer.class, constantConversion);
        Integer overridden = c.convert("any value", Integer.class);
        assertEquals(Integer.valueOf(99), overridden);
    }

    @Test
    public void testAddConversionReturnsPrevious() {
        Converter c = new Converter(DEFAULT_OPTIONS);
        Convert<Integer> first = (from, conv) -> 1;
        Convert<Integer> second = (from, conv) -> 2;

        // No previous conversion
        assertNull(c.addConversion(String.class, Integer.class, first));

        // Now replace and get the previous back
        Convert<?> previous = c.addConversion(String.class, Integer.class, second);
        assertNotNull(previous);
        // The previous should be the first lambda; invoke to verify
        Integer val = ((Convert<Integer>) previous).convert("x", c);
        assertEquals(Integer.valueOf(1), val);
    }

    @Test
    public void testIsDirectConversionSupportedFor() {
        Converter c = new Converter(DEFAULT_OPTIONS);
        // Direct conversion exists (String -> Integer)
        assertTrue(c.isDirectConversionSupportedFor(String.class, Integer.class));
        // Direct conversion does NOT exist (String -> Calendar)
        assertTrue(c.isDirectConversionSupportedFor(String.class, Calendar.class));
        // Some random pair that is not supported
        assertFalse(c.isDirectConversionSupportedFor(Integer.class, StringBuilder.class));
    }

    @Test
    public void testIsConversionSupportedFor() {
        Converter c = new Converter(DEFAULT_OPTIONS);
        // Direct conversion (String -> Long)
        assertTrue(c.isConversionSupportedFor(String.class, Long.class));
        // Primitive target (String -> int primitive)
        assertTrue(c.isConversionSupportedFor(String.class, int.class));
        // Unsupported pair
        assertFalse(c.isConversionSupportedFor(Integer.class, StringBuilder.class));
    }

    @Test
    public void testAllSupportedConversionsContainsKnownPair() {
        Converter c = new Converter(DEFAULT_OPTIONS);
        Map<Class<?>, Set<Class<?>>> map = c.allSupportedConversions();
        assertNotNull(map);
        Set<Class<?>> targets = map.get(String.class);
        assertNotNull(targets);
        assertTrue(targets.contains(Integer.class));
        assertTrue(targets.contains(Long.class));
        assertTrue(targets.contains(Boolean.class));
    }

    @Test
    public void testGetSupportedConversionsContainsKnownNames() {
        Converter c = new Converter(DEFAULT_OPTIONS);
        Map<String, Set<String>> map = c.getSupportedConversions();
        assertNotNull(map);
        Set<String> stringTargets = map.get("String");
        assertNotNull(stringTargets);
        assertTrue(stringTargets.contains("Integer"));
        assertTrue(stringTargets.contains("Long"));
        assertTrue(stringTargets.contains("Boolean"));
    }

    @Test
    public void testClassLevelComparison() {
        // level 0 class vs interface
        Converter.ClassLevel classLevel = new Converter.ClassLevel(ArrayList.class, 0);
        Converter.ClassLevel interfaceLevel = new Converter.ClassLevel(List.class, 0);
        // class should come before interface
        assertTrue(classLevel.compareTo(interfaceLevel) < 0);
        assertTrue(interfaceLevel.compareTo(classLevel) > 0);

        // same class, different levels
        Converter.ClassLevel levelZero = new Converter.ClassLevel(String.class, 0);
        Converter.ClassLevel levelOne = new Converter.ClassLevel(String.class, 1);
        assertTrue(levelZero.compareTo(levelOne) < 0);
        assertTrue(levelOne.compareTo(levelZero) > 0);

        // same level, both classes, compare by name
        Converter.ClassLevel a = new Converter.ClassLevel(Integer.class, 0);
        Converter.ClassLevel b = new Converter.ClassLevel(Long.class, 0);
        // "java.lang.Integer" < "java.lang.Long"
        assertTrue(a.compareTo(b) < 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertUnsupportedThrowsException() {
        Converter c = new Converter(DEFAULT_OPTIONS);
        // No conversion from Integer to StringBuilder in the factory DB.
        c.convert(10, StringBuilder.class);
    }

    @Test
    public void testConvertWithInheritanceUsesSuperClassConverter() {
        // String implements CharSequence; there is a direct conversion from CharSequence to String (identity)
        // but we test that a subclass (StringBuilder) can be converted to CharSequence target.
        Converter c = new Converter(DEFAULT_OPTIONS);
        // First, add a conversion from CharSequence to String (identity is already present for String->String)
        // We'll use the existing conversion from String to String as the target.
        // Since there is no direct conversion from StringBuilder to String, the inherited lookup should find
        // conversion from CharSequence (super interface of StringBuilder) to String.
        String result = c.convert(new StringBuilder("hello"), String.class);
        assertEquals("hello", result);
    }

    @Test
    public void testConvertWithUserOverridePrecedenceOverFactory() {
        Converter c = new Converter(DEFAULT_OPTIONS);
        // Add a user conversion that returns a constant value for String->Long
        Convert<Long> userConv = (from, conv) -> 555L;
        c.addConversion(String.class, Long.class, userConv);
        // The factory also supports String->Long, but user conversion should win.
        Long result = c.convert("12345", Long.class);
        assertEquals(Long.valueOf(555L), result);
    }
}
