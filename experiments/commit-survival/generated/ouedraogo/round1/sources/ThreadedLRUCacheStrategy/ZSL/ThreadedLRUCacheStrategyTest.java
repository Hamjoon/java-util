package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import com.cedarsoftware.util.ConcurrentSet;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.Test;

import java.util.AbstractMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategyTest {

    private static final int SMALL_DELAY = 50; // milliseconds

    @Before
    public void setUp() {
        // Ensure the scheduler is running fresh for each test run.
        // No explicit action needed – the static scheduler starts on class load.
    }

    @AfterClass
    public static void tearDownClass() {
        // Shut down the shared scheduler after all tests finish.
        ThreadedLRUCacheStrategy.shutdown();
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
    public void testBasicPutGetRemoveOperations() {
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(3, SMALL_DELAY);

        // put returns null when key is new
        assertNull(cache.put("k1", "v1"));
        assertEquals("v1", cache.get("k1"));

        // put returns previous value when key exists
        assertEquals("v1", cache.put("k1", "v1b"));
        assertEquals("v1b", cache.get("k1"));

        // remove returns the removed value
        assertEquals("v1b", cache.remove("k1"));
        assertNull(cache.get("k1"));
        assertTrue(cache.isEmpty());
    }

    @Test
    public void testPutAllAndContains() {
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(5, SMALL_DELAY);
        Map<String, Integer> source = new HashMap<>();
        source.put("a", 1);
        source.put("b", 2);
        source.put("c", 3);

        cache.putAll(source);

        assertEquals(3, cache.size());
        assertTrue(cache.containsKey("b"));
        assertTrue(cache.containsValue(3));
        assertFalse(cache.containsKey("z"));
        assertFalse(cache.containsValue(99));
    }

    @Test
    public void testNullKeyAndValue() {
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(2, SMALL_DELAY);
        cache.put(null, "nullKey");
        cache.put("nullValue", null);

        assertEquals("nullKey", cache.get(null));
        assertNull(cache.get("nullValue"));
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
    }

    @Test
    public void testKeySetValuesEntrySetImmutability() {
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(2, SMALL_DELAY);
        cache.put("x", "1");
        cache.put("y", "2");

        Set<String> keys = cache.keySet();
        Set<Map.Entry<String, String>> entries = cache.entrySet();

        try {
            keys.add("z");
            fail("keySet should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        try {
            entries.add(new AbstractMap.SimpleEntry<>("z", "3"));
            fail("entrySet should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }

        try {
            cache.values().add("4");
            fail("values collection should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testEqualsAndHashCode() {
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(3, SMALL_DELAY);
        cache.put("a", "1");
        cache.put("b", "2");

        Map<String, String> other = new HashMap<>();
        other.put("a", "1");
        other.put("b", "2");

        assertEquals(other, cache);
        assertEquals(cache, other);
        assertEquals(other.hashCode(), cache.hashCode());
    }

    @Test
    public void testToStringSelfReference() {
        ThreadedLRUCacheStrategy<String, Object> cache = new ThreadedLRUCacheStrategy<>(2, SMALL_DELAY);
        cache.put("self", cache);
        cache.put("normal", "value");

        String s = cache.toString();
        // Expected format: {self=(this Map), normal=value} (order may vary)
        assertTrue(s.contains("self=(this Map)"));
        assertTrue(s.contains("normal=value"));
    }

    @Test
    public void testLRUEvictionAfterCapacityExceeded() throws InterruptedException {
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(2, SMALL_DELAY);

        cache.put("a", "1");
        Thread.sleep(10);
        cache.put("b", "2");
        Thread.sleep(10);
        cache.put("c", "3"); // size now 3 > capacity, triggers delayed cleanup

        // Wait enough time for at least one cleanup cycle to run
        Thread.sleep(200);

        assertEquals(2, cache.size());
        assertNull("Oldest entry should have been evicted", cache.get("a"));
        assertEquals("2", cache.get("b"));
        assertEquals("3", cache.get("c"));
    }

    @Test
    public void testLRURefreshOnGetPreventsEviction() throws InterruptedException {
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(2, SMALL_DELAY);

        cache.put("old", "1");
        Thread.sleep(10);
        cache.put("mid", "2");
        Thread.sleep(10);
        cache.put("new", "3"); // exceeds capacity, "old" is the LRU candidate

        // Access "mid" to refresh its timestamp
        assertEquals("2", cache.get("mid"));

        // Wait for cleanup to occur
        Thread.sleep(200);

        // "old" should be evicted, "mid" and "new" should remain
        assertNull(cache.get("old"));
        assertEquals("2", cache.get("mid"));
        assertEquals("3", cache.get("new"));
    }

    @Test
    public void testClearEmptiesCache() {
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(3, SMALL_DELAY);
        cache.put("x", 10);
        cache.put("y", 20);
        assertFalse(cache.isEmpty());

        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test
    public void testShutdownDoesNotThrow() {
        // The shutdown method is static; calling it multiple times should be safe.
        ThreadedLRUCacheStrategy.shutdown();
        // No exception means pass.
    }
}
