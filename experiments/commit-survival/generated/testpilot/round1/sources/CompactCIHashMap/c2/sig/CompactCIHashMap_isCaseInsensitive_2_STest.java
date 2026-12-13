package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactCIHashMap_isCaseInsensitive_2_STest {

    @Test
    public void testIsCaseInsensitive() {
        // Create a CompactCIHashMap using the default constructor.
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();

        // The map should report that it is case‑insensitive.
        assertTrue("CompactCIHashMap should be case‑insensitive", map.isCaseInsensitive());

        // Verify the case‑insensitive behavior directly.
        map.put("Key", 42);
        // Different capitalisations of the same logical key must resolve to the same entry.
        assertEquals("Value should be retrievable with lower‑case key", Integer.valueOf(42), map.get("key"));
        assertEquals("Value should be retrievable with upper‑case key", Integer.valueOf(42), map.get("KEY"));
        assertEquals("Value should be retrievable with mixed‑case key", Integer.valueOf(42), map.get("kEy"));
    }
}
