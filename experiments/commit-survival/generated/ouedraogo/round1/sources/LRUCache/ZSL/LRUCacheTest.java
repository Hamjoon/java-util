package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache.StrategyType;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.After;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class LRUCacheTest {

    /***  BASIC LOCKING STRATEGY TESTS ***/

    @Test
    public void testLockingBasicOperations() {
        LRUCache<String, Integer> cache = new LRUCache<>(3); // default LOCKING

        // put & get
        assertNull(cache.put("a", 1));
        assertEquals(Integer.valueOf(1), cache.get("a"));

        // overwrite existing key
        assertEquals(Integer.valueOf(1), cache.put("a", 10));
        assertEquals(Integer.valueOf(10), cache.get("a"));

        // size / isEmpty
        assertEquals(1, cache.size());
        assertFalse(cache.isEmpty());

        // containsKey / containsValue
        assertTrue(cache.containsKey("a"));
        assertTrue(cache.containsValue(10));
        assertFalse(cache.containsKey("b"));
        assertFalse(cache.containsValue(99));

        // remove
        assertEquals(Integer.valueOf(10), cache.remove("a"));
        assertNull(cache.get("a"));
        assertEquals(0, cache.size());

        // null key & null value handling
        cache.put(null, null);
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
        assertNull(cache.get(null));
    }

    @Test
    public void testLockingPutAllAndClear() {
        LRUCache<String, String> cache = new LRUCache<>(5, StrategyType.LOCKING);
        Map<String, String> source = new HashMap<>();
        source.put("k1", "v1");
        source.put("k2", "v2");
        source.put("k3", "v3");

        cache.putAll(source);
        assertEquals(3, cache.size());
        assertThat(cache.keySet(), containsInAnyOrder("k1", "k2", "k3"));
        assertThat(cache.values(), containsInAnyOrder("v1", "v2", "v3"));

        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test
    public void testLockingEqualsHashCodeToString() {
        LRUCache<Integer, String> cache1 = new LRUCache<>(2, StrategyType.LOCKING);
        LRUCache<Integer, String> cache2 = new LRUCache<>(2, StrategyType.LOCKING);

        cache1.put(1, "one");
        cache1.put(2, "two");

        cache2.put(1, "one");
        cache2.put(2, "two");

        assertEquals(cache1, cache2);
        assertEquals(cache1.hashCode(), cache2.hashCode());
        assertNotNull(cache1.toString());
        assertTrue(cache1.toString().contains("one"));
        assertTrue(cache1.toString().contains("two"));
    }

    /***  THREADed STRATEGY TESTS ***/

    @Test
    public void testThreadedBasicOperationsAndEviction() throws InterruptedException {
        // capacity 2, cleanup delay 20 ms (short enough for test)
        LRUCache<String, Integer> cache = new LRUCache<>(2, StrategyType.THREADED);

        // Fill beyond capacity
        cache.put("first", 1);
        cache.put("second", 2);
        cache.put("third", 3);

        // Give the background cleanup thread a chance to run
        Thread.sleep(50);

        // Size must never exceed capacity after cleanup
        assertThat(cache.size(), lessThanOrEqualTo(2));

        // The "first" entry should have been evicted (LRU)
        assertNull(cache.get("first"));
        // The remaining entries must be present
        assertEquals(Integer.valueOf(2), cache.get("second"));
        assertEquals(Integer.valueOf(3), cache.get("third"));
    }

    @Test
    public void testThreadedNullKeyAndValue() {
        LRUCache<String, String> cache = new LRUCache<>(2, StrategyType.THREADED);
        cache.put(null, "nullKey");
        cache.put("nullValue", null);

        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
        assertEquals("nullKey", cache.get(null));
        assertNull(cache.get("nullValue"));
    }

    @Test
    public void testThreadedEntrySetKeySetValues() {
        LRUCache<Integer, String> cache = new LRUCache<>(3, StrategyType.THREADED);
        cache.put(1, "a");
        cache.put(2, "b");
        cache.put(3, "c");

        Set<Integer> keys = cache.keySet();
        Collection<String> values = cache.values();
        Set<Map.Entry<Integer, String>> entries = cache.entrySet();

        assertThat(keys, containsInAnyOrder(1, 2, 3));
        assertThat(values, containsInAnyOrder("a", "b", "c"));
        assertEquals(3, entries.size());

        // Verify each entry matches the map content
        for (Map.Entry<Integer, String> e : entries) {
            assertEquals(cache.get(e.getKey()), e.getValue());
        }
    }

    @Test
    public void testThreadedEqualsAndHashCode() {
        LRUCache<String, String> cacheA = new LRUCache<>(2, StrategyType.THREADED);
        LRUCache<String, String> cacheB = new LRUCache<>(2, StrategyType.THREADED);

        cacheA.put("x", "X");
        cacheA.put("y", "Y");

        cacheB.put("x", "X");
        cacheB.put("y", "Y");

        assertEquals(cacheA, cacheB);
        assertEquals(cacheA.hashCode(), cacheB.hashCode());
    }

    @Test
    public void testThreadedShutdownDoesNotThrow() {
        LRUCache<String, String> cache = new LRUCache<>(2, StrategyType.THREADED);
        // No exception should be thrown even if the underlying strategy is not yet cleaned up
        cache.shutdown();
    }

    /***  CLEANUP AFTER EACH TEST ***/
    @After
    public void tearDown() {
        // Ensure any threaded caches are shut down to avoid thread leakage in the test suite.
        // This is safe for both strategies because shutdown() on a LOCKING cache is a no‑op.
        new LRUCache<>(1, StrategyType.THREADED).shutdown();
    }
}
