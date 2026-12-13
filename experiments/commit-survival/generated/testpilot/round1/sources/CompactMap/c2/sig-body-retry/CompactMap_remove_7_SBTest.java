package com.cedarsoftware.util;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link CompactMap#remove(Object)} covering the different internal
 * representations (empty, single entry, array of entries, and backing Map) and
 * the transitions between them.
 *
 * The test adapts to the actual {@code compactSize} used by the current
 * {@code CompactMap} implementation by reading the private {@code compactSize}
 * field via reflection. This makes the test robust against changes in the
 * default threshold.
 */
public class CompactMap_remove_7_SBTest {

    @Test
    public void testRemove() throws Exception {
        // --------------------------------------------------------------------
        // 1. Removing from an empty map returns null
        // --------------------------------------------------------------------
        CompactMap<String, Integer> map = new CompactMap<>();
        assertNull("Removing from empty map should return null", map.remove("any"));

        // --------------------------------------------------------------------
        // 2. Single entry removal
        // --------------------------------------------------------------------
        map.put("one", 1);
        assertEquals("Removing existing single key should return its value",
                Integer.valueOf(1), map.remove("one"));
        assertTrue("Map should be empty after removing its only entry", map.isEmpty());

        // --------------------------------------------------------------------
        // 3. Two‑entry (array) removal – should shrink to a single entry
        // --------------------------------------------------------------------
        map.put("a", 10);
        map.put("b", 20);
        assertEquals("Removing first key of a two‑entry map", Integer.valueOf(10), map.remove("a"));
        assertEquals("Map size should be 1 after removal", 1, map.size());
        assertEquals("Remaining entry should be untouched", Integer.valueOf(20), map.get("b"));

        // --------------------------------------------------------------------
        // 4. Three‑entry (array) removal – stays as array
        // --------------------------------------------------------------------
        map.clear();
        map.put("x", 1);
        map.put("y", 2);
        map.put("z", 3);
        assertEquals("Removing middle key of a three‑entry map", Integer.valueOf(2), map.remove("y"));
        assertEquals("Map size should be 2 after removal", 2, map.size());
        assertNull("Removed key should no longer be present", map.get("y"));
        assertEquals(Integer.valueOf(1), map.get("x"));
        assertEquals(Integer.valueOf(3), map.get("z"));

        // --------------------------------------------------------------------
        // 5. Transition from array to backing Map and back again
        // --------------------------------------------------------------------
        // Determine the compact size used by the current implementation
        Field compactSizeField = CompactMap.class.getDeclaredField("compactSize");
        compactSizeField.setAccessible(true);
        int compactSize = (int) compactSizeField.get(map);

        // Insert enough entries to exceed the compact size
        int many = compactSize + 1; // one more than the threshold
        map.clear();
        for (int i = 0; i < many; i++) {
            map.put("k" + i, i);
        }
        assertEquals("Map should contain all inserted entries", many, map.size());

        // Inspect the private 'val' field to verify the internal representation
        Field valField = CompactMap.class.getDeclaredField("val");
        valField.setAccessible(true);
        Object internal = valField.get(map);
        assertTrue("When size > compactSize the internal representation must be a Map",
                internal instanceof Map);

        // Remove one entry to bring size down to exactly compactSize
        map.remove("k0");
        internal = valField.get(map);
        assertTrue("When size == compactSize the internal representation should switch back to Object[]",
                internal instanceof Object[]);

        // --------------------------------------------------------------------
        // 6. Removing a non‑existent key returns null and does not affect the map
        // --------------------------------------------------------------------
        int sizeBefore = map.size();
        assertNull("Removing a key that is not present should return null",
                map.remove("nonexistent"));
        assertEquals("Map size must stay unchanged after attempting to remove a missing key",
                sizeBefore, map.size());
    }
}
