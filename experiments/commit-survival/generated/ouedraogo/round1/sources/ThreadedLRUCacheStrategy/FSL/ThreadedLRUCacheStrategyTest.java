package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import com.cedarsoftware.util.ConcurrentSet;
import org.junit.AfterClass;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategyTest {

    /*** Constructor validation ***/
    @Test(expected = IllegalArgumentException.class)
    public void testConstructorZeroCapacity() {
        new ThreadedLRUCacheStrategy<>(0, 20);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorNegativeDelay() {
        new ThreadedLRUCacheStrategy<>(5, 5);
    }

    /*** Basic put / get / remove functionality ***/
    @Test
    public void testPutGetRemove() {
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(5, 50);

        // put and get
        assertNull(cache.put("a", "apple"));
        assertEquals("apple", cache.get("a"));

        // replace existing key
        assertEquals("apple", cache.put("a", "apricot"));
        assertEquals("apricot", cache.get("a"));

        // remove
        assertEquals("apricot", cache.remove("a"));
        assertNull(cache.get("a"));
        assertNull(cache.remove("nonexistent"));
    }

    /*** Null key / value support ***/
    @Test
    public void testNullKeyAndValue() {
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(3, 30);
        cache.put(null, "nullKey");
        cache.put("nullValue", null);
        cache.put(null, null); // replace previous null key entry

        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
        assertEquals(null, cache.get(null));
        assertNull(cache.get("nullValue"));
    }

    /*** containsKey / containsValue ***/
    @Test
    public void testContainsOperations() {
        ThreadedLRUCacheStrategy<Integer, String> cache = new ThreadedLRUCacheStrategy<>(2, 40);
        cache.put(1, "one");
        cache.put(2, "two");

        assertTrue(cache.containsKey(1));
        assertFalse(cache.containsKey(3));

        assertTrue(cache.containsValue("two"));
        assertFalse(cache.containsValue("three"));
    }

    /*** entrySet, keySet, values immutability ***/
    @Test
    public void testCollectionViewsAreUnmodifiable() {
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(2, 30);
        cache.put("x", 10);
        cache.put("y", 20);

        Set<Map.Entry<String, Integer>> entries = cache.entrySet();
        Set<String> keys = cache.keySet();
        java.util.Collection<Integer> values = cache.values();

        try {
            entries.add(new java.util.AbstractMap.SimpleEntry<>("z", 30));
            fail("entrySet should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        try {
            keys.add("z");
            fail("keySet should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        try {
            values.add(30);
            fail("values collection should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}
    }

    /*** equals and hashCode consistency ***/
    @Test
    public void testEqualsAndHashCode() {
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(3, 30);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        Map<String, Integer> other = new HashMap<>();
        other.put("a", 1);
        other.put("b", 2);
        other.put("c", 3);

        assertTrue(cache.equals(other));
        assertEquals(cache.hashCode(), other.hashCode());

        // change one entry
        cache.put("c", 99);
        assertFalse(cache.equals(other));
    }

    /*** toString formatting and self‑reference handling ***/
    @Test
    public void testToStringAndSelfReferenceFormatting() {
        ThreadedLRUCacheStrategy<Object, Object> cache = new ThreadedLRUCacheStrategy<>(2, 30);
        cache.put("key", "value");
        cache.put("selfKey", cache); // value references the cache itself
        cache.put(cache, "selfValue"); // key references the cache itself

        String s = cache.toString();

        // Expected format: {key=value, selfKey=(this Map), (this Map)=selfValue}
        assertTrue(s.startsWith("{"));
        assertTrue(s.endsWith("}"));
        assertTrue(s.contains("key=value"));
        assertTrue(s.contains("selfKey=(this Map)"));
        assertTrue(s.contains("(this Map)=selfValue"));
    }

    /*** LRU eviction when capacity is exceeded ***/
    @Test
    public void testLruEviction() throws InterruptedException {
        // Small capacity and very short cleanup delay to make test fast
        ThreadedLRUCacheStrategy<Integer, String> cache = new ThreadedLRUCacheStrategy<>(3, 20);

        // Insert 3 entries (cache is full)
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // Access entry 2 to make it most recently used
        assertEquals("two", cache.get(2));

        // Insert fourth entry – this should trigger an asynchronous cleanup
        cache.put(4, "four");

        // Wait enough time for the cleanup task to run (twice the delay to be safe)
        Thread.sleep(100);

        // After cleanup, size must be <= capacity and the LRU entry (key 1) must have been removed
        assertEquals(3, cache.size());
        assertFalse(cache.containsKey(1));
        assertTrue(cache.containsKey(2));
        assertTrue(cache.containsKey(3));
        assertTrue(cache.containsKey(4));
    }

    /*** clear and isEmpty behavior ***/
    @Test
    public void testClearAndIsEmpty() {
        ThreadedLRUCacheStrategy<String, String> cache = new ThreadedLRUCacheStrategy<>(2, 30);
        cache.put("a", "A");
        cache.put("b", "B");
        assertFalse(cache.isEmpty());
        assertEquals(2, cache.size());

        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    /*** putAll delegates correctly ***/
    @Test
    public void testPutAll() {
        ThreadedLRUCacheStrategy<String, Integer> cache = new ThreadedLRUCacheStrategy<>(5, 30);
        Map<String, Integer> source = new HashMap<>();
        source.put("x", 100);
        source.put("y", 200);
        source.put("z", 300);

        cache.putAll(source);
        assertEquals(3, cache.size());
        assertEquals(Integer.valueOf(100), cache.get("x"));
        assertEquals(Integer.valueOf(200), cache.get("y"));
        assertEquals(Integer.valueOf(300), cache.get("z"));
    }

    /*** shutdown scheduler after all tests ***/
    @AfterClass
    public static void shutdownScheduler() {
        ThreadedLRUCacheStrategy.shutdown();
    }
}
