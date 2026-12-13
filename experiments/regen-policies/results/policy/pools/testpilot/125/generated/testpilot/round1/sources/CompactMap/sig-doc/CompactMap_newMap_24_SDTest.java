package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class CompactMap_newMap_24_SDTest {

    @Test
    public void testNewMap() {
        // Prepare a source map with a couple of entries
        Map<String, Object> source = new HashMap<>();
        source.put("alpha", 42);
        source.put("beta", "value");

        // Build the options map expected by CompactMap.newMap(...)
        Map<String, Object> options = new HashMap<>();
        // The option key is defined as a constant in CompactMap
        options.put(CompactMap.SOURCE_MAP, source);

        // Create the CompactMap using the options
        CompactMap<String, Object> compact = CompactMap.newMap(options);

        // Basic sanity checks
        assertNotNull("CompactMap instance should not be null", compact);
        assertTrue("Returned object should be a CompactMap", compact instanceof CompactMap);
        assertEquals("CompactMap should contain the same number of entries as the source map",
                source.size(), compact.size());

        // Verify that all entries from the source map are present
        assertEquals("Entry 'alpha' should be copied correctly", 42, compact.get("alpha"));
        assertEquals("Entry 'beta' should be copied correctly", "value", compact.get("beta"));

        // Ensure that the CompactMap is a copy, not a view of the source map
        source.put("gamma", true);
        assertFalse("CompactMap should not reflect changes made to the original source map after creation",
                compact.containsKey("gamma"));
    }
}
