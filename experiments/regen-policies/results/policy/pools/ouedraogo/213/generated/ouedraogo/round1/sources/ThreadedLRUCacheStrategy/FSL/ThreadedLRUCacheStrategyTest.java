package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import com.cedarsoftware.util.ConcurrentSet;
import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;

import java.util.AbstractMap;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategyTest {

    // ----------------------------------------------------------------------
    // Constructor validation
    // ----------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsZeroCapacity() {
        new ThreadedLRUCacheStrategy<>(0, 20);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsNegativeCapacity() {
        new ThreadedLRUCacheStrategy<>(-5, 20);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsTooSmallDelay() {
        new ThreadedLRUCacheStrategy<>(5, 5); // must be >=10
    }

    // ----------------------------------------------------------------------
    // Basic put / get / remove behavior, including null handling
    // ----------------------------------------------------------------------
    @Test
    public void testPutGetRemoveBasic() {
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(10, 20);

        // simple put / get
        assertNull(cache.put("key1", "value1"));
        assertEquals("value1", cache.get("key1"));

        // override existing key
        assertEquals("value1", cache.put("key1", "value2"));
        assertEquals("value2", cache.get("key1"));

        // null key and null value
        assertNull(cache.put(null, null));
        assertNull(cache.get(null));
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));

        // remove existing key
        assertEquals("value2", cache.remove("key1"));
        assertNull(cache.get("key1"));
        assertFalse(cache.containsKey("key1"));

        // remove null key
        assertNull(cache.remove(null));
    }

    // ----------------------------------------------------------------------
    // putAll and size / isEmpty
    // ----------------------------------------------------------------------
    @Test
    public void testPutAllAndSizeIsEmpty() {
        ThreadedLRUCacheStrategy<Integer, String> cache = new ThreadedLRUCacheStrategy<>(5, 20);
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());

        Map<Integer, String> map = new HashMap<>();
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");

        cache.putAll(map);
        assertFalse(cache.isEmpty());
        assertEquals(3, cache.size());
        assertEquals("two", cache.get(2));
    }

    // ----------------------------------------------------------------------
    // containsKey / containsValue
    // ----------------------------------------------------------------------
    @Test
    public void testContainsKeyAndValue() {
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(3, 20);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        assertTrue(cache.containsKey("b"));
        assertFalse(cache.containsKey("d"));

        assertTrue(cache.containsValue(3));
        assertFalse(cache.containsValue(99));
    }

    // ----------------------------------------------------------------------
    // keySet, values, entrySet
    // ----------------------------------------------------------------------
    @Test
    public void testKeySetValuesEntrySet() {
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(4, 20);
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        cache.put("k3", "v3");

        Set<String> keySet = cache.keySet();
        assertEquals(3, keySet.size());
        assertTrue(keySet.containsAll(java.util.Arrays.asList("k1", "k2", "k3")));

        java.util.Collection<String> values = cache.values();
        assertEquals(3, values.size());
        assertTrue(values.containsAll(java.util.Arrays.asList("v1", "v2", "v3")));

        Set<Map.Entry<String, String>> entrySet = cache.entrySet();
        assertEquals(3, entrySet.size());
        for (Map.Entry<String, String> e : entrySet) {
            assertEquals(e.getValue(), cache.get(e.getKey()));
        }
    }

    // ----------------------------------------------------------------------
    // Equality, hashCode and toString
    // ----------------------------------------------------------------------
    @Test
    public void testEqualsAndHashCode() {
        ThreadedLRUCacheStrategy<String, Integer> cache1 = new ThreadedLRUCacheStrategy<>(5, 20);
        ThreadedLRUCacheStrategy<String, Integer> cache2 = new ThreadedLRUCacheStrategy<>(5, 20);

        cache1.put("x", 10);
        cache1.put("y", 20);

        cache2.put("x", 10);
        cache2.put("y", 20);

        assertTrue(cache1.equals(cache2));
        assertTrue(cache2.equals(cache1));
        assertEquals(cache1.hashCode(), cache2.hashCode());

        // different content
        cache2.put("z", 30);
        assertFalse(cache1.equals(cache2));
    }

    @Test
    public void testToString() {
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(3, 20);
        cache.put("one", "1");
        cache.put("two", "2");

        String s = cache.toString();
        assertNotNull(s);
        // MapUtilities.mapToString prints entries in {key=value, ...} format
        assertTrue(s.contains("one=1"));
        assertTrue(s.contains("two=2"));
        assertTrue(s.startsWith("{") && s.endsWith("}"));
    }

    // ----------------------------------------------------------------------
    // LRU eviction behavior
    // ----------------------------------------------------------------------
    @Test
    public void testLruEvictionSimple() throws InterruptedException {
        // capacity 2, delay 30 ms (just above the minimum)
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(2, 30);

        cache.put("a", "A");            // oldest
        Thread.sleep(5);
        cache.put("b", "B");            // middle
        Thread.sleep(5);
        cache.put("c", "C");            // newest, triggers immediate cleanup

        // Wait long enough for the scheduled cleanup to run
        Thread.sleep(100);

        // Only two most‑recent entries should remain
        assertEquals(2, cache.size());
        assertFalse(cache.containsKey("a")); // "a" should have been evicted
        assertTrue(cache.containsKey("b"));
        assertTrue(cache.containsKey("c"));
    }

    @Test
    public void testLruEvictionWithAccessUpdatingTimestamp() throws InterruptedException {
        // capacity 2, delay 30 ms
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(2, 30);

        cache.put("x", "X");            // oldest
        Thread.sleep(5);
        cache.put("y", "Y");            // middle
        Thread.sleep(5);
        // Access "x" to make it most‑recent
        assertEquals("X", cache.get("x"));
        Thread.sleep(5);
        cache.put("z", "Z");            // newest, triggers cleanup

        // Wait for cleanup
        Thread.sleep(100);

        // The least‑recently used entry now is "y"
        assertEquals(2, cache.size());
        assertTrue(cache.containsKey("x"));
        assertTrue(cache.containsKey("z"));
        assertFalse(cache.containsKey("y"));
    }

    // ----------------------------------------------------------------------
    // Clear operation
    // ----------------------------------------------------------------------
    @Test
    public void testClearEmptiesCache() {
        ThreadedLRUCacheStrategy<Integer, String> cache = new ThreadedLRUCacheStrategy<>(3, 20);
        cache.put(1, "one");
        cache.put(2, "two");
        assertFalse(cache.isEmpty());
        assertEquals(2, cache.size());

        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
        assertNull(cache.get(1));
    }
}
