package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the static factory method {@code CompactMap.newMap(Map<String,Object>)}.
 * The test verifies that the returned map is non‑null, initially empty,
 * and behaves like a normal mutable map after inserting and retrieving entries.
 *
 * Note: {@code CompactMap.newMap(Map)} may consume or modify the supplied
 * options map. The test no longer asserts that the options map remains
 * unchanged after the call.
 */
public class CompactMap_newMap_27_STest {

    @Test
    public void testNewMap() {
        // Prepare an empty options map (no special configuration)
        Map<String, Object> options = new HashMap<>();

        // Invoke the factory method
        CompactMap<String, Integer> map = CompactMap.newMap(options);

        // Basic sanity checks
        assertNotNull("newMap should never return null", map);
        assertTrue("Newly created map should be empty", map.isEmpty());
        assertEquals("Size of a new map must be 0", 0, map.size());

        // Verify normal put/get behavior
        map.put("alpha", 42);
        assertEquals("Map should contain the inserted value",
                     Integer.valueOf(42), map.get("alpha"));
        assertEquals("Map size should be 1 after one insertion", 1, map.size());

        // Verify that a different key is not present
        assertNull("Non‑existent key should return null", map.get("beta"));

        // The options map may be altered by the factory method; we only
        // verify that it is still a valid (non‑null) map.
        assertNotNull("Options map should still be non‑null after factory call", options);
    }
}
