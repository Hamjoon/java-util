package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_containsKey_3_STest {

    @Test
    public void testContainsKey() {
        // Create a CompactMap and populate it with several entries,
        // including a null key to verify that null handling works.
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put(null, 99);

        // Existing keys should be reported as present.
        assertTrue("Map should contain key \"alpha\"", map.containsKey("alpha"));
        assertTrue("Map should contain key \"beta\"", map.containsKey("beta"));
        assertTrue("Map should contain a null key", map.containsKey(null));

        // A key that was never added must not be reported as present.
        assertFalse("Map should not contain key \"gamma\"", map.containsKey("gamma"));

        // Keys that are equal but not the same instance must also be found.
        String alphaCopy = new String("alpha");
        assertTrue("Map should contain a key equal to \"alpha\" (different instance)",
                map.containsKey(alphaCopy));

        // After removal, the key should no longer be present.
        map.remove("alpha");
        assertFalse("Map should not contain key \"alpha\" after removal", map.containsKey("alpha"));

        // Verify that removal of a non‑existent key does not affect other entries.
        map.remove("nonexistent");
        assertTrue("Map should still contain key \"beta\" after attempting to remove a non‑existent key",
                map.containsKey("beta"));
        assertTrue("Map should still contain the null key after attempting to remove a non‑existent key",
                map.containsKey(null));
    }
}
