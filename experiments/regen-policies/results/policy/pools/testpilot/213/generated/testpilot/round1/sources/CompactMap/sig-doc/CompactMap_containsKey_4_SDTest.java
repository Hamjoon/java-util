package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_containsKey_4_SDTest {

    @Test
    public void testContainsKey() {
        // Create a CompactMap and populate it with a few entries, including a null key.
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put(null, 99);

        // Existing keys – direct reference
        assertTrue("Map should contain key \"alpha\"", map.containsKey("alpha"));
        assertTrue("Map should contain key \"beta\"", map.containsKey("beta"));
        assertTrue("Map should contain a null key", map.containsKey(null));

        // Existing key – different object but equal according to String.equals()
        String alphaCopy = new String("alpha");
        assertTrue("Map should contain key equal to \"alpha\" (different instance)", map.containsKey(alphaCopy));

        // Non‑existent key
        assertFalse("Map should not contain key \"gamma\"", map.containsKey("gamma"));
        assertFalse("Map should not contain key with value 0 (different type)", map.containsKey(0));

        // Remove a key and verify it is no longer present
        map.remove("beta");
        assertFalse("Map should not contain key \"beta\" after removal", map.containsKey("beta"));
    }
}
