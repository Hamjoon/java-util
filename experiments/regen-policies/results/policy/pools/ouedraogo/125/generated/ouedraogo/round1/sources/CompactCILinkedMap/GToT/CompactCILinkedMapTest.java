package com.cedarsoftware.util;

import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class CompactCILinkedMapTest {

    /* ----------------------------------------------------------------------
     *  Public method list (including inherited from CompactMap)
     * ----------------------------------------------------------------------
     *
     * Constructors
     *   CompactCILinkedMap()
     *   CompactCILinkedMap(Map<K,V> other)
     *
     * Inherited Map API (all are public in CompactMap)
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
     *
     * ---------------------------------------------------------------------- */

    /** Helper to create a map with a few entries (case‑mixed). */
    private CompactCILinkedMap<String, Integer> createSampleMap() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        map.put("One", 1);
        map.put("TWO", 2);
        map.put("three", 3);
        return map;
    }

    /* -------------------- Constructor Tests -------------------- */

    @Test
    public void testDefaultConstructorCreatesEmptyMap() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        assertTrue("Map should be empty after default construction", map.isEmpty());
        assertEquals("Size should be 0", 0, map.size());
    }

    @Test
    public void testConstructorWithMapCopiesEntriesCaseInsensitive() {
        Map<String, Integer> source = new HashMap<>();
        source.put("Alpha", 10);
        source.put("BETA", 20);
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>(source);

        // original entries must be present
        assertEquals(Integer.valueOf(10), map.get("alpha"));
        assertEquals(Integer.valueOf(20), map.get("beta"));

        // ensure the map reports the correct size
        assertEquals(2, map.size());
    }

    /* -------------------- Basic Map Operations -------------------- */

    @Test
    public void testPutAndGetAreCaseInsensitive() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("KeyOne", "value1");
        assertEquals("value1", map.get("keyone"));
        assertEquals("value1", map.get("KEYONE"));
    }

    @Test
    public void testPutNullKeyIsAllowedAndRetrievable() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put(null, "nullValue");
        assertTrue("Map should contain null key", map.containsKey(null));
        assertEquals("nullValue", map.get(null));
    }

    @Test
    public void testDuplicateCaseKeyReplacesExistingValue() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        map.put("Dup", 1);
        map.put("dup", 2); // should replace
        assertEquals(1, map.size());
        assertEquals(Integer.valueOf(2), map.get("DUP"));
    }

    @Test
    public void testRemoveIsCaseInsensitive() {
        CompactCILinkedMap<String, String> map = createSampleMap();
        String removed = map.remove("tWo");
        assertEquals("2", removed);
        assertFalse(map.containsKey("TWO"));
        assertEquals(2, map.size());
    }

    @Test
    public void testRemoveNonExistingKeyReturnsNull() {
        CompactCILinkedMap<String, String> map = createSampleMap();
        assertNull("Removing a non‑existent key should return null", map.remove("nonexistent"));
        assertEquals(3, map.size());
    }

    @Test
    public void testContainsKeyIsCaseInsensitive() {
        CompactCILinkedMap<String, Integer> map = createSampleMap();
        assertTrue(map.containsKey("ONE"));
        assertTrue(map.containsKey("two"));
        assertTrue(map.containsKey("ThReE"));
        assertFalse(map.containsKey("four"));
    }

    @Test
    public void testContainsValueWorks() {
        CompactCILinkedMap<String, Integer> map = createSampleMap();
        assertTrue(map.containsValue(2));
        assertFalse(map.containsValue(99));
    }

    @Test
    public void testSizeAndIsEmptyReflectContents() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        map.put("A", 1);
        assertFalse(map.isEmpty());
        assertEquals(1, map.size());

        map.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    public void testPutAllCopiesAllEntriesCaseInsensitive() {
        Map<String, Integer> source = new HashMap<>();
        source.put("First", 1);
        source.put("SECOND", 2);

        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        map.putAll(source);

        assertEquals(Integer.valueOf(1), map.get("first"));
        assertEquals(Integer.valueOf(2), map.get("second"));
        assertEquals(2, map.size());
    }

    @Test
    public void testClearEmptiesTheMap() {
        CompactCILinkedMap<String, String> map = createSampleMap();
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    /* -------------------- minus / plus Operations -------------------- */

    @Test
    public void testMinusReturnsNewMapWithoutSpecifiedKey() {
        CompactCILinkedMap<String, Integer> original = createSampleMap();
        Map<String, Integer> reduced = original.minus("two"); // case‑insensitive removal

        // original must stay unchanged
        assertEquals(3, original.size());
        assertTrue(original.containsKey("TWO"));

        // reduced map must not contain the removed entry
        assertEquals(2, reduced.size());
        assertFalse(reduced.containsKey("two"));
        assertTrue(reduced.containsKey("one"));
    }

    @Test
    public void testMinusWithNullKeyRemovesNullEntryOnly() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put(null, "nullVal");
        map.put("A", "a");

        Map<String, String> result = map.minus(null);
        assertEquals(1, result.size());
        assertFalse(result.containsKey(null));
        assertTrue(result.containsKey("A"));
    }

    @Test
    public void testPlusAddsEntryAndReturnsNewMap() {
        CompactCILinkedMap<String, Integer> original = createSampleMap();
        Map<String, Integer> extended = original.plus("FOUR");

        // original unchanged
        assertEquals(3, original.size());
        assertFalse(original.containsKey("FOUR"));

        // extended map contains the new key with null value (as per CompactMap.plus contract)
        assertEquals(4, extended.size());
        assertTrue(extended.containsKey("four"));
        assertNull(extended.get("four"));
    }

    @Test
    public void testPlusWithNullKeyAddsNullEntry() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("A", "a");
        Map<String, String> result = map.plus(null);
        assertEquals(2, result.size());
        assertTrue(result.containsKey(null));
        assertNull(result.get(null));
    }

    /* -------------------- Equality & Hashing -------------------- */

    @Test
    public void testEqualsAndHashCodeWithCaseInsensitiveKeys() {
        CompactCILinkedMap<String, Integer> map1 = new CompactCILinkedMap<>();
        map1.put("Key", 1);
        map1.put("Another", 2);

        CompactCILinkedMap<String, Integer> map2 = new CompactCILinkedMap<>();
        map2.put("key", 1);
        map2.put("another", 2);

        assertEquals("Maps with same logical entries should be equal", map1, map2);
        assertEquals("Hash codes must match for equal maps", map1.hashCode(), map2.hashCode());
    }

    @Test
    public void testEqualsWithDifferentMapImplementation() {
        CompactCILinkedMap<String, Integer> ciMap = new CompactCILinkedMap<>();
        ciMap.put("X", 5);
        ciMap.put("Y", 10);

        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("x", 5);
        hashMap.put("y", 10);

        // HashMap is case‑sensitive, so equality should be false
        assertNotEquals(ciMap, hashMap);
    }

    /* -------------------- Ordering Guarantees -------------------- */

    @Test
    public void testKeySetPreservesInsertionOrder() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        map.put("first", 1);
        map.put("second", 2);
        map.put("third", 3);

        List<String> expectedOrder = Arrays.asList("first", "second", "third");
        List<String> actualOrder = new ArrayList<>(map.keySet());

        assertEquals("Key set should reflect insertion order", expectedOrder, actualOrder);
    }

    @Test
    public void testValuesPreserveInsertionOrder() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        map.put("a", 10);
        map.put("b", 20);
        map.put("c", 30);

        List<Integer> expected = Arrays.asList(10, 20, 30);
        List<Integer> actual = new ArrayList<>(map.values());

        assertEquals("Values collection should preserve insertion order", expected, actual);
    }

    /* -------------------- toString Consistency -------------------- */

    @Test
    public void testToStringContainsAllEntries() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("one", "1");
        map.put("two", "2");

        String txt = map.toString();
        assertTrue(txt.contains("one=1"));
        assertTrue(txt.contains("two=2"));
    }
}
