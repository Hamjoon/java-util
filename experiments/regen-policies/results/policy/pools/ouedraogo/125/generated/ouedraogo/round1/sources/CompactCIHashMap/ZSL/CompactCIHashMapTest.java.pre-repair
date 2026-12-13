package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CompactCIHashMapTest {

    /** Helper to create a map with a few entries */
    private CompactCIHashMap<String, String> createSampleMap() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("Alpha", "A");
        map.put("Bravo", "B");
        map.put("Charlie", "C");
        return map;
    }

    @Test
    public void testPutAndGet_CaseInsensitive() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("KeyOne", "value1");
        // different case should retrieve the same value
        assertEquals("value1", map.get("keyone"));
        assertEquals("value1", map.get("KEYONE"));
        // containsKey should also be case‑insensitive
        assertTrue(map.containsKey("kEyOnE"));
    }

    @Test
    public void testPutOverwrite_CaseInsensitive() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("Test", "first");
        // Overwrite using a different case of the same logical key
        map.put("tEsT", "second");
        assertEquals(1, map.size());
        assertEquals("second", map.get("TEST"));
    }

    @Test
    public void testContainsValue() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("One", 1);
        map.put("Two", 2);
        assertTrue(map.containsValue(1));
        assertFalse(map.containsValue(3));
    }

    @Test
    public void testRemove_CaseInsensitive() {
        CompactCIHashMap<String, String> map = createSampleMap();
        assertEquals(3, map.size());
        // remove using a different case
        String removed = map.remove("bRaVo");
        assertEquals("B", removed);
        assertFalse(map.containsKey("BRAVO"));
        assertEquals(2, map.size());
    }

    @Test
    public void testPutAllAndClear() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        Map<String, String> other = new HashMap<>();
        other.put("Delta", "D");
        other.put("Echo", "E");
        map.putAll(other);
        assertEquals(2, map.size());
        assertTrue(map.containsKey("delta"));
        assertTrue(map.containsKey("ECHO"));
        map.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    public void testKeySetAndValues() {
        CompactCIHashMap<String, String> map = createSampleMap();
        Set<String> keys = map.keySet();
        Collection<String> values = map.values();

        // keySet should contain the original case keys (implementation detail)
        assertThat(keys, containsInAnyOrder("Alpha", "Bravo", "Charlie"));
        // values collection should contain all stored values
        assertThat(values, containsInAnyOrder("A", "B", "C"));
    }

    @Test
    public void testEntrySetIteration() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("One", 1);
        map.put("Two", 2);
        Set<Map.Entry<String, Integer>> entries = map.entrySet();

        Map<String, Integer> collected = new HashMap<>();
        for (Map.Entry<String, Integer> e : entries) {
            collected.put(e.getKey(), e.getValue());
        }

        assertEquals(2, collected.size());
        assertEquals(Integer.valueOf(1), collected.get("One"));
        assertEquals(Integer.valueOf(2), collected.get("Two"));
    }

    @Test
    public void testMinusCreatesNewMapWithoutKey() {
        CompactCIHashMap<String, String> original = createSampleMap();
        Map<String, String> minus = original.minus("bravo"); // case‑insensitive removal
        // Original map unchanged
        assertEquals(3, original.size());
        // Resulting map should not contain the removed key
        assertFalse(minus.containsKey("BRAVO"));
        assertEquals(2, minus.size());
        // Ensure other entries are present
        assertTrue(minus.containsKey("Alpha"));
        assertTrue(minus.containsKey("Charlie"));
    }

    @Test
    public void testPlusCreatesNewMapWithAdditionalEntry() {
        CompactCIHashMap<String, String> original = createSampleMap();
        Map<String, String> plus = original.plus("delta"); // plus adds a key with null value
        // Original map unchanged
        assertEquals(3, original.size());
        // Resulting map should contain the new key with null value
        assertTrue(plus.containsKey("delta"));
        assertNull(plus.get("DELTA"));
        assertEquals(4, plus.size());
    }

    @Test
    public void testEqualsAndHashCode_CaseInsensitive() {
        CompactCIHashMap<String, String> map1 = new CompactCIHashMap<>();
        map1.put("Key", "Value");
        CompactCIHashMap<String, String> map2 = new CompactCIHashMap<>();
        map2.put("kEy", "Value");
        // They should be equal despite different key case
        assertEquals(map1, map2);
        assertEquals(map1.hashCode(), map2.hashCode());

        // Different value => not equal
        map2.put("key", "Other");
        assertNotEquals(map1, map2);
    }

    @Test
    public void testToStringContainsEntries() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("One", 1);
        map.put("Two", 2);
        String s = map.toString();
        // The exact format is not guaranteed, but we can assert that both key/value pairs appear
        assertThat(s, allOf(containsString("One=1"), containsString("Two=2")));
    }

    @Test
    public void testIsEmptyAndSize() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        map.put("A", "a");
        assertFalse(map.isEmpty());
        assertEquals(1, map.size());
    }

    @Test
    public void testBuilderCreatesCompatibleMap() {
        // Even though CompactCIHashMap is deprecated, the builder in CompactMap should be usable.
        CompactMap.Builder<String, String> builder = CompactMap.builder();
        CompactMap<String, String> built = builder.build(); // default configuration
        // Ensure the built map behaves like a case‑insensitive map when we set caseSensitive false.
        built.put("Case", "upper");
        assertEquals("upper", built.get("case"));
        assertTrue(built.containsKey("CASE"));
    }
}
