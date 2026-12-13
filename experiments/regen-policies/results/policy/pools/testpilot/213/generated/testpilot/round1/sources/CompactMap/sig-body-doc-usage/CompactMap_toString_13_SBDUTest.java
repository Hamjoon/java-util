package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_toString_13_SBDUTest {

    @Test
    public void testToString() {
        // Empty map should produce "{}"
        CompactMap<String, Integer> empty = new CompactMap<>();
        assertEquals("Empty CompactMap toString()", "{}", empty.toString());

        // Populate map with a few entries
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("alpha", 10);
        map.put("beta", 20);
        map.put("gamma", null);   // include a null value to verify handling

        // Expected format: {alpha=10, beta=20, gamma=null}
        // CompactMap preserves insertion order, so we can build the expected string directly.
        String expected = "{alpha=10, beta=20, gamma=null}";
        assertEquals("CompactMap toString() with entries", expected, map.toString());

        // Verify that modifying the map changes the string representation accordingly
        map.remove("beta");
        String afterRemoval = "{alpha=10, gamma=null}";
        assertEquals("CompactMap toString() after removal", afterRemoval, map.toString());

        // Add a new entry and ensure order reflects insertion order (new entry appended)
        map.put("delta", 40);
        String afterAddition = "{alpha=10, gamma=null, delta=40}";
        assertEquals("CompactMap toString() after addition", afterAddition, map.toString());
    }
}
