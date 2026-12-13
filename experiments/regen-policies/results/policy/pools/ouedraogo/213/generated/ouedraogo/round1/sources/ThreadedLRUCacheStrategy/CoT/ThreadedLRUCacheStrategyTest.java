package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import com.cedarsoftware.util.ConcurrentSet;
import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;

import java.util.AbstractMap;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategyTest {

    /* -------------------------------------------------
     *  Public method signatures extracted from ThreadedLRUCacheStrategy
     * ------------------------------------------------- */
    // Constructor
    // public ThreadedLRUCacheStrategy(int capacity, int cleanupDelayMillis)

    // public int getCapacity()
    // public V get(Object key)
    // public V put(K key, V value)
    // public void putAll(Map<? extends K, ? extends V> m)
    // public boolean isEmpty()
    // public V remove(Object key)
    // public void clear()
    // public int size()
    // public boolean containsKey(Object key)
    // public boolean containsValue(Object value)
    // public Set<Map.Entry<K, V>> entrySet()
    // public Set<K> keySet()
    // public java.util.Collection<V> values()
    // public boolean equals(Object o)
    // public int hashCode()
    // public String toString()

    /* -------------------------------------------------
     *  Basic functionality tests
     * ------------------------------------------------- */

    @Test
    public void testConstructorValid() {
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(5, 20);
        assertEquals(5, cache.getCapacity());
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorInvalidCapacity() {
        new ThreadedLRUCacheStrategy<>(0, 20);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorInvalidDelay() {
        new ThreadedLRUCacheStrategy<>(5, 5);
    }

    @Test
    public void testPutAndGet() {
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(3, 20);
        assertNull(cache.put("a", 1));
        assertEquals(Integer.valueOf(1), cache.get("a"));
        assertNull(cache.put("a", 2)); // replaces existing, returns previous value
        assertEquals(Integer.valueOf(2), cache.get("a"));
    }

    @Test
    public void testPutNullKeyAndValue() {
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(2, 20);
        cache.put(null, "nullKey");
        cache.put("nullValue", null);
        assertEquals("nullKey", cache.get(null));
        assertNull(cache.get("nullValue"));
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
    }

    @Test
    public void testPutAll() {
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(5, 20);
        Map<String, Integer> source = new HashMap<>();
        source.put("x", 10);
        source.put("y", 20);
        cache.putAll(source);
        assertEquals(2, cache.size());
        assertEquals(Integer.valueOf(10), cache.get("x"));
        assertEquals(Integer.valueOf(20), cache.get("y"));
    }

    @Test(expected = NullPointerException.class)
    public void testPutAllNullMap() {
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(3, 20);
        cache.putAll(null);
    }

    @Test
    public void testContainsKeyAndValue() {
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(3, 20);
        cache.put("k1", "v1");
        cache.put("k2", null);
        cache.put(null, "v3");
        assertTrue(cache.containsKey("k1"));
        assertTrue(cache.containsKey(null));
        assertFalse(cache.containsKey("missing"));
        assertTrue(cache.containsValue("v1"));
        assertTrue(cache.containsValue(null));
        assertFalse(cache.containsValue("nope"));
    }

    @Test
    public void testEntrySetImmutability() {
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(2, 20);
        cache.put("a", 1);
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();
        assertEquals(1, entrySet.size());
        try {
            entrySet.add(new AbstractMap.SimpleEntry<>("b", 2));
            fail("entrySet should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testKeySetImmutability() {
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(2, 20);
        cache.put("a", 1);
        Set<String> keySet = cache.keySet();
        assertEquals(1, keySet.size());
        try {
            keySet.add("b");
            fail("keySet should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testValuesImmutability() {
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(2, 20);
        cache.put("a", 1);
        java.util.Collection<Integer> values = cache.values();
        assertEquals(1, values.size());
        try {
            values.add(2);
            fail("values collection should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testEqualsAndHashCode() {
        ThreadedLRUCacheStrategy<String, Integer> cache1 = new ThreadedLRUCacheStrategy<>(3, 20);
        ThreadedLRUCacheStrategy<String, Integer> cache2 = new ThreadedLRUCacheStrategy<>(3, 20);
        cache1.put("a", 1);
        cache1.put("b", 2);
        cache2.put("a", 1);
        cache2.put("b", 2);
        assertEquals(cache1, cache2);
        assertEquals(cache1.hashCode(), cache2.hashCode());

        // Different content
        cache2.put("c", 3);
        assertNotEquals(cache1, cache2);
    }

    @Test
    public void testToString() {
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(2, 20);
        cache.put("one", 1);
        cache.put("two", 2);
        String s = cache.toString();
        assertNotNull(s);
        assertThat(s, org.hamcrest.Matchers.containsString("one"));
        assertThat(s, org.hamcrest.Matchers.containsString("two"));
    }

    /* -------------------------------------------------
     *  Edge‑case / eviction tests
     * ------------------------------------------------- */

    /**
     * Verify that when the cache exceeds its capacity, the least‑recently‑used entry is evicted
     * after the cleanup delay has passed.
     */
    @Test
    public void testCapacityEviction() throws Exception {
        // Small capacity and short delay to keep the test fast
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(2, 30);
        cache.put("first", "1");   // will become LRU
        Thread.sleep(10);          // ensure different timestamps
        cache.put("second", "2");
        Thread.sleep(10);
        cache.put("third", "3");   // triggers immediate cleanup schedule

        // Wait enough time for the scheduled cleanup to run (twice the delay to be safe)
        Thread.sleep(150);

        // After cleanup, size must be equal to capacity (2)
        assertEquals(2, cache.size());

        // "first" should have been evicted because it is the oldest and never accessed
        assertNull(cache.get("first"));
        assertEquals("2", cache.get("second"));
        assertEquals("3", cache.get("third"));
    }

    /**
     * Accessing an entry updates its timestamp, so it should survive eviction even if
     * the cache temporarily exceeds its capacity.
     */
    @Test
    public void testGetUpdatesTimestampPreventsEviction() throws Exception {
        ThreadedLRUCacheStrategy<Integer, String> cache = new ThreadedLRUCacheStrategy<>(2, 30);
        cache.put(1, "A");  // LRU candidate
        Thread.sleep(10);
        cache.put(2, "B");
        Thread.sleep(10);
        // Access key 1 to refresh its timestamp
        assertEquals("A", cache.get(1));
        Thread.sleep(10);
        cache.put(3, "C"); // size now 3, cleanup scheduled

        Thread.sleep(150); // allow cleanup to happen

        // Size should be back to capacity
        assertEquals(2, cache.size());

        // Because key 1 was accessed recently, it should still be present
        assertEquals("A", cache.get(1));
        // One of the other keys (2 or 3) has been evicted; we know 2 is older than 3
        assertNull(cache.get(2));
        assertEquals("C", cache.get(3));
    }

    @Test
    public void testClearAndIsEmpty() {
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(3, 20);
        cache.put("x", "X");
        cache.put("y", "Y");
        assertFalse(cache.isEmpty());
        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test
    public void testRemove() {
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(2, 20);
        cache.put("k", 100);
        Integer removed = cache.remove("k");
        assertEquals(Integer.valueOf(100), removed);
        assertNull(cache.get("k"));
        assertEquals(0, cache.size());
    }
}
