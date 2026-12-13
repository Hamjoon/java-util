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

public class TTLCacheTest {

    private static final long SHORT_TTL = 50L;          // 50 ms TTL for expiration tests
    private static final long CLEANUP_INTERVAL = 20L;  // short cleanup interval to speed up background purge

    @AfterClass
    public static void shutdownScheduler() {
        // Ensure the shared scheduler is terminated after all tests
        TTLCache.shutdown();
    }

    @Before
    public void clearInterruptedStatus() {
        // In case a previous test left the thread interrupted, clear it.
        Thread.interrupted();
    }

    /*** Constructor validation ***/
    @Test(expected = IllegalArgumentException.class)
    public void testConstructorZeroTtl() {
        new TTLCache<>(0L);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorNegativeCleanup() {
        new TTLCache<>(100L, -1, 5L);
    }

    @Test
    public void testConstructorDefaults() {
        TTLCache<String, String> cache = new TTLCache<>(1000L);
        assertEquals(0, cache.size());
        assertTrue(cache.isEmpty());
    }

    /*** Basic put / get ***/
    @Test
    public void testPutAndGet() {
        TTLCache<String, Integer> cache = new TTLCache<>(1000L);
        assertNull(cache.put("a", 1));
        assertEquals(Integer.valueOf(1), cache.get("a"));
        // Overwrite existing key
        assertEquals(Integer.valueOf(1), cache.put("a", 2));
        assertEquals(Integer.valueOf(2), cache.get("a"));
    }

    /*** Expiration handling ***/
    @Test
    public void testEntryExpires() throws InterruptedException {
        TTLCache<String, String> cache = new TTLCache<>(SHORT_TTL, -1, CLEANUP_INTERVAL);
        cache.put("key", "value");
        assertEquals("value", cache.get("key"));
        // Wait longer than TTL
        Thread.sleep(SHORT_TTL + 30);
        // get should return null and entry removed
        assertNull(cache.get("key"));
        assertFalse(cache.containsKey("key"));
        assertEquals(0, cache.size());
    }

    /*** LRU eviction when maxSize is set ***/
    @Test
    public void testLruEviction() {
        TTLCache<Integer, String> cache = new TTLCache<>(5000L, 2); // maxSize = 2
        cache.put(1, "one");
        cache.put(2, "two");
        // Access key 1 to make it most-recently used
        assertEquals("one", cache.get(1));
        // Insert third entry, should evict least-recently used (key 2)
        cache.put(3, "three");

        assertEquals(2, cache.size());
        assertTrue(cache.containsKey(1));
        assertTrue(cache.containsKey(3));
        assertFalse(cache.containsKey(2));
    }

    /*** remove method ***/
    @Test
    public void testRemove() {
        TTLCache<String, String> cache = new TTLCache<>(1000L);
        cache.put("x", "X");
        cache.put("y", "Y");
        assertEquals("X", cache.remove("x"));
        assertNull(cache.get("x"));
        assertEquals(1, cache.size());
        assertNull(cache.remove("nonexistent"));
    }

    /*** clear method ***/
    @Test
    public void testClear() {
        TTLCache<Integer, Integer> cache = new TTLCache<>(1000L);
        cache.put(1, 10);
        cache.put(2, 20);
        assertFalse(cache.isEmpty());
        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    /*** containsKey / containsValue ***/
    @Test
    public void testContains() {
        TTLCache<String, String> cache = new TTLCache<>(1000L);
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        assertTrue(cache.containsKey("k1"));
        assertFalse(cache.containsKey("missing"));
        assertTrue(cache.containsValue("v2"));
        assertFalse(cache.containsValue("absent"));
    }

    /*** putAll ***/
    @Test
    public void testPutAll() {
        TTLCache<String, Integer> cache = new TTLCache<>(1000L);
        Map<String, Integer> source = new HashMap<>();
        source.put("a", 1);
        source.put("b", 2);
        cache.putAll(source);
        assertEquals(2, cache.size());
        assertEquals(Integer.valueOf(1), cache.get("a"));
        assertEquals(Integer.valueOf(2), cache.get("b"));
    }

    /*** keySet, values, entrySet iteration and removal ***/
    @Test
    public void testCollectionsViews() {
        TTLCache<String, String> cache = new TTLCache<>(1000L);
        cache.put("k1", "v1");
        cache.put("k2", "v2");

        Set<String> keys = cache.keySet();
        assertTrue(keys.contains("k1"));
        assertTrue(keys.contains("k2"));
        assertEquals(2, keys.size());

        assertTrue(cache.values().contains("v1"));
        assertTrue(cache.values().contains("v2"));
        assertEquals(2, cache.values().size());

        // entrySet iterator removal
        Iterator<Map.Entry<String, String>> it = cache.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, String> e = it.next();
            if ("k1".equals(e.getKey())) {
                it.remove(); // should remove from cache as well
            }
        }
        assertFalse(cache.containsKey("k1"));
        assertEquals(1, cache.size());
    }

    /*** equals and hashCode consistency ***/
    @Test
    public void testEqualsAndHashCode() {
        TTLCache<String, String> cache1 = new TTLCache<>(1000L);
        TTLCache<String, String> cache2 = new TTLCache<>(1000L);

        cache1.put("a", "A");
        cache1.put("b", "B");

        cache2.put("b", "B");
        cache2.put("a", "A");

        assertTrue(cache1.equals(cache2));
        assertTrue(cache2.equals(cache1));
        assertEquals(cache1.hashCode(), cache2.hashCode());

        // Different content
        cache2.put("c", "C");
        assertFalse(cache1.equals(cache2));
    }

    /*** toString format ***/
    @Test
    public void testToString() {
        TTLCache<String, Integer> cache = new TTLCache<>(1000L);
        cache.put("one", 1);
        cache.put("two", 2);
        String s = cache.toString();
        // Order is based on LRU list; after two puts, "one" is LRU, "two" is MRU
        // Accept either order but ensure both pairs appear correctly
        assertTrue(s.startsWith("{"));
        assertTrue(s.endsWith("}"));
        assertTrue(s.contains("one=1"));
        assertTrue(s.contains("two=2"));
        // Simple sanity check for comma separation when more than one entry
        assertTrue(s.contains(","));
    }

    /*** behavior when TTL expires after get (removal path) ***/
    @Test
    public void testGetTriggersExpirationRemoval() throws InterruptedException {
        TTLCache<String, String> cache = new TTLCache<>(SHORT_TTL, -1, CLEANUP_INTERVAL);
        cache.put("temp", "value");
        Thread.sleep(SHORT_TTL + 30);
        // get should notice expiry and remove entry
        assertNull(cache.get("temp"));
        assertEquals(0, cache.size());
    }

    /*** ensure that lock contention does not break LRU updates ***/
    @Test
    public void testLruUpdateWhenLockUnavailable() {
        // This test forces the lock.tryLock() to fail by holding the lock in the test thread.
        TTLCache<Integer, String> cache = new TTLCache<>(5000L, 3);
        // Acquire lock manually
        cache.lock.lock();
        try {
            cache.put(1, "one"); // lock not acquired inside put, LRU list not updated (but entry still inserted)
            cache.put(2, "two");
            cache.put(3, "three");
            // Release lock while entries exist
        } finally {
            cache.lock.unlock();
        }
        // All entries should be present despite the lock being unavailable during puts
        assertTrue(cache.containsKey(1));
        assertTrue(cache.containsKey(2));
        assertTrue(cache.containsKey(3));
        assertEquals(3, cache.size());
    }

    /*** equals with non-map object ***/
    @Test
    public void testEqualsWithNonMap() {
        TTLCache<String, String> cache = new TTLCache<>(1000L);
        cache.put("k", "v");
        assertFalse(cache.equals("not a map"));
        assertFalse(cache.equals(null));
    }

    /*** verify that entrySet size reflects cache size ***/
    @Test
    public void testEntrySetSize() {
        TTLCache<String, Integer> cache = new TTLCache<>(1000L);
        cache.put("a", 1);
        cache.put("b", 2);
        assertEquals(2, cache.entrySet().size());
        cache.remove("a");
        assertEquals(1, cache.entrySet().size());
    }

    /*** verify that clear on entrySet clears the cache ***/
    @Test
    public void testEntrySetClear() {
        TTLCache<String, String> cache = new TTLCache<>(1000L);
        cache.put("x", "X");
        cache.put("y", "Y");
        cache.entrySet().clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }
}
