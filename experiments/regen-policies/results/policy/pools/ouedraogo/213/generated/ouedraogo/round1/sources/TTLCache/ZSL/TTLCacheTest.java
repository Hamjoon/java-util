package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TTLCacheTest {

    /** Shut down the shared scheduler after all tests to avoid thread‑leak warnings. */
    @AfterClass
    public static void shutdownScheduler() {
        TTLCache.shutdown();
    }

    /** Helper that creates a cache with a very short TTL and cleanup interval. */
    private TTLCache<String, String> createShortLivedCache(long ttlMillis, int maxSize) {
        // cleanup interval is set to 20 ms – short enough for the test to run quickly
        return new TTLCache<>(ttlMillis, maxSize, 20);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsZeroTtl() {
        new TTLCache<>(0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsNegativeCleanup() {
        new TTLCache<>(1000, -1, 5);
    }

    @Test
    public void putAndGetBasicBehaviour() {
        TTLCache<String, String> cache = new TTLCache<>(1000);
        assertNull(cache.put("a", "alpha"));
        assertEquals("alpha", cache.get("a"));
        assertEquals(1, cache.size());

        // replace existing key
        assertEquals("alpha", cache.put("a", "beta"));
        assertEquals("beta", cache.get("a"));
        assertEquals(1, cache.size());
    }

    @Test
    public void getRemovesExpiredEntry() throws InterruptedException {
        TTLCache<String, String> cache = createShortLivedCache(30, -1);
        cache.put("key", "value");

        // entry should be present immediately
        assertEquals("value", cache.get("key"));
        assertTrue(cache.containsKey("key"));

        // wait for the TTL to expire
        Thread.sleep(50);
        // get should notice expiry and remove it
        assertNull(cache.get("key"));
        assertFalse(cache.containsKey("key"));
        assertEquals(0, cache.size());
    }

    @Test
    public void purgeTaskRemovesExpiredEntriesAutomatically() throws InterruptedException {
        // ttl 30 ms, cleanup interval 20 ms – the background task will run at least once
        TTLCache<String, String> cache = createShortLivedCache(30, -1);
        cache.put("x", "1");
        cache.put("y", "2");

        // ensure entries are there initially
        assertEquals(2, cache.size());

        // wait longer than both ttl and cleanup interval
        Thread.sleep(80);

        // background purge should have removed both entries
        assertEquals(0, cache.size());
        assertNull(cache.get("x"));
        assertNull(cache.get("y"));
    }

    @Test
    public void lruEvictionRespectsMaxSize() {
        TTLCache<String, String> cache = new TTLCache<>(10000, 2); // ttl long enough, maxSize = 2
        cache.put("first", "1");
        cache.put("second", "2");
        // at this point cache is full
        assertEquals(2, cache.size());

        // access "first" to make it most-recently used
        assertEquals("1", cache.get("first"));

        // inserting third entry should evict "second" (the LRU)
        cache.put("third", "3");
        assertEquals(2, cache.size());
        assertTrue(cache.containsKey("first"));
        assertTrue(cache.containsKey("third"));
        assertFalse(cache.containsKey("second"));
    }

    @Test
    public void removeAndClearBehaviour() {
        TTLCache<String, Integer> cache = new TTLCache<>(5000);
        cache.put("one", 1);
        cache.put("two", 2);
        assertEquals(Integer.valueOf(1), cache.remove("one"));
        assertFalse(cache.containsKey("one"));
        assertEquals(1, cache.size());

        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test
    public void containsKeyAndContainsValue() {
        TTLCache<String, String> cache = new TTLCache<>(1000);
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        assertTrue(cache.containsKey("k1"));
        assertTrue(cache.containsValue("v2"));
        assertFalse(cache.containsKey("k3"));
        assertFalse(cache.containsValue("v3"));
    }

    @Test
    public void putAllCopiesAllEntries() {
        Map<String, String> source = new HashMap<>();
        source.put("a", "A");
        source.put("b", "B");
        source.put("c", "C");

        TTLCache<String, String> cache = new TTLCache<>(1000);
        cache.putAll(source);

        assertEquals(3, cache.size());
        assertTrue(cache.containsKey("a"));
        assertEquals("B", cache.get("b"));
    }

    @Test
    public void keySetAndValuesReflectCurrentState() {
        TTLCache<String, Integer> cache = new TTLCache<>(1000);
        cache.put("x", 10);
        cache.put("y", 20);
        cache.put("z", 30);

        Set<String> keys = cache.keySet();
        Collection<Integer> values = cache.values();

        assertThat(keys, containsInAnyOrder("x", "y", "z"));
        assertThat(values, containsInAnyOrder(10, 20, 30));

        // remove an entry and verify the views shrink accordingly
        cache.remove("y");
        assertThat(cache.keySet(), containsInAnyOrder("x", "z"));
        assertThat(cache.values(), containsInAnyOrder(10, 30));
    }

    @Test
    public void entrySetIterationAndRemoval() {
        TTLCache<String, String> cache = new TTLCache<>(1000);
        cache.put("a", "A");
        cache.put("b", "B");
        cache.put("c", "C");

        Set<Map.Entry<String, String>> entrySet = cache.entrySet();
        assertEquals(3, entrySet.size());

        Iterator<Map.Entry<String, String>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, String> e = it.next();
            if ("b".equals(e.getKey())) {
                it.remove(); // remove via iterator
            }
        }

        assertEquals(2, cache.size());
        assertFalse(cache.containsKey("b"));
        assertTrue(cache.containsKey("a"));
        assertTrue(cache.containsKey("c"));
    }

    @Test
    public void equalsAndHashCodeConsistentBetweenCaches() {
        TTLCache<String, Integer> c1 = new TTLCache<>(1000);
        TTLCache<String, Integer> c2 = new TTLCache<>(1000);

        c1.put("one", 1);
        c1.put("two", 2);
        c2.put("one", 1);
        c2.put("two", 2);

        assertTrue(c1.equals(c2));
        assertTrue(c2.equals(c1));
        assertEquals(c1.hashCode(), c2.hashCode());

        // change one cache
        c2.put("three", 3);
        assertFalse(c1.equals(c2));
        assertNotEquals(c1.hashCode(), c2.hashCode());
    }

    @Test
    public void equalsWorksAgainstStandardMap() {
        TTLCache<String, String> cache = new TTLCache<>(1000);
        cache.put("k", "v");

        Map<String, String> map = new HashMap<>();
        map.put("k", "v");

        assertTrue(cache.equals(map));
        assertTrue(map.equals(cache));
    }

    @Test
    public void toStringShowsAllEntries() {
        TTLCache<String, Integer> cache = new TTLCache<>(1000);
        cache.put("a", 1);
        cache.put("b", 2);

        String s = cache.toString();
        // The order is insertion order (or LRU order after accesses). Both entries must appear.
        assertThat(s, startsWith("{"));
        assertThat(s, endsWith("}"));
        assertThat(s, anyOf(containsString("a=1"), containsString("b=2")));
        assertThat(s, anyOf(containsString("a=1"), containsString("b=2")));
        // there should be a comma when more than one entry
        assertTrue(s.contains(","));
    }

    @Test
    public void sizeAndIsEmptyReflectContent() {
        TTLCache<String, String> cache = new TTLCache<>(1000);
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());

        cache.put("x", "X");
        assertFalse(cache.isEmpty());
        assertEquals(1, cache.size());

        cache.remove("x");
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test
    public void entrySetClearEmptiesCache() {
        TTLCache<String, String> cache = new TTLCache<>(1000);
        cache.put("a", "A");
        cache.put("b", "B");
        assertEquals(2, cache.size());

        cache.entrySet().clear();
        assertEquals(0, cache.size());
        assertTrue(cache.isEmpty());
    }

    @Test
    public void concurrentAccessDoesNotThrow() throws InterruptedException {
        final TTLCache<Integer, Integer> cache = new TTLCache<>(200);
        // Populate cache
        for (int i = 0; i < 50; i++) {
            cache.put(i, i);
        }

        // Launch a few threads that read and write concurrently
        Thread writer = new Thread(() -> {
            for (int i = 0; i < 100; i++) {
                cache.put(i, i * 2);
                try {
                    Thread.sleep(1);
                } catch (InterruptedException ignored) {}
            }
        });

        Thread reader = new Thread(() -> {
            for (int i = 0; i < 100; i++) {
                cache.get(i);
                try {
                    Thread.sleep(1);
                } catch (InterruptedException ignored) {}
            }
        });

        writer.start();
        reader.start();

        writer.join();
        reader.join();

        // After waiting for TTL expiration, cache should eventually become empty
        Thread.sleep(300);
        assertEquals(0, cache.size());
    }
}
