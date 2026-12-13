package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.ClassValueMap;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;

import java.math.BigInteger;
import java.util.*;

import static org.junit.Assert.*;

public class ConverterTest {

    /** Simple enum used for collection‑conversion tests. */
    private enum Day { MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY }

    /** Minimal stub implementation of ConverterOptions – all defaults are null. */
    private static final ConverterOptions OPTIONS = new ConverterOptions() {};

    /** Helper to create a fresh Converter for each test. */
    private static Converter newConverter() {
        return new Converter(OPTIONS);
    }

    /* ---------------------------------------------------------------------- */
    /*  1. getOptions() – should return the same instance passed to ctor.    */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetOptionsReturnsProvidedInstance() {
        Converter c = new Converter(OPTIONS);
        assertSame("getOptions must return the exact instance supplied", OPTIONS, c.getOptions());
    }

    /* ---------------------------------------------------------------------- */
    /*  2. Basic primitive null handling – null → int gives 0, null → boolean → false */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testConvertNullToPrimitiveReturnsDefaultValues() {
        Converter c = newConverter();

        int intResult = c.convert(null, int.class);
        assertEquals("null → int should be 0", 0, intResult);

        boolean boolResult = c.convert(null, boolean.class);
        assertFalse("null → boolean should be false", boolResult);

        char charResult = c.convert(null, char.class);
        assertEquals("null → char should be '\\u0000'", '\u0000', charResult);
    }

    /* ---------------------------------------------------------------------- */
    /*  3. Simple conversion – String → Integer (uses built‑in conversion). */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testConvertStringToInteger() {
        Converter c = newConverter();
        Integer i = c.convert("12345", Integer.class);
        assertEquals(Integer.valueOf(12345), i);
    }

    /* ---------------------------------------------------------------------- */
    /*  4. Unsupported conversion – expect IllegalArgumentException.         */
    /* ---------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testUnsupportedConversionThrowsException() {
        Converter c = newConverter();
        // No conversion from StringBuilder to UUID exists in the built‑in map.
        c.convert(new StringBuilder("abc"), UUID.class);
    }

    /* ---------------------------------------------------------------------- */
    /*  5. Custom conversion – addConversion overrides built‑in behavior.   */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testAddCustomConversionOverridesExisting() {
        Converter c = newConverter();

        // Verify default behavior first (String → Boolean yields false for "no")
        Boolean before = c.convert("true", Boolean.class);
        assertTrue(before);

        // Register a custom conversion that always returns Boolean.FALSE
        Convert<Boolean> alwaysFalse = (from, conv) -> Boolean.FALSE;
        Converter.addConversion(String.class, Boolean.class, alwaysFalse);

        Boolean after = c.convert("true", Boolean.class);
        assertFalse("Custom conversion should override built‑in conversion", after);
    }

    /* ---------------------------------------------------------------------- */
    /*  6. isCollectionConversionSupported – various scenarios.               */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testIsCollectionConversionSupportedVarious() {
        // Array → Collection
        assertTrue(Converter.isCollectionConversionSupported(String[].class, List.class));

        // Collection → Array
        assertTrue(Converter.isCollectionConversionSupported(ArrayList.class, int[].class));

        // Array → Array (different component types)
        assertTrue(Converter.isCollectionConversionSupported(String[].class, Integer[].class));

        // EnumSet target – should throw IllegalArgumentException
        try {
            Converter.isCollectionConversionSupported(String[].class, EnumSet.class);
            fail("Expected IllegalArgumentException for EnumSet target");
        } catch (IllegalArgumentException ignored) {
        }

        // Enum target – source array should be supported (conversion to EnumSet)
        assertTrue(Converter.isCollectionConversionSupported(String[].class, Day.class));

        // EnumSet source → Collection
        EnumSet<Day> set = EnumSet.of(Day.MONDAY, Day.FRIDAY);
        assertTrue(Converter.isCollectionConversionSupported(set.getClass(), List.class));
    }

    /* ---------------------------------------------------------------------- */
    /*  7. isSimpleTypeConversionSupported – primitive / wrapper handling.   */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testIsSimpleTypeConversionSupported() {
        Converter c = newConverter();

        // Simple supported conversion
        assertTrue(c.isSimpleTypeConversionSupported(String.class, Integer.class));

        // Unsupported conversion (String → Thread)
        assertFalse(c.isSimpleTypeConversionSupported(String.class, Thread.class));

        // Array types – should be false (delegated to collection logic)
        assertFalse(c.isSimpleTypeConversionSupported(String[].class, Integer[].class));
    }

    /* ---------------------------------------------------------------------- */
    /*  8. isConversionSupportedFor – array‑to‑array with component check. */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testIsConversionSupportedForArrayComponentCheck() {
        Converter c = newConverter();

        // String[] → Integer[] : component conversion is supported
        assertTrue(c.isConversionSupportedFor(String[].class, Integer[].class));

        // String[] → Object[] : always supported (Object is target of any component)
        assertTrue(c.isConversionSupportedFor(String[].class, Object[].class));

        // String[] → Thread[] : component conversion not supported
        assertFalse(c.isConversionSupportedFor(String[].class, Thread[].class));
    }

    /* ---------------------------------------------------------------------- */
    /*  9. getSupportedConversions – verify known mapping appears.          */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetSupportedConversionsContainsKnownEntry() {
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        Set<String> targets = map.get("String");
        assertNotNull("String source should be present", targets);
        assertTrue("String → Integer should be listed", targets.contains("Integer"));
    }

    /* ---------------------------------------------------------------------- */
    /* 10. getShortName – custom array name and default array naming.         */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetShortNameForArrayTypes() {
        // Custom name for java.sql.Date[]
        assertEquals("java.sql.Date[]", Converter.getShortName(java.sql.Date[].class));

        // Default naming for int[]
        assertEquals("int[]", Converter.getShortName(int[].class));

        // Simple class name for non‑array
        assertEquals("String", Converter.getShortName(String.class));
    }

    /* ---------------------------------------------------------------------- */
    /* 11. name(Object) – null handling and formatting.                     */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testNameMethodFormatting() {
        assertEquals("null", invokeName(null));

        String sample = "hello";
        String expected = "String (hello)";
        assertEquals(expected, invokeName(sample));
    }

    /** Reflection helper to call the private static name(Object) method. */
    private static String invokeName(Object obj) {
        try {
            java.lang.reflect.Method m = Converter.class.getDeclaredMethod("name", Object.class);
            m.setAccessible(true);
            return (String) m.invoke(null, obj);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* ---------------------------------------------------------------------- */
    /* 12. EnumSet conversion – array/collection → EnumSet via convert().   */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testConvertArrayToEnumSet() {
        Converter c = newConverter();

        // Mix of enum constants, strings and numeric ordinal values
        Object[] mixed = {Day.MONDAY, "WEDNESDAY", 5, null, "SUNDAY"};
        @SuppressWarnings("unchecked")
        EnumSet<Day> result = (EnumSet<Day>) (Object) c.convert(mixed, Day.class);
        assertEquals(EnumSet.of(Day.MONDAY, Day.WEDNESDAY, Day.FRIDAY, Day.SUNDAY), result);
    }

    /* ---------------------------------------------------------------------- */
    /* 13. Caching behavior – ensure that a second conversion uses cached converter. */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testConversionCaching() throws Exception {
        Converter c = newConverter();

        // First conversion – cache should be empty initially.
        Integer first = c.convert("42", Integer.class);
        assertEquals(Integer.valueOf(42), first);

        // Use reflection to inspect the private cache.
        java.lang.reflect.Field cacheField = Converter.class.getDeclaredField("FULL_CONVERSION_CACHE");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ClassValueMap<ClassValueMap<Convert<?>>> cache = (ClassValueMap<ClassValueMap<Convert<?>>>) cacheField.get(null);
        ClassValueMap<Convert<?>> inner = cache.get(String.class);
        assertNotNull("Cache entry for source String should exist after first conversion", inner);
        Convert<?> cachedConverter = inner.get(Integer.class);
        assertNotNull("Cached converter for String→Integer should be present", cachedConverter);

        // Second conversion – should retrieve the same cached instance.
        Integer second = c.convert("7", Integer.class);
        assertEquals(Integer.valueOf(7), second);
        // Verify that the cached instance is still the same (no new entry created).
        ClassValueMap<Convert<?>> innerAfter = cache.get(String.class);
        Convert<?> cachedAfter = innerAfter.get(Integer.class);
        assertSame("Cached converter instance must be reused", cachedConverter, cachedAfter);
    }

    /* ---------------------------------------------------------------------- */
    /* 14. addConversion clears cache – after adding a new conversion the
         previously cached entry must be removed. */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testAddConversionClearsCache() throws Exception {
        Converter c = newConverter();

        // Populate cache with default conversion (String → Integer)
        c.convert("10", Integer.class);

        // Ensure cache entry exists
        java.lang.reflect.Field cacheField = Converter.class.getDeclaredField("FULL_CONVERSION_CACHE");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ClassValueMap<ClassValueMap<Convert<?>>> cache = (ClassValueMap<ClassValueMap<Convert<?>>>) cacheField.get(null);
        assertNotNull(cache.get(String.class));

        // Add a custom conversion for the same pair
        Convert<Integer> custom = (from, conv) -> 999;
        Converter.addConversion(String.class, Integer.class, custom);

        // Cache for this pair must have been cleared
        assertNull("Cache entry should be cleared after custom conversion", cache.get(String.class));
        // New conversion should be applied
        Integer result = c.convert("any", Integer.class);
        assertEquals(Integer.valueOf(999), result);
    }

    /* ---------------------------------------------------------------------- */
    /* 15. Primitive wrapper handling – converting using primitive target
         type should succeed (int.class). */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testConvertToPrimitiveTargetType() {
        Converter c = newConverter();
        int value = c.convert("123", int.class);
        assertEquals(123, value);
    }

    /* ---------------------------------------------------------------------- */
    /* 16. Null source with non‑primitive target – should return null.      */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testConvertNullToObjectReturnsNull() {
        Converter c = newConverter();
        String s = c.convert(null, String.class);
        assertNull(s);
    }

    /* ---------------------------------------------------------------------- */
    /* 17. Collection conversion – List → Set via convert().                */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testConvertListToSet() {
        Converter c = newConverter();
        List<Integer> list = Arrays.asList(1, 2, 2, 3);
        Set<Integer> set = c.convert(list, Set.class);
        assertEquals(new HashSet<>(Arrays.asList(1, 2, 3)), set);
    }

    /* ---------------------------------------------------------------------- */
    /* 18. Array to Collection conversion – primitive int[] → List<Integer>. */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testConvertIntArrayToList() {
        Converter c = newConverter();
        int[] source = {4, 5, 6};
        List<Integer> list = c.convert(source, List.class);
        assertEquals(Arrays.asList(4, 5, 6), list);
    }

    /* ---------------------------------------------------------------------- */
    /* 19. Verify that isConversionSupportedFor correctly reports false
         for collection‑only conversions when source/target are not collections. */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testIsConversionSupportedForNonCollectionFalse() {
        Converter c = newConverter();
        assertFalse(c.isConversionSupportedFor(String.class, List.class));
        assertFalse(c.isConversionSupportedFor(List.class, String.class));
    }

    /* ---------------------------------------------------------------------- */
    /* 20. Ensure that Unsupported conversion is cached as UNSUPPORTED
         and subsequent calls are fast. */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testUnsupportedConversionIsCached() throws Exception {
        Converter c = newConverter();

        // First attempt – throws exception
        try {
            c.convert("abc", Thread.class);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ignored) {
        }

        // Use reflection to verify cache entry is UNSUPPORTED
        java.lang.reflect.Field cacheField = Converter.class.getDeclaredField("FULL_CONVERSION_CACHE");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ClassValueMap<ClassValueMap<Convert<?>>> cache = (ClassValueMap<ClassValueMap<Convert<?>>>) cacheField.get(null);
        ClassValueMap<Convert<?>> inner = cache.get(String.class);
        assertNotNull(inner);
        Convert<?> cached = inner.get(Thread.class);
        assertNotNull(cached);
        // The cached instance should be the private UNSUPPORTED constant.
        java.lang.reflect.Field unsupportedField = Converter.class.getDeclaredField("UNSUPPORTED");
        unsupportedField.setAccessible(true);
        Convert<?> unsupported = (Convert<?>) unsupportedField.get(null);
        assertSame("Unsupported conversion should be cached as the UNSUPPORTED constant", unsupported, cached);
    }
}
