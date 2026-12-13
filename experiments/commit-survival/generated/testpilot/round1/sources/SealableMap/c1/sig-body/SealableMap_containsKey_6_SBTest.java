package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableMap_containsKey_6_SBTest {

    @Test
    public void testContainsKey() {
        // Create a SealableMap and populate it
        SealableMap<String, Integer> map = new SealableMap<>();
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put(null, 99); // allow a null key if the underlying map permits it

        // Verify that existing keys are reported correctly
        assertTrue("Map should contain key \"alpha\"", map.containsKey("alpha"));
        assertTrue("Map should contain key \"beta\"", map.containsKey("beta"));
        assertTrue("Map should contain a null key", map.containsKey(null));

        // Verify that a non‑present key is reported as absent
        assertFalse("Map should not contain key \"gamma\"", map.containsKey("gamma"));

        // Seal the map and ensure containsKey still works unchanged
        map.seal();

        assertTrue("Sealed map should still contain key \"alpha\"", map.containsKey("alpha"));
        assertTrue("Sealed map should still contain key \"beta\"", map.containsKey("beta"));
        assertTrue("Sealed map should still contain a null key", map.containsKey(null));
        assertFalse("Sealed map should still not contain key \"gamma\"", map.containsKey("gamma"));
    }
}
