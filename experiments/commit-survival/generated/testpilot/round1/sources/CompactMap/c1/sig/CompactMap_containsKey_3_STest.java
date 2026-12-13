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

        // Positive look‑ups
        assertTrue("Map should contain key \"alpha\"", map.containsKey("alpha"));
        assertTrue("Map should contain key \"beta\"", map.containsKey("beta"));
        assertTrue("Map should contain a null key", map.containsKey(null));

        // Equality but different instance (String is immutable, new instance has same value)
        assertTrue("Map should contain a key equal to \"alpha\" (different instance)",
                map.containsKey(new String("alpha")));

        // Negative look‑ups
        assertFalse("Map should not contain key \"gamma\"", map.containsKey("gamma"));
        assertFalse("Map should not contain a key equal to new String(\"gamma\")",
                map.containsKey(new String("gamma")));

        // Remove a key and verify that it is no longer reported as present
        map.remove("alpha");
        assertFalse("After removal, map should not contain key \"alpha\"", map.containsKey("alpha"));
        // Ensure other keys are still present
        assertTrue("Key \"beta\" should still be present", map.containsKey("beta"));
        assertTrue("Null key should still be present", map.containsKey(null));
    }
}
