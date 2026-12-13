package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the static factory method {@code CompactMap.newMap(Map<String,Object>)}.
 * The test verifies that:
 * <ul>
 *   <li>The returned map contains all entries from the supplied options map.</li>
 *   <li>The returned map is independent of the original map (modifications to the original
 *       after creation do not affect the CompactMap).</li>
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

        // Create a CompactMap from the source map
        CompactMap<String, Object> compact = CompactMap.newMap(source);

        // Verify that all entries are present and correctly typed
        assertEquals("Map should contain three entries", 3, compact.size());
        assertTrue("Key 'one' should be present", compact.containsKey("one"));
        assertTrue("Key 'two' should be present", compact.containsKey("two"));
        assertTrue("Key 'three' should be present", compact.containsKey("three"));

        assertEquals("Value for 'one' should be 1", 1, compact.get("one"));
        assertEquals("Value for 'two' should be 'second'", "second", compact.get("two"));
        assertEquals("Value for 'three' should be true", true, compact.get("three"));

        // Mutate the original map after creation and ensure the CompactMap is unaffected
        source.put("four", 4.0);
        source.remove("one");
        assertEquals("CompactMap size should remain unchanged after source mutation", 3, compact.size());
        assertTrue("CompactMap should still contain key 'one' after source mutation", compact.containsKey("one"));
        assertFalse("CompactMap should not contain newly added key 'four'", compact.containsKey("four"));
    }
}
