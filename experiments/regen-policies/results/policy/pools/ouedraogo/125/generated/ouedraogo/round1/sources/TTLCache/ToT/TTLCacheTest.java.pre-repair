package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.Test;

import java.util.AbstractMap;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class TTLCacheTest {

    /*** Helper constants ***/
    private static final long SHORT_TTL = 50L;          // 50 ms – easy to expire in tests
    private static final long LONG_TTL  = 5_000L;       // 5 s – safe for normal ops
    private static final long CLEANUP   = 20L;          // 20 ms – fast purge for TTL tests

    @AfterClass
    public static void shutdownScheduler() {
        // Ensure the shared scheduler does not keep the JVM alive after the tests
        TTLCache.shutdown();
    }

    /*** 1. Constructor validation ***/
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
        new TTLCache<>(LONG_TTL, -1, 5L);
    }

    /*** 2. Basic put/get/remove operations ***/
    @Test
    public void putReturnsPreviousValueAndGetRetrievesIt() {
        TTLCache<String, String> cache = new TTLCache<>(LONG_TTL);
        assertNull(cache.put("k1", "v1"));
        assertEquals("v1", cache.put("k1", "v2"));
        assertEquals("v2", cache.get("k1"));
    }

    @Test
    public void removeDeletesEntryAndReturnsValue() {
        TTLCache<Integer, String> cache = new TTLCache<>(LONG_TTL);
        cache.put(1, "one");
        assertEquals("one", cache.remove(1));
        assertNull(cache.get(1));
        assertNull(cache.remove(1));
    }

    @Test
    public void supportsNullKeyAndNullValue() {
        TTLCache<String, String> cache = new TTLCache<>(LONG_TTL);
        cache.put(null, null);
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
        assertNull(cache.get(null));
        assertEquals(null, cache.remove(null));
        assertFalse(cache.containsKey(null));
    }

    /*** 3. Expiration handling ***/
    @Test
    public void entryExpiresAfterTtl() throws InterruptedException {
        TTLCache<String, String> cache = new TTLCache<>(SHORT_TTL, -1, CLEANUP);
        cache.put("temp", "value");
        // Ensure entry is present immediately
        assertEquals("value", cache.get("temp"));
        // Wait past ttl + a little extra for the purge task to run
        Thread.sleep(SHORT_TTL + 30);
        // get() should clean up the expired entry automatically
        assertNull(cache.get("temp"));
        // size must reflect removal
        assertEquals(0, cache.size());
    }

    @Test
    public void containsKeyRemovesExpiredEntry() throws InterruptedException {
        TTLCache<String, String> cache = new TTLCache<>(SHORT_TTL, -1, CLEANUP);
        cache.put("a", "b");
        Thread.sleep(SHORT_TTL + 30);
        assertFalse(cache.containsKey("a"));
        assertEquals(0, cache.size());
    }

    /*** 4. LRU eviction when maxSize is set ***/
    @Test
    public void lruEvictsLeastRecentlyUsedWhenMaxSizeExceeded() {
        TTLCache<Integer, String> cache = new TTLCache<>(LONG_TTL, 2);
        cache.put(1, "one");   // LRU order: 1
        cache.put(2, "two");   // LRU order: 1,2
        // Access 1 to make it most-recently used
        assertEquals("one", cache.get(1));
        // LRU order now: 2,1
        cache.put(3, "three"); // should evict 2
        assertNull(cache.get(2));
        assertEquals("one", cache.get(1));
        assertEquals("three", cache.get(3));
        assertEquals(2, cache.size());
    }

    /*** 5. Map interface methods ***/
    @Test
    public void clearEmptiesCacheAndResetsLruList() {
        TTLCache<String, Integer> cache = new TTLCache<>(LONG_TTL);
        cache.put("a", 1);
        cache.put("b", 2);
        assertFalse(cache.isEmpty());
        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
        // after clear, put new entry and ensure LRU list works (no NPE)
        cache.put("c", 3);
        assertEquals(Integer.valueOf(3), cache.get("c"));
    }

    @Test
    public void putAllAddsAllEntries() {
        TTLCache<String, String> cache = new TTLCache<>(LONG_TTL);
        Map<String, String> source = new HashMap<>();
        source.put("x", "X");
        source.put("y", "Y");
        cache.putAll(source);
        assertEquals(2, cache.size());
        assertEquals("X", cache.get("x"));
        assertEquals("Y", cache.get("y"));
    }

    @Test
    public void keySetReflectsCurrentKeys() {
        TTLCache<String, Integer> cache = new TTLCache<>(LONG_TTL);
        cache.put("k1", 10);
        cache.put("k2", 20);
        Set<String> keys = cache.keySet();
        assertTrue(keys.contains("k1"));
        assertTrue(keys.contains("k2"));
        assertEquals(2, keys.size());
    }

    @Test
    public void valuesCollectionReflectsCurrentValues() {
        TTLCache<String, Integer> cache = new TTLCache<>(LONG_TTL);
        cache.put("a", 1);
        cache.put("b", 2);
        assertTrue(cache.values().containsAll(java.util.Arrays.asList(1, 2)));
        assertEquals(2, cache.values().size());
    }

    @Test
    public void entrySetIteratorAndRemoveWork() {
        TTLCache<String, String> cache = new TTLCache<>(LONG_TTL);
        cache.put("one", "1");
        cache.put("two", "2");
        Iterator<Map.Entry<String, String>> it = cache.entrySet().iterator();
        assertTrue(it.hasNext());
        Map.Entry<String, String> e = it.next();
        assertNotNull(e);
        // remove via iterator
        it.remove();
        // the removed key must be gone
        assertFalse(cache.containsKey(e.getKey()));
        // remaining size must be 1
        assertEquals(1, cache.size());
    }

    /*** 6. Equality, hashCode and toString ***/
    @Test
    public void equalsAndHashCodeBehaveLikeStandardMap() {
        TTLCache<String, Integer> cache = new TTLCache<>(LONG_TTL);
        cache.put("a", 1);
        cache.put("b", 2);

        Map<String, Integer> other = new HashMap<>();
        other.put("a", 1);
        other.put("b", 2);

        assertTrue(cache.equals(other));
        assertEquals(other.hashCode(), cache.hashCode());
        // mutate other – equality must break
        other.put("c", 3);
        assertFalse(cache.equals(other));
    }

    @Test
    public void toStringShowsAllEntriesInMapStyle() {
        TTLCache<Integer, String> cache = new TTLCache<>(LONG_TTL);
        cache.put(10, "ten");
        cache.put(20, "twenty");
        String s = cache.toString();
        // Order is not guaranteed (LRU order), so test for presence of substrings
        assertTrue(s.startsWith("{"));
        assertTrue(s.endsWith("}"));
        assertTrue(s.contains("10=ten"));
        assertTrue(s.contains("20=twenty"));
        // Must contain a comma when more than one entry
        assertTrue(s.contains(","));
    }

    /*** 7. Stress test for concurrent access (basic sanity) ***/
    @Test
    public void concurrentPutGetDoesNotThrow() throws InterruptedException {
        final TTLCache<Integer, Integer> cache = new TTLCache<>(LONG_TTL);
        Thread writer = new Thread(() -> {
            for (int i = 0; i < 1000; i++) {
                cache.put(i, i);
            }
        });
        Thread reader = new Thread(() -> {
            for (int i = 0; i < 1000; i++) {
                cache.get(i);
            }
        });
        writer.start();
        reader.start();
        writer.join();
        reader.join();
        // At least some entries should be present
        assertTrue(cache.size() > 0);
    }
}
