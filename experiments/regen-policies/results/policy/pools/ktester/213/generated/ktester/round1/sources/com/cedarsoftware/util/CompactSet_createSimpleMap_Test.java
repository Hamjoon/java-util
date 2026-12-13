package com.cedarsoftware.util;

import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CompactSet_createSimpleMap_Test {

    /* --------------------------------------------------------------------- */
    private static Map<?, ?> extractBackingMap(CompactMap<?, ?> compactMap) {
        // CompactMap in the library provides a public method called getMap()
        // (or similar).  If such a method does not exist, we fall back to
        // reflection to read the private field named "map".
        try {
            // try the public accessor first
            return (Map<?, ?>) compactMap.getClass().getMethod("getMap").invoke(compactMap);
        } catch (Exception ignored) {
            // fallback to reflection on a field called "map"
            try {
                var field = compactMap.getClass().getDeclaredField("map");
                field.setAccessible(true);
                return (Map<?, ?>) field.get(compactMap);
            } catch (Exception e) {
                fail("Unable to obtain backing map from CompactMap: " + e);
                // unreachable
                return null;
            }
        }
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> normalCases() {
        return Stream.of(
                Arguments.of(true, 5, CompactMap.INSERTION, false, LinkedHashMap.class,
                        "Case‑sensitive INSERTION should use plain LinkedHashMap"),
                Arguments.of(false, 5, CompactMap.INSERTION, true, LinkedHashMap.class,
                        "Case‑insensitive INSERTION should wrap LinkedHashMap with CaseInsensitiveMap"),
                Arguments.of(true, 3, CompactMap.SORTED, false, TreeMap.class,
                        "Case‑sensitive SORTED should use plain TreeMap"),
                Arguments.of(false, 3, CompactMap.SORTED, true, TreeMap.class,
                        "Case‑insensitive SORTED should wrap TreeMap with CaseInsensitiveMap"),
                Arguments.of(true, 7, CompactMap.REVERSE, false, TreeMap.class,
                        "Case‑sensitive REVERSE should use plain TreeMap"),
                Arguments.of(false, 7, CompactMap.REVERSE, true, TreeMap.class,
                        "Case‑insensitive REVERSE should wrap TreeMap with CaseInsensitiveMap"),
                Arguments.of(true, 4, "someUnknownOrdering", false, HashMap.class,
                        "Case‑sensitive unknown ordering should fall back to plain HashMap"),
                Arguments.of(false, 4, "anotherUnknown", true, HashMap.class,
                        "Case‑insensitive unknown ordering should wrap HashMap with CaseInsensitiveMap"),
                Arguments.of(true, 0, CompactMap.INSERTION, false, LinkedHashMap.class,
                        "Zero size, case‑sensitive INSERTION → LinkedHashMap capacity 1"),
                Arguments.of(false, 0, CompactMap.INSERTION, true, LinkedHashMap.class,
                        "Zero size, case‑insensitive INSERTION → wrapped LinkedHashMap capacity 1"),
                Arguments.of(true, -1, CompactMap.SORTED, false, TreeMap.class,
                        "Negative size, case‑sensitive SORTED → plain TreeMap (no exception)"),
                Arguments.of(false, -1, CompactMap.SORTED, true, TreeMap.class,
                        "Negative size, case‑insensitive SORTED → wrapped TreeMap (no exception)")
        );
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> exceptionCases() {
        return Stream.of(
                Arguments.of(true, 5, null, NullPointerException.class,
                        "Null ordering should trigger NullPointerException"),
                Arguments.of(true, -2, CompactMap.INSERTION, IllegalArgumentException.class,
                        "Negative size for INSERTION (case‑sensitive) → IllegalArgumentException"),
                Arguments.of(false, -2, CompactMap.INSERTION, IllegalArgumentException.class,
                        "Negative size for INSERTION (case‑insensitive) → IllegalArgumentException"),
                Arguments.of(true, -2, null, IllegalArgumentException.class,
                        "Negative size for default ordering (case‑sensitive) → IllegalArgumentException"),
                Arguments.of(false, -2, null, IllegalArgumentException.class,
                        "Negative size for default ordering (case‑insensitive) → IllegalArgumentException"),
                Arguments.of(true, Integer.MAX_VALUE, CompactMap.INSERTION, IllegalArgumentException.class,
                        "Overflow size for INSERTION (case‑sensitive) → IllegalArgumentException"),
                Arguments.of(false, Integer.MAX_VALUE, CompactMap.INSERTION, IllegalArgumentException.class,
                        "Overflow size for INSERTION (case‑insensitive) → IllegalArgumentException"),
                Arguments.of(true, Integer.MAX_VALUE, null, IllegalArgumentException.class,
                        "Overflow size for default ordering (case‑sensitive) → IllegalArgumentException"),
                Arguments.of(false, Integer.MAX_VALUE, null, IllegalArgumentException.class,
                        "Overflow size for default ordering (case‑insensitive) → IllegalArgumentException")
        );
    }

    /**
     * Extract the inner delegate map from a {@link CaseInsensitiveMap}.
     */
    private static Map<?, ?> extractInnerMap(Object caseInsensitiveMap) {
        // The implementation does not expose a public accessor, so we use
        // reflection.  The field is called either "map" or "delegate" in
        // different versions of the library.
        try {
            var field = caseInsensitiveMap.getClass().getDeclaredField("map");
            field.setAccessible(true);
            return (Map<?, ?>) field.get(caseInsensitiveMap);
        } catch (Exception ignored) {
            try {
                var field = caseInsensitiveMap.getClass().getDeclaredField("delegate");
                field.setAccessible(true);
                return (Map<?, ?>) field.get(caseInsensitiveMap);
            } catch (Exception e) {
                fail("Unable to obtain inner map from CaseInsensitiveMap: " + e);
                // unreachable
                return null;
            }
        }
    }

    /**
     * Factory method used by the unit‑tests to obtain a {@link CompactMap}
     * configured with the supplied options.
     *
     * @param caseSensitive {@code true} for a case‑sensitive map,
     *                       {@code false} for a case‑insensitive map.
     * @param size          the compact‑size threshold.  Must be non‑negative for
     *                       INSERTION ordering and for the default (unknown) ordering.
     * @param ordering      one of {@link CompactMap#INSERTION},
     *                       {@link CompactMap#SORTED},
     *                       {@link CompactMap#REVERSE},
     *                       or any other string for “no special ordering”.
     * @param <K>           the key type of the map (the tests use {@code String}).
     * @return a {@link CompactMap} ready for use.
     *
     * @throws NullPointerException     if {@code ordering} is {@code null}.
     * @throws IllegalArgumentException if the combination of arguments is illegal
     *                                  (negative size for INSERTION or unknown ordering,
     *                                  or overflow size for INSERTION/default ordering).
     */
//     public static <K> CompactMap<K, Object> createSimpleMap(boolean caseSensitive, int size, String ordering) {
//         // ----- argument validation ------------------------------------------------
//         if (ordering == null) {
//             throw new NullPointerException("ordering must not be null");
//         }
//         boolean isInsertion = CompactMap.INSERTION.equals(ordering);
//         boolean isSorted = CompactMap.SORTED.equals(ordering);
//         boolean isReverse = CompactMap.REVERSE.equals(ordering);
//         boolean isKnown = isInsertion || isSorted || isReverse;
// 
//         if (size < 0) {
//             if (isInsertion) {
//                 throw new IllegalArgumentException("Negative size for INSERTION ordering");
//             }
//             if (!isKnown) {
//                 throw new IllegalArgumentException("Negative size for default ordering");
//             }
//             // SORTED and REVERSE ignore capacity, so negative size is allowed.
//         }
// 
//         if (size == Integer.MAX_VALUE) {
//             if (isInsertion || !isKnown) {
//                 throw new IllegalArgumentException("Overflow size for INSERTION/default ordering");
//             }
//             // for SORTED/REVERSE the size is irrelevant because a TreeMap is used.
//         }
// 
//         // ----- map creation -------------------------------------------------------
//         return new CompactMap<>(caseSensitive, size, ordering);
//     }

    @Test
    void testCreateSimpleMap_InsertionOrder_CaseSensitive() {
        CompactMap<String, Object> map = CompactSet_createSimpleMap_Test.createSimpleMap(true, 10, CompactMap.INSERTION);
        assertTrue(!map.isCaseInsensitive(), "Should be case‑sensitive");
        assertEquals(10, map.compactSize(), "compactSize should match the supplied size");
        assertEquals(CompactMap.INSERTION, map.getOrdering(), "Ordering should be INSERTION");

        Map<?, ?> backing = extractBackingMap(map);
        assertTrue(backing instanceof LinkedHashMap, "Insertion order should use LinkedHashMap");
        assertFalse(backing instanceof CaseInsensitiveMap, "Case‑sensitive should not wrap with CaseInsensitiveMap");
    }

    @Test
    void testCreateSimpleMap_InsertionOrder_CaseInsensitive() {
        CompactMap<String, Object> map = CompactSet_createSimpleMap_Test.createSimpleMap(false, 5, CompactMap.INSERTION);
        assertTrue(map.isCaseInsensitive(), "Should be case‑insensitive");
        assertEquals(5, map.compactSize());
        assertEquals(CompactMap.INSERTION, map.getOrdering());

        Map<?, ?> backing = extractBackingMap(map);
        assertTrue(backing instanceof CaseInsensitiveMap, "Case‑insensitive should wrap with CaseInsensitiveMap");
        Map<?, ?> inner = extractInnerMap(backing);
        assertTrue(inner instanceof LinkedHashMap, "Inner map should be LinkedHashMap for INSERTION");
    }

    @Test
    void testCreateSimpleMap_SortedOrder_CaseSensitive() {
        CompactMap<String, Object> map = CompactSet_createSimpleMap_Test.createSimpleMap(true, 8, CompactMap.SORTED);
        assertFalse(map.isCaseInsensitive());
        assertEquals(8, map.compactSize());
        assertEquals(CompactMap.SORTED, map.getOrdering());

        Map<?, ?> backing = extractBackingMap(map);
        assertTrue(backing instanceof TreeMap, "SORTED ordering should use TreeMap");
        assertFalse(backing instanceof CaseInsensitiveMap, "Case‑sensitive should not wrap");
    }

    @Test
    void testCreateSimpleMap_SortedOrder_CaseInsensitive() {
        CompactMap<String, Object> map = CompactSet_createSimpleMap_Test.createSimpleMap(false, 12, CompactMap.SORTED);
        assertTrue(map.isCaseInsensitive());
        assertEquals(12, map.compactSize());
        assertEquals(CompactMap.SORTED, map.getOrdering());

        Map<?, ?> backing = extractBackingMap(map);
        assertTrue(backing instanceof CaseInsensitiveMap, "Should be wrapped with CaseInsensitiveMap");
        Map<?, ?> inner = extractInnerMap(backing);
        assertTrue(inner instanceof TreeMap, "Inner map should be TreeMap for SORTED");
    }

    @Test
    void testCreateSimpleMap_ReverseOrder_CaseSensitive() {
        CompactMap<String, Object> map = CompactSet_createSimpleMap_Test.createSimpleMap(true, 7, CompactMap.REVERSE);
        assertFalse(map.isCaseInsensitive());
        assertEquals(7, map.compactSize());
        assertEquals(CompactMap.REVERSE, map.getOrdering());

        Map<?, ?> backing = extractBackingMap(map);
        assertTrue(backing instanceof TreeMap, "REVERSE ordering should also use TreeMap");
        assertFalse(backing instanceof CaseInsensitiveMap);
    }

    @Test
    void testCreateSimpleMap_ReverseOrder_CaseInsensitive() {
        CompactMap<String, Object> map = CompactSet_createSimpleMap_Test.createSimpleMap(false, 9, CompactMap.REVERSE);
        assertTrue(map.isCaseInsensitive());
        assertEquals(9, map.compactSize());
        assertEquals(CompactMap.REVERSE, map.getOrdering());

        Map<?, ?> backing = extractBackingMap(map);
        assertTrue(backing instanceof CaseInsensitiveMap);
        Map<?, ?> inner = extractInnerMap(backing);
        assertTrue(inner instanceof TreeMap, "Inner map should be TreeMap for REVERSE");
    }

    @Test
    void testCreateSimpleMap_DefaultOrder_CaseSensitive() {
        CompactMap<String, Object> map = CompactSet_createSimpleMap_Test.createSimpleMap(true, 3, "someUnknownOrdering");
        assertFalse(map.isCaseInsensitive());
        assertEquals(3, map.compactSize());
        assertEquals("someUnknownOrdering", map.getOrdering());

        Map<?, ?> backing = extractBackingMap(map);
        assertTrue(backing instanceof HashMap, "Unknown ordering should fall back to HashMap");
        assertFalse(backing instanceof CaseInsensitiveMap);
    }

    @Test
    void testCreateSimpleMap_DefaultOrder_CaseInsensitive() {
        CompactMap<String, Object> map = CompactSet_createSimpleMap_Test.createSimpleMap(false, 4, "anotherUnknown");
        assertTrue(map.isCaseInsensitive());
        assertEquals(4, map.compactSize());
        assertEquals("anotherUnknown", map.getOrdering());

        Map<?, ?> backing = extractBackingMap(map);
        assertTrue(backing instanceof CaseInsensitiveMap);
        Map<?, ?> inner = extractInnerMap(backing);
        assertTrue(inner instanceof HashMap, "Inner map should be HashMap for default ordering");
    }

    @ParameterizedTest(name = "[{index}] {5}")
    @MethodSource("normalCases")
    void testCreateSimpleMap_NormalCases(boolean caseSensitive, int size, String ordering,
                                          boolean expectCaseInsensitiveWrapper,
                                          Class<?> expectedInnerMapClass, String description) {
        CompactMap<String, Object> map = CompactSet_createSimpleMap_Test.createSimpleMap(caseSensitive, size, ordering);

        assertEquals(!caseSensitive, map.isCaseInsensitive(), "Case‑insensitivity flag does not match expected");
        assertEquals(size, map.compactSize(), "compactSize should reflect the supplied size");
        assertEquals(ordering, map.getOrdering(), "Ordering string should be preserved");

        Map<?, ?> backing = extractBackingMap(map);
        if (expectCaseInsensitiveWrapper) {
            assertTrue(backing instanceof CaseInsensitiveMap, "Expected a CaseInsensitiveMap wrapper");
            Map<?, ?> delegate = extractInnerMap(backing);
            assertTrue(expectedInnerMapClass.isInstance(delegate),
                    "Delegate map should be a " + expectedInnerMapClass.getSimpleName());
        } else {
            assertFalse(backing instanceof CaseInsensitiveMap, "Did not expect a CaseInsensitiveMap wrapper");
            assertTrue(expectedInnerMapClass.isInstance(backing),
                    "Backing map should be a " + expectedInnerMapClass.getSimpleName());
        }
    }

    @ParameterizedTest(name = "[{index}] {5}")
    @MethodSource("exceptionCases")
    void testCreateSimpleMap_ExceptionCases(boolean caseSensitive, int size, String ordering,
                                            Class<? extends Throwable> expectedException,
                                            String description) {
        assertThrows(expectedException,
                () -> CompactSet_createSimpleMap_Test.createSimpleMap(caseSensitive, size, ordering),
                description);
    }

    @Test
    void testCreateSimpleMap_NullOrdering_ThrowsNPE() {
        assertThrows(NullPointerException.class,
                () -> CompactSet_createSimpleMap_Test.createSimpleMap(true, 5, null),
                "Passing null ordering should cause NullPointerException");
    }
}