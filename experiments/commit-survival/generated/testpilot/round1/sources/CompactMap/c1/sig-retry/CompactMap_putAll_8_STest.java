package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link CompactMap#putAll(Map)}.
 */
public class CompactMap_putAll_8_STest {

    @Test
    public void testPutAll() {
        // Arrange – create a CompactMap with some initial entries
        CompactMap<String, Integer> compactMap = new CompactMap<>();
        compactMap.put("a", 1);
        compactMap.put("b", 2);

        // Act – create a regular map that will be merged into the CompactMap
        Map<String, Integer> source = new HashMap<>();
        source.put("b", 20); // existing key – value should be replaced
        source.put("c", 30); // new key – should be added

        compactMap.putAll(source);

        // Assert – verify that existing entries are unchanged, overlapping entries are replaced,
        // and new entries are added.
        assertEquals(Integer.valueOf(1), compactMap.get("a"));
        assertEquals(Integer.valueOf(20), compactMap.get("b"));
        assertEquals(Integer.valueOf(30), compactMap.get("c"));
        assertEquals(3, compactMap.size());

        // Additional check – CompactMap's putAll is tolerant of a null argument.
        // It should simply do nothing and leave the map unchanged.
        int sizeBefore = compactMap.size();
        compactMap.putAll(null); // should not throw
        assertEquals("putAll(null) should leave the map unchanged", sizeBefore, compactMap.size());
        // Verify that the existing entries are still present
        assertEquals(Integer.valueOf(1), compactMap.get("a"));
        assertEquals(Integer.valueOf(20), compactMap.get("b"));
        assertEquals(Integer.valueOf(30), compactMap.get("c"));
    }
}
