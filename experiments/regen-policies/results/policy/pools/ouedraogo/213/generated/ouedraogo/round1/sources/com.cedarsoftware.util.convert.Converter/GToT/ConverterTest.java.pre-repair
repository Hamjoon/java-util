package com.cedarsoftware.util.convert;

import org.junit.Test;
import org.junit.Before;
import org.junit.Rule;
import org.junit.rules.ExpectedException;

import java.math.BigInteger;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConverterTest {

    private Converter converter;
    private ConverterOptions options;

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    @Before
    public void setUp() {
        // Minimal stub for ConverterOptions – only the overrides map is required.
        options = new ConverterOptions() {
            @Override
            public Map<Converter.ConversionPair, Convert<?>> getConverterOverrides() {
                return new ConcurrentHashMap<>();
            }
        };
        converter = new Converter(options);
    }

    /*** 1. getOptions ***/
    @Test
    public void testGetOptionsReturnsProvidedInstance() {
        assertSame("Converter should return the options instance passed to the constructor",
                options, converter.getOptions());
    }

    /*** 2. convert – basic successful conversions ***/
    @Test
    public void testConvertStringToInteger() {
        Integer result = converter.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), result);
    }

    @Test
    public void testConvertStringToLongPrimitive() {
        long result = converter.convert("456", long.class);
        assertEquals(456L, result);
    }

    @Test
    public void testConvertNullToObjectTypeReturnsNull() {
        String result = converter.convert(null, String.class);
        assertNull(result);
    }

    @Test
    public void testConvertNullToPrimitiveIntReturnsZero() {
        int result = converter.convert(null, int.class);
        assertEquals(0, result);
    }

    @Test
    public void testConvertNullToPrimitiveBooleanReturnsFalse() {
        boolean result = converter.convert(null, boolean.class);
        assertFalse(result);
    }

    @Test
    public void testConvertMapToUUID() {
        Map<String, Object> map = new HashMap<>();
        map.put("mostSigBits", 0x0123456789ABCDEFL);
        map.put("leastSigBits", 0xFEDCBA9876543210L);
        UUID uuid = converter.convert(map, UUID.class);
        assertNotNull(uuid);
        assertEquals(new UUID(0x0123456789ABCDEFL, 0xFEDCBA9876543210L), uuid);
    }

    /*** 3. convert – error handling ***/
    @Test
    public void testConvertWithNullTargetThrowsException() {
        thrown.expect(IllegalArgumentException.class);
        thrown.expectMessage("toType cannot be null");
        converter.convert("any", null);
    }

    @Test
    public void testConvertUnsupportedConversionThrowsException() {
        thrown.expect(IllegalArgumentException.class);
        thrown.expectMessage(containsString("Unsupported conversion"));
        converter.convert(new Object(), String.class);
    }

    /*** 4. isCollectionConversionSupported ***/
    @Test
    public void testIsCollectionConversionSupported_ArrayToList() {
        assertTrue(Converter.isCollectionConversionSupported(int[].class, List.class));
    }

    @Test
    public void testIsCollectionConversionSupported_ListToArray() {
        assertTrue(Converter.isCollectionConversionSupported(List.class, String[].class));
    }

    @Test
    public void testIsCollectionConversionSupported_SameArrayTypesReturnsFalse() {
        assertFalse(Converter.isCollectionConversionSupported(String[].class, String[].class));
    }

    @Test
    public void testIsCollectionConversionSupported_EnumSetTargetThrows() {
        thrown.expect(IllegalArgumentException.class);
        Converter.isCollectionConversionSupported(EnumSet.class, EnumSet.class);
    }

    @Test
    public void testIsCollectionConversionSupported_NonCollectionSource() {
        assertFalse(Converter.isCollectionConversionSupported(String.class, List.class));
    }

    /*** 5. isSimpleTypeConversionSupported ***/
    @Test
    public void testIsSimpleTypeConversionSupported_StringToInteger() {
        assertTrue(converter.isSimpleTypeConversionSupported(String.class, Integer.class));
    }

    @Test
    public void testIsSimpleTypeConversionSupported_ArrayTypesReturnFalse() {
        assertFalse(converter.isSimpleTypeConversionSupported(String[].class, Integer[].class));
    }

    @Test
    public void testIsSimpleTypeConversionSupported_CollectionTypesReturnFalse() {
        assertFalse(converter.isSimpleTypeConversionSupported(List.class, Set.class));
    }

    /*** 6. isConversionSupportedFor – array component conversion checks ***/
    @Test
    public void testIsConversionSupportedFor_ArrayToArrayWithComponentConversion() {
        // String[] -> Integer[] : String -> Integer is supported
        assertTrue(converter.isConversionSupportedFor(String[].class, Integer[].class));
    }

    @Test
    public void testIsConversionSupportedFor_ArrayToArraySameComponentReturnsFalse() {
        // Same component type does not need conversion; method returns false per implementation
        assertFalse(converter.isConversionSupportedFor(Integer[].class, Integer[].class));
    }

    @Test
    public void testIsConversionSupportedFor_ArrayToArrayPrimitiveComponent() {
        // String[] -> int[] : String -> int (primitive) is supported
        assertTrue(converter.isConversionSupportedFor(String[].class, int[].class));
    }

    @Test
    public void testIsConversionSupportedFor_NonArrayUnsupported() {
        assertFalse(converter.isConversionSupportedFor(Object.class, String.class));
    }

    /*** 7. allSupportedConversions – basic sanity ***/
    @Test
    public void testAllSupportedConversionsContainsKnownMapping() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        assertThat(map, hasKey(String.class));
        assertThat(map.get(String.class), hasItem(Integer.class));
    }

    /*** 8. getSupportedConversions – name based map ***/
    @Test
    public void testGetSupportedConversionsContainsKnownMapping() {
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        assertThat(map, hasKey("String"));
        assertThat(map.get("String"), hasItem("Integer"));
    }

    /*** 9. addConversion – custom conversion ***/
    public static class CustomType {
        private final String value;
        public CustomType(String value) { this.value = value; }
        public String getValue() { return value; }
        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof CustomType)) return false;
            return Objects.equals(value, ((CustomType) o).value);
        }
        @Override public int hashCode() { return Objects.hash(value); }
    }

    @Test
    public void testAddCustomConversionAndUseIt() {
        // Register conversion: String -> CustomType
        Convert<CustomType> customConv = (from, conv) -> new CustomType((String) from);
        Converter.addConversion(String.class, CustomType.class, customConv);

        CustomType result = converter.convert("hello", CustomType.class);
        assertEquals(new CustomType("hello"), result);
    }

    /*** 10. identity – identity conversion ***/
    @Test
    public void testIdentityReturnsSameInstance() {
        String original = "identity-test";
        String result = Converter.identity(original, converter);
        assertSame(original, result);
    }

    /*** 11. pair – equality and hashCode ***/
    @Test
    public void testPairEqualityAndHashCode() {
        Converter.ConversionPair p1 = Converter.pair(String.class, Integer.class);
        Converter.ConversionPair p2 = Converter.pair(String.class, Integer.class);
        Converter.ConversionPair p3 = Converter.pair(Integer.class, String.class);

        assertEquals(p1, p2);
        assertEquals(p1.hashCode(), p2.hashCode());
        assertNotEquals(p1, p3);
        assertNotEquals(p1.hashCode(), p3.hashCode());
    }

    /*** 12. edge case – conversion of primitive wrapper to primitive via convert ***/
    @Test
    public void testConvertWrapperToPrimitive() {
        // Convert Integer wrapper to primitive long
        long result = converter.convert(Integer.valueOf(42), long.class);
        assertEquals(42L, result);
    }

    /*** 13. edge case – collection conversion from array of primitives to List ***/
    @Test
    public void testConvertIntArrayToList() {
        int[] source = {1, 2, 3};
        @SuppressWarnings("unchecked")
        List<Integer> list = (List<Integer>) converter.convert(source, List.class);
        assertEquals(Arrays.asList(1, 2, 3), list);
    }

    /*** 14. edge case – EnumSet conversion from array ***/
    @Test
    public void testConvertEnumArrayToEnumSet() {
        Day[] days = {Day.MONDAY, Day.WEDNESDAY};
        @SuppressWarnings("unchecked")
        EnumSet<Day> set = (EnumSet<Day>) (Object) converter.convert(days, Day.class);
        assertEquals(EnumSet.of(Day.MONDAY, Day.WEDNESDAY), set);
    }

    /*** 15. edge case – conversion of Number subclass to BigDecimal ***/
    @Test
    public void testConvertAtomicLongToBigDecimal() {
        AtomicLong al = new AtomicLong(12345L);
        BigDecimal bd = converter.convert(al, BigDecimal.class);
        assertEquals(new BigDecimal(12345L), bd);
    }

    /*** 16. edge case – conversion of Boolean to numeric types ***/
    @Test
    public void testConvertBooleanTrueToInteger() {
        Integer i = converter.convert(Boolean.TRUE, Integer.class);
        assertEquals(Integer.valueOf(1), i);
    }

    @Test
    public void testConvertBooleanFalseToByte() {
        Byte b = converter.convert(Boolean.FALSE, Byte.class);
        assertEquals(Byte.valueOf((byte)0), b);
    }

    /*** 17. edge case – conversion of null to char primitive ***/
    @Test
    public void testConvertNullToCharPrimitive() {
        char c = converter.convert(null, char.class);
        assertEquals('\u0000', c);
    }

    /*** 18. edge case – conversion with user‑overridden converter ***/
    @Test
    public void testUserOverrideTakesPrecedence() {
        // User overrides String -> Integer to always return 999
        Convert<Integer> override = (from, conv) -> 999;
        Converter.addConversion(String.class, Integer.class, override);
        Integer result = converter.convert("any", Integer.class);
        assertEquals(Integer.valueOf(999), result);
    }

    /*** 19. edge case – ensure caching does not affect correctness ***/
    @Test
    public void testRepeatedConversionUsesCacheCorrectly() {
        // First conversion populates the cache
        Integer first = converter.convert("77", Integer.class);
        // Second conversion should retrieve from cache without error
        Integer second = converter.convert("77", Integer.class);
        assertEquals(first, second);
    }

    /*** 20. edge case – verify that unsupported conversions are cached as UNSUPPORTED ***/
    @Test
    public void testUnsupportedConversionIsCached() {
        // First attempt throws exception
        try {
            converter.convert(new Object(), String.class);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ignored) {}

        // Second attempt should also throw without recomputing the lookup
        try {
            converter.convert(new Object(), String.class);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ignored) {}
    }
}
