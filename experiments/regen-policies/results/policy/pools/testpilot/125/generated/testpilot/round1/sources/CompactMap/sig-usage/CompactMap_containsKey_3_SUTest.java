package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_containsKey_3_SUTest {

    @Test
    public void testContainsKey() {
        // Create an empty CompactMap and verify that it contains no keys
        CompactMap<String, Integer> map = new CompactMap<>();
        assertFalse("Empty map should not contain any key", map.containsKey("anyKey"));

        // Populate the map with several entries
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        // Positive look‑ups
        assertTrue("Map should contain key \"alpha\"", map.containsKey("alpha"));
        assertTrue("Map should contain key \"beta\"", map.containsKey("beta"));
        // Use a different String instance that is equal to an existing key
        assertTrue("Map should contain a key equal to new String(\"gamma\")", map.containsKey(new String("gamma")));

        // Negative look‑up
        assertFalse("Map should not contain key \"delta\"", map.containsKey("delta"));

        // Remove a key and verify that it is no longer reported as present
        map.remove("beta");
        assertFalse("After removal, map should not contain key \"beta\"", map.containsKey("beta"));

        // Verify that other keys are still present
        assertTrue("Key \"alpha\" should still be present", map.containsKey("alpha"));
        assertTrue("Key \"gamma\" should still be present", map.containsKey("gamma"));
    }
}
