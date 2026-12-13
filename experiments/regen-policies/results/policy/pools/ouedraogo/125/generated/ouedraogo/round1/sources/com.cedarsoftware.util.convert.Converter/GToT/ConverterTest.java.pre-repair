package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.LRUCache;
import org.junit.Test;

import java.nio.charset.Charset;
import java.time.ZoneId;
import java.util.*;

import static org.junit.Assert.*;

public class ConverterTest {

    /** -----------------------------------------------------------------------
     *  Helper implementation of the {@link ConverterOptions} interface used for
     *  constructing a {@link Converter} in the test suite.
     *  ----------------------------------------------------------------------- */
    private static class TestConverterOptions implements ConverterOptions {
        @Override public ZoneId getZoneId() { return ZoneId.systemDefault(); }
        @Override public Locale getLocale() { return Locale.getDefault(); }
        @Override public Charset getCharset() { return Charset.defaultCharset(); }
        @Override public ClassLoader getClassLoader() { return Thread.currentThread().getContextClassLoader(); }
        @Override public <T> T getCustomOption(String name) { return null; }
        @Override public TimeZone getTimeZone() { return TimeZone.getDefault(); }
        @Override public Character trueChar() { return 'T'; }
        @Override public Character falseChar() { return 'F'; }
        @Override public Map<Converter.ConversionPair, Convert<?>> getConverterOverrides() {
            return new HashMap<>();
        }
    }

    /** -----------------------------------------------------------------------
     *  Simple enum used for EnumSet related tests.
     *  ----------------------------------------------------------------------- */
    private enum Day { MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY }

    /** -----------------------------------------------------------------------
     *  1. List all public methods (extracted manually for reference):
     *
     *  - Converter(ConverterOptions options)
     *  - ConverterOptions getOptions()
     *  - <T> T convert(Object from, Class<T> toType)
     *  - boolean isCollectionConversionSupported(Class<?> sourceType, Class<?> target)
     *  - boolean isSimpleTypeConversionSupported(Class<?> source, Class<?> target)
     *  - boolean isDirectConversionSupported(Class<?> source, Class<?> target)
     *  - boolean isConversionSupportedFor(Class<?> source, Class<?> target)
     *  - Map<Class<?>, Set<Class<?>>> allSupportedConversions()
     *  - Map<String, Set<String>> getSupportedConversions()
     *  - Convert<?> addConversion(Class<?> source, Class<?> target, Convert<?> conversionFunction)
     *  - static <T> T identity(T from, Converter converter)
     *  ----------------------------------------------------------------------- */

    /** -----------------------------------------------------------------------
     *  Basic conversion tests – covering normal, null, and primitive handling.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testBasicStringToIntegerConversion() {
        Converter converter = new Converter(new TestConverterOptions());
        Integer result = converter.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), result);
    }

    @Test
    public void testNullSourceReturnsDefaultForPrimitiveInt() {
        Converter converter = new Converter(new TestConverterOptions());
        int result = converter.convert(null, int.class);
        assertEquals(0, result);
    }

    @Test
    public void testNullSourceReturnsDefaultForPrimitiveBoolean() {
        Converter converter = new Converter(new TestConverterOptions());
        boolean result = converter.convert(null, boolean.class);
        assertFalse(result);
    }

    @Test
    public void testNullSourceReturnsDefaultForPrimitiveChar() {
        Converter converter = new Converter(new TestConverterOptions());
        char result = converter.convert(null, char.class);
        assertEquals('\u0000', result);
    }

    @Test
    public void testNullSourceReturnsNullForReferenceType() {
        Converter converter = new Converter(new TestConverterOptions());
        String result = converter.convert(null, String.class);
        assertNull(result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertWithNullTargetClassThrows() {
        Converter converter = new Converter(new TestConverterOptions());
        converter.convert("123", null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUnsupportedConversionThrows() {
        Converter converter = new Converter(new TestConverterOptions());
        // Object has no built‑in conversion to Integer
        converter.convert(new Object(), Integer.class);
    }

    /** -----------------------------------------------------------------------
     *  Collection conversion tests – array ⇆ collection and EnumSet handling.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testArrayToListConversion() {
        Converter converter = new Converter(new TestConverterOptions());
        String[] source = {"alpha", "beta", "gamma"};
        List<String> result = converter.convert(source, List.class);
        assertEquals(Arrays.asList("alpha", "beta", "gamma"), result);
    }

    @Test
    public void testListToArrayConversion() {
        Converter converter = new Converter(new TestConverterOptions());
        List<Integer> source = Arrays.asList(1, 2, 3);
        Integer[] result = converter.convert(source, Integer[].class);
        assertArrayEquals(new Integer[]{1, 2, 3}, result);
    }

    @Test
    public void testArrayToEnumSetConversion() {
        Converter converter = new Converter(new TestConverterOptions());
        Day[] source = {Day.MONDAY, Day.FRIDAY};
        @SuppressWarnings("unchecked")
        EnumSet<Day> result = (EnumSet<Day>) (Object) converter.convert(source, Day.class);
        assertTrue(result.contains(Day.MONDAY));
        assertTrue(result.contains(Day.FRIDAY));
        assertEquals(2, result.size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEnumSetTargetClassIsRejected() {
        Converter converter = new Converter(new TestConverterOptions());
        Day[] source = {Day.MONDAY};
        // Passing EnumSet.class directly is illegal – the API expects the enum type.
        converter.convert(source, EnumSet.class);
    }

    /** -----------------------------------------------------------------------
     *  isCollectionConversionSupported edge‑case tests.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testIsCollectionConversionSupportedPositiveCases() {
        Converter converter = new Converter(new TestConverterOptions());

        assertTrue(converter.isCollectionConversionSupported(String[].class, List.class));
        assertTrue(converter.isCollectionConversionSupported(List.class, String[].class));
        assertTrue(converter.isCollectionConversionSupported(Day[].class, Day.class)); // enum → EnumSet
    }

    @Test
    public void testIsCollectionConversionSupportedNegativeCases() {
        Converter converter = new Converter(new TestConverterOptions());

        assertFalse(converter.isCollectionConversionSupported(Integer.class, List.class));
        assertFalse(converter.isCollectionConversionSupported(String.class, String.class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testIsCollectionConversionSupportedThrowsOnEnumSetTarget() {
        Converter converter = new Converter(new TestConverterOptions());
        converter.isCollectionConversionSupported(String[].class, EnumSet.class);
    }

    /** -----------------------------------------------------------------------
     *  Simple‑type conversion support tests.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testIsSimpleTypeConversionSupported() {
        Converter converter = new Converter(new TestConverterOptions());

        assertTrue(converter.isSimpleTypeConversionSupported(String.class, Integer.class));
        assertTrue(converter.isSimpleTypeConversionSupported(Integer.class, Number.class));
        assertFalse(converter.isSimpleTypeConversionSupported(String[].class, Integer[].class));
        assertFalse(converter.isSimpleTypeConversionSupported(List.class, Set.class));
    }

    /** -----------------------------------------------------------------------
     *  Direct conversion support tests – includes collection conversion.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testIsDirectConversionSupported() {
        Converter converter = new Converter(new TestConverterOptions());

        // Direct map entry (String → Integer)
        assertTrue(converter.isDirectConversionSupported(String.class, Integer.class));

        // Collection conversion (array → List) is considered direct
        assertTrue(converter.isDirectConversionSupported(String[].class, List.class));

        // Array‑to‑array where component conversion exists
        assertTrue(converter.isDirectConversionSupported(String[].class, Integer[].class));

        // No direct conversion for unrelated types
        assertFalse(converter.isDirectConversionSupported(Object.class, Day.class));
    }

    /** -----------------------------------------------------------------------
     *  General conversion support tests – inheritance based.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testIsConversionSupportedForInheritance() {
        Converter converter = new Converter(new TestConverterOptions());

        // Integer → Number is supported via inheritance
        assertTrue(converter.isConversionSupportedFor(Integer.class, Number.class));

        // String → CharSequence (String is a CharSequence)
        assertTrue(converter.isConversionSupportedFor(String.class, CharSequence.class));

        // Array component conversion needed
        assertTrue(converter.isConversionSupportedFor(String[].class, Integer[].class));

        // Unsupported pair
        assertFalse(converter.isConversionSupportedFor(Object.class, Day.class));
    }

    /** -----------------------------------------------------------------------
     *  addConversion – custom conversion and overriding built‑in conversion.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testAddCustomConversionAndOverride() {
        Converter converter = new Converter(new TestConverterOptions());

        // Custom conversion: String "yes"/"no" → Boolean
        converter.addConversion(String.class, Boolean.class, (from, conv, target) -> {
            String s = (String) from;
            return Boolean.valueOf("yes".equalsIgnoreCase(s));
        });

        Boolean yes = converter.convert("yes", Boolean.class);
        Boolean no = converter.convert("no", Boolean.class);
        assertTrue(yes);
        assertFalse(no);

        // Override built‑in String → Integer conversion
        converter.addConversion(String.class, Integer.class, (from, conv, target) -> 999);
        Integer overridden = converter.convert("12345", Integer.class);
        assertEquals(Integer.valueOf(999), overridden);
    }

    /** -----------------------------------------------------------------------
     *  identity static method test.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testIdentityReturnsSameInstance() {
        Converter converter = new Converter(new TestConverterOptions());
        String original = "identity-test";
        String result = Converter.identity(original, converter);
        assertSame(original, result);
    }

    /** -----------------------------------------------------------------------
     *  getSupportedConversions – sanity check that a known mapping exists.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testGetSupportedConversionsContainsStringToInteger() {
        Converter converter = new Converter(new TestConverterOptions());
        Map<String, Set<String>> map = converter.getSupportedConversions();
        Set<String> targets = map.get("String");
        assertNotNull("String should be a source key", targets);
        assertTrue("String should be convertible to Integer", targets.contains("Integer"));
    }

    /** -----------------------------------------------------------------------
     *  allSupportedConversions – basic structural validation.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testAllSupportedConversionsStructure() {
        Converter converter = new Converter(new TestConverterOptions());
        Map<Class<?>, Set<Class<?>>> map = converter.allSupportedConversions();
        assertTrue(map.containsKey(String.class));
        assertTrue(map.get(String.class).contains(Integer.class));
    }

    /** -----------------------------------------------------------------------
     *  getOptions – ensure the options object passed to the constructor is
     *  returned unchanged.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testGetOptionsReturnsProvidedInstance() {
        TestConverterOptions opts = new TestConverterOptions();
        Converter converter = new Converter(opts);
        assertSame(opts, converter.getOptions());
    }
}
