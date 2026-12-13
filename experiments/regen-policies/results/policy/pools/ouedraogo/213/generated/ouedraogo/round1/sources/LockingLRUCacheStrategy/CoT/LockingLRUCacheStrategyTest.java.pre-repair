package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategyTest {

    /* -----------------------------------------------------------
     *  List of public methods (including constructor) extracted from
     *  LockingLRUCacheStrategy
     * -----------------------------------------------------------
     *
     *  public LockingLRUCacheStrategy(int capacity)
     *  public int getCapacity()
     *  public V get(Object key)
     *  public V put(K key, V value)
     *  public void putAll(Map<? extends K, ? extends V> m)
     *  public V remove(Object key)
     *  public void clear()
     *  public int size()
     *  public boolean isEmpty()
     *  public boolean containsKey(Object key)
     *  public boolean containsValue(Object value)
     *  public Set<Map.Entry<K, V>> entrySet()
     *  public Set<K> keySet()
     *  public Collection<V> values()
     *  public boolean equals(Object o)
     *  public String toString()
     *  public int hashCode()
     *
     */

    /* -----------------------------------------------------------
     *  Basic functionality tests
     * ----------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorNegativeCapacityThrows() {
        new LockingLRUCacheStrategy<String, String>(-1);
    }

    @Test
    public void testGetCapacity() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(5);
        assertEquals(5, cache.getCapacity());
    }

    @Test
    public void testPutAndGet() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        assertNull(cache.put("k1", "v1"));
        assertEquals("v1", cache.get("k1"));
        assertEquals(1, cache.size());
    }

    @Test
    public void testPutReplaceUpdatesValueAndOrder() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        // replace k1
        assertEquals("v1", cache.put("k1", "v1-updated"));
        assertEquals("v1-updated", cache.get("k1"));
        // after replacement k1 should be most-recent
        List<String> keys = new ArrayList<>(cache.keySet());
        assertEquals(Arrays.asList("k1", "k2"), keys);
    }

    @Test
    public void testLRUEviction() {
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put(1, "one");
        cache.put(2, "two");
        // cache is full now, next put should evict the least recently used (1)
        cache.put(3, "three");
        assertNull(cache.get(1));
        assertEquals("two", cache.get(2));
        assertEquals("three", cache.get(3));
        assertEquals(2, cache.size());
    }

    @Test
    public void testZeroCapacityEvictsImmediately() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(0);
        cache.put("a", "A");
        assertTrue(cache.isEmpty());
        assertNull(cache.get("a"));
    }

    @Test
    public void testNullKeyAndValue() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put(null, "nullKey");
        cache.put("nullValue", null);
        assertEquals("nullKey", cache.get(null));
        assertNull(cache.get("nullValue"));
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
    }

    @Test
    public void testRemove() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("k", "v");
        assertEquals("v", cache.remove("k"));
        assertNull(cache.get("k"));
        assertTrue(cache.isEmpty());
    }

    @Test
    public void testClear() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("a", "A");
        cache.put("b", "B");
        cache.clear();
        assertTrue(cache.isEmpty());
        assertFalse(cache.containsKey("a"));
        assertFalse(cache.containsKey("b"));
    }

    @Test
    public void testContainsKeyAndContainsValue() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("k1", "v1");
        assertTrue(cache.containsKey("k1"));
        assertTrue(cache.containsValue("v1"));
        assertFalse(cache.containsKey("k2"));
        assertFalse(cache.containsValue("v2"));
    }

    @Test
    public void testEntrySetOrderAfterGets() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("a", "A"); // most recent: a
        cache.put("b", "B"); // most recent: b, a
        cache.put("c", "C"); // most recent: c, b, a

        // Access 'a' -> should become most recent
        cache.get("a"); // order: a, c, b

        List<String> expectedOrder = Arrays.asList("a", "c", "b");
        List<String> actualOrder = new ArrayList<>();
        for (Map.Entry<String, String> e : cache.entrySet()) {
            actualOrder.add(e.getKey());
        }
        assertEquals(expectedOrder, actualOrder);
    }

    @Test
    public void testKeySetOrder() {
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put(1, "one");
        cache.put(2, "two");
        Set<Integer> keySet = cache.keySet();
        Iterator<Integer> it = keySet.iterator();
        assertEquals(Integer.valueOf(2), it.next()); // most recent
        assertEquals(Integer.valueOf(1), it.next());
    }

    @Test
    public void testValuesOrder() {
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put(1, "one");
        cache.put(2, "two");
        // most recent is 2
        Collection<String> values = cache.values();
        Iterator<String> it = values.iterator();
        assertEquals("two", it.next());
        assertEquals("one", it.next());
    }

    @Test(expected = NullPointerException.class)
    public void testPutAllNullMapThrows() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.putAll(null);
    }

    @Test
    public void testPutAllCopiesEntries() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(5);
        Map<String, String> source = new HashMap<>();
        source.put("x", "X");
        source.put("y", "Y");
        cache.putAll(source);
        assertEquals("X", cache.get("x"));
        assertEquals("Y", cache.get("y"));
        assertEquals(2, cache.size());
    }

    @Test
    public void testEqualsAndHashCode() {
        LockingLRUCacheStrategy<String, String> cache1 = new LockingLRUCacheStrategy<>(3);
        LockingLRUCacheStrategy<String, String> cache2 = new LockingLRUCacheStrategy<>(3);
        cache1.put("a", "A");
        cache1.put("b", "B");
        cache2.put("a", "A");
        cache2.put("b", "B");
        assertTrue(cache1.equals(cache2));
        assertEquals(cache1.hashCode(), cache2.hashCode());

        // change order in cache2 by accessing 'a' after 'b'
        cache2.get("a");
        // order now differs, equals should be false
        assertFalse(cache1.equals(cache2));
    }

    @Test
    public void testToStringBasic() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("one", 1);
        cache.put("two", 2);
        String s = cache.toString();
        // order is most recent first: two, one
        assertTrue(s.startsWith("{"));
        assertTrue(s.endsWith("}"));
        assertTrue(s.contains("two=2"));
        assertTrue(s.contains("one=1"));
        // ensure comma separation
        assertTrue(s.contains(", "));
    }

    @Test
    public void testToStringSelfReferencePlaceholder() {
        LockingLRUCacheStrategy<Object, Object> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("self", cache); // value is the cache itself
        String s = cache.toString();
        assertTrue(s.contains("self=(this Collection)"));
    }

    /* -----------------------------------------------------------
     *  Additional edge‑case tests
     * ----------------------------------------------------------- */

    @Test
    public void testGetMissingKeyReturnsNull() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);
        assertNull(cache.get("nonexistent"));
    }

    @Test
    public void testContainsValueWhenMultipleNullValues() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("a", null);
        cache.put("b", null);
        assertTrue(cache.containsValue(null));
        // remove one null value
        cache.remove("a");
        assertTrue(cache.containsValue(null));
        // remove second
        cache.remove("b");
        assertFalse(cache.containsValue(null));
    }

    @Test
    public void testHashCodeConsistencyAfterMutations() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("k1", "v1");
        int hash1 = cache.hashCode();
        cache.put("k2", "v2");
        int hash2 = cache.hashCode();
        assertNotEquals(hash1, hash2);
        cache.remove("k1");
        int hash3 = cache.hashCode();
        assertNotEquals(hash2, hash3);
    }

    @Test
    public void testEqualsWithDifferentMapImplementation() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("a", "A");
        cache.put("b", "B");
        Map<String, String> other = new LinkedHashMap<>();
        other.put("b", "B");
        other.put("a", "A"); // order differs
        assertFalse(cache.equals(other)); // order matters
        // reorder other to match LRU order (most recent first)
        other.clear();
        other.put("a", "A");
        other.put("b", "B");
        assertTrue(cache.equals(other));
    }
}
