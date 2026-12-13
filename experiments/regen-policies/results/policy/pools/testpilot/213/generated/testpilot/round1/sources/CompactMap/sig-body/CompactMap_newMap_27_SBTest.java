package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class CompactMap_newMap_27_SBTest {

    @Test
    @SuppressWarnings("unchecked")
    public void testNewMap() {
        // Prepare a source map that will be copied into the CompactMap instance
        Map<String, String> source = new HashMap<>();
        source.put("alpha", "1");
        source.put("beta",  "2");

        // Options map required by CompactMap.newMap(...)
        Map<String, Object> options = new HashMap<>();
        options.put(CompactMap.SOURCE_MAP, source);   // copy source into the new map

        // Create the CompactMap using the static factory method
        CompactMap<String, String> compactMap = CompactMap.newMap(options);

        // Verify that the returned object is a CompactMap and contains the expected entries
        assertNotNull("CompactMap instance should not be null", compactMap);
        assertTrue("Returned instance should be a CompactMap", compactMap instanceof CompactMap);
        assertEquals("CompactMap should contain the same number of entries as the source map",
                     source.size(), compactMap.size());
        assertEquals("Value for key 'alpha' should be copied correctly", "1", compactMap.get("alpha"));
        assertEquals("Value for key 'beta' should be copied correctly",  "2", compactMap.get("beta"));

        // Verify that the map is mutable (i.e., we can add a new entry)
        compactMap.put("gamma", "3");
        assertEquals("After adding a new entry, size should increase", 3, compactMap.size());
        assertEquals("Newly added entry should be retrievable", "3", compactMap.get("gamma"));
    }
}
