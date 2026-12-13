package com.cedarsoftware.util;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.Collection;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TTLCacheTest {

    // -----------------------------------------------------------------------
    // 1. List of public methods (including constructors) in TTLCache
    // -----------------------------------------------------------------------
    // public TTLCache(long ttlMillis)
    // public TTLCache(long ttlMillis, int maxSize)
    // public TTLCache(long ttlMillis, int maxSize, long cleanupIntervalMillis)
    // public V put(K key, V value)
    // public V get(Object key)
    // public V remove(Object key)
    // public void clear()
    // public int size()
    // public boolean isEmpty()
    // public boolean containsKey(Object key)
    // public boolean containsValue(Object value)
    // public void putAll(Map<? extends K, ? extends V> m)
    // public Set<K> keySet()
    // public Collection<V> values()
    // public Set<Entry<K, V>> entrySet()
    // public boolean equals(Object o)
    // public int hashCode()
    // public String toString()
    // public static void shutdown()

    private TTLCache<String, String> cache;

    @Before
    public void setUp() {
        // default TTL 500 ms, unlimited size, cleanup interval 100 ms (fast for tests)
        cache = new TTLCache<>(500, -1, 100);
    }

    @After
    public void tearDown() {
        // Ensure the shared scheduler is shut down after all tests to avoid thread leakage
        TTLCache.shutdown();
    }

    // -----------------------------------------------------------------------
    // 2. Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testPutAndGet() {
        assertNull(cache.put("a", "alpha"));
        assertEquals("alpha", cache.get("a"));
        assertEquals(1, cache.size());
    }

    @Test
    public void testOverwriteValue() {
        cache.put("k", "v1");
        String old = cache.put("k", "v2");
        assertEquals("v1", old);
        assertEquals("v2", cache.get("k"));
        assertEquals(1, cache.size());
    }

    @Test
    public void testRemove() {
        cache.put("x", "xvalue");
        String removed = cache.remove("x");
        assertEquals("xvalue", removed);
        assertNull(cache.get("x"));
        assertTrue(cache.isEmpty());
    }

    @Test
    public void testClear() {
        cache.put("a", "1");
        cache.put("b", "2");
        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
        assertTrue(cache.keySet().isEmpty());
        assertTrue(cache.values().isEmpty());
    }

    @Test
    public void testContainsKeyAndValue() {
        cache.put("k1", "v1");
        assertTrue(cache.containsKey("k1"));
        assertTrue(cache.containsValue("v1"));
        assertFalse(cache.containsKey("missing"));
        assertFalse(cache.containsValue("missing"));
    }

    @Test
    public void testPutAll() {
        Map<String, String> source = new HashMap<>();
        source.put("one", "1");
        source.put("two", "2");
        cache.putAll(source);
        assertEquals(2, cache.size());
        assertEquals("1", cache.get("one"));
        assertEquals("2", cache.get("two"));
    }

    @Test
    public void testKeySetValuesEntrySet() {
        cache.put("k1", "v1");
        cache.put("k2", "v2");

        Set<String> keys = cache.keySet();
        assertThat(keys, containsInAnyOrder("k1", "k2"));

        Collection<String> values = cache.values();
        assertThat(values, containsInAnyOrder("v1", "v2"));

        Set<Map.Entry<String, String>> entries = cache.entrySet();
        assertEquals(2, entries.size());
        for (Map.Entry<String, String> e : entries) {
            if (e.getKey().equals("k1")) {
                assertEquals("v1", e.getValue());
            } else if (e.getKey().equals("k2")) {
                assertEquals("v2", e.getValue());
            } else {
                fail("Unexpected entry: " + e);
            }
        }
    }

    @Test
    public void testEqualsAndHashCode() {
        TTLCache<String, String> other = new TTLCache<>(500, -1, 100);
        cache.put("a", "1");
        other.put("a", "1");

        assertTrue(cache.equals(other));
        assertTrue(other.equals(cache));
        assertEquals(cache.hashCode(), other.hashCode());

        other.put("b", "2");
        assertFalse(cache.equals(other));
    }

    @Test
    public void testToStringFormat() {
        cache.put("x", "10");
        cache.put("y", "20");
        String s = cache.toString();
        // The exact order is not guaranteed because the underlying map is concurrent,
        // but both pairs must appear.
        assertTrue(s.startsWith("{"));
        assertTrue(s.endsWith("}"));
        assertThat(s, containsString("x=10"));
        assertThat(s, containsString("y=20"));
    }

    @Test
    public void testEntryIteratorRemove() {
        cache.put("a", "1");
        cache.put("b", "2");
        TTLCache<String, String>.EntryIterator it = cache.new EntryIterator();

        while (it.hasNext()) {
            Map.Entry<String, String> e = it.next();
            if ("a".equals(e.getKey())) {
                it.remove(); // remove entry "a"
            }
        }

        assertFalse(cache.containsKey("a"));
        assertTrue(cache.containsKey("b"));
        assertEquals(1, cache.size());
    }

    @Test
    public void testEntrySetClear() {
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        TTLCache<String, String>.EntrySet es = cache.new EntrySet();
        es.clear();
        assertTrue(cache.isEmpty());
    }

    @Test
    public void testShutdownDoesNotThrow() {
        // The shutdown method is static; calling it repeatedly should be safe.
        TTLCache.shutdown();
        TTLCache.shutdown(); // second call must not throw
    }

    // -----------------------------------------------------------------------
    // 3. Edge‑case and exception handling tests
    // -----------------------------------------------------------------------

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsZeroTTL() {
        new TTLCache<>(0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsNegativeTTL() {
        new TTLCache<>(-5);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsTooSmallCleanupInterval() {
        new TTLCache<>(100, -1, 5);
    }

    @Test
    public void testExpiration() throws InterruptedException {
        // TTL = 50 ms, cleanup interval = 20 ms
        TTLCache<String, String> shortCache = new TTLCache<>(50, -1, 20);
        shortCache.put("temp", "value");
        assertEquals("value", shortCache.get("temp"));
        Thread.sleep(80); // exceed TTL
        // get should return null and entry should be removed
        assertNull(shortCache.get("temp"));
        assertFalse(shortCache.containsKey("temp"));
        assertEquals(0, shortCache.size());
    }

    @Test
    public void testLRUEvictionWhenMaxSizeExceeded() {
        // maxSize = 2
        TTLCache<String, String> lruCache = new TTLCache<>(1000, 2, 100);
        lruCache.put("first", "1");
        lruCache.put("second", "2");
        // Access "first" to make it most-recently used
        assertEquals("1", lruCache.get("first"));
        // Insert third entry, should evict "second"
        lruCache.put("third", "3");
        assertTrue(lruCache.containsKey("first"));
        assertTrue(lruCache.containsKey("third"));
        assertFalse(lruCache.containsKey("second"));
        assertEquals(2, lruCache.size());
    }

    @Test
    public void testNullKeyAndNullValueSupport() {
        // The cache implementation uses a null‑safe map, so null keys/values are allowed.
        cache.put(null, "nullKey");
        cache.put("nullValue", null);
        cache.put(null, null); // overwrite with both null

        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));

        assertNull(cache.get(null));
        assertNull(cache.get("nullValue"));
        assertEquals(2, cache.size()); // keys: null, "nullValue"
    }

    @Test
    public void testContainsKeyRemovesExpiredEntry() throws InterruptedException {
        TTLCache<String, String> expCache = new TTLCache<>(30, -1, 10);
        expCache.put("old", "data");
        Thread.sleep(50);
        // containsKey should detect expiration and clean up
        assertFalse(expCache.containsKey("old"));
        assertEquals(0, expCache.size());
    }

    @Test
    public void testContainsValueIgnoresExpiredEntries() throws InterruptedException {
        TTLCache<String, String> expCache = new TTLCache<>(30, -1, 10);
        expCache.put("k", "v");
        Thread.sleep(50);
        // The entry is expired; containsValue should return false
        assertFalse(expCache.containsValue("v"));
        assertEquals(0, expCache.size());
    }

    @Test
    public void testPutWhenLockNotAcquiredDoesNotThrow() {
        // This test simply verifies that put works even if the internal tryLock fails.
        // We cannot force the lock to be held by another thread easily, but the method
        // must not throw an exception under normal circumstances.
        cache.put("a", "1");
        cache.put("b", "2");
        assertEquals(2, cache.size());
    }

    @Test
    public void testGetWhenLockNotAcquiredDoesNotThrow() {
        cache.put("k", "v");
        // As above, we just ensure get works; internal tryLock may or may not succeed.
        assertEquals("v", cache.get("k"));
    }

    @Test
    public void testRemoveEntryViaIteratorAfterConcurrentModification() {
        cache.put("a", "1");
        cache.put("b", "2");
        TTLCache<String, String>.EntryIterator iterator = cache.new EntryIterator();

        // Remove "a" via iterator
        while (iterator.hasNext()) {
            Map.Entry<String, String> e = iterator.next();
            if ("a".equals(e.getKey())) {
                iterator.remove();
            }
        }

        // Now try to remove "b" directly; should succeed without affecting iterator state
        assertEquals("2", cache.remove("b"));
        assertTrue(cache.isEmpty());
    }

    // -----------------------------------------------------------------------
    // 4. Additional sanity checks
    // -----------------------------------------------------------------------

    @Test
    public void testIsEmptyAndSizeConsistency() {
        assertTrue(cache.isEmpty());
        cache.put("x", "y");
        assertFalse(cache.isEmpty());
        assertEquals(1, cache.size());
        cache.remove("x");
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test
    public void testPutAllWithEmptyMap() {
        Map<String, String> empty = Collections.emptyMap();
        cache.putAll(empty);
        assertTrue(cache.isEmpty());
    }

    @Test
    public void testKeySetReflectsCurrentKeys() {
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        Set<String> ks = cache.keySet();
        assertThat(ks, containsInAnyOrder("k1", "k2"));
        cache.remove("k1");
        assertThat(cache.keySet(), contains("k2"));
    }

    @Test
    public void testValuesReflectCurrentValues() {
        cache.put("a", "1");
        cache.put("b", "2");
        Collection<String> vals = cache.values();
        assertThat(vals, containsInAnyOrder("1", "2"));
        cache.remove("a");
        assertThat(cache.values(), contains("2"));
    }
}
