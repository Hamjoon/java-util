package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.LRUCache.StrategyType;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.After;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.Collection;

import static org.junit.Assert.*;

public class LRUCacheTest {

    // ----------------------------------------------------------------------
    // 1. List of public methods (extracted from LRUCache)
    // ----------------------------------------------------------------------
    // LRUCache(int capacity)
    // LRUCache(int capacity, StrategyType strategyType)
    // LRUCache(int capacity, int cleanupDelayMillis)
    // V get(Object key)
    // V put(K key, V value)
    // void putAll(Map<? extends K, ? extends V> m)
    // V remove(Object key)
    // void clear()
    // int size()
    // boolean isEmpty()
    // boolean containsKey(Object key)
    // boolean containsValue(Object value)
    // Set<Map.Entry<K,V>> entrySet()
    // Set<K> keySet()
    // Collection<V> values()
    // String toString()
    // int hashCode()
    // boolean equals(Object obj)
    // void shutdown()

    // ----------------------------------------------------------------------
    // Helper – sleep for threaded cache cleanup (ignore InterruptedException)
    // ----------------------------------------------------------------------
    private void pause(long millis) {
        try { Thread.sleep(millis); } catch (InterruptedException ignored) {}
    }

    // ----------------------------------------------------------------------
    // 2. Basic functionality tests for each public method
    // ----------------------------------------------------------------------

    @Test
    public void testLockingConstructorCreatesEmptyCache() {
        LRUCache<String, Integer> cache = new LRUCache<>(5);
        assertEquals(0, cache.size());
        assertTrue(cache.isEmpty());
    }

    @Test
    public void testStrategyTypeLockingConstructor() {
        LRUCache<String, String> cache = new LRUCache<>(3, StrategyType.LOCKING);
        assertEquals(0, cache.size());
        assertTrue(cache.isEmpty());
    }

    @Test
    public void testStrategyTypeThreadedConstructor() {
        LRUCache<Integer, Integer> cache = new LRUCache<>(4, StrategyType.THREADED);
        assertEquals(0, cache.size());
        assertTrue(cache.isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidStrategyThrowsException() {
        // Passing null leads to IllegalArgumentException because none of the enum checks match
        new LRUCache<>(2, null);
    }

    @Test
    public void testPutAndGet() {
        LRUCache<String, String> cache = new LRUCache<>(2);
        cache.put("a", "alpha");
        cache.put("b", "beta");
        assertEquals("alpha", cache.get("a"));
        assertEquals("beta", cache.get("b"));
        assertEquals(2, cache.size());
    }

    @Test
    public void testPutOverwriteReturnsPreviousValue() {
        LRUCache<String, Integer> cache = new LRUCache<>(2);
        cache.put("x", 1);
        Integer previous = cache.put("x", 2);
        assertEquals(Integer.valueOf(1), previous);
        assertEquals(Integer.valueOf(2), cache.get("x"));
        assertEquals(1, cache.size());
    }

    @Test
    public void testNullKeyAndNullValueSupported() {
        LRUCache<String, String> cache = new LRUCache<>(2);
        cache.put(null, null);
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
        assertNull(cache.get(null));
        assertEquals(1, cache.size());
    }

    @Test
    public void testRemove() {
        LRUCache<String, String> cache = new LRUCache<>(2);
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        String removed = cache.remove("k1");
        assertEquals("v1", removed);
        assertFalse(cache.containsKey("k1"));
        assertEquals(1, cache.size());
    }

    @Test
    public void testClear() {
        LRUCache<Integer, Integer> cache = new LRUCache<>(3);
        cache.put(1, 10);
        cache.put(2, 20);
        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test
    public void testPutAll() {
        LRUCache<String, Integer> cache = new LRUCache<>(5);
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        map.put("two", 2);
        cache.putAll(map);
        assertEquals(2, cache.size());
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(2), cache.get("two"));
    }

    @Test
    public void testContainsKeyAndContainsValue() {
        LRUCache<String, String> cache = new LRUCache<>(2);
        cache.put("k", "v");
        assertTrue(cache.containsKey("k"));
        assertTrue(cache.containsValue("v"));
        assertFalse(cache.containsKey("missing"));
        assertFalse(cache.containsValue("missing"));
    }

    @Test
    public void testKeySetValuesEntrySet() {
        LRUCache<String, Integer> cache = new LRUCache<>(3);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        Set<String> keys = cache.keySet();
        Collection<Integer> values = cache.values();
        Set<Map.Entry<String, Integer>> entries = cache.entrySet();

        assertEquals(3, keys.size());
        assertTrue(keys.containsAll(java.util.Arrays.asList("a", "b", "c")));

        assertEquals(3, values.size());
        assertTrue(values.containsAll(java.util.Arrays.asList(1, 2, 3)));

        assertEquals(3, entries.size());
        for (Map.Entry<String, Integer> e : entries) {
            assertEquals(e.getValue(), cache.get(e.getKey()));
        }
    }

    @Test
    public void testEqualsAndHashCode() {
        LRUCache<String, String> cache1 = new LRUCache<>(2);
        LRUCache<String, String> cache2 = new LRUCache<>(2);
        cache1.put("x", "y");
        cache2.put("x", "y");

        assertTrue(cache1.equals(cache2));
        assertEquals(cache1.hashCode(), cache2.hashCode());

        // Equality with a plain Map should also be true
        Map<String, String> plainMap = new HashMap<>();
        plainMap.put("x", "y");
        assertTrue(cache1.equals(plainMap));

        // Different type -> false
        assertFalse(cache1.equals("not a map"));
        assertFalse(cache1.equals(null));
    }

    @Test
    public void testToStringContainsEntries() {
        LRUCache<String, Integer> cache = new LRUCache<>(2);
        cache.put("one", 1);
        cache.put("two", 2);
        String txt = cache.toString();
        assertTrue(txt.contains("one"));
        assertTrue(txt.contains("two"));
        assertTrue(txt.contains("1"));
        assertTrue(txt.contains("2"));
    }

    @Test
    public void testShutdownOnThreadedCacheDoesNotThrow() {
        LRUCache<Integer, Integer> cache = new LRUCache<>(2, StrategyType.THREADED);
        // No explicit assertion – test passes if no exception is thrown
        cache.shutdown();
    }

    // ----------------------------------------------------------------------
    // 3. Edge‑case & eviction tests
    // ----------------------------------------------------------------------

    @Test
    public void testLockingCacheEvictsLeastRecentlyUsed() {
        LRUCache<Integer, String> cache = new LRUCache<>(2); // locking strategy by default
        cache.put(1, "one");   // LRU order: 1
        cache.put(2, "two");   // LRU order: 1,2
        cache.get(1);          // access 1 -> order: 2,1
        cache.put(3, "three"); // should evict 2 (least recently used)

        assertFalse(cache.containsKey(2));
        assertTrue(cache.containsKey(1));
        assertTrue(cache.containsKey(3));
        assertEquals(2, cache.size());
    }

    @Test
    public void testThreadedCacheEvictsAfterDelay() {
        // Use a very short cleanup delay to keep the test fast
        LRUCache<Integer, String> cache = new LRUCache<>(2, 5); // threaded with 5 ms delay
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three"); // now 3 entries, eviction scheduled

        // Give the background thread time to run
        pause(30);

        assertEquals(2, cache.size());
        // The exact entry evicted depends on access pattern; with no accesses,
        // the first inserted (1) is expected to be removed.
        assertFalse(cache.containsKey(1));
        assertTrue(cache.containsKey(2));
        assertTrue(cache.containsKey(3));
    }

    @Test
    public void testZeroCapacityCacheNeverStoresElements() {
        LRUCache<String, String> cache = new LRUCache<>(0);
        cache.put("a", "A");
        cache.put("b", "B");
        // Size should stay 0 because capacity is zero; underlying strategy may
        // still temporarily hold an element but must evict immediately.
        assertEquals(0, cache.size());
        assertFalse(cache.containsKey("a"));
        assertFalse(cache.containsKey("b"));
    }

    @Test
    public void testPutAllRespectsCapacityEviction() {
        LRUCache<Integer, String> cache = new LRUCache<>(2);
        Map<Integer, String> bulk = new HashMap<>();
        bulk.put(1, "one");
        bulk.put(2, "two");
        bulk.put(3, "three");
        cache.putAll(bulk);
        // After bulk put, only the two most‑recently used entries should remain.
        // The exact surviving keys depend on how putAll is implemented; we assert
        // that size never exceeds capacity.
        assertEquals(2, cache.size());
        // Ensure that at least one of the original keys was evicted.
        int evictedCount = 0;
        if (!cache.containsKey(1)) evictedCount++;
        if (!cache.containsKey(2)) evictedCount++;
        if (!cache.containsKey(3)) evictedCount++;
        assertTrue(evictedCount >= 1);
    }

    // ----------------------------------------------------------------------
    // Cleanup after threaded tests (optional)
    // ----------------------------------------------------------------------
    @After
    public void tearDown() {
        // Ensure any threaded cache created during a test is shut down.
        // This is defensive; individual tests already call shutdown where needed.
        // No reference is kept here, so nothing to do.
    }
}
