package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.Collection;

import static org.junit.Assert.*;

public class LRUCacheTest {

    /* ----------------------------------------------------------------------
     * Basic Map contract tests – these work for any strategy.
     * ---------------------------------------------------------------------- */

    @Test
    public void testPutGetAndOverwrite_LockingStrategy() {
        LRUCache<String, String> cache = new LRUCache<>(5); // default = LOCKING
        assertNull(cache.put("a", "alpha"));
        assertEquals("alpha", cache.get("a"));

        // overwrite same key – put should return previous value
        assertEquals("alpha", cache.put("a", "alpha2"));
        assertEquals("alpha2", cache.get("a"));
    }

    @Test
    public void testNullKeyAndValue_ThreadedStrategy() {
        LRUCache<String, String> cache = new LRUCache<>(3, LRUCache.StrategyType.THREADED);
        cache.put(null, "nullKey");
        cache.put("nullValue", null);

        assertEquals("nullKey", cache.get(null));
        assertNull(cache.get("nullValue"));
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
    }

    @Test
    public void testRemoveAndSize() {
        LRUCache<Integer, String> cache = new LRUCache<>(2);
        cache.put(1, "one");
        cache.put(2, "two");
        assertEquals(2, cache.size());

        assertEquals("one", cache.remove(1));
        assertFalse(cache.containsKey(1));
        assertEquals(1, cache.size());

        assertNull(cache.remove(99)); // removing non‑existent key returns null
    }

    @Test
    public void testClearAndIsEmpty() {
        LRUCache<String, Integer> cache = new LRUCache<>(4);
        cache.put("x", 10);
        cache.put("y", 20);
        assertFalse(cache.isEmpty());
        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test
    public void testPutAllAndContains() {
        LRUCache<String, String> cache = new LRUCache<>(10);
        Map<String, String> source = new HashMap<>();
        source.put("k1", "v1");
        source.put("k2", "v2");
        source.put("k3", "v3");

        cache.putAll(source);
        assertEquals(3, cache.size());
        assertTrue(cache.containsKey("k2"));
        assertTrue(cache.containsValue("v3"));
    }

    @Test
    public void testKeySetValuesEntrySet() {
        LRUCache<String, Integer> cache = new LRUCache<>(5);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        Set<String> keys = cache.keySet();
        assertEquals(3, keys.size());
        assertTrue(keys.containsAll(java.util.Arrays.asList("a", "b", "c")));

        Collection<Integer> values = cache.values();
        assertEquals(3, values.size());
        assertTrue(values.containsAll(java.util.Arrays.asList(1, 2, 3)));

        Set<Map.Entry<String, Integer>> entries = cache.entrySet();
        assertEquals(3, entries.size());
        for (Map.Entry<String, Integer> e : entries) {
            assertEquals(e.getValue(), cache.get(e.getKey()));
        }
    }

    @Test
    public void testEqualsHashCodeAndToString() {
        LRUCache<String, String> cache1 = new LRUCache<>(4);
        LRUCache<String, String> cache2 = new LRUCache<>(4);
        Map<String, String> map = new HashMap<>();

        map.put("one", "1");
        map.put("two", "2");

        cache1.putAll(map);
        cache2.putAll(map);

        // equals with another LRUCache
        assertTrue(cache1.equals(cache2));
        assertTrue(cache2.equals(cache1));

        // equals with a plain HashMap
        assertTrue(cache1.equals(map));
        assertTrue(cache2.equals(map));

        // hashCode should match the underlying map's hashCode
        assertEquals(map.hashCode(), cache1.hashCode());

        // toString should contain the entries (order is not guaranteed)
        String s = cache1.toString();
        assertTrue(s.contains("one=1"));
        assertTrue(s.contains("two=2"));
    }

    /* ----------------------------------------------------------------------
     * LRU eviction behavior – LOCKING strategy (deterministic, no background thread).
     * ---------------------------------------------------------------------- */

    @Test
    public void testLRUEvictionLockingStrategy() {
        // capacity = 3
        LRUCache<Integer, String> cache = new LRUCache<>(3);
        cache.put(1, "one");   // LRU order: 1
        cache.put(2, "two");   // LRU order: 1,2
        cache.put(3, "three"); // LRU order: 1,2,3

        // Access key 1 to make it most-recently used
        assertEquals("one", cache.get(1));
        // LRU order now: 2,3,1

        // Insert fourth entry – should evict key 2 (the least recently used)
        cache.put(4, "four");

        assertEquals(3, cache.size());
        assertNull(cache.get(2));   // evicted
        assertEquals("three", cache.get(3));
        assertEquals("one", cache.get(1));
        assertEquals("four", cache.get(4));
    }

    /* ----------------------------------------------------------------------
     * LRU eviction behavior – THREADED strategy (asynchronous cleanup).
     * ---------------------------------------------------------------------- */

    @Test
    public void testLRUEvictionThreadedStrategy() throws InterruptedException {
        // capacity = 2, cleanup delay = 5 ms (very short)
        LRUCache<Integer, String> cache = new LRUCache<>(2, LRUCache.StrategyType.THREADED);
        cache.put(10, "ten");   // order: 10
        cache.put(20, "twenty"); // order: 10,20

        // Access 10 to make it recent
        assertEquals("ten", cache.get(10)); // order: 20,10

        // Insert third entry – it may temporarily exceed capacity
        cache.put(30, "thirty");

        // Give the background thread time to run (cleanupDelay + a cushion)
        Thread.sleep(50);

        // After cleanup, size must be <= capacity and the LRU (20) should be gone
        assertEquals(2, cache.size());
        assertNull(cache.get(20));
        assertEquals("ten", cache.get(10));
        assertEquals("thirty", cache.get(30));
    }

    @Test
    public void testShutdownThreadedStrategyDoesNotThrow() {
        LRUCache<String, String> cache = new LRUCache<>(2, LRUCache.StrategyType.THREADED);
        cache.put("a", "A");
        cache.put("b", "B");
        // The shutdown method should gracefully invoke ThreadedLRUCacheStrategy.shutdown()
        cache.shutdown(); // no exception expected
        // Cache should still be usable after shutdown (implementation dependent, but we verify no crash)
        assertEquals("A", cache.get("a"));
    }

    /* ----------------------------------------------------------------------
     * Defensive checks – illegal strategy type handling.
     * ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testUnsupportedStrategyThrows() {
        // Simulate a null enum value (which is not a legal enum constant)
        new LRUCache<>(5, null);
    }
}
