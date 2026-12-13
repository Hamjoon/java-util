package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CompactCILinkedMapTest {

    /* -------------------------------------------------
     *  List of public methods (including inherited) in CompactCILinkedMap
     * -------------------------------------------------
     * CompactCILinkedMap()
     * CompactCILinkedMap(Map<K,V> other)
     * int size()
     * boolean isEmpty()
     * boolean containsKey(Object key)
     * boolean containsValue(Object value)
     * V get(Object key)
     * V put(K key, V value)
     * V remove(Object key)
     * void putAll(Map<? extends K, ? extends V> m)
     * void clear()
     * int hashCode()
     * boolean equals(Object o)
     * String toString()
     * Set<K> keySet()
     * Collection<V> values()
     * Set<Map.Entry<K,V>> entrySet()
     * Map<K,V> minus(Object removeMe)
     * Map<K,V> plus(Object right)
     * static <K,V> CompactMap.Builder<K,V> builder()
     * ------------------------------------------------- */

    /** Helper to create a map with a few entries */
    private CompactCILinkedMap<String, String> createSampleMap() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("One", "1");
        map.put("Two", "2");
        map.put("Three", "3");
        return map;
    }

    /** Basic constructor test – empty map */
    @Test
    public void testNoArgConstructorCreatesEmptyMap() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        assertTrue("Map should be empty after construction", map.isEmpty());
        assertEquals("Size should be 0", 0, map.size());
    }

    /** Constructor that copies another map */
    @Test
    public void testMapConstructorCopiesEntriesCaseInsensitively() {
        Map<String, String> source = new HashMap<>();
        source.put("Alpha", "A");
        source.put("BETA", "B");
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>(source);

        // original keys are present (case‑insensitive)
        assertEquals("A", map.get("alpha"));
        assertEquals("B", map.get("beta"));
        // size reflects number of distinct keys
        assertEquals(2, map.size());
    }

    /** Basic put / get functionality and case‑insensitivity */
    @Test
    public void testPutAndGetCaseInsensitive() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("Key", "value1");
        assertEquals("value1", map.get("key"));
        assertEquals("value1", map.get("KEY"));

        // Overwrite with different case – should replace the same entry
        map.put("kEy", "value2");
        assertEquals("value2", map.get("KEY"));
        assertEquals(1, map.size());
    }

    /** containsKey / containsValue respect case‑insensitivity */
    @Test
    public void testContainsKeyAndValue() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("Foo", "Bar");
        assertTrue(map.containsKey("foo"));
        assertTrue(map.containsKey("FOO"));
        assertTrue(map.containsValue("Bar"));
        assertFalse(map.containsKey("baz"));
    }

    /** remove works case‑insensitively */
    @Test
    public void testRemoveCaseInsensitive() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("RemoveMe", "X");
        assertEquals("X", map.remove("removeme"));
        assertTrue(map.isEmpty());
    }

    /** putAll copies all entries and respects case‑insensitivity */
    @Test
    public void testPutAllCopiesEntries() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        Map<String, String> other = new HashMap<>();
        other.put("A", "1");
        other.put("b", "2");
        map.putAll(other);

        assertEquals("1", map.get("a"));
        assertEquals("2", map.get("B"));
        assertEquals(2, map.size());
    }

    /** clear empties the map */
    @Test
    public void testClearEmptiesMap() {
        CompactCILinkedMap<String, String> map = createSampleMap();
        assertFalse(map.isEmpty());
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    /** keySet, values, entrySet reflect insertion order (LinkedHashMap behavior) */
    @Test
    public void testInsertionOrderPreserved() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("first", "1");
        map.put("second", "2");
        map.put("third", "3");

        List<String> keys = new ArrayList<>(map.keySet());
        assertThat(keys, contains("first", "second", "third"));

        List<String> values = new ArrayList<>(map.values());
        assertThat(values, contains("1", "2", "3"));

        List<String> entryKeys = new ArrayList<>();
        for (Map.Entry<String, String> e : map.entrySet()) {
            entryKeys.add(e.getKey());
        }
        assertThat(entryKeys, contains("first", "second", "third"));
    }

    /** Updating an existing key does NOT change insertion order */
    @Test
    public void testUpdateDoesNotReorder() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("a", "1");
        map.put("b", "2");
        map.put("c", "3");
        // Update "B" using different case
        map.put("B", "22");

        List<String> keys = new ArrayList<>(map.keySet());
        assertThat(keys, contains("a", "b", "c"));
        assertEquals("22", map.get("b"));
    }

    /** equals works with another map having same entries irrespective of case */
    @Test
    public void testEqualsWithDifferentMapImplementation() {
        CompactCILinkedMap<String, String> map1 = new CompactCILinkedMap<>();
        map1.put("X", "10");
        map1.put("y", "20");

        Map<String, String> map2 = new HashMap<>();
        map2.put("x", "10");
        map2.put("Y", "20");

        assertTrue("Maps with same case‑insensitive entries should be equal", map1.equals(map2));
        assertTrue("Equality should be symmetric", map2.equals(map1));
    }

    /** hashCode is consistent with equals */
    @Test
    public void testHashCodeConsistency() {
        CompactCILinkedMap<String, String> map1 = new CompactCILinkedMap<>();
        map1.put("K1", "V1");
        map1.put("K2", "V2");

        Map<String, String> map2 = new HashMap<>();
        map2.put("k1", "V1");
        map2.put("k2", "V2");

        assertEquals(map2.hashCode(), map1.hashCode());
    }

    /** minus returns a new map without the specified key (case‑insensitive) */
    @Test
    public void testMinusRemovesKeyCaseInsensitive() {
        CompactCILinkedMap<String, String> map = createSampleMap();
        Map<String, String> result = map.minus("tWo");
        assertFalse(result.containsKey("two"));
        assertEquals(2, result.size());
        // original map unchanged
        assertTrue(map.containsKey("Two"));
    }

    /** plus adds a new entry (case‑insensitive) and returns a new map */
    @Test
    public void testPlusAddsEntryCaseInsensitive() {
        CompactCILinkedMap<String, String> map = createSampleMap();
        Map<String, String> result = map.plus("FOUR");
        assertTrue(result.containsKey("four"));
        assertEquals("null", result.get("four")); // default value is null
        assertEquals(4, result.size());
        // original map unchanged
        assertFalse(map.containsKey("four"));
    }

    /** toString contains all entries in insertion order */
    @Test
    public void testToStringRepresentation() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("a", "A");
        map.put("b", "B");
        String s = map.toString();
        assertThat(s, containsString("a=A"));
        assertThat(s, containsString("b=B"));
        // order check – the 'a' entry should appear before 'b'
        assertTrue(s.indexOf("a=A") < s.indexOf("b=B"));
    }

    /** Edge case: null key should throw NullPointerException on put */
    @Test(expected = NullPointerException.class)
    public void testPutNullKeyThrowsNPE() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put(null, "value");
    }

    /** Edge case: null key should throw NullPointerException on get */
    @Test(expected = NullPointerException.class)
    public void testGetNullKeyThrowsNPE() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.get(null);
    }

    /** Edge case: putAll with null argument should throw NullPointerException */
    @Test(expected = NullPointerException.class)
    public void testPutAllNullMapThrowsNPE() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.putAll(null);
    }

    /** Edge case: minus with null key should simply return a copy (no removal) */
    @Test
    public void testMinusNullKeyReturnsCopy() {
        CompactCILinkedMap<String, String> map = createSampleMap();
        Map<String, String> result = map.minus(null);
        assertEquals(map.size(), result.size());
        assertTrue(result.keySet().containsAll(map.keySet()));
    }

    /** Edge case: plus with null key should add a null key entry (behaviour defined by underlying map) */
    @Test
    public void testPlusNullKeyAddsEntry() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        Map<String, String> result = map.plus(null);
        // According to typical Map contract, null key is allowed in LinkedHashMap,
        // but our implementation may reject it – we simply verify behaviour.
        // If NPE is thrown, the test will fail, indicating a design decision.
        assertTrue(result.containsKey(null));
        assertEquals(1, result.size());
    }
}
