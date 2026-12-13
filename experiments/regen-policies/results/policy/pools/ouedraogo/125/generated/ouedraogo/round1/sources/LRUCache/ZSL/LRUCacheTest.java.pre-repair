package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.LRUCache.StrategyType;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class LRUCacheTest {

    private static final int CAPACITY = 3;
    private static final int CLEANUP_DELAY = 5; // ms, small enough for tests

    private LRUCache<String, Integer> lockingCache;
    private LRUCache<String, Integer> threadedCache;
    private LRUCache<String, Integer> threadedCacheWithDelay;

    @Before
    public void setUp() {
        // default constructor uses LOCKING strategy
        lockingCache = new LRUCache<>(CAPACITY);

        // explicit LOCKING strategy
        LRUCache<String, Integer> explicitLocking = new LRUCache<>(CAPACITY, StrategyType.LOCKING);
        // reuse same reference for consistency
        lockingCache = explicitLocking;

        // threaded strategy via enum
        threadedCache = new LRUCache<>(CAPACITY, StrategyType.THREADED);

        // threaded strategy via cleanup delay constructor
        threadedCacheWithDelay = new LRUCache<>(CAPACITY, CLEANUP_DELAY);
    }

    @After
    public void tearDown() {
        // Ensure any background threads are stopped
        if (threadedCache != null) {
            threadedCache.shutdown();
        }
        if (threadedCacheWithDelay != null) {
            threadedCacheWithDelay.shutdown();
        }
    }

    /** Helper that fills a cache with a known set of entries */
    private void populateCache(LRUCache<String, Integer> cache) {
        cache.put("A", 1);
        cache.put("B", 2);
        cache.put("C", 3);
    }

    /** Test basic put/get/size/isEmpty behavior for both strategies */
    @Test
    public void testBasicOperationsLocking() {
        assertTrue(lockingCache.isEmpty());
        assertEquals(0, lockingCache.size());

        lockingCache.put("key1", 10);
        lockingCache.put("key2", 20);

        assertFalse(lockingCache.isEmpty());
        assertEquals(2, lockingCache.size());

        assertEquals(Integer.valueOf(10), lockingCache.get("key1"));
        assertEquals(Integer.valueOf(20), lockingCache.get("key2"));
        assertNull(lockingCache.get("nonexistent"));
    }

    @Test
    public void testBasicOperationsThreaded() throws InterruptedException {
        assertTrue(threadedCache.isEmpty());

        threadedCache.put("x", 100);
        threadedCache.put("y", 200);

        // Give the cleanup thread a moment (even though capacity not exceeded)
        Thread.sleep(20);

        assertEquals(2, threadedCache.size());
        assertEquals(Integer.valueOf(100), threadedCache.get("x"));
        assertEquals(Integer.valueOf(200), threadedCache.get("y"));
    }

    /** Verify that null keys and null values are handled correctly */
    @Test
    public void testNullKeyAndValue() {
        // Null key
        lockingCache.put(null, 42);
        assertTrue(lockingCache.containsKey(null));
        assertEquals(Integer.valueOf(42), lockingCache.get(null));
        assertTrue(lockingCache.containsValue(42));

        // Null value
        lockingCache.put("nullValue", null);
        assertTrue(lockingCache.containsKey("nullValue"));
        assertTrue(lockingCache.containsValue(null));
        assertNull(lockingCache.get("nullValue"));
    }

    /** Test putAll, clear, remove, and contains* methods */
    @Test
    public void testBulkOperationsAndRemoval() {
        Map<String, Integer> source = new HashMap<>();
        source.put("one", 1);
        source.put("two", 2);
        source.put("three", 3);

        lockingCache.putAll(source);
        assertEquals(3, lockingCache.size());
        assertTrue(lockingCache.containsKey("two"));
        assertTrue(lockingCache.containsValue(3));

        // Remove a key
        Integer removed = lockingCache.remove("two");
        assertEquals(Integer.valueOf(2), removed);
        assertFalse(lockingCache.containsKey("two"));
        assertEquals(2, lockingCache.size());

        // Clear cache
        lockingCache.clear();
        assertTrue(lockingCache.isEmpty());
        assertEquals(0, lockingCache.size());
    }

    /** Verify that keySet, values, and entrySet reflect the cache content */
    @Test
    public void testCollectionViews() {
        populateCache(lockingCache);

        Set<String> keys = lockingCache.keySet();
        Collection<Integer> vals = lockingCache.values();
        Set<Map.Entry<String, Integer>> entries = lockingCache.entrySet();

        assertEquals(3, keys.size());
        assertTrue(keys.containsAll(java.util.Arrays.asList("A", "B", "C")));

        assertEquals(3, vals.size());
        assertTrue(vals.containsAll(java.util.Arrays.asList(1, 2, 3)));

        assertEquals(3, entries.size());
        for (Map.Entry<String, Integer> e : entries) {
            assertEquals(Integer.valueOf(e.getKey().charAt(0) - 'A' + 1), e.getValue());
        }
    }

    /** Test toString, equals, and hashCode delegations */
    @Test
    public void testObjectMethods() {
        populateCache(lockingCache);

        // toString should contain entries
        String str = lockingCache.toString();
        assertTrue(str.contains("A"));
        assertTrue(str.contains("1"));

        // Equality with another map having same entries
        Map<String, Integer> other = new HashMap<>();
        other.put("A", 1);
        other.put("B", 2);
        other.put("C", 3);
        assertTrue(lockingCache.equals(other));
        assertTrue(other.equals(lockingCache)); // Map's equals is symmetric

        // hashCode should match that of a standard HashMap with same entries
        assertEquals(other.hashCode(), lockingCache.hashCode());

        // Not equal to a different map
        other.remove("C");
        other.put("D", 4);
        assertFalse(lockingCache.equals(other));
    }

    /** Verify LRU eviction order for locking strategy (immediate eviction) */
    @Test
    public void testLruEvictionLocking() {
        // Capacity is 3
        lockingCache.put("1", 1);
        lockingCache.put("2", 2);
        lockingCache.put("3", 3);
        // Access "1" to make it most recently used
        assertEquals(Integer.valueOf(1), lockingCache.get("1"));
        // Insert fourth entry; should evict least recently used ("2")
        lockingCache.put("4", 4);
        assertFalse(lockingCache.containsKey("2"));
        assertTrue(lockingCache.containsKey("1"));
        assertTrue(lockingCache.containsKey("3"));
        assertTrue(lockingCache.containsKey("4"));
        assertEquals(3, lockingCache.size());
    }

    /** Verify LRU eviction order for threaded strategy (eviction may be asynchronous) */
    @Test
    public void testLruEvictionThreaded() throws InterruptedException {
        // Use the cache created with explicit cleanup delay
        LRUCache<String, Integer> cache = threadedCacheWithDelay;
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);
        // Access "one" to make it most recent
        assertEquals(Integer.valueOf(1), cache.get("one"));
        // Insert a fourth entry, which will temporarily exceed capacity
        cache.put("four", 4);

        // Wait longer than cleanup delay to allow background eviction
        Thread.sleep(CLEANUP_DELAY * 5);

        // After cleanup, the least recently used ("two") should be gone
        assertFalse(cache.containsKey("two"));
        assertTrue(cache.containsKey("one"));
        assertTrue(cache.containsKey("three"));
        assertTrue(cache.containsKey("four"));
        assertEquals(3, cache.size());
    }

    /** Ensure shutdown does not throw and clears background resources */
    @Test
    public void testShutdownDoesNotThrow() {
        // Both threaded caches should be shutdown without exception
        threadedCache.shutdown();
        threadedCacheWithDelay.shutdown();
        // Repeated shutdown should also be safe
        threadedCache.shutdown();
    }

    /** Verify that containsKey/containsValue work with nulls */
    @Test
    public void testContainsWithNulls() {
        lockingCache.put(null, null);
        assertTrue(lockingCache.containsKey(null));
        assertTrue(lockingCache.containsValue(null));

        // Remove null key and verify again
        lockingCache.remove(null);
        assertFalse(lockingCache.containsKey(null));
        assertFalse(lockingCache.containsValue(null));
    }
}
