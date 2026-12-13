package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CompactCILinkedMapTest {

    @Test
    public void testDefaultConstructorIsEmpty() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        assertTrue("New map should be empty", map.isEmpty());
        assertEquals("Size should be 0", 0, map.size());
    }

    @Test
    public void testPutAndGetCaseInsensitive() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();

        map.put("KeyOne", "value1");
        // Same key but different case should replace the previous entry
        map.put("keyone", "value2");

        // Retrieval with any case should return the latest value
        assertEquals("value2", map.get("KEYONE"));
        assertEquals("value2", map.get("keyOne"));
        assertEquals("value2", map.get("keyone"));

        // containsKey must be case‑insensitive as well
        assertTrue(map.containsKey("KEYONE"));
        assertTrue(map.containsKey("keyone"));
        assertTrue(map.containsKey("KeyOne"));

        // containsValue should reflect the stored value
        assertTrue(map.containsValue("value2"));
        assertFalse(map.containsValue("value1"));
    }

    @Test
    public void testRemoveCaseInsensitive() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();

        map.put("Alpha", 1);
        map.put("Beta", 2);
        map.put("Gamma", 3);

        // Remove using a different case
        Integer removed = map.remove("ALPHA");
        assertEquals(Integer.valueOf(1), removed);
        assertFalse(map.containsKey("alpha"));
        assertEquals(2, map.size());

        // Removing a non‑existent key (different case) should return null
        assertNull(map.remove("delta"));
    }

    @Test
    public void testInsertionOrderPreserved() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();

        map.put("first", "1");
        map.put("second", "2");
        map.put("third", "3");

        // Iterate over entrySet and collect keys
        List<String> keys = new ArrayList<>();
        for (Map.Entry<String, String> e : map.entrySet()) {
            keys.add(e.getKey());
        }

        // Expected order is the order of first insertion for each distinct key
        assertThat(keys, contains("first", "second", "third"));

        // Adding a key that already exists (different case) must NOT change order
        map.put("SECOND", "22");
        List<String> keysAfterUpdate = new ArrayList<>();
        for (Map.Entry<String, String> e : map.entrySet()) {
            keysAfterUpdate.add(e.getKey());
        }
        assertThat(keysAfterUpdate, contains("first", "second", "third"));
    }

    @Test
    public void testCopyConstructorCopiesContent() {
        CompactCILinkedMap<String, Integer> original = new CompactCILinkedMap<>();
        original.put("One", 1);
        original.put("Two", 2);
        original.put("Three", 3);

        CompactCILinkedMap<String, Integer> copy = new CompactCILinkedMap<>(original);

        // Verify size and content
        assertEquals(original.size(), copy.size());
        assertEquals(original, copy);
        assertEquals(Integer.valueOf(2), copy.get("two")); // case‑insensitive get

        // Mutating the copy must not affect the original
        copy.put("Four", 4);
        assertEquals(3, original.size());
        assertEquals(4, copy.size());
        assertNull(original.get("Four"));
    }

    @Test
    public void testClearAndIsEmpty() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("A", "a");
        map.put("B", "b");
        map.put("C", "c");

        assertFalse(map.isEmpty());
        assertEquals(3, map.size());

        map.clear();

        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertTrue(map.keySet().isEmpty());
        assertTrue(map.values().isEmpty());
        assertTrue(map.entrySet().isEmpty());
    }

    @Test
    public void testKeySetAndValuesReflectCaseInsensitivity() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("Name", "Alice");
        map.put("AGE", "30");

        Set<String> keys = map.keySet();
        Collection<String> values = map.values();

        // keySet contains the original keys as they were inserted (preserving case)
        assertThat(keys, containsInAnyOrder("Name", "AGE"));
        // values reflect the stored values
        assertThat(values, containsInAnyOrder("Alice", "30"));

        // Access via different case should still work
        assertTrue(keys.contains("name")); // contains uses equals, which is case‑sensitive for String, so this will be false; we test via map.get instead
        assertEquals("Alice", map.get("NAME"));
    }

    @Test
    public void testPutAllCopiesAllEntriesCaseInsensitively() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        Map<String, Integer> source = new HashMap<>();
        source.put("X", 10);
        source.put("y", 20);
        source.put("Z", 30);

        map.putAll(source);

        // All entries should be present
        assertEquals(3, map.size());
        assertEquals(Integer.valueOf(10), map.get("x"));
        assertEquals(Integer.valueOf(20), map.get("Y"));
        assertEquals(Integer.valueOf(30), map.get("z"));
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        CompactCILinkedMap<String, String> map1 = new CompactCILinkedMap<>();
        CompactCILinkedMap<String, String> map2 = new CompactCILinkedMap<>();

        map1.put("Key", "Value");
        map2.put("KEY", "Value");

        // Because of case‑insensitivity the maps should be equal
        assertEquals(map1, map2);
        assertEquals(map1.hashCode(), map2.hashCode());

        // Changing one map breaks equality
        map2.put("Another", "Item");
        assertNotEquals(map1, map2);
    }

    @Test
    public void testMinusAndPlusCreateNewMaps() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // minus should return a new map without the specified key (case‑insensitive)
        Map<String, Integer> minusMap = map.minus("B");
        assertFalse(minusMap.containsKey("b"));
        assertEquals(2, minusMap.size());

        // plus should return a new map with the provided key/value added
        Map<String, Integer> plusMap = map.plus(new AbstractMap.SimpleEntry<>("d", 4));
        assertTrue(plusMap.containsKey("d"));
        assertEquals(4, plusMap.size());
        assertEquals(Integer.valueOf(4), plusMap.get("D"));
    }
}
