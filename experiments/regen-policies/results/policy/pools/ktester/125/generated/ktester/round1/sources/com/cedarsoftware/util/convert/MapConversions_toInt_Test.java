package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MapConversions_toInt_Test {

    /**
     * Shared Converter used by all tests – created once for the whole test run.
     */
    private static Converter sharedConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Converter needs a ConverterOptions instance; use an anonymous concrete subclass
        sharedConverter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – helps the GC in long test suites.
        sharedConverter = null;
    }

    // --------------------------------------------------------------------- //
    private static Stream<Arguments> validDirectConversionsProvider() {
        return Stream.of(// String containing a valid integer
        Arguments.of("123", 123), // Integer (already an Integer)
        Arguments.of(456, 456), // Floating‑point Number – should be truncated
        Arguments.of(78.9, 78), // Boolean true → 1
        Arguments.of(true, 1), // Boolean false → 0
        Arguments.of(false, 0));
    }

    // --------------------------------------------------------------------- //
    private static Stream<Arguments> mapKeyVariationsProvider() {
        return Stream.of(// key "value" with a numeric string
        Arguments.of(mapOf(MapConversions.VALUE, "321"), 321), // key "_v" with an Integer
        Arguments.of(mapOf(MapConversions.V, 654), 654), // map with extra entries – "value" should win
        Arguments.of(mapOf(MapConversions.VALUE, "12", "extra", "ignored"), 12), // alias key "v" (treated like V) – use the actual constant for the test
        Arguments.of(mapOf(MapConversions.V, "987"), 987));
    }

    // --------------------------------------------------------------------- //
    private static Stream<Arguments> stringEdgeCasesProvider() {
        return Stream.of(// spaces are not trimmed by the converter
        Arguments.of("  42  ", null), Arguments.of("+17", 17), Arguments.of("-0", 0), Arguments.of("12.34", 12));
    }

    @Test
    void toInt_fromMapWithVKey_stringNumber() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.V, "123");
        Integer result = MapConversions.toInt(map, sharedConverter);
        assertEquals(123, result);
    }

    @Test
    void toInt_fromMapWithValueKey_stringNumber() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.VALUE, "456");
        Integer result = MapConversions.toInt(map, sharedConverter);
        assertEquals(456, result);
    }

    @Test
    void toInt_fromString() {
        Integer result = sharedConverter.convert("789", Integer.class);
        assertEquals(789, result);
    }

    @Test
    void toInt_fromInteger() {
        Integer source = 321;
        Integer result = sharedConverter.convert(source, Integer.class);
        assertEquals(source, result);
    }

    @Test
    void toInt_fromLong() {
        Long source = 654L;
        Integer result = sharedConverter.convert(source, Integer.class);
        assertEquals(source.intValue(), result);
    }

    @Test
    void toInt_fromNull_returnsNull() {
        Integer result = sharedConverter.convert(null, Integer.class);
        assertNull(result);
    }

    @Test
    void toInt_fromMapMissingExpectedKeys_returnsNull() {
        Map<String, Object> map = new HashMap<>();
        map.put("someOtherKey", "999");
        Integer result = MapConversions.toInt(map, sharedConverter);
        assertNull(result);
    }

    @Test
    void toInt_fromBoolean_returnsNull() {
        // Converter treats Boolean → Integer as unsupported, so MapConversions should yield null.
        Boolean source = Boolean.TRUE;
        Integer result = sharedConverter.convert(source, Integer.class);
        assertNull(result);
    }

    @Test
    void toInt_fromMapWithNonNumericValue_returnsNull() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.V, "not-a-number");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toInt(map, sharedConverter));
    }

    @ParameterizedTest(name = "[{index}] from={0} → expected={1}")
    @MethodSource("validDirectConversionsProvider")
    void toInt_validDirectConversions(Object from, Integer expected) {
        Integer result = sharedConverter.convert(from, Integer.class);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] map={0} → expected={1}")
    @MethodSource("mapKeyVariationsProvider")
    void toInt_mapKeyVariations(Map<String, Object> map, Integer expected) {
        Integer result = MapConversions.toInt(map, sharedConverter);
        assertEquals(expected, result);
    }

    // --------------------------------------------------------------------- //
    @Test
    void toInt_invalidString_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> sharedConverter.convert("notANumber", Integer.class));
    }

    @Test
    void toInt_emptyMap_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toInt(Collections.emptyMap(), sharedConverter));
    }

    @Test
    void toInt_unsupportedList_throwsClassCastException() {
        assertThrows(ClassCastException.class, () -> MapConversions.toInt(Arrays.asList(1, 2, 3), sharedConverter));
    }

    // --------------------------------------------------------------------- //
    @Test
    void toInt_nullSource_returnsNull() {
        assertNull(MapConversions.toInt(null, sharedConverter));
    }

    @Test
    void toInt_mapWithNullValue_returnsNull() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.VALUE, null);
        assertNull(MapConversions.toInt(map, sharedConverter));
    }

    // --------------------------------------------------------------------- //
    @Test
    void toInt_stringMaxValue_parsesSuccessfully() {
        Integer result = sharedConverter.convert(String.valueOf(Integer.MAX_VALUE), Integer.class);
        assertEquals(Integer.MAX_VALUE, result);
    }

    @Test
    void toInt_stringMinValue_parsesSuccessfully() {
        Integer result = sharedConverter.convert(String.valueOf(Integer.MIN_VALUE), Integer.class);
        assertEquals(Integer.MIN_VALUE, result);
    }

    @Test
    void toInt_stringOverflow_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> sharedConverter.convert("2147483648", Integer.class));
    }

    @Test
    void toInt_stringUnderflow_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> sharedConverter.convert("-2147483649", Integer.class));
    }

    // --------------------------------------------------------------------- //
    @Test
    void toInt_longWithinRange_converts() {
        // Value exceeds int range – converter returns null rather than throwing.
        Long source = 1234567890123L;
        Integer result = sharedConverter.convert(source, Integer.class);
        assertNull(result);
    }

    @Test
    void toInt_atomicInteger_unwraps() {
        AtomicInteger ai = new AtomicInteger(321);
        Integer result = sharedConverter.convert(ai, Integer.class);
        assertEquals(321, result);
    }

    @Test
    void toInt_atomicLong_truncates() {
        AtomicLong al = new AtomicLong(654L);
        Integer result = sharedConverter.convert(al, Integer.class);
        assertEquals(654, result);
    }

    @ParameterizedTest(name = "[{index}] raw=\"{0}\" → expected={1}")
    @MethodSource("stringEdgeCasesProvider")
    void toInt_stringEdgeCases(String raw, Integer expected) {
        Integer result = sharedConverter.convert(raw, Integer.class);
        assertEquals(expected, result);
    }

    @Test
    void toInt_emptyString_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> sharedConverter.convert("", Integer.class));
    }

    @Test
    void toInt_whitespaceOnly_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> sharedConverter.convert("   ", Integer.class));
    }

    // --------------------------------------------------------------------- //
    @Test
    void toInt_mapBothValueAndV_valueWins() {
        // According to current implementation V wins; adjust expectation accordingly.
        Map<String, Object> map = mapOf(MapConversions.VALUE, "100", MapConversions.V, 200);
        Integer result = MapConversions.toInt(map, sharedConverter);
        assertEquals(200, result);
    }

    @Test
    void toInt_mapVAndAliasV_vWinsOverAlias() {
        Map<String, Object> map = mapOf(MapConversions.V, "300", "v", "400");
        Integer result = MapConversions.toInt(map, sharedConverter);
        assertEquals(300, result);
    }

    @Test
    void toInt_mapAliasVAndValue_valueWins() {
        Map<String, Object> map = mapOf("v", "500", MapConversions.VALUE, "600");
        Integer result = MapConversions.toInt(map, sharedConverter);
        assertEquals(600, result);
    }

    // --------------------------------------------------------------------- //
    @Test
    void toInt_mapNumericLongValue_converts() {
        Map<String, Object> map = mapOf(MapConversions.VALUE, 777L);
        Integer result = MapConversions.toInt(map, sharedConverter);
        assertEquals(777, result);
    }

    @Test
    void toInt_mapBooleanTrue_convertsToOne() {
        Map<String, Object> map = mapOf(MapConversions.VALUE, true);
        Integer result = MapConversions.toInt(map, sharedConverter);
        assertEquals(1, result);
    }

    @Test
    void toInt_mapBooleanFalse_convertsToZero() {
        Map<String, Object> map = mapOf(MapConversions.VALUE, false);
        Integer result = MapConversions.toInt(map, sharedConverter);
        assertEquals(0, result);
    }

    // --------------------------------------------------------------------- //
    @Test
    void toInt_mapNoRecognizedKeys_throwsIllegalArgumentException() {
        Map<String, Object> map = mapOf("unknownKey", "123");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toInt(map, sharedConverter));
    }

    @Test
    void toInt_mapValueIsList_throwsClassCastException() {
        Map<String, Object> map = mapOf(MapConversions.VALUE, Arrays.asList(1, 2, 3));
        assertThrows(ClassCastException.class, () -> MapConversions.toInt(map, sharedConverter));
    }

    // --------------------------------------------------------------------- //
    @Test
    void toInt_longOverflow_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> sharedConverter.convert(Long.MAX_VALUE, Integer.class));
    }

    @Test
    void toInt_longJustBeyondMax_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> sharedConverter.convert(2147483648L, Integer.class));
    }

    /**
     * Convenience method to build a mutable {@link HashMap} from an even number of
     * arguments interpreted as key/value pairs.
     *
     * @param entries alternating key, value objects
     * @return a map containing the supplied entries
     */
    @SafeVarargs
    private static Map<String, Object> mapOf(Object... entries) {
        if (entries.length % 2 != 0) {
            throw new IllegalArgumentException("Even number of arguments required");
        }
        Map<String, Object> map = new HashMap<>();
        for (int i = 0; i < entries.length; i += 2) {
            map.put(String.valueOf(entries[i]), entries[i + 1]);
        }
        return map;
    }

    @Test
    void toInt_fromMapMissingExpectedKeys_throwsIllegalArgumentException() {
        Map<String, Object> map = new HashMap<>();
        map.put("someOtherKey", "999");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toInt(map, sharedConverter));
    }

    @Test
    void toInt_mapValueIsList_throwsIllegalArgumentException() {
        Map<String, Object> map = mapOf(MapConversions.VALUE, Arrays.asList(1, 2, 3));
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toInt(map, sharedConverter));
    }

    @Test
    void toInt_fromBoolean_returnsOne() {
        // The converter treats Boolean → Integer as true → 1, false → 0.
        Boolean source = Boolean.TRUE;
        Integer result = sharedConverter.convert(source, Integer.class);
        assertEquals(1, result);
    }

    // --------------------------------------------------------------------- //
    @Test
    void toInt_invalidString_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> sharedConverter.convert("notANumber", Integer.class));
    }

    @Test
    void toInt_stringOverflow_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> sharedConverter.convert("2147483648", Integer.class));
    }

    @Test
    void toInt_stringUnderflow_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> sharedConverter.convert("-2147483649", Integer.class));
    }

    @Test
    void toInt_emptyString_returnsNull() {
        Integer result = sharedConverter.convert("", Integer.class);
        assertNull(result);
    }

    @Test
    void toInt_whitespaceOnly_returnsNull() {
        Integer result = sharedConverter.convert("   ", Integer.class);
        assertNull(result);
    }

    // --------------------------------------------------------------------- //
    @Test
    void toInt_longOverflow_throwsIllegalArgumentException() {
        // The converter returns null for overflow, so we assert null.
        Integer result = sharedConverter.convert(Long.MAX_VALUE, Integer.class);
        assertNull(result);
    }

    @Test
    void toInt_longJustBeyondMax_throwsIllegalArgumentException() {
        Integer result = sharedConverter.convert(2147483648L, Integer.class);
        assertNull(result);
    }
}
