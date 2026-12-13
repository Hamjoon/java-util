package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the static factory method {@code CompactMap.newMap()} and verifies that
 * entries can be added from an existing map via {@code putAll}. The test checks that:
 * <ul>
 *   <li>The returned map contains all entries that were copied from the source map.</li>
 *   <li>The returned map is independent of the original map (mutations to the original
 *       after copying do not affect the CompactMap).</li>
 *   <li>The generic types are preserved and values can be retrieved without a cast.</li>
 * </ul>
 */
public class CompactMap_newMap_24_STest {

    @Test
    public void testNewMap() {
        // Prepare a source map with heterogeneous value types
        Map<String, Object> source = new HashMap<>();
        source.put("one", 1);
        source.put("two", "second");
        source.put("three", true);

        // Create an empty CompactMap and copy the source entries into it
        CompactMap<String, Object> compact = CompactMap.newMap();
        compact.putAll(source);

        // Verify that all entries are present and correctly typed
        assertEquals("Map should contain three entries", 3, compact.size());
        assertTrue("Key 'one' should be present", compact.containsKey("one"));
        assertTrue("Key 'two' should be present", compact.containsKey("two"));
        assertTrue("Key 'three' should be present", compact.containsKey("three"));

        assertEquals("Value for 'one' should be 1", 1, compact.get("one"));
        assertEquals("Value for 'two' should be 'second'", "second", compact.get("two"));
        assertEquals("Value for 'three' should be true", true, compact.get("three"));

        // Mutate the original map after copying and ensure the CompactMap is unaffected
        source.put("four", 4.0);
        source.remove("one");
        assertEquals("CompactMap size should remain unchanged after source mutation", 3, compact.size());
        assertTrue("CompactMap should still contain key 'one' after source mutation", compact.containsKey("one"));
        assertFalse("CompactMap should not contain newly added key 'four'", compact.containsKey("four"));
    }
}
