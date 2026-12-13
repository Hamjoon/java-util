package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CompactLinkedMapTest {

    /** Helper to create a map with a few entries */
    private CompactLinkedMap<String, Integer> createSampleMap() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        return map;
    }

    @Test
    public void testEmptyMapBehavior() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        assertTrue("New map should be empty", map.isEmpty());
        assertEquals("Size of new map should be 0", 0, map.size());
        assertNull("get on empty map returns null", map.get("any"));
        assertFalse("containsKey on empty map returns false", map.containsKey("any"));
        assertFalse("containsValue on empty map returns false", map.containsValue("any"));
        assertTrue("keySet of empty map is empty", map.keySet().isEmpty());
        assertTrue("values of empty map is empty", map.values().isEmpty());
        assertTrue("entrySet of empty map is empty", map.entrySet().isEmpty());
    }

    @Test
    public void testPutGetRemoveClear() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        assertNull("put returns null for new key", map.put("a", 10));
        assertEquals("size after one put", 1, map.size());

        assertEquals("get returns stored value", Integer.valueOf(10), map.get("a"));
        assertTrue("containsKey after put", map.containsKey("a"));
        assertTrue("containsValue after put", map.containsValue(10));

        assertEquals("put returns previous value when key exists", Integer.valueOf(10), map.put("a", 20));
        assertEquals("value updated after second put", Integer.valueOf(20), map.get("a"));
        assertEquals("size unchanged after updating existing key", 1, map.size());

        assertEquals("remove returns previous value", Integer.valueOf(20), map.remove("a"));
        assertNull("get after remove returns null", map.get("a"));
        assertEquals("size after remove", 0, map.size());

        // put multiple entries then clear
        map.put("x", 1);
        map.put("y", 2);
        map.clear();
        assertTrue("map should be empty after clear", map.isEmpty());
    }

    @Test
    public void testPutAllAndConstructorFromMap() {
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("alpha", 100);
        source.put("beta", 200);

        // use putAll
        CompactLinkedMap<String, Integer> map1 = new CompactLinkedMap<>();
        map1.putAll(source);
        assertEquals("size after putAll", 2, map1.size());
        assertEquals(Integer.valueOf(100), map1.get("alpha"));
        assertEquals(Integer.valueOf(200), map1.get("beta"));

        // use constructor that accepts a map
        CompactLinkedMap<String, Integer> map2 = new CompactLinkedMap<>(source);
        assertEquals("size after constructor copy", 2, map2.size());
        assertEquals(Integer.valueOf(100), map2.get("alpha"));
        assertEquals(Integer.valueOf(200), map2.get("beta"));
        // ensure the order is preserved (LinkedHashMap semantics)
        Iterator<String> it = map2.keySet().iterator();
        assertEquals("first key should be alpha", "alpha", it.next());
        assertEquals("second key should be beta", "beta", it.next());
    }

    @Test
    public void testInsertionOrderPreserved() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        map.put("first", "1");
        map.put("second", "2");
        map.put("third", "3");

        // keySet iteration order should match insertion order
        List<String> keys = new ArrayList<>(map.keySet());
        assertThat(keys, contains("first", "second", "third"));

        // values collection order should match insertion order
        List<String> values = new ArrayList<>(map.values());
        assertThat(values, contains("1", "2", "3"));

        // entrySet order should match insertion order
        List<Map.Entry<String, String>> entries = new ArrayList<>(map.entrySet());
        assertEquals("first entry key", "first", entries.get(0).getKey());
        assertEquals("second entry key", "second", entries.get(1).getKey());
        assertEquals("third entry key", "third", entries.get(2).getKey());
    }

    @Test
    public void testMinusAndPlusOperations() {
        CompactLinkedMap<String, Integer> base = createSampleMap(); // {one=1, two=2, three=3}
        // minus removes a key
        Map<String, Integer> minusMap = base.minus("two");
        assertFalse("minus result should not contain removed key", minusMap.containsKey("two"));
        assertEquals("size after minus", 2, minusMap.size());
        assertEquals(Integer.valueOf(1), minusMap.get("one"));
        assertEquals(Integer.valueOf(3), minusMap.get("three"));

        // plus adds a new entry (or replaces existing)
        Map<String, Integer> plusMap = base.plus("four");
        assertTrue("plus result should contain new key", plusMap.containsKey("four"));
        assertEquals("size after plus should be original size + 1", 4, plusMap.size());
        assertEquals(Integer.valueOf(1), plusMap.get("one"));
        assertEquals(Integer.valueOf(2), plusMap.get("two"));
        assertEquals(Integer.valueOf(3), plusMap.get("three"));
        assertNull("new key should map to null (plus without value)", plusMap.get("four"));
    }

    @Test
    public void testProtectedMethodsBehaviour() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();

        // getNewMap should return a LinkedHashMap instance
        Map<String, String> newMap = map.getNewMap();
        assertTrue("getNewMap should return a LinkedHashMap", newMap instanceof LinkedHashMap);

        // useCopyIterator is overridden to return false
        assertFalse("useCopyIterator should be false for CompactLinkedMap", map.useCopyIterator());

        // compactSize is defined in CompactMap (protected); ensure it is non‑negative
        int compactSize = map.compactSize();
        assertThat("compactSize should be >= 0", compactSize, greaterThanOrEqualTo(0));

        // The internal map created by getNewMap should have capacity = compactSize + 1.
        // Capacity is not directly observable, but we can infer that the map is empty and ready for inserts.
        assertTrue("new map should be empty initially", newMap.isEmpty());
    }

    @Test
    public void testEqualityAndHashCode() {
        CompactLinkedMap<String, Integer> mapA = new CompactLinkedMap<>();
        mapA.put("k1", 10);
        mapA.put("k2", 20);

        CompactLinkedMap<String, Integer> mapB = new CompactLinkedMap<>();
        mapB.put("k1", 10);
        mapB.put("k2", 20);

        assertEquals("Two maps with same entries should be equal", mapA, mapB);
        assertEquals("Hash codes should match for equal maps", mapA.hashCode(), mapB.hashCode());

        mapB.put("k3", 30);
        assertNotEquals("Maps with different entries should not be equal", mapA, mapB);
    }

    @Test
    public void testToStringContainsEntries() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        map.put("a", "apple");
        map.put("b", "banana");
        String s = map.toString();
        assertThat("toString should contain key a", s, containsString("a=apple"));
        assertThat("toString should contain key b", s, containsString("b=banana"));
    }
}
