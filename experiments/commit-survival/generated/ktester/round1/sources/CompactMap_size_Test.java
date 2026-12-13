package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class CompactMap_size_Test {

    /**
     * Subclass that forces a very small {@code compactSize} so that the internal
     * representation switches to a regular {@link Map} after only two entries.
     */
    private static class SmallCompactMap<K, V> extends CompactMap<K, V> {

        @Override
        protected int compactSize() {
            // Force transition to a delegate Map after two entries
            return 2;
        }
    }

    /* --------------------------------------------------------------------- */
    private static void setInternalVal(CompactMap<?, ?> map, Object newVal) throws Exception {
        Field f = CompactMap.class.getDeclaredField("val");
        f.setAccessible(true);
        f.set(map, newVal);
    }

    private static Stream<Arguments> branchCoverageProvider() {
        // 1. EMPTY_MAP branch – already covered by public test, but we keep it for completeness
        CompactMap<?, ?> dummy = new CompactMap<>();
        Object emptyMapSentinel = getEmptyMapSentinel();
        // 2. Plain non‑array, non‑Map object (e.g., a String) → final else branch → 1
        String plainObject = "I am not a Map nor an array";
        // 3. Object[] with two key/value pairs (length 4) → array branch → 2
        Object[] twoPairs = new Object[] { "k1", "v1", "k2", "v2" };
        // 4. HashMap with three entries → map branch → 3
        Map<String, String> threeEntryMap = new HashMap<>();
        threeEntryMap.put("a", "1");
        threeEntryMap.put("b", "2");
        threeEntryMap.put("c", "3");
        return Stream.of(arguments("empty map sentinel (EMPTY_MAP) → size 0", emptyMapSentinel, 0), arguments("plain non‑array, non‑Map object → size 1", plainObject, 1), arguments("Object[] with two key/value pairs → size 2", twoPairs, 2), arguments("HashMap with three entries → size 3", threeEntryMap, 3));
    }

    private static Stream<Arguments> edgeCaseProvider() {
        // Empty Object[]
        Object[] emptyArray = new Object[0];
        // Object[] with exactly one key/value pair (length 2) → size 1
        Object[] onePair = new Object[] { "onlyKey", "onlyValue" };
        // Empty HashMap
        Map<String, String> emptyMap = new HashMap<>();
        // HashMap with a single entry
        Map<String, String> singleEntryMap = new HashMap<>();
        singleEntryMap.put("k", "v");
        // null value for val (falls through to final else branch → 1)
        Object nullVal = null;
        return Stream.of(arguments("empty Object[] (length 0) → size 0", emptyArray, 0), arguments("Object[] with one key/value pair (length 2) → size 1", onePair, 1), arguments("empty HashMap → size 0", emptyMap, 0), arguments("HashMap with one entry → size 1", singleEntryMap, 1), arguments("null internal val → size 1", nullVal, 1));
    }

    private static Stream<Arguments> publicOperationProvider() {
        // 1. new map then clear()
        CompactMap<String, String> cleared = new CompactMap<>();
        cleared.clear();
        // 2. single put
        CompactMap<String, String> single = new CompactMap<>();
        single.put("k", "v");
        // 3. two puts
        CompactMap<String, String> two = new CompactMap<>();
        two.put("k1", "v1");
        two.put("k2", "v2");
        // 4. putAll three entries
        CompactMap<String, String> threePutAll = new CompactMap<>();
        Map<String, String> source = new HashMap<>();
        source.put("a", "1");
        source.put("b", "2");
        source.put("c", "3");
        threePutAll.putAll(source);
        // 5. add three then remove all
        CompactMap<String, String> removedAll = new CompactMap<>();
        removedAll.put("x", "1");
        removedAll.put("y", "2");
        removedAll.put("z", "3");
        removedAll.remove("x");
        removedAll.remove("y");
        removedAll.remove("z");
        return Stream.of(arguments("new map then clear() → size 0", cleared, 0), arguments("single put → size 1", single, 1), arguments("two puts → size 2", two, 2), arguments("putAll three entries → size 3", threePutAll, 3), arguments("add three then remove all → size 0", removedAll, 0));
    }

    /* --------------------------------------------------------------------- */
    private static Object getEmptyMapSentinel() {
        try {
            Field f = CompactMap.class.getDeclaredField("EMPTY_MAP");
            f.setAccessible(true);
            // static field
            return f.get(null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void sizeEmptyMap() {
        CompactMap<String, String> map = new CompactMap<>();
        assertEquals(0, map.size(), "Empty CompactMap should report size 0");
    }

    @Test
    void sizeSingleEntry() {
        CompactMap<String, String> map = new CompactMap<>();
        map.put("key", "value");
        assertEquals(1, map.size(), "CompactMap with one entry should report size 1");
    }

    @Test
    void sizeTwoEntriesUsesObjectArray() {
        CompactMap<String, String> map = new CompactMap<>();
        map.put("k1", "v1");
        map.put("k2", "v2");
        // With the default compactSize (>=2) two entries are stored in an Object[]
        assertEquals(2, map.size(), "CompactMap with two entries should report size 2");
    }

    @Test
    void sizeMoreThanCompactSizeUsesDelegateMap() {
        // Override compactSize to a small number so we can trigger the Map backing quickly
        CompactMap<String, String> map = new SmallCompactMap<>();
        map.put("a", "1");
        map.put("b", "2");
        // third entry forces transition to a regular Map
        map.put("c", "3");
        assertEquals(3, map.size(), "CompactMap that has transitioned to a delegate Map should report correct size");
    }

    @Test
    void sizeAfterClearReturnsZero() {
        CompactMap<String, String> map = new CompactMap<>();
        map.put("x", "y");
        map.clear();
        assertEquals(0, map.size(), "CompactMap should report size 0 after clear()");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("branchCoverageProvider")
    void size_branchCoverage(String description, Object internalVal, int expectedSize) throws Exception {
        CompactMap<String, String> map = new CompactMap<>();
        setInternalVal(map, internalVal);
        assertEquals(expectedSize, map.size(), () -> "Branch test failed: " + description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("edgeCaseProvider")
    void size_edgeCases(String description, Object internalVal, int expectedSize) throws Exception {
        CompactMap<String, String> map = new CompactMap<>();
        setInternalVal(map, internalVal);
        assertEquals(expectedSize, map.size(), () -> "Edge‑case test failed: " + description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("publicOperationProvider")
    void size_afterPublicOperations(String description, CompactMap<String, String> map, int expectedSize) {
        assertEquals(expectedSize, map.size(), () -> "Public‑operation test failed: " + description);
    }
}
