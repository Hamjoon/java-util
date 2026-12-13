package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
// Use LRUCache.StrategyType.
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.Collection;

/**
 * Comprehensive JUnit4 test suite for {@link LRUCache}.
 * Covers both LOCKING and THREADED strategies, basic Map contract,
 * LRU eviction semantics, null handling and equality semantics.
 */
public class LRUCacheTest {

    /* ----------------------------------------------------------------------
     * Helper utilities
     * ---------------------------------------------------------------------- */

    /** Sleeps the current thread, ignoring InterruptedException. */
    private void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }

    /* ----------------------------------------------------------------------
     * Basic Map contract tests – LOCKING strategy
     * ---------------------------------------------------------------------- */

    @Test
    public void testLockingStrategyBasicOperations() {
        LRUCache<String, Integer> cache = new LRUCache<>(5); // default LOCKING

        // initially empty
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());

        // put entries
        assertNull(cache.put("one", 1));
        assertNull(cache.put("two", 2));
        assertNull(cache.put(null, null)); // null key & value

        // verify size and content
        assertEquals(3, cache.size());
        assertFalse(cache.isEmpty());
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(Integer.valueOf(2), cache.get("two"));
        assertNull(cache.get(null));

        // contains checks
        assertTrue(cache.containsKey("one"));
        assertTrue(cache.containsValue(2));
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));

        // keySet, values, entrySet
        Set<String> keys = cache.keySet();
        assertThat(keys, Matchers.containsInAnyOrder("one", "two", null));

        Collection<Integer> values = cache.values();
        assertThat(values, Matchers.containsInAnyOrder(1, 2, null));

        Set<Map.Entry<String, Integer>> entries = cache.entrySet();
        assertEquals(3, entries.size());

        // remove
        Integer removed = cache.remove("one");
        assertEquals(Integer.valueOf(1), removed);
        assertFalse(cache.containsKey("one"));
        assertEquals(2, cache.size());

        // clear
        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test
    public void testLockingStrategyEvictionOrder() {
        // capacity 2, so third insertion should evict the LRU entry
        LRUCache<String, String> cache = new LRUCache<>(2);

        cache.put("A", "Alpha");
        cache.put("B", "Beta");
        // Access "A" to make it most-recently used
        assertEquals("Alpha", cache.get("A"));

        // Insert third entry; "B" should be evicted because it is LRU
        cache.put("C", "Gamma");

        assertTrue(cache.containsKey("A"));
        assertTrue(cache.containsKey("C"));
        assertFalse(cache.containsKey("B"));

        // Verify values
        assertEquals("Alpha", cache.get("A"));
        assertEquals("Gamma", cache.get("C"));
    }

    /* ----------------------------------------------------------------------
     * Threaded strategy tests – includes async eviction
     * ---------------------------------------------------------------------- */

    @Test
    public void testThreadedStrategyEvictionAsync() {
        // Use a very short cleanup delay so we don't wait long in the test
        LRUCache<String, Integer> cache = new LRUCache<>(2, 20); // Threaded strategy

        cache.put("X", 100);
        cache.put("Y", 200);
        // Access "X" to make it MRU
        assertEquals(Integer.valueOf(100), cache.get("X"));

        // Insert third entry; eviction will happen asynchronously
        cache.put("Z", 300);

        // Immediately after put, cache may temporarily hold 3 entries
        assertEquals(3, cache.size());

        // Wait enough time for the cleanup thread to run
        pause(60);

        // After cleanup, the LRU entry ("Y") should have been evicted
        assertTrue(cache.containsKey("X"));
        assertTrue(cache.containsKey("Z"));
        assertFalse(cache.containsKey("Y"));
        assertEquals(2, cache.size());
    }

    @Test
    public void testThreadedStrategyBasicOperations() {
        LRUCache<Integer, String> cache = new LRUCache<>(3, LRUCache.StrategyType.THREADED);

        // Basic puts
        assertNull(cache.put(1, "one"));
        assertNull(cache.put(2, "two"));
        assertNull(cache.put(3, "three"));

        // Verify map contract
        assertEquals(3, cache.size());
        assertFalse(cache.isEmpty());
        assertEquals("two", cache.get(2));
        assertTrue(cache.containsKey(3));
        assertTrue(cache.containsValue("one"));

        // Remove and clear
        assertEquals("one", cache.remove(1));
        assertFalse(cache.containsKey(1));
        cache.clear();
        assertTrue(cache.isEmpty());
    }

    /* ----------------------------------------------------------------------
     * Capacity getter tests for both strategies
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetCapacityLocking() {
        int capacity = 7;
        LRUCache<String, String> cache = new LRUCache<>(capacity);
        assertEquals(capacity, cache.getCapacity());
    }

    @Test
    public void testGetCapacityThreaded() {
        int capacity = 4;
        LRUCache<String, String> cache = new LRUCache<>(capacity, LRUCache.StrategyType.THREADED);
        assertEquals(capacity, cache.getCapacity());
    }

    /* ----------------------------------------------------------------------
     * Equality & hashCode semantics
     * ---------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCode() {
        LRUCache<String, Integer> cache = new LRUCache<>(3);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Equality with another Map implementation
        assertTrue(cache.equals(map));
        assertTrue(map.equals(cache));

        // Hash codes should match (Map contract)
        assertEquals(map.hashCode(), cache.hashCode());

        // Different content -> not equal
        map.put("d", 4);
        assertFalse(cache.equals(map));
    }

    /* ----------------------------------------------------------------------
     * Null handling tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testNullKeyAndNullValue() {
        LRUCache<String, String> cache = new LRUCache<>(2);
        // null key
        assertNull(cache.put(null, "nullKey"));
        assertEquals("nullKey", cache.get(null));
        assertTrue(cache.containsKey(null));

        // null value
        assertNull(cache.put("nullValue", null));
        assertNull(cache.get("nullValue"));
        assertTrue(cache.containsKey("nullValue"));
        assertTrue(cache.containsValue(null));

        // both null
        cache.put(null, null);
        assertNull(cache.get(null));
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
    }

    /* ----------------------------------------------------------------------
     * Deprecated shutdown method – ensure it can be called without error
     * ---------------------------------------------------------------------- */

    @Test
    @SuppressWarnings("deprecation")
    public void testShutdownMethodIsNoOp() {
        LRUCache<String, String> cache = new LRUCache<>(2, LRUCache.StrategyType.THREADED);
        // The method is deprecated but should be callable and do nothing
        cache.shutdown();
        // No exception means success; also ensure cache still works after call
        cache.put("x", "y");
        assertEquals("y", cache.get("x"));
    }

    /* ----------------------------------------------------------------------
     * toString sanity check
     * ---------------------------------------------------------------------- */

    @Test
    public void testToStringContainsEntries() {
        LRUCache<Integer, String> cache = new LRUCache<>(3);
        cache.put(10, "ten");
        cache.put(20, "twenty");
        String s = cache.toString();
        assertThat(s, Matchers.containsString("10=ten"));
        assertThat(s, Matchers.containsString("20=twenty"));
    }
}
