package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class CompactMap_newMap_24_SBDTest {

    @Test
    public void testNewMap() {
        // --------------------------------------------------------------------
        // 1) Verify that a CompactMap created with a SOURCE_MAP option contains
        //    all entries from the source and is a distinct instance.
        // --------------------------------------------------------------------
        Map<String, Integer> source = new HashMap<>();
        source.put("one", 1);
        source.put("two", 2);

        Map<String, Object> optionsWithSource = new HashMap<>();
        optionsWithSource.put(CompactMap.SOURCE_MAP, source);

        CompactMap<String, Integer> mapFromSource = CompactMap.newMap(optionsWithSource);

        assertNotNull("CompactMap instance should not be null", mapFromSource);
        assertTrue("Returned object should be a CompactMap", mapFromSource instanceof CompactMap);
        assertEquals("Map should contain the same number of entries as the source", source.size(), mapFromSource.size());
        assertEquals("Value for key 'one' should be copied", Integer.valueOf(1), mapFromSource.get("one"));
        assertEquals("Value for key 'two' should be copied", Integer.valueOf(2), mapFromSource.get("two"));
        assertNotSame("Returned map must be a new instance, not the source map itself", source, mapFromSource);

        // Mutate the new map and ensure the source map stays unchanged
        mapFromSource.put("three", 3);
        assertEquals("New entry should be present in the CompactMap", Integer.valueOf(3), mapFromSource.get("three"));
        assertFalse("Source map must not be affected by mutations on the CompactMap", source.containsKey("three"));
        assertEquals("Source map size must remain unchanged", 2, source.size());

        // --------------------------------------------------------------------
        // 2) Verify that calling newMap with an empty options map yields an
        //    empty CompactMap (no SOURCE_MAP supplied).
        // --------------------------------------------------------------------
        Map<String, Object> emptyOptions = new HashMap<>();
        CompactMap<String, String> emptyMap = CompactMap.newMap(emptyOptions);

        assertNotNull("CompactMap instance should not be null when options are empty", emptyMap);
        assertTrue("Returned object should still be a CompactMap", emptyMap instanceof CompactMap);
        assertTrue("Map should be empty when no SOURCE_MAP is provided", emptyMap.isEmpty());
    }
}
