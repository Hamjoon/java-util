package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link CompactMap#clear()}.
 */
public class CompactMap_clear_9_SDTest {

    @Test
    public void testClear() {
        // Arrange: create a map with several entries
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Pre‑condition checks
        assertEquals("Map should contain 3 entries before clear", 3, map.size());
        assertFalse("Map should not be empty before clear", map.isEmpty());
        assertThat(map.keySet(), Matchers.containsInAnyOrder("one", "two", "three"));
        assertThat(map.values(), Matchers.containsInAnyOrder(1, 2, 3));

        // Act: clear the map
        map.clear();

        // Assert: map is empty and internal state is reset
        assertEquals("Map size must be 0 after clear", 0, map.size());
        assertTrue("Map should be empty after clear", map.isEmpty());
        assertNull("Getting any key after clear must return null", map.get("one"));
        assertNull("Getting any key after clear must return null", map.get("two"));
        assertNull("Getting any key after clear must return null", map.get("three"));
        assertTrue("keySet should be empty after clear", map.keySet().isEmpty());
        assertTrue("values collection should be empty after clear", map.values().isEmpty());

        // Act again: reuse the map after clear
        map.put("four", 4);
        map.put("five", 5);

        // Assert: map works normally after being cleared
        assertEquals("Map should contain 2 entries after re‑use", 2, map.size());
        assertFalse("Map should not be empty after adding new entries", map.isEmpty());
        assertEquals(Integer.valueOf(4), map.get("four"));
        assertEquals(Integer.valueOf(5), map.get("five"));
        assertThat(map.keySet(), Matchers.containsInAnyOrder("four", "five"));
    }
}
