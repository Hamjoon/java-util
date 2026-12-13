package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URI;
import java.net.URL;
import java.nio.ByteBuffer;
import java.time.*;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConverterTest {

    /** -----------------------------------------------------------------------
     *  Helper: a minimal, non‑mock ConverterOptions implementation.
     * ----------------------------------------------------------------------- */
    private static final ConverterOptions EMPTY_OPTIONS = new ConverterOptions() {
        @Override public Map<Converter.ConversionPair, Convert<?>> getConverterOverrides() {
            return Collections.emptyMap();
        }
    };

    /** -----------------------------------------------------------------------
     *  1.  Basic null‑handling for primitive and object targets.
     * ----------------------------------------------------------------------- */
    @Test
    public void testConvertNullToPrimitiveAndObjectTargets() {
        Converter conv = new Converter(EMPTY_OPTIONS);

        // primitive int → 0
        int i = conv.convert(null, int.class);
        assertEquals(0, i);

        // primitive boolean → false
        boolean b = conv.convert(null, boolean.class);
        assertFalse(b);

        // primitive char → '\0'
        char c = conv.convert(null, char.class);
        assertEquals('\0', c);

        // object target → null
        String s = conv.convert(null, String.class);
        assertNull(s);
    }

    /** -----------------------------------------------------------------------
     *  2.  Simple built‑in conversion (String → Integer) and its default value.
     * ----------------------------------------------------------------------- */
    @Test
    public void testSimpleStringToIntegerConversion() {
        Converter conv = new Converter(EMPTY_OPTIONS);
        Integer result = conv.convert("42", Integer.class);
        assertEquals(Integer.valueOf(42), result);
    }

    /** -----------------------------------------------------------------------
     *  3.  Adding a custom conversion that overrides a built‑in one.
     * ----------------------------------------------------------------------- */
    @Test
    public void testAddCustomConversionOverridesBuiltIn() {
        Converter conv = new Converter(EMPTY_OPTIONS);
        // custom conversion: any String → Integer returns 999
        conv.addConversion(String.class, Integer.class,
                (from, converter, target) -> 999);

        Integer overridden = conv.convert("any string", Integer.class);
        assertEquals(Integer.valueOf(999), overridden);
    }

    /** -----------------------------------------------------------------------
     *  4.  EnumSet conversion from a mixed Object[] source.
     * ----------------------------------------------------------------------- */
    private enum Day { MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY }

    @Test
    @SuppressWarnings("unchecked")
    public void testEnumSetConversionFromArray() {
        Converter conv = new Converter(EMPTY_OPTIONS);
        Object[] source = { Day.MONDAY, "WEDNESDAY", 5 /* Friday (5) */, null };
        // target type must be the enum class, not EnumSet.class
        EnumSet<Day> set = (EnumSet<Day>) (Object) conv.convert(source, Day.class);
        assertThat(set, containsInAnyOrder(Day.MONDAY, Day.WEDNESDAY, Day.FRIDAY));
        assertFalse(set.contains(null));
    }

    /** -----------------------------------------------------------------------
     *  5.  Array → List conversion.
     * ----------------------------------------------------------------------- */
    @Test
    public void testArrayToListConversion() {
        Converter conv = new Converter(EMPTY_OPTIONS);
        String[] src = {"alpha", "beta", "gamma"};
        List<String> list = conv.convert(src, List.class);
        assertEquals(Arrays.asList(src), list);
    }

    /** -----------------------------------------------------------------------
     *  6.  isCollectionConversionSupported – positive and negative cases.
     * ----------------------------------------------------------------------- */
    @Test
    public void testIsCollectionConversionSupported() {
        Converter conv = new Converter(EMPTY_OPTIONS);

        // array → List
        assertTrue(conv.isCollectionConversionSupported(String[].class, List.class));

        // List → array
        assertTrue(conv.isCollectionConversionSupported(ArrayList.class, String[].class));

        // EnumSet → array
        assertTrue(conv.isCollectionConversionSupported(EnumSet.noneOf(Day.class), Day[].class));

        // non‑collection → non‑collection
        assertFalse(conv.isCollectionConversionSupported(Integer.class, String.class));

        // EnumSet as target (illegal) – should throw
        try {
            conv.isCollectionConversionSupported(String[].class, EnumSet.class);
            fail("Expected IllegalArgumentException for EnumSet target");
        } catch (IllegalArgumentException ignored) { }
    }

    /** -----------------------------------------------------------------------
     *  7.  isSimpleTypeConversionSupported – primitive wrappers & numbers.
     * ----------------------------------------------------------------------- */
    @Test
    public void testIsSimpleTypeConversionSupported() {
        Converter conv = new Converter(EMPTY_OPTIONS);

        // simple conversion exists
        assertTrue(conv.isSimpleTypeConversionSupported(String.class, Integer.class));

        // no conversion for collection types
        assertFalse(conv.isSimpleTypeConversionSupported(List.class, Set.class));

        // Number.class as source should map to Long (via built‑in)
        assertTrue(conv.isSimpleTypeConversionSupported(Number.class, Long.class));
    }

    /** -----------------------------------------------------------------------
     *  8.  isDirectConversionSupported – includes component checks for arrays.
     * ----------------------------------------------------------------------- */
    @Test
    public void testIsDirectConversionSupportedArrayComponentCheck() {
        Converter conv = new Converter(EMPTY_OPTIONS);

        // direct array‑to‑array conversion where component conversion exists
        assertTrue(conv.isDirectConversionSupported(String[].class, Integer[].class));

        // array‑to‑array where component conversion does NOT exist
        assertFalse(conv.isDirectConversionSupported(String[].class, Date[].class));

        // simple direct conversion
        assertTrue(conv.isDirectConversionSupported(Double.class, String.class));
    }

    /** -----------------------------------------------------------------------
     *  9.  isConversionSupportedFor – inheritance and collection paths.
     * ----------------------------------------------------------------------- */
    @Test
    public void testIsConversionSupportedForVariousScenarios() {
        Converter conv = new Converter(EMPTY_OPTIONS);

        // direct map entry
        assertTrue(conv.isConversionSupportedFor(String.class, Integer.class));

        // collection path (array → List)
        assertTrue(conv.isConversionSupportedFor(String[].class, List.class));

        // array → array with component conversion
        assertTrue(conv.isConversionSupportedFor(String[].class, Integer[].class));

        // inheritance: Integer → Number (identity in DB)
        assertTrue(conv.isConversionSupportedFor(Integer.class, Number.class));

        // unsupported: List → Map (no direct conversion)
        assertFalse(conv.isConversionSupportedFor(List.class, Map.class));
    }

    /** -----------------------------------------------------------------------
     * 10.  allSupportedConversions / getSupportedConversions contain expected entries.
     * ----------------------------------------------------------------------- */
    @Test
    public void testSupportedConversionsContainKnownMapping() {
        Converter conv = new Converter(EMPTY_OPTIONS);
        Map<Class<?>, Set<Class<?>>> map = conv.allSupportedConversions();
        Set<Class<?>> targets = map.get(String.class);
        assertNotNull(targets);
        assertTrue(targets.contains(Integer.class));
        assertTrue(targets.contains(Boolean.class));

        Map<String, Set<String>> nameMap = conv.getSupportedConversions();
        Set<String> targetNames = nameMap.get("String");
        assertThat(targetNames, hasItems("Integer", "Boolean", "BigInteger"));
    }

    /** -----------------------------------------------------------------------
     * 11.  getShortName for custom array name (java.sql.Date[]).
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetShortNameCustomArray() {
        String name = Converter.getShortName(java.sql.Date[].class);
        assertEquals("java.sql.Date[]", name);
    }

    /** -----------------------------------------------------------------------
     * 12.  name(null) returns literal "null".
     * ----------------------------------------------------------------------- */
    @Test
    public void testNameUtilityHandlesNull() {
        assertEquals("null", invokePrivateName(null));
    }

    /** Helper to invoke the private static name(Object) method via reflection. */
    private static String invokePrivateName(Object obj) {
        try {
            java.lang.reflect.Method m = Converter.class.getDeclaredMethod("name", Object.class);
            m.setAccessible(true);
            return (String) m.invoke(null, obj);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** -----------------------------------------------------------------------
     * 13.  getOptions returns the exact instance supplied at construction.
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetOptionsReturnsSuppliedInstance() {
        ConverterOptions custom = new ConverterOptions() {
            @Override public Map<Converter.ConversionPair, Convert<?>> getConverterOverrides() {
                return Collections.emptyMap();
            }
        };
        Converter conv = new Converter(custom);
        assertSame(custom, conv.getOptions());
    }

    /** -----------------------------------------------------------------------
     * 14.  Conversion of a Map to a URL (String → URL) and back (URL → String).
     * ----------------------------------------------------------------------- */
    @Test
    public void testMapToUrlAndBackConversion() throws Exception {
        Converter conv = new Converter(EMPTY_OPTIONS);
        Map<String, Object> map = new HashMap<>();
        map.put("_v", "http://example.com");
        URL url = conv.convert(map, URL.class);
        assertEquals(new URL("http://example.com"), url);

        String asString = conv.convert(url, String.class);
        assertEquals("http://example.com", asString);
    }

    /** -----------------------------------------------------------------------
     * 15.  Verify that adding a conversion for a primitive wrapper works for the
     *      primitive target (e.g., Long.class → long.class).
     * ----------------------------------------------------------------------- */
    @Test
    public void testPrimitiveTargetUsesWrapperConversion() {
        Converter conv = new Converter(EMPTY_OPTIONS);
        // Long → int (primitive) uses built‑in NumberConversions
        int i = conv.convert(Long.valueOf(7L), int.class);
        assertEquals(7, i);
    }

    /** -----------------------------------------------------------------------
     * 16.  Ensure that a conversion that returns null is handled correctly.
     * ----------------------------------------------------------------------- */
    @Test
    public void testUnsupportedConversionReturnsNull() {
        Converter conv = new Converter(EMPTY_OPTIONS);
        // Map → Throwable is supported, but Map → Calendar is not (unsupported pair)
        // We'll use a pair that is explicitly marked UNSUPPORTED in the DB:
        //   pair(Map.class, Map.class) is UNSUPPORTED.
        Map<String, String> src = Collections.singletonMap("a", "b");
        Object result = conv.convert(src, Map.class);
        assertNull(result);
    }

    /** -----------------------------------------------------------------------
     * 17.  Verify that conversion of a BigDecimal to String uses the correct
     *      conversion function.
     * ----------------------------------------------------------------------- */
    @Test
    public void testBigDecimalToStringConversion() {
        Converter conv = new Converter(EMPTY_OPTIONS);
        BigDecimal bd = new BigDecimal("12345.6789");
        String s = conv.convert(bd, String.class);
        assertEquals("12345.6789", s);
    }

    /** -----------------------------------------------------------------------
     * 18.  Test conversion of a Duration to Long (nanoseconds) and back.
     * ----------------------------------------------------------------------- */
    @Test
    public void testDurationToLongAndBack() {
        Converter conv = new Converter(EMPTY_OPTIONS);
        Duration dur = Duration.ofSeconds(5, 123456789);
        Long nanos = conv.convert(dur, Long.class);
        assertEquals(Long.valueOf(dur.toNanos()), nanos);

        Duration again = conv.convert(nanos, Duration.class);
        assertEquals(dur, again);
    }

    /** -----------------------------------------------------------------------
     * 19.  Verify that addConversion can be used to convert a custom type.
     * ----------------------------------------------------------------------- */
    private static final class CustomType {
        final String value;
        CustomType(String v) { this.value = v; }
        @Override public boolean equals(Object o) {
            return (o instanceof CustomType) && ((CustomType) o).value.equals(this.value);
        }
        @Override public int hashCode() { return Objects.hash(value); }
    }

    @Test
    public void testAddConversionForCustomType() {
        Converter conv = new Converter(EMPTY_OPTIONS);
        conv.addConversion(String.class, CustomType.class,
                (from, converter, target) -> new CustomType((String) from));

        CustomType ct = conv.convert("hello", CustomType.class);
        assertEquals(new CustomType("hello"), ct);
    }

    /** -----------------------------------------------------------------------
     * 20.  Ensure that attempting to convert to EnumSet.class directly throws.
     * ----------------------------------------------------------------------- */
    @Test
    public void testConvertToEnumSetClassThrows() {
        Converter conv = new Converter(EMPTY_OPTIONS);
        try {
            conv.convert(new String[]{"MONDAY"}, EnumSet.class);
            fail("Expected IllegalArgumentException for EnumSet.class target");
        } catch (IllegalArgumentException ignored) { }
    }
}
