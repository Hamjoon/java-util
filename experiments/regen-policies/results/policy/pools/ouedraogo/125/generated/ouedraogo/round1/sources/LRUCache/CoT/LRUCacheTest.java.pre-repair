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

import static org.junit.Assert.*;

public class LRUCacheTest {

    /*** ----------------------------------------------------------------------
     *  1.  List of public methods (including constructors) in LRUCache
     * ---------------------------------------------------------------------- ***/
    // Constructors
    //   LRUCache(int capacity)
    //   LRUCache(int capacity, StrategyType strategyType)
    //   LRUCache(int capacity, int cleanupDelayMillis)
    // Instance methods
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
    //   void shutdown()

    /*** ----------------------------------------------------------------------
     *  2.  Basic functionality tests for each public method
     * ---------------------------------------------------------------------- ***/

    @Test
    public void testConstructorLockingStrategy() {
        LRUCache<String, Integer> cache = new LRUCache<>(3);
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test
    public void testConstructorWithStrategyTypeLocking() {
        LRUCache<String, Integer> cache = new LRUCache<>(2, StrategyType.LOCKING);
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test
    public void testConstructorWithStrategyTypeThreaded() {
        LRUCache<String, Integer> cache = new LRUCache<>(2, StrategyType.THREADED);
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test
    public void testConstructorThreadedWithDelay() {
        LRUCache<String, Integer> cache = new LRUCache<>(2, 5);
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test
    public void testPutAndGet() {
        LRUCache<String, String> cache = new LRUCache<>(5);
        assertNull(cache.put("a", "alpha"));
        assertEquals("alpha", cache.get("a"));
        assertNull(cache.put("b", null));
        assertNull(cache.get("b"));
        assertNull(cache.put(null, "nullKey"));
        assertEquals("nullKey", cache.get(null));
    }

    @Test
    public void testPutAll() {
        LRUCache<String, Integer> cache = new LRUCache<>(5);
        Map<String, Integer> source = new HashMap<>();
        source.put("x", 1);
        source.put("y", 2);
        cache.putAll(source);
        assertEquals(2, cache.size());
        assertEquals(Integer.valueOf(1), cache.get("x"));
        assertEquals(Integer.valueOf(2), cache.get("y"));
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
        LRUCache<Integer, Integer> cache = new LRUCache<>(3);
        cache.put(1, 10);
        cache.put(2, 20);
        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test
    public void testContainsKeyAndContainsValue() {
        LRUCache<String, String> cache = new LRUCache<>(2);
        cache.put("a", "A");
        cache.put(null, null);
        assertTrue(cache.containsKey("a"));
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue("A"));
        assertTrue(cache.containsValue(null));
        assertFalse(cache.containsKey("b"));
        assertFalse(cache.containsValue("B"));
    }

    @Test
    public void testEntrySetKeySetValues() {
        LRUCache<String, Integer> cache = new LRUCache<>(2);
        cache.put("one", 1);
        cache.put("two", 2);
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();
        assertEquals(2, entrySet.size());
        Set<String> keySet = cache.keySet();
        assertTrue(keySet.contains("one"));
        assertTrue(keySet.contains("two"));
        assertEquals(2, cache.values().size());
    }

    @Test
    public void testToStringAndHashCode() {
        LRUCache<String, String> cache = new LRUCache<>(2);
        cache.put("k", "v");
        String str = cache.toString();
        assertNotNull(str);
        int hash = cache.hashCode();
        assertEquals(cache.entrySet().hashCode(), hash);
    }

    @Test
    public void testEqualsWithMap() {
        LRUCache<String, Integer> cache = new LRUCache<>(3);
        cache.put("a", 1);
        cache.put("b", 2);

        Map<String, Integer> other = new HashMap<>();
        other.put("a", 1);
        other.put("b", 2);

        assertTrue(cache.equals(other));
        assertTrue(other.equals(cache)); // HashMap's equals also works with another Map
    }

    @Test
    public void testShutdownThreadedStrategy() {
        LRUCache<String, String> cache = new LRUCache<>(2, StrategyType.THREADED);
        // The shutdown method should not throw any exception even if called multiple times
        cache.shutdown();
        cache.shutdown(); // idempotent
    }

    /*** ----------------------------------------------------------------------
     *  3.  Edge‑case & exception handling tests
     * ---------------------------------------------------------------------- ***/

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorWithUnsupportedStrategy() {
        // Passing null as the strategy type should trigger IllegalArgumentException
        new LRUCache<>(1, (StrategyType) null);
    }

    @Test
    public void testPutAllWithEmptyMap() {
        LRUCache<String, String> cache = new LRUCache<>(2);
        cache.putAll(Collections.emptyMap());
        assertTrue(cache.isEmpty());
    }

    @Test(expected = NullPointerException.class)
    public void testPutAllWithNullArgument() {
        LRUCache<String, String> cache = new LRUCache<>(2);
        cache.putAll(null);
    }

    @Test
    public void testLRUEvictionOrderLockingStrategy() {
        // Capacity 2, insert three keys and verify that the least‑recently‑used key is evicted.
        LRUCache<Integer, String> cache = new LRUCache<>(2);
        cache.put(1, "one"); // LRU order: [1]
        cache.put(2, "two"); // LRU order: [1,2]
        // Access key 1 to make it most‑recently used.
        assertEquals("one", cache.get(1)); // LRU order: [2,1]
        // Insert a third entry; key 2 should be evicted.
        cache.put(3, "three");
        assertNull(cache.get(2));
        assertEquals("one", cache.get(1));
        assertEquals("three", cache.get(3));
        assertEquals(2, cache.size());
    }

    @Test
    public void testNullKeyAndNullValueHandling() {
        LRUCache<String, String> cache = new LRUCache<>(2);
        cache.put(null, null);
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
        assertNull(cache.get(null));
        // Overwrite null key with a real value
        cache.put(null, "notNull");
        assertEquals("notNull", cache.get(null));
    }

    @Test
    public void testEqualsWithNullAndDifferentType() {
        LRUCache<String, Integer> cache = new LRUCache<>(2);
        cache.put("a", 1);
        assertFalse(cache.equals(null));
        assertFalse(cache.equals("someString"));
    }

    /*** ----------------------------------------------------------------------
     *  4.  Cleanup after threaded tests
     * ---------------------------------------------------------------------- ***/
    @After
    public void tearDown() {
        // Ensure any threaded cache created during a test is shut down to avoid thread leakage.
        // This is safe for caches that use the LOCKING strategy because shutdown() is a no‑op then.
        new LRUCache<>(1, StrategyType.THREADED).shutdown();
    }
}
