package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategyTest {

    @Test
    public void testPutAndGetBasic() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(5);
        assertNull(cache.put("a", "alpha"));
        assertEquals("alpha", cache.get("a"));
        assertNull(cache.put(null, "nullKey"));
        assertEquals("nullKey", cache.get(null));
        assertNull(cache.put("b", null));
        assertNull(cache.get("b"));
        assertEquals(3, cache.size());
    }

    @Test
    public void testLRUEviction() {
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put(1, "one");
        cache.put(2, "two");
        // cache is full, next put should evict LRU (key 1)
        cache.put(3, "three");
        assertNull(cache.get(1));
        assertEquals("two", cache.get(2));
        assertEquals("three", cache.get(3));
        assertEquals(2, cache.size());
    }

    @Test
    public void testAccessUpdatesOrder() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("first", "1");
        cache.put("second", "2");
        cache.put("third", "3");
        // access "first" to make it most-recent
        assertEquals("1", cache.get("first"));
        // adding a new entry should evict "second" (the LRU now)
        cache.put("fourth", "4");
        assertNull(cache.get("second"));
        assertEquals("1", cache.get("first"));
        assertEquals("3", cache.get("third"));
        assertEquals("4", cache.get("fourth"));
    }

    @Test
    public void testRemove() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("x", 10);
        cache.put("y", 20);
        assertEquals(Integer.valueOf(10), cache.remove("x"));
        assertNull(cache.get("x"));
        assertEquals(1, cache.size());
        // remove non‑existent key
        assertNull(cache.remove("nonexistent"));
    }

    @Test
    public void testClear() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("a", "A");
        cache.put("b", "B");
        assertFalse(cache.isEmpty());
        cache.clear();
        assertTrue(cache.isEmpty());
        assertNull(cache.get("a"));
        assertEquals(0, cache.size());
    }

    @Test
    public void testContainsKeyAndValue() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("k1", "v1");
        cache.put(null, null);
        assertTrue(cache.containsKey("k1"));
        assertTrue(cache.containsKey(null));
        assertFalse(cache.containsKey("missing"));
        assertTrue(cache.containsValue("v1"));
        assertTrue(cache.containsValue(null));
        assertFalse(cache.containsValue("missing"));
    }

    @Test
    public void testContainsValueSelfReference() {
        LockingLRUCacheStrategy<Object, Object> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("self", cache);
        assertTrue(cache.containsValue(cache));
        // also test key self‑reference
        cache.clear();
        cache.put(cache, "value");
        assertTrue(cache.containsKey(cache));
    }

    @Test
    public void testEntrySetOrderReflectsLRU() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("a", "A");
        cache.put("b", "B");
        cache.put("c", "C");
        // Access "a" => order should be a, c, b (most recent first)
        cache.get("a");
        Set<Map.Entry<String, String>> entrySet = cache.entrySet();
        Iterator<Map.Entry<String, String>> it = entrySet.iterator();
        Map.Entry<String, String> e1 = it.next();
        Map.Entry<String, String> e2 = it.next();
        Map.Entry<String, String> e3 = it.next();
        assertEquals("a", e1.getKey());
        assertEquals("c", e2.getKey());
        assertEquals("b", e3.getKey());
    }

    @Test
    public void testKeySetAndValues() {
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        // Access 2 to move it to front
        cache.get(2);
        Set<Integer> keys = cache.keySet();
        Iterator<Integer> kit = keys.iterator();
        assertEquals(Integer.valueOf(2), kit.next());
        assertEquals(Integer.valueOf(1), kit.next());
        assertEquals(Integer.valueOf(3), kit.next());

        Collection<String> values = cache.values();
        Iterator<String> vit = values.iterator();
        assertEquals("two", vit.next());
        assertEquals("one", vit.next());
        assertEquals("three", vit.next());
    }

    @Test
    public void testEqualsAndHashCode() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("x", 1);
        cache.put("y", 2);
        cache.put("z", 3);

        Map<String, Integer> other = new LinkedHashMap<>();
        other.put("x", 1);
        other.put("y", 2);
        other.put("z", 3);

        assertTrue(cache.equals(other));
        assertEquals(other.hashCode(), cache.hashCode());

        // modify order in other (LinkedHashMap preserves insertion order)
        other.clear();
        other.put("z", 3);
        other.put("y", 2);
        other.put("x", 1);
        assertFalse(cache.equals(other));
    }

    @Test
    public void testToStringSelfReference() {
        LockingLRUCacheStrategy<Object, Object> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("selfKey", cache);
        cache.put(cache, "selfValue");
        String s = cache.toString();
        // Both occurrences of the cache instance should be replaced with the placeholder
        assertTrue(s.contains("(this Collection)"));
        // Ensure the placeholder appears exactly twice (once for key, once for value)
        int count = s.split("\\(this Collection\\)").length - 1;
        assertEquals(2, count);
    }

    @Test
    public void testPutAll() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(5);
        Map<String, String> source = new LinkedHashMap<>();
        source.put("a", "A");
        source.put("b", "B");
        source.put("c", "C");
        cache.putAll(source);
        assertEquals(3, cache.size());
        assertEquals("A", cache.get("a"));
        assertEquals("B", cache.get("b"));
        assertEquals("C", cache.get("c"));
    }

    @Test
    public void testHashCodeConsistencyAfterMutations() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        int hash1 = cache.hashCode();
        cache.put("k3", "v3");
        int hash2 = cache.hashCode();
        assertNotEquals(hash1, hash2);
        cache.remove("k1");
        int hash3 = cache.hashCode();
        assertNotEquals(hash2, hash3);
    }
}
