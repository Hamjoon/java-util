package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache.StrategyType;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class LRUCacheTest {

    /* --------------------------------------------------------------
     *  Basic constructor / strategy selection tests
     * -------------------------------------------------------------- */
    @Test
    public void testDefaultConstructorCreatesLockingStrategy() {
        LRUCache<String, Integer> cache = new LRUCache<>(3);
        // the default strategy is LOCKING; we can verify behaviour by checking that shutdown()
        // does NOT throw (shutdown only acts on threaded strategy)
        cache.shutdown(); // should be a no‑op
        assertTrue(cache.isEmpty());
    }

    @Test
    public void testLockingStrategyViaEnum() {
        LRUCache<String, String> cache = new LRUCache<>(2, StrategyType.LOCKING);
        cache.put("a", "A");
        cache.put("b", "B");
        assertEquals(2, cache.size());
        assertEquals("A", cache.get("a"));
        assertEquals("B", cache.get("b"));
    }

    @Test
    public void testThreadedStrategyViaEnum() throws InterruptedException {
        LRUCache<String, String> cache = new LRUCache<>(2, StrategyType.THREADED);
        cache.put("x", "X");
        cache.put("y", "Y");
        cache.put("z", "Z"); // exceeds capacity, eviction will happen asynchronously
        // give the background thread a moment to run
        Thread.sleep(50);
        assertTrue(cache.size() <= 2);
        // the least‑recently‑used entry ("x") should be gone
        assertNull(cache.get("x"));
        assertEquals("Y", cache.get("y"));
        assertEquals("Z", cache.get("z"));
        // shutdown must not throw
        cache.shutdown();
    }

    @Test
    public void testThreadedConstructorWithCustomDelay() throws InterruptedException {
        LRUCache<Integer, Integer> cache = new LRUCache<>(1, 5); // capacity 1, 5 ms delay
        cache.put(1, 1);
        cache.put(2, 2); // triggers cleanup
        Thread.sleep(20); // wait longer than delay
        assertEquals(1, cache.size());
        // only the most recent entry should survive
        assertNull(cache.get(1));
        assertEquals(Integer.valueOf(2), cache.get(2));
        cache.shutdown();
    }

    /* --------------------------------------------------------------
     *  Null handling tests
     * -------------------------------------------------------------- */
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

    /* --------------------------------------------------------------
     *  Map contract tests
     * -------------------------------------------------------------- */
    @Test
    public void testPutAllAndClear() {
        LRUCache<String, String> cache = new LRUCache<>(5);
        Map<String, String> source = new HashMap<>();
        source.put("a", "A");
        source.put("b", "B");
        source.put("c", "C");
        cache.putAll(source);
        assertEquals(3, cache.size());
        assertEquals("A", cache.get("a"));
        assertEquals("B", cache.get("b"));
        assertEquals("C", cache.get("c"));
        cache.clear();
        assertTrue(cache.isEmpty());
    }

    @Test
    public void testContainsKeyAndContainsValue() {
        LRUCache<Integer, String> cache = new LRUCache<>(3);
        cache.put(1, "one");
        cache.put(2, "two");
        assertTrue(cache.containsKey(1));
        assertFalse(cache.containsKey(3));
        assertTrue(cache.containsValue("two"));
        assertFalse(cache.containsValue("three"));
    }

    @Test
    public void testKeySetValueCollectionAndEntrySet() {
        LRUCache<String, Integer> cache = new LRUCache<>(3);
        cache.put("x", 10);
        cache.put("y", 20);
        Set<String> keys = cache.keySet();
        Collection<Integer> values = cache.values();
        Set<Map.Entry<String, Integer>> entries = cache.entrySet();

        assertEquals(2, keys.size());
        assertTrue(keys.containsAll(Arrays.asList("x", "y")));

        assertEquals(2, values.size());
        assertTrue(values.containsAll(Arrays.asList(10, 20)));

        assertEquals(2, entries.size());
        Map<String, Integer> expected = new HashMap<>();
        expected.put("x", 10);
        expected.put("y", 20);
        for (Map.Entry<String, Integer> e : entries) {
            assertEquals(expected.get(e.getKey()), e.getValue());
        }
    }

    @Test
    public void testEqualsAndHashCode() {
        LRUCache<String, String> cache1 = new LRUCache<>(2);
        LRUCache<String, String> cache2 = new LRUCache<>(2);
        cache1.put("a", "A");
        cache1.put("b", "B");
        cache2.put("a", "A");
        cache2.put("b", "B");

        assertTrue(cache1.equals(cache2));
        assertEquals(cache1.hashCode(), cache2.hashCode());

        // compare with a plain HashMap
        Map<String, String> map = new HashMap<>();
        map.put("a", "A");
        map.put("b", "B");
        assertTrue(cache1.equals(map));
        assertTrue(map.equals(cache1));
    }

    @Test
    public void testToStringReflectsContent() {
        LRUCache<String, Integer> cache = new LRUCache<>(3);
        cache.put("one", 1);
        cache.put("two", 2);
        String s = cache.toString();
        assertNotNull(s);
        assertTrue(s.contains("one"));
        assertTrue(s.contains("two"));
        assertTrue(s.contains("1"));
        assertTrue(s.contains("2"));
    }

    /* --------------------------------------------------------------
     *  Size / isEmpty behavior
     * -------------------------------------------------------------- */
    @Test
    public void testSizeAndIsEmpty() {
        LRUCache<Integer, String> cache = new LRUCache<>(1);
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
        cache.put(1, "one");
        assertFalse(cache.isEmpty());
        assertEquals(1, cache.size());
        cache.remove(1);
        assertTrue(cache.isEmpty());
    }

    /* --------------------------------------------------------------
     *  Eviction order verification (locking strategy – deterministic)
     * -------------------------------------------------------------- */
    @Test
    public void testLockingEvictionOrder() {
        LRUCache<Integer, String> cache = new LRUCache<>(2, StrategyType.LOCKING);
        cache.put(1, "first");
        cache.put(2, "second");
        // access key 1 to make it most‑recently‑used
        assertEquals("first", cache.get(1));
        // insert a third entry – should evict key 2
        cache.put(3, "third");
        assertEquals(2, cache.size());
        assertTrue(cache.containsKey(1));
        assertFalse(cache.containsKey(2));
        assertTrue(cache.containsKey(3));
    }
}
