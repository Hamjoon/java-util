package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.LRUCache.StrategyType;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class LRUCacheTest {

    /* -------------------------------------------------
     *  List of public methods (including constructors)
     * ------------------------------------------------- */
    // Constructors
    //   LRUCache(int capacity)
    //   LRUCache(int capacity, StrategyType strategyType)
    //   LRUCache(int capacity, int cleanupDelayMillis)

    // Instance methods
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
    //   java.util.Collection<V> values()
    //   String toString()
    //   int hashCode()
    //   boolean equals(Object obj)
    //   @Deprecated void shutdown()

    /* -------------------------------------------------
     *  Basic functionality tests (one per method)
     * ------------------------------------------------- */

    @Test
    public void testConstructorLockingDefaultStrategy() {
        LRUCache<String, Integer> cache = new LRUCache<>(3);
        assertEquals(3, cache.getCapacity());
        assertTrue(cache.isEmpty());
    }

    @Test
    public void testConstructorWithStrategyTypeLocking() {
        LRUCache<String, Integer> cache = new LRUCache<>(2, StrategyType.LOCKING);
        assertEquals(2, cache.getCapacity());
        assertTrue(cache.isEmpty());
    }

    @Test
    public void testConstructorWithStrategyTypeThreaded() {
        LRUCache<String, Integer> cache = new LRUCache<>(2, StrategyType.THREADED);
        assertEquals(2, cache.getCapacity());
        assertTrue(cache.isEmpty());
    }

    @Test
    public void testConstructorThreadedWithDelay() {
        LRUCache<String, Integer> cache = new LRUCache<>(2, 5);
        assertEquals(2, cache.getCapacity());
        assertTrue(cache.isEmpty());
    }

    @Test
    public void testPutAndGet() {
        LRUCache<String, Integer> cache = new LRUCache<>(2);
        assertNull(cache.put("a", 1));
        assertEquals(Integer.valueOf(1), cache.get("a"));
    }

    @Test
    public void testPutAll() {
        LRUCache<String, Integer> cache = new LRUCache<>(5);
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
        LRUCache<String, Integer> cache = new LRUCache<>(2);
        cache.put("k", 100);
        Integer old = cache.remove("k");
        assertEquals(Integer.valueOf(100), old);
        assertNull(cache.get("k"));
        assertTrue(cache.isEmpty());
    }

    @Test
    public void testClear() {
        LRUCache<String, Integer> cache = new LRUCache<>(2);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test
    public void testSizeAndIsEmpty() {
        LRUCache<String, Integer> cache = new LRUCache<>(3);
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
        cache.put("one", 1);
        assertFalse(cache.isEmpty());
        assertEquals(1, cache.size());
    }

    @Test
    public void testContainsKeyAndContainsValue() {
        LRUCache<String, Integer> cache = new LRUCache<>(2);
        cache.put("key", 42);
        assertTrue(cache.containsKey("key"));
        assertTrue(cache.containsValue(42));
        assertFalse(cache.containsKey("missing"));
        assertFalse(cache.containsValue(99));
    }

    @Test
    public void testEntrySetKeySetAndValues() {
        LRUCache<String, Integer> cache = new LRUCache<>(3);
        cache.put("a", 1);
        cache.put("b", 2);
        Set<String> keys = cache.keySet();
        assertThat(keys, containsInAnyOrder("a", "b"));
        Set<Map.Entry<String, Integer>> entries = cache.entrySet();
        assertEquals(2, entries.size());
        assertThat(cache.values(), containsInAnyOrder(1, 2));
    }

    @Test
    public void testToStringAndHashCode() {
        LRUCache<String, Integer> cache = new LRUCache<>(2);
        cache.put("x", 5);
        cache.put("y", 6);
        String s = cache.toString();
        assertThat(s, containsString("x"));
        assertThat(s, containsString("y"));
        assertEquals(cache.hashCode(), cache.entrySet().hashCode());
    }

    @Test
    public void testEqualsWithSameContent() {
        LRUCache<String, Integer> cache1 = new LRUCache<>(2);
        LRUCache<String, Integer> cache2 = new LRUCache<>(2);
        cache1.put("a", 1);
        cache1.put("b", 2);
        cache2.putAll(cache1);
        assertTrue(cache1.equals(cache2));
        assertTrue(cache2.equals(cache1));
    }

    @Test
    public void testEqualsWithDifferentObject() {
        LRUCache<String, Integer> cache = new LRUCache<>(2);
        cache.put("a", 1);
        assertFalse(cache.equals("not a map"));
        assertFalse(cache.equals(null));
    }

    @Test
    public void testShutdownIsDeprecatedButCallable() {
        LRUCache<String, Integer> cache = new LRUCache<>(2);
        // No exception expected – method is empty.
        cache.shutdown();
    }

    /* -------------------------------------------------
     *  Edge‑case and exception handling tests
     * ------------------------------------------------- */

    @Test
    public void testPutNullKeyAndNullValue() {
        LRUCache<String, Integer> cache = new LRUCache<>(2);
        cache.put(null, null);
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
        assertNull(cache.get(null));
        // Overwrite null key with a non‑null value
        cache.put(null, 999);
        assertEquals(Integer.valueOf(999), cache.get(null));
    }

    @Test
    public void testGetNonExistingKeyReturnsNull() {
        LRUCache<String, Integer> cache = new LRUCache<>(2);
        assertNull(cache.get("missing"));
    }

    @Test
    public void testCapacityZeroCacheEvictsImmediately() {
        LRUCache<String, Integer> cache = new LRUCache<>(0);
        cache.put("a", 1);
        cache.put("b", 2);
        // With capacity 0, the cache should never retain entries.
        assertEquals(0, cache.size());
        assertNull(cache.get("a"));
        assertNull(cache.get("b"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorWithNullStrategyThrowsException() {
        // Passing null as StrategyType should trigger IllegalArgumentException
        new LRUCache<>(2, (StrategyType) null);
    }

    @Test
    public void testThreadedEvictionIsAsynchronous() throws InterruptedException {
        // Capacity 2, cleanup delay 10 ms (default for the constructor that takes StrategyType)
        LRUCache<String, Integer> cache = new LRUCache<>(2, StrategyType.THREADED);
        cache.put("first", 1);
        cache.put("second", 2);
        cache.put("third", 3); // triggers async cleanup

        // Immediately after put, size may be 3 because cleanup hasn't run yet
        assertTrue(cache.size() >= 2 && cache.size() <= 3);

        // Wait enough time for the cleanup thread to run
        Thread.sleep(50);

        // After cleanup, size must be <= capacity (2) and the LRU entry ("first") must have been evicted
        assertEquals(2, cache.size());
        assertNull(cache.get("first"));
        assertEquals(Integer.valueOf(2), cache.get("second"));
        assertEquals(Integer.valueOf(3), cache.get("third"));
    }

    @Test
    public void testLockingStrategyEvictionIsImmediate() {
        // Locking strategy evicts synchronously
        LRUCache<String, Integer> cache = new LRUCache<>(2, StrategyType.LOCKING);
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3); // should evict "one"

        assertEquals(2, cache.size());
        assertNull(cache.get("one"));
        assertEquals(Integer.valueOf(2), cache.get("two"));
        assertEquals(Integer.valueOf(3), cache.get("three"));
    }

    @Test
    public void testPutAllDoesNotExceedCapacityForLockingStrategy() {
        LRUCache<String, Integer> cache = new LRUCache<>(2, StrategyType.LOCKING);
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        cache.putAll(map); // should retain only the most recent two entries (implementation‑defined order)

        assertEquals(2, cache.size());
        // At least one of the inserted keys must be evicted; we assert that size constraint holds.
    }

    @Test
    public void testEqualsAgainstSelfAndDifferentMapImplementation() {
        LRUCache<String, Integer> cache = new LRUCache<>(2);
        cache.put("k1", 10);
        // Equality with self
        assertTrue(cache.equals(cache));
        // Equality with a plain HashMap containing same entries
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("k1", 10);
        assertTrue(cache.equals(hashMap));
        // Different content
        hashMap.put("k2", 20);
        assertFalse(cache.equals(hashMap));
    }
}
