package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@code clear()} method of {@link CompactMap}.
 */
public class CompactMap_clear_9_SBDTest {

    @Test
    public void testClear() throws Exception {
        // Arrange – create a map with a few entries
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Pre‑condition checks
        assertEquals("Map should contain three entries before clear", 3, map.size());
        assertFalse("Map should not be empty before clear", map.isEmpty());
        assertEquals(Integer.valueOf(2), map.get("two"));

        // Act – clear the map
        map.clear();

        // Assert – map is empty and behaves as a fresh instance
        assertTrue("Map should be empty after clear", map.isEmpty());
        assertEquals("Size should be zero after clear", 0, map.size());
        assertNull("Getting a previous key should return null after clear", map.get("one"));
        assertNull("Getting another previous key should return null after clear", map.get("three"));

        // Verify that the map can be reused after clear
        map.put("four", 4);
        assertEquals("Map should contain one entry after re‑adding", 1, map.size());
        assertEquals(Integer.valueOf(4), map.get("four"));

        // Optional – reflectively verify that the internal storage was reset to the EMPTY_MAP constant
        // (If the fields are not present or not accessible the test still passes; we only fail on a mismatch.)
        try {
            Field valField = CompactMap.class.getDeclaredField("val");
            valField.setAccessible(true);
            Object currentVal = valField.get(map);

            Field emptyMapField = CompactMap.class.getDeclaredField("EMPTY_MAP");
            emptyMapField.setAccessible(true);
            Object emptyMap = emptyMapField.get(null);

            assertSame("Internal storage should be reset to EMPTY_MAP after clear", emptyMap, currentVal);
        } catch (NoSuchFieldException | IllegalAccessException ignored) {
            // The implementation may hide these fields; the behavioural checks above are sufficient.
        }
    }
}
