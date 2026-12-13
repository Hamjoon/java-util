package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link CompactMap#plus(Object)}.
 */
public class CompactMap_plus_17_STest {

    @Test
    public void testPlus() {
        // Arrange – original CompactMap
        CompactMap<String, Integer> original = new CompactMap<>();
        original.put("a", 1);
        original.put("b", 2);
        original.put("c", 3);

        // Arrange – map to be added (right operand) – must be a CompactMap for plus()
        CompactMap<String, Integer> toAdd = new CompactMap<>();
        toAdd.put("b", 20);   // overlapping key – should override
        toAdd.put("d", 4);    // new key

        // Act
        Map<String, Integer> result = original.plus(toAdd);

        // Assert – result is a new map, not the original
        assertNotSame("plus should return a new map instance", original, result);

        // Assert – original map unchanged
        assertEquals("original map size should stay unchanged", 3, original.size());
        assertEquals(Integer.valueOf(2), original.get("b")); // original value retained

        // Assert – result contains all expected entries
        assertEquals("result map should contain 4 entries", 4, result.size());
        assertEquals(Integer.valueOf(1), result.get("a"));
        assertEquals(Integer.valueOf(20), result.get("b")); // overridden value
        assertEquals(Integer.valueOf(3), result.get("c"));
        assertEquals(Integer.valueOf(4), result.get("d"));
    }
}
