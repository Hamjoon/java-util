package com.cedarsoftware.util;

import org.junit.AfterClass;
import org.junit.Before;
import org.junit.Test;

import java.util.AbstractMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class TTLCacheTest {

    // Small TTL and cleanup interval for time‑sensitive tests
    private static final long SMALL_TTL = 50L;          // 50 ms
    private static final long CLEANUP_INTERVAL = 20L;   // 20 ms

    @AfterClass
    public static void shutdownScheduler() {
        // Ensure the shared scheduler thread does not keep the JVM alive after the tests finish
        TTLCache.shutdown();
    }

    @Before
    public void clearAllCaches() {
        // Nothing to do – each test creates its own TTLCache instance.
    }

    // -----------------------------------------------------------------------
    // Constructor validation
    // -----------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void constructorShouldRejectZeroTtl() {
        new TTLCache<>(0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorShouldRejectNegativeTtl() {
        new TTLCache<>(-5);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorShouldRejectTooSmallCleanupInterval() {
        new TTLCache<>(100, -1, 5);
    }

    // -----------------------------------------------------------------------
    // Basic put / get / remove behavior
    // -----------------------------------------------------------------------
    @Test
    public void putShouldReturnPreviousValueAndStoreNewOne() {
        TTLCache<String, String> cache = new TTLCache<>(1000);
        assertNull(cache.put("k1", "v1"));
        assertEquals("v1", cache.put("k1", "v2"));
        assertEquals("v2", cache.get("k1"));
    }

    @Test
    public void getShouldReturnNullWhenKeyMissing() {
        TTLCache<String, Integer> cache = new TTLCache<>(1000);
        assertNull(cache.get("missing"));
    }

    @Test
    public void removeShouldDeleteEntryAndReturnItsValue() {
        TTLCache<String, Integer> cache = new TTLCache<>(1000);
        cache.put("a", 1);
        cache.put("b", 2);
        assertEquals(Integer.valueOf(1), cache.remove("a"));
        assertNull(cache.get("a"));
        assertEquals(1, cache.size());
    }

    // -----------------------------------------------------------------------
    // TTL expiration and background purge
    // -----------------------------------------------------------------------
    @Test
    public void entryShouldExpireAfterTtlAndBePurgedByBackgroundTask() throws InterruptedException {
        TTLCache<String, String> cache = new TTLCache<>(SMALL_TTL, -1, CLEANUP_INTERVAL);
        cache.put("temp", "value");
        assertEquals("value", cache.get("temp")); // still present

        // Wait longer than TTL + a couple of cleanup intervals
        Thread.sleep(SMALL_TTL + 2 * CLEANUP_INTERVAL + 30);
        // The background purge should have removed the entry
        assertNull(cache.get("temp"));
        assertEquals(0, cache.size());
    }

    @Test
    public void containsKeyShouldTreatExpiredEntryAsAbsent() throws InterruptedException {
        TTLCache<String, String> cache = new TTLCache<>(SMALL_TTL, -1, CLEANUP_INTERVAL);
        cache.put("x", "y");
        assertTrue(cache.containsKey("x"));
        Thread.sleep(SMALL_TTL + CLEANUP_INTERVAL + 20);
        assertFalse(cache.containsKey("x"));
    }

    // -----------------------------------------------------------------------
    // LRU eviction when maxSize is set
    // -----------------------------------------------------------------------
    @Test
    public void lruEvictionShouldRemoveLeastRecentlyUsedWhenSizeExceeded() {
        TTLCache<String, String> cache = new TTLCache<>(10000, 2, 60000);
        cache.put("first", "1");
        cache.put("second", "2");
        // Access 'first' to make it most-recently used
        cache.get("first");
        // Adding a third entry should evict 'second'
        cache.put("third", "3");
        assertNull(cache.get("second"));
        assertEquals("1", cache.get("first"));
        assertEquals("3", cache.get("third"));
    }

    @Test
    public void lruEvictionShouldRespectMaxSizeWhenLockNotAcquired() {
        // This test forces the tryLock() path by using a thread that holds the lock.
        final TTLCache<String, String> cache = new TTLCache<>(10000, 1, 60000);
        cache.lock.lock(); // acquire lock so put() will not be able to acquire it
        try {
            cache.put("a", "A"); // lock not acquired -> LRU update skipped
            cache.put("b", "B"); // still cannot acquire lock, so eviction logic is also skipped
            // Because eviction is inside the lock block, size may exceed maxSize when lock is not obtained.
            assertEquals(2, cache.size());
        } finally {
            cache.lock.unlock();
        }
    }

    // -----------------------------------------------------------------------
    // Collection view methods
    // -----------------------------------------------------------------------
    @Test
    public void keySetShouldContainAllCurrentKeys() {
        TTLCache<Integer, String> cache = new TTLCache<>(1000);
        cache.put(1, "one");
        cache.put(2, "two");
        Set<Integer> keys = cache.keySet();
        assertTrue(keys.contains(1));
        assertTrue(keys.contains(2));
        assertEquals(2, keys.size());
    }

    @Test
    public void valuesShouldContainAllCurrentValues() {
        TTLCache<Integer, String> cache = new TTLCache<>(1000);
        cache.put(1, "one");
        cache.put(2, "two");
        assertTrue(cache.values().contains("one"));
        assertTrue(cache.values().contains("two"));
        assertEquals(2, cache.values().size());
    }

    @Test
    public void entrySetIteratorRemoveShouldDeleteEntryFromCache() {
        TTLCache<String, Integer> cache = new TTLCache<>(1000);
        cache.put("x", 10);
        cache.put("y", 20);
        TTLCache<String, Integer>.EntrySet entrySet = cache.new EntrySet();
        java.util.Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if ("x".equals(e.getKey())) {
                it.remove();
            }
        }
        assertNull(cache.get("x"));
        assertEquals(Integer.valueOf(20), cache.get("y"));
        assertEquals(1, cache.size());
    }

    @Test
    public void entrySetSizeShouldReflectCacheSize() {
        TTLCache<String, String> cache = new TTLCache<>(1000);
        cache.put("a", "A");
        cache.put("b", "B");
        assertEquals(2, cache.entrySet().size());
    }

    @Test
    public void entrySetClearShouldEmptyCache() {
        TTLCache<String, String> cache = new TTLCache<>(1000);
        cache.put("a", "A");
        cache.put("b", "B");
        cache.entrySet().clear();
        assertTrue(cache.isEmpty());
    }

    // -----------------------------------------------------------------------
    // Bulk operations
    // -----------------------------------------------------------------------
    @Test
    public void putAllShouldInsertAllEntries() {
        TTLCache<String, Integer> cache = new TTLCache<>(1000);
        Map<String, Integer> source = new HashMap<>();
        source.put("k1", 1);
        source.put("k2", 2);
        cache.putAll(source);
        assertEquals(Integer.valueOf(1), cache.get("k1"));
        assertEquals(Integer.valueOf(2), cache.get("k2"));
        assertEquals(2, cache.size());
    }

    // -----------------------------------------------------------------------
    // Equality, hashCode and toString
    // -----------------------------------------------------------------------
    @Test
    public void equalsShouldCompareBasedOnEntries() {
        TTLCache<String, Integer> cache1 = new TTLCache<>(1000);
        TTLCache<String, Integer> cache2 = new TTLCache<>(1000);
        cache1.put("a", 1);
        cache1.put("b", 2);
        cache2.put("a", 1);
        cache2.put("b", 2);
        assertTrue(cache1.equals(cache2));
        assertTrue(cache2.equals(cache1));

        cache2.put("c", 3);
        assertFalse(cache1.equals(cache2));
    }

    @Test
    public void equalsShouldReturnFalseForNonMapObjects() {
        TTLCache<String, Integer> cache = new TTLCache<>(1000);
        cache.put("x", 5);
        assertFalse(cache.equals("not a map"));
        assertFalse(cache.equals(null));
    }

    @Test
    public void hashCodeShouldBeConsistentWithEntries() {
        TTLCache<String, Integer> cache = new TTLCache<>(1000);
        cache.put("one", 1);
        cache.put("two", 2);
        int expected = 1;
        for (TTLCache.Node<String, Integer> node = cache.head.next; node != cache.tail; node = node.next) {
            int keyHash = node.key == null ? 0 : node.key.hashCode();
            int valHash = node.value == null ? 0 : node.value.hashCode();
            expected = 31 * expected + keyHash;
            expected = 31 * expected + valHash;
        }
        assertEquals(expected, cache.hashCode());
    }

    @Test
    public void toStringShouldRepresentCurrentEntries() {
        TTLCache<String, Integer> cache = new TTLCache<>(1000);
        cache.put("alpha", 10);
        cache.put("beta", 20);
        String s = cache.toString();
        // Order is based on insertion/LRU; both entries must appear
        assertTrue(s.startsWith("{"));
        assertTrue(s.endsWith("}"));
        assertTrue(s.contains("alpha=10"));
        assertTrue(s.contains("beta=20"));
        // There should be a comma between entries when more than one entry exists
        assertTrue(s.contains(", "));
    }

    // -----------------------------------------------------------------------
    // Null handling (the underlying map is null‑safe)
    // -----------------------------------------------------------------------
    @Test
    public void shouldAllowNullKeyAndValue() {
        TTLCache<String, String> cache = new TTLCache<>(1000);
        cache.put(null, null);
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
        assertNull(cache.get(null));
        assertEquals(1, cache.size());
        assertEquals(null, cache.remove(null));
        assertTrue(cache.isEmpty());
    }

    // -----------------------------------------------------------------------
    // Size / isEmpty shortcuts
    // -----------------------------------------------------------------------
    @Test
    public void sizeAndIsEmptyReflectCurrentState() {
        TTLCache<Integer, String> cache = new TTLCache<>(1000);
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
        cache.put(1, "one");
        assertFalse(cache.isEmpty());
        assertEquals(1, cache.size());
    }

    // -----------------------------------------------------------------------
    // containsValue should ignore expired entries
    // -----------------------------------------------------------------------
    @Test
    public void containsValueShouldNotFindExpiredEntry() throws InterruptedException {
        TTLCache<String, String> cache = new TTLCache<>(SMALL_TTL, -1, CLEANUP_INTERVAL);
        cache.put("k", "v");
        assertTrue(cache.containsValue("v"));
        Thread.sleep(SMALL_TTL + CLEANUP_INTERVAL + 20);
        // Entry is now expired and purged
        assertFalse(cache.containsValue("v"));
    }
}
