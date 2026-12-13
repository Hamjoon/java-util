package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link CompactMap#plus(Object)}.
 */
public class CompactMap_plus_17_STest {

    @Test
    public void testPlus() {
        // Arrange: create a CompactMap with two entries
        CompactMap<String, Integer> original = new CompactMap<>();
        original.put("a", 1);
        original.put("b", 2);

        // Create a regular Map that will be merged; it overrides "b" and adds "c"
        Map<String, Integer> toMerge = new HashMap<>();
        toMerge.put("b", 3);
        toMerge.put("c", 4);

        // Act: invoke plus
        Map<String, Integer> result = original.plus(toMerge);

        // Assert: result is a new map (not the same instance)
        assertNotSame("plus should return a new map instance", original, result);

        // Assert: result is a CompactMap (the implementation preserves the type)
        assertTrue("Result should be a CompactMap", result instanceof CompactMap);

        // Assert: original map is unchanged
        assertEquals("Original map size should remain 2", 2, original.size());
        assertEquals(Integer.valueOf(2), original.get("b"));

        // Assert: result contains the merged entries with right‑hand side overriding left
        assertEquals("Result map should contain three entries", 3, result.size());
        assertEquals(Integer.valueOf(1), result.get("a"));
        assertEquals(Integer.valueOf(3), result.get("b")); // overridden
        assertEquals(Integer.valueOf(4), result.get("c"));
    }
}
