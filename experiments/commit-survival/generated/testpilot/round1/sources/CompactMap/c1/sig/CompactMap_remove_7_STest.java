package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CompactMap_remove_7_STest {

    @Test
    public void testRemove() {
        // Create a CompactMap and verify its initial state
        CompactMap<String, Integer> map = new CompactMap<>();
        assertTrue("Map should start empty", map.isEmpty());

        // Populate the map with three entries
        map.put("one",   1);
        map.put("two",   2);
        map.put("three", 3);
        assertEquals("Map should contain three entries", 3, map.size());

        // Remove an existing key and verify the returned value and map state
        Integer removed = map.remove("two");
        assertEquals("Removed value should be the previous mapping for 'two'", Integer.valueOf(2), removed);
        assertEquals("Map size should decrease after removal", 2, map.size());
        assertFalse("Key 'two' should no longer be present", map.containsKey("two"));
        assertThat("Remaining keys should be 'one' and 'three'",
                map.keySet(),
                Matchers.containsInAnyOrder("one", "three"));

        // Attempt to remove a non‑existent key and verify that null is returned and size is unchanged
        Integer notPresent = map.remove("four");
        assertNull("Removing a missing key should return null", notPresent);
        assertEquals("Map size should remain unchanged after removing a missing key", 2, map.size());

        // Remove the remaining entries and confirm the map becomes empty
        assertEquals(Integer.valueOf(1), map.remove("one"));
        assertEquals(Integer.valueOf(3), map.remove("three"));
        assertTrue("Map should be empty after removing all entries", map.isEmpty());
    }
}
