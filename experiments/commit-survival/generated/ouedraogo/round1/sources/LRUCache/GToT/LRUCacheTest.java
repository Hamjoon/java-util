package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache.StrategyType;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class LRUCacheTest {

    /* ----------------------------------------------------------------------
     *  1.  Constructors & basic put/get (Locking strategy – deterministic)
     * ---------------------------------------------------------------------- */
    @Test
    public void testPutAndGetLockingStrategy() {
        LRUCache<String, Integer> cache = new LRUCache<>(5); // defaults to LOCKING
        assertTrue(cache.isEmpty());

        cache.put("one", 1);
        cache.put("two", 2);

        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(2), cache.get("two"));
        assertEquals(2, cache.size());
    }

    /* ----------------------------------------------------------------------
     *  2.  Constructors & basic put/get (Threaded strategy)
     * ---------------------------------------------------------------------- */
    @Test
    public void testPutAndGetThreadedStrategy() {
        LRUCache<String, String> cache = new LRUCache<>(5, StrategyType.THREADED);
        cache.put("a", "A");
        cache.put("b", "B");

        assertEquals("A", cache.get("a"));
        assertEquals("B", cache.get("b"));
        assertEquals(2, cache.size());
    }

    /* ----------------------------------------------------------------------
     *  3.  putAll – bulk insertion
     * ---------------------------------------------------------------------- */
    @Test
    public void testPutAll() {
        LRUCache<Integer, String> cache = new LRUCache<>(10);
        Map<Integer, String> source = new HashMap<>();
        source.put(1, "one");
        source.put(2, "two");
        source.put(3, "three");

        cache.putAll(source);
        assertEquals(3, cache.size());
        assertTrue(cache.containsKey(2));
        assertEquals("three", cache.get(3));
    }

    /* ----------------------------------------------------------------------
     *  4.  remove – delete a key
     * ---------------------------------------------------------------------- */
    @Test
    public void testRemove() {
        LRUCache<String, String> cache = new LRUCache<>(3);
        cache.put("x", "X");
        cache.put("y", "Y");
        cache.put("z", "Z");

        String removed = cache.remove("y");
        assertEquals("Y", removed);
        assertFalse(cache.containsKey("y"));
        assertEquals(2, cache.size());
    }

    /* ----------------------------------------------------------------------
     *  5.  clear & isEmpty
     * ---------------------------------------------------------------------- */
    @Test
    public void testClearAndIsEmpty() {
        LRUCache<Integer, Integer> cache = new LRUCache<>(4);
        cache.put(1, 1);
        cache.put(2, 2);
        assertFalse(cache.isEmpty());

        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    /* ----------------------------------------------------------------------
     *  6.  Capacity enforcement – LOCKING strategy (deterministic LRU)
     * ---------------------------------------------------------------------- */
    @Test
    public void testCapacityEvictionLocking() {
        LRUCache<String, Integer> cache = new LRUCache<>(2); // capacity = 2
        cache.put("first", 1);   // LRU order: first
        cache.put("second", 2);  // LRU order: first, second
        cache.put("third", 3);   // should evict "first"

        assertEquals(2, cache.size());
        assertNull(cache.get("first"));
        assertEquals(Integer.valueOf(2), cache.get("second"));
        assertEquals(Integer.valueOf(3), cache.get("third"));
    }

    /* ----------------------------------------------------------------------
     *  7.  Capacity enforcement – THREADED strategy (asynchronous cleanup)
     * ---------------------------------------------------------------------- */
    @Test
    public void testCapacityEvictionThreaded() throws InterruptedException {
        // very short cleanup delay so the background thread runs quickly
        LRUCache<String, Integer> cache = new LRUCache<>(2, 5);
        cache.put("a", 10);
        cache.put("b", 20);
        cache.put("c", 30); // now 3 entries, but cleanup should trim to 2

        // give the cleanup thread a moment to run
        Thread.sleep(50);

        assertEquals(2, cache.size());
        // The LRU entry ("a") should have been evicted
        assertNull(cache.get("a"));
        assertEquals(Integer.valueOf(20), cache.get("b"));
        assertEquals(Integer.valueOf(30), cache.get("c"));
    }

    /* ----------------------------------------------------------------------
     *  8.  containsKey / containsValue with nulls
     * ---------------------------------------------------------------------- */
    @Test
    public void testContainsKeyAndValueIncludingNulls() {
        LRUCache<String, String> cache = new LRUCache<>(3);
        cache.put(null, "nullKey");
        cache.put("nullValue", null);

        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
        assertEquals("nullKey", cache.get(null));
        assertNull(cache.get("nullValue"));
    }

    /* ----------------------------------------------------------------------
     *  9.  entrySet, keySet, values collections reflect the cache content
     * ---------------------------------------------------------------------- */
    @Test
    public void testEntrySetKeySetValues() {
        LRUCache<Integer, String> cache = new LRUCache<>(5);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        Set<Integer> keys = cache.keySet();
        Collection<String> values = cache.values();
        Set<Map.Entry<Integer, String>> entries = cache.entrySet();

        assertEquals(3, keys.size());
        assertTrue(keys.containsAll(Arrays.asList(1, 2, 3)));

        assertEquals(3, values.size());
        assertTrue(values.containsAll(Arrays.asList("one", "two", "three")));

        assertEquals(3, entries.size());
        for (Map.Entry<Integer, String> e : entries) {
            assertEquals(cache.get(e.getKey()), e.getValue());
        }
    }

    /* ----------------------------------------------------------------------
     * 10.  toString & hashCode – should delegate to the underlying strategy
     * ---------------------------------------------------------------------- */
    @Test
    public void testToStringAndHashCode() {
        LRUCache<String, Integer> cache = new LRUCache<>(2);
        cache.put("x", 100);
        cache.put("y", 200);

        String str = cache.toString();
        assertNotNull(str);
        assertTrue(str.contains("x"));
        assertTrue(str.contains("100"));

        int hc = cache.hashCode();
        // Compute expected hash using the underlying map implementation
        Map<String, Integer> expected = new HashMap<>();
        expected.put("x", 100);
        expected.put("y", 200);
        assertEquals(expected.hashCode(), hc);
    }

    /* ----------------------------------------------------------------------
     * 11.  equals – compare with another map and with non‑map objects
     * ---------------------------------------------------------------------- */
    @Test
    public void testEquals() {
        LRUCache<String, String> cache = new LRUCache<>(4);
        cache.put("a", "A");
        cache.put("b", "B");

        // equal to a plain HashMap with the same entries
        Map<String, String> map = new HashMap<>();
        map.put("a", "A");
        map.put("b", "B");
        assertTrue(cache.equals(map));
        assertTrue(map.equals(cache)); // HashMap's equals is symmetric

        // not equal to null or unrelated type
        assertFalse(cache.equals(null));
        assertFalse(cache.equals("some string"));
    }

    /* ----------------------------------------------------------------------
     * 12.  IllegalArgumentException for unsupported strategy (null enum)
     * ---------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testUnsupportedStrategyThrows() {
        new LRUCache<>(10, (StrategyType) null);
    }

    /* ----------------------------------------------------------------------
     * 13.  shutdown – should be safe for both strategies (no exception)
     * ---------------------------------------------------------------------- */
    @Test
    public void testShutdownDoesNotThrow() {
        // LOCKING strategy – shutdown is a no‑op
        LRUCache<Integer, Integer> lockCache = new LRUCache<>(3);
        lockCache.shutdown(); // should not throw

        // THREADED strategy – invokes static ThreadedLRUCacheStrategy.shutdown()
        LRUCache<Integer, Integer> threadedCache = new LRUCache<>(3, StrategyType.THREADED);
        threadedCache.shutdown(); // also should not throw
    }
}
