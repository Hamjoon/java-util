package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategyTest {

    /** Helper to extract the keys from the entrySet in order (most‑recent first). */
    private static <K, V> List<K> keysInOrder(LockingLRUCacheStrategy<K, V> cache) {
        List<K> list = new ArrayList<>();
        for (Map.Entry<K, V> e : cache.entrySet()) {
            list.add(e.getKey());
        }
        return list;
    }

    /** Helper to extract the values from the values() collection in order (most‑recent first). */
    private static <K, V> List<V> valuesInOrder(LockingLRUCacheStrategy<K, V> cache) {
        return new ArrayList<>(cache.values());
    }

    @Test
    public void testConstructorAndCapacity() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);
        assertEquals(5, cache.getCapacity());

        // capacity zero
        LockingLRUCacheStrategy<String, Integer> zeroCap = new LockingLRUCacheStrategy<>(0);
        assertEquals(0, zeroCap.getCapacity());

        // negative capacity – the class does NOT validate the argument, but we verify the stored value
        LockingLRUCacheStrategy<String, Integer> negativeCap = new LockingLRUCacheStrategy<>(-1);
        assertEquals(-1, negativeCap.getCapacity());
    }

    @Test
    public void testPutAndGetBasic() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        assertNull(cache.put("a", "A")); // first insert returns null
        assertEquals("A", cache.get("a"));
        assertNull(cache.put("b", "B"));
        assertEquals("B", cache.get("b"));
        assertEquals(2, cache.size());

        // overwrite existing key
        assertEquals("A", cache.put("a", "A2")); // returns previous value (now updated to A2)
        assertEquals("A2", cache.get("a"));
        assertEquals(2, cache.size());
    }

    @Test
    public void testLRUOrderAndEviction() {
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put(1, "one");
        cache.put(2, "two");

        // order after two puts: most‑recent first -> 2,1
        List<Integer> order = keysInOrder(cache);
        assertEquals(Arrays.asList(2, 1), order);

        // access key 1, it should become most‑recent
        assertEquals("one", cache.get(1));
        order = keysInOrder(cache);
        assertEquals(Arrays.asList(1, 2), order);

        // add third entry, should evict least‑recent (key 2)
        cache.put(3, "three");
        assertNull(cache.get(2));
        assertEquals(2, cache.size());

        order = keysInOrder(cache);
        assertEquals(Arrays.asList(3, 1), order);
    }

    @Test
    public void testPutUpdatesExistingMovesToHead() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("x", "X");
        cache.put("y", "Y");
        cache.put("z", "Z");

        // initial order: z, y, x
        assertEquals(Arrays.asList("z", "y", "x"), keysInOrder(cache));

        // update existing key "y"
        cache.put("y", "Y2");
        // "y" should now be most‑recent
        assertEquals(Arrays.asList("y", "z", "x"), keysInOrder(cache));
        assertEquals("Y2", cache.get("y"));
    }

    @Test
    public void testNullKeyAndNullValue() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put(null, "nullKey");
        cache.put("nullValue", null);

        assertEquals("nullKey", cache.get(null));
        assertNull(cache.get("nullValue"));
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
        assertEquals(2, cache.size());

        // ensure order includes null key as most‑recent after get(null)
        cache.get(null);
        List<String> order = keysInOrder(cache);
        assertEquals(Arrays.asList(null, "nullValue"), order);
    }

    @Test
    public void testRemove() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // remove middle entry
        Integer removed = cache.remove("b");
        assertEquals(Integer.valueOf(2), removed);
        assertFalse(cache.containsKey("b"));
        assertEquals(2, cache.size());

        // remove non‑existent key
        assertNull(cache.remove("nonexistent"));
    }

    @Test
    public void testClear() {
        LockingLRUCacheStrategy<Integer, Integer> cache = new LockingLRUCacheStrategy<>(5);
        for (int i = 0; i < 5; i++) {
            cache.put(i, i * 10);
        }
        assertEquals(5, cache.size());
        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
        assertTrue(cache.entrySet().isEmpty());
    }

    @Test
    public void testContainsKeyAndContainsValue() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("k1", "v1");
        cache.put("k2", "v2");

        assertTrue(cache.containsKey("k1"));
        assertFalse(cache.containsKey("k3"));
        assertTrue(cache.containsValue("v2"));
        assertFalse(cache.containsValue("v3"));
    }

    @Test
    public void testEntrySetKeySetValuesOrder() {
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // order should be 3,2,1 (most‑recent first)
        List<Integer> expectedKeys = Arrays.asList(3, 2, 1);
        List<String> expectedValues = Arrays.asList("three", "two", "one");

        assertEquals(expectedKeys, keysInOrder(cache));
        assertEquals(expectedValues, valuesInOrder(cache));

        Set<Integer> keySet = cache.keySet();
        assertEquals(new LinkedHashSet<>(expectedKeys), keySet);

        Collection<String> values = cache.values();
        assertEquals(expectedValues, new ArrayList<>(values));
    }

    @Test
    public void testEqualsAndHashCodeAgainstStandardMap() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        Map<String, Integer> stdMap = new LinkedHashMap<>();
        stdMap.put("a", 1);
        stdMap.put("b", 2);
        stdMap.put("c", 3);

        // equals should be true regardless of ordering in the underlying map
        assertTrue(cache.equals(stdMap));
        assertTrue(stdMap.equals(cache));

        // hashCode should match the map's hashCode (order‑independent for maps)
        assertEquals(stdMap.hashCode(), cache.hashCode());
    }

    @Test
    public void testToStringAndSelfReferenceFormatting() {
        LockingLRUCacheStrategy<Object, Object> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("key1", "value1");
        cache.put(cache, "selfAsKey");
        cache.put("selfAsValue", cache);

        String s = cache.toString();

        // The cache should appear with "(this Collection)" for self‑references
        assertTrue(s.contains("(this Collection)=selfAsKey") || s.contains("(this Collection)=selfAsValue"));
        assertTrue(s.contains("key1=value1"));
        // Ensure braces are present
        assertTrue(s.startsWith("{") && s.endsWith("}"));
    }

    @Test
    public void testNegativeCapacityEvictionBehavior() {
        // capacity -1 means every put will evict the just‑added entry
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(-1);
        assertEquals(-1, cache.getCapacity());

        cache.put("a", "A");
        assertEquals(0, cache.size());
        assertNull(cache.get("a"));

        cache.put("b", "B");
        cache.put("c", "C");
        assertEquals(0, cache.size());
        assertNull(cache.get("b"));
        assertNull(cache.get("c"));
    }

    @Test
    public void testSizeAndIsEmpty() {
        LockingLRUCacheStrategy<Integer, Integer> cache = new LockingLRUCacheStrategy<>(2);
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());

        cache.put(1, 10);
        assertFalse(cache.isEmpty());
        assertEquals(1, cache.size());

        cache.put(2, 20);
        assertEquals(2, cache.size());

        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }
}
