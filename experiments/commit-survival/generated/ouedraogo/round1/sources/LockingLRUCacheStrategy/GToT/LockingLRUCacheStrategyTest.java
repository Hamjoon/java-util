package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategyTest {

    /** Helper to create a cache with given capacity */
    private <K, V> LockingLRUCacheStrategy<K, V> newCache(int capacity) {
        return new LockingLRUCacheStrategy<>(capacity);
    }

    @Test
    public void testConstructorAndEmptyState() {
        LockingLRUCacheStrategy<String, Integer> cache = newCache(5);
        assertEquals(0, cache.size());
        assertTrue(cache.isEmpty());
        assertFalse(cache.containsKey("any"));
        assertFalse(cache.containsValue(1));
        assertEquals("{}", cache.toString());
    }

    @Test
    public void testPutAndGetSimple() {
        LockingLRUCacheStrategy<String, String> cache = newCache(3);
        assertNull(cache.put("a", "apple"));
        assertEquals("apple", cache.get("a"));
        assertEquals(1, cache.size());
        assertFalse(cache.isEmpty());
        assertTrue(cache.containsKey("a"));
        assertTrue(cache.containsValue("apple"));
    }

    @Test
    public void testPutUpdatesExistingKeyAndReordersLRU() {
        LockingLRUCacheStrategy<Integer, String> cache = newCache(2);
        cache.put(1, "one");
        cache.put(2, "two");
        // Access key 1 to make it most-recent
        assertEquals("one", cache.get(1));
        // Insert third entry, should evict key 2 (least recently used)
        cache.put(3, "three");
        assertNull(cache.get(2));
        assertEquals("one", cache.get(1));
        assertEquals("three", cache.get(3));
        assertEquals(2, cache.size());
    }

    @Test
    public void testLRUEvictionWhenCapacityExceeded() {
        LockingLRUCacheStrategy<String, String> cache = newCache(2);
        cache.put("first", "1");
        cache.put("second", "2");
        cache.put("third", "3"); // should evict "first"
        assertNull(cache.get("first"));
        assertEquals("2", cache.get("second"));
        assertEquals("3", cache.get("third"));
        assertEquals(2, cache.size());
    }

    @Test
    public void testNullKeyAndNullValue() {
        LockingLRUCacheStrategy<String, String> cache = newCache(3);
        cache.put(null, "nullKey");
        cache.put("nullValue", null);
        assertEquals("nullKey", cache.get(null));
        assertNull(cache.get("nullValue"));
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
        assertTrue(cache.containsKey("nullValue"));
        assertTrue(cache.containsValue("nullKey"));
    }

    @Test
    public void testRemove() {
        LockingLRUCacheStrategy<String, Integer> cache = newCache(2);
        cache.put("x", 10);
        cache.put("y", 20);
        assertEquals(Integer.valueOf(10), cache.remove("x"));
        assertNull(cache.get("x"));
        assertEquals(1, cache.size());
        assertFalse(cache.containsKey("x"));
        assertTrue(cache.containsKey("y"));
    }

    @Test
    public void testClear() {
        LockingLRUCacheStrategy<Integer, String> cache = newCache(3);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.clear();
        assertEquals(0, cache.size());
        assertTrue(cache.isEmpty());
        assertNull(cache.get(1));
        assertNull(cache.get(2));
    }

    @Test
    public void testEntrySetKeySetValuesOrder() {
        LockingLRUCacheStrategy<String, String> cache = newCache(3);
        cache.put("a", "A");
        cache.put("b", "B");
        cache.put("c", "C");
        // Access "a" to move it to head (most recent)
        cache.get("a");

        // Expected order: a, c, b (most recent first)
        List<String> expectedKeys = Arrays.asList("a", "c", "b");
        List<String> actualKeys = new ArrayList<>(cache.keySet());
        assertEquals(expectedKeys, actualKeys);

        List<String> expectedValues = Arrays.asList("A", "C", "B");
        List<String> actualValues = new ArrayList<>(cache.values());
        assertEquals(expectedValues, actualValues);

        Set<Map.Entry<String, String>> entrySet = cache.entrySet();
        Iterator<Map.Entry<String, String>> it = entrySet.iterator();
        for (int i = 0; i < expectedKeys.size(); i++) {
            Map.Entry<String, String> e = it.next();
            assertEquals(expectedKeys.get(i), e.getKey());
            assertEquals(expectedValues.get(i), e.getValue());
        }
    }

    @Test
    public void testToStringAndSelfReferencePlaceholder() {
        LockingLRUCacheStrategy<String, Object> cache = newCache(2);
        cache.put("self", cache); // value is the cache itself
        cache.put("normal", "value");
        String s = cache.toString();
        // The representation should contain "(this Collection)" for the self reference
        assertTrue(s.contains("self=(this Collection)"));
        assertTrue(s.contains("normal=value"));
        // Ensure braces and commas are correctly placed
        assertTrue(s.startsWith("{"));
        assertTrue(s.endsWith("}"));
    }

    @Test
    public void testEqualsAndHashCode() {
        LockingLRUCacheStrategy<String, Integer> cache1 = newCache(3);
        cache1.put("x", 1);
        cache1.put("y", 2);

        // Create a plain HashMap with same entries and order
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("x", 1);
        map.put("y", 2);

        assertTrue(cache1.equals(map));
        assertEquals(map.hashCode(), cache1.hashCode());

        // Different content should not be equal
        cache1.put("z", 3);
        assertFalse(cache1.equals(map));
    }

    @Test
    public void testPutAll() {
        LockingLRUCacheStrategy<String, String> cache = newCache(5);
        Map<String, String> source = new LinkedHashMap<>();
        source.put("k1", "v1");
        source.put("k2", "v2");
        cache.putAll(source);
        assertEquals(2, cache.size());
        assertEquals("v1", cache.get("k1"));
        assertEquals("v2", cache.get("k2"));
    }

    @Test(expected = NullPointerException.class)
    public void testPutAllWithNullMapThrowsException() {
        LockingLRUCacheStrategy<String, String> cache = newCache(2);
        cache.putAll(null); // should throw NPE as per Map contract
    }

    @Test
    public void testCapacityZeroEvictsImmediately() {
        LockingLRUCacheStrategy<String, String> cache = newCache(0);
        assertNull(cache.put("a", "A"));
        assertEquals(0, cache.size());
        assertNull(cache.get("a"));
        // Even after multiple puts, size stays zero
        cache.put("b", "B");
        cache.put("c", "C");
        assertEquals(0, cache.size());
        assertNull(cache.get("b"));
        assertNull(cache.get("c"));
    }

    @Test
    public void testHashCodeConsistencyAfterEviction() {
        LockingLRUCacheStrategy<Integer, String> cache = newCache(2);
        cache.put(1, "one");
        cache.put(2, "two");
        int hashBefore = cache.hashCode();
        cache.put(3, "three"); // evicts key 1
        int hashAfter = cache.hashCode();
        assertNotEquals(hashBefore, hashAfter);
    }
}
