package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Comprehensive JUnit 4 test suite for {@link CompactLinkedMap}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction (empty and from another map)</li>
 *   <li>Basic Map operations (put, get, remove, clear, containsKey/Value, putAll)</li>
 *   <li>Ordering guarantees (LinkedHashMap insertion order)</li>
 *   <li>Case‑sensitivity (should be case‑sensitive)</li>
 *   <li>Utility methods inherited from {@link CompactMap} (minus, plus, getConfig, withConfig, isDefaultCompactMap, getLogicalValueType)</li>
 * </ul>
 *
 * The test class lives in the same package as the class under test to avoid visibility issues
 * with package‑private members.
 */
public class CompactLinkedMapTest {

    @Test
    public void testEmptyConstructor() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        assertTrue("New map should be empty", map.isEmpty());
        assertEquals("Size of new map should be 0", 0, map.size());
    }

    @Test
    public void testConstructorFromExistingMap() {
        Map<String, Integer> source = new HashMap<>();
        source.put("one", 1);
        source.put("two", 2);
        source.put("three", 3);

        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>(source);
        assertEquals("Map should contain all entries from source", source.size(), map.size());
        for (Map.Entry<String, Integer> e : source.entrySet()) {
            assertTrue("Key from source must exist", map.containsKey(e.getKey()));
            assertEquals("Value must match source", e.getValue(), map.get(e.getKey()));
        }
    }

    @Test
    public void testPutAndGet() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        map.put("A", "Alpha");
        map.put("B", "Beta");
        map.put("C", "Gamma");

        assertEquals("Alpha", map.get("A"));
        assertEquals("Beta", map.get("B"));
        assertEquals("Gamma", map.get("C"));
        assertEquals(3, map.size());
    }

    @Test
    public void testOverwriteExistingKey() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("key", 1);
        assertEquals(Integer.valueOf(1), map.get("key"));
        map.put("key", 42);
        assertEquals(Integer.valueOf(42), map.get("key"));
        assertEquals(1, map.size());
    }

    @Test
    public void testCaseSensitivity() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        map.put("Key", "Upper");
        map.put("key", "Lower");
        assertEquals("Upper", map.get("Key"));
        assertEquals("Lower", map.get("key"));
        assertEquals(2, map.size());
        assertTrue(map.containsKey("Key"));
        assertTrue(map.containsKey("key"));
    }

    @Test
    public void testRemove() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        map.put("first", "1st");
        map.put("second", "2nd");
        assertEquals(2, map.size());

        String removed = map.remove("first");
        assertEquals("1st", removed);
        assertFalse(map.containsKey("first"));
        assertEquals(1, map.size());
    }

    @Test
    public void testPutAll() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("x", 10);

        Map<String, Integer> other = new HashMap<>();
        other.put("y", 20);
        other.put("z", 30);

        map.putAll(other);
        assertEquals(3, map.size());
        assertEquals(Integer.valueOf(10), map.get("x"));
        assertEquals(Integer.valueOf(20), map.get("y"));
        assertEquals(Integer.valueOf(30), map.get("z"));
    }

    @Test
    public void testClear() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        map.put("a", "A");
        map.put("b", "B");
        assertFalse(map.isEmpty());

        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void testContainsKeyAndContainsValue() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("one", 1);
        map.put("two", 2);

        assertTrue(map.containsKey("one"));
        assertFalse(map.containsKey("three"));

        assertTrue(map.containsValue(2));
        assertFalse(map.containsValue(99));
    }

    @Test
    public void testInsertionOrderPreserved() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("first", 1);
        map.put("second", 2);
        map.put("third", 3);

        // Verify the order of keySet matches insertion order
        String[] expected = {"first", "second", "third"};
        int i = 0;
        for (String key : map.keySet()) {
            assertEquals("Insertion order must be preserved", expected[i++], key);
        }

        // Verify entrySet order
        i = 0;
        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            assertEquals("Key order must be preserved", expected[i], entry.getKey());
            assertEquals("Value must match", Integer.valueOf(i + 1), entry.getValue());
            i++;
        }
    }

    @Test
    public void testMinusCreatesNewMapWithoutKey() {
        CompactLinkedMap<String, String> original = new CompactLinkedMap<>();
        original.put("keep", "value1");
        original.put("remove", "value2");

        Map<String, String> result = original.minus("remove");
        assertFalse("Result map should not contain removed key", result.containsKey("remove"));
        assertTrue("Result map should still contain other keys", result.containsKey("keep"));
        assertEquals("Original map must stay unchanged", 2, original.size());
        assertTrue(original.containsKey("remove"));
    }

    @Test
    public void testPlusMergesTwoMaps() {
        CompactLinkedMap<String, Integer> left = new CompactLinkedMap<>();
        left.put("a", 1);
        left.put("b", 2);

        Map<String, Integer> right = new HashMap<>();
        right.put("b", 20); // duplicate key, should be overridden by right
        right.put("c", 30);

        Map<String, Integer> merged = left.plus(right);
        assertEquals(3, merged.size());
        assertEquals(Integer.valueOf(1), merged.get("a"));
        assertEquals(Integer.valueOf(20), merged.get("b"));
        assertEquals(Integer.valueOf(30), merged.get("c"));
        // Ensure original maps are unchanged
        assertEquals(Integer.valueOf(2), left.get("b"));
        assertFalse(left.containsKey("c"));
    }

    @Test
    public void testIsDefaultCompactMap() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        assertTrue("A newly created CompactLinkedMap should be the default compact map", map.isDefaultCompactMap());
    }

    @Test
    public void testGetLogicalValueType() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        assertNotNull("LogicalValueType should never be null", map.getLogicalValueType());
    }

    @Test
    public void testConfigRoundTrip() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        map.put("x", "X");
        map.put("y", "Y");

        Map<String, Object> config = map.getConfig();
        assertNotNull("Config map must not be null", config);
        // The config map contains internal constants; we don't assert exact contents,
        // but we can verify that modifying it does not affect the original map when using withConfig.
        config.put("customKey", "customValue");

        CompactLinkedMap<String, String> withConfig = (CompactLinkedMap<String, String>) map.withConfig(config);
        assertEquals("Map size must stay the same after withConfig", map.size(), withConfig.size());
        assertEquals("Values must be preserved after withConfig", map.get("x"), withConfig.get("x"));
        // The custom config key should not become a map entry
        assertFalse(withConfig.containsKey("customKey"));
    }

    @Test
    public void testEqualsAndHashCodeConsistency() {
        CompactLinkedMap<String, Integer> map1 = new CompactLinkedMap<>();
        map1.put("one", 1);
        map1.put("two", 2);

        CompactLinkedMap<String, Integer> map2 = new CompactLinkedMap<>();
        map2.put("one", 1);
        map2.put("two", 2);

        assertEquals("Two maps with same entries must be equal", map1, map2);
        assertEquals("Hash codes must match for equal maps", map1.hashCode(), map2.hashCode());

        map2.put("three", 3);
        assertNotEquals("Maps with different entries must not be equal", map1, map2);
    }

    @Test
    public void testToStringContainsEntries() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("alpha", 100);
        map.put("beta", 200);
        String str = map.toString();
        assertThat(str, allOf(containsString("alpha=100"), containsString("beta=200")));
    }
}
