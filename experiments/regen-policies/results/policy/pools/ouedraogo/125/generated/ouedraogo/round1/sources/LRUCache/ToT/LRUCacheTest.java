package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.LRUCache.StrategyType;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.After;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class LRUCacheTest {

    /***
     * Helper to create a simple map with the supplied entries.
     */
    private static <K, V> Map<K, V> mapOf(Object... keyVals) {
        if (keyVals.length % 2 != 0) {
            throw new IllegalArgumentException("Even number of arguments required");
        }
        Map<K, V> m = new LinkedHashMap<>();
        for (int i = 0; i < keyVals.length; i += 2) {
            @SuppressWarnings("unchecked")
            K k = (K) keyVals[i];
            @SuppressWarnings("unchecked")
            V v = (V) keyVals[i + 1];
            m.put(k, v);
        }
        return m;
    }

    /*** ----------------------------------------------------------------------
     *  Test the locking‑based constructor and the basic Map operations.
     *  This also validates LRU eviction when the capacity is exceeded.
     * ----------------------------------------------------------------------*/
    @Test
    public void testLockingCacheBasicOperationsAndEviction() {
        // capacity = 3, so after inserting 4 entries the first one must be evicted.
        LRUCache<Integer, String> cache = new LRUCache<>(3);

        // put three entries
        assertNull(cache.put(1, "one"));
        assertNull(cache.put(2, "two"));
        assertNull(cache.put(3, "three"));

        // cache should contain exactly the three entries
        assertEquals(3, cache.size());
        assertThat(cache.keySet(), contains(1, 2, 3));
        assertThat(cache.values(), containsInAnyOrder("one", "two", "three"));

        // add a fourth entry – this should evict the LRU (key 1)
        assertNull(cache.put(4, "four"));
        assertEquals(3, cache.size());
        assertFalse(cache.containsKey(1));
        assertTrue(cache.containsKey(4));

        // access key 2 to make it MRU, then add another entry – key 3 should be evicted
        assertEquals("two", cache.get(2));
        cache.put(5, "five");
        assertFalse(cache.containsKey(3));
        assertTrue(cache.containsKey(2));
        assertTrue(cache.containsKey(5));
    }

    /*** ----------------------------------------------------------------------
     *  Test the threaded strategy constructor, verify async cleanup and shutdown.
     * ----------------------------------------------------------------------*/
    @Test
    public void testThreadedCacheEvictionAndShutdown() throws InterruptedException {
        // Use a very small cleanup delay so the background thread runs quickly.
        LRUCache<Integer, String> cache = new LRUCache<>(2, 5); // capacity 2, 5 ms delay

        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C"); // now size = 3, exceeds capacity

        // Wait a little longer than cleanupDelayMillis to allow the background task to run.
        Thread.sleep(30);

        // After cleanup, only the two most recent entries (2 and 3) should remain.
        assertEquals(2, cache.size());
        assertFalse(cache.containsKey(1));
        assertTrue(cache.containsKey(2));
        assertTrue(cache.containsKey(3));

        // Verify shutdown does not throw and clears the background thread.
        cache.shutdown(); // should be a no‑op if strategy is not threaded, but here it is.
        // After shutdown the cache still works for gets/puts.
        assertEquals("C", cache.get(3));
        cache.put(4, "D");
        Thread.sleep(30);
        assertEquals(2, cache.size());
        assertFalse(cache.containsKey(2)); // LRU after adding 4 should be key 3 then 4
    }

    /*** ----------------------------------------------------------------------
     *  Test putAll with null keys/values and verify that the cache reflects the map.
     * ----------------------------------------------------------------------*/
    @Test
    public void testPutAllAndNullHandling() {
        LRUCache<String, String> cache = new LRUCache<>(5, StrategyType.LOCKING);

        Map<String, String> source = new LinkedHashMap<>();
        source.put(null, "nullKey");
        source.put("nullValue", null);
        source.put("regular", "value");

        cache.putAll(source);

        // The cache should contain exactly the entries we put.
        assertEquals(3, cache.size());
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsKey("nullValue"));
        assertTrue(cache.containsKey("regular"));
        assertEquals("nullKey", cache.get(null));
        assertNull(cache.get("nullValue"));
        assertEquals("value", cache.get("regular"));
    }

    /*** ----------------------------------------------------------------------
     *  Test containsKey, containsValue, isEmpty, clear and size behaviours.
     * ----------------------------------------------------------------------*/
    @Test
    public void testContainsAndClear() {
        LRUCache<String, Integer> cache = new LRUCache<>(10, StrategyType.LOCKING);
        assertTrue(cache.isEmpty());

        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        assertFalse(cache.isEmpty());
        assertEquals(3, cache.size());

        assertTrue(cache.containsKey("b"));
        assertTrue(cache.containsValue(3));
        assertFalse(cache.containsKey("x"));
        assertFalse(cache.containsValue(99));

        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    /*** ----------------------------------------------------------------------
     *  Verify entrySet, keySet and values reflect the underlying map and are live.
     * ----------------------------------------------------------------------*/
    @Test
    public void testEntrySetKeySetValuesLiveViews() {
        LRUCache<String, String> cache = new LRUCache<>(4, StrategyType.LOCKING);
        cache.put("k1", "v1");
        cache.put("k2", "v2");

        Set<Map.Entry<String, String>> entrySet = cache.entrySet();
        Set<String> keySet = cache.keySet();
        Collection<String> values = cache.values();

        // The three collections should reflect the current state.
        assertThat(entrySet, hasSize(2));
        assertThat(keySet, containsInAnyOrder("k1", "k2"));
        assertThat(values, containsInAnyOrder("v1", "v2"));

        // Modify via entrySet iterator and verify the cache updates.
        Iterator<Map.Entry<String, String>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, String> e = it.next();
            if (e.getKey().equals("k1")) {
                e.setValue("v1-modified");
            }
        }
        assertEquals("v1-modified", cache.get("k1"));
    }

    /*** ----------------------------------------------------------------------
     *  Test toString, hashCode and equals contract against other maps.
     * ----------------------------------------------------------------------*/
    @Test
    public void testToStringHashCodeEquals() {
        LRUCache<String, Integer> cache = new LRUCache<>(3, StrategyType.LOCKING);
        cache.put("x", 10);
        cache.put("y", 20);

        // toString should contain the entries in some order (LinkedHashMap order is deterministic)
        String s = cache.toString();
        assertThat(s, containsString("x=10"));
        assertThat(s, containsString("y=20"));

        // hashCode must be consistent with the underlying map's hashCode
        Map<String, Integer> reference = new LinkedHashMap<>();
        reference.put("x", 10);
        reference.put("y", 20);
        assertEquals(reference.hashCode(), cache.hashCode());

        // equals against another map with same entries
        assertTrue(cache.equals(reference));
        assertTrue(cache.equals(cache)); // reflexive

        // equals against a different map
        Map<String, Integer> different = new HashMap<>();
        different.put("x", 10);
        different.put("z", 30);
        assertFalse(cache.equals(different));

        // equals against non‑Map object and null
        assertFalse(cache.equals("not a map"));
        assertFalse(cache.equals(null));
    }

    /*** ----------------------------------------------------------------------
     *  Verify that shutdown is a safe no‑op for non‑threaded strategy and
     *  correctly invokes the static shutdown on the threaded strategy.
     * ----------------------------------------------------------------------*/
    @Test
    public void testShutdownBehavior() {
        // Locking strategy – shutdown should do nothing and not throw.
        LRUCache<Integer, Integer> lockingCache = new LRUCache<>(2, StrategyType.LOCKING);
        lockingCache.shutdown(); // no exception expected

        // Threaded strategy – shutdown should invoke the static method.
        LRUCache<Integer, Integer> threadedCache = new LRUCache<>(2, StrategyType.THREADED);
        // The static method does not expose state, we just ensure it runs without error.
        threadedCache.shutdown(); // no exception expected
    }

    /*** ----------------------------------------------------------------------
     *  Clean up any background threads created by the default scheduler.
     *  JUnit will call this after each test method.
     * ----------------------------------------------------------------------*/
    @After
    public void tearDown() {
        // Explicitly shut down a threaded cache if it was left hanging.
        // This is safe for locking caches because shutdown is a no‑op.
        new LRUCache<>(1, StrategyType.THREADED).shutdown();
    }
}
