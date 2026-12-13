package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class CompactMap_builder_26_STest {

    @Test
    public void testBuilder() {
        // Obtain a builder for a CompactMap<String,Integer>
        CompactMap.Builder<String, Integer> builder = CompactMap.builder();

        // Populate the builder using putAll (the Builder does not expose a direct put method)
        Map<String, Integer> entries = new HashMap<>();
        entries.put("one", 1);
        entries.put("two", 2);
        builder.putAll(entries);

        // Build the map
        CompactMap<String, Integer> map = builder.build();

        // Basic sanity checks
        assertNotNull("Map should not be null", map);
        assertTrue("Map should be an instance of CompactMap", map instanceof CompactMap);
        assertEquals("Map should contain exactly 2 entries", 2, map.size());

        // Verify that the entries are present and correct
        assertEquals("Value for key 'one' should be 1", Integer.valueOf(1), map.get("one"));
        assertEquals("Value for key 'two' should be 2", Integer.valueOf(2), map.get("two"));

        // Verify immutability – CompactMap is expected to be unmodifiable
        try {
            map.put("three", 3);
            fail("Expected UnsupportedOperationException when modifying a CompactMap built via builder");
        } catch (UnsupportedOperationException expected) {
            // Expected path – the map is immutable
        }
    }
}
