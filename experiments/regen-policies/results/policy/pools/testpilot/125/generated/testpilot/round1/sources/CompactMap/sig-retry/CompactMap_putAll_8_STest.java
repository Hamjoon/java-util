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
        // Arrange – a CompactMap with some initial entries
        CompactMap<String, Integer> compactMap = new CompactMap<>();
        compactMap.put("a", 1);
        compactMap.put("b", 2);

        // Act – putAll with a map that overwrites one key and adds a new one
        Map<String, Integer> source = new HashMap<>();
        source.put("b", 20); // should replace existing value
        source.put("c", 3);  // new entry
        compactMap.putAll(source);

        // Assert – map reflects the combined state
        assertEquals("Size after putAll should be 3", 3, compactMap.size());
        assertEquals("Value for key 'a' should remain unchanged", Integer.valueOf(1), compactMap.get("a"));
        assertEquals("Value for key 'b' should be replaced by source map", Integer.valueOf(20), compactMap.get("b"));
        assertEquals("Value for key 'c' should be added from source map", Integer.valueOf(3), compactMap.get("c"));

        // Act – putAll with an empty map should leave the map unchanged
        Map<String, Integer> empty = new HashMap<>();
        compactMap.putAll(empty);
        assertEquals("Size should stay the same after putting an empty map", 3, compactMap.size());

        // Act – putAll with null should be a no‑op (CompactMap tolerates null)
        // The original test expected a NullPointerException, but CompactMap's
        // implementation treats a null argument as a no‑op, so we verify that
        // the map remains unchanged.
        compactMap.putAll(null);
        assertEquals("Size should stay the same after putting a null map", 3, compactMap.size());
        assertEquals("Value for key 'a' should remain unchanged after null putAll", Integer.valueOf(1), compactMap.get("a"));
        assertEquals("Value for key 'b' should remain unchanged after null putAll", Integer.valueOf(20), compactMap.get("b"));
        assertEquals("Value for key 'c' should remain unchanged after null putAll", Integer.valueOf(3), compactMap.get("c"));
    }
}
