package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CompactCILinkedMapTest {

    @Test
    public void testDefaultConstructorCreatesEmptyMap() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        assertTrue("Map should be empty after default construction", map.isEmpty());
        assertEquals("Size should be 0", 0, map.size());
    }

    @Test
    public void testConstructorFromOtherMapCopiesEntriesCaseInsensitively() {
        Map<String, Integer> source = new HashMap<>();
        source.put("Alpha", 1);
        source.put("Beta", 2);
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>(source);

        // original keys are present (case‑insensitive)
        assertEquals(Integer.valueOf(1), map.get("alpha"));
        assertEquals(Integer.valueOf(2), map.get("BETA"));
        // size should match source size
        assertEquals(2, map.size());
    }

    @Test
    public void testPutAndGetCaseInsensitiveBehavior() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("KeyOne", "value1");
        map.put("KEYTWO", "value2");

        // Retrieval with different case
        assertEquals("value1", map.get("keyone"));
        assertEquals("value2", map.get("keytwo"));

        // containsKey should be case‑insensitive
        assertTrue(map.containsKey("KEYONE"));
        assertTrue(map.containsKey("keytwo"));
        assertFalse(map.containsKey("nonexistent"));
    }

    @Test
    public void testRemoveIsCaseInsensitive() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        map.put("RemoveMe", 99);
        assertEquals(Integer.valueOf(99), map.remove("removeme"));
        assertFalse(map.containsKey("REMOVEME"));
        assertTrue(map.isEmpty());
    }

    @Test
    public void testPutAllPreservesCaseInsensitiveLookupAndInsertionOrder() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        Map<String, Integer> toPut = new LinkedHashMap<>();
        toPut.put("First", 1);
        toPut.put("Second", 2);
        toPut.put("Third", 3);
        map.putAll(toPut);

        // verify order via keySet iterator
        List<String> expectedOrder = Arrays.asList("First", "Second", "Third");
        List<String> actualOrder = new ArrayList<>(map.keySet());
        assertEquals(expectedOrder, actualOrder);

        // case‑insensitive lookup
        assertEquals(Integer.valueOf(2), map.get("second"));
        assertEquals(Integer.valueOf(3), map.get("THIRD"));
    }

    @Test
    public void testClearEmptiesMap() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("A", "a");
        map.put("B", "b");
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void testKeySetAndValuesReflectCurrentState() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("One", "1");
        map.put("Two", "2");
        map.put("Three", "3");

        Set<String> keys = map.keySet();
        Collection<String> values = map.values();

        assertThat(keys, containsInAnyOrder("One", "Two", "Three"));
        assertThat(values, containsInAnyOrder("1", "2", "3"));
    }

    @Test
    public void testEntrySetIterationOrderMatchesInsertionOrder() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        map.put("a", 10);
        map.put("b", 20);
        map.put("c", 30);

        List<Map.Entry<String, Integer>> entries = new ArrayList<>(map.entrySet());
        assertEquals("a", entries.get(0).getKey());
        assertEquals(Integer.valueOf(10), entries.get(0).getValue());
        assertEquals("b", entries.get(1).getKey());
        assertEquals(Integer.valueOf(20), entries.get(1).getValue());
        assertEquals("c", entries.get(2).getKey());
        assertEquals(Integer.valueOf(30), entries.get(2).getValue());
    }

    @Test
    public void testMinusCreatesNewMapWithoutSpecifiedKey() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("keep", "yes");
        map.put("remove", "no");

        Map<String, String> reduced = map.minus("REMOVE"); // case‑insensitive removal
        assertFalse("Reduced map should not contain the removed key", reduced.containsKey("remove"));
        assertTrue("Reduced map should still contain other keys", reduced.containsKey("keep"));
        // original map must stay unchanged
        assertTrue(map.containsKey("remove"));
        assertEquals(2, map.size());
    }

    @Test
    public void testPlusCreatesNewMapWithAdditionalEntry() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        map.put("x", 1);
        map.put("y", 2);

        // The plus method expects an Object; we use a Map.Entry as the argument.
        Map.Entry<String, Integer> newEntry = new AbstractMap.SimpleEntry<>("z", 3);
        Map<String, Integer> extended = map.plus(newEntry);

        // Verify original map unchanged
        assertEquals(2, map.size());
        assertFalse(map.containsKey("z"));

        // Verify new map contains all original entries plus the new one
        assertEquals(3, extended.size());
        assertTrue(extended.containsKey("z"));
        assertEquals(Integer.valueOf(3), extended.get("Z")); // case‑insensitive lookup
    }

    @Test
    public void testGetConfigContainsExpectedKeys() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        Map<String, Object> config = map.getConfig();

        // The CompactMap class defines several public static final String constants.
        // Verify that the config map contains at least the COMPACT_SIZE key.
        assertNotNull("Config map should not be null", config);
        assertTrue("Config should contain COMPACT_SIZE key",
                config.containsKey(CompactMap.COMPACT_SIZE));
    }

    @Test
    public void testWithConfigReturnsMapWithSameConfiguration() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        Map<String, Object> newConfig = new HashMap<>();
        newConfig.put(CompactMap.COMPACT_SIZE, 8);
        newConfig.put(CompactMap.CASE_SENSITIVE, Boolean.FALSE);

        CompactCILinkedMap<String, String> configuredMap = (CompactCILinkedMap<String, String>) map.withConfig(newConfig);
        Map<String, Object> retrievedConfig = configuredMap.getConfig();

        assertEquals("Config should reflect the supplied COMPACT_SIZE", 8, retrievedConfig.get(CompactMap.COMPACT_SIZE));
        assertEquals("Config should reflect the supplied CASE_SENSITIVE", Boolean.FALSE, retrievedConfig.get(CompactMap.CASE_SENSITIVE));
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        CompactCILinkedMap<String, Integer> map1 = new CompactCILinkedMap<>();
        CompactCILinkedMap<String, Integer> map2 = new CompactCILinkedMap<>();

        map1.put("A", 1);
        map1.put("B", 2);

        map2.put("a", 1); // different case but should be considered equal
        map2.put("b", 2);

        assertTrue("Maps with same entries (case‑insensitive) should be equal", map1.equals(map2));
        assertEquals("Equal maps must have same hashCode", map1.hashCode(), map2.hashCode());
    }

    @Test
    public void testToStringContainsEntries() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("first", "1st");
        map.put("second", "2nd");

        String s = map.toString();
        assertThat(s, both(containsString("first")).and(containsString("second")));
        assertThat(s, both(containsString("1st")).and(containsString("2nd")));
    }
}
