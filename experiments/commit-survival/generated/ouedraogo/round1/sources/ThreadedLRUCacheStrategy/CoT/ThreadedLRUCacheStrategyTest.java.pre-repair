package com.cedarsoftware.util.cache;

import org.junit.AfterClass;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategyTest {

    /*** 1.  Public API extracted from ThreadedLRUCacheStrategy ***/
    // Constructor
    // public ThreadedLRUCacheStrategy(int capacity, int cleanupDelayMillis)

    // Map interface methods (public)
    // V get(Object key)
    // V put(K key, V value)
    // void putAll(Map<? extends K, ? extends V> m)
    // boolean isEmpty()
    // V remove(Object key)
    // void clear()
    // int size()
    // boolean containsKey(Object key)
    // boolean containsValue(Object value)
    // Set<Map.Entry<K,V>> entrySet()
    // Set<K> keySet()
    // Collection<V> values()
    // boolean equals(Object o)
    // int hashCode()
    // String toString()

    // Static utility
    // public static void shutdown()

    private ThreadedLRUCacheStrategy<String, Integer> cache;

    @Before
    public void setUp() {
        // Use a tiny cleanup delay so scheduled cleanup runs quickly in tests
        cache = new ThreadedLRUCacheStrategy<>(2, 10);
    }

    @AfterClass
    public static void tearDownClass() {
        // Shut down the shared scheduler after all tests
        ThreadedLRUCacheStrategy.shutdown();
    }

    /*** 2. Basic functionality tests ***/

    @Test
    public void testPutAndGet() {
        assertNull(cache.put("one", 1));
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertEquals(1, cache.size());

        // replace existing key
        assertEquals(Integer.valueOf(1), cache.put("one", 11));
        assertEquals(Integer.valueOf(11), cache.get("one"));
        assertEquals(1, cache.size());
    }

    @Test
    public void testPutAll() {
        Map<String, Integer> src = new HashMap<>();
        src.put("a", 10);
        src.put("b", 20);
        cache.putAll(src);
        assertEquals(2, cache.size());
        assertTrue(cache.containsKey("a"));
        assertTrue(cache.containsValue(20));
    }

    @Test
    public void testIsEmptyAndClear() {
        assertTrue(cache.isEmpty());
        cache.put("k", 5);
        assertFalse(cache.isEmpty());
        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test
    public void testRemove() {
        cache.put("x", 100);
        assertEquals(Integer.valueOf(100), cache.remove("x"));
        assertNull(cache.get("x"));
        assertEquals(0, cache.size());
    }

    @Test
    public void testContainsKeyAndContainsValue() {
        cache.put("key1", 1);
        cache.put("key2", null);
        assertTrue(cache.containsKey("key1"));
        assertTrue(cache.containsKey("key2"));
        assertTrue(cache.containsValue(1));
        assertTrue(cache.containsValue(null));
        assertFalse(cache.containsKey("missing"));
        assertFalse(cache.containsValue(999));
    }

    @Test
    public void testEntrySetImmutability() {
        cache.put("e1", 1);
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();
        assertEquals(1, entrySet.size());

        // The set should be unmodifiable
        try {
            entrySet.add(new AbstractMap.SimpleEntry<>("x", 9));
            fail("entrySet should be unmodifiable");
        } catch (UnsupportedOperationException expected) { }

        // The entries themselves are mutable (as per Map contract), but the set cannot be changed
        try {
            entrySet.iterator().remove();
            fail("Iterator remove should not be supported");
        } catch (UnsupportedOperationException expected) { }
    }

    @Test
    public void testKeySetImmutability() {
        cache.put("k1", 1);
        Set<String> keySet = cache.keySet();
        assertEquals(1, keySet.size());

        try {
            keySet.add("newKey");
            fail("keySet should be unmodifiable");
        } catch (UnsupportedOperationException expected) { }
    }

    @Test
    public void testValuesImmutability() {
        cache.put("v1", 10);
        Collection<Integer> values = cache.values();
        assertEquals(1, values.size());

        try {
            values.add(99);
            fail("values collection should be unmodifiable");
        } catch (UnsupportedOperationException expected) { }
    }

    @Test
    public void testEqualsAndHashCode() {
        cache.put("a", 1);
        cache.put("b", 2);

        Map<String, Integer> other = new HashMap<>();
        other.put("a", 1);
        other.put("b", 2);

        assertTrue(cache.equals(other));
        assertEquals(other.hashCode(), cache.hashCode());

        other.put("c", 3);
        assertFalse(cache.equals(other));
    }

    @Test
    public void testToStringSimple() {
        cache.put("x", 1);
        cache.put("y", null);
        String s = cache.toString();
        // Order is not guaranteed, so just check both fragments exist
        assertTrue(s.contains("x=1"));
        assertTrue(s.contains("y=null"));
        assertTrue(s.startsWith("{"));
        assertTrue(s.endsWith("}"));
    }

    @Test
    public void testToStringSelfReference() {
        // Store the cache itself as a value – toString must replace it with "(this Map)"
        cache.put("self", null); // placeholder to keep capacity
        cache.put("me", null);
        // overwrite with self reference
        cache.put("me", null);
        // Directly put the cache as a value using reflection on the internal map
        // (We cannot call put with the cache as value because the generic type is Integer)
        // Instead we test self-reference with key being the cache itself
        cache.put((String) (Object) cache, 123); // unsafe cast just for test purposes
        String s = cache.toString();
        assertTrue(s.contains("(this Map)=123") || s.contains("123=(this Map)"));
    }

    /*** 3. Edge‑case and exception handling tests ***/

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorInvalidCapacity() {
        new ThreadedLRUCacheStrategy<>(0, 10);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorInvalidDelay() {
        new ThreadedLRUCacheStrategy<>(5, 5);
    }

    @Test
    public void testNullKeyAndNullValueHandling() {
        cache.put(null, 42);
        assertTrue(cache.containsKey(null));
        assertEquals(Integer.valueOf(42), cache.get(null));

        cache.put("nullValue", null);
        assertTrue(cache.containsKey("nullValue"));
        assertNull(cache.get("nullValue"));
    }

    @Test
    public void testLRUEvictionOrder() throws InterruptedException {
        // capacity = 2, delay = 10 ms
        cache.put("first", 1);
        Thread.sleep(5); // ensure different timestamps
        cache.put("second", 2);
        Thread.sleep(5);
        // Access "first" to make it most‑recently used
        assertEquals(Integer.valueOf(1), cache.get("first"));
        Thread.sleep(5);
        // Insert third entry – this should trigger eviction of "second"
        cache.put("third", 3);

        // Wait enough time for the scheduled cleanup to run
        Thread.sleep(50);

        assertEquals(2, cache.size());
        assertTrue(cache.containsKey("first"));
        assertTrue(cache.containsKey("third"));
        assertFalse(cache.containsKey("second"));
    }

    @Test
    public void testImmediateCleanupWhenOverCapacity() throws InterruptedException {
        // Capacity is 2, put three entries quickly; immediate cleanup should be scheduled
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3); // size now 3 > capacity

        // Wait for the immediate cleanup task to execute
        Thread.sleep(50);

        // Only two most‑recently used entries should remain.
        assertEquals(2, cache.size());
        // The LRU should be "a" because it was never accessed after insertion
        assertFalse(cache.containsKey("a"));
        assertTrue(cache.containsKey("b"));
        assertTrue(cache.containsKey("c"));
    }

    @Test
    public void testShutdownDoesNotThrow() {
        // Calling shutdown multiple times should be safe
        ThreadedLRUCacheStrategy.shutdown();
        ThreadedLRUCacheStrategy.shutdown(); // no exception expected
    }
}
