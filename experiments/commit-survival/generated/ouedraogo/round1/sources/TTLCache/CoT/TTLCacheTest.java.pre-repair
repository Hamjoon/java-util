package com.cedarsoftware.util;

import org.junit.*;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class TTLCacheTest {

    private TTLCache<String, String> cache;

    @AfterClass
    public static void shutdownScheduler() {
        // Ensure the shared scheduler is stopped after all tests
        TTLCache.shutdown();
    }

    @Before
    public void setUp() {
        // Default TTL of 1 second, unlimited size, cleanup interval 100 ms (fast for tests)
        cache = new TTLCache<>(1000L, -1, 100L);
    }

    /* -------------------------------------------------------
     *  Public constructors (signatures)
     * -------------------------------------------------------
     *  TTLCache(long ttlMillis)
     *  TTLCache(long ttlMillis, int maxSize)
     *  TTLCache(long ttlMillis, int maxSize, long cleanupIntervalMillis)
     * ------------------------------------------------------- */

    @Test
    public void testConstructorWithOnlyTTL() {
        TTLCache<Integer, Integer> c = new TTLCache<>(500L);
        assertEquals(0, c.size());
    }

    @Test
    public void testConstructorWithTTLAndMaxSize() {
        TTLCache<Integer, Integer> c = new TTLCache<>(500L, 2);
        assertEquals(0, c.size());
    }

    @Test
    public void testConstructorWithAllParameters() {
        TTLCache<Integer, Integer> c = new TTLCache<>(500L, 2, 50L);
        assertEquals(0, c.size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorInvalidTTL() {
        new TTLCache<>(0L);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorInvalidCleanupInterval() {
        new TTLCache<>(100L, -1, 5L);
    }

    /* -------------------------------------------------------
     *  Map methods – basic functionality
     * -------------------------------------------------------
     *  V put(K key, V value)
     *  V get(Object key)
     *  V remove(Object key)
     *  void clear()
     *  int size()
     *  boolean isEmpty()
     *  boolean containsKey(Object key)
     *  boolean containsValue(Object value)
     *  void putAll(Map<? extends K,? extends V> m)
     *  Set<K> keySet()
     *  Collection<V> values()
     *  Set<Entry<K,V>> entrySet()
     *  boolean equals(Object o)
     *  int hashCode()
     *  String toString()
     * ------------------------------------------------------- */

    @Test
    public void testPutAndGet() {
        String old = cache.put("a", "alpha");
        assertNull(old);
        assertEquals("alpha", cache.get("a"));
    }

    @Test
    public void testPutReturnsPreviousValue() {
        cache.put("b", "beta");
        String prev = cache.put("b", "beta2");
        assertEquals("beta", prev);
        assertEquals("beta2", cache.get("b"));
    }

    @Test
    public void testGetNonExistingKey() {
        assertNull(cache.get("nonexistent"));
    }

    @Test
    public void testRemoveExistingKey() {
        cache.put("c", "gamma");
        String removed = cache.remove("c");
        assertEquals("gamma", removed);
        assertNull(cache.get("c"));
    }

    @Test
    public void testRemoveNonExistingKey() {
        assertNull(cache.remove("nothing"));
    }

    @Test
    public void testClearEmptiesCache() {
        cache.put("x", "1");
        cache.put("y", "2");
        assertFalse(cache.isEmpty());
        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test
    public void testSizeAndIsEmpty() {
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
        cache.put("k", "v");
        assertFalse(cache.isEmpty());
        assertEquals(1, cache.size());
    }

    @Test
    public void testContainsKeyAndValue() {
        cache.put("k1", "v1");
        assertTrue(cache.containsKey("k1"));
        assertTrue(cache.containsValue("v1"));
        assertFalse(cache.containsKey("k2"));
        assertFalse(cache.containsValue("v2"));
    }

    @Test
    public void testPutAll() {
        Map<String, String> m = new HashMap<>();
        m.put("p", "pval");
        m.put("q", "qval");
        cache.putAll(m);
        assertEquals(2, cache.size());
        assertEquals("pval", cache.get("p"));
        assertEquals("qval", cache.get("q"));
    }

    @Test
    public void testKeySet() {
        cache.put("kA", "vA");
        cache.put("kB", "vB");
        Set<String> keys = cache.keySet();
        assertThat(keys, containsInAnyOrder("kA", "kB"));
    }

    @Test
    public void testValuesCollection() {
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        Collection<String> vals = cache.values();
        assertThat(vals, containsInAnyOrder("v1", "v2"));
    }

    @Test
    public void testEntrySetIterationAndRemoval() {
        cache.put("e1", "val1");
        cache.put("e2", "val2");
        Iterator<Map.Entry<String, String>> it = cache.entrySet().iterator();

        // Capture first entry
        assertTrue(it.hasNext());
        Map.Entry<String, String> first = it.next();
        assertNotNull(first);

        // Remove via iterator
        it.remove();

        // The removed key should no longer be present
        assertFalse(cache.containsKey(first.getKey()));
        assertEquals(1, cache.size());
    }

    @Test
    public void testEqualsAndHashCode() {
        cache.put("a", "1");
        cache.put("b", "2");

        Map<String, String> other = new HashMap<>();
        other.put("a", "1");
        other.put("b", "2");

        assertTrue(cache.equals(other));
        assertEquals(cache.hashCode(), other.hashCode());
    }

    @Test
    public void testToStringFormat() {
        cache.put("x", "10");
        cache.put("y", "20");
        String s = cache.toString();
        // Order is LRU -> MRU, but both entries must appear
        assertThat(s, allOf(containsString("x=10"), containsString("y=20")));
        assertTrue(s.startsWith("{") && s.endsWith("}"));
    }

    /* -------------------------------------------------------
     *  Edge Cases – TTL expiration and LRU eviction
     * ------------------------------------------------------- */

    @Test
    public void testEntryExpiresAfterTTL() throws InterruptedException {
        TTLCache<String, String> shortTTL = new TTLCache<>(50L, -1, 20L);
        shortTTL.put("temp", "value");
        assertEquals("value", shortTTL.get("temp"));
        Thread.sleep(80L); // exceed ttl
        assertNull(shortTTL.get("temp"));
        assertFalse(shortTTL.containsKey("temp"));
    }

    @Test
    public void testLRUEvictionWhenMaxSizeExceeded() {
        TTLCache<String, String> lruCache = new TTLCache<>(5000L, 2, 100L);
        lruCache.put("first", "1");   // becomes LRU
        lruCache.put("second", "2");
        lruCache.put("third", "3");   // should evict "first"

        assertNull(lruCache.get("first"));
        assertEquals("2", lruCache.get("second"));
        assertEquals("3", lruCache.get("third"));
        assertEquals(2, lruCache.size());
    }

    @Test
    public void testNullKeyAndNullValueSupport() {
        cache.put(null, "nullKey");
        cache.put("nullVal", null);
        assertEquals("nullKey", cache.get(null));
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
        assertNull(cache.get("nullVal"));
    }

    @Test
    public void testContainsKeyRemovesExpiredEntry() throws InterruptedException {
        TTLCache<String, String> ttlCache = new TTLCache<>(30L, -1, 10L);
        ttlCache.put("exp", "soon");
        Thread.sleep(50L);
        assertFalse(ttlCache.containsKey("exp"));
        assertEquals(0, ttlCache.size());
    }

    @Test
    public void testEntrySetIteratorRemoveWhenCacheIsEmpty() {
        Iterator<Map.Entry<String, String>> it = cache.entrySet().iterator();
        assertFalse(it.hasNext());
        try {
            it.remove();
            fail("Expected IllegalStateException when calling remove() before next()");
        } catch (IllegalStateException expected) {
            // expected
        }
    }

    /* -------------------------------------------------------
     *  Static utility method
     * ------------------------------------------------------- */

    @Test
    public void testShutdownDoesNotThrow() {
        // The method is static and idempotent; just ensure it can be called without exception.
        TTLCache.shutdown();
    }
}
