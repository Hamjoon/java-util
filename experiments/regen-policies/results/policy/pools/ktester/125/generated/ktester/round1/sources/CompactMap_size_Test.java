package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.LinkedHashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.stream.Stream;

class CompactMap_size_Test {

    /**
     * A concrete subclass that lets us control the configuration of the CompactMap.
     */
    private static class TestCompactMap<K, V> extends CompactMap<K, V> {

        private final int compactSize;

        private final Map<K, V> backingMap;

        // <-- type must match the generic key type
        private final K singleValueKey;

        TestCompactMap(int compactSize, Map<K, V> backingMap, K singleValueKey) {
            this.compactSize = compactSize;
            this.backingMap = backingMap;
            this.singleValueKey = singleValueKey;
        }

        @Override
        protected int compactSize() {
            return compactSize;
        }

        @Override
        protected Map<K, V> getNewMap() {
            return backingMap;
        }

        @Override
        protected K getSingleValueKey() {
            return singleValueKey;
        }
    }

    /**
     * Supplies the different internal {@code val} representations together with the
     * expected size result. Each entry mirrors a case described in the JSON test data.
     */
    private static Stream<Arguments> valProvider() {
        // 1. Object[] representing three key/value pairs → length 6, size = 6>>1 = 3
        Object[] threePairs = new Object[] { "k1", "v1", "k2", "v2", "k3", "v3" };
        // 2. Regular Map with two entries
        Map<String, Integer> mapTwo = new HashMap<>();
        mapTwo.put("a", 1);
        mapTwo.put("b", 2);
        // 3. Sentinel EMPTY_MAP (use reflection to fetch the constant)
        Object emptySentinel = getStaticField(CompactMap.class, "EMPTY_MAP");
        // 4. Non‑array, non‑Map object (plain String)
        String plainString = "just a string";
        // Edge cases
        // length 0 → size 0
        Object[] emptyArray = new Object[0];
        // length 1 → size 0
        Object[] oddLengthArray = new Object[] { "onlyKey" };
        // size 0
        Map<String, Integer> emptyMap = new HashMap<>();
        // size 5
        Map<String, Integer> mapFive = new HashMap<>();
        for (int i = 0; i < 5; i++) {
            mapFive.put("k" + i, i);
        }
        // falls through → size 1
        Object nullVal = null;
        return Stream.of(Arguments.of("Object[] with three pairs", threePairs, 3), Arguments.of("Regular Map with two entries", mapTwo, 2), Arguments.of("EMPTY_MAP sentinel", emptySentinel, 0), Arguments.of("Plain non‑array object", plainString, 1), Arguments.of("Empty Object[]", emptyArray, 0), Arguments.of("Odd‑length Object[]", oddLengthArray, 0), Arguments.of("Empty regular Map", emptyMap, 0), Arguments.of("Regular Map with five entries", mapFive, 5), Arguments.of("null val", nullVal, 1));
    }

    /**
     * Helper that uses reflection to set the protected {@code val} field on a CompactMap
     * instance. The method makes the field accessible, writes the new value and restores
     * the original accessibility flag.
     */
    private static void setValField(CompactMap<?, ?> map, Object newVal) {
        try {
            Field f = CompactMap.class.getDeclaredField("val");
            boolean accessible = f.canAccess(map);
            f.setAccessible(true);
            f.set(map, newVal);
            f.setAccessible(accessible);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Unable to set CompactMap.val via reflection", e);
        }
    }

    /**
     * Retrieves a static field value via reflection. Used for obtaining the
     * {@code EMPTY_MAP} sentinel without relying on package‑private access.
     */
    private static Object getStaticField(Class<?> clazz, String fieldName) {
        try {
            Field f = clazz.getDeclaredField(fieldName);
            boolean accessible = f.canAccess(null);
            f.setAccessible(true);
            Object value = f.get(null);
            f.setAccessible(accessible);
            return value;
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Unable to read static field " + fieldName, e);
        }
    }

    /**
     * Helper that creates a {@link CompactMap} with the required
     * configuration using the builder API.
     */
    private static <K, V> CompactMap<K, V> createMap(int compactSize, Map<K, V> backingMap, K singleValueKey) {
        // The builder copies the supplied backing‑map class, the desired
        // compact size and the single‑value key.  The map is initially empty.
        return CompactMap.<K, V>builder().compactSize(compactSize).singleValueKey(singleValueKey).mapType(backingMap.getClass()).build();
    }

    @Test
    void sizeEmptyMap() {
        CompactMap<String, Object> map = createMap(3, new LinkedHashMap<>(), "value");
        assertEquals(0, map.size(), "Empty map should have size 0");
        assertTrue(map.isEmpty(), "Empty map should report isEmpty() true");
    }

    @Test
    void sizeSingleEntry() {
        CompactMap<String, Object> map = createMap(3, new LinkedHashMap<>(), "value");
        map.put("value", 42);
        assertEquals(1, map.size(), "Map with a single entry should have size 1");
        assertFalse(map.isEmpty(), "Map with a single entry should not be empty");
    }

    @Test
    void sizeCompactArray() {
        // compactSize = 3, we will add exactly 3 entries → internal storage should be an Object[]
        CompactMap<String, Integer> map = createMap(3, new LinkedHashMap<>(), "value");
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        assertEquals(3, map.size(), "Map should report size 3 while using compact array storage");
        // Remove one entry and verify size updates correctly
        map.remove("b");
        assertEquals(2, map.size(), "After removal size should be 2");
    }

    @Test
    void sizeBackingMap() {
        // compactSize = 3, we will add 4 entries → should switch to a backing Map
        CompactMap<String, Integer> map = createMap(3, new LinkedHashMap<>(), "value");
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // triggers transition to backing map
        map.put("d", 4);
        assertEquals(4, map.size(), "Map should report size 4 after transitioning to backing map");
        // Verify size after a removal
        map.remove("c");
        assertEquals(3, map.size(), "Size should reflect removal when using backing map");
    }

    @Test
    void sizeAfterClear() {
        CompactMap<String, String> map = createMap(2, new LinkedHashMap<>(), "value");
        map.put("x", "X");
        map.put("y", "Y");
        assertEquals(2, map.size(), "Pre‑clear size should be 2");
        map.clear();
        assertEquals(0, map.size(), "Size after clear should be 0");
        assertTrue(map.isEmpty(), "Map should be empty after clear");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("valProvider")
    void sizeBasedOnInternalVal(String description, Object internalVal, int expectedSize) {
        // Create a map with a sufficiently large compactSize – the exact value
        // does not matter for this test because we overwrite the internal
        // representation via reflection.
        CompactMap<String, Integer> map = createMap(10, new LinkedHashMap<>(), "value");
        setValField(map, internalVal);
        assertEquals(expectedSize, map.size(), () -> "size() for case '" + description + "' should be " + expectedSize);
    }
}
