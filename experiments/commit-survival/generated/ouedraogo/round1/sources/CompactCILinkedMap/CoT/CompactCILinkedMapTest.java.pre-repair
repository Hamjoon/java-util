package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CompactCILinkedMapTest {

    /* -------------------------------------------------
     *  Public API of CompactCILinkedMap (including inherited)
     * -------------------------------------------------
     *
     * Constructors
     *   CompactCILinkedMap()
     *   CompactCILinkedMap(Map<K,V> other)
     *
     * Inherited from CompactMap (Map)
     *   int size()
     *   boolean isEmpty()
     *   boolean containsKey(Object key)
     *   boolean containsValue(Object value)
     *   V get(Object key)
     *   V put(K key, V value)
     *   V remove(Object key)
     *   void putAll(Map<? extends K, ? extends V> m)
     *   void clear()
     *   int hashCode()
     *   boolean equals(Object o)
     *   String toString()
     *   Set<K> keySet()
     *   Collection<V> values()
     *   Set<Map.Entry<K,V>> entrySet()
     *   Map<K,V> minus(Object removeMe)
     *   Map<K,V> plus(Object right)
     */

    /*** BASIC FUNCTIONALITY ***/

    @Test
    public void testDefaultConstructorCreatesEmptyMap() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void testConstructorWithOtherMapCopiesEntries() {
        Map<String, Integer> source = new HashMap<>();
        source.put("One", 1);
        source.put("Two", 2);
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>(source);
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(1), map.get("One"));
        assertEquals(Integer.valueOf(2), map.get("Two"));
    }

    @Test
    public void testCaseInsensitivePutAndGet() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("Key", "value1");
        // Different case should retrieve the same value
        assertEquals("value1", map.get("key"));
        assertEquals("value1", map.get("KEY"));
        // Updating with different case should replace the value
        map.put("kEy", "value2");
        assertEquals("value2", map.get("KEY"));
        assertEquals(1, map.size());
    }

    @Test
    public void testOriginalCaseRetainedInKeySet() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        map.put("First", 1);
        map.put("second", 2);
        map.put("THIRD", 3);
        Set<String> keys = map.keySet();
        // The case of the original keys must be retained
        assertThat(keys, containsInAnyOrder("First", "second", "THIRD"));
        // Order must be insertion order (LinkedHashMap behaviour)
        Iterator<String> it = keys.iterator();
        assertEquals("First", it.next());
        assertEquals("second", it.next());
        assertEquals("THIRD", it.next());
    }

    @Test
    public void testNonStringKeyIsCaseSensitive() {
        CompactCILinkedMap<Integer, String> map = new CompactCILinkedMap<>();
        map.put(1, "one");
        map.put(2, "two");
        assertEquals("one", map.get(1));
        assertNull(map.get("1")); // non‑String key should not be treated case‑insensitively
    }

    @Test
    public void testRemoveWithDifferentCase() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("Alpha", "A");
        map.put("Beta", "B");
        assertEquals("A", map.remove("ALPHA"));
        assertFalse(map.containsKey("alpha"));
        assertEquals(1, map.size());
    }

    @Test
    public void testContainsKeyCaseInsensitive() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("Hello", "World");
        assertTrue(map.containsKey("hello"));
        assertTrue(map.containsKey("HELLO"));
        assertFalse(map.containsKey("Bye"));
    }

    @Test
    public void testPutAllCopiesAllEntries() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        Map<String, Integer> other = new HashMap<>();
        other.put("A", 10);
        other.put("B", 20);
        map.putAll(other);
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(10), map.get("a"));
        assertEquals(Integer.valueOf(20), map.get("b"));
    }

    @Test
    public void testClearEmptiesMap() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("x", "X");
        map.put("y", "Y");
        assertFalse(map.isEmpty());
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void testMinusRemovesEntry() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        map.put("One", 1);
        map.put("Two", 2);
        Map<String, Integer> result = map.minus("ONE"); // case‑insensitive removal
        assertEquals(1, result.size());
        assertFalse(result.containsKey("One"));
        assertTrue(result.containsKey("Two"));
    }

    @Test
    public void testPlusAddsEntry() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        map.put("One", 1);
        Map<String, Integer> result = map.plus("TWO");
        // The plus method is expected to return a new map with the supplied key added (value null)
        assertEquals(2, result.size());
        assertTrue(result.containsKey("One"));
        assertTrue(result.containsKey("TWO"));
        assertNull(result.get("TWO"));
    }

    @Test
    public void testEqualsAndHashCodeConsistency() {
        CompactCILinkedMap<String, String> map1 = new CompactCILinkedMap<>();
        CompactCILinkedMap<String, String> map2 = new CompactCILinkedMap<>();
        map1.put("Key", "Value");
        map2.put("key", "Value"); // different case, same logical entry
        assertEquals(map1, map2);
        assertEquals(map1.hashCode(), map2.hashCode());
    }

    /*** EDGE CASES & EXCEPTION SCENARIOS ***/

    @Test
    public void testNullKeyIsSupported() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put(null, "nullValue");
        assertTrue(map.containsKey(null));
        assertEquals("nullValue", map.get(null));
        // Removing null key
        assertEquals("nullValue", map.remove(null));
        assertFalse(map.containsKey(null));
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullMapThrowsException() {
        // CompactMap constructor likely throws NPE when passed a null map.
        new CompactCILinkedMap<>(null);
    }

    @Test
    public void testDuplicateKeySameCaseOverridesValue() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        map.put("dup", 1);
        Integer previous = map.put("dup", 2);
        assertEquals(Integer.valueOf(1), previous);
        assertEquals(Integer.valueOf(2), map.get("dup"));
        assertEquals(1, map.size());
    }

    @Test
    public void testInsertionOrderIsPreserved() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        map.put("first", 1);
        map.put("second", 2);
        map.put("third", 3);
        List<String> keysInOrder = new ArrayList<>();
        for (String k : map.keySet()) {
            keysInOrder.add(k);
        }
        assertThat(keysInOrder, contains("first", "second", "third"));
    }

    @Test
    public void testValuesCollectionReflectsUpdates() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("A", "Alpha");
        map.put("B", "Beta");
        Collection<String> values = map.values();
        assertThat(values, containsInAnyOrder("Alpha", "Beta"));
        map.put("a", "Gamma"); // same logical key, different case, updates value
        assertThat(values, contains("Gamma")); // only one value now
        assertEquals(1, values.size());
    }

    @Test
    public void testEntrySetReflectsCaseInsensitiveBehaviour() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("Key", "V1");
        map.put("kEy", "V2"); // should replace previous entry
        Set<Map.Entry<String, String>> entries = map.entrySet();
        assertEquals(1, entries.size());
        Map.Entry<String, String> entry = entries.iterator().next();
        // The key stored should retain the case of the first insertion ("Key")
        assertEquals("Key", entry.getKey());
        assertEquals("V2", entry.getValue());
    }
}
