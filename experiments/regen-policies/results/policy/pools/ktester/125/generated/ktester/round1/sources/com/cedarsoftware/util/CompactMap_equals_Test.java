package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.function.Supplier;
import java.util.stream.Stream;
// import static com.cedarsoftware.util.convert.MapConversions.V;
// import static com.cedarsoftware.util.convert.MapConversions.V;

@TestInstance(Lifecycle.PER_CLASS)
class CompactMap_equals_Test {

    /**
     * A CompactMap whose internal storage can be forced to the different
     *  states by overriding {@code compactSize()} and {@code getNewMap()}.
     */
    private CompactMap<String, Object> map;

    @BeforeEach
    void setupBeforeEach() {
        // default map used by the tests that need only the empty or single‑entry case
        map = newTestMap(4, Collections.emptyMap());
    }

    @AfterEach
    void teardownAfterEach() {
        map = null;
    }

    /**
     * Helper to create a map with a tiny {@code compactSize} so that we can
     *  easily trigger the backing‑map state (> compactSize) and the array state
     *  (2 … compactSize).
     */
//     private CompactMap<String, Object> newTestMap(final int compactSize, final Map<String, Object> source) {
//         return new CompactMap<K, V>(source) {
// 
//             @Override
//             protected int compactSize() {
//                 return compactSize;
//             }
// 
//             @Override
//             protected Map<K, V> getNewMap() {
//                 // Use a LinkedHashMap so ordering is predictable.
//                 return new LinkedHashMap<>();
//             }
// 
//             @Override
//             protected String getSingleValueKey() {
//                 // The key used for the special single‑value optimisation.
//                 return "single";
//             }
//         };
//     }

    Stream<Arguments> emptyMapEqualityProvider() {
        return Stream.of(// both empty → true
        Arguments.of((Supplier<CompactMap<String, Object>>) () -> new CompactMap<>(), new HashMap<>(), true), // compact map empty, other non‑empty → false
        Arguments.of((Supplier<CompactMap<String, Object>>) () -> new CompactMap<>(), Map.of("a", 1), false));
    }

    Stream<Arguments> selfEqualityProvider() {
        return Stream.of(Arguments.of((Supplier<CompactMap<String, Object>>) () -> {
            CompactMap<String, Object> cm = new CompactMap<>();
            cm.put("k", "v");
            return cm;
        }, true));
    }

    Stream<Arguments> nonMapEqualityProvider() {
        return Stream.of(Arguments.of((Supplier<CompactMap<String, Object>>) CompactMap::new, "not a map", false));
    }

    Stream<Arguments> singleEntryEqualityProvider() {
        return Stream.of(// identical entry
        Arguments.of((Supplier<CompactMap<String, Object>>) () -> {
            CompactMap<String, Object> cm = new CompactMap<>();
            cm.put("k", 42);
            return cm;
        }, Map.of("k", 42), true), // same key, different value
        Arguments.of((Supplier<CompactMap<String, Object>>) () -> {
            CompactMap<String, Object> cm = new CompactMap<>();
            cm.put("k", 42);
            return cm;
        }, Map.of("k", 99), false), // null key
        Arguments.of((Supplier<CompactMap<String, Object>>) () -> {
            CompactMap<String, Object> cm = new CompactMap<>();
            cm.put(null, "v");
            return cm;
        }, Collections.singletonMap(null, "v"), true), // null value
        Arguments.of((Supplier<CompactMap<String, Object>>) () -> {
            CompactMap<String, Object> cm = new CompactMap<>();
            cm.put("k", null);
            return cm;
        }, Collections.singletonMap("k", null), true));
    }

    Stream<Arguments> compactSizeArrayEqualityProvider() {
        return Stream.of(// matching entries
        Arguments.of((Supplier<CompactMap<String, Object>>) () -> {
            CompactMap<String, Object> cm = newTestMap(4, Collections.emptyMap());
            cm.put("a", 1);
            cm.put("b", 2);
            return cm;
        }, Map.of("a", 1, "b", 2), true), // missing key / extra key
        Arguments.of((Supplier<CompactMap<String, Object>>) () -> {
            CompactMap<String, Object> cm = newTestMap(4, Collections.emptyMap());
            cm.put("a", 1);
            cm.put("b", 2);
            return cm;
        }, Map.of("a", 1, "c", 3), false), // null value handling (both null)
        Arguments.of((Supplier<CompactMap<String, Object>>) () -> {
            CompactMap<String, Object> cm = newTestMap(4, Collections.emptyMap());
            cm.put("a", null);
            cm.put("b", 2);
            return cm;
        }, new HashMap<>() {

            {
                put("a", null);
                put("b", 2);
            }
        }, true), // null vs non‑null value
        Arguments.of((Supplier<CompactMap<String, Object>>) () -> {
            CompactMap<String, Object> cm = newTestMap(4, Collections.emptyMap());
            cm.put("a", null);
            cm.put("b", 2);
            return cm;
        }, Map.of("a", 0, "b", 2), false));
    }

//     Stream<Arguments> largeMapEqualityBeyondCompactSizeProvider() {
//         return Stream.of(// identical large maps (should trigger backing‑map state)
//         Arguments.of((Supplier<CompactMap<String, Integer>>) () -> {
//             CompactMap<String, Integer> cm = newTestMap(5, Collections.emptyMap());
//             for (int i = 0; i < 20; i++) {
//                 cm.put("k" + i, i);
//             }
//             return cm;
//         }, new HashMap<>() {
// 
//             {
//                 for (int i = 0; i < 20; i++) {
//                     put("k" + i, i);
//                 }
//             }
//         }, true), // same keys, different values
//         Arguments.of((Supplier<CompactMap<String, Integer>>) () -> {
//             CompactMap<String, Integer> cm = newTestMap(5, Collections.emptyMap());
//             for (int i = 0; i < 20; i++) {
//                 cm.put("k" + i, i);
//             }
//             return cm;
//         }, new HashMap<>() {
// 
//             {
//                 for (int i = 0; i < 20; i++) {
//                     put("k" + i, i * 2);
//                 }
//             }
//         }, false), // different concrete Map types (HashMap vs TreeMap) but same content
//         Arguments.of((Supplier<CompactMap<String, Integer>>) () -> {
//             CompactMap<String, Integer> cm = newTestMap(5, Collections.emptyMap());
//             for (int i = 0; i < 20; i++) {
//                 cm.put("k" + i, i);
//             }
//             return cm;
//         }, new TreeMap<>() {
// 
//             {
//                 for (int i = 0; i < 20; i++) {
//                     put("k" + i, i);
//                 }
//             }
//         }, true));
//     }

    /* --------------------------------------------------------------------- *
     *  Equality when the argument is the same instance
     * --------------------------------------------------------------------- */
    @Test
    void equalsSameInstance() {
        assertTrue(map.equals(map), "Map should be equal to itself");
    }

    /* --------------------------------------------------------------------- *
     *  Equality when the argument is not a Map
     * --------------------------------------------------------------------- */
    @Test
    void equalsNonMap() {
        assertFalse(map.equals("not a map"));
    }

    /* --------------------------------------------------------------------- *
     *  Empty map equality (val == EMPTY_MAP)
     * --------------------------------------------------------------------- */
    @Test
    void equalsEmptyMaps() {
        Map<String, Object> other = new CompactMap<>();
        assertTrue(map.isEmpty());
        assertTrue(map.equals(other));
        assertTrue(other.equals(map));
    }

    /* --------------------------------------------------------------------- *
     *  Single‑entry map equality (size == 1, falls through to entrySet())
     * --------------------------------------------------------------------- */
    @Test
    void equalsSingleEntry() {
        map.put("single", 42);
        Map<String, Object> other = new CompactMap<>();
        other.put("single", 42);
        assertEquals(1, map.size());
        assertTrue(map.equals(other));
        assertTrue(other.equals(map));
    }

    /* --------------------------------------------------------------------- *
     *  Compact array state (val instanceof Object[]) – size between 2 and compactSize
     * --------------------------------------------------------------------- */
    @Test
    void equalsCompactArrayState() {
        // compactSize = 4, we add 2 entries → array state
        map = newTestMap(4, Collections.emptyMap());
        map.put("a", 1);
        map.put("b", 2);
        Map<String, Integer> other = new HashMap<>();
        other.put("a", 1);
        other.put("b", 2);
        assertEquals(2, map.size());
        assertTrue(map.equals(other));
        assertTrue(other.equals(map));
    }

    /* --------------------------------------------------------------------- *
     *  Backing‑map state (val instanceof Map) – size > compactSize
     * --------------------------------------------------------------------- */
    @Test
    void equalsBackingMapState() {
        // compactSize = 2, we add 3 entries → backing map state
        map = newTestMap(2, Collections.emptyMap());
        map.put("x", "X");
        map.put("y", "Y");
        map.put("z", "Z");
        Map<String, String> other = new LinkedHashMap<>();
        other.put("x", "X");
        other.put("y", "Y");
        other.put("z", "Z");
        assertEquals(3, map.size());
        assertTrue(map.equals(other));
        assertTrue(other.equals(map));
    }

    /* --------------------------------------------------------------------- *
     *  Different size → must be false
     * --------------------------------------------------------------------- */
    @Test
    void equalsDifferentSize() {
        map.put("one", 1);
        map.put("two", 2);
        Map<String, Integer> other = new HashMap<>();
        // only one entry
        other.put("one", 1);
        assertFalse(map.equals(other));
        assertFalse(other.equals(map));
    }

    /* --------------------------------------------------------------------- *
     *  Null values handling inside the array state
     * --------------------------------------------------------------------- */
    @Test
    void equalsWithNullValues() {
        map = newTestMap(5, Collections.emptyMap());
        map.put("k1", null);
        map.put("k2", "v2");
        Map<String, Object> other = new HashMap<>();
        other.put("k1", null);
        other.put("k2", "v2");
        assertTrue(map.equals(other));
        assertTrue(other.equals(map));
    }

    /* --------------------------------------------------------------------- *
     *  Mismatched values → false
     * --------------------------------------------------------------------- */
    @Test
    void equalsMismatchedValues() {
        map.put("key", "value1");
        Map<String, String> other = new HashMap<>();
        other.put("key", "value2");
        assertFalse(map.equals(other));
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] emptyMapEquality – expected={2}")
    @MethodSource("emptyMapEqualityProvider")
    void emptyMapEqualityTest(Supplier<CompactMap<String, Object>> mapSupplier, Map<String, Object> other, boolean expected) {
        CompactMap<String, Object> m = mapSupplier.get();
        assertEquals(expected, m.equals(other), "CompactMap.equals returned unexpected result");
        // when both are maps we also check the reverse direction
        if (other instanceof Map) {
            assertEquals(expected, other.equals(m), "Reverse equality returned unexpected result");
        }
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] selfEquality – expected={2}")
    @MethodSource("selfEqualityProvider")
    void selfEqualityTest(Supplier<CompactMap<String, Object>> mapSupplier, boolean expected) {
        CompactMap<String, Object> m = mapSupplier.get();
        assertEquals(expected, m.equals(m), "Self‑equality should return true");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] nonMapEquality – expected={2}")
    @MethodSource("nonMapEqualityProvider")
    void nonMapEqualityTest(Supplier<CompactMap<String, Object>> mapSupplier, Object other, boolean expected) {
        CompactMap<String, Object> m = mapSupplier.get();
        assertEquals(expected, m.equals(other), "Equality with a non‑Map argument should be false");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] singleEntryEquality – expected={2}")
    @MethodSource("singleEntryEqualityProvider")
    void singleEntryEqualityTest(Supplier<CompactMap<String, Object>> mapSupplier, Map<String, Object> other, boolean expected) {
        CompactMap<String, Object> m = mapSupplier.get();
        assertEquals(expected, m.equals(other), "Single‑entry equality mismatch");
        assertEquals(expected, other.equals(m), "Reverse single‑entry equality mismatch");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] compactSizeArrayEquality – expected={2}")
    @MethodSource("compactSizeArrayEqualityProvider")
    void compactSizeArrayEqualityTest(Supplier<CompactMap<String, Object>> mapSupplier, Map<String, Object> other, boolean expected) {
        CompactMap<String, Object> m = mapSupplier.get();
        assertEquals(expected, m.equals(other), "Compact‑array equality mismatch");
        assertEquals(expected, other.equals(m), "Reverse compact‑array equality mismatch");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] largeMapEqualityBeyondCompactSize – expected={2}")
    @MethodSource("largeMapEqualityBeyondCompactSizeProvider")
    void largeMapEqualityBeyondCompactSizeTest(Supplier<CompactMap<String, Integer>> mapSupplier, Map<String, Integer> other, boolean expected) {
        CompactMap<String, Integer> m = mapSupplier.get();
        assertEquals(expected, m.equals(other), "Large‑map equality mismatch");
        assertEquals(expected, other.equals(m), "Reverse large‑map equality mismatch");
    }
}