package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link CompactMap#newMap(java.util.Map)}.
 */
public class CompactMap_newMap_24_SBTest {

    /**
     * Verifies that {@code CompactMap.newMap(Map)} creates a {@link CompactMap},
     * copies the source map entries (if supplied) and returns a correctly‑typed map.
     */
    @Test
    public void testNewMap() {
        // ----- arrange -------------------------------------------------------
        // source map that we expect to be copied into the new CompactMap
        Map<String, Integer> source = new HashMap<>();
        source.put("one", 1);
        source.put("two", 2);

        // options map – the only option we need is the source map itself
        Map<String, Object> options = new HashMap<>();
        options.put(CompactMap.SOURCE_MAP, source);

        // ----- act ---------------------------------------------------------
        CompactMap<String, Integer> result = CompactMap.newMap(options);

        // ----- assert ------------------------------------------------------
        // The returned map must be a CompactMap (or subclass thereof)
        assertTrue("Result should be an instance of CompactMap", result instanceof CompactMap);

        // It must contain all entries from the source map
        assertEquals("Result map size should match source map size", source.size(), result.size());
        assertEquals("Result map should contain the same entries as source", source, result);
    }
}
