package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_containsKey_3_STest {

    @Test
    public void testContainsKey() {
        // Create a CompactMap and populate it with a few entries, including a null key.
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put(null, 0);

        // Existing non‑null key should be reported as present.
        assertTrue("Map should contain key \"alpha\"", map.containsKey("alpha"));
        // Existing null key should also be reported as present.
        assertTrue("Map should contain a null key", map.containsKey(null));

        // A key that was never added must not be reported as present.
        assertFalse("Map should not contain key \"gamma\"", map.containsKey("gamma"));

        // Remove a key and verify that it is no longer reported as present.
        map.remove("beta");
        assertFalse("Map should not contain key \"beta\" after removal", map.containsKey("beta"));

        // Remove the null key and verify the behavior.
        map.remove(null);
        assertFalse("Map should not contain a null key after removal", map.containsKey(null));
    }
}
