package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import com.cedarsoftware.util.ConcurrentSet;
import com.cedarsoftware.util.MapUtilities;
import org.junit.AfterClass;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategyTest {

    private static final int SMALL_DELAY_MS = 15; // must be >= 10 per constructor validation

    @AfterClass
    public static void shutDownScheduler() {
        // Ensure the shared scheduler is terminated after all tests to avoid thread‑leak warnings.
        ThreadedLRUCacheStrategy.shutdown();
    }

    /* -------------------------------------------------------------
     * Constructor validation
     * ------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsZeroCapacity() {
        new ThreadedLRUCacheStrategy<>(0, SMALL_DELAY_MS);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsNegativeCapacity() {
        new ThreadedLRUCacheStrategy<>(-5, SMALL_DELAY_MS);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsTooSmallDelay() {
        new ThreadedLRUCacheStrategy<>(5, 5); // below the required 10 ms
    }

    /* -------------------------------------------------------------
     * Basic put / get / overwrite semantics
     * ------------------------------------------------------------- */

    @Test
    public void testPutAndGetSimple() {
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(10, SMALL_DELAY_MS);
        assertNull(cache.put("one", 1));
        assertEquals(Integer.valueOf(1), cache.get("one"));
    }

    @Test
    public void testOverwritePutReturnsOldValue() {
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(10, SMALL_DELAY_MS);
        cache.put("k", "v1");
        String old = cache.put("k", "v2");
        assertEquals("v1", old);
        assertEquals("v2", cache.get("k"));
    }

    @Test
    public void testNullKeyAndValueAllowed() {
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(5, SMALL_DELAY_MS);
        cache.put(null, null);
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
        assertNull(cache.get(null));
    }

    /* -------------------------------------------------------------
     * Removal and clearing
     * ------------------------------------------------------------- */

    @Test
    public void testRemoveReturnsValueAndDeletesEntry() {
        ThreadedLRUCacheStrategy<Integer, String> cache = new ThreadedLRUCacheStrategy<>(5, SMALL_DELAY_MS);
        cache.put(42, "answer");
        String removed = cache.remove(42);
        assertEquals("answer", removed);
        assertNull(cache.get(42));
        assertFalse(cache.containsKey(42));
    }

    @Test
    public void testClearEmptiesCache() {
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(5, SMALL_DELAY_MS);
        cache.put("a", "A");
        cache.put("b", "B");
        assertFalse(cache.isEmpty());
        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    /* -------------------------------------------------------------
     * putAll and collection views
     * ------------------------------------------------------------- */

    @Test
    public void testPutAllCopiesAllEntries() {
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(10, SMALL_DELAY_MS);
        Map<String, Integer> source = new HashMap<>();
        source.put("x", 10);
        source.put("y", 20);
        cache.putAll(source);
        assertEquals(2, cache.size());
        assertEquals(Integer.valueOf(10), cache.get("x"));
        assertEquals(Integer.valueOf(20), cache.get("y"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testEntrySetIsUnmodifiable() {
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(5, SMALL_DELAY_MS);
        cache.put("k", "v");
        Set<Map.Entry<String, String>> entries = cache.entrySet();
        entries.add(new AbstractMap.SimpleEntry<>("new", "value"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testKeySetIsUnmodifiable() {
        ThreadedLRUCacheStrategy<Integer, String> cache = new ThreadedLRUCacheStrategy<>(5, SMALL_DELAY_MS);
        cache.put(1, "one");
        Set<Integer> keys = cache.keySet();
        keys.add(2);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testValuesCollectionIsUnmodifiable() {
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(5, SMALL_DELAY_MS);
        cache.put("k", 100);
        Collection<Integer> values = cache.values();
        values.add(200);
    }

    /* -------------------------------------------------------------
     * containsKey / containsValue
     * ------------------------------------------------------------- */

    @Test
    public void testContainsKeyAndContainsValue() {
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(5, SMALL_DELAY_MS);
        cache.put("alpha", "A");
        cache.put("beta", "B");
        assertTrue(cache.containsKey("alpha"));
        assertTrue(cache.containsValue("B"));
        assertFalse(cache.containsKey("gamma"));
        assertFalse(cache.containsValue("C"));
    }

    /* -------------------------------------------------------------
     * Equality and hash code
     * ------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCodeAgainstStandardMap() {
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(10, SMALL_DELAY_MS);
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put(null, 99); // include a null key

        Map<String, Integer> stdMap = new HashMap<>();
        stdMap.put("one", 1);
        stdMap.put("two", 2);
        stdMap.put(null, 99);

        assertTrue(cache.equals(stdMap));
        assertTrue(stdMap.equals(cache));
        assertEquals(stdMap.hashCode(), cache.hashCode());
    }

    /* -------------------------------------------------------------
     * toString representation
     * ------------------------------------------------------------- */

    @Test
    public void testToStringContainsAllEntries() {
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(5, SMALL_DELAY_MS);
        cache.put("a", "A");
        cache.put("b", "B");
        String txt = cache.toString();
        // The exact format is delegated to MapUtilities.mapToString; we only verify content.
        assertTrue(txt.contains("a"));
        assertTrue(txt.contains("A"));
        assertTrue(txt.contains("b"));
        assertTrue(txt.contains("B"));
    }

    /* -------------------------------------------------------------
     * LRU eviction logic (size based)
     * ------------------------------------------------------------- */

    @Test
    public void testEvictionWhenCapacityExceeded() throws InterruptedException {
        ThreadedLRUCacheStrategy<Integer, String> cache = new ThreadedLRUCacheStrategy<>(2, SMALL_DELAY_MS);
        cache.put(1, "one");   // oldest
        cache.put(2, "two");
        cache.put(3, "three"); // triggers immediate cleanup scheduling

        // Wait long enough for the delayed cleanup task to run at least once.
        TimeUnit.MILLISECONDS.sleep(SMALL_DELAY_MS * 4);

        // After cleanup only the two most recent entries should remain.
        assertEquals(2, cache.size());
        assertFalse(cache.containsKey(1));
        assertTrue(cache.containsKey(2));
        assertTrue(cache.containsKey(3));
    }

    @Test
    public void testAccessUpdatesLRUOrder() throws InterruptedException {
        ThreadedLRUCacheStrategy<Integer, String> cache = new ThreadedLRUCacheStrategy<>(2, SMALL_DELAY_MS);
        cache.put(1, "first");   // timestamp T1
        cache.put(2, "second");  // timestamp T2

        // Access key 1 to make it most‑recently used.
        cache.get(1); // updates timestamp for key 1

        // Insert third entry, causing capacity overflow.
        cache.put(3, "third");

        // Allow cleanup to execute.
        TimeUnit.MILLISECONDS.sleep(SMALL_DELAY_MS * 4);

        // The least recently used entry (key 2) should have been evicted.
        assertEquals(2, cache.size());
        assertTrue(cache.containsKey(1));
        assertTrue(cache.containsKey(3));
        assertFalse(cache.containsKey(2));
    }

    /* -------------------------------------------------------------
     * Immediate cleanup scheduling edge case (multiple over‑capacity)
     * ------------------------------------------------------------- */

    @Test
    public void testMultipleCleanupCyclesWhenStillOverCapacity() throws InterruptedException {
        // Capacity 1, delay small – we will add three items quickly.
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(1, SMALL_DELAY_MS);
        cache.put("A", "a");
        cache.put("B", "b");
        cache.put("C", "c"); // size = 3 > capacity

        // Wait enough for at least two cleanup executions.
        TimeUnit.MILLISECONDS.sleep(SMALL_DELAY_MS * 6);

        // Only the most recent entry should survive.
        assertEquals(1, cache.size());
        assertTrue(cache.containsKey("C"));
        assertFalse(cache.containsKey("A"));
        assertFalse(cache.containsKey("B"));
    }
}
