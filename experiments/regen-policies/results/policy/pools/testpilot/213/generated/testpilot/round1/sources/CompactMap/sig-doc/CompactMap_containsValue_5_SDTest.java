package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_containsValue_5_SDTest {

    @Test
    public void testContainsValue() {
        // Create an empty CompactMap and verify that any value is reported as absent.
        CompactMap<String, Integer> map = new CompactMap<>();
        assertFalse("Empty map should not contain any value", map.containsValue(1));

        // Populate the map with a few entries, including a null value.
        map.put("one", 1);
        map.put("two", 2);
        map.put("nullValue", null);

        // Verify that values that were added are reported as present.
        assertTrue("Map should contain value 1", map.containsValue(1));
        assertTrue("Map should contain value 2", map.containsValue(2));

        // Verify that a value not present in the map is reported as absent.
        assertFalse("Map should not contain value 3", map.containsValue(3));

        // Verify that a null value is correctly detected.
        assertTrue("Map should contain a null value", map.containsValue(null));

        // Remove the entry with the null value and verify that null is no longer reported.
        map.remove("nullValue");
        assertFalse("Map should no longer contain a null value after removal", map.containsValue(null));
    }
}
