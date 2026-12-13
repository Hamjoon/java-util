package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.Map;

/**
 * Tests for {@link CompactMap#builder()}.
 */
public class CompactMap_builder_26_SDTest {

    @Test
    public void testBuilder() {
        // Obtain a builder instance
        CompactMap.Builder<String, Integer> builder = CompactMap.builder();

        // Configure the builder – request a sorted order map
        builder.sortedOrder();

        // Populate the map via the builder using putAll (the Builder does not expose a direct put method)
        builder.putAll(Map.of(
                "b", Integer.valueOf(2),
                "a", Integer.valueOf(1),
                "c", Integer.valueOf(3)
        ));

        // Build the CompactMap
        CompactMap<String, Integer> map = builder.build();

        // Basic sanity checks
        assertNotNull("The map built by the builder must not be null", map);
        assertEquals("Map should contain three entries", 3, map.size());
        assertEquals("Value for key \"a\" must be 1", Integer.valueOf(1), map.get("a"));
        assertEquals("Value for key \"b\" must be 2", Integer.valueOf(2), map.get("b"));
        assertEquals("Value for key \"c\" must be 3", Integer.valueOf(3), map.get("c"));

        // Verify that the map respects the sorted order requested
        Iterator<String> keyIter = map.keySet().iterator();
        assertEquals("First key should be the smallest (\"a\")", "a", keyIter.next());
        assertEquals("Second key should be the next in order (\"b\")", "b", keyIter.next());
        assertEquals("Third key should be the next in order (\"c\")", "c", keyIter.next());
        assertFalse("No more keys should remain", keyIter.hasNext());
    }
}
