package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class LockingLRUCacheStrategyTest {

    /* ---------------------------------------------------------------------- */
    /*  Public method signatures extracted from LockingLRUCacheStrategy      */
    /* ---------------------------------------------------------------------- */
    // public LockingLRUCacheStrategy(int capacity)
    // public int getCapacity()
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

    /* ---------------------------------------------------------------------- */
    /*  Basic functionality tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConstructorAndGetCapacity() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);
        assertEquals(5, cache.getCapacity());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorNegativeCapacity() {
        new LockingLRUCacheStrategy<String, Integer>(-1);
    }

    @Test
    public void testPutAndGetSimple() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        assertNull(cache.put("a", "A"));
        assertEquals("A", cache.get("a"));
        assertNull(cache.put("b", "B"));
        assertEquals("B", cache.get("b"));
    }

    @Test
    public void testPutUpdatesExistingKeyAndMovesToHead() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("x", "old");
        cache.put("y", "Y");
        cache.put("z", "Z");
        // Access "y" to make it most recently used
        assertEquals("Y", cache.get("y"));
        // Update "x" value; should also move "x" to head
        assertEquals("new", cache.put("x", "new"));
        // Verify order: most recent should be "x"
        Iterator<String> keyIter = cache.keySet().iterator();
        assertEquals("x", keyIter.next()); // head
        assertEquals("y", keyIter.next()); // second
        assertEquals("z", keyIter.next()); // least
    }

    @Test
    public void testEvictionWhenCapacityExceeded() {
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put(1, "one");
        cache.put(2, "two");
        // Cache is full; next put should evict LRU (key 1)
        cache.put(3, "three");
        assertFalse(cache.containsKey(1));
        assertTrue(cache.containsKey(2));
        assertTrue(cache.containsKey(3));
        assertEquals(2, cache.size());
    }

    @Test
    public void testGetMovesNodeToHeadNonBlocking() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("first", "F");
        cache.put("second", "S");
        cache.put("third", "T");
        // Access "first" (least recent) -> should become most recent
        assertEquals("F", cache.get("first"));
        Iterator<String> iter = cache.keySet().iterator();
        assertEquals("first", iter.next());   // most recent
        assertEquals("third", iter.next());   // then third
        assertEquals("second", iter.next());  // then second
    }

    @Test
    public void testRemoveExistingKey() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("k1", 10);
        cache.put("k2", 20);
        assertEquals(Integer.valueOf(10), cache.remove("k1"));
        assertFalse(cache.containsKey("k1"));
        assertEquals(1, cache.size());
    }

    @Test
    public void testRemoveNonExistingKey() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(2);
        assertNull(cache.remove("missing"));
    }

    @Test
    public void testClearEmptiesCache() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("a", "A");
        cache.put("b", "B");
        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test
    public void testContainsKeyAndContainsValue() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put(null, null);
        cache.put("key", null);
        cache.put("nullValue", "value");
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsKey("key"));
        assertTrue(cache.containsValue(null));
        assertTrue(cache.containsValue("value"));
        assertFalse(cache.containsKey("missing"));
        assertFalse(cache.containsValue("missing"));
    }

    @Test
    public void testEntrySetKeySetValuesReflectOrder() {
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        // Access 2 to make it most recent
        cache.get(2);
        // Expected order: 2,3,1
        List<Integer> expectedKeys = Arrays.asList(2, 3, 1);
        List<String> expectedValues = Arrays.asList("two", "three", "one");

        List<Integer> actualKeys = new ArrayList<>(cache.keySet());
        List<String> actualValues = new ArrayList<>(cache.values());
        List<Map.Entry<Integer, String>> actualEntries = new ArrayList<>(cache.entrySet());

        assertEquals(expectedKeys, actualKeys);
        assertEquals(expectedValues, actualValues);
        for (int i = 0; i < expectedKeys.size(); i++) {
            assertEquals(expectedKeys.get(i), actualEntries.get(i).getKey());
            assertEquals(expectedValues.get(i), actualEntries.get(i).getValue());
        }
    }

    @Test
    public void testEqualsAndHashCodeConsistency() {
        LockingLRUCacheStrategy<String, Integer> cache1 = new LockingLRUCacheStrategy<>(3);
        LockingLRUCacheStrategy<String, Integer> cache2 = new LockingLRUCacheStrategy<>(3);
        cache1.put("a", 1);
        cache1.put("b", 2);
        cache2.put("a", 1);
        cache2.put("b", 2);
        assertTrue(cache1.equals(cache2));
        assertEquals(cache1.hashCode(), cache2.hashCode());

        // Different order (should still be equal because Map equality is order‑independent)
        cache2.clear();
        cache2.put("b", 2);
        cache2.put("a", 1);
        assertTrue(cache1.equals(cache2));
        assertEquals(cache1.hashCode(), cache2.hashCode());

        // Different content
        cache2.put("c", 3);
        assertFalse(cache1.equals(cache2));
    }

    @Test
    public void testToStringSimpleAndSelfReferenceFormatting() {
        LockingLRUCacheStrategy<Object, Object> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("key1", "value1");
        cache.put(cache, "selfKey"); // key is the cache itself
        cache.put("selfValue", cache); // value is the cache itself
        String result = cache.toString();

        // Verify that self‑references are replaced with placeholder
        assertThat(result, containsString("key1=value1"));
        assertThat(result, containsString("(this Collection)=selfKey"));
        assertThat(result, containsString("selfValue=(this Collection)"));
    }

    @Test(expected = NullPointerException.class)
    public void testPutAllNullMapThrowsNPE() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.putAll(null);
    }

    @Test
    public void testPutAllCopiesAllEntries() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);
        Map<String, Integer> source = new HashMap<>();
        source.put("x", 100);
        source.put("y", 200);
        cache.putAll(source);
        assertEquals(2, cache.size());
        assertTrue(cache.containsKey("x"));
        assertTrue(cache.containsKey("y"));
        assertEquals(Integer.valueOf(100), cache.get("x"));
        assertEquals(Integer.valueOf(200), cache.get("y"));
    }

    @Test
    public void testZeroCapacityCacheEvictsImmediately() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(0);
        cache.put("a", "A");
        assertTrue(cache.isEmpty()); // should have evicted the only entry
        assertFalse(cache.containsKey("a"));
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge‑case & exception handling tests                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testPutNullKeyAndNullValue() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put(null, "nullKey");
        cache.put("nullValue", null);
        assertEquals("nullKey", cache.get(null));
        assertNull(cache.get("nullValue"));
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
    }

    @Test
    public void testContainsValueWithSelfReferenceInKeyOnly() {
        LockingLRUCacheStrategy<Object, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put(cache, "value");
        assertTrue(cache.containsValue("value"));
        // Ensure toString still formats the key correctly
        String s = cache.toString();
        assertThat(s, containsString("(this Collection)=value"));
    }

    @Test
    public void testEqualsWithNonMapObject() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("a", 1);
        assertFalse(cache.equals("not a map"));
    }

    @Test
    public void testHashCodeConsistencyAfterMutations() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("a", 1);
        int hash1 = cache.hashCode();
        cache.put("b", 2);
        int hash2 = cache.hashCode();
        assertNotEquals(hash1, hash2);
        cache.remove("a");
        int hash3 = cache.hashCode();
        assertNotEquals(hash2, hash3);
    }
}
