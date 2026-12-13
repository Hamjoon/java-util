package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import com.cedarsoftware.util.ConcurrentSet;
import com.cedarsoftware.util.MapUtilities;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.Test;

import java.util.AbstractMap;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategyTest {

    // ----------------------------------------------------------------------
    // 1.  Public API extraction (for reference)
    // ----------------------------------------------------------------------
    // public ThreadedLRUCacheStrategy(int capacity, int cleanupDelayMillis)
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
    // public Collection<V> values()
    // public boolean equals(Object o)
    // public int hashCode()
    // public String toString()
    // public static void shutdown()
    // ----------------------------------------------------------------------


    private ThreadedLRUCacheStrategy<String, Integer> cache;

    @Before
    public void setUp() {
        // use a very short cleanup delay so tests run quickly
        cache = new ThreadedLRUCacheStrategy<>(2, 20);
    }

    @AfterClass
    public static void tearDownClass() {
        // shut down the shared scheduler after all tests
        ThreadedLRUCacheStrategy.shutdown();
    }

    // ----------------------------------------------------------------------
    // 2.  Basic functionality tests
    // ----------------------------------------------------------------------
    @Test
    public void testPutAndGet() {
        assertNull(cache.put("a", 1));
        assertEquals(Integer.valueOf(1), cache.get("a"));
        // replace existing key
        assertEquals(Integer.valueOf(1), cache.put("a", 2));
        assertEquals(Integer.valueOf(2), cache.get("a"));
    }

    @Test
    public void testSizeAndIsEmpty() {
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());

        cache.put("x", 10);
        assertFalse(cache.isEmpty());
        assertEquals(1, cache.size());

        cache.put("y", 20);
        assertEquals(2, cache.size());

        cache.remove("x");
        assertEquals(1, cache.size());

        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test
    public void testRemove() {
        cache.put("k1", 100);
        cache.put("k2", 200);
        assertEquals(Integer.valueOf(100), cache.remove("k1"));
        assertNull(cache.get("k1"));
        assertEquals(1, cache.size());
        // removing non‑existing key returns null
        assertNull(cache.remove("doesNotExist"));
    }

    @Test
    public void testContainsKeyAndContainsValue() {
        cache.put("alpha", 1);
        cache.put("beta", 2);
        assertTrue(cache.containsKey("alpha"));
        assertTrue(cache.containsValue(2));
        assertFalse(cache.containsKey("gamma"));
        assertFalse(cache.containsValue(99));
    }

    @Test
    public void testPutAll() {
        Map<String, Integer> source = new HashMap<>();
        source.put("one", 1);
        source.put("two", 2);
        cache.putAll(source);
        assertEquals(2, cache.size());
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(2), cache.get("two"));
    }

    @Test
    public void testEntrySetAndImmutability() {
        cache.put("e1", 10);
        cache.put("e2", 20);
        Set<Map.Entry<String, Integer>> entries = cache.entrySet();

        // verify content
        assertEquals(2, entries.size());
        assertTrue(entries.contains(new AbstractMap.SimpleEntry<>("e1", 10)));
        assertTrue(entries.contains(new AbstractMap.SimpleEntry<>("e2", 20)));

        // entrySet must be unmodifiable
        try {
            entries.clear();
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testKeySetAndImmutability() {
        cache.put("kA", 5);
        cache.put("kB", 6);
        Set<String> keys = cache.keySet();

        assertEquals(2, keys.size());
        assertTrue(keys.containsAll(java.util.Arrays.asList("kA", "kB")));

        try {
            keys.remove("kA");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testValuesAndImmutability() {
        cache.put("v1", 100);
        cache.put("v2", 200);
        java.util.Collection<Integer> values = cache.values();

        assertEquals(2, values.size());
        assertTrue(values.containsAll(java.util.Arrays.asList(100, 200)));

        try {
            values.add(300);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testEqualsAndHashCode() {
        cache.put("a", 1);
        cache.put("b", 2);

        Map<String, Integer> other = new HashMap<>();
        other.put("a", 1);
        other.put("b", 2);

        assertTrue(cache.equals(other));
        assertEquals(cache.hashCode(), other.hashCode());

        other.put("c", 3);
        assertFalse(cache.equals(other));
    }

    @Test
    public void testToStringUsesMapUtilities() {
        cache.put("x", 9);
        cache.put("y", 8);
        String s = cache.toString();
        assertNotNull(s);
        // The string should contain both key/value pairs
        assertTrue(s.contains("x"));
        assertTrue(s.contains("9"));
        assertTrue(s.contains("y"));
        assertTrue(s.contains("8"));
    }

    // ----------------------------------------------------------------------
    // 3.  Edge‑case / exceptional tests
    // ----------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsZeroCapacity() {
        new ThreadedLRUCacheStrategy<>(0, 20);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsNegativeCapacity() {
        new ThreadedLRUCacheStrategy<>(-5, 20);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsTooSmallCleanupDelay() {
        new ThreadedLRUCacheStrategy<>(2, 5);
    }

    @Test
    public void testNullKeyAndNullValueSupported() {
        cache.put(null, null);
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
        assertNull(cache.get(null));
        assertNull(cache.remove(null));
        assertFalse(cache.containsKey(null));
    }

    // ----------------------------------------------------------------------
    // 4.  LRU eviction behaviour (asynchronous cleanup)
    // ----------------------------------------------------------------------
    @Test
    public void testLRUEvictionWhenCapacityExceeded() throws Exception {
        // capacity = 2, delay = 20 ms (set in setUp())
        cache.put("first", 1);   // will become LRU
        Thread.sleep(5);         // ensure a different timestamp
        cache.put("second", 2);
        Thread.sleep(5);
        cache.put("third", 3);   // triggers immediate cleanup scheduling

        // Wait enough for the scheduled cleanup to run (twice the delay for safety)
        Thread.sleep(50);

        // After cleanup, only the two most‑recent entries should remain
        assertEquals(2, cache.size());
        assertNull(cache.get("first"));   // evicted
        assertEquals(Integer.valueOf(2), cache.get("second"));
        assertEquals(Integer.valueOf(3), cache.get("third"));
    }

    // ----------------------------------------------------------------------
    // 5.  Static shutdown does not throw
    // ----------------------------------------------------------------------
    @Test
    public void testShutdownDoesNotThrow() {
        // The @AfterClass method already calls shutdown, but we call it again to ensure idempotence.
        ThreadedLRUCacheStrategy.shutdown();
    }
}
