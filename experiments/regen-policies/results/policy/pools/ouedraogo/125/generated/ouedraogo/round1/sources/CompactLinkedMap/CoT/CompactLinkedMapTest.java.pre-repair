package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.Collection;

/**
 * Comprehensive JUnit4 test suite for {@link CompactLinkedMap}.
 */
public class CompactLinkedMapTest {

    /* ---------------------------------------------------------------------- */
    /*  PUBLIC METHOD LIST (including inherited Map methods)                  */
    /* ---------------------------------------------------------------------- */
    // Constructors
    //   CompactLinkedMap()
    //   CompactLinkedMap(Map<K,V> other)

    // Inherited from CompactMap / Map
    //   int size()
    //   boolean isEmpty()
    //   boolean containsKey(Object key)
    //   boolean containsValue(Object value)
    //   V get(Object key)
    //   V put(K key, V value)
    //   V remove(Object key)
    //   void putAll(Map<? extends K, ? extends V> map)
    //   void clear()
    //   int hashCode()
    //   boolean equals(Object obj)
    //   String toString()
    //   Set<K> keySet()
    //   Collection<V> values()
    //   Set<Entry<K,V>> entrySet()
    //   Map<K,V> minus(Object removeMe)
    //   Map<K,V> plus(Object right)

    /* ---------------------------------------------------------------------- */
    /*  BASIC FUNCTIONALITY TESTS                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorAndBasicOperations() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();

        // initially empty
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        // put a value
        Integer prev = map.put("one", 1);
        assertNull(prev);
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertTrue(map.containsKey("one"));
        assertTrue(map.containsValue(1));
        assertEquals(1, map.size());
        assertFalse(map.isEmpty());

        // replace existing key
        Integer old = map.put("one", 11);
        assertEquals(Integer.valueOf(1), old);
        assertEquals(Integer.valueOf(11), map.get("one"));
        assertEquals(1, map.size());

        // remove existing key
        Integer removed = map.remove("one");
        assertEquals(Integer.valueOf(11), removed);
        assertFalse(map.containsKey("one"));
        assertEquals(0, map.size());

        // remove non‑existing key returns null
        assertNull(map.remove("missing"));
        assertEquals(0, map.size());

        // clear on already empty map
        map.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    public void testConstructorWithExistingMap() {
        Map<String, String> source = new HashMap<>();
        source.put("a", "alpha");
        source.put("b", "beta");

        CompactLinkedMap<String, String> map = new CompactLinkedMap<>(source);
        assertEquals(2, map.size());
        assertTrue(map.containsKey("a"));
        assertTrue(map.containsValue("beta"));
        assertEquals("alpha", map.get("a"));
        assertEquals("beta", map.get("b"));

        // ensure a defensive copy was made (modifying source does not affect map)
        source.put("c", "gamma");
        assertEquals(2, map.size());
        assertFalse(map.containsKey("c"));
    }

    @Test
    public void testPutAllAndClear() {
        CompactLinkedMap<Integer, String> map = new CompactLinkedMap<>();
        Map<Integer, String> other = new HashMap<>();
        other.put(10, "ten");
        other.put(20, "twenty");

        map.putAll(other);
        assertEquals(2, map.size());
        assertTrue(map.containsKey(10));
        assertEquals("ten", map.get(10));

        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void testNullKeyAndNullValueHandling() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();

        // null key
        map.put(null, "nullKey");
        assertTrue(map.containsKey(null));
        assertEquals("nullKey", map.get(null));

        // null value
        map.put("nullValue", null);
        assertTrue(map.containsKey("nullValue"));
        assertTrue(map.containsValue(null));
        assertNull(map.get("nullValue"));

        // both null
        map.put(null, null);
        assertTrue(map.containsKey(null));
        assertTrue(map.containsValue(null));
        assertNull(map.get(null));

        assertEquals(2, map.size()); // keys: null and "nullValue"
    }

    @Test
    public void testEqualsAndHashCode() {
        CompactLinkedMap<String, Integer> map1 = new CompactLinkedMap<>();
        map1.put("x", 100);
        map1.put("y", 200);

        CompactLinkedMap<String, Integer> map2 = new CompactLinkedMap<>();
        map2.put("x", 100);
        map2.put("y", 200);

        // equality
        assertTrue(map1.equals(map2));
        assertTrue(map2.equals(map1));
        assertEquals(map1.hashCode(), map2.hashCode());

        // different content
        map2.put("z", 300);
        assertFalse(map1.equals(map2));
        assertNotEquals(map1.hashCode(), map2.hashCode());

        // equality with a plain HashMap having same entries
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("x", 100);
        hashMap.put("y", 200);
        assertTrue(map1.equals(hashMap));
        assertTrue(hashMap.equals(map1));
    }

    @Test
    public void testToStringContainsEntries() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        map.put("k1", "v1");
        map.put("k2", "v2");

        String s = map.toString();
        assertNotNull(s);
        // The exact format is not guaranteed; we just ensure it mentions the keys/values.
        assertThat(s, both(containsString("k1")).and(containsString("v1")));
        assertThat(s, both(containsString("k2")).and(containsString("v2")));
    }

    @Test
    public void testKeySetValuesEntrySetReflectChanges() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        Set<String> keys = map.keySet();
        Collection<Integer> values = map.values();
        Set<Map.Entry<String, Integer>> entries = map.entrySet();

        assertEquals(3, keys.size());
        assertTrue(keys.containsAll(java.util.Arrays.asList("a", "b", "c")));

        assertEquals(3, values.size());
        assertTrue(values.containsAll(java.util.Arrays.asList(1, 2, 3)));

        assertEquals(3, entries.size());
        for (Map.Entry<String, Integer> e : entries) {
            assertEquals(e.getValue(), map.get(e.getKey()));
        }

        // remove through iterator and verify map updates
        keys.remove("b");
        assertFalse(map.containsKey("b"));
        assertEquals(2, map.size());
    }

    @Test
    public void testMinusCreatesNewMapWithoutKey() {
        CompactLinkedMap<String, String> original = new CompactLinkedMap<>();
        original.put("keep", "yes");
        original.put("remove", "no");

        Map<String, String> minusMap = original.minus("remove");
        // original must stay unchanged
        assertEquals(2, original.size());
        assertTrue(original.containsKey("remove"));

        // minusMap must not contain the removed key
        assertEquals(1, minusMap.size());
        assertFalse(minusMap.containsKey("remove"));
        assertTrue(minusMap.containsKey("keep"));
    }

    @Test
    public void testPlusAddsOrReplacesEntry() {
        CompactLinkedMap<String, Integer> original = new CompactLinkedMap<>();
        original.put("a", 1);
        original.put("b", 2);

        // Build a map to add
        Map<String, Integer> toAdd = new HashMap<>();
        toAdd.put("c", 3);   // new entry
        toAdd.put("a", 10);  // replacement for existing key

        Map<String, Integer> plusMap = original.plus(toAdd);
        // original unchanged
        assertEquals(2, original.size());
        assertEquals(Integer.valueOf(1), original.get("a"));
        assertEquals(Integer.valueOf(2), original.get("b"));
        assertFalse(original.containsKey("c"));

        // plusMap reflects the addition/replacement
        assertEquals(3, plusMap.size());
        assertEquals(Integer.valueOf(10), plusMap.get("a"));
        assertEquals(Integer.valueOf(2), plusMap.get("b"));
        assertEquals(Integer.valueOf(3), plusMap.get("c"));
    }

    /* ---------------------------------------------------------------------- */
    /*  EDGE CASES & EXCEPTION HANDLING                                        */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullMapThrowsException() {
        new CompactLinkedMap<>(null);
    }

    @Test(expected = NullPointerException.class)
    public void testPutAllWithNullMapThrowsException() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        map.putAll(null);
    }

    @Test
    public void testRemoveFromEmptyMapReturnsNull() {
        CompactLinkedMap<Integer, String> map = new CompactLinkedMap<>();
        assertNull(map.remove(999));
    }

    @Test
    public void testContainsKeyAndValueWithNullOnEmptyMap() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        assertFalse(map.containsKey(null));
        assertFalse(map.containsValue(null));
    }

    @Test
    public void testMinusWithNonExistingKeyReturnsIdenticalMap() {
        CompactLinkedMap<String, String> original = new CompactLinkedMap<>();
        original.put("x", "X");
        Map<String, String> result = original.minus("nonexistent");
        // result should be equal to original but not the same instance
        assertEquals(original, result);
        assertNotSame(original, result);
    }

    @Test
    public void testPlusWithEmptyMapReturnsCopy() {
        CompactLinkedMap<String, Integer> original = new CompactLinkedMap<>();
        original.put("k", 1);
        Map<String, Integer> result = original.plus(new HashMap<String, Integer>());
        // result should be equal to original but a different instance
        assertEquals(original, result);
        assertNotSame(original, result);
    }

    @Test
    public void testHashCodeConsistencyAfterMutations() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        int h1 = map.hashCode();

        map.put("one", 1);
        int h2 = map.hashCode();
        assertNotEquals(h1, h2);

        map.remove("one");
        int h3 = map.hashCode();
        assertEquals(h1, h3);
    }
}
