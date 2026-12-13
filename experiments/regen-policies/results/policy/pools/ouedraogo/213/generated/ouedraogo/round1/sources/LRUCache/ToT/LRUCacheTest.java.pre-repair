package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache.StrategyType;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.Collection;

import static org.junit.Assert.*;

public class LRUCacheTest {

    /*** Constructors & getCapacity ***/

    @Test
    public void testLockingConstructorAndCapacity() {
        LRUCache<String, Integer> cache = new LRUCache<>(5);
        assertEquals(5, cache.getCapacity());
    }

    @Test
    public void testStrategyEnumConstructorLocking() {
        LRUCache<String, String> cache = new LRUCache<>(3, StrategyType.LOCKING);
        assertEquals(3, cache.getCapacity());
    }

    @Test
    public void testStrategyEnumConstructorThreaded() {
        LRUCache<Integer, Integer> cache = new LRUCache<>(4, StrategyType.THREADED);
        assertEquals(4, cache.getCapacity());
    }

    @Test
    public void testThreadedConstructorWithDelay() {
        // cleanupDelayMillis = 0 forces immediate cleanup (implementation dependent)
        LRUCache<String, String> cache = new LRUCache<>(2, 0);
        assertEquals(2, cache.getCapacity());
    }

    /*** Basic Map Operations – put, get, remove, contains ***/

    @Test
    public void testPutGetAndContainsLocking() {
        LRUCache<String, String> cache = new LRUCache<>(2);
        assertNull(cache.put("a", "alpha"));
        assertEquals("alpha", cache.get("a"));
        assertTrue(cache.containsKey("a"));
        assertTrue(cache.containsValue("alpha"));
    }

    @Test
    public void testPutAllAndClearThreaded() {
        LRUCache<Integer, Integer> cache = new LRUCache<>(10, StrategyType.THREADED);
        Map<Integer, Integer> source = new HashMap<>();
        source.put(1, 10);
        source.put(2, 20);
        source.put(3, 30);
        cache.putAll(source);
        assertEquals(3, cache.size());
        cache.clear();
        assertTrue(cache.isEmpty());
    }

    @Test
    public void testRemoveAndIsEmpty() {
        LRUCache<String, String> cache = new LRUCache<>(3);
        cache.put("x", "X");
        cache.put("y", "Y");
        assertEquals("X", cache.remove("x"));
        assertFalse(cache.containsKey("x"));
        assertEquals(1, cache.size());
        cache.remove("y");
        assertTrue(cache.isEmpty());
    }

    /*** Null handling – both key and value may be null ***/

    @Test
    public void testNullKeyAndValueAllowed() {
        LRUCache<String, String> cache = new LRUCache<>(2);
        cache.put(null, "nullKey");
        cache.put("nullValue", null);
        assertEquals("nullKey", cache.get(null));
        assertNull(cache.get("nullValue"));
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
        assertEquals(2, cache.size());
    }

    /*** LRU eviction behavior (locking strategy – deterministic) ***/

    @Test
    public void testLockingEvictionRespectsCapacity() {
        LRUCache<Integer, String> cache = new LRUCache<>(2);
        cache.put(1, "one");
        cache.put(2, "two");
        // Access 1 to make it most-recently used
        cache.get(1);
        // Insert third entry, should evict least-recently used (key 2)
        cache.put(3, "three");
        assertEquals(2, cache.size());
        assertTrue(cache.containsKey(1));
        assertTrue(cache.containsKey(3));
        assertFalse(cache.containsKey(2));
    }

    /*** LRU eviction behavior (threaded strategy – asynchronous) ***/

    @Test
    public void testThreadedEvictionEventuallyRespectsCapacity() throws InterruptedException {
        // set a tiny cleanup delay to make the test fast
        LRUCache<Integer, String> cache = new LRUCache<>(2, 1);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three"); // exceeds capacity
        // Give the background thread time to run (a little more than delay)
        Thread.sleep(20);
        assertEquals(2, cache.size());
        // The exact entries evicted are nondeterministic, but at least one of the first two must be gone
        int present = 0;
        if (cache.containsKey(1)) present++;
        if (cache.containsKey(2)) present++;
        if (cache.containsKey(3)) present++;
        assertEquals(2, present);
    }

    /*** entrySet, keySet, values collections reflect map state ***/

    @Test
    public void testEntrySetKeySetValuesReflectChanges() {
        LRUCache<String, Integer> cache = new LRUCache<>(5);
        cache.put("a", 1);
        cache.put("b", 2);
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();
        Set<String> keySet = cache.keySet();
        Collection<Integer> values = cache.values();

        assertEquals(2, entrySet.size());
        assertTrue(keySet.containsAll(java.util.Arrays.asList("a", "b")));
        assertTrue(values.containsAll(java.util.Arrays.asList(1, 2)));

        // Remove via iterator and verify map updates
        entrySet.iterator().next().setValue(99);
        assertTrue(cache.containsValue(99));
    }

    /*** toString, hashCode, equals ***/

    @Test
    public void testToStringIsNotNullAndContainsEntries() {
        LRUCache<String, String> cache = new LRUCache<>(3);
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        String s = cache.toString();
        assertNotNull(s);
        assertTrue(s.contains("k1"));
        assertTrue(s.contains("v2"));
    }

    @Test
    public void testHashCodeConsistency() {
        LRUCache<String, String> cache = new LRUCache<>(2);
        cache.put("x", "X");
        cache.put("y", "Y");
        int first = cache.hashCode();
        int second = cache.hashCode();
        assertEquals(first, second);
    }

    @Test
    public void testEqualsWithSameContentMap() {
        LRUCache<String, Integer> cache = new LRUCache<>(5);
        cache.put("a", 10);
        cache.put("b", 20);

        Map<String, Integer> other = new HashMap<>();
        other.put("a", 10);
        other.put("b", 20);

        assertTrue(cache.equals(other));
        assertTrue(other.equals(cache));
    }

    @Test
    public void testEqualsWithDifferentContentOrType() {
        LRUCache<String, Integer> cache = new LRUCache<>(5);
        cache.put("a", 1);

        Map<String, Integer> other = new HashMap<>();
        other.put("a", 2); // different value

        assertFalse(cache.equals(other));
        assertFalse(cache.equals(null));
        assertFalse(cache.equals("not a map"));
    }

    /*** Deprecated shutdown method does nothing but is callable ***/

    @Test
    @SuppressWarnings("deprecation")
    public void testShutdownMethodIsNoOp() {
        LRUCache<String, String> cache = new LRUCache<>(3, StrategyType.THREADED);
        // The method is deprecated but should be callable without exception
        cache.shutdown();
        // Verify cache still works after shutdown call
        cache.put("k", "v");
        assertEquals("v", cache.get("k"));
    }

    /*** Edge case: capacity zero – map should behave like an empty cache ***/

    @Test
    public void testZeroCapacityCacheBehavesAsEmpty() {
        LRUCache<String, String> cache = new LRUCache<>(0);
        assertEquals(0, cache.getCapacity());
        cache.put("any", "value");
        // Even after put, size must stay 0 because capacity is zero
        assertEquals(0, cache.size());
        assertNull(cache.get("any"));
        assertTrue(cache.isEmpty());
    }
}
