package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.AfterClass;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class TTLCacheTest {

    /*** 1. Constructor argument validation ***/
    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsZeroTtl() {
        new TTLCache<>(0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsNegativeTtl() {
        new TTLCache<>(-5);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsTooSmallCleanupInterval() {
        new TTLCache<>(100, -1, 5);
    }

    /*** 2. Basic put / get behavior ***/
    @Test
    public void testPutAndGetSimple() {
        TTLCache<String, String> cache = new TTLCache<>(1000); // 1 second TTL
        assertNull(cache.put("k1", "v1"));
        assertEquals("v1", cache.get("k1"));
        assertEquals(1, cache.size());

        // replace existing key
        assertEquals("v1", cache.put("k1", "v2"));
        assertEquals("v2", cache.get("k1"));
        assertEquals(1, cache.size());
    }

    /*** 3. Expiration handling ***/
    @Test
    public void testEntryExpiresAfterTtl() throws InterruptedException {
        TTLCache<String, String> cache = new TTLCache<>(50, -1, 20); // 50 ms TTL
        cache.put("temp", "value");
        assertEquals("value", cache.get("temp"));
        // wait longer than TTL
        Thread.sleep(70);
        assertNull(cache.get("temp"));
        assertEquals(0, cache.size());
    }

    /*** 4. LRU eviction when maxSize is set ***/
    @Test
    public void testLruEviction() {
        TTLCache<String, String> cache = new TTLCache<>(10000, 2, 60000); // huge TTL, maxSize=2
        cache.put("A", "1");
        cache.put("B", "2");
        // cache now holds A (LRU) and B (MRU)
        assertTrue(cache.containsKey("A"));
        assertTrue(cache.containsKey("B"));

        // access A to make it MRU
        assertEquals("1", cache.get("A"));
        // now order should be B (LRU), A (MRU)

        cache.put("C", "3"); // should evict B
        assertFalse(cache.containsKey("B"));
        assertTrue(cache.containsKey("A"));
        assertTrue(cache.containsKey("C"));
        assertEquals(2, cache.size());
    }

    /*** 5. remove() semantics ***/
    @Test
    public void testRemove() {
        TTLCache<Integer, String> cache = new TTLCache<>(1000);
        cache.put(10, "ten");
        cache.put(20, "twenty");
        assertEquals("ten", cache.remove(10));
        assertNull(cache.get(10));
        assertEquals(1, cache.size());
        assertNull(cache.remove(999)); // non‑existent key
    }

    /*** 6. clear() resets the cache ***/
    @Test
    public void testClear() {
        TTLCache<String, String> cache = new TTLCache<>(1000);
        cache.put("x", "X");
        cache.put("y", "Y");
        assertFalse(cache.isEmpty());
        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
        assertFalse(cache.containsKey("x"));
    }

    /*** 7. containsKey / containsValue with nulls ***/
    @Test
    public void testContainsKeyAndValue() {
        TTLCache<String, String> cache = new TTLCache<>(1000);
        cache.put(null, null);
        cache.put("k", null);
        cache.put(null, "v"); // overwrites previous null key entry

        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
        assertFalse(cache.containsValue("missing"));
    }

    /*** 8. keySet() and values() collections ***/
    @Test
    public void testKeySetAndValues() {
        TTLCache<String, Integer> cache = new TTLCache<>(1000);
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);

        Set<String> keys = cache.keySet();
        Collection<Integer> vals = cache.values();

        assertEquals(new HashSet<>(Arrays.asList("one", "two", "three")), keys);
        assertTrue(vals.containsAll(Arrays.asList(1, 2, 3)));
        assertEquals(3, keys.size());
        assertEquals(3, vals.size());
    }

    /*** 9. entrySet iterator removal ***/
    @Test
    public void testEntrySetIteratorRemove() {
        TTLCache<String, String> cache = new TTLCache<>(1000);
        cache.put("a", "A");
        cache.put("b", "B");
        cache.put("c", "C");

        Iterator<Map.Entry<String, String>> it = cache.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, String> e = it.next();
            if ("b".equals(e.getKey())) {
                it.remove(); // should remove entry "b"
            }
        }

        assertEquals(2, cache.size());
        assertFalse(cache.containsKey("b"));
        assertTrue(cache.containsKey("a"));
        assertTrue(cache.containsKey("c"));
    }

    /*** 10. equals() and hashCode() consistency ***/
    @Test
    public void testEqualsAndHashCode() {
        TTLCache<String, String> c1 = new TTLCache<>(1000);
        TTLCache<String, String> c2 = new TTLCache<>(1000);
        c1.put("k1", "v1");
        c1.put("k2", "v2");
        c2.put("k1", "v1");
        c2.put("k2", "v2");

        // Equality with another TTLCache
        assertTrue(c1.equals(c2));
        assertTrue(c2.equals(c1));
        assertEquals(c1.hashCode(), c2.hashCode());

        // Equality with a plain HashMap
        Map<String, String> plain = new HashMap<>();
        plain.put("k1", "v1");
        plain.put("k2", "v2");
        assertTrue(c1.equals(plain));
        assertTrue(plain.equals(c1)); // HashMap's equals implementation also works
    }

    /*** 11. toString() representation ***/
    @Test
    public void testToString() {
        TTLCache<String, Integer> cache = new TTLCache<>(1000);
        cache.put("x", 10);
        cache.put("y", 20);
        cache.put("z", 30);
        // Insertion order = iteration order (LRU list tail)
        String s = cache.toString();
        // The exact ordering depends on internal list, but with our inserts it should be {x=10, y=20, z=30}
        assertTrue(s.startsWith("{"));
        assertTrue(s.endsWith("}"));
        assertTrue(s.contains("x=10"));
        assertTrue(s.contains("y=20"));
        assertTrue(s.contains("z=30"));
        // Ensure commas are placed correctly
        assertTrue(s.contains(", "));
    }

    /*** 12. purgeExpiredEntries via background task (indirect) ***/
    @Test
    public void testBackgroundPurgeRemovesExpiredEntries() throws Exception {
        // Use a very short cleanup interval to trigger the scheduled task quickly
        TTLCache<String, String> cache = new TTLCache<>(30, -1, 20);
        cache.put("old", "value");
        Thread.sleep(50); // wait for entry to become stale and for purge task to run
        // After purge the entry should be gone
        assertFalse(cache.containsKey("old"));
        assertEquals(0, cache.size());
    }

    /*** Clean up the shared scheduler after all tests ***/
    @AfterClass
    public static void shutdownScheduler() {
        TTLCache.shutdown();
    }
}
