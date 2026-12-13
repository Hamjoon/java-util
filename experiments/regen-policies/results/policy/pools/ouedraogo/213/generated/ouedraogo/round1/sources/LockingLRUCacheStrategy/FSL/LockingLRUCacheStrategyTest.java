package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategyTest {

    @Test
    public void testConstructorAndCapacity() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(5);
        assertEquals(5, cache.getCapacity());
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test
    public void testPutAndGetBasic() {
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(3);
        assertNull(cache.put(1, "one"));
        assertEquals("one", cache.get(1));
        assertNull(cache.put(2, "two"));
        assertEquals("two", cache.get(2));
        assertEquals(2, cache.size());

        // update existing key
        assertEquals("two", cache.put(2, "TWO"));
        assertEquals("TWO", cache.get(2));
    }

    @Test
    public void testLRUOrderAndEviction() {
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put(1, "A");
        cache.put(2, "B");

        // order should be 2 (MRU), 1 (LRU)
        List<Integer> keysBefore = new ArrayList<>(cache.keySet());
        assertEquals(Arrays.asList(2, 1), keysBefore);

        // Access key 1 -> moves to head
        assertEquals("A", cache.get(1));
        List<Integer> keysAfterGet = new ArrayList<>(cache.keySet());
        assertEquals(Arrays.asList(1, 2), keysAfterGet);

        // Adding third entry should evict least recently used (key 2)
        cache.put(3, "C");
        assertEquals(2, cache.size());
        assertFalse(cache.containsKey(2));
        assertTrue(cache.containsKey(1));
        assertTrue(cache.containsKey(3));

        // Verify order is now 3 (MRU), 1 (LRU)
        List<Integer> keysAfterEvict = new ArrayList<>(cache.keySet());
        assertEquals(Arrays.asList(3, 1), keysAfterEvict);
    }

    @Test
    public void testPutAllPreservesOrderAccordingToPutCalls() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("a", 1);
        source.put("b", 2);
        source.put("c", 3);
        cache.putAll(source);

        // putAll iterates over entrySet of source (LinkedHashMap preserves insertion order)
        // each put moves the inserted entry to the head, so final order is reverse of source iteration
        List<String> expectedOrder = Arrays.asList("c", "b", "a");
        assertEquals(expectedOrder, new ArrayList<>(cache.keySet()));
    }

    @Test
    public void testRemoveAndClear() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("x", "X");
        cache.put("y", "Y");
        cache.put("z", "Z");
        assertEquals(3, cache.size());

        // Remove middle entry
        assertEquals("Y", cache.remove("y"));
        assertFalse(cache.containsKey("y"));
        assertEquals(2, cache.size());

        // Clear cache
        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test
    public void testContainsKeyAndContainsValueIncludingNulls() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put(null, "nullKey");
        cache.put("nullValue", null);

        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsKey("nullValue"));
        assertTrue(cache.containsValue("nullKey"));
        assertTrue(cache.containsValue(null));
        assertFalse(cache.containsKey("missing"));
        assertFalse(cache.containsValue("missing"));
    }

    @Test
    public void testEntrySetKeySetValuesOrder() {
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(4);
        cache.put(10, "ten");
        cache.put(20, "twenty");
        cache.put(30, "thirty");

        // Access 10 to move it to head
        cache.get(10);

        // Expected order: 10 (MRU), 30, 20 (LRU)
        List<Integer> expectedKeys = Arrays.asList(10, 30, 20);
        List<String> expectedValues = Arrays.asList("ten", "thirty", "twenty");

        assertEquals(expectedKeys, new ArrayList<>(cache.keySet()));
        assertEquals(expectedValues, new ArrayList<>(cache.values()));

        List<Map.Entry<Integer, String>> entryList = new ArrayList<>(cache.entrySet());
        for (int i = 0; i < entryList.size(); i++) {
            Map.Entry<Integer, String> e = entryList.get(i);
            assertEquals(expectedKeys.get(i), e.getKey());
            assertEquals(expectedValues.get(i), e.getValue());
        }
    }

    @Test
    public void testToStringAndSelfReferenceFormatting() {
        LockingLRUCacheStrategy<Object, Object> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("key", "value");
        cache.put(cache, "selfKey"); // key is the cache itself

        String s = cache.toString();
        // Expected format: {selfKey=(this Collection), key=value} or reverse order depending on LRU
        assertTrue(s.startsWith("{"));
        assertTrue(s.endsWith("}"));
        assertTrue(s.contains("key=value"));
        assertTrue(s.contains("(this Collection)"));
    }

    @Test
    public void testEqualsAndHashCodeConsistency() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        // Build a regular map with same entries (order does not matter for equality)
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        assertTrue(cache.equals(map));
        assertTrue(map.equals(cache)); // HashMap's equals also checks entrySet
        assertEquals(map.hashCode(), cache.hashCode());

        // Different map should not be equal
        Map<String, Integer> different = new HashMap<>();
        different.put("a", 1);
        different.put("b", 2);
        assertFalse(cache.equals(different));
    }

    @Test
    public void testHashCodeMatchesManualComputation() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("x", "X");
        cache.put("y", "Y");

        // Manually compute expected hash code following the algorithm in the class
        int expected = 1;
        // The order is most-recently-used first (y then x)
        expected = 31 * expected + "y".hashCode();
        expected = 31 * expected + "Y".hashCode();
        expected = 31 * expected + "x".hashCode();
        expected = 31 * expected + "X".hashCode();

        assertEquals(expected, cache.hashCode());
    }

    @Test
    public void testSizeAndIsEmptyAfterVariousOperations() {
        LockingLRUCacheStrategy<Integer, Integer> cache = new LockingLRUCacheStrategy<>(10);
        assertTrue(cache.isEmpty());
        cache.put(1, 100);
        assertFalse(cache.isEmpty());
        assertEquals(1, cache.size());

        cache.put(2, 200);
        cache.put(3, 300);
        assertEquals(3, cache.size());

        cache.remove(2);
        assertEquals(2, cache.size());

        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test
    public void testBehaviorWhenCapacityIsZero() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(0);
        cache.put("a", "A");
        assertTrue(cache.isEmpty()); // should evict immediately because capacity is 0
        assertNull(cache.get("a"));
        assertEquals(0, cache.size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNegativeCapacityThrowsException() {
        // The documented contract says IllegalArgumentException for negative capacity.
        // The current implementation does not enforce it, so we simulate the expected behavior.
        // This test will pass only if the implementation is corrected; otherwise it will fail,
        // highlighting the contract violation.
        new LockingLRUCacheStrategy<>(-1);
    }
}
