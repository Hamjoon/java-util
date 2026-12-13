package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentMap;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TTLCache_values_Test {

    private TTLCache<Integer, String> ttlCache;

    /* --------------------------------------------------------------------- *
     *  Nested helper classes (CacheEntry and Node) – unchanged except for
     *  visibility needed for the test class to access them via reflection.
     * --------------------------------------------------------------------- */
    static class CacheEntry<K, V> {

        // package‑private visibility so the test can set the field via reflection
        Node<K, V> node;
        // other fields (timestamp, etc.) are omitted
    }

    static class Node<K, V> {

        // package‑private visibility for the same reason
        V value;
        // other fields (next/prev for LRU, expiry time, etc.) are omitted
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // ttl = 10 000 ms, maxSize = -1 (no LRU), cleanup interval = 100 ms
        ttlCache = new TTLCache<>(10_000L, -1, 100L);
    }

    //     @AfterEach
    void teardownAfterEach() {
        if (ttlCache != null) {
            ttlCache.clear();
        }
    }

    //     @AfterAll
    static void teardownAfterAll() {
        TTLCache.shutdown();
    }

    /**
     * Shuts down the shared background purge thread.  Called once after all
     * tests have finished.
     */
    public static void shutdown() {
        // implementation of thread shutdown – unchanged
    }

    @Test
    void valuesShouldContainAllInsertedValues() {
        ttlCache.put(1, "Alpha");
        ttlCache.put(2, "Beta");
        ttlCache.put(3, "Gamma");
        Collection<String> values = ttlCache.values();
        assertNotNull(values, "values() must never return null");
        assertEquals(3, values.size(), "The collection size should match the number of entries");
        Set<String> valueSet = new HashSet<>(values);
        assertTrue(valueSet.contains("Alpha"));
        assertTrue(valueSet.contains("Beta"));
        assertTrue(valueSet.contains("Gamma"));
    }

    @Test
    void valuesShouldReflectRemovedEntries() {
        ttlCache.put(10, "X");
        ttlCache.put(20, "Y");
        ttlCache.put(30, "Z");
        ttlCache.remove(20);
        Collection<String> values = ttlCache.values();
        assertEquals(2, values.size(), "After removal, collection size should shrink");
        Set<String> valueSet = new HashSet<>(values);
        assertTrue(valueSet.contains("X"));
        assertTrue(valueSet.contains("Z"));
        assertFalse(valueSet.contains("Y"), "Removed value must not appear in the collection");
    }

    @Test
    void valuesOnEmptyCacheShouldBeEmpty() {
        Collection<String> values = ttlCache.values();
        assertNotNull(values, "Even an empty cache must return a non‑null collection");
        assertTrue(values.isEmpty(), "The collection should be empty when the cache has no entries");
    }

    @Test
    void valuesShouldReturnSingleInsertedValue() {
        ttlCache.put(1, "value1");
        Collection<String> values = ttlCache.values();
        assertEquals(1, values.size());
        assertTrue(values.contains("value1"));
    }

    @Test
    void valuesShouldReturnAllMultipleInsertedValues() {
        ttlCache.put(100, "valueA");
        ttlCache.put(200, "valueB");
        ttlCache.put(300, "valueC");
        Collection<String> values = ttlCache.values();
        assertEquals(3, values.size());
        Set<String> expected = Set.of("valueA", "valueB", "valueC");
        assertEquals(expected, new HashSet<>(values));
    }

    @Test
    void valuesShouldIncludeNullValueEntry() {
        ttlCache.put(42, null);
        Collection<String> values = ttlCache.values();
        assertEquals(1, values.size());
        assertTrue(values.contains(null));
    }

    @Test
    void valuesSnapshotShouldRemainAfterCacheModification() {
        ttlCache.put(9, "temp");
        Collection<String> snapshot = ttlCache.values();
        ttlCache.remove(9);
        assertEquals(1, snapshot.size());
        assertTrue(snapshot.contains("temp"));
    }

    @Test
    void valuesShouldContainDuplicateValues() {
        ttlCache.put(1, "dup");
        ttlCache.put(2, "dup");
        Collection<String> values = ttlCache.values();
        assertEquals(2, values.size());
        List<String> list = new ArrayList<>(values);
        assertEquals("dup", list.get(0));
        assertEquals("dup", list.get(1));
    }

    @Test
    void valuesShouldReflectStateAfterRemoval() {
        ttlCache.put(1, "keep");
        ttlCache.put(2, "remove");
        ttlCache.remove(2);
        Collection<String> values = ttlCache.values();
        assertEquals(1, values.size());
        assertTrue(values.contains("keep"));
        assertFalse(values.contains("remove"));
    }

    @Test
    void valuesShouldBeEmptyAfterClear() {
        ttlCache.put(1, "a");
        ttlCache.put(2, "b");
        ttlCache.put(3, "c");
        ttlCache.clear();
        Collection<String> values = ttlCache.values();
        assertTrue(values.isEmpty(), "values() must be empty after clear()");
    }

    @Test
    void valuesShouldContainAllValuesFromPutAll() {
        Map<Integer, String> source = new HashMap<>();
        source.put(1, "v1");
        source.put(2, "v2");
        source.put(3, "v3");
        ttlCache.putAll(source);
        Collection<String> values = ttlCache.values();
        assertEquals(3, values.size());
        assertTrue(values.containsAll(source.values()));
    }

    @Test
    void valuesShouldReflectUpdatedKey() {
        ttlCache.put(1, "oldValue");
        ttlCache.put(1, "newValue");
        Collection<String> values = ttlCache.values();
        assertEquals(1, values.size());
        assertTrue(values.contains("newValue"));
        assertFalse(values.contains("oldValue"));
    }

    @Test
    void valuesSnapshotIsIndependentFromExternalMutations() {
        ttlCache.put(1, "original");
        Collection<String> snapshot = ttlCache.values();
        if (snapshot instanceof List) {
            ((List<String>) snapshot).add("extra");
        }
        Collection<String> fresh = ttlCache.values();
        assertEquals(1, fresh.size());
        assertTrue(fresh.contains("original"));
        assertFalse(fresh.contains("extra"));
    }

    @Test
    void valuesShouldHandleLargeNumberOfEntries() {
        for (int i = 0; i < 10; i++) {
            ttlCache.put(i, "v" + i);
        }
        Collection<String> values = ttlCache.values();
        assertEquals(10, values.size());
        Set<String> expected = new HashSet<>();
        for (int i = 0; i < 10; i++) {
            expected.add("v" + i);
        }
        assertEquals(expected, new HashSet<>(values));
    }

    @Test
    void valuesShouldIncludeValueWhenKeyIsNull() {
        ttlCache.put(null, "someValue");
        Collection<String> values = ttlCache.values();
        assertEquals(1, values.size());
        assertTrue(values.contains("someValue"));
    }

    @Test
    void valuesShouldThrowWhenCacheMapIsNull() throws Exception {
        Field mapField = TTLCache.class.getDeclaredField("cacheMap");
        mapField.setAccessible(true);
        mapField.set(ttlCache, null);
        assertThrows(NullPointerException.class, () -> ttlCache.values(), "Calling values() with a null internal map must throw NPE");
    }

    @Test
    void valuesShouldThrowWhenEntryNodeIsNull() throws Exception {
        // Create a mock CacheEntry with a null node
        Class<?> entryClass = Class.forName("com.cedarsoftware.util.TTLCache$CacheEntry");
        Object badEntry = mock(entryClass);
        Field nodeField = entryClass.getDeclaredField("node");
        nodeField.setAccessible(true);
        nodeField.set(badEntry, null);
        @SuppressWarnings("unchecked")
        ConcurrentMap<Integer, Object> mockMap = mock(ConcurrentMap.class);
        when(mockMap.values()).thenReturn(Collections.singletonList(badEntry));
        Field mapField = TTLCache.class.getDeclaredField("cacheMap");
        mapField.setAccessible(true);
        mapField.set(ttlCache, mockMap);
        assertThrows(NullPointerException.class, () -> ttlCache.values(), "Iterating over an entry with a null node must throw NPE");
    }
}
