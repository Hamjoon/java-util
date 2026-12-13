package com.cedarsoftware.util;

import org.junit.AfterClass;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class TTLCacheTest {

    @AfterClass
    public static void shutdownScheduler() {
        // Ensure the shared scheduler does not keep the JVM alive after tests
        TTLCache.shutdown();
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsZeroTtl() {
        new TTLCache<>(0L);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsNegativeCleanupInterval() {
        new TTLCache<>(100L, -1, 5L);
    }

    @Test
    public void testPutAndGetBasic() {
        TTLCache<String, String> cache = new TTLCache<>(5000L);
        assertNull(cache.put("k1", "v1"));
        assertEquals("v1", cache.get("k1"));
        assertEquals(1, cache.size());
        assertFalse(cache.isEmpty());
    }

    @Test
    public void testPutReturnsPreviousValue() {
        TTLCache<String, String> cache = new TTLCache<>(5000L);
        cache.put("k", "v1");
        assertEquals("v1", cache.put("k", "v2"));
        assertEquals("v2", cache.get("k"));
    }

    @Test
    public void testExpiration() throws InterruptedException {
        TTLCache<String, String> cache = new TTLCache<>(30L); // 30 ms TTL
        cache.put("short", "lived");
        Thread.sleep(40L); // wait past TTL
        assertNull(cache.get("short"));
        assertEquals(0, cache.size());
        assertFalse(cache.containsKey("short"));
    }

    @Test
    public void testLruEviction() {
        // TTL large enough that entries do not expire during the test
        TTLCache<String, String> cache = new TTLCache<>(10000L, 2);
        cache.put("first", "1");
        cache.put("second", "2");
        // Access "first" to make it most-recently used
        assertEquals("1", cache.get("first"));
        // Adding third entry should evict "second"
        cache.put("third", "3");

        assertEquals(2, cache.size());
        assertTrue(cache.containsKey("first"));
        assertTrue(cache.containsKey("third"));
        assertFalse(cache.containsKey("second"));
    }

    @Test
    public void testClear() {
        TTLCache<Integer, Integer> cache = new TTLCache<>(1000L);
        cache.put(1, 10);
        cache.put(2, 20);
        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
        assertFalse(cache.containsKey(1));
    }

    @Test
    public void testContainsKeyAndValue() {
        TTLCache<String, String> cache = new TTLCache<>(1000L);
        cache.put("a", "alpha");
        cache.put("b", "beta");
        assertTrue(cache.containsKey("a"));
        assertTrue(cache.containsValue("beta"));
        assertFalse(cache.containsKey("c"));
        assertFalse(cache.containsValue("gamma"));
    }

    @Test
    public void testPutAll() {
        TTLCache<String, Integer> cache = new TTLCache<>(1000L);
        Map<String, Integer> source = new HashMap<>();
        source.put("x", 1);
        source.put("y", 2);
        cache.putAll(source);
        assertEquals(2, cache.size());
        assertEquals(Integer.valueOf(1), cache.get("x"));
        assertEquals(Integer.valueOf(2), cache.get("y"));
    }

    @Test
    public void testKeySetAndValues() {
        TTLCache<String, String> cache = new TTLCache<>(1000L);
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        Set<String> keys = cache.keySet();
        Collection<String> values = cache.values();

        assertEquals(new HashSet<>(Arrays.asList("k1", "k2")), keys);
        assertTrue(values.containsAll(Arrays.asList("v1", "v2")));
        assertEquals(2, values.size());
    }

    @Test
    public void testEntrySetIteratorRemove() {
        TTLCache<String, String> cache = new TTLCache<>(1000L);
        cache.put("one", "1");
        cache.put("two", "2");
        cache.put("three", "3");

        Iterator<Map.Entry<String, String>> it = cache.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, String> e = it.next();
            if ("two".equals(e.getKey())) {
                it.remove();
            }
        }

        assertEquals(2, cache.size());
        assertFalse(cache.containsKey("two"));
        assertNull(cache.get("two"));
    }

    @Test
    public void testEqualsAndHashCode() {
        TTLCache<String, Integer> cache1 = new TTLCache<>(1000L);
        TTLCache<String, Integer> cache2 = new TTLCache<>(1000L);
        cache1.put("a", 1);
        cache1.put("b", 2);
        cache2.put("a", 1);
        cache2.put("b", 2);

        // Same entries and same insertion order → equal
        assertTrue(cache1.equals(cache2));
        assertEquals(cache1.hashCode(), cache2.hashCode());

        // Equality with a plain HashMap
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        assertTrue(cache1.equals(map));
        assertTrue(map.equals(cache1)); // Map's equals also works
    }

    @Test
    public void testToStringFormat() {
        TTLCache<String, String> cache = new TTLCache<>(1000L);
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        String s = cache.toString();
        // The string should start with '{' and end with '}'
        assertTrue(s.startsWith("{"));
        assertTrue(s.endsWith("}"));
        // Should contain both key=value pairs separated by a comma
        assertThat(s, Matchers.allOf(
                Matchers.containsString("k1=v1"),
                Matchers.containsString("k2=v2")
        ));
        // Order is not guaranteed, but both entries must be present
        assertTrue(s.contains("k1=v1"));
        assertTrue(s.contains("k2=v2"));
    }

    @Test
    public void testNullKeyAndValueSupport() {
        TTLCache<String, String> cache = new TTLCache<>(1000L);
        cache.put(null, "nullKey");
        cache.put("nullValue", null);
        assertEquals("nullKey", cache.get(null));
        assertNull(cache.get("nullValue"));
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
        // Removal works for null key
        assertEquals("nullKey", cache.remove(null));
        assertFalse(cache.containsKey(null));
    }

    @Test
    public void testRemoveDirectly() {
        TTLCache<Integer, String> cache = new TTLCache<>(1000L);
        cache.put(10, "ten");
        cache.put(20, "twenty");
        assertEquals("ten", cache.remove(10));
        assertNull(cache.get(10));
        assertEquals(1, cache.size());
        assertFalse(cache.containsKey(10));
    }

    @Test
    public void testPurgeViaContainsKeyWhenExpired() throws InterruptedException {
        TTLCache<String, String> cache = new TTLCache<>(30L);
        cache.put("temp", "value");
        Thread.sleep(40L);
        // containsKey should purge the expired entry and return false
        assertFalse(cache.containsKey("temp"));
        assertEquals(0, cache.size());
    }
}
