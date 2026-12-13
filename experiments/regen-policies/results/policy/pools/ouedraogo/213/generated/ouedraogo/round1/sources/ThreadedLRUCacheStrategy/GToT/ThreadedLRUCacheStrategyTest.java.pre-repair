package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import com.cedarsoftware.util.ConcurrentSet;
import com.cedarsoftware.util.MapUtilities;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategyTest {

    /*** Helper to give the background cleanup task time to run ***/
    private static void awaitCleanup() {
        try {
            // The minimum cleanupDelayMillis is 10 ms; wait a little longer.
            Thread.sleep(50);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /*** 1. Constructor validation – illegal arguments ***/
    @Test(expected = IllegalArgumentException.class)
    public void testConstructorZeroCapacity() {
        new ThreadedLRUCacheStrategy<>(0, 20);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorNegativeCleanupDelay() {
        new ThreadedLRUCacheStrategy<>(5, 5);
    }

    /*** 2. Basic getters – getCapacity() ***/
    @Test
    public void testGetCapacity() {
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(10, 20);
        assertEquals(10, cache.getCapacity());
    }

    /*** 3. put() and get() basic functionality ***/
    @Test
    public void testPutAndGet() {
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(3, 20);
        assertNull(cache.put("a", 1));
        assertNull(cache.put("b", 2));
        assertEquals(Integer.valueOf(1), cache.get("a"));
        assertEquals(Integer.valueOf(2), cache.get("b"));
        assertEquals(2, cache.size());
    }

    /*** 4. put() with null key/value ***/
    @Test
    public void testPutNullKeyAndValue() {
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(2, 20);
        assertNull(cache.put(null, null));
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
        assertNull(cache.get(null));
        assertEquals(1, cache.size());
    }

    /*** 5. put() triggers immediate cleanup when over capacity ***/
    @Test
    public void testEvictionWhenOverCapacity() {
        ThreadedLRUCacheStrategy<Integer, String> cache = new ThreadedLRUCacheStrategy<>(2, 10);
        cache.put(1, "one");
        cache.put(2, "two");
        // Access key 1 to make it most‑recently used
        cache.get(1);
        // Insert third entry – should cause eviction of key 2 (least recently used)
        cache.put(3, "three");

        awaitCleanup(); // allow background task to run

        assertEquals(2, cache.size());
        assertTrue(cache.containsKey(1));
        assertTrue(cache.containsKey(3));
        assertFalse(cache.containsKey(2));
    }

    /*** 6. putAll() copies all entries ***/
    @Test
    public void testPutAll() {
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(5, 20);
        Map<String, String> source = new HashMap<>();
        source.put("x", "X");
        source.put("y", "Y");
        cache.putAll(source);
        assertEquals(2, cache.size());
        assertEquals("X", cache.get("x"));
        assertEquals("Y", cache.get("y"));
    }

    /*** 7. isEmpty() and clear() ***/
    @Test
    public void testIsEmptyAndClear() {
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(3, 20);
        assertTrue(cache.isEmpty());
        cache.put("k", 42);
        assertFalse(cache.isEmpty());
        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    /*** 8. remove() returns previous value ***/
    @Test
    public void testRemove() {
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(3, 20);
        cache.put("a", "alpha");
        cache.put("b", "beta");
        assertEquals("alpha", cache.remove("a"));
        assertNull(cache.get("a"));
        assertEquals(1, cache.size());
        // Removing non‑existent key returns null
        assertNull(cache.remove("nonexistent"));
    }

    /*** 9. containsKey() and containsValue() ***/
    @Test
    public void testContainsKeyAndValue() {
        ThreadedLRUCacheStrategy<Integer, String> cache = new ThreadedLRUCacheStrategy<>(3, 20);
        cache.put(10, "ten");
        cache.put(20, null);
        assertTrue(cache.containsKey(10));
        assertTrue(cache.containsKey(20));
        assertTrue(cache.containsValue("ten"));
        assertTrue(cache.containsValue(null));
        assertFalse(cache.containsKey(30));
        assertFalse(cache.containsValue("thirty"));
    }

    /*** 10. entrySet() is unmodifiable and reflects current content ***/
    @Test
    public void testEntrySet() {
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(3, 20);
        cache.put("a", 1);
        cache.put("b", 2);
        Set<Map.Entry<String, Integer>> entries = cache.entrySet();

        // Verify content
        Map<String, Integer> expected = new HashMap<>();
        expected.put("a", 1);
        expected.put("b", 2);
        for (Map.Entry<String, Integer> e : entries) {
            assertEquals(expected.get(e.getKey()), e.getValue());
        }

        // Unmodifiable – must throw UnsupportedOperationException
        try {
            entries.add(new AbstractMap.SimpleEntry<>("c", 3));
            fail("entrySet should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    /*** 11. keySet() is unmodifiable ***/
    @Test
    public void testKeySet() {
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(2, 20);
        cache.put("k1", "v1");
        Set<String> keys = cache.keySet();
        assertTrue(keys.contains("k1"));
        try {
            keys.add("k2");
            fail("keySet should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    /*** 12. values() is unmodifiable ***/
    @Test
    public void testValues() {
        ThreadedLRUCacheStrategy<Integer, String> cache = new ThreadedLRUCacheStrategy<>(2, 20);
        cache.put(1, "one");
        Collection<String> values = cache.values();
        assertTrue(values.contains("one"));
        try {
            values.add("two");
            fail("values collection should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    /*** 13. equals() and hashCode() contract ***/
    @Test
    public void testEqualsAndHashCode() {
        ThreadedLRUCacheStrategy<String, Integer> cache1 = new ThreadedLRUCacheStrategy<>(4, 20);
        ThreadedLRUCacheStrategy<String, Integer> cache2 = new ThreadedLRUCacheStrategy<>(4, 20);
        cache1.put("a", 1);
        cache1.put("b", 2);
        cache2.put("a", 1);
        cache2.put("b", 2);

        assertTrue(cache1.equals(cache2));
        assertEquals(cache1.hashCode(), cache2.hashCode());

        // Different content – should not be equal
        cache2.put("c", 3);
        awaitCleanup(); // ensure any cleanup does not affect size
        assertFalse(cache1.equals(cache2));
    }

    /*** 14. toString() delegates to MapUtilities.mapToString ***/
    @Test
    public void testToString() {
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(3, 20);
        cache.put("x", "X");
        cache.put("y", "Y");
        String s = cache.toString();
        assertNotNull(s);
        // The string should contain the keys and values in some form
        assertTrue(s.contains("x"));
        assertTrue(s.contains("X"));
        assertTrue(s.contains("y"));
        assertTrue(s.contains("Y"));
    }

    /*** 15. Size reflects current number of entries after evictions ***/
    @Test
    public void testSizeAfterEviction() {
        ThreadedLRUCacheStrategy<Integer, String> cache = new ThreadedLRUCacheStrategy<>(1, 10);
        cache.put(1, "first");
        cache.put(2, "second"); // triggers eviction of the first entry
        awaitCleanup();
        assertEquals(1, cache.size());
        assertFalse(cache.containsKey(1));
        assertTrue(cache.containsKey(2));
    }

    /*** 16. Verify that get() updates timestamp (affects eviction order) ***/
    @Test
    public void testGetUpdatesTimestamp() {
        ThreadedLRUCacheStrategy<Integer, String> cache = new ThreadedLRUCacheStrategy<>(2, 10);
        cache.put(1, "one");
        cache.put(2, "two");
        // Access key 1 to make it most‑recently used
        cache.get(1);
        // Insert third entry – key 2 should be evicted
        cache.put(3, "three");
        awaitCleanup();
        assertTrue(cache.containsKey(1));
        assertTrue(cache.containsKey(3));
        assertFalse(cache.containsKey(2));
    }

    /*** 17. Clean up scheduler is daemon – no need for explicit shutdown,
         but we provide an @AfterClass to give the VM a chance to terminate cleanly ***/
    @AfterClass
    public static void tearDownClass() {
        // No explicit shutdown needed; the scheduler threads are daemon.
    }
}
