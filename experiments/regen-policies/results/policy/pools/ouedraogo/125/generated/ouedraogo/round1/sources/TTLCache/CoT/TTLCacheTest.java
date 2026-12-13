package com.cedarsoftware.util;

import org.junit.AfterClass;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.Collection;

import static org.junit.Assert.*;

public class TTLCacheTest {

    /*** 1. Constructor validation ***/
    @Test(expected = IllegalArgumentException.class)
    public void testConstructorInvalidTTL() {
        new TTLCache<>(0); // ttl must be at least 1 ms
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorInvalidCleanupInterval() {
        new TTLCache<>(100, -1, 5); // cleanup interval must be at least 10 ms
    }

    /*** 2. Basic put / get / size ***/
    @Test
    public void testPutAndGetBasic() {
        TTLCache<String, String> cache = new TTLCache<>(1000);
        assertNull(cache.put("a", "alpha"));
        assertEquals("alpha", cache.get("a"));
        assertEquals(1, cache.size());
    }

    /*** 3. Null key and null value handling ***/
    @Test
    public void testPutNullKeyAndValue() {
        TTLCache<String, String> cache = new TTLCache<>(1000);
        cache.put(null, null);
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
        assertNull(cache.get(null));
        assertEquals(1, cache.size());
    }

    /*** 4. Expiration behavior ***/
    @Test
    public void testExpiration() throws InterruptedException {
        // ttl 50 ms, cleanup interval 20 ms
        TTLCache<String, String> cache = new TTLCache<>(50, -1, 20);
        cache.put("temp", "value");
        assertEquals("value", cache.get("temp"));
        Thread.sleep(120); // wait for ttl to expire and purge task to run
        assertNull(cache.get("temp"));
        assertEquals(0, cache.size());
        assertFalse(cache.containsKey("temp"));
    }

    /*** 5. LRU eviction when maxSize is set ***/
    @Test
    public void testLRUEviction() {
        TTLCache<String, String> cache = new TTLCache<>(1000, 2);
        cache.put("one", "1");
        cache.put("two", "2");
        cache.put("three", "3"); // should evict "one"

        assertEquals(2, cache.size());
        assertFalse(cache.containsKey("one"));
        assertTrue(cache.containsKey("two"));
        assertTrue(cache.containsKey("three"));
    }

    /*** 6. Remove operation ***/
    @Test
    public void testRemove() {
        TTLCache<String, String> cache = new TTLCache<>(1000);
        cache.put("key", "val");
        assertEquals("val", cache.remove("key"));
        assertNull(cache.remove("key")); // removing non‑existent key
        assertEquals(0, cache.size());
    }

    /*** 7. Clear operation ***/
    @Test
    public void testClear() {
        TTLCache<String, String> cache = new TTLCache<>(1000);
        cache.put("a", "1");
        cache.put("b", "2");
        assertEquals(2, cache.size());
        cache.clear();
        assertTrue(cache.isEmpty());
    }

    /*** 8. containsKey / containsValue edge cases ***/
    @Test
    public void testContainsKeyAndValue() throws InterruptedException {
        TTLCache<String, String> cache = new TTLCache<>(50, -1, 20);
        cache.put("k1", "v1");
        cache.put("k2", null);
        assertTrue(cache.containsKey("k1"));
        assertTrue(cache.containsValue("v1"));
        assertTrue(cache.containsKey("k2"));
        assertTrue(cache.containsValue(null));

        Thread.sleep(120); // let entries expire
        assertFalse(cache.containsKey("k1"));
        assertFalse(cache.containsValue("v1"));
    }

    /*** 9. putAll ***/
    @Test
    public void testPutAll() {
        TTLCache<String, Integer> cache = new TTLCache<>(1000);
        Map<String, Integer> source = new HashMap<>();
        source.put("x", 10);
        source.put("y", 20);
        cache.putAll(source);
        assertEquals(2, cache.size());
        assertEquals(Integer.valueOf(10), cache.get("x"));
        assertEquals(Integer.valueOf(20), cache.get("y"));
    }

    /*** 10. EntrySet iterator remove ***/
    @Test
    public void testEntrySetIterationAndRemove() {
        TTLCache<String, String> cache = new TTLCache<>(1000);
        cache.put("a", "1");
        cache.put("b", "2");
        cache.put("c", "3");

        int count = 0;
        for (Map.Entry<String, String> e : cache.entrySet()) {
            count++;
            if ("b".equals(e.getKey())) {
                // remove via iterator
                cache.entrySet().iterator().remove(); // this line is just to illustrate usage; actual removal is done below
            }
        }
        assertEquals(3, count);

        // proper removal using iterator
        java.util.Iterator<Map.Entry<String, String>> it = cache.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, String> e = it.next();
            if ("b".equals(e.getKey())) {
                it.remove();
            }
        }
        assertFalse(cache.containsKey("b"));
        assertEquals(2, cache.size());
    }

    /*** 11. equals and hashCode ***/
    @Test
    public void testEqualsAndHashCode() {
        TTLCache<String, String> cache = new TTLCache<>(1000);
        cache.put("k1", "v1");
        cache.put("k2", "v2");

        Map<String, String> other = new HashMap<>();
        other.put("k1", "v1");
        other.put("k2", "v2");

        assertTrue(cache.equals(other));
        assertEquals(other.hashCode(), cache.hashCode());
    }

    /*** 12. toString format ***/
    @Test
    public void testToString() {
        TTLCache<String, Integer> cache = new TTLCache<>(1000);
        cache.put("one", 1);
        cache.put("two", 2);
        String s = cache.toString();
        // The order is not guaranteed, but both entries must appear.
        assertTrue(s.startsWith("{"));
        assertTrue(s.endsWith("}"));
        assertTrue(s.contains("one=1"));
        assertTrue(s.contains("two=2"));
    }

    /*** 13. put returns previous value ***/
    @Test
    public void testPutReturnsPrevious() {
        TTLCache<String, String> cache = new TTLCache<>(1000);
        assertNull(cache.put("k", "v1"));
        assertEquals("v1", cache.put("k", "v2"));
        assertEquals("v2", cache.get("k"));
    }

    /*** 14. keySet and values reflect current entries ***/
    @Test
    public void testKeySetAndValues() {
        TTLCache<String, String> cache = new TTLCache<>(1000);
        cache.put("a", "A");
        cache.put("b", "B");
        Set<String> keys = cache.keySet();
        Collection<String> values = cache.values();
        assertTrue(keys.contains("a"));
        assertTrue(keys.contains("b"));
        assertTrue(values.contains("A"));
        assertTrue(values.contains("B"));
    }

    /*** 15. isEmpty and size after operations ***/
    @Test
    public void testIsEmptyAndSize() {
        TTLCache<String, String> cache = new TTLCache<>(1000);
        assertTrue(cache.isEmpty());
        cache.put("x", "X");
        assertFalse(cache.isEmpty());
        assertEquals(1, cache.size());
        cache.remove("x");
        assertTrue(cache.isEmpty());
    }

    /*** 16. shutdown scheduler after all tests ***/
    @AfterClass
    public static void tearDown() {
        TTLCache.shutdown();
    }
}
