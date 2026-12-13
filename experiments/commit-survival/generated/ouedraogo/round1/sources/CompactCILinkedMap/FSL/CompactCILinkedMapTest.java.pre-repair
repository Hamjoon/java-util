package com.cedarsoftware.util;

import org.junit.Test;

import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CompactCILinkedMapTest {

    /**
     * Verify that a newly created map is empty.
     */
    @Test
    public void testEmptyMap() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertTrue(map.keySet().isEmpty());
        assertTrue(map.values().isEmpty());
    }

    /**
     * Verify that string keys are treated case‑insensitively for lookup,
     * but the original case of the key is retained when iterating over the map.
     */
    @Test
    public void testCaseInsensitiveStringKeys() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();

        map.put("Foo", 1);
        map.put("bAr", 2);
        map.put("BAZ", 3);

        // lookup with different cases
        assertEquals(Integer.valueOf(1), map.get("foo"));
        assertEquals(Integer.valueOf(2), map.get("BAR"));
        assertEquals(Integer.valueOf(3), map.get("baz"));

        // containsKey with different cases
        assertTrue(map.containsKey("FOO"));
        assertTrue(map.containsKey("Bar"));
        assertTrue(map.containsKey("baz"));

        // original case is retained in the keySet (insertion order)
        List<String> expectedOrder = Arrays.asList("Foo", "bAr", "BAZ");
        assertThat(new ArrayList<>(map.keySet()), contains(expectedOrder.toArray()));
    }

    /**
     * Verify that removal works case‑insensitively and that the map
     * correctly reports the new size.
     */
    @Test
    public void testRemoveCaseInsensitive() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("Alpha", "A");
        map.put("Beta", "B");
        map.put("Gamma", "G");

        // remove using a different case
        String removed = map.remove("beta");
        assertEquals("B", removed);
        assertFalse(map.containsKey("Beta"));
        assertEquals(2, map.size());

        // removing a non‑existent key returns null
        assertNull(map.remove("delta"));
    }

    /**
     * Verify that non‑String keys are handled normally (case‑sensitivity does not apply).
     */
    @Test
    public void testNonStringKeys() {
        CompactCILinkedMap<Integer, String> map = new CompactCILinkedMap<>();
        map.put(1, "one");
        map.put(2, "two");

        assertEquals("one", map.get(1));
        assertEquals("two", map.get(2));

        // different integer objects with same value should match (normal Map behavior)
        Integer key = new Integer(1);
        assertEquals("one", map.get(key));

        // containsKey works as usual
        assertTrue(map.containsKey(2));
        assertFalse(map.containsKey(3));
    }

    /**
     * Verify that the map preserves insertion order once the internal delegate
     * switches to a LinkedHashMap. We trigger the switch by inserting more
     * entries than the default compact size (the exact size is protected, so we
     * obtain it via reflection).
     */
    @Test
    public void testInsertionOrderAfterSwitch() throws Exception {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();

        // Determine the compact size via reflection
        Method compactSizeMethod = CompactMap.class.getDeclaredMethod("compactSize");
        compactSizeMethod.setAccessible(true);
        int compactSize = (int) compactSizeMethod.invoke(map);

        // Insert compactSize + 2 entries to guarantee a switch to LinkedHashMap
        for (int i = 0; i < compactSize + 2; i++) {
            map.put("key" + i, "value" + i);
        }

        // Verify that iteration order matches insertion order
        List<String> expectedKeys = new ArrayList<>();
        for (int i = 0; i < compactSize + 2; i++) {
            expectedKeys.add("key" + i);
        }
        assertThat(new ArrayList<>(map.keySet()), contains(expectedKeys.toArray()));
    }

    /**
     * Verify that the map reports being case‑insensitive via the protected
     * {@code isCaseInsensitive()} method (accessed via reflection).
     */
    @Test
    public void testIsCaseInsensitiveFlag() throws Exception {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        Method isCaseInsensitive = CompactCILinkedMap.class.getDeclaredMethod("isCaseInsensitive");
        isCaseInsensitive.setAccessible(true);
        boolean result = (boolean) isCaseInsensitive.invoke(map);
        assertTrue("CompactCILinkedMap should be case‑insensitive", result);
    }

    /**
     * Verify that {@code equals} and {@code hashCode} behave consistently
     * with a regular {@link LinkedHashMap} that contains the same entries,
     * respecting case‑insensitivity.
     */
    @Test
    public void testEqualsAndHashCode() {
        CompactCILinkedMap<String, String> map1 = new CompactCILinkedMap<>();
        map1.put("One", "1");
        map1.put("Two", "2");

        // A normal map with the same keys (same case) should be equal
        Map<String, String> map2 = new LinkedHashMap<>();
        map2.put("One", "1");
        map2.put("Two", "2");
        assertEquals(map1, map2);
        assertEquals(map2, map1);
        assertEquals(map1.hashCode(), map2.hashCode());

        // A map with different key case should also be equal because of case‑insensitivity
        Map<String, String> map3 = new LinkedHashMap<>();
        map3.put("one", "1");
        map3.put("TWO", "2");
        assertEquals(map1, map3);
        assertEquals(map1.hashCode(), map3.hashCode());
    }

    /**
     * Verify that {@code toString()} contains all entries in a readable format.
     */
    @Test
    public void testToStringContainsEntries() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        map.put("A", 10);
        map.put("b", 20);
        String s = map.toString();

        // The string should contain both key/value pairs
        assertThat(s, allOf(containsString("A=10"), containsString("b=20")));

        // The representation should be enclosed in braces (standard Map toString format)
        assertTrue(s.startsWith("{"));
        assertTrue(s.endsWith("}"));
    }
}
