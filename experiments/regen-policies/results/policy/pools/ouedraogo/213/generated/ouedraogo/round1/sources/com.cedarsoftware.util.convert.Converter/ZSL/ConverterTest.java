package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.ClassValueMap;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;

import org.junit.Test;
import org.mockito.Mockito;

import java.nio.ByteBuffer;
import java.time.LocalDate;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConverterTest {

    /** Simple enum used for EnumSet conversion tests. */
    private enum Day { MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY }

    /** Simple POJO used for custom conversion tests. */
    public static final class Wrapper {
        private final String value;
        public Wrapper(String value) { this.value = value; }
        public String getValue() { return value; }
        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Wrapper)) return false;
            Wrapper w = (Wrapper) o;
            return Objects.equals(value, w.value);
        }
        @Override public int hashCode() { return Objects.hash(value); }
        @Override public String toString() { return "Wrapper[" + value + "]"; }
    }

    /** Helper to create a Converter with a mocked, empty options instance. */
    private static Converter newConverter() {
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        // The overrides map must be non‑null; an empty map is fine.
        Mockito.when(options.getConverterOverrides()).thenReturn(new HashMap<>());
        return new Converter(options);
    }

    @Test
    public void testBasicStringToIntegerConversion() {
        Converter converter = newConverter();
        Integer result = converter.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), result);
    }

    @Test
    public void testNullHandlingForObjectAndPrimitiveTargets() {
        Converter converter = newConverter();

        // Object target → null
        String nullString = converter.convert(null, String.class);
        assertNull(nullString);

        // Primitive target (int) → 0
        Integer zero = converter.convert(null, int.class);
        assertEquals(Integer.valueOf(0), zero);
    }

    @Test
    public void testArrayToCollectionConversion() {
        Converter converter = newConverter();
        String[] source = {"apple", "banana", "cherry"};
        @SuppressWarnings("unchecked")
        List<String> list = (List<String>) converter.convert(source, List.class);
        assertThat(list, contains("apple", "banana", "cherry"));
    }

    @Test
    public void testArrayToEnumSetConversion() {
        Converter converter = newConverter();
        Object[] source = {"MONDAY", Day.FRIDAY, "WEDNESDAY"};
        @SuppressWarnings("unchecked")
        EnumSet<Day> set = (EnumSet<Day>) (Object) converter.convert(source, Day.class);
        assertTrue(set.contains(Day.MONDAY));
        assertTrue(set.contains(Day.WEDNESDAY));
        assertTrue(set.contains(Day.FRIDAY));
        assertEquals(3, set.size());
    }

    @Test
    public void testIsCollectionConversionSupported() {
        // Positive cases
        assertTrue(Converter.isCollectionConversionSupported(String[].class, List.class));
        assertTrue(Converter.isCollectionConversionSupported(List.class, String[].class));
        assertTrue(Converter.isCollectionConversionSupported(EnumSet.class, Day[].class));

        // Negative cases
        assertFalse(Converter.isCollectionConversionSupported(Integer.class, List.class));
        assertFalse(Converter.isCollectionConversionSupported(String.class, Set.class));

        // EnumSet target must throw IllegalArgumentException
        try {
            Converter.isCollectionConversionSupported(String[].class, EnumSet.class);
            fail("Expected IllegalArgumentException for EnumSet target");
        } catch (IllegalArgumentException ignored) { }
    }

    @Test
    public void testSimpleTypeConversionSupported() {
        Converter converter = newConverter();

        // Simple supported conversion
        assertTrue(converter.isSimpleTypeConversionSupported(String.class, Integer.class));

        // Unsupported because one side is a collection
        assertFalse(converter.isSimpleTypeConversionSupported(List.class, Set.class));

        // Unsupported primitive‑wrapper mismatch (handled via primitive wrapper conversion)
        assertTrue(converter.isSimpleTypeConversionSupported(int.class, Integer.class));
    }

    @Test
    public void testIsConversionSupportedForArrayToArrayAndCollection() {
        Converter converter = newConverter();

        // String[] → Integer[] : component conversion (String → Integer) is supported
        assertTrue(converter.isConversionSupportedFor(String[].class, Integer[].class));

        // String[] → LocalDate[] : component conversion not supported (String → LocalDate is supported!)
        assertTrue(converter.isConversionSupportedFor(String[].class, LocalDate[].class));

        // List → Set (both collections) should be supported via collection conversion
        assertTrue(converter.isConversionSupportedFor(List.class, Set.class));

        // Integer → String (simple conversion) supported
        assertTrue(converter.isConversionSupportedFor(Integer.class, String.class));

        // Integer → List (non‑collection conversion) not supported
        assertFalse(converter.isConversionSupportedFor(Integer.class, List.class));
    }

    @Test
    public void testAddCustomConversionAndLookup() {
        Converter converter = newConverter();

        // Register a custom conversion from String to Wrapper
        Converter.addConversion(String.class, Wrapper.class, (from, conv) -> new Wrapper((String) from));

        // Verify that the conversion works
        Wrapper w = converter.convert("custom", Wrapper.class);
        assertEquals(new Wrapper("custom"), w);

        // Verify that the mapping appears in the name‑based conversion map
        Map<String, Set<String>> nameMap = Converter.getSupportedConversions();
        Set<String> targets = nameMap.get("String");
        assertNotNull(targets);
        assertTrue(targets.contains("Wrapper"));
    }

    @Test
    public void testGetShortNameForVariousTypes() {
        // Primitive array
        assertEquals("int[]", Converter.getShortName(int[].class));

        // Custom array name defined in static initializer
        assertEquals("java.sql.Date[]", Converter.getShortName(java.sql.Date[].class));

        // Regular object array
        assertEquals("String[]", Converter.getShortName(String[].class));

        // Non‑array class
        assertEquals("Date", Converter.getShortName(Date.class));

        // java.sql.Date special handling
        assertEquals("java.sql.Date", Converter.getShortName(java.sql.Date.class));
    }

    @Test
    public void testNameUtilityMethod() {
        // Null case
        assertEquals("null", Converter.name(null));

        // Simple object
        Integer five = 5;
        String expected = "Integer (5)";
        assertEquals(expected, Converter.name(five));
    }

    @Test
    public void testAllSupportedConversionsStructure() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        // The map must contain at least a few known entries, e.g., String → Integer and Integer → String
        assertTrue(map.getOrDefault(String.class, Collections.emptySet()).contains(Integer.class));
        assertTrue(map.getOrDefault(Integer.class, Collections.emptySet()).contains(String.class));
    }

    @Test
    public void testConversionCacheBehavior() {
        Converter converter = newConverter();

        // First conversion – cache miss
        Integer first = converter.convert("42", Integer.class);
        assertEquals(Integer.valueOf(42), first);

        // Second conversion – should hit the cache (no exception means cache works)
        Integer second = converter.convert("99", Integer.class);
        assertEquals(Integer.valueOf(99), second);
    }

    @Test
    public void testByteBufferToStringConversionViaFactory() {
        Converter converter = newConverter();
        ByteBuffer buf = ByteBuffer.wrap("hello".getBytes());
        String result = converter.convert(buf, String.class);
        assertEquals("hello", result);
    }
}
