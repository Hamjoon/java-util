package com.cedarsoftware.util;

import org.junit.AfterClass;
import org.junit.Before;
import org.junit.Test;

import java.util.AbstractMap;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TTLCacheTest {

    // Use a short TTL and cleanup interval so tests run quickly
    private static final long TTL_MS = 50L;
    private static final long CLEANUP_MS = 20L;

    @AfterClass
    public static void shutdownScheduler() {
        // Ensure the shared scheduler is shut down after all tests
        TTLCache.shutdown();
    }

    @Before
    public void clearThreadInterruptFlag() {
        // The background scheduler may interrupt threads; clear the flag before each test
        Thread.interrupted();
    }

    @Test
    public void testPutAndGet() {
        TTLCache<String, String> cache = new TTLCache<>(TTL_MS, -1, CLEANUP_MS);
        assertNull(cache.put("a", "alpha"));
        assertEquals("alpha", cache.get("a"));
        assertEquals(1, cache.size());
    }

    @Test
    public void testPutReturnsPreviousValue() {
        TTLCache<Integer, String> cache = new TTLCache<>(TTL_MS, -1, CLEANUP_MS);
        cache.put(1, "one");
        assertEquals("one", cache.put(1, "uno"));
        assertEquals("uno", cache.get(1));
    }

    @Test
    public void testExpirationViaGet() throws InterruptedException {
        TTLCache<String, String> cache = new TTLCache<>(TTL_MS, -1, CLEANUP_MS);
        cache.put("key", "value");
        Thread.sleep(TTL_MS + 10);
        assertNull("Entry should have expired", cache.get("key"));
        assertEquals(0, cache.size());
    }

    @Test
    public void testContainsKeyExpires() throws InterruptedException {
        TTLCache<String, String> cache = new TTLCache<>(TTL_MS, -1, CLEANUP_MS);
        cache.put("k", "v");
        Thread.sleep(TTL_MS + 10);
        assertFalse(cache.containsKey("k"));
        assertEquals(0, cache.size());
    }

    @Test
    public void testContainsValue() {
        TTLCache<String, String> cache = new TTLCache<>(TTL_MS, -1, CLEANUP_MS);
        cache.put("x", "y");
        assertTrue(cache.containsValue("y"));
        assertFalse(cache.containsValue("z"));
    }

    @Test
    public void testRemove() {
        TTLCache<String, String> cache = new TTLCache<>(TTL_MS, -1, CLEANUP_MS);
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        assertEquals("v1", cache.remove("k1"));
        assertNull(cache.get("k1"));
        assertEquals(1, cache.size());
        assertNull(cache.remove("nonexistent"));
    }

    @Test
    public void testClear() {
        TTLCache<String, String> cache = new TTLCache<>(TTL_MS, -1, CLEANUP_MS);
        cache.put("a", "1");
        cache.put("b", "2");
        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test
    public void testKeySetAndValues() {
        TTLCache<String, Integer> cache = new TTLCache<>(TTL_MS, -1, CLEANUP_MS);
        cache.put("one", 1);
        cache.put("two", 2);
        Set<String> keys = cache.keySet();
        assertThat(keys, containsInAnyOrder("one", "two"));
        assertThat(cache.values(), containsInAnyOrder(1, 2));
    }

    @Test
    public void testEntrySetIteratorAndRemove() {
        TTLCache<String, String> cache = new TTLCache<>(TTL_MS, -1, CLEANUP_MS);
        cache.put("a", "A");
        cache.put("b", "B");
        Iterator<Map.Entry<String, String>> it = cache.entrySet().iterator();
        assertTrue(it.hasNext());
        Map.Entry<String, String> entry = it.next();
        assertNotNull(entry);
        // Remove via iterator
        it.remove();
        // The removed entry should no longer be present
        assertEquals(1, cache.size());
        assertFalse(cache.containsKey(entry.getKey()));
    }

    @Test
    public void testPutAll() {
        TTLCache<String, String> cache = new TTLCache<>(TTL_MS, -1, CLEANUP_MS);
        Map<String, String> source = new HashMap<>();
        source.put("x", "X");
        source.put("y", "Y");
        cache.putAll(source);
        assertEquals(2, cache.size());
        assertEquals("X", cache.get("x"));
        assertEquals("Y", cache.get("y"));
    }

    @Test
    public void testLRUEviction() {
        // maxSize = 2
        TTLCache<String, String> cache = new TTLCache<>(TTL_MS * 10, 2, CLEANUP_MS);
        cache.put("first", "1");
        cache.put("second", "2");
        // Access "first" to make it MRU
        assertEquals("1", cache.get("first"));
        // Insert third entry, should evict "second" (the LRU)
        cache.put("third", "3");
        assertNull("second should be evicted", cache.get("second"));
        assertEquals("1", cache.get("first"));
        assertEquals("3", cache.get("third"));
        assertEquals(2, cache.size());
    }

    @Test
    public void testEqualsAndHashCode() {
        TTLCache<String, Integer> cache1 = new TTLCache<>(TTL_MS, -1, CLEANUP_MS);
        TTLCache<String, Integer> cache2 = new TTLCache<>(TTL_MS, -1, CLEANUP_MS);
        cache1.put("a", 1);
        cache1.put("b", 2);
        cache2.put("a", 1);
        cache2.put("b", 2);
        assertTrue(cache1.equals(cache2));
        assertEquals(cache1.hashCode(), cache2.hashCode());

        cache2.put("c", 3);
        assertFalse(cache1.equals(cache2));
    }

    @Test
    public void testToStringFormat() {
        TTLCache<String, String> cache = new TTLCache<>(TTL_MS, -1, CLEANUP_MS);
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        String s = cache.toString();
        // The string must start with '{' and end with '}'
        assertTrue(s.startsWith("{"));
        assertTrue(s.endsWith("}"));
        // Contains both entries (order not guaranteed)
        assertThat(s, allOf(containsString("k1=v1"), containsString("k2=v2")));
    }

    @Test
    public void testAutomaticPurgeTaskRemovesExpiredEntries() throws InterruptedException {
        // Very short TTL and cleanup interval
        TTLCache<String, String> cache = new TTLCache<>(30L, -1, 15L);
        cache.put("temp", "value");
        assertEquals(1, cache.size());
        // Wait longer than TTL + cleanup interval to allow background purge to run
        Thread.sleep(80L);
        // The entry should have been removed automatically
        assertEquals(0, cache.size());
        assertNull(cache.get("temp"));
    }

    @Test
    public void testEntrySetClear() {
        TTLCache<String, String> cache = new TTLCache<>(TTL_MS, -1, CLEANUP_MS);
        cache.put("x", "X");
        cache.put("y", "Y");
        cache.entrySet().clear();
        assertTrue(cache.isEmpty());
    }

    @Test
    public void testEntrySetSizeReflectsCacheSize() {
        TTLCache<String, Integer> cache = new TTLCache<>(TTL_MS, -1, CLEANUP_MS);
        cache.put("a", 1);
        cache.put("b", 2);
        assertEquals(2, cache.entrySet().size());
    }

    @Test
    public void testHashCodeConsistencyAfterAccess() {
        TTLCache<String, String> cache = new TTLCache<>(TTL_MS * 5, -1, CLEANUP_MS);
        cache.put("k", "v");
        int initialHash = cache.hashCode();
        // Access the entry (moves it to tail)
        cache.get("k");
        int afterAccessHash = cache.hashCode();
        assertEquals(initialHash, afterAccessHash);
    }

    @Test
    public void testPutWithLockNotAcquiredDoesNotThrow() {
        // This test ensures that the tryLock branch does not cause any exception.
        // We cannot directly control lock acquisition, but we can invoke put repeatedly.
        TTLCache<String, String> cache = new TTLCache<>(TTL_MS, -1, CLEANUP_MS);
        for (int i = 0; i < 100; i++) {
            cache.put("key" + i, "value" + i);
        }
        assertEquals(100, cache.size());
    }

    @Test
    public void testMoveToTailOnGetWhenLockAcquired() {
        // Validate that a get moves the node to the tail (most recently used)
        TTLCache<String, String> cache = new TTLCache<>(TTL_MS * 10, -1, CLEANUP_MS);
        cache.put("first", "1");
        cache.put("second", "2");
        // Access "first" to move it to tail
        cache.get("first");
        // Insert a new entry with maxSize = 2 to force eviction of LRU
        TTLCache<String, String> lruCache = new TTLCache<>(TTL_MS * 10, 2, CLEANUP_MS);
        lruCache.putAll(cache);
        // Now "second" should be evicted because "first" was most recently used
        assertNull(lruCache.get("second"));
        assertEquals("1", lruCache.get("first"));
    }

    @Test
    public void testEntryIteratorRemoveMultipleTimes() {
        TTLCache<String, Integer> cache = new TTLCache<>(TTL_MS, -1, CLEANUP_MS);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);
        Iterator<Map.Entry<String, Integer>> it = cache.entrySet().iterator();
        while (it.hasNext()) {
            it.next();
            it.remove();
        }
        assertTrue(cache.isEmpty());
    }
}
