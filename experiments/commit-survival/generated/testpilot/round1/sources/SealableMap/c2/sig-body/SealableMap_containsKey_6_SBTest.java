package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableMap_containsKey_6_SBTest {

    @Test
    public void testContainsKey() {
        // Create a mutable SealableMap and populate it
        SealableMap<String, Integer> map = new SealableMap<>();
        map.put("alpha", 1);
        map.put("beta", 2);

        // Keys that were added must be reported as present
        assertTrue("Map should contain key \"alpha\"", map.containsKey("alpha"));
        assertTrue("Map should contain key \"beta\"", map.containsKey("beta"));

        // A key that was never added must be reported as absent
        assertFalse("Map should not contain key \"gamma\"", map.containsKey("gamma"));

        // Null keys are allowed by the underlying map implementation; verify behavior
        map.put(null, 0);
        assertTrue("Map should contain a null key after insertion", map.containsKey(null));

        // Seal the map – this should not affect read‑only operations like containsKey
        map.seal();

        // After sealing, the same containment semantics must still hold
        assertTrue("Sealed map should still contain key \"alpha\"", map.containsKey("alpha"));
        assertFalse("Sealed map should still not contain key \"delta\"", map.containsKey("delta"));
    }
}
