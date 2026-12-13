package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.AfterClass;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class TTLCacheTest {

    /** Helper to create a cache with a short TTL for expiration tests. */
    private TTLCache<String, String> createCache(long ttlMillis, int maxSize) {
        // Use a small cleanup interval so that the background purge runs quickly.
        return new TTLCache<>(ttlMillis, maxSize, 20);
    }

    @AfterClass
    public static void shutdownScheduler() {
        // Ensure the shared scheduler does not keep the JVM alive after tests.
        TTLCache.shutdown();
    }

    @Test
    public void testPutAndGetBasic() {
        TTLCache<String, String> cache = createCache(1000, -1);
        assertNull(cache.put("a", "alpha"));
        assertEquals("alpha", cache.get("a"));
        assertEquals(1, cache.size());
        // put again with same key returns previous value
        assertEquals("alpha", cache.put("a", "beta"));
        assertEquals("beta", cache.get("a"));
        assertEquals(1, cache.size());
    }

    @Test
    public void testExpiration() throws InterruptedException {
        TTLCache<String, String> cache = createCache(50, -1);
        cache.put("k", "v");
        assertEquals("v", cache.get("k"));
        // Wait longer than TTL
        Thread.sleep(120);
        // Entry should be expired; get returns null and entry removed
        assertNull(cache.get("k"));
        assertEquals(0, cache.size());
        assertFalse(cache.containsKey("k"));
    }

    @Test
    public void testContainsKeyAndValueWithExpiration() throws InterruptedException {
        TTLCache<String, String> cache = createCache(30, -1);
        cache.put("x", "y");
        cache.put("p", "q");
        assertTrue(cache.containsKey("x"));
        assertTrue(cache.containsValue("y"));
        // expire one entry
        Thread.sleep(50);
        assertFalse(cache.containsKey("x"));
        // value for expired entry should no longer be reported
        assertFalse(cache.containsValue("y"));
        // still contains the non‑expired entry
        assertTrue(cache.containsKey("p"));
        assertTrue(cache.containsValue("q"));
    }

    @Test
    public void testLRUEvictionWhenMaxSizeExceeded() {
        TTLCache<String, String> cache = createCache(1000, 2);
        cache.put("first", "1");
        cache.put("second", "2");
        // cache is full now; next put should evict the least recently used ("first")
        cache.put("third", "3");
        assertNull(cache.get("first"));
        assertEquals("2", cache.get("second"));
        assertEquals("3", cache.get("third"));
        assertEquals(2, cache.size());
    }

    @Test
    public void testLRUOrderUpdatedOnGet() {
        TTLCache<String, String> cache = createCache(1000, 3);
        cache.put("A", "a");
        cache.put("B", "b");
        cache.put("C", "c");
        // Access B making it most recently used
        assertEquals("b", cache.get("B"));
        // Insert D, causing eviction of the LRU entry (which should be A)
        cache.put("D", "d");
        assertNull(cache.get("A"));
        assertEquals("b", cache.get("B"));
        assertEquals("c", cache.get("C"));
        assertEquals("d", cache.get("D"));
    }

    @Test
    public void testRemove() {
        TTLCache<String, String> cache = createCache(1000, -1);
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        assertEquals("v1", cache.remove("k1"));
        assertNull(cache.get("k1"));
        assertEquals(1, cache.size());
        // Removing non‑existing key returns null
        assertNull(cache.remove("unknown"));
    }

    @Test
    public void testClear() {
        TTLCache<String, String> cache = createCache(1000, -1);
        cache.put("one", "1");
        cache.put("two", "2");
        assertFalse(cache.isEmpty());
        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test
    public void testEntrySetIteratorRemove() {
        TTLCache<String, String> cache = createCache(1000, -1);
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        cache.put("k3", "v3");

        Iterator<Map.Entry<String, String>> it = cache.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, String> entry = it.next();
            if ("k2".equals(entry.getKey())) {
                it.remove(); // remove via iterator
            }
        }

        assertEquals(2, cache.size());
        assertFalse(cache.containsKey("k2"));
        assertTrue(cache.containsKey("k1"));
        assertTrue(cache.containsKey("k3"));
    }

    @Test
    public void testKeySetAndValues() {
        TTLCache<Integer, String> cache = createCache(1000, -1);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        Set<Integer> keys = cache.keySet();
        Collection<String> values = cache.values();

        assertEquals(new HashSet<>(Arrays.asList(1, 2, 3)), keys);
        assertTrue(values.containsAll(Arrays.asList("one", "two", "three")));
        assertEquals(3, values.size());
    }

    @Test
    public void testEqualsAndHashCodeAgainstStandardMap() {
        TTLCache<String, Integer> cache = createCache(1000, -1);
        cache.put("a", 1);
        cache.put("b", 2);

        Map<String, Integer> reference = new HashMap<>();
        reference.put("a", 1);
        reference.put("b", 2);

        assertTrue(cache.equals(reference));
        assertTrue(reference.equals(cache)); // HashMap's equals works both ways
        assertEquals(cache.hashCode(), reference.hashCode());

        // Change cache content and verify inequality
        cache.put("c", 3);
        assertFalse(cache.equals(reference));
    }

    @Test
    public void testToStringFormat() {
        TTLCache<String, String> cache = createCache(1000, -1);
        cache.put("x", "1");
        cache.put("y", "2");
        cache.put("z", "3");
        // Access y to move it to the tail (most recent)
        cache.get("y");

        String s = cache.toString();
        // Expected order: x (oldest), z, y (most recent)
        assertEquals("{x=1, z=3, y=2}", s);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsZeroTTL() {
        new TTLCache<>(0, -1, 100);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsTooSmallCleanupInterval() {
        new TTLCache<>(100, -1, 5);
    }

    @Test
    public void testPutAll() {
        TTLCache<String, String> cache = createCache(1000, -1);
        Map<String, String> source = new HashMap<>();
        source.put("k1", "v1");
        source.put("k2", "v2");
        cache.putAll(source);
        assertEquals(2, cache.size());
        assertEquals("v1", cache.get("k1"));
        assertEquals("v2", cache.get("k2"));
    }
}
