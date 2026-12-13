package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategyTest {

    /** Helper that extracts the keys from the cache's entrySet in iteration order. */
    private static <K, V> List<K> keysInOrder(LockingLRUCacheStrategy<K, V> cache) {
        List<K> list = new ArrayList<>();
        for (Map.Entry<K, V> e : cache.entrySet()) {
            list.add(e.getKey());
        }
        return list;
    }

    /** Helper that extracts the values from the cache's values() collection in iteration order. */
    private static <K, V> List<V> valuesInOrder(LockingLRUCacheStrategy<K, V> cache) {
        return new ArrayList<>(cache.values());
    }

    @Test
    public void testPutAndEviction() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);
        assertNull(cache.put("A", "alpha"));
        assertNull(cache.put("B", "beta"));
        assertEquals(2, cache.size());
        assertTrue(cache.containsKey("A"));
        assertTrue(cache.containsKey("B"));

        // Adding a third entry should evict the least‑recently used ("A")
        assertNull(cache.put("C", "gamma"));
        assertEquals(2, cache.size());
        assertFalse(cache.containsKey("A"));
        assertTrue(cache.containsKey("B"));
        assertTrue(cache.containsKey("C"));

        // Order should be most‑recent first: C then B
        List<String> expectedOrder = Arrays.asList("C", "B");
        assertEquals(expectedOrder, keysInOrder(cache));
    }

    @Test
    public void testGetUpdatesOrder() {
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // Initial order after puts: 3 (MRU), 2, 1 (LRU)
        assertEquals(Arrays.asList(3, 2, 1), keysInOrder(cache));

        // Access key 1 – it should become most recent
        assertEquals("one", cache.get(1));
        assertEquals(Arrays.asList(1, 3, 2), keysInOrder(cache));
    }

    @Test
    public void testRemove() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("x", 10);
        cache.put("y", 20);
        cache.put("z", 30);

        // Remove middle entry
        Integer removed = cache.remove("y");
        assertEquals(Integer.valueOf(20), removed);
        assertEquals(2, cache.size());
        assertFalse(cache.containsKey("y"));

        // Remaining order should be most‑recent first: z then x
        assertEquals(Arrays.asList("z", "x"), keysInOrder(cache));
    }

    @Test
    public void testClear() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(5);
        cache.put("a", "A");
        cache.put("b", "B");
        assertFalse(cache.isEmpty());

        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
        assertTrue(cache.entrySet().isEmpty());
    }

    @Test
    public void testContainsKeyAndValueWithNulls() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put(null, null);
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
    }

    @Test
    public void testEntrySetKeySetValuesOrder() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(4);
        cache.put("first", 1);
        cache.put("second", 2);
        cache.put("third", 3);

        // Expected order: third (most recent), second, first
        List<String> expectedKeys = Arrays.asList("third", "second", "first");
        List<Integer> expectedValues = Arrays.asList(3, 2, 1);

        assertEquals(expectedKeys, keysInOrder(cache));
        assertEquals(expectedValues, valuesInOrder(cache));

        Set<String> keySet = cache.keySet();
        assertEquals(new LinkedHashSet<>(expectedKeys), keySet);
    }

    @Test
    public void testEqualsAndHashCode() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("a", "A");
        cache.put("b", "B");
        cache.put("c", "C");

        // Build a regular map with the same entries (order does not affect equality)
        Map<String, String> regularMap = new LinkedHashMap<>();
        regularMap.put("a", "A");
        regularMap.put("b", "B");
        regularMap.put("c", "C");

        assertEquals(regularMap, cache);
        assertEquals(cache, regularMap);
        assertEquals(regularMap.hashCode(), cache.hashCode());
    }

    @Test
    public void testToStringSelfReference() {
        LockingLRUCacheStrategy<String, Object> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("self", cache);          // value is the cache itself
        cache.put("number", 42);

        String str = cache.toString();
        // Should contain the placeholder for the self reference and the other entry
        assertTrue(str.contains("self=(this Collection)"));
        assertTrue(str.contains("number=42"));
        // The string must start and end with braces
        assertTrue(str.startsWith("{") && str.endsWith("}"));
    }

    @Test
    public void testPutAllAndCapacityEnforcement() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("old1", 1);
        cache.put("old2", 2);

        Map<String, Integer> toAdd = new LinkedHashMap<>();
        toAdd.put("new1", 10);
        toAdd.put("new2", 20);
        toAdd.put("new3", 30); // This will cause eviction because capacity is 3

        cache.putAll(toAdd);
        assertEquals(3, cache.size());

        // The three most recent entries should be new3, new2, new1 (old entries evicted)
        List<String> expected = Arrays.asList("new3", "new2", "new1");
        assertEquals(expected, keysInOrder(cache));
        assertFalse(cache.containsKey("old1"));
        assertFalse(cache.containsKey("old2"));
    }

    @Test
    public void testSizeAndIsEmpty() {
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(1);
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());

        cache.put(99, "ninety‑nine");
        assertFalse(cache.isEmpty());
        assertEquals(1, cache.size());
    }
}
