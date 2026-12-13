package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_builder_26_SBDTest {

    @Test
    public void testBuilder() {
        // Build a map using a type witness – this exercises the generic static method.
        CompactMap<String, Integer> map1 = CompactMap.<String, Integer>builder().build();
        assertNotNull("Builder should produce a non‑null map", map1);
        assertTrue("A newly built map must be empty", map1.isEmpty());

        // Verify that the map behaves like a normal Map.
        map1.put("one", 1);
        assertEquals("Map size should be 1 after a single put", 1, map1.size());
        assertEquals("Value associated with key \"one\" should be 1", Integer.valueOf(1), map1.get("one"));

        // Build a second map without a type witness – using the raw builder reference.
        CompactMap.Builder<String, Integer> builder = CompactMap.builder();
        CompactMap<String, Integer> map2 = builder.build();
        assertNotNull("Second builder call should also produce a non‑null map", map2);
        assertTrue("Second map must start empty", map2.isEmpty());

        // Ensure the two maps are distinct instances.
        assertNotSame("Each builder invocation must create a new CompactMap instance", map1, map2);
    }
}
