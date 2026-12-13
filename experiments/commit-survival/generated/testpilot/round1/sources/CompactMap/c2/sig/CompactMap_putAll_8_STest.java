package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code putAll} method of {@link CompactMap}.
 */
public class CompactMap_putAll_8_STest {

    @Test
    public void testPutAll() {
        // Arrange: create a CompactMap with some initial entries
        CompactMap<String, Integer> compactMap = new CompactMap<>();
        compactMap.put("a", 1);
        compactMap.put("b", 2);

        // Create a source map that will be merged into the CompactMap.
        // It contains a key that already exists ("b") and a new key ("c").
        Map<String, Integer> source = new HashMap<>();
        source.put("b", 20); // should overwrite the existing value for "b"
        source.put("c", 3);  // new entry

        // Act: merge the source map into the CompactMap
        compactMap.putAll(source);

        // Assert: verify that the map now contains the correct entries
        assertEquals("Map should contain three entries after putAll", 3, compactMap.size());
        assertEquals("Value for key 'a' should remain unchanged", Integer.valueOf(1), compactMap.get("a"));
        assertEquals("Value for key 'b' should be overwritten by source map", Integer.valueOf(20), compactMap.get("b"));
        assertEquals("Value for key 'c' should be added from source map", Integer.valueOf(3), compactMap.get("c"));

        // Additional check: putting an empty map should not alter the CompactMap
        int sizeBeforeEmptyPutAll = compactMap.size();
        compactMap.putAll(new HashMap<>());
        assertEquals("Size should remain unchanged after putting an empty map", sizeBeforeEmptyPutAll, compactMap.size());
    }
}
