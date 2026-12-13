package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import com.cedarsoftware.util.LRUCache.StrategyType;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class LRUCacheTest {

    // ---------- basic contract tests (both strategies) ----------
    @Test
    public void testLockingStrategyBasicOperations() {
        LRUCache<String, Integer> cache = new LRUCache<>(3); // default LOCKING
        assertEquals(3, cache.getCapacity());

        // put and get
        assertNull(cache.put("a", 1));
        assertEquals(Integer.valueOf(1), cache.get("a"));
        assertNull(cache.put("b", 2));
        assertNull(cache.put("c", 3));

        // size & contains
        assertEquals(3, cache.size());
        assertTrue(cache.containsKey("b"));
        assertTrue(cache.containsValue(3));

        // remove
        assertEquals(Integer.valueOf(2), cache.remove("b"));
        assertFalse(cache.containsKey("b"));
        assertEquals(2, cache.size());

        // clear
        cache.clear();
        assertTrue(cache.isEmpty());
    }

    @Test
    public void testThreadedStrategyBasicOperations() {
        LRUCache<String, String> cache = new LRUCache<>(2, StrategyType.THREADED);
        assertEquals(2, cache.getCapacity());

        cache.put("x", "X");
        cache.put("y", "Y");
        assertEquals("X", cache.get("x"));
        assertEquals("Y", cache.get("y"));

        // Adding a third entry should trigger async eviction
        cache.put("z", "Z");
        // give the background thread time to clean up (cleanup delay = 10ms)
        try { Thread.sleep(50); } catch (InterruptedException ignored) {}

        assertEquals(2, cache.size());
        // The least-recently used ("x") should have been evicted
        assertNull(cache.get("x"));
        assertEquals("Y", cache.get("y"));
        assertEquals("Z", cache.get("z"));
    }

    // ---------- null key/value handling ----------
    @Test
    public void testNullKeyAndValueLocking() {
        LRUCache<String, String> cache = new LRUCache<>(2);
        assertNull(cache.put(null, "nullKey"));
        assertEquals("nullKey", cache.get(null));

        assertNull(cache.put("nullVal", null));
        assertNull(cache.get("nullVal"));
    }

    @Test
    public void testNullKeyAndValueThreaded() {
        LRUCache<String, String> cache = new LRUCache<>(2, StrategyType.THREADED);
        cache.put(null, "nullKey");
        assertEquals("nullKey", cache.get(null));

        cache.put("nullVal", null);
        assertNull(cache.get("nullVal"));
    }

    // ---------- eviction order ----------
    @Test
    public void testLockingEvictionOrder() {
        LRUCache<Integer, String> cache = new LRUCache<>(2);
        cache.put(1, "one");
        cache.put(2, "two");
        // access 1 to make it most-recently used
        cache.get(1);
        // add third entry, should evict 2 (least recently used)
        cache.put(3, "three");

        assertEquals(2, cache.size());
        assertNull(cache.get(2));
        assertEquals("one", cache.get(1));
        assertEquals("three", cache.get(3));
    }

    @Test
    public void testThreadedEvictionOrderAsync() throws Exception {
        LRUCache<Integer, String> cache = new LRUCache<>(2, StrategyType.THREADED);
        cache.put(1, "one");
        cache.put(2, "two");
        // access 1 to make it MRU
        cache.get(1);
        // put third entry, eviction will happen asynchronously
        cache.put(3, "three");

        // wait for asynchronous cleanup
        Thread.sleep(100);

        assertEquals(2, cache.size());
        assertNull(cache.get(2)); // 2 should be evicted
        assertEquals("one", cache.get(1));
        assertEquals("three", cache.get(3));
    }

    // ---------- collection view consistency ----------
    @Test
    public void testKeySetAndValuesReflectCurrentState() {
        LRUCache<String, Integer> cache = new LRUCache<>(3);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);
        cache.put("d", 4); // should evict "a"

        Set<String> keys = cache.keySet();
        Collection<Integer> values = cache.values();

        assertEquals(3, keys.size());
        assertFalse(keys.contains("a"));
        assertTrue(keys.containsAll(Arrays.asList("b", "c", "d")));

        assertEquals(3, values.size());
        assertTrue(values.containsAll(Arrays.asList(2, 3, 4)));
    }

    @Test
    public void testEntrySetIterationAndRemove() {
        LRUCache<String, String> cache = new LRUCache<>(2);
        cache.put("k1", "v1");
        cache.put("k2", "v2");

        Iterator<Map.Entry<String, String>> it = cache.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, String> e = it.next();
            if (e.getKey().equals("k1")) {
                it.remove();
            }
        }

        assertEquals(1, cache.size());
        assertFalse(cache.containsKey("k1"));
        assertTrue(cache.containsKey("k2"));
    }

    // ---------- equals, hashCode and toString ----------
    @Test
    public void testEqualsAndHashCodeAgainstPlainMap() {
        LRUCache<String, String> cache = new LRUCache<>(5);
        cache.put("x", "X");
        cache.put("y", "Y");

        Map<String, String> plain = new HashMap<>();
        plain.put("x", "X");
        plain.put("y", "Y");

        assertTrue(cache.equals(plain));
        assertEquals(cache.hashCode(), plain.hashCode());
        assertEquals(cache.toString(), plain.toString());
    }

    @Test
    public void testEqualsSelfAndDifferentType() {
        LRUCache<Integer, Integer> cache = new LRUCache<>(2);
        cache.put(1, 10);
        cache.put(2, 20);

        assertTrue(cache.equals(cache)); // reflexive
        assertFalse(cache.equals(null));
        assertFalse(cache.equals("not a map"));
    }

    // ---------- putAll and bulk operations ----------
    @Test
    public void testPutAllRespectsCapacity() {
        LRUCache<String, String> cache = new LRUCache<>(2);
        Map<String, String> source = new LinkedHashMap<>();
        source.put("a", "A");
        source.put("b", "B");
        source.put("c", "C");

        cache.putAll(source);
        // After putAll, the cache should contain only the most recent 2 entries (b and c)
        assertEquals(2, cache.size());
        assertNull(cache.get("a"));
        assertEquals("B", cache.get("b"));
        assertEquals("C", cache.get("c"));
    }

    // ---------- shutdown (no‑op) ----------
    @Test
    public void testShutdownDoesNotThrow() {
        LRUCache<String, String> cache = new LRUCache<>(2, StrategyType.THREADED);
        // The method is deprecated but should be callable without exception
        cache.shutdown();
    }

    // ---------- capacity accessor ----------
    @Test
    public void testGetCapacityMatchesConstructor() {
        LRUCache<Integer, Integer> lockCache = new LRUCache<>(7);
        assertEquals(7, lockCache.getCapacity());

        LRUCache<Integer, Integer> threadCache = new LRUCache<>(9, StrategyType.THREADED);
        assertEquals(9, threadCache.getCapacity());

        LRUCache<Integer, Integer> threadCacheWithDelay = new LRUCache<>(4, 5);
        assertEquals(4, threadCacheWithDelay.getCapacity());
    }
}
