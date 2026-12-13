package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link CompactMap#newMap(java.util.Map)}.
 */
public class CompactMap_newMap_27_SBDTest {

    @Test
    public void testNewMap() {
        // Prepare a source map with a couple of entries
        Map<String, Object> source = new HashMap<>();
        source.put("alpha", "A");
        source.put("beta", 42);

        // Build the options map required by CompactMap.newMap(...)
        Map<String, Object> options = new HashMap<>();
        options.put(CompactMap.SOURCE_MAP, source);

        // Create the CompactMap instance
        CompactMap<String, Object> map = CompactMap.newMap(options);

        // Basic sanity checks
        assertNotNull("newMap should not return null", map);
        assertThat("Returned instance should be a CompactMap", map, Matchers.instanceOf(CompactMap.class));

        // Verify that the map contains the entries from the source map
        assertEquals("Map size should match source size", source.size(), map.size());
        assertEquals("Value for key 'alpha' should be copied", "A", map.get("alpha"));
        assertEquals("Value for key 'beta' should be copied", 42, map.get("beta"));

        // Ensure the CompactMap is a copy, not a live view of the source map
        source.put("gamma", "G");
        assertNull("Map should not reflect later changes to the source map", map.get("gamma"));
        assertEquals("Map size should remain unchanged after source modification", 2, map.size());
    }
}
