package com.cedarsoftware.util;

import org.junit.AfterClass;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class TTLCacheTest {

    private static final long SHORT_TTL = 30L;               // 30 ms TTL
    private static final long CLEANUP_INTERVAL = 10L;         // 10 ms cleanup
    private TTLCache<String, String> cache;

    @Before
    public void setUp() {
        // fresh cache for each test (no size limit)
        cache = new TTLCache<>(SHORT_TTL, -1, CLEANUP_INTERVAL);
    }

    @AfterClass
    public static void tearDownClass() {
        // Shut down the shared scheduler after all tests have run
        TTLCache.shutdown();
    }

    /* ----------------------------------------------------------------------
     *  Constructor validation
     * ---------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsZeroTtl() {
        new TTLCache<>(0L);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsNegativeTtl() {
        new TTLCache<>(-5L);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsTooSmallCleanupInterval() {
        new TTLCache<>(10L, -1, 5L);
    }

    /* ----------------------------------------------------------------------
     *  Basic put / get / remove functionality
     * ---------------------------------------------------------------------- */
    @Test
    public void putReturnsPreviousValueAndStoresNewOne() {
        assertNull(cache.put("k1", "v1"));
        assertEquals("v1", cache.get("k1"));
        assertEquals("v1", cache.put("k1", "v2"));
        assertEquals("v2", cache.get("k1"));
    }

    @Test
    public void removeDeletesEntryAndReturnsValue() {
        cache.put("k", "v");
        assertEquals("v", cache.remove("k"));
        assertNull(cache.get("k"));
        assertNull(cache.remove("k"));
    }

    @Test
    public void clearEmptiesCache() {
        cache.put("a", "1");
        cache.put("b", "2");
        assertFalse(cache.isEmpty());
        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    /* ----------------------------------------------------------------------
     *  TTL expiration (including automatic purge)
     * ---------------------------------------------------------------------- */
    @Test
    public void entryExpiresAfterTtl() throws InterruptedException {
        cache.put("temp", "value");
        assertEquals("value", cache.get("temp"));
        Thread.sleep(SHORT_TTL + 20); // wait past TTL
        // Background purge should have removed it
        assertNull(cache.get("temp"));
        assertEquals(0, cache.size());
    }

    @Test
    public void containsKeyHandlesExpiration() throws InterruptedException {
        cache.put("exp", "v");
        assertTrue(cache.containsKey("exp"));
        Thread.sleep(SHORT_TTL + 20);
        assertFalse(cache.containsKey("exp"));
        // after expiration the internal map should be empty
        assertEquals(0, cache.size());
    }

    /* ----------------------------------------------------------------------
     *  LRU eviction when a maxSize is defined
     * ---------------------------------------------------------------------- */
    @Test
    public void lruEvictionRespectsMaxSize() {
        TTLCache<String, String> lruCache = new TTLCache<>(1000L, 2, 100L);
        lruCache.put("first", "1");   // becomes LRU
        lruCache.put("second", "2");  // now "first" is LRU
        lruCache.put("third", "3");   // should evict "first"

        assertNull(lruCache.get("first"));
        assertEquals("2", lruCache.get("second"));
        assertEquals("3", lruCache.get("third"));
        assertEquals(2, lruCache.size());
    }

    @Test
    public void lruUpdatesOnGet() {
        TTLCache<String, String> lruCache = new TTLCache<>(1000L, 2, 100L);
        lruCache.put("a", "A");
        lruCache.put("b", "B");
        // Access "a" -> it becomes MRU, "b" becomes LRU
        lruCache.get("a");
        lruCache.put("c", "C"); // should evict "b"
        assertNull(lruCache.get("b"));
        assertEquals("A", lruCache.get("a"));
        assertEquals("C", lruCache.get("c"));
    }

    /* ----------------------------------------------------------------------
     *  containsValue, keySet, values, entrySet
     * ---------------------------------------------------------------------- */
    @Test
    public void containsValueFindsExistingValue() {
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        assertTrue(cache.containsValue("v1"));
        assertFalse(cache.containsValue("v3"));
    }

    @Test
    public void keySetReflectsCurrentKeys() {
        cache.put("x", "1");
        cache.put("y", "2");
        Set<String> keys = cache.keySet();
        assertEquals(2, keys.size());
        assertTrue(keys.containsAll(java.util.Arrays.asList("x", "y")));
    }

    @Test
    public void valuesReflectCurrentValues() {
        cache.put("x", "1");
        cache.put("y", "2");
        java.util.Collection<String> vals = cache.values();
        assertEquals(2, vals.size());
        assertTrue(vals.containsAll(java.util.Arrays.asList("1", "2")));
    }

    @Test
    public void entrySetIteratorRemoveDeletesEntry() {
        cache.put("one", "1");
        cache.put("two", "2");
        java.util.Iterator<java.util.Map.Entry<String, String>> it = cache.entrySet().iterator();
        while (it.hasNext()) {
            java.util.Map.Entry<String, String> e = it.next();
            if ("one".equals(e.getKey())) {
                it.remove(); // should delete "one"
            }
        }
        assertFalse(cache.containsKey("one"));
        assertTrue(cache.containsKey("two"));
        assertEquals(1, cache.size());
    }

    @Test(expected = IllegalStateException.class)
    public void entrySetIteratorRemoveWithoutNextThrows() {
        java.util.Iterator<java.util.Map.Entry<String, String>> it = cache.entrySet().iterator();
        it.remove(); // illegal state
    }

    /* ----------------------------------------------------------------------
     *  equals, hashCode, toString
     * ---------------------------------------------------------------------- */
    @Test
    public void equalsWorksWithOtherMaps() {
        cache.put("a", "1");
        cache.put("b", "2");

        Map<String, String> other = new HashMap<>();
        other.put("a", "1");
        other.put("b", "2");

        assertTrue(cache.equals(other));
        assertTrue(other.equals(cache));
    }

    @Test
    public void hashCodeIsConsistentWithEquals() {
        cache.put("k", "v");
        Map<String, String> other = Collections.singletonMap("k", "v");
        assertEquals(other.hashCode(), cache.hashCode());
    }

    @Test
    public void toStringShowsAllEntries() {
        cache.put("alpha", "A");
        cache.put("beta", "B");
        String txt = cache.toString();
        assertTrue(txt.startsWith("{"));
        assertTrue(txt.endsWith("}"));
        assertTrue(txt.contains("alpha=A"));
        assertTrue(txt.contains("beta=B"));
        // order is not guaranteed; just ensure commas are correct
        assertTrue(txt.contains(","));
    }

    /* ----------------------------------------------------------------------
     *  Null handling – the cache permits null keys and null values
     * ---------------------------------------------------------------------- */
    @Test
    public void allowsNullKeyAndValue() {
        cache.put(null, null);
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
        assertNull(cache.get(null));
        assertNull(cache.remove(null));
        assertFalse(cache.containsKey(null));
    }

    /* ----------------------------------------------------------------------
     *  putAll delegates to put (including LRU behavior)
     * ---------------------------------------------------------------------- */
    @Test
    public void putAllAddsAllEntries() {
        Map<String, String> src = new HashMap<>();
        src.put("x", "X");
        src.put("y", "Y");
        cache.putAll(src);
        assertEquals(2, cache.size());
        assertEquals("X", cache.get("x"));
        assertEquals("Y", cache.get("y"));
    }

    /* ----------------------------------------------------------------------
     *  Static shutdown does not interfere with normal operation when called
     *  after cache usage (ensured by @AfterClass)
     * ---------------------------------------------------------------------- */
    @Test
    public void shutdownCanBeCalledMultipleTimesSafely() {
        // First call already done in tearDownClass; calling again should not throw
        TTLCache.shutdown();
        TTLCache.shutdown();
    }
}
