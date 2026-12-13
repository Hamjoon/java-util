package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.*;

public class CompactCILinkedMapTest {

    /** Helper to obtain the protected compactSize() value via reflection. */
    private int getCompactSize(CompactCILinkedMap<?, ?> map) throws Exception {
        Method m = CompactMap.class.getDeclaredMethod("compactSize");
        m.setAccessible(true);
        return (int) m.invoke(map);
    }

    @Test
    public void testCaseInsensitivePutGetRemove() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();

        // put with mixed case
        map.put("KeyOne", 1);
        map.put("keyTwo", 2);
        map.put("KEYTHREE", 3);

        // get using different cases
        assertEquals(Integer.valueOf(1), map.get("keyone"));
        assertEquals(Integer.valueOf(2), map.get("KEYTWO"));
        assertEquals(Integer.valueOf(3), map.get("keythree"));

        // containsKey should be case‑insensitive
        assertTrue(map.containsKey("KEYONE"));
        assertTrue(map.containsKey("keYtWo"));
        assertTrue(map.containsKey("KeyThree"));

        // remove using a different case
        assertEquals(Integer.valueOf(2), map.remove("KeYtWo"));
        assertFalse(map.containsKey("keytwo"));
        assertEquals(2, map.size());

        // remaining values still work
        assertEquals(Integer.valueOf(1), map.get("KEYONE"));
        assertEquals(Integer.valueOf(3), map.get("keythree"));
    }

    @Test
    public void testKeyCaseRetentionAndOrder() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();

        map.put("First", "1");
        map.put("second", "2");
        map.put("THIRD", "3");

        // The keySet should retain the original case and insertion order
        List<String> expected = Arrays.asList("First", "second", "THIRD");
        List<String> actual = new ArrayList<>(map.keySet());

        assertEquals(expected, actual);
    }

    @Test
    public void testNonStringKeyIsCaseSensitive() {
        CompactCILinkedMap<Object, String> map = new CompactCILinkedMap<>();

        Integer intKey = 42;
        map.put(intKey, "answer");
        map.put("42", "string version");

        // Integer key works only with the exact object
        assertEquals("answer", map.get(42));
        assertNull(map.get("42")); // string key is different

        // String key works case‑insensitively
        assertEquals("string version", map.get("42"));
        assertEquals("string version", map.get("42".toUpperCase()));
    }

    @Test
    public void testTransitionToLinkedHashMapKeepsInsertionOrder() throws Exception {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        int compactSize = getCompactSize(map);

        // Insert compactSize + 2 entries to force transition to the linked delegate
        for (int i = 0; i < compactSize + 2; i++) {
            map.put("k" + i, i);
        }

        assertEquals(compactSize + 2, map.size());

        // Verify iteration order is exactly the insertion order
        List<String> iterationOrder = new ArrayList<>();
        for (String key : map.keySet()) {
            iterationOrder.add(key);
        }

        List<String> expectedOrder = new ArrayList<>();
        for (int i = 0; i < compactSize + 2; i++) {
            expectedOrder.add("k" + i);
        }

        assertEquals(expectedOrder, iterationOrder);
    }

    @Test
    public void testMinusAndPlusCreateNewMaps() {
        CompactCILinkedMap<String, String> original = new CompactCILinkedMap<>();
        original.put("A", "Alpha");
        original.put("B", "Bravo");
        original.put("C", "Charlie");

        // minus should produce a new map without the specified key (case‑insensitive)
        Map<String, String> withoutB = original.minus("b");
        assertFalse(withoutB.containsKey("B"));
        assertTrue(withoutB.containsKey("A"));
        assertTrue(withoutB.containsKey("C"));
        assertEquals(2, withoutB.size());

        // plus should produce a new map with the additional entry
        Map<String, String> plusD = original.plus("d");
        // The 'plus' contract in CompactMap adds a single entry with key and null value.
        // Verify the new key exists with a null value.
        assertTrue(plusD.containsKey("d"));
        assertNull(plusD.get("d"));
        assertEquals(4, plusD.size());

        // Ensure original map is unchanged
        assertEquals(3, original.size());
        assertTrue(original.containsKey("B"));
    }

    @Test
    public void testEqualsAndHashCodeWithDifferentKeyCases() {
        CompactCILinkedMap<String, Integer> map1 = new CompactCILinkedMap<>();
        CompactCILinkedMap<String, Integer> map2 = new CompactCILinkedMap<>();

        map1.put("One", 1);
        map1.put("Two", 2);
        map2.put("one", 1); // different case
        map2.put("TWO", 2); // different case

        assertEquals(map1, map2);
        assertEquals(map1.hashCode(), map2.hashCode());

        // Changing a value makes them unequal
        map2.put("One", 99);
        assertNotEquals(map1, map2);
    }

    @Test
    public void testPutAllClearAndValuesCollection() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        Map<String, String> source = new HashMap<>();
        source.put("X", "ex");
        source.put("Y", "why");
        source.put("Z", "zee");

        map.putAll(source);
        assertEquals(3, map.size());
        assertTrue(map.containsKey("x"));
        assertTrue(map.containsKey("Y"));
        assertTrue(map.containsKey("z"));

        // Values collection should contain all values
        Collection<String> values = map.values();
        assertThat(values, containsInAnyOrder("ex", "why", "zee"));

        // Clear map
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void testToStringContainsEntries() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        map.put("Alpha", 10);
        map.put("Beta", 20);

        String s = map.toString();
        // The exact format is not specified, but it should contain both key/value pairs
        assertTrue(s.contains("Alpha"));
        assertTrue(s.contains("10"));
        assertTrue(s.contains("Beta"));
        assertTrue(s.contains("20"));
    }

    @Test
    public void testEntrySetIterationAndRemoval() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("Key1", "V1");
        map.put("Key2", "V2");
        map.put("Key3", "V3");

        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        Set<String> removedKeys = new HashSet<>();
        while (it.hasNext()) {
            Map.Entry<String, String> e = it.next();
            if (e.getKey().equalsIgnoreCase("key2")) {
                it.remove();
                removedKeys.add(e.getKey());
            }
        }

        assertTrue(removedKeys.contains("Key2"));
        assertFalse(map.containsKey("key2"));
        assertEquals(2, map.size());
    }

    @Test
    public void testContainsValue() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("First", "A");
        map.put("Second", "B");

        assertTrue(map.containsValue("A"));
        assertTrue(map.containsValue("B"));
        assertFalse(map.containsValue("C"));
    }
}
