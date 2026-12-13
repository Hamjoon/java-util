package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategyTest {

    /* ----------------------------------------------------------------------
     * Public API extraction
     * ---------------------------------------------------------------------- */
    // Constructor
    // public LockingLRUCacheStrategy(int capacity)

    // Map interface implementations
    // public V get(Object key)
    // public V put(K key, V value)
    // public void putAll(Map<? extends K, ? extends V> m)
    // public V remove(Object key)
    // public void clear()
    // public int size()
    // public boolean isEmpty()
    // public boolean containsKey(Object key)
    // public boolean containsValue(Object value)
    // public Set<Map.Entry<K, V>> entrySet()
    // public Set<K> keySet()
    // public Collection<V> values()
    // public boolean equals(Object o)
    // public String toString()
    // public int hashCode()


    /* ----------------------------------------------------------------------
     * Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testConstructorNegativeCapacity() {
        try {
            new LockingLRUCacheStrategy<String, String>(-1);
            fail("Expected IllegalArgumentException for negative capacity");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testPutAndGetBasic() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(10);
        assertNull(cache.put("key1", "value1"));
        assertEquals("value1", cache.get("key1"));
        assertEquals(1, cache.size());
    }

    @Test
    public void testPutReturnsPreviousValue() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(5);
        assertNull(cache.put("k", "v1"));
        assertEquals("v1", cache.put("k", "v2")); // returns previous value (now v2 is stored)
        assertEquals("v2", cache.get("k"));
    }

    @Test
    public void testEvictionWhenCapacityExceeded() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("a", "1");
        cache.put("b", "2");
        // cache is full, next put should evict LRU ("a")
        cache.put("c", "3");
        assertNull(cache.get("a"));
        assertEquals("2", cache.get("b"));
        assertEquals("3", cache.get("c"));
        assertEquals(2, cache.size());
    }

    @Test
    public void testGetUpdatesLruOrder() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("first", "1");
        cache.put("second", "2");
        cache.put("third", "3");

        // Access "first" – it should become most-recently used
        assertEquals("1", cache.get("first"));

        // The entrySet iteration order should now be: first, third, second
        List<String> keysInOrder = new ArrayList<>();
        for (Map.Entry<String, String> e : cache.entrySet()) {
            keysInOrder.add(e.getKey());
        }
        assertEquals(Arrays.asList("first", "third", "second"), keysInOrder);
    }

    @Test
    public void testRemove() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(5);
        cache.put("x", "xVal");
        cache.put("y", "yVal");
        assertEquals("xVal", cache.remove("x"));
        assertNull(cache.get("x"));
        assertFalse(cache.containsKey("x"));
        assertEquals(1, cache.size());
    }

    @Test
    public void testClear() {
        LockingLRUCacheStrategy<Integer, Integer> cache = new LockingLRUCacheStrategy<>(5);
        cache.put(1, 10);
        cache.put(2, 20);
        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test
    public void testSizeAndIsEmpty() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        assertTrue(cache.isEmpty());
        cache.put("a", "A");
        assertFalse(cache.isEmpty());
        assertEquals(1, cache.size());
    }

    @Test
    public void testContainsKeyAndContainsValue() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("k1", "v1");
        cache.put(null, null);
        assertTrue(cache.containsKey("k1"));
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue("v1"));
        assertTrue(cache.containsValue(null));
        assertFalse(cache.containsKey("missing"));
        assertFalse(cache.containsValue("missing"));
    }

    @Test
    public void testEntrySetOrder() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(4);
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);
        // Most recent is "three"
        Set<Map.Entry<String, Integer>> entrySet = cache.entrySet();
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        Map.Entry<String, Integer> first = it.next();
        assertEquals("three", first.getKey());
        assertEquals(Integer.valueOf(3), first.getValue());
    }

    @Test
    public void testKeySetAndValuesOrder() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("a", "A");
        cache.put("b", "B");
        cache.put("c", "C");
        // Access "a" to move it to front
        cache.get("a");

        List<String> keys = new ArrayList<>(cache.keySet());
        List<String> values = new ArrayList<>(cache.values());

        assertEquals(Arrays.asList("a", "c", "b"), keys);
        assertEquals(Arrays.asList("A", "C", "B"), values);
    }

    @Test
    public void testEqualsAndHashCode() {
        LockingLRUCacheStrategy<String, String> cache1 = new LockingLRUCacheStrategy<>(5);
        LockingLRUCacheStrategy<String, String> cache2 = new LockingLRUCacheStrategy<>(5);
        Map<String, String> reference = new HashMap<>();

        cache1.put("k1", "v1");
        cache1.put("k2", "v2");
        cache2.put("k1", "v1");
        cache2.put("k2", "v2");
        reference.put("k1", "v1");
        reference.put("k2", "v2");

        assertTrue(cache1.equals(cache2));
        assertTrue(cache2.equals(reference));
        assertEquals(cache1.hashCode(), cache2.hashCode());
        assertEquals(cache1.hashCode(), reference.hashCode());

        // Change one entry – equality should break
        cache2.put("k2", "different");
        assertFalse(cache1.equals(cache2));
    }

    @Test
    public void testToStringSelfReference() {
        LockingLRUCacheStrategy<Object, Object> cache = new LockingLRUCacheStrategy<>(2);
        cache.put(cache, cache); // both key and value reference the cache itself
        String s = cache.toString();
        // Expected format: {(this Collection)=(this Collection)}
        assertTrue(s.contains("(this Collection)=(this Collection)"));
    }

    @Test
    public void testPutAllAndNullMap() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(5);
        Map<String, String> source = new HashMap<>();
        source.put("a", "A");
        source.put("b", "B");
        cache.putAll(source);
        assertEquals(2, cache.size());
        assertEquals("A", cache.get("a"));
        assertEquals("B", cache.get("b"));

        try {
            cache.putAll(null);
            fail("Expected NullPointerException when calling putAll with null");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testNullKeyAndValueHandling() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put(null, "nullKey");
        cache.put("nullValue", null);
        assertEquals("nullKey", cache.get(null));
        assertNull(cache.get("nullValue"));
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
    }

    @Test
    public void testHashCodeConsistencyAfterMutations() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(4);
        cache.put("x", 1);
        cache.put("y", 2);
        int hash1 = cache.hashCode();

        cache.put("z", 3); // mutate
        int hash2 = cache.hashCode();

        assertNotEquals(hash1, hash2);
    }

    /* ----------------------------------------------------------------------
     * Additional edge cases for internal behavior (non‑public but observable)
     * ---------------------------------------------------------------------- */

    @Test
    public void testEvictionDoesNotReturnRemovedNodeOnEmptyCache() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(0);
        // capacity zero means any put should immediately evict the inserted node
        cache.put("a", "A");
        assertTrue(cache.isEmpty());
        assertNull(cache.get("a"));
    }
}
