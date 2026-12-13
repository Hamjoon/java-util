package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableNavigableMap_containsKey_5_SBTest {

    @Test
    public void testContainsKey() {
        // Create a SealableNavigableMap and populate it with a few entries
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>();
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        // Verify that existing keys are reported as present
        assertTrue("Key 'alpha' should be present", map.containsKey("alpha"));
        assertTrue("Key 'beta' should be present", map.containsKey("beta"));

        // Verify that a non‑existent key is reported as absent
        assertFalse("Key 'delta' should not be present", map.containsKey("delta"));

        // Seal the map and ensure that containsKey still works correctly
        map.seal();
        assertTrue("After sealing, key 'gamma' should still be present", map.containsKey("gamma"));
        assertFalse("After sealing, key 'epsilon' should still be absent", map.containsKey("epsilon"));
    }
}
