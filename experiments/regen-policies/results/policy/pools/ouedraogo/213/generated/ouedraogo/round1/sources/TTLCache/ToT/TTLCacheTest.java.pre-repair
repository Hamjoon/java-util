package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class TTLCacheTest {

    private static final long TTL = 200;               // 200 ms TTL for most tests
    private static final long CLEANUP = 50;            // 50 ms cleanup interval
    private TTLCache<String, String> cache;

    @Before
    public void setUp() {
        // fresh cache for each test, no size limit
        cache = new TTLCache<>(TTL, -1, CLEANUP);
    }

    @AfterClass
    public static void shutdownScheduler() {
        // Ensure the shared scheduler does not keep the JVM alive after tests
        TTLCache.shutdown();
    }

    /* ------------------------------------------------------------
     * Constructor validation
     * ------------------------------------------------------------ */
    @Test(expected = IllegalArgumentException.class)
    public void ctorRejectsZeroTtl() {
        new TTLCache<>(0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ctorRejectsNegativeCleanup() {
        new TTLCache<>(100, -1, 5);
    }

    /* ------------------------------------------------------------
     * Basic put / get behavior
     * ------------------------------------------------------------ */
    @Test
    public void putReturnsPreviousValueAndStoresNewOne() {
        assertNull(cache.put("a", "first"));
        assertEquals("first", cache.get("a"));
        assertEquals("first", cache.put("a", "second"));
        assertEquals("second", cache.get("a"));
    }

    @Test
    public void getReturnsNullForMissingKey() {
        assertNull(cache.get("missing"));
    }

    @Test
    public void getRemovesExpiredEntry() throws InterruptedException {
        cache.put("temp", "value");
        // wait until the entry is expired (TTL = 200 ms)
        Thread.sleep(TTL + 50);
        assertNull(cache.get("temp"));
        assertFalse(cache.containsKey("temp"));
        assertEquals(0, cache.size());
    }

    @Test
    public void purgeTaskRemovesExpiredEntriesEvenIfNotAccessed() throws Exception {
        // Use a very short cleanup interval so the background task runs quickly
        TTLCache<String, String> fastCache = new TTLCache<>(TTL, -1, 20);
        fastCache.put("x", "y");
        Thread.sleep(TTL + 100); // ensure the entry is expired and the purge task has time to run
        // The entry should have been removed by the background task
        assertFalse(fastCache.containsKey("x"));
        assertEquals(0, fastCache.size());
    }

    /* ------------------------------------------------------------
     * LRU eviction when maxSize is set
     * ------------------------------------------------------------ */
    @Test
    public void lruEvictsLeastRecentlyUsedWhenMaxSizeExceeded() {
        TTLCache<Integer, String> lruCache = new TTLCache<>(1000, 2, 1000);
        lruCache.put(1, "one");
        lruCache.put(2, "two");
        // Access key 1 to make it most-recently used
        assertEquals("one", lruCache.get(1));
        // Insert third entry; should evict key 2 (the LRU)
        lruCache.put(3, "three");
        assertTrue(lruCache.containsKey(1));
        assertFalse(lruCache.containsKey(2));
        assertTrue(lruCache.containsKey(3));
        assertEquals(2, lruCache.size());
    }

    /* ------------------------------------------------------------
     * remove, clear, size, isEmpty
     * ------------------------------------------------------------ */
    @Test
    public void removeDeletesEntryAndReturnsValue() {
        cache.put("k", "v");
        assertEquals("v", cache.remove("k"));
        assertNull(cache.get("k"));
        assertEquals(0, cache.size());
    }

    @Test
    public void clearEmptiesCacheAndResetsLRUList() {
        cache.put("a", "1");
        cache.put("b", "2");
        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
        // after clear, put a new entry and ensure LRU list works (no NPE)
        cache.put("c", "3");
        assertEquals("3", cache.get("c"));
    }

    @Test
    public void sizeAndIsEmptyReflectCurrentState() {
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
        cache.put("x", "y");
        assertFalse(cache.isEmpty());
        assertEquals(1, cache.size());
    }

    /* ------------------------------------------------------------
     * containsKey / containsValue
     * ------------------------------------------------------------ */
    @Test
    public void containsKeyHonorsExpiration() throws InterruptedException {
        cache.put("temp", "value");
        assertTrue(cache.containsKey("temp"));
        Thread.sleep(TTL + 30);
        assertFalse(cache.containsKey("temp"));
    }

    @Test
    public void containsValueWorksForPresentAndAbsentValues() {
        cache.put("k1", "v1");
        cache.put("k2", null);
        assertTrue(cache.containsValue("v1"));
        assertTrue(cache.containsValue(null));
        assertFalse(cache.containsValue("missing"));
    }

    /* ------------------------------------------------------------
     * putAll, keySet, values, entrySet iteration and removal
     * ------------------------------------------------------------ */
    @Test
    public void putAllCopiesAllMappings() {
        Map<String, String> source = new HashMap<>();
        source.put("a", "1");
        source.put("b", "2");
        cache.putAll(source);
        assertEquals(2, cache.size());
        assertEquals("1", cache.get("a"));
        assertEquals("2", cache.get("b"));
    }

    @Test
    public void keySetReturnsAllCurrentKeys() {
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        Set<String> keys = cache.keySet();
        assertEquals(new HashSet<>(Arrays.asList("k1", "k2")), keys);
    }

    @Test
    public void valuesReturnsAllCurrentValues() {
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        Collection<String> values = cache.values();
        assertTrue(values.containsAll(Arrays.asList("v1", "v2")));
        assertEquals(2, values.size());
    }

    @Test
    public void entrySetIteratesAndAllowsRemoval() {
        cache.put("one", "1");
        cache.put("two", "2");
        Iterator<Map.Entry<String, String>> it = cache.entrySet().iterator();
        Set<String> removed = new HashSet<>();
        while (it.hasNext()) {
            Map.Entry<String, String> e = it.next();
            if ("one".equals(e.getKey())) {
                it.remove(); // remove via iterator
                removed.add(e.getKey());
            }
        }
        assertFalse(cache.containsKey("one"));
        assertTrue(cache.containsKey("two"));
        assertEquals(1, cache.size());
        assertEquals(Collections.singleton("one"), removed);
    }

    /* ------------------------------------------------------------
     * equals, hashCode, toString
     * ------------------------------------------------------------ */
    @Test
    public void equalsConsidersSameMappings() {
        cache.put("a", "1");
        cache.put("b", "2");
        Map<String, String> other = new HashMap<>();
        other.put("a", "1");
        other.put("b", "2");
        assertTrue(cache.equals(other));
        assertTrue(other.equals(cache)); // Map's equals implementation
    }

    @Test
    public void hashCodeMatchesEntrySetHashCode() {
        cache.put("x", "10");
        cache.put("y", "20");
        int expected = cache.entrySet().hashCode(); // entrySet's hashCode follows Map contract
        assertEquals(expected, cache.hashCode());
    }

    @Test
    public void toStringShowsAllEntriesInMapStyle() {
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        String s = cache.toString();
        // Order is not guaranteed (LRU order), so just check both possible substrings
        assertTrue(s.startsWith("{"));
        assertTrue(s.endsWith("}"));
        assertTrue(s.contains("k1=v1"));
        assertTrue(s.contains("k2=v2"));
        // Ensure commas are placed correctly
        assertTrue(s.contains(", "));
    }

    /* ------------------------------------------------------------
     * Stress test: rapid put/get with small TTL to ensure no
     * unexpected exceptions (concurrency sanity check)
     * ------------------------------------------------------------ */
    @Test
    public void rapidPutGetDoesNotThrow() throws InterruptedException {
        TTLCache<Integer, Integer> fastCache = new TTLCache<>(30, -1, 20);
        for (int i = 0; i < 100; i++) {
            fastCache.put(i, i);
            assertEquals(Integer.valueOf(i), fastCache.get(i));
            // small sleep to let TTL expire intermittently
            Thread.sleep(5);
        }
        // after waiting longer than TTL, the cache should be empty
        Thread.sleep(100);
        assertEquals(0, fastCache.size());
    }
}
