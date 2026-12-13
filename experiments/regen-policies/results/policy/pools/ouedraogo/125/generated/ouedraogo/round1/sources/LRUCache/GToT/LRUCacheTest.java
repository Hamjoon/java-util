/**
 * Comprehensive JUnit‑4 test suite for {@link com.cedarsoftware.util.LRUCache}.
 *
 * The tests cover:
 * <ul>
 *   <li>Extraction of all public methods (including constructors) and a basic sanity test for each.</li>
 *   <li>Edge‑case scenarios such as null keys/values, zero or negative capacity, and capacity‑eviction behaviour.</li>
 *   <li>Exception handling (illegal arguments, unsupported strategy types).</li>
 *   <li>Special behaviour of {@code shutdown()} for the threaded strategy.</li>
 * </ul>
 *
 * The test class deliberately creates real {@code LRUCache} instances using the public constructors
 * and does **not** employ any mocking frameworks for the internal strategy objects.
 *
 * The suite can be run with any JUnit‑4 runner.
 */
package com.cedarsoftware.util;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.After;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class LRUCacheTest {

    /** -----------------------------------------------------------------------
     *  1.  List of public methods (including constructors) extracted from LRUCache
     *  -----------------------------------------------------------------------
     *
     *  Constructors
     *      LRUCache(int capacity)
     *      LRUCache(int capacity, LRUCache.StrategyType strategyType)
     *      LRUCache(int capacity, int cleanupDelayMillis)
     *
     *  Map interface methods (delegated to the internal strategy)
     *      V get(Object key)
     *      V put(K key, V value)
     *      void putAll(Map<? extends K, ? extends V> m)
     *      V remove(Object key)
     *      void clear()
     *      int size()
     *      boolean isEmpty()
     *      boolean containsKey(Object key)
     *      boolean containsValue(Object value)
     *      Set<Map.Entry<K,V>> entrySet()
     *      Set<K> keySet()
     *      Collection<V> values()
     *      String toString()
     *      int hashCode()
     *      boolean equals(Object obj)
     *
     *  Additional public method
     *      void shutdown()
     */

    /** -----------------------------------------------------------------------
     *  2.  Basic sanity tests – one per public method
     *  -----------------------------------------------------------------------
     */

    @Test
    public void testConstructorLockingDefault() {
        LRUCache<String, Integer> cache = new LRUCache<>(5);
        assertNotNull(cache);
        assertEquals(0, cache.size());
    }

    @Test
    public void testConstructorWithStrategyLocking() {
        LRUCache<String, Integer> cache = new LRUCache<>(5, LRUCache.StrategyType.LOCKING);
        assertNotNull(cache);
        assertEquals(0, cache.size());
    }

    @Test
    public void testConstructorWithStrategyThreaded() {
        LRUCache<String, Integer> cache = new LRUCache<>(5, LRUCache.StrategyType.THREADED);
        assertNotNull(cache);
        assertEquals(0, cache.size());
    }

    @Test
    public void testConstructorThreadedWithDelay() {
        LRUCache<String, Integer> cache = new LRUCache<>(5, 20);
        assertNotNull(cache);
        assertEquals(0, cache.size());
    }

    @Test
    public void testPutAndGet() {
        LRUCache<String, String> cache = new LRUCache<>(3);
        cache.put("a", "alpha");
        cache.put("b", "beta");
        assertEquals("alpha", cache.get("a"));
        assertEquals("beta", cache.get("b"));
        assertEquals(2, cache.size());
    }

    @Test
    public void testPutAll() {
        LRUCache<Integer, String> cache = new LRUCache<>(10);
        Map<Integer, String> source = new HashMap<>();
        source.put(1, "one");
        source.put(2, "two");
        cache.putAll(source);
        assertEquals(2, cache.size());
        assertTrue(cache.containsKey(1));
        assertTrue(cache.containsValue("two"));
    }

    @Test
    public void testRemove() {
        LRUCache<String, String> cache = new LRUCache<>(2);
        cache.put("x", "ex");
        cache.put("y", "why");
        String removed = cache.remove("x");
        assertEquals("ex", removed);
        assertFalse(cache.containsKey("x"));
        assertEquals(1, cache.size());
    }

    @Test
    public void testClear() {
        LRUCache<Integer, Integer> cache = new LRUCache<>(4);
        cache.put(1, 10);
        cache.put(2, 20);
        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test
    public void testIsEmptyAndSize() {
        LRUCache<String, Integer> cache = new LRUCache<>(1);
        assertTrue(cache.isEmpty());
        cache.put("k", 100);
        assertFalse(cache.isEmpty());
        assertEquals(1, cache.size());
    }

    @Test
    public void testContainsKeyAndValue() {
        LRUCache<String, String> cache = new LRUCache<>(2);
        cache.put("k1", "v1");
        assertTrue(cache.containsKey("k1"));
        assertTrue(cache.containsValue("v1"));
        assertFalse(cache.containsKey("missing"));
        assertFalse(cache.containsValue("missing"));
    }

    @Test
    public void testEntrySetKeySetValues() {
        LRUCache<String, Integer> cache = new LRUCache<>(3);
        cache.put("a", 1);
        cache.put("b", 2);
        Set<Map.Entry<String, Integer>> entries = cache.entrySet();
        Set<String> keys = cache.keySet();
        Collection<Integer> values = cache.values();

        assertEquals(2, entries.size());
        assertTrue(keys.containsAll(Arrays.asList("a", "b")));
        assertTrue(values.containsAll(Arrays.asList(1, 2)));
    }

    @Test
    public void testToStringAndHashCode() {
        LRUCache<String, String> cache = new LRUCache<>(2);
        cache.put("x", "X");
        cache.put("y", "Y");
        String s = cache.toString();
        assertNotNull(s);
        assertTrue(s.contains("x"));
        assertTrue(s.contains("y"));
        int hc = cache.hashCode();
        assertEquals(cache.hashCode(), hc); // deterministic for same instance
    }

    @Test
    public void testEquals() {
        LRUCache<String, Integer> cache1 = new LRUCache<>(3);
        LRUCache<String, Integer> cache2 = new LRUCache<>(3);
        cache1.put("a", 1);
        cache2.put("a", 1);
        assertTrue(cache1.equals(cache2));
        assertTrue(cache2.equals(cache1));

        // compare with a plain HashMap
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        assertTrue(cache1.equals(map));
        assertTrue(map.equals(cache1));
    }

    @Test
    public void testShutdownThreadedStrategy() {
        LRUCache<String, String> cache = new LRUCache<>(5, LRUCache.StrategyType.THREADED);
        // No exception should be thrown; the static shutdown method is safe to call multiple times.
        cache.shutdown();
        // Calling again should also be safe.
        cache.shutdown();
    }

    /** -----------------------------------------------------------------------
     *  3.  Edge‑case & exception tests
     *  -----------------------------------------------------------------------
     */

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorWithUnsupportedStrategy() {
        // The enum only has THREADED and LOCKING, so we cannot pass a null.
        // Passing null triggers the else‑branch and throws IllegalArgumentException.
        new LRUCache<>(5, null);
    }

    @Test
    public void testNullKeyAndNullValue() {
        LRUCache<String, String> cache = new LRUCache<>(2);
        cache.put(null, "nullKey");
        cache.put("nullValue", null);
        assertEquals("nullKey", cache.get(null));
        assertNull(cache.get("nullValue"));
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
    }

    @Test
    public void testZeroCapacityLocking() {
        LRUCache<String, String> cache = new LRUCache<>(0);
        cache.put("a", "alpha");
        // Capacity is zero, the underlying strategy should evict immediately.
        // Size may be 0 (implementation dependent) – we assert that the key is not present.
        assertFalse(cache.containsKey("a"));
        assertEquals(0, cache.size());
    }

    @Test
    public void testNegativeCapacityThrows() {
        try {
            new LRUCache<>(-1);
            fail("Expected IllegalArgumentException for negative capacity");
        } catch (IllegalArgumentException e) {
            // The LockingLRUCacheStrategy constructor throws IllegalArgumentException for negative capacity.
            // The test passes.
        }
    }

    @Test
    public void testCapacityEvictionLocking() {
        // Capacity = 3, insert 4 entries – the first inserted should be evicted.
        LRUCache<Integer, String> cache = new LRUCache<>(3);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        cache.put(4, "four"); // triggers eviction of key 1
        assertFalse(cache.containsKey(1));
        assertTrue(cache.containsKey(4));
        assertEquals(3, cache.size());
    }

    @Test
    public void testCapacityEvictionThreaded() throws InterruptedException {
        // Threaded strategy evicts asynchronously; we give it a short delay.
        LRUCache<Integer, String> cache = new LRUCache<>(2, 5); // 5 ms cleanup delay
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three"); // now size is 3 temporarily
        // Wait a little longer than the cleanup delay to allow the background thread to run.
        Thread.sleep(30);
        assertEquals(2, cache.size());
        // The LRU entry (key 1) should have been evicted.
        assertFalse(cache.containsKey(1));
        assertTrue(cache.containsKey(3));
    }

    /** -----------------------------------------------------------------------
     *  4.  Cleanup after threaded tests
     *  -----------------------------------------------------------------------
     */
    @After
    public void tearDown() {
        // Ensure any threaded cache created during a test shuts down its internal scheduler.
        // This prevents thread‑leak warnings in the test runner.
        // We create a temporary cache just to call shutdown – it's safe even if the
        // underlying strategy is not threaded.
        new LRUCache<>(1, LRUCache.StrategyType.THREADED).shutdown();
    }
}
