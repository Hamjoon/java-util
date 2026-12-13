package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_isEmpty_2_SBTest {

    @Test
    public void testIsEmpty() {
        // Create a new CompactMap – it should be empty.
        CompactMap<String, Integer> map = new CompactMap<>();
        assertTrue("A newly created CompactMap must be empty", map.isEmpty());

        // Add an entry – now it must not be empty.
        map.put("key", 42);
        assertFalse("CompactMap with an entry must not be empty", map.isEmpty());

        // Remove all entries – it should be empty again.
        map.clear();
        assertTrue("CompactMap after clear() must be empty", map.isEmpty());
    }
}
