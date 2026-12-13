package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CompactCILinkedMapTest {

    /**
     * Verify that the map stores entries and retrieves them irrespective of the case of the key.
     */
    @Test
    public void testPutAndGetCaseInsensitive() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();

        map.put("KeyOne", 1);
        map.put("keyTwo", 2);
        map.put("KEYTHREE", 3);

        // Different case look‑ups must return the same values
        assertEquals(Integer.valueOf(1), map.get("keyone"));
        assertEquals(Integer.valueOf(2), map.get("KEYTWO"));
        assertEquals(Integer.valueOf(3), map.get("keythree"));

        // Original case should be preserved in the keySet
        Set<String> keys = map.keySet();
        assertThat(keys, containsInAnyOrder("KeyOne", "keyTwo", "KEYTHREE"));
    }

    /**
     * Adding a key that differs only by case must replace the existing entry
     * and not increase the size of the map.
     */
    @Test
    public void testOverwriteWithDifferentCase() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();

        map.put("Apple", "red");
        assertEquals(1, map.size());

        // Overwrite using a different case
        map.put("apple", "green");
        assertEquals(1, map.size());
        assertEquals("green", map.get("APPLE"));
        assertEquals("green", map.get("Apple"));
    }

    /**
     * The map must preserve insertion order because it delegates to a LinkedHashMap.
     */
    @Test
    public void testInsertionOrderPreserved() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();

        map.put("first", 1);
        map.put("second", 2);
        map.put("third", 3);

        List<String> expectedOrder = Arrays.asList("first", "second", "third");
        List<String> actualOrder = new ArrayList<>();
        for (Map.Entry<String, Integer> e : map.entrySet()) {
            actualOrder.add(e.getKey());
        }

        assertEquals(expectedOrder, actualOrder);
    }

    /**
     * Constructing the map from an existing map must copy all entries and retain
     * case‑insensitive behaviour.
     */
    @Test
    public void testConstructorFromExistingMap() {
        Map<String, String> source = new HashMap<>();
        source.put("One", "1");
        source.put("Two", "2");
        source.put("THREE", "3");

        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>(source);

        assertEquals(3, map.size());
        assertEquals("1", map.get("one"));
        assertEquals("2", map.get("TWO"));
        assertEquals("3", map.get("three"));
    }

    /**
     * Removing a key should be case‑insensitive.
     */
    @Test
    public void testRemoveCaseInsensitive() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("Alpha", "A");
        map.put("Beta", "B");

        assertEquals("A", map.remove("ALPHA"));
        assertNull(map.get("alpha"));
        assertFalse(map.containsKey("ALPHA"));
        assertTrue(map.containsKey("Beta"));
        assertEquals(1, map.size());
    }

    /**
     * Verify clear() empties the map and isEmpty() reports correctly.
     */
    @Test
    public void testClearAndIsEmpty() {
        CompactCILinkedMap<Integer, String> map = new CompactCILinkedMap<>();
        map.put(1, "one");
        map.put(2, "two");

        assertFalse(map.isEmpty());
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    /**
     * The map should support null keys (behaviour of the underlying
     * CaseInsensitiveMap is to treat null as a normal key).
     */
    @Test
    public void testNullKeySupport() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put(null, "nullValue");
        map.put("NotNull", "value");

        assertEquals("nullValue", map.get(null));
        assertTrue(map.containsKey(null));
        assertEquals(2, map.size());

        // Removing null key
        assertEquals("nullValue", map.remove(null));
        assertFalse(map.containsKey(null));
        assertEquals(1, map.size());
    }

    /**
     * The minus() method must return a new map without the specified key,
     * respecting case‑insensitivity.
     */
    @Test
    public void testMinusCreatesNewMapWithoutKey() {
        CompactCILinkedMap<String, Integer> original = new CompactCILinkedMap<>();
        original.put("One", 1);
        original.put("Two", 2);
        original.put("Three", 3);

        Map<String, Integer> reduced = original.minus("tWo"); // different case

        // Original map unchanged
        assertEquals(3, original.size());
        assertTrue(original.containsKey("Two"));

        // Reduced map does not contain the key (any case)
        assertEquals(2, reduced.size());
        assertFalse(reduced.containsKey("two"));
        assertFalse(reduced.containsKey("TWO"));
    }

    /**
     * The plus() method must return a new map that contains the additional entry,
     * again respecting case‑insensitivity.
     */
    @Test
    public void testPlusCreatesNewMapWithAdditionalEntry() {
        CompactCILinkedMap<String, String> original = new CompactCILinkedMap<>();
        original.put("A", "a");

        Map<String, String> extended = original.plus("b"); // key is "b", value is null (as per CompactMap.plus contract)

        // original unchanged
        assertEquals(1, original.size());
        assertTrue(original.containsKey("A"));

        // extended map contains the new key (case‑insensitive)
        assertEquals(2, extended.size());
        assertTrue(extended.containsKey("b"));
        assertNull(extended.get("b"));
    }

    /**
     * Verify that the configuration map reports case‑sensitivity as false.
     */
    @Test
    public void testConfigReportsCaseInsensitive() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        Map<String, Object> config = map.getConfig();

        // The key defined in CompactMap for case sensitivity is "caseSensitive"
        assertTrue(config.containsKey(CompactMap.CASE_SENSITIVE));
        assertEquals(Boolean.FALSE, config.get(CompactMap.CASE_SENSITIVE));
    }

    /**
     * Equality and hashCode must be consistent with normal Map contract.
     */
    @Test
    public void testEqualsAndHashCode() {
        CompactCILinkedMap<String, Integer> map1 = new CompactCILinkedMap<>();
        CompactCILinkedMap<String, Integer> map2 = new CompactCILinkedMap<>();

        map1.put("X", 10);
        map1.put("Y", 20);

        map2.put("x", 10); // different case, same logical key
        map2.put("y", 20);

        assertEquals(map1, map2);
        assertEquals(map1.hashCode(), map2.hashCode());

        // Changing a value breaks equality
        map2.put("Y", 99);
        assertNotEquals(map1, map2);
    }
}
