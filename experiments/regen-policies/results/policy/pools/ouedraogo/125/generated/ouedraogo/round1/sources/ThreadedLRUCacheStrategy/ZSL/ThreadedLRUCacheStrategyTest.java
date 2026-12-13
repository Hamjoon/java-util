package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import com.cedarsoftware.util.ConcurrentSet;
import com.cedarsoftware.util.MapUtilities;
import org.junit.AfterClass;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ThreadedLRUCacheStrategyTest {

    private static final int CAPACITY = 2;
    private static final int CLEANUP_DELAY = 20; // milliseconds, small enough for tests

    /** Helper to create a fresh cache for each test. */
    private ThreadedLRUCacheStrategy<String, Integer> newCache() {
        return new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY);
    }

    @AfterClass
    public static void shutdownScheduler() {
        // Shut down the shared scheduler to avoid thread leaks after tests complete.
        ThreadedLRUCacheStrategy.shutdown();
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsZeroCapacity() {
        new ThreadedLRUCacheStrategy<>(0, CLEANUP_DELAY);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsNegativeCapacity() {
        new ThreadedLRUCacheStrategy<>(-5, CLEANUP_DELAY);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsTooSmallDelay() {
        new ThreadedLRUCacheStrategy<>(CAPACITY, 5);
    }

    @Test
    public void testBasicPutGetRemove() {
        ThreadedLRUCacheStrategy<String, Integer> cache = newCache();

        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());

        // put new entry
        assertNull(cache.put("one", 1));
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(1, cache.size());

        // put another entry
        assertNull(cache.put("two", 2));
        assertEquals(Integer.valueOf(2), cache.get("two"));
        assertEquals(2, cache.size());

        // replace existing key
        assertEquals(Integer.valueOf(1), cache.put("one", 10));
        assertEquals(Integer.valueOf(10), cache.get("one"));
        assertEquals(2, cache.size());

        // remove
        assertEquals(Integer.valueOf(2), cache.remove("two"));
        assertNull(cache.get("two"));
        assertEquals(1, cache.size());

        cache.clear();
        assertTrue(cache.isEmpty());
    }

    @Test
    public void testContainsKeyAndValue() {
        ThreadedLRUCacheStrategy<String, Integer> cache = newCache();
        cache.put("a", 100);
        cache.put(null, null);

        assertTrue(cache.containsKey("a"));
        assertTrue(cache.containsKey(null));
        assertFalse(cache.containsKey("missing"));

        assertTrue(cache.containsValue(100));
        assertTrue(cache.containsValue(null));
        assertFalse(cache.containsValue(999));
    }

    @Test
    public void testPutAll() {
        ThreadedLRUCacheStrategy<String, Integer> cache = newCache();

        Map<String, Integer> source = new HashMap<>();
        source.put("x", 9);
        source.put("y", 8);
        source.put("z", 7);

        cache.putAll(source);
        // wait for possible cleanup (size may exceed capacity)
        sleepQuietly(CLEANUP_DELAY * 3);

        // Only the two most recently used entries should remain (LRU eviction)
        // Access order: put x, y, z -> after puts, timestamps are in order of insertion.
        // The cleanup will evict the oldest (x).
        assertEquals(CAPACITY, cache.size());
        assertFalse(cache.containsKey("x"));
        assertTrue(cache.containsKey("y"));
        assertTrue(cache.containsKey("z"));
    }

    @Test
    public void testEvictionRespectsAccessOrder() {
        ThreadedLRUCacheStrategy<String, Integer> cache = newCache();

        cache.put("A", 1);
        cache.put("B", 2);
        // Access A to make it most-recently used
        assertEquals(Integer.valueOf(1), cache.get("A"));
        // Insert C, which pushes size to 3 (> capacity)
        cache.put("C", 3);

        // Allow cleanup to run
        sleepQuietly(CLEANUP_DELAY * 3);

        // Expect B to be evicted (it is the LRU)
        assertEquals(CAPACITY, cache.size());
        assertTrue(cache.containsKey("A"));
        assertTrue(cache.containsKey("C"));
        assertFalse(cache.containsKey("B"));
    }

    @Test
    public void testEntrySetKeySetValuesAreUnmodifiable() {
        ThreadedLRUCacheStrategy<String, Integer> cache = newCache();
        cache.put("k1", 10);
        cache.put("k2", 20);

        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();
        Set<String> keySet = cache.keySet();
        Collection<Integer> values = cache.values();

        // Verify contents
        assertThat(entrySet, hasSize(2));
        assertThat(keySet, hasItems("k1", "k2"));
        assertThat(values, hasItems(10, 20));

        // All should be unmodifiable
        try {
            entrySet.add(new AbstractMap.SimpleEntry<>("k3", 30));
            fail("entrySet should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        try {
            keySet.add("k3");
            fail("keySet should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        try {
            values.add(30);
            fail("values collection should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testEqualsAndHashCode() {
        ThreadedLRUCacheStrategy<String, Integer> cache = newCache();
        cache.put("alpha", 1);
        cache.put("beta", 2);

        Map<String, Integer> other = new HashMap<>();
        other.put("alpha", 1);
        other.put("beta", 2);

        assertTrue(cache.equals(other));
        assertEquals(other.hashCode(), cache.hashCode());

        // Change one value and test inequality
        cache.put("beta", 99);
        assertFalse(cache.equals(other));
    }

    @Test
    public void testToStringContainsEntries() {
        ThreadedLRUCacheStrategy<String, Integer> cache = newCache();
        cache.put("one", 1);
        cache.put("two", 2);

        String s = cache.toString();
        assertNotNull(s);
        assertThat(s, both(containsString("one")).and(containsString("1")));
        assertThat(s, both(containsString("two")).and(containsString("2")));
    }

    @Test
    public void testNullKeyAndValueHandling() {
        ThreadedLRUCacheStrategy<String, Integer> cache = newCache();

        cache.put(null, 123);
        cache.put("nullValue", null);

        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
        assertEquals(Integer.valueOf(123), cache.get(null));
        assertNull(cache.get("nullValue"));

        // Ensure they are part of entrySet/keySet/values
        assertThat(cache.entrySet(), hasItem(new AbstractMap.SimpleEntry<>(null, 123)));
        assertThat(cache.keySet(), hasItem((String) null));
        assertThat(cache.values(), hasItem(null));
    }

    /**
     * Utility method to pause the current thread without propagating InterruptedException.
     */
    private void sleepQuietly(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
