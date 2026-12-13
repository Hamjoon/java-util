package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache.StrategyType;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.After;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class LRUCacheTest {

    /*** --------------------  Construction Tests  -------------------- ***/

    @Test
    public void testLockingConstructorDefault() {
        LRUCache<String, Integer> cache = new LRUCache<>(3);
        assertTrue(cache.strategy instanceof LockingLRUCacheStrategy);
        assertEquals(0, cache.size());
    }

    @Test
    public void testLockingConstructorWithEnum() {
        LRUCache<String, Integer> cache = new LRUCache<>(2, StrategyType.LOCKING);
        assertTrue(cache.strategy instanceof LockingLRUCacheStrategy);
        assertEquals(0, cache.size());
    }

    @Test
    public void testThreadedConstructorWithEnum() {
        LRUCache<String, Integer> cache = new LRUCache<>(2, StrategyType.THREADED);
        assertTrue(cache.strategy instanceof ThreadedLRUCacheStrategy);
        assertEquals(0, cache.size());
    }

    @Test
    public void testThreadedConstructorWithDelay() {
        LRUCache<String, Integer> cache = new LRUCache<>(2, 5);
        assertTrue(cache.strategy instanceof ThreadedLRUCacheStrategy);
        assertEquals(0, cache.size());
    }

    /*** --------------------  Basic Map Operations -------------------- ***/

    @Test
    public void testPutAndGet() {
        LRUCache<String, String> cache = new LRUCache<>(5);
        cache.put("a", "alpha");
        cache.put("b", "bravo");
        assertEquals("alpha", cache.get("a"));
        assertEquals("bravo", cache.get("b"));
        assertNull(cache.get("c"));
    }

    @Test
    public void testPutAllAndContains() {
        LRUCache<Integer, String> cache = new LRUCache<>(10);
        Map<Integer, String> source = new HashMap<>();
        source.put(1, "one");
        source.put(2, "two");
        source.put(3, "three");
        cache.putAll(source);
        assertEquals(3, cache.size());
        assertTrue(cache.containsKey(2));
        assertTrue(cache.containsValue("three"));
    }

    @Test
    public void testRemoveAndClear() {
        LRUCache<String, String> cache = new LRUCache<>(3);
        cache.put("x", "X");
        cache.put("y", "Y");
        assertEquals("X", cache.remove("x"));
        assertFalse(cache.containsKey("x"));
        assertEquals(1, cache.size());

        cache.clear();
        assertTrue(cache.isEmpty());
    }

    @Test
    public void testSizeAndIsEmpty() {
        LRUCache<Integer, Integer> cache = new LRUCache<>(2);
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());

        cache.put(1, 10);
        assertFalse(cache.isEmpty());
        assertEquals(1, cache.size());

        cache.put(2, 20);
        cache.put(3, 30); // capacity overflow, but LRU behavior is internal
        // size may be > capacity temporarily for threaded; we only assert >= capacity
        assertTrue(cache.size() >= 2);
    }

    @Test
    public void testEntrySetKeySetValues() {
        LRUCache<String, Integer> cache = new LRUCache<>(4);
        cache.put("k1", 1);
        cache.put("k2", 2);
        cache.put("k3", 3);

        Set<String> keys = cache.keySet();
        Collection<Integer> vals = cache.values();
        Set<Map.Entry<String, Integer>> entries = cache.entrySet();

        assertEquals(3, keys.size());
        assertTrue(keys.containsAll(Arrays.asList("k1", "k2", "k3")));

        assertEquals(3, vals.size());
        assertTrue(vals.containsAll(Arrays.asList(1, 2, 3)));

        assertEquals(3, entries.size());
        for (Map.Entry<String, Integer> e : entries) {
            assertEquals(e.getValue(), cache.get(e.getKey()));
        }
    }

    /*** --------------------  Null Handling -------------------- ***/

    @Test
    public void testNullKeyAndValueAllowed() {
        LRUCache<String, String> cache = new LRUCache<>(2);
        cache.put(null, "nullKey");
        cache.put("nullValue", null);
        assertEquals("nullKey", cache.get(null));
        assertNull(cache.get("nullValue"));
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
    }

    /*** --------------------  Equality & HashCode -------------------- ***/

    @Test
    public void testEqualsAndHashCodeWithSameContent() {
        LRUCache<String, Integer> cache1 = new LRUCache<>(5);
        LRUCache<String, Integer> cache2 = new LRUCache<>(5);
        cache1.put("a", 1);
        cache1.put("b", 2);
        cache2.put("a", 1);
        cache2.put("b", 2);

        assertTrue(cache1.equals(cache2));
        assertTrue(cache2.equals(cache1));
        assertEquals(cache1.hashCode(), cache2.hashCode());

        // equality with a plain HashMap having same entries
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        assertTrue(cache1.equals(map));
        assertTrue(map.equals(cache1)); // Map's equals contract works both ways
    }

    @Test
    public void testEqualsWithDifferentContentAndNulls() {
        LRUCache<String, Integer> cache = new LRUCache<>(3);
        cache.put("x", 10);
        cache.put(null, 0);
        cache.put("y", null);

        // Different map
        Map<String, Integer> other = new HashMap<>();
        other.put("x", 10);
        other.put(null, 0);
        // missing "y" entry
        assertFalse(cache.equals(other));

        // Compare with non‑Map object
        assertFalse(cache.equals("not a map"));
        assertFalse(cache.equals(null));
    }

    /*** --------------------  toString Representation -------------------- ***/

    @Test
    public void testToStringContainsEntries() {
        LRUCache<Integer, String> cache = new LRUCache<>(2);
        cache.put(1, "one");
        cache.put(2, "two");
        String s = cache.toString();
        assertNotNull(s);
        assertTrue(s.contains("1=one"));
        assertTrue(s.contains("2=two"));
        // typical Map toString format uses braces
        assertTrue(s.startsWith("{") && s.endsWith("}"));
    }

    /*** --------------------  Threaded Strategy Cleanup -------------------- ***/

    @Test
    public void testThreadedCleanupRespectsCapacity() throws Exception {
        // Use a very short cleanup delay to make the test fast
        LRUCache<Integer, String> cache = new LRUCache<>(2, 5);
        assertTrue(cache.strategy instanceof ThreadedLRUCacheStrategy);

        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three"); // exceeds capacity

        // Immediately after put, size may be 3 (thread hasn't cleaned yet)
        assertTrue(cache.size() >= 2);

        // Wait longer than the cleanup delay
        TimeUnit.MILLISECONDS.sleep(30);

        // After cleanup, size must be <= capacity (2)
        assertTrue(cache.size() <= 2);
        // The most recent two entries should remain (2 and 3)
        assertTrue(cache.containsKey(2));
        assertTrue(cache.containsKey(3));
        assertFalse(cache.containsKey(1));
    }

    /*** --------------------  Shutdown Behavior -------------------- ***/

    @Test
    public void testShutdownDoesNotFailForLockingStrategy() {
        LRUCache<String, String> cache = new LRUCache<>(3); // locking strategy
        // Should be a no‑op and not throw
        cache.shutdown();
    }

    @Test
    public void testShutdownCleansThreadedResources() {
        LRUCache<String, String> cache = new LRUCache<>(3, StrategyType.THREADED);
        // Ensure we can call shutdown without exception
        cache.shutdown();
        // No direct observable state; the test passes if no exception is thrown
    }

    /*** --------------------  Cleanup After Each Test -------------------- ***/

    @After
    public void tearDown() {
        // In case a threaded cache was created, ensure its static shutdown is called
        ThreadedLRUCacheStrategy.shutdown();
    }
}
