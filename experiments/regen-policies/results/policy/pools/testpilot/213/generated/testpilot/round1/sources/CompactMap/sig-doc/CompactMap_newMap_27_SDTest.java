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
public class CompactMap_newMap_27_SDTest {

    @Test
    public void testNewMap() {
        // Prepare a source map with a couple of entries
        Map<String, Object> source = new HashMap<>();
        source.put("alpha", 42);
        source.put("beta", "value");

        // Build the options map – we only need to supply the SOURCE_MAP option
        // and optionally tweak the compact size to force internal behaviour.
        Map<String, Object> options = new HashMap<>();
        options.put(CompactMap.SOURCE_MAP, source);
        options.put(CompactMap.COMPACT_SIZE, 2); // small size to exercise the switch‑over logic

        // Create the CompactMap using the static factory method
        CompactMap<String, Object> map = CompactMap.newMap(options);

        // Basic sanity checks
        assertNotNull("The returned map should not be null", map);
        assertEquals("Map should contain the same number of entries as the source", source.size(), map.size());

        // Verify that all source entries are present
        assertThat(map, Matchers.hasEntry("alpha", 42));
        assertThat(map, Matchers.hasEntry("beta", "value"));

        // Verify normal map behaviour (add, retrieve, size update)
        map.put("gamma", 3.14);
        assertEquals("Size should increase after adding a new entry", 3, map.size());
        assertEquals("The newly added entry should be retrievable", 3.14, map.get("gamma"));
    }
}
