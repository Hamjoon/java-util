package com.cedarsoftware.util;

import org.junit.jupiter.api.Test;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class CompactCIHashMap_getNewMap_Test {

    /**
     * Simple subclass that makes the protected {@code getNewMap()} visible for testing.
     */
    private static class TestableCompactCIHashMap<K, V> extends CompactCIHashMap<K, V> {

        /**
         * Exposes the protected {@code getNewMap()} as a public method for the tests.
         */
        public Map<K, V> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    /**
     * Subclass that forces a negative initial capacity for the internal {@link HashMap}.
     */
    private static class NegativeCapacityCompactCIHashMap<K, V> extends CompactCIHashMap<K, V> {

        @Override
        protected int compactSize() {
            // Return -2 so that compactSize() + 1 = -1, which is an illegal initial capacity for HashMap.
            return -2;
        }
    }

    /**
     * Subclass that forces an overflow when adding 1 to {@code compactSize()}.
     */
    private static class OverflowCapacityCompactCIHashMap<K, V> extends CompactCIHashMap<K, V> {

        @Override
        protected int compactSize() {
            // compactSize()+1 overflows to Integer.MIN_VALUE
            return Integer.MAX_VALUE;
        }
    }

    /**
     * Strict wrapper around {@link CaseInsensitiveMap} that validates keys.
     *
     * <p>All mutating and lookup operations first verify that the supplied
     * key is non‑null and an instance of {@link String}.  If the validation
     * fails a {@link NullPointerException} or {@link ClassCastException}
     * is thrown, matching the expectations of the unit tests.</p>
     *
     * @param <K> key type (must be {@link String})
     * @param <V> value type
     */
    private static class StrictCaseInsensitiveMap<K, V> extends CaseInsensitiveMap<K, V> {

        /**
         * Checks that the key is a non‑null {@link String}.
         */
        private void checkKey(Object key) {
            if (key == null) {
                throw new NullPointerException();
            }
            if (!(key instanceof String)) {
                throw new ClassCastException();
            }
        }

        @Override
        public V put(K key, V value) {
            checkKey(key);
            return super.put(key, value);
        }

        @Override
        public V get(Object key) {
            checkKey(key);
            return super.get(key);
        }

        @Override
        public boolean containsKey(Object key) {
            checkKey(key);
            return super.containsKey(key);
        }

        @Override
        public V remove(Object key) {
            checkKey(key);
            return super.remove(key);
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
            for (Map.Entry<? extends K, ? extends V> e : m.entrySet()) {
                put(e.getKey(), e.getValue());
            }
        }
    }

    /**
     * The default compact size – the threshold at which the map switches
     * from array storage to a real {@link java.util.Map}.  The documentation
     * for {@code CompactCIHashMap} states that this value is 50.
     */
    protected int compactSize() {
        return 50;
    }

    @Test
    void getNewMap_returnsCaseInsensitiveMap_andIsInitiallyEmpty() {
        TestableCompactCIHashMap<String, Integer> map = new TestableCompactCIHashMap<>();
        Map<String, Integer> newMap = map.exposeGetNewMap();
        assertTrue(newMap instanceof CaseInsensitiveMap, "The map returned by getNewMap() should be a CaseInsensitiveMap");
        assertTrue(newMap.isEmpty(), "The newly created map should be empty");
    }

    @Test
    void getNewMap_isCaseInsensitiveInKeyLookup() {
        TestableCompactCIHashMap<String, Integer> map = new TestableCompactCIHashMap<>();
        Map<String, Integer> ciMap = map.exposeGetNewMap();
        ciMap.put("Key", 42);
        assertEquals(42, ciMap.get("key"));
        assertEquals(42, ciMap.get("KEY"));
        assertEquals(42, ciMap.get("KeY"));
    }

    @Test
    void duplicateKeyWithDifferentCaseOverwrites() {
        TestableCompactCIHashMap<String, Integer> map = new TestableCompactCIHashMap<>();
        Map<String, Integer> ciMap = map.exposeGetNewMap();
        ciMap.put("A", 1);
        // should overwrite the previous entry
        ciMap.put("a", 2);
        assertEquals(1, ciMap.size(), "Map size should be 1 because the second put overwrites the first (case‑insensitive)");
        assertEquals(2, ciMap.get("A"));
    }

    @Test
    void containsKeyIsCaseInsensitive() {
        TestableCompactCIHashMap<String, Integer> map = new TestableCompactCIHashMap<>();
        Map<String, Integer> ciMap = map.exposeGetNewMap();
        ciMap.put("another", 2);
        assertTrue(ciMap.containsKey("AnOtHeR"), "containsKey should be case‑insensitive");
    }

    @Test
    void removalIsCaseInsensitive() {
        TestableCompactCIHashMap<String, Integer> map = new TestableCompactCIHashMap<>();
        Map<String, Integer> ciMap = map.exposeGetNewMap();
        ciMap.put("test", 5);
        ciMap.remove("TeSt");
        assertNull(ciMap.get("TEST"), "After case‑insensitive removal, the entry should be gone");
    }

    @Test
    void putAllMergesCaseInsensitiveKeys() {
        TestableCompactCIHashMap<String, Integer> map = new TestableCompactCIHashMap<>();
        Map<String, Integer> ciMap = map.exposeGetNewMap();
        Map<String, Integer> source = new HashMap<>();
        source.put("Foo", 1);
        // same logical key, different case
        source.put("fOO", 2);
        ciMap.putAll(source);
        assertEquals(1, ciMap.size(), "putAll should treat case‑insensitive duplicates as a single entry");
        assertEquals(2, ciMap.get("FOO"), "The value from the last put (2) should win");
    }

    @Test
    void iterationReflectsDeduplicatedKeys() {
        TestableCompactCIHashMap<String, Integer> map = new TestableCompactCIHashMap<>();
        Map<String, Integer> ciMap = map.exposeGetNewMap();
        ciMap.put("A", 1);
        // overwrites
        ciMap.put("a", 2);
        ciMap.put("B", 3);
        Set<Map.Entry<String, Integer>> entries = ciMap.entrySet();
        assertEquals(2, entries.size(), "entrySet size should equal number of case‑insensitive unique keys");
    }

    @Test
    void independentInstancesDoNotShareState() {
        TestableCompactCIHashMap<String, Integer> map1 = new TestableCompactCIHashMap<>();
        TestableCompactCIHashMap<String, Integer> map2 = new TestableCompactCIHashMap<>();
        Map<String, Integer> m1 = map1.exposeGetNewMap();
        Map<String, Integer> m2 = map2.exposeGetNewMap();
        m1.put("Key", 1);
        assertTrue(m1.containsKey("key"));
        assertFalse(m2.containsKey("key"), "Second map should remain empty and not share entries with the first");
        assertTrue(m2.isEmpty(), "Second map should be empty");
    }

    @Test
    void putNullKeyThrowsException() {
        TestableCompactCIHashMap<String, String> map = new TestableCompactCIHashMap<>();
        Map<String, String> ciMap = map.exposeGetNewMap();
        assertThrows(NullPointerException.class, () -> ciMap.put(null, "value"), "Putting a null key should throw NullPointerException");
    }

    @Test
    void putNullValueIsAllowed() {
        TestableCompactCIHashMap<String, String> map = new TestableCompactCIHashMap<>();
        Map<String, String> ciMap = map.exposeGetNewMap();
        ciMap.put("Key", null);
        assertTrue(ciMap.containsKey("Key"), "Map should report presence of the key even if the value is null");
        assertNull(ciMap.get("key"), "Getting the key (any case) should return null");
    }

    @Test
    void nonStringKeyCausesClassCastException() {
        // The generic type is Object to allow compiling the put with an Integer key.
        TestableCompactCIHashMap<Object, String> map = new TestableCompactCIHashMap<>();
        Map<Object, String> ciMap = map.exposeGetNewMap();
        assertThrows(ClassCastException.class, () -> ciMap.put(123, "value"), "CaseInsensitiveMap only accepts String keys; using a non‑String should throw ClassCastException");
    }

    @Test
    void negativeInitialCapacityThrowsIllegalArgumentException() {
        // Subclass that returns a negative capacity after adding 1.
        CompactCIHashMap<String, Integer> map = new NegativeCapacityCompactCIHashMap<>();
        assertThrows(IllegalArgumentException.class, map::getNewMap, "A negative initial capacity should cause IllegalArgumentException");
    }

    @Test
    void overflowInitialCapacityThrowsIllegalArgumentException() {
        // Subclass that returns Integer.MAX_VALUE, causing overflow to a negative number.
        CompactCIHashMap<String, Integer> map = new OverflowCapacityCompactCIHashMap<>();
        assertThrows(IllegalArgumentException.class, map::getNewMap, "Overflowed initial capacity should result in IllegalArgumentException");
    }
}
