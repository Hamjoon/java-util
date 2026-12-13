package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentMap;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TTLCache_values_Test {

    private TTLCache<Integer, String> ttlCache;

    /**
     * Create a fresh cache before each test.  A relatively large TTL and a short cleanup
     * interval are used so that entries do not expire during the test execution.
     */
    @BeforeEach
    void setupBeforeEach() {
        // ttl = 10 000 ms, maxSize = -1 (no LRU), cleanup interval = 100 ms
        ttlCache = new TTLCache<>(10_000L, -1, 100L);
    }

    /**
     * Clear the cache after each test to avoid cross‑test contamination.
     */
    @AfterEach
    void teardownAfterEach() {
        if (ttlCache != null) {
            ttlCache.clear();
        }
    }

    /**
     * Shut down the shared purge thread after all tests have completed.
     */
    @AfterAll
    static void teardownAfterAll() {
        TTLCache.shutdown();
    }

    /**
     * Verify that {@link TTLCache#values()} returns a collection containing all values
     * currently stored in the cache.  The order of the returned collection is not
     * guaranteed, therefore we compare using a {@link Set}.
     */
    @Test
    void valuesShouldContainAllInsertedValues() {
        // GIVEN
        ttlCache.put(1, "Alpha");
        ttlCache.put(2, "Beta");
        ttlCache.put(3, "Gamma");
        // WHEN
        Collection<String> values = ttlCache.values();
        // THEN
        assertNotNull(values, "values() must never return null");
        assertEquals(3, values.size(), "The collection size should match the number of entries");
        // Convert to a Set for order‑independent comparison
        Set<String> valueSet = new HashSet<>(values);
        assertTrue(valueSet.contains("Alpha"));
        assertTrue(valueSet.contains("Beta"));
        assertTrue(valueSet.contains("Gamma"));
    }

    /**
     * Ensure that {@link TTLCache#values()} reflects removals from the cache.
     */
    @Test
    void valuesShouldReflectRemovedEntries() {
        // GIVEN
        ttlCache.put(10, "X");
        ttlCache.put(20, "Y");
        ttlCache.put(30, "Z");
        // WHEN – remove one entry
        ttlCache.remove(20);
        // THEN
        Collection<String> values = ttlCache.values();
        assertEquals(2, values.size(), "After removal, collection size should shrink");
        Set<String> valueSet = new HashSet<>(values);
        assertTrue(valueSet.contains("X"));
        assertTrue(valueSet.contains("Z"));
        assertFalse(valueSet.contains("Y"), "Removed value must not appear in the collection");
    }

    /**
     * Verify that an empty cache yields an empty collection from {@code values()}.
     */
    @Test
    void valuesOnEmptyCacheShouldBeEmpty() {
        // GIVEN – cache is freshly created and therefore empty
        // WHEN
        Collection<String> values = ttlCache.values();
        // THEN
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
        // snapshot should contain "temp"
        Collection<String> snapshot = ttlCache.values();
        // modify the cache after snapshot taken
        ttlCache.remove(9);
        // The snapshot must still contain the original value
        assertEquals(1, snapshot.size());
        assertTrue(snapshot.contains("temp"));
    }

    @Test
    void valuesShouldContainDuplicateValues() {
        ttlCache.put(1, "dup");
        ttlCache.put(2, "dup");
        Collection<String> values = ttlCache.values();
        assertEquals(2, values.size());
        // Both occurrences must be present; using a list preserves duplicates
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
        // update same key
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
        // Mutate the returned collection (it is an ArrayList internally)
        if (snapshot instanceof List) {
            ((List<String>) snapshot).add("extra");
        }
        // A fresh call must not see the mutation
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
        // Use reflection to set the private field `cacheMap` to null
        Field mapField = TTLCache.class.getDeclaredField("cacheMap");
        mapField.setAccessible(true);
        mapField.set(ttlCache, null);
        assertThrows(NullPointerException.class, () -> ttlCache.values(), "Calling values() with a null internal map must throw NPE");
    }

    @Test
    void valuesShouldThrowWhenEntryNodeIsNull() throws Exception {
        // Obtain the private CacheEntry class via reflection
        Class<?> entryClass = Class.forName("com.cedarsoftware.util.TTLCache$CacheEntry");
        // Create a mock of the private CacheEntry class
        Object badEntry = mock(entryClass);
        // Force the `node` field to null via reflection
        Field nodeField = entryClass.getDeclaredField("node");
        nodeField.setAccessible(true);
        nodeField.set(badEntry, null);
        // Mock the internal map to return a collection containing the bad entry
        @SuppressWarnings("unchecked")
        ConcurrentMap<Integer, Object> mockMap = mock(ConcurrentMap.class);
        when(mockMap.values()).thenReturn(Collections.singletonList(badEntry));
        // Inject the mock map into the cache instance
        Field mapField = TTLCache.class.getDeclaredField("cacheMap");
        mapField.setAccessible(true);
        mapField.set(ttlCache, mockMap);
        // The iteration inside values() will hit the null node and throw NPE
        assertThrows(NullPointerException.class, () -> ttlCache.values(), "Iterating over an entry with a null node must throw NPE");
    }
}
