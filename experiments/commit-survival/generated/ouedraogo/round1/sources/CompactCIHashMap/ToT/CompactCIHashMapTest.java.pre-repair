package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Comprehensive JUnit‑4 test suite for {@link CompactCIHashMap}.
 *
 * The tests cover:
 * <ul>
 *   <li>basic Map contract (size, isEmpty, clear, containsKey/Value, get, put, remove, putAll)</li>
 *   <li>case‑insensitive handling of {@code String} keys while preserving original case</li>
 *   <li>behaviour with non‑String keys (should be case‑sensitive as a normal map)</li>
 *   <li>derived operations {@code minus} and {@code plus}</li>
 *   <li>equality, hashCode and toString semantics</li>
 *   <li>edge cases such as {@code null} keys/values and large maps that force the internal
 *       delegate to switch from the compact representation to a regular {@link HashMap}</li>
 * </ul>
 *
 * No mocking frameworks are used; all objects are created via their public constructors.
 */
public class CompactCIHashMapTest {

    /** Helper to create a map populated with the given entries. */
    private CompactCIHashMap<String, Integer> createMap(Object... keyVals) {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        for (int i = 0; i < keyVals.length; i += 2) {
            map.put((String) keyVals[i], (Integer) keyVals[i + 1]);
        }
        return map;
    }

    @Test
    public void testPutAndGet_CaseInsensitiveStringKeys() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("Apple", 1);
        map.put("banana", 2);
        // Retrieval with different case must succeed
        assertEquals(Integer.valueOf(1), map.get("apple"));
        assertEquals(Integer.valueOf(2), map.get("BANANA"));
        // Original case is retained in keySet
        Set<String> keys = map.keySet();
        assertTrue(keys.contains("Apple"));
        assertTrue(keys.contains("banana"));
        assertFalse(keys.contains("apple")); // lower‑case version not stored
    }

    @Test
    public void testPutAndGet_NonStringKeys() {
        CompactCIHashMap<Object, String> map = new CompactCIHashMap<>();
        Integer intKey = 42;
        map.put(intKey, "answer");
        // Retrieval must be exact – case insensitivity does not apply to non‑String keys
        assertEquals("answer", map.get(42));
        assertNull(map.get(43));
    }

    @Test
    public void testContainsKeyAndContainsValue() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("KeyOne", "value1");
        map.put("KeyTwo", "value2");

        assertTrue(map.containsKey("keyone")); // case‑insensitive
        assertTrue(map.containsKey("KEYTWO"));
        assertFalse(map.containsKey("keythree"));

        assertTrue(map.containsValue("value1"));
        assertFalse(map.containsValue("VALUE1")); // values are not case‑insensitive
    }

    @Test
    public void testRemove() {
        CompactCIHashMap<String, Integer> map = createMap("One", 1, "Two", 2);
        assertEquals(Integer.valueOf(1), map.remove("ONE")); // case‑insensitive remove
        assertFalse(map.containsKey("one"));
        assertEquals(1, map.size());
    }

    @Test
    public void testPutAllAndClear() {
        Map<String, Integer> source = new HashMap<>();
        source.put("Alpha", 10);
        source.put("Beta", 20);
        source.put("GAMMA", 30);

        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.putAll(source);

        // All keys are present case‑insensitively
        assertEquals(Integer.valueOf(10), map.get("alpha"));
        assertEquals(Integer.valueOf(20), map.get("BETA"));
        assertEquals(Integer.valueOf(30), map.get("gamma"));

        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void testEqualsAndHashCode() {
        CompactCIHashMap<String, String> map1 = createMap("A", "x", "B", "y");
        CompactCIHashMap<String, String> map2 = createMap("a", "x", "b", "y"); // different case

        assertEquals(map1, map2);
        assertEquals(map1.hashCode(), map2.hashCode());

        map2.put("c", "z");
        assertNotEquals(map1, map2);
    }

    @Test
    public void testToStringContainsAllEntries() {
        CompactCIHashMap<String, Integer> map = createMap("One", 1, "Two", 2);
        String s = map.toString();
        // The default Map toString format is {key1=value1, key2=value2}
        assertThat(s, allOf(containsString("One=1"), containsString("Two=2")));
        assertTrue(s.startsWith("{") && s.endsWith("}"));
    }

    @Test
    public void testMinusAndPlus() {
        CompactCIHashMap<String, String> original = createMap("X", "x", "Y", "y", "Z", "z");

        // minus should return a new map without the specified key (case‑insensitive)
        Map<String, String> withoutY = original.minus("y");
        assertFalse(withoutY.containsKey("Y"));
        assertTrue(withoutY.containsKey("X"));
        assertTrue(withoutY.containsKey("Z"));
        assertEquals(2, withoutY.size());

        // plus should return a new map with the new entry added
        Map<String, String> plusA = original.plus(Collections.singletonMap("A", "a"));
        assertTrue(plusA.containsKey("A"));
        assertEquals("a", plusA.get("a"));
        assertEquals(4, plusA.size());

        // Ensure original map is unchanged
        assertTrue(original.containsKey("Y"));
        assertEquals(3, original.size());
    }

    @Test
    public void testEntrySetAndValuesCollections() {
        CompactCIHashMap<String, Integer> map = createMap("One", 1, "Two", 2);
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        assertEquals(2, entrySet.size());
        assertTrue(entrySet.stream().anyMatch(e -> e.getKey().equals("One") && e.getValue().equals(1)));
        assertTrue(entrySet.stream().anyMatch(e -> e.getKey().equals("Two") && e.getValue().equals(2)));

        // values collection reflects map contents
        assertThat(map.values(), containsInAnyOrder(1, 2));
    }

    @Test
    public void testNullKeyAndNullValue() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put(null, "nullKey");
        map.put("nullValue", null);

        assertEquals("nullKey", map.get(null));
        assertNull(map.get("nullvalue")); // case‑insensitive key lookup works with null value
        assertTrue(map.containsKey(null));
        assertTrue(map.containsKey("NULLVALUE"));
        assertTrue(map.containsValue(null));
    }

    @Test
    public void testLargeMapTriggersInternalHashMap() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        // Insert many entries to exceed the default compact size (the exact threshold is internal,
        // but inserting 200 entries is safe to force the switch to a regular HashMap).
        for (int i = 0; i < 200; i++) {
            map.put("Key" + i, i);
        }
        assertEquals(200, map.size());

        // Verify a few random lookups still respect case‑insensitivity
        assertEquals(Integer.valueOf(0), map.get("key0"));
        assertEquals(Integer.valueOf(199), map.get("KEY199"));
    }

    @Test
    public void testKeySetRetainsOriginalCaseAfterUpdates() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("First", "1");
        map.put("second", "2");
        map.put("THIRD", "3");

        // Update an existing entry using a different case
        map.put("first", "one");
        map.put("SECOND", "two");

        Set<String> keys = map.keySet();
        // The original case of the first insertion should stay unchanged
        assertTrue(keys.contains("First"));
        assertTrue(keys.contains("second"));
        assertTrue(keys.contains("THIRD"));
        // No duplicate keys with different case should appear
        assertEquals(3, keys.size());
    }
}
