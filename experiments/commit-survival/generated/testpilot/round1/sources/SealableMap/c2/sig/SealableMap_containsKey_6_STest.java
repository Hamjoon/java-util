package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SealableMap#containsKey(Object)}.
 */
public class SealableMap_containsKey_6_STest {

    @Test
    public void testContainsKey() {
        // Create a SealableMap and populate it
        SealableMap<String, Integer> map = new SealableMap<>();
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

        // Seal the map and verify that containsKey still works unchanged
        map.seal();

        // After sealing, the same assertions must still hold
        assertTrue("Sealed map should still contain key \"alpha\"", map.containsKey("alpha"));
        assertFalse("Sealed map should still not contain key \"delta\"", map.containsKey("delta"));
    }
}
