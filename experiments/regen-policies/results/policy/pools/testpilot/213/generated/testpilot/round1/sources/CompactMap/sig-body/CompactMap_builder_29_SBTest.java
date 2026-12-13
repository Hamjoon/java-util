package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_builder_29_SBTest {

    @Test
    public void testBuilder() {
        // Obtain a builder for a CompactMap with String keys and Integer values
        CompactMap.Builder<String, Integer> builder = CompactMap.builder();

        // Populate the builder
        builder.put("first", 1);
        builder.put("second", 2);

        // Build the CompactMap
        CompactMap<String, Integer> map = builder.build();

        // Verify the map is correctly created
        assertNotNull("The built map should not be null", map);
        assertEquals("The map should contain exactly 2 entries", 2, map.size());
        assertEquals("Value for key 'first' should be 1", Integer.valueOf(1), map.get("first"));
        assertEquals("Value for key 'second' should be 2", Integer.valueOf(2), map.get("second"));
        assertTrue("The returned instance should be a CompactMap", map instanceof CompactMap);
    }
}
