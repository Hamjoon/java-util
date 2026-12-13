package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableNavigableMap_containsKey_5_STest {

    @Test
    public void testContainsKey() {
        // Create a mutable SealableNavigableMap and populate it.
        // The constructor requires explicit generic arguments – the diamond operator
        // cannot infer them for this class.
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<String, Integer>();
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        // Verify that existing keys are reported as present.
        assertTrue("Map should contain key 'alpha'", map.containsKey("alpha"));
        assertTrue("Map should contain key 'beta'", map.containsKey("beta"));
        assertTrue("Map should contain key 'gamma'", map.containsKey("gamma"));

        // Verify that a non‑existent key is reported as absent.
        assertFalse("Map should not contain key 'delta'", map.containsKey("delta"));

        // Seal the map – after sealing the map becomes immutable but
        // containsKey should still reflect the current contents.
        // The sealing operation is provided as a static helper method that
        // returns the (now sealed) map instance.
        map = SealableNavigableMap.seal(map);

        // Existing keys must still be reported as present.
        assertTrue("Sealed map should still contain key 'alpha'", map.containsKey("alpha"));
        assertTrue("Sealed map should still contain key 'beta'", map.containsKey("beta"));

        // Non‑existent keys must still be reported as absent.
        assertFalse("Sealed map should not contain key 'epsilon'", map.containsKey("epsilon"));

        // Attempting to add a new entry after sealing should fail,
        // confirming that the map is indeed sealed (the exception is not the focus of this test).
        try {
            map.put("delta", 4);
            fail("Expected IllegalStateException when modifying a sealed map");
        } catch (IllegalStateException expected) {
            // expected behavior
        }

        // After the failed put, containsKey must still return false for the key that was not added.
        assertFalse("After failed put, map should still not contain key 'delta'", map.containsKey("delta"));
    }
}
