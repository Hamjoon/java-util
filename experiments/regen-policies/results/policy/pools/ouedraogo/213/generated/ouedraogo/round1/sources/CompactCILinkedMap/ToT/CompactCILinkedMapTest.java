package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CompactCILinkedMapTest {

    /**
     * Verify that the map stores entries and retrieves them case‑insensitively.
     */
    @Test
    public void testPutAndGetCaseInsensitive() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();

        // put using mixed case keys
        map.put("One", 1);
        map.put("TWO", 2);
        map.put("ThReE", 3);

        // retrieve using different cases
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(Integer.valueOf(3), map.get("THREE"));

        // containsKey must also be case‑insensitive
        assertTrue(map.containsKey("ONE"));
        assertTrue(map.containsKey("two"));
        assertTrue(map.containsKey("tHrEe"));

        // overwriting a key with different case must replace the original entry
        map.put("ONE", 10);
        assertEquals(Integer.valueOf(10), map.get("one"));
        assertEquals(3, map.size()); // size unchanged
    }

    /**
     * Verify that the map preserves insertion order (LinkedHashMap behavior) even when keys differ only by case.
     */
    @Test
    public void testInsertionOrderPreserved() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();

        map.put("a", "first");
        map.put("B", "second");
        map.put("c", "third");
        map.put("A", "fourth"); // replaces key "a" but should keep original position

        List<String> expectedKeys = Arrays.asList("a", "B", "c"); // logical key order
        List<String> actualKeys = new ArrayList<>(map.keySet());

        assertThat(actualKeys, contains(expectedKeys.toArray()));
        // values must follow the same order
        List<String> expectedValues = Arrays.asList("fourth", "second", "third");
        List<String> actualValues = new ArrayList<>(map.values());
        assertThat(actualValues, contains(expectedValues.toArray()));
    }

    /**
     * Test removal of entries using keys of different case and verify map size updates correctly.
     */
    @Test
    public void testRemoveCaseInsensitive() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("KeyOne", "value1");
        map.put("KeyTwo", "value2");
        map.put("KeyThree", "value3");

        // remove using a different case
        String removed = map.remove("keytwo");
        assertEquals("value2", removed);
        assertFalse(map.containsKey("KEYTWO"));
        assertEquals(2, map.size());

        // remove a non‑existent key should return null and not affect size
        assertNull(map.remove("nonexistent"));
        assertEquals(2, map.size());
    }

    /**
     * Verify that {@code minus} creates a new map without the supplied key (case‑insensitive)
     * and that the original map remains unchanged.
     */
    @Test
    public void testMinusCreatesNewMap() {
        CompactCILinkedMap<String, Integer> original = new CompactCILinkedMap<>();
        original.put("Alpha", 1);
        original.put("Beta", 2);
        original.put("Gamma", 3);

        Map<String, Integer> reduced = original.minus("BETA");

        // reduced map should not contain the removed key
        assertFalse(reduced.containsKey("beta"));
        assertEquals(2, reduced.size());

        // original map must stay intact
        assertTrue(original.containsKey("Beta"));
        assertEquals(3, original.size());
    }

    /**
     * Verify that {@code plus} returns a new map containing all entries of the original
     * plus the supplied entry (case‑insensitive handling of the new key).
     */
    @Test
    public void testPlusAddsEntry() {
        CompactCILinkedMap<String, String> original = new CompactCILinkedMap<>();
        original.put("X", "x");
        original.put("Y", "y");

        // add a new entry using a different case for the key
        Map<String, String> extended = original.plus(new AbstractMap.SimpleEntry<>("z", "z"));
        // The API of plus expects an Object; the library treats Map.Entry specially.
        // For safety we use a Map with a single entry.
        Map<String, String> single = Collections.singletonMap("Z", "z");
        extended = original.plus(single);

        // extended map should contain the new entry (case‑insensitive)
        assertTrue(extended.containsKey("z"));
        assertEquals("z", extended.get("Z"));
        assertEquals(3, extended.size());

        // original map must be unchanged
        assertFalse(original.containsKey("Z"));
        assertEquals(2, original.size());
    }

    /**
     * Edge case: inserting {@code null} as a key should behave according to the
     * underlying CompactMap contract.  Most case‑insensitive maps reject null keys.
     * We verify that a NullPointerException is thrown.
     */
    @Test(expected = NullPointerException.class)
    public void testNullKeyRejected() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put(null, "nullValue");
    }

    /**
     * Verify that the configuration map reports the expected flags for a
     * case‑insensitive linked map.
     */
    @Test
    public void testConfigurationFlags() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        Map<String, Object> config = map.getConfig();

        // The map should advertise that it is case‑insensitive
        assertTrue((Boolean) config.get(CompactMap.CASE_SENSITIVE) == false);
        // It should also indicate that ordering is insertion based
        assertEquals(CompactMap.INSERTION, config.get(CompactMap.ORDERING));
    }

    /**
     * Verify that the map works correctly when constructed from another map.
     */
    @Test
    public void testConstructionFromOtherMap() {
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("One", 1);
        source.put("Two", 2);
        source.put("Three", 3);

        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>(source);

        // All entries must be present and case‑insensitive
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("TWO"));
        assertEquals(Integer.valueOf(3), map.get("three"));
        assertEquals(3, map.size());

        // Insertion order must follow the source map
        List<String> expectedOrder = Arrays.asList("One", "Two", "Three");
        assertThat(new ArrayList<>(map.keySet()), contains(expectedOrder.toArray()));
    }

    /**
     * Verify that {@code clear} empties the map and that subsequent operations behave as expected.
     */
    @Test
    public void testClear() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("A", "a");
        map.put("B", "b");
        map.clear();

        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertFalse(map.containsKey("a"));
        assertNull(map.get("A"));
    }

    /**
     * Verify that {@code equals} and {@code hashCode} are consistent with a regular map
     * that contains the same entries (case‑insensitive comparison).
     */
    @Test
    public void testEqualsAndHashCode() {
        CompactCILinkedMap<String, Integer> map1 = new CompactCILinkedMap<>();
        map1.put("Alpha", 1);
        map1.put("Beta", 2);

        CompactCILinkedMap<String, Integer> map2 = new CompactCILinkedMap<>();
        map2.put("ALPHA", 1);
        map2.put("beta", 2);

        assertEquals(map1, map2);
        assertEquals(map1.hashCode(), map2.hashCode());

        // A plain LinkedHashMap with the same entries (case‑sensitive) should NOT be equal
        Map<String, Integer> plain = new LinkedHashMap<>();
        plain.put("Alpha", 1);
        plain.put("Beta", 2);
        assertNotEquals(map1, plain);
    }
}
