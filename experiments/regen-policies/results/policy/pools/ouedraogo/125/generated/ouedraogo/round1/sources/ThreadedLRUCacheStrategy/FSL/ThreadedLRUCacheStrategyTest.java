package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import com.cedarsoftware.util.ConcurrentSet;
import com.cedarsoftware.util.MapUtilities;
import org.junit.AfterClass;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.Collection;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategyTest {

    /** Helper that waits a little longer than the configured cleanup delay. */
    private void awaitCleanup(long delayMillis) throws InterruptedException {
        // Give the scheduler a bit of head‑room.
        Thread.sleep(delayMillis + 50);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsZeroCapacity() {
        new ThreadedLRUCacheStrategy<>(0, 20);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsNegativeCapacity() {
        new ThreadedLRUCacheStrategy<>(-5, 20);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsTooSmallDelay() {
        new ThreadedLRUCacheStrategy<>(5, 5);
    }

    @Test
    public void testPutAndGetBasicOperations() {
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(5, 100);
        assertNull(cache.put("a", "alpha"));
        assertEquals("alpha", cache.get("a"));
        assertNull(cache.put("a", "beta")); // replace existing key, previous value is not returned by put()
        assertEquals("beta", cache.get("a"));
        assertEquals(1, cache.size());
    }

    @Test
    public void testRemoveAndClear() {
        ThreadedLRUCacheStrategy<Integer, String> cache = new ThreadedLRUCacheStrategy<>(3, 100);
        cache.put(1, "one");
        cache.put(2, "two");
        assertEquals("one", cache.remove(1));
        assertFalse(cache.containsKey(1));
        assertTrue(cache.containsKey(2));
        assertEquals(1, cache.size());

        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test
    public void testContainsKeyAndContainsValue() {
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(2, 100);
        cache.put("x", 10);
        cache.put("y", null);
        assertTrue(cache.containsKey("x"));
        assertTrue(cache.containsKey("y"));
        assertFalse(cache.containsKey("z"));

        assertTrue(cache.containsValue(10));
        assertTrue(cache.containsValue(null));
        assertFalse(cache.containsValue(99));
    }

    @Test
    public void testEntrySetKeySetAndValuesReflectCache() {
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(3, 100);
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        cache.put("k3", "v3");

        Set<Map.Entry<String, String>> entrySet = cache.entrySet();
        assertEquals(3, entrySet.size());
        // entrySet is unmodifiable – attempting to add should throw
        try {
            entrySet.add(new java.util.AbstractMap.SimpleEntry<>("k4", "v4"));
            fail("entrySet should be unmodifiable");
        } catch (UnsupportedOperationException expected) {
        }

        Set<String> keys = cache.keySet();
        assertEquals(3, keys.size());
        assertTrue(keys.containsAll(java.util.Arrays.asList("k1", "k2", "k3")));

        Collection<String> values = cache.values();
        assertEquals(3, values.size());
        assertTrue(values.containsAll(java.util.Arrays.asList("v1", "v2", "v3")));
    }

    @Test
    public void testEqualsAndHashCodeAgainstPlainMap() {
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(4, 100);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put(null, 3); // null key is allowed

        Map<String, Integer> plain = new HashMap<>();
        plain.put("a", 1);
        plain.put("b", 2);
        plain.put(null, 3);

        assertEquals(plain, cache);
        assertEquals(cache, plain);
        assertEquals(plain.hashCode(), cache.hashCode());
    }

    @Test
    public void testToStringUsesMapUtilities() {
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(2, 100);
        cache.put("one", "1");
        cache.put("two", "2");

        String s = cache.toString();
        // The exact format is defined by MapUtilities.mapToString – it must contain the entries.
        assertTrue(s.contains("one=1"));
        assertTrue(s.contains("two=2"));
        assertTrue(s.startsWith("{") && s.endsWith("}"));
    }

    @Test
    public void testPutAllCopiesAllEntries() {
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(5, 100);
        Map<String, String> source = new HashMap<>();
        source.put("a", "A");
        source.put("b", "B");
        source.put("c", "C");

        cache.putAll(source);
        assertEquals(3, cache.size());
        assertTrue(cache.containsKey("a"));
        assertTrue(cache.containsKey("b"));
        assertTrue(cache.containsKey("c"));
    }

    @Test
    public void testLRUEvictionWhenCapacityExceeded() throws Exception {
        // Very small delay so the test runs quickly.
        final int capacity = 2;
        final long delay = 20L;
        ThreadedLRUCacheStrategy<Integer, String> cache = new ThreadedLRUCacheStrategy<>(capacity, (int) delay);

        // Insert first two entries – cache is full but no eviction yet.
        cache.put(1, "one");
        cache.put(2, "two");
        assertEquals(2, cache.size());

        // Access key 1 to make it recently used.
        assertEquals("one", cache.get(1));

        // Insert third entry – this should trigger an asynchronous cleanup.
        cache.put(3, "three");
        // Wait for the cleanup task to run.
        awaitCleanup(delay);

        // After cleanup, the least‑recently used entry (key 2) must have been evicted.
        assertEquals(2, cache.size());
        assertNull(cache.get(2));
        assertEquals("one", cache.get(1));
        assertEquals("three", cache.get(3));
    }

    @Test
    public void testMultipleCleanupsWhenStillOverCapacity() throws Exception {
        final int capacity = 1;
        final long delay = 15L;
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(capacity, (int) delay);

        // Insert three entries quickly; each put after the first will schedule a cleanup.
        cache.put("first", "1");
        cache.put("second", "2");
        cache.put("third", "3");

        // Wait enough time for at least two cleanup cycles.
        awaitCleanup(delay * 4);

        // Only the most recent entry should remain.
        assertEquals(1, cache.size());
        assertNull(cache.get("first"));
        assertNull(cache.get("second"));
        assertEquals("3", cache.get("third"));
    }

    @AfterClass
    public static void shutdownScheduler() {
        // Ensure the shared scheduler is terminated after all tests.
        ThreadedLRUCacheStrategy.shutdown();
    }
}
