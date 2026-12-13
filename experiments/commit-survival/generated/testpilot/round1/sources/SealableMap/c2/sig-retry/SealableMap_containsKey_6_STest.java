package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link SealableMap#containsKey(Object)}.
 */
public class SealableMap_containsKey_6_STest {

    @Test
    public void testContainsKey() {
        // Create a SealableMap and populate it
        SealableMap<String, Integer> map = new SealableMap<String, Integer>();
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        // Verify that existing keys are reported correctly
        assertTrue("Map should contain key \"alpha\"", map.containsKey("alpha"));
        assertTrue("Map should contain key \"beta\"", map.containsKey("beta"));
        assertTrue("Map should contain key \"gamma\"", map.containsKey("gamma"));

        // Verify that a non‑existent key returns false
        assertFalse("Map should not contain key \"delta\"", map.containsKey("delta"));
        assertFalse("Map should not contain null key when null is not present", map.containsKey(null));

        // NOTE: The current version of SealableMap in the test environment does not expose a
        //       seal() method, so we limit the test to the unsealed behaviour.
    }
}
