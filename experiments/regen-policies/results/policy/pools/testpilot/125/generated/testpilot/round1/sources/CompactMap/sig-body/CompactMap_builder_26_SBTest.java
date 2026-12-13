package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_builder_26_SBTest {

    @Test
    public void testBuilder() {
        // Obtain a fresh builder instance
        CompactMap.Builder<String, Integer> builder = CompactMap.builder();
        assertNotNull("Builder should not be null", builder);

        // Populate the builder with a few entries (fluent API)
        builder.put("one", 1)
               .put("two", 2)
               .put("three", 3);

        // Build the immutable CompactMap
        CompactMap<String, Integer> map = builder.build();
        assertNotNull("Resulting map should not be null", map);

        // Verify map contents
        assertEquals("Map should contain three entries", 3, map.size());
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(Integer.valueOf(3), map.get("three"));

        // Verify immutability – any mutating operation should throw
        try {
            map.put("four", 4);
            fail("Expected UnsupportedOperationException when modifying an immutable CompactMap");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
