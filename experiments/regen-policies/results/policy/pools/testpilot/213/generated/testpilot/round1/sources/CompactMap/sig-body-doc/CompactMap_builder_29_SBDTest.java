package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;

public class CompactMap_builder_29_SBDTest {

    @Test
    public void testBuilder() {
        // Obtain a builder without any configuration and build a map
        CompactMap.Builder<String, Integer> plainBuilder = CompactMap.builder();
        assertNotNull("Builder should not be null", plainBuilder);

        CompactMap<String, Integer> plainMap = plainBuilder.build();
        assertNotNull("Map built from plain builder should not be null", plainMap);
        assertTrue("Map should be empty initially", plainMap.isEmpty());

        // Use the builder with a configuration (sorted order) and verify ordering
        CompactMap<String, Integer> sortedMap = CompactMap.<String, Integer>builder()
                .sortedOrder()
                .build();

        assertNotNull("Sorted map should not be null", sortedMap);
        // Insert entries in reverse alphabetical order
        sortedMap.put("b", 2);
        sortedMap.put("a", 1);
        sortedMap.put("c", 3);

        // Verify that iteration follows the natural (sorted) order of keys
        Iterator<String> keyIter = sortedMap.keySet().iterator();
        assertEquals("First key should be 'a' in sorted order", "a", keyIter.next());
        assertEquals("Second key should be 'b' in sorted order", "b", keyIter.next());
        assertEquals("Third key should be 'c' in sorted order", "c", keyIter.next());
        assertFalse("No more keys should remain", keyIter.hasNext());
    }
}
