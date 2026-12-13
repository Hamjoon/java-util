package com.cedarsoftware.util;

import org.junit.AfterClass;
import org.junit.Before;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link TTLCache}.
 *
 * The test suite is organized as follows:
 *
 * 1.  List of all public methods (including signatures) – provided as a comment block.
 * 2.  A basic test for each public method that verifies the normal contract.
 * 3.  Additional tests that cover edge‑cases, error handling and special behaviour
 *     (TTL expiry, LRU eviction, null handling, iterator contract, equals/hashCode, etc.).
 *
 * The tests use only the API that is visible in the supplied source file.
 * No mocking or subclassing of library classes is performed.
 */
public class TTLCacheTest {

    /* ----------------------------------------------------------------------
     * PUBLIC API OF TTLCache (extracted from the source)
     * ---------------------------------------------------------------------- */
    // Constructors
    // TTLCache(long ttlMillis)
    // TTLCache(long ttlMillis, int maxSize)
    // TTLCache(long ttlMillis, int maxSize, long cleanupIntervalMillis)

    // Map interface methods (public)
    // V put(K key, V value)
    // V get(Object key)
    // V remove(Object key)
    // void putAll(Map<? extends K, ? extends V> m)
    // void clear()
    // Set<K> keySet()
    // Collection<V> values()
    // Set<Entry<K,V>> entrySet()
    // int size()
    // boolean isEmpty()
    // boolean containsKey(Object key)
    // boolean containsValue(Object value)
    // boolean equals(Object o)
    // int hashCode()
    // String toString()
    // static void shutdown()

    // ----------------------------------------------------------------------
    // TEST FIXTURE
    // ----------------------------------------------------------------------
    private TTLCache<String, String> cache;

    @Before
    public void setUp() {
        // Use a small TTL (100 ms) and a small maxSize for LRU tests.
        cache = new TTLCache<>(100L, 2, 50L);
    }

    @AfterClass
    public static void tearDownClass() {
        // Shut down the shared scheduler after all tests have run.
        TTLCache.shutdown();
    }

    /* ----------------------------------------------------------------------
     * BASIC FUNCTIONALITY TESTS (one per public method)
     * ---------------------------------------------------------------------- */

    @Test
    public void testPutAndGetBasic() {
        assertNull(cache.put("a", "alpha"));
        assertEquals("alpha", cache.get("a"));
        // put with existing key should return old value
        assertEquals("alpha", cache.put("a", "beta"));
        assertEquals("beta", cache.get("a"));
    }

    @Test
    public void testRemove() {
        cache.put("x", "xray");
        assertEquals("xray", cache.remove("x"));
        assertNull(cache.get("x"));
        // removing a non‑existent key returns null
        assertNull(cache.remove("nonexistent"));
    }

    @Test
    public void testClear() {
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        assertFalse(cache.isEmpty());
        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test
    public void testSizeAndIsEmpty() {
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
        cache.put("one", "1");
        assertFalse(cache.isEmpty());
        assertEquals(1, cache.size());
    }

    @Test
    public void testContainsKey() {
        cache.put("present", "yes");
        assertTrue(cache.containsKey("present"));
        assertFalse(cache.containsKey("absent"));
    }

    @Test
    public void testContainsValue() {
        cache.put("k", "v");
        assertTrue(cache.containsValue("v"));
        assertFalse(cache.containsValue("missing"));
    }

    @Test
    public void testPutAll() {
        Map<String, String> source = new HashMap<>();
        source.put("a", "A");
        source.put("b", "B");
        cache.putAll(source);
        assertEquals(2, cache.size());
        assertEquals("A", cache.get("a"));
        assertEquals("B", cache.get("b"));
    }

    @Test
    public void testKeySet() {
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        Set<String> keys = cache.keySet();
        assertEquals(2, keys.size());
        assertTrue(keys.containsAll(Arrays.asList("k1", "k2")));
    }

    @Test
    public void testValues() {
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        Collection<String> values = cache.values();
        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList("v1", "v2")));
    }

    @Test
    public void testEntrySetIterationAndRemove() {
        cache.put("a", "1");
        cache.put("b", "2");
        Iterator<Map.Entry<String, String>> it = cache.entrySet().iterator();
        List<String> seen = new ArrayList<>();
        while (it.hasNext()) {
            Map.Entry<String, String> e = it.next();
            seen.add(e.getKey());
            if ("a".equals(e.getKey())) {
                it.remove();   // remove via iterator
            }
        }
        assertTrue(seen.containsAll(Arrays.asList("a", "b")));
        assertNull(cache.get("a"));
        assertEquals(1, cache.size());
    }

    @Test
    public void testEqualsAndHashCode() {
        cache.put("x", "X");
        cache.put("y", "Y");

        Map<String, String> other = new HashMap<>();
        other.put("x", "X");
        other.put("y", "Y");

        assertTrue(cache.equals(other));
        assertEquals(cache.hashCode(), other.hashCode());
    }

    @Test
    public void testToStringFormat() {
        cache.put("one", "1");
        cache.put("two", "2");
        String s = cache.toString();
        // Order is not guaranteed, but string must start with '{' and end with '}'
        assertTrue(s.startsWith("{") && s.endsWith("}"));
        // Contains both key/value pairs
        assertTrue(s.contains("one=1"));
        assertTrue(s.contains("two=2"));
    }

    /* ----------------------------------------------------------------------
     * EDGE‑CASE & EXCEPTION TESTS
     * ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorInvalidTtl() {
        new TTLCache<>(0L);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorInvalidCleanupInterval() {
        new TTLCache<>(10L, -1, 5L);
    }

    @Test
    public void testNullKeyAndNullValue() {
        // The custom ConcurrentHashMapNullSafe permits nulls – verify behaviour.
        assertNull(cache.put(null, null));
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
        assertNull(cache.get(null));
        assertNull(cache.remove(null));
    }

    @Test
    public void testEntryExpiration() throws InterruptedException {
        TTLCache<String, String> shortTtlCache = new TTLCache<>(50L); // 50 ms ttl, default cleanup 60 s
        shortTtlCache.put("temp", "value");
        assertEquals("value", shortTtlCache.get("temp"));
        // Wait longer than ttl
        Thread.sleep(80L);
        // Entry should be expired and removed
        assertNull(shortTtlCache.get("temp"));
        assertFalse(shortTtlCache.containsKey("temp"));
        assertEquals(0, shortTtlCache.size());
    }

    @Test
    public void testLruEvictionWhenMaxSizeExceeded() {
        // maxSize = 2 (set in setUp)
        cache.put("first", "1");
        cache.put("second", "2");
        // At this point cache holds first & second
        cache.put("third", "3"); // should evict "first" (LRU)
        assertNull(cache.get("first"));
        assertEquals("2", cache.get("second"));
        assertEquals("3", cache.get("third"));
        assertEquals(2, cache.size());
    }

    @Test
    public void testLruUpdateOnGet() {
        // Insert two entries, then access the first to make it MRU.
        cache.put("a", "A");
        cache.put("b", "B");
        // Access "a" – now "b" becomes LRU
        assertEquals("A", cache.get("a"));
        // Adding a new entry should evict "b"
        cache.put("c", "C");
        assertNull(cache.get("b"));
        assertEquals("A", cache.get("a"));
        assertEquals("C", cache.get("c"));
    }

    @Test(expected = IllegalStateException.class)
    public void testIteratorRemoveWithoutNext() {
        cache.put("k", "v");
        Iterator<Map.Entry<String, String>> it = cache.entrySet().iterator();
        // Directly call remove() – should throw IllegalStateException
        it.remove();
    }

    @Test
    public void testIteratorRemoveAfterNext() {
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        Iterator<Map.Entry<String, String>> it = cache.entrySet().iterator();
        it.next(); // advance to first element
        it.remove(); // valid removal
        assertEquals(1, cache.size());
    }

    @Test
    public void testContainsKeyExpiringEntry() throws InterruptedException {
        TTLCache<String, String> ttlCache = new TTLCache<>(30L);
        ttlCache.put("ephemeral", "data");
        assertTrue(ttlCache.containsKey("ephemeral"));
        Thread.sleep(50L);
        // After expiry containsKey must return false and clean up the entry
        assertFalse(ttlCache.containsKey("ephemeral"));
        assertEquals(0, ttlCache.size());
    }

    @Test
    public void testContainsValueWithExpiredEntry() throws InterruptedException {
        TTLCache<String, String> ttlCache = new TTLCache<>(30L);
        ttlCache.put("k", "v");
        Thread.sleep(50L);
        // The value is no longer present because the entry expired
        assertFalse(ttlCache.containsValue("v"));
        assertEquals(0, ttlCache.size());
    }

    @Test
    public void testPutReturnsPreviousValueEvenWhenEntryExpires() throws InterruptedException {
        TTLCache<String, String> ttlCache = new TTLCache<>(30L);
        ttlCache.put("key", "first");
        Thread.sleep(40L); // let it expire
        // The old (expired) entry should be removed; put returns null because there is no live entry
        assertNull(ttlCache.put("key", "second"));
        assertEquals("second", ttlCache.get("key"));
    }

    @Test
    public void testHashCodeConsistencyAfterMutations() {
        cache.put("a", "A");
        int hc1 = cache.hashCode();
        cache.put("b", "B");
        int hc2 = cache.hashCode();
        assertNotEquals(hc1, hc2);
        cache.remove("a");
        int hc3 = cache.hashCode();
        assertNotEquals(hc2, hc3);
    }

    @Test
    public void testEqualsWithDifferentImplementation() {
        Map<String, String> hashMap = new HashMap<>();
        hashMap.put("x", "X");
        hashMap.put("y", "Y");

        TTLCache<String, String> ttlCache = new TTLCache<>(1000L);
        ttlCache.putAll(hashMap);

        assertTrue(ttlCache.equals(hashMap));
        assertTrue(hashMap.equals(ttlCache));
    }

    @Test
    public void testToStringWhenEmpty() {
        assertEquals("{}", cache.toString());
    }

    @Test
    public void testMultiplePurgeCyclesDoNotThrow() throws InterruptedException {
        // Create a cache with a very short cleanup interval to trigger purge repeatedly.
        TTLCache<String, String> fastPurgeCache = new TTLCache<>(20L, -1, 10L);
        fastPurgeCache.put("k1", "v1");
        fastPurgeCache.put("k2", "v2");
        Thread.sleep(100L); // allow several purge executions
        // After sufficient time both entries should be gone, but no exception should have been thrown.
        assertEquals(0, fastPurgeCache.size());
    }
}
