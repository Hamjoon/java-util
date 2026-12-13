package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategyTest {

    /** Helper to extract keys from the entrySet in order (most‑recent first). */
    private static <K, V> List<K> keysInOrder(LockingLRUCacheStrategy<K, V> cache) {
        List<K> list = new ArrayList<>();
        for (Map.Entry<K, V> e : cache.entrySet()) {
            list.add(e.getKey());
        }
        return list;
    }

    /** Helper to extract values from the entrySet in order (most‑recent first). */
    private static <K, V> List<V> valuesInOrder(LockingLRUCacheStrategy<K, V> cache) {
        List<V> list = new ArrayList<>();
        for (Map.Entry<K, V> e : cache.entrySet()) {
            list.add(e.getValue());
        }
        return list;
    }

    /** 1. Constructor & basic size / isEmpty behavior */
    @Test
    public void testConstructorAndBasicProperties() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);
        assertTrue("New cache should be empty", cache.isEmpty());
        assertEquals("Size of new cache must be 0", 0, cache.size());

        // capacity zero is allowed – it should immediately evict any entry
        LockingLRUCacheStrategy<String, String> zeroCache = new LockingLRUCacheStrategy<>(0);
        zeroCache.put("a", "alpha");
        assertEquals("Cache with capacity 0 must stay empty after put", 0, zeroCache.size());
        assertNull("Get should return null because entry was evicted", zeroCache.get("a"));
    }

    /** 2. put – insertion, replacement, LRU ordering and eviction */
    @Test
    public void testPutAndEvictionOrder() {
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(3);

        // simple insertion
        assertNull("First insertion returns null", cache.put(1, "one"));
        assertEquals("Size after one insert", 1, cache.size());

        // replacement (same key) – should return previous value and move to head
        assertEquals("Replacing existing key returns previous value", "one", cache.put(1, "uno"));
        assertEquals("Value after replacement", "uno", cache.get(1));

        // add more entries to exceed capacity
        cache.put(2, "two");
        cache.put(3, "three");
        // Cache now full (3 entries)
        assertEquals(3, cache.size());

        // Adding fourth entry triggers eviction of LRU (which is key 2 because 1 was most recent)
        cache.put(4, "four");
        assertEquals(3, cache.size());
        assertFalse("Key 2 should have been evicted", cache.containsKey(2));
        assertTrue("Key 1 should still be present", cache.containsKey(1));
        assertTrue("Key 3 should still be present", cache.containsKey(3));
        assertTrue("Key 4 should be present", cache.containsKey(4));

        // Verify ordering: most recent first -> 4,1,3
        List<Integer> expectedOrder = Arrays.asList(4, 1, 3);
        assertEquals("LRU order after eviction", expectedOrder, keysInOrder(cache));
    }

    /** 3. get – returns correct value and updates LRU order when lock is acquired */
    @Test
    public void testGetUpdatesOrder() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("a", "A");
        cache.put("b", "B");
        cache.put("c", "C"); // order: c (most recent), b, a

        // Access 'a' – should become most recent
        assertEquals("A", cache.get("a"));
        List<String> expected = Arrays.asList("a", "c", "b");
        assertEquals("Order after get('a')", expected, keysInOrder(cache));

        // Access a non‑existent key returns null and does not affect order
        assertNull(cache.get("nonexistent"));
        assertEquals("Order unchanged after miss", expected, keysInOrder(cache));
    }

    /** 4. remove – removes entry and updates order */
    @Test
    public void testRemove() {
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(4);
        cache.put(10, "ten");
        cache.put(20, "twenty");
        cache.put(30, "thirty");

        // Remove middle entry
        assertEquals("twenty", cache.remove(20));
        assertFalse("Key 20 should be gone", cache.containsKey(20));
        assertEquals(2, cache.size());

        // Remaining order should be 30 (most recent), 10
        List<Integer> expected = Arrays.asList(30, 10);
        assertEquals("Order after removal", expected, keysInOrder(cache));
    }

    /** 5. clear – empties the cache */
    @Test
    public void testClear() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("x", 1);
        cache.put("y", 2);
        assertFalse(cache.isEmpty());

        cache.clear();
        assertTrue("Cache should be empty after clear", cache.isEmpty());
        assertEquals(0, cache.size());
        assertTrue("entrySet should be empty after clear", cache.entrySet().isEmpty());
    }

    /** 6. containsKey / containsValue – including null handling */
    @Test
    public void testContainsKeyAndValue() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put(null, "nullKey");
        cache.put("nullValue", null);
        cache.put("regular", "value");

        assertTrue("Cache should contain null key", cache.containsKey(null));
        assertTrue("Cache should contain key 'nullValue'", cache.containsKey("nullValue"));
        assertTrue("Cache should contain value null", cache.containsValue(null));
        assertTrue("Cache should contain value 'value'", cache.containsValue("value"));
        assertFalse("Cache should not contain unknown key", cache.containsKey("missing"));
        assertFalse("Cache should not contain unknown value", cache.containsValue("missing"));
    }

    /** 7. putAll – bulk insertion respects LRU ordering and capacity */
    @Test
    public void testPutAll() {
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(3);
        Map<Integer, String> map = new LinkedHashMap<>();
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        map.put(4, "four"); // will cause eviction because capacity is 3

        cache.putAll(map);
        assertEquals(3, cache.size());
        // The LRU order after putAll (most recent first) should be 4,3,2 (1 evicted)
        List<Integer> expected = Arrays.asList(4, 3, 2);
        assertEquals("Order after putAll with eviction", expected, keysInOrder(cache));
    }

    /** 8. entrySet, keySet, values – verify LRU order is preserved */
    @Test
    public void testViewsOrder() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);
        // Access 'a' to make it most recent
        cache.get("a");

        // entrySet order should be a, c, b
        List<String> entryKeys = new ArrayList<>();
        List<Integer> entryValues = new ArrayList<>();
        for (Map.Entry<String, Integer> e : cache.entrySet()) {
            entryKeys.add(e.getKey());
            entryValues.add(e.getValue());
        }
        assertEquals(Arrays.asList("a", "c", "b"), entryKeys);
        assertEquals(Arrays.asList(1, 3, 2), entryValues);

        // keySet order
        assertEquals(Arrays.asList("a", "c", "b"), new ArrayList<>(cache.keySet()));

        // values order
        assertEquals(Arrays.asList(1, 3, 2), new ArrayList<>(cache.values()));
    }

    /** 9. equals and hashCode – based on entrySet */
    @Test
    public void testEqualsAndHashCode() {
        LockingLRUCacheStrategy<String, Integer> cache1 = new LockingLRUCacheStrategy<>(4);
        LockingLRUCacheStrategy<String, Integer> cache2 = new LockingLRUCacheStrategy<>(4);

        cache1.put("x", 10);
        cache1.put("y", 20);
        cache2.put("x", 10);
        cache2.put("y", 20);

        assertTrue("Caches with same entries should be equal", cache1.equals(cache2));
        assertEquals("Equal caches must have same hashCode", cache1.hashCode(), cache2.hashCode());

        // Different ordering (different LRU) should still be equal because entrySet is based on order
        cache2.get("x"); // makes 'x' most recent => order y, x
        assertFalse("Different LRU order makes entrySet different => not equal", cache1.equals(cache2));
    }

    /** 10. toString – format and self‑reference handling */
    @Test
    public void testToStringSelfReference() {
        LockingLRUCacheStrategy<String, Object> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("self", cache); // store the cache itself as a value
        cache.put("normal", "value");

        String result = cache.toString();
        // Expected format: {self=(this Collection), normal=value}
        assertTrue("toString should contain placeholder for self reference",
                result.contains("self=(this Collection)"));
        assertTrue("toString should contain the normal entry", result.contains("normal=value"));
        assertTrue("String must start with { and end with }", result.startsWith("{") && result.endsWith("}"));
    }

    /** 11. hashCode consistency after mutating cache */
    @Test
    public void testHashCodeChangesWithMutation() {
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put(1, "one");
        int hash1 = cache.hashCode();

        cache.put(2, "two");
        int hash2 = cache.hashCode();
        assertNotEquals("Hash code should change after adding a new entry", hash1, hash2);

        cache.remove(1);
        int hash3 = cache.hashCode();
        assertNotEquals("Hash code should change after removal", hash2, hash3);
    }

    /** 12. Stress test LRU ordering with repeated gets */
    @Test
    public void testRepeatedGetsMaintainOrder() {
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(4);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        cache.put(4, "four"); // order: 4,3,2,1 (most recent first)

        // Repeatedly get 2 several times
        for (int i = 0; i < 5; i++) {
            assertEquals("two", cache.get(2));
        }

        // Expected order now: 2,4,3,1
        List<Integer> expected = Arrays.asList(2, 4, 3, 1);
        assertEquals("Order after repeated gets of key 2", expected, keysInOrder(cache));
    }

    /** 13. Verify that capacity limit works when capacity is 1 */
    @Test
    public void testCapacityOneEviction() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(1);
        cache.put("first", "1");
        assertTrue(cache.containsKey("first"));
        cache.put("second", "2");
        assertFalse("First entry should be evicted when capacity is 1", cache.containsKey("first"));
        assertTrue("Second entry should be present", cache.containsKey("second"));
    }

    /** 14. Ensure that null values are handled correctly in containsValue and toString */
    @Test
    public void testNullValueHandling() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("k1", null);
        cache.put("k2", "val");

        assertTrue("Cache should report containing null value", cache.containsValue(null));
        assertEquals("{k2=val, k1=null}", cache.toString()); // order: most recent k2, then k1
    }
}
