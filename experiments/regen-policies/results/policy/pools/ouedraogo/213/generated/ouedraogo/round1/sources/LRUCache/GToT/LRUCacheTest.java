package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache.StrategyType;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class LRUCacheTest {

    /* ----------------------------------------------------------------------
     *  1.  Extraction of public methods (for documentation purposes only)
     * ---------------------------------------------------------------------- */
    // Constructors
    //   LRUCache(int capacity)
    //   LRUCache(int capacity, StrategyType strategyType)
    //   LRUCache(int capacity, int cleanupDelayMillis)
    //
    // Public API
    //   int getCapacity()
    //   V get(Object key)
    //   V put(K key, V value)
    //   void putAll(Map<? extends K, ? extends V> m)
    //   V remove(Object key)
    //   void clear()
    //   int size()
    //   boolean isEmpty()
    //   boolean containsKey(Object key)
    //   boolean containsValue(Object value)
    //   Set<Map.Entry<K,V>> entrySet()
    //   Set<K> keySet()
    //   Collection<V> values()
    //   String toString()
    //   int hashCode()
    //   boolean equals(Object obj)
    //   void shutdown()   // @Deprecated

    /* ----------------------------------------------------------------------
     *  2.  Basic functionality tests (one per public method)
     * ---------------------------------------------------------------------- */

    @Test
    public void testConstructorLockingDefaultCapacity() {
        LRUCache<String, Integer> cache = new LRUCache<>(3);
        assertNotNull(cache);
        assertEquals(3, cache.getCapacity());
    }

    @Test
    public void testConstructorWithStrategyTypeLocking() {
        LRUCache<String, Integer> cache = new LRUCache<>(2, StrategyType.LOCKING);
        assertNotNull(cache);
        assertEquals(2, cache.getCapacity());
    }

    @Test
    public void testConstructorWithStrategyTypeThreaded() {
        LRUCache<String, Integer> cache = new LRUCache<>(2, StrategyType.THREADED);
        assertNotNull(cache);
        assertEquals(2, cache.getCapacity());
    }

    @Test
    public void testConstructorThreadedWithDelay() {
        LRUCache<String, Integer> cache = new LRUCache<>(2, 5); // 5 ms cleanup delay
        assertNotNull(cache);
        assertEquals(2, cache.getCapacity());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorUnsupportedStrategy() {
        // Passing null forces the else‑branch and throws IllegalArgumentException
        new LRUCache<>(1, (StrategyType) null);
    }

    @Test
    public void testPutAndGetBasic() {
        LRUCache<String, String> cache = new LRUCache<>(5);
        cache.put("a", "alpha");
        cache.put("b", "beta");
        assertEquals("alpha", cache.get("a"));
        assertEquals("beta", cache.get("b"));
    }

    @Test
    public void testPutNullKeyAndValue() {
        LRUCache<String, String> cache = new LRUCache<>(3);
        cache.put(null, "nullKey");
        cache.put("nullValue", null);
        assertEquals("nullKey", cache.get(null));
        assertNull(cache.get("nullValue"));
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
    }

    @Test
    public void testOverwriteExistingKey() {
        LRUCache<Integer, String> cache = new LRUCache<>(2);
        cache.put(1, "first");
        cache.put(1, "second"); // overwrite
        assertEquals(1, cache.size());
        assertEquals("second", cache.get(1));
    }

    @Test
    public void testPutAll() {
        LRUCache<String, Integer> cache = new LRUCache<>(10);
        Map<String, Integer> source = new HashMap<>();
        source.put("x", 10);
        source.put("y", 20);
        cache.putAll(source);
        assertEquals(Integer.valueOf(10), cache.get("x"));
        assertEquals(Integer.valueOf(20), cache.get("y"));
        assertEquals(2, cache.size());
    }

    @Test
    public void testRemove() {
        LRUCache<String, String> cache = new LRUCache<>(3);
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        assertEquals("v1", cache.remove("k1"));
        assertNull(cache.get("k1"));
        assertEquals(1, cache.size());
    }

    @Test
    public void testClear() {
        LRUCache<Integer, String> cache = new LRUCache<>(4);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test
    public void testIsEmptyAndSize() {
        LRUCache<String, String> cache = new LRUCache<>(2);
        assertTrue(cache.isEmpty());
        cache.put("a", "A");
        assertFalse(cache.isEmpty());
        assertEquals(1, cache.size());
    }

    @Test
    public void testContainsKeyAndValue() {
        LRUCache<String, String> cache = new LRUCache<>(2);
        cache.put("k", "v");
        assertTrue(cache.containsKey("k"));
        assertTrue(cache.containsValue("v"));
        assertFalse(cache.containsKey("missing"));
        assertFalse(cache.containsValue("missing"));
    }

    @Test
    public void testEntrySetKeySetValuesReflectCache() {
        LRUCache<String, Integer> cache = new LRUCache<>(5);
        cache.put("a", 1);
        cache.put("b", 2);
        Set<Map.Entry<String, Integer>> entries = cache.entrySet();
        Set<String> keys = cache.keySet();
        Collection<Integer> values = cache.values();

        assertEquals(2, entries.size());
        assertTrue(keys.containsAll(Arrays.asList("a", "b")));
        assertTrue(values.containsAll(Arrays.asList(1, 2)));
    }

    @Test
    public void testEqualsAndHashCode() {
        LRUCache<String, Integer> cache1 = new LRUCache<>(3);
        LRUCache<String, Integer> cache2 = new LRUCache<>(3);
        cache1.put("x", 1);
        cache1.put("y", 2);
        cache2.put("x", 1);
        cache2.put("y", 2);
        assertEquals(cache1, cache2);
        assertEquals(cache1.hashCode(), cache2.hashCode());

        // compare to a plain HashMap with same entries
        Map<String, Integer> map = new HashMap<>();
        map.put("x", 1);
        map.put("y", 2);
        assertEquals(cache1, map);
        assertTrue(cache1.equals(map));
    }

    @Test
    public void testToStringContainsEntries() {
        LRUCache<String, String> cache = new LRUCache<>(2);
        cache.put("one", "1");
        cache.put("two", "2");
        String s = cache.toString();
        assertTrue(s.contains("one=1"));
        assertTrue(s.contains("two=2"));
    }

    @Test
    public void testShutdownDoesNotThrow() {
        LRUCache<String, String> cache = new LRUCache<>(2);
        // The method is deprecated but must be callable without exception
        cache.shutdown();
    }

    /* ----------------------------------------------------------------------
     *  3.  Edge‑case & exception tests (capacity & eviction)
     * ---------------------------------------------------------------------- */

    @Test
    public void testLockingStrategyEviction() {
        // capacity 2, insert 3 entries, the first inserted should be evicted
        LRUCache<Integer, String> cache = new LRUCache<>(2, StrategyType.LOCKING);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three"); // triggers eviction of key 1

        assertNull("Key 1 should have been evicted", cache.get(1));
        assertEquals("two", cache.get(2));
        assertEquals("three", cache.get(3));
        assertEquals(2, cache.size());
    }

    @Test
    public void testThreadedStrategyEvictionWithDelay() throws InterruptedException {
        // capacity 2, delay 10 ms, insert 3 entries, wait for cleanup thread
        LRUCache<Integer, String> cache = new LRUCache<>(2, StrategyType.THREADED);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three"); // may temporarily exceed capacity

        // Wait a little longer than the default cleanup delay (10 ms) to allow eviction
        Thread.sleep(50);

        // After cleanup, the least‑recently used (key 1) should be gone
        assertNull("Key 1 should have been evicted after cleanup", cache.get(1));
        assertEquals("two", cache.get(2));
        assertEquals("three", cache.get(3));
        assertEquals(2, cache.size());
    }

    @Test
    public void testThreadedStrategyEvictionWithCustomDelay() throws InterruptedException {
        // capacity 2, custom cleanup delay 5 ms
        LRUCache<Integer, String> cache = new LRUCache<>(2, 5);
        cache.put(10, "ten");
        cache.put(20, "twenty");
        cache.put(30, "thirty"); // exceeds capacity

        Thread.sleep(30); // give enough time for the cleanup task

        assertNull(cache.get(10)); // should be evicted
        assertEquals("twenty", cache.get(20));
        assertEquals("thirty", cache.get(30));
        assertEquals(2, cache.size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNegativeCapacityThrows() {
        // Underlying strategies are expected to reject negative capacities.
        new LRUCache<>(-1, StrategyType.LOCKING);
    }

    @Test
    public void testZeroCapacityAllowsNoEntries() {
        // Zero capacity means any put should immediately evict the entry.
        LRUCache<String, String> cache = new LRUCache<>(0, StrategyType.LOCKING);
        cache.put("a", "A");
        assertTrue(cache.isEmpty());
        assertNull(cache.get("a"));
        assertEquals(0, cache.size());
    }

    /* ----------------------------------------------------------------------
     *  4.  Concurrency sanity test for Threaded strategy (non‑deterministic but safe)
     * ---------------------------------------------------------------------- */
    @Test
    public void testThreadedConcurrentPuts() throws InterruptedException {
        final LRUCache<Integer, Integer> cache = new LRUCache<>(5, StrategyType.THREADED);
        Thread t1 = new Thread(() -> {
            for (int i = 0; i < 10; i++) {
                cache.put(i, i);
            }
        });
        Thread t2 = new Thread(() -> {
            for (int i = 10; i < 20; i++) {
                cache.put(i, i);
            }
        });
        t1.start();
        t2.start();
        t1.join();
        t2.join();

        // Give the cleanup thread a moment to trim down to capacity
        Thread.sleep(100);
        assertEquals(5, cache.size());
        // The 5 most‑recently accessed keys should be present (cannot guarantee which,
        // but size must respect capacity)
    }
}
