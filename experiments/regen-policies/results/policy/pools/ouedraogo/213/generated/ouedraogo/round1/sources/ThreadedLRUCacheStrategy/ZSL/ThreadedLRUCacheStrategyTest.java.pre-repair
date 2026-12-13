package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.Collection;

/**
 * Comprehensive JUnit4 test suite for {@link ThreadedLRUCacheStrategy}.
 */
public class ThreadedLRUCacheStrategyTest {

    /** Helper to create a cache with a very short cleanup delay (20 ms). */
    private ThreadedLRUCacheStrategy<String, Integer> createCache(int capacity) {
        return new ThreadedLRUCacheStrategy<>(capacity, 20);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsZeroCapacity() {
        new ThreadedLRUCacheStrategy<>(0, 20);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsNegativeCleanupDelay() {
        new ThreadedLRUCacheStrategy<>(5, 5);
    }

    @Test
    public void testBasicPutGetRemove() {
        ThreadedLRUCacheStrategy<String, Integer> cache = createCache(5);
        assertTrue(cache.isEmpty());

        // put
        assertNull(cache.put("one", 1));
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(1, cache.size());

        // overwrite same key
        assertEquals(Integer.valueOf(1), cache.put("one", 11));
        assertEquals(Integer.valueOf(11), cache.get("one"));
        assertEquals(1, cache.size());

        // remove
        assertEquals(Integer.valueOf(11), cache.remove("one"));
        assertNull(cache.get("one"));
        assertTrue(cache.isEmpty());
    }

    @Test
    public void testPutAllAndContains() {
        ThreadedLRUCacheStrategy<String, Integer> cache = createCache(10);
        Map<String, Integer> source = new HashMap<>();
        source.put("a", 10);
        source.put("b", 20);
        source.put("c", 30);

        cache.putAll(source);
        assertEquals(3, cache.size());
        assertTrue(cache.containsKey("b"));
        assertTrue(cache.containsValue(30));
        assertFalse(cache.containsKey("z"));
        assertFalse(cache.containsValue(99));
    }

    @Test
    public void testKeySetEntrySetValuesAreUnmodifiable() {
        ThreadedLRUCacheStrategy<String, Integer> cache = createCache(3);
        cache.put("x", 100);
        cache.put("y", 200);

        Set<String> keys = cache.keySet();
        Set<Map.Entry<String, Integer>> entries = cache.entrySet();
        Collection<Integer> values = cache.values();

        assertThat(keys, containsInAnyOrder("x", "y"));
        assertThat(values, containsInAnyOrder(100, 200));

        // All collections should be unmodifiable
        try {
            keys.add("z");
            fail("keySet should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        try {
            entries.clear();
            fail("entrySet should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        try {
            values.remove(100);
            fail("values collection should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testEqualsAndHashCode() {
        ThreadedLRUCacheStrategy<String, Integer> cache = createCache(5);
        cache.put("k1", 1);
        cache.put("k2", 2);
        cache.put(null, null); // test null handling

        Map<String, Integer> map = new HashMap<>();
        map.put("k1", 1);
        map.put("k2", 2);
        map.put(null, null);

        // Equality with a standard map having the same entries
        assertTrue(cache.equals(map));
        assertTrue(map.equals(cache));

        // Hash codes should be equal (order‑independent)
        assertEquals(cache.hashCode(), map.hashCode());
    }

    @Test
    public void testToStringContainsEntries() {
        ThreadedLRUCacheStrategy<String, Integer> cache = createCache(4);
        cache.put("alpha", 10);
        cache.put("beta", 20);
        String s = cache.toString();

        assertThat(s, containsString("alpha"));
        assertThat(s, containsString("10"));
        assertThat(s, containsString("beta"));
        assertThat(s, containsString("20"));
    }

    @Test
    public void testClearAndIsEmpty() {
        ThreadedLRUCacheStrategy<String, Integer> cache = createCache(2);
        cache.put("one", 1);
        cache.put("two", 2);
        assertFalse(cache.isEmpty());
        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test
    public void testCapacityEvictionLRU() throws InterruptedException {
        // capacity = 3, delay = 20 ms
        ThreadedLRUCacheStrategy<String, Integer> cache = createCache(3);

        // Insert three entries
        cache.put("A", 1); // oldest
        cache.put("B", 2);
        cache.put("C", 3);

        // Access "A" to make it most‑recent
        assertEquals(Integer.valueOf(1), cache.get("A"));

        // Insert a fourth entry – this pushes size to 4 > capacity
        cache.put("D", 4);

        // Wait for the asynchronous cleanup to run (twice the delay is safe)
        Thread.sleep(100);

        // At this point the cache must have exactly 3 entries
        assertEquals(3, cache.size());

        // "B" should have been evicted (it was the least recently used)
        assertNull(cache.get("B"));
        assertNotNull(cache.get("A"));
        assertNotNull(cache.get("C"));
        assertNotNull(cache.get("D"));
    }

    @Test
    public void testImmediateCleanupScheduling() throws InterruptedException {
        // capacity = 2, delay = 20 ms
        ThreadedLRUCacheStrategy<String, Integer> cache = createCache(2);

        cache.put("first", 1);
        cache.put("second", 2);
        // cache is full now; next put should trigger immediate cleanup scheduling
        cache.put("third", 3);

        // Wait a little longer than the cleanup delay
        Thread.sleep(100);

        // Verify size is back to capacity and the correct entry was evicted
        assertEquals(2, cache.size());
        // The least‑recently used among the original two is "first"
        assertNull(cache.get("first"));
        assertNotNull(cache.get("second"));
        assertNotNull(cache.get("third"));
    }

    @Test
    public void testGetCapacity() {
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(7, 30);
        assertEquals(7, cache.getCapacity());
    }
}
