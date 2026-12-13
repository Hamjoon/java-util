package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_containsKey_4_SUTest {

    @Test
    public void testContainsKey() {
        // Create a CompactMap and populate it with a few entries
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put(null, 0); // CompactMap supports null keys

        // Positive cases: keys that are present
        assertTrue("Map should contain key \"alpha\"", map.containsKey("alpha"));
        assertTrue("Map should contain key \"beta\"", map.containsKey("beta"));
        assertTrue("Map should contain a null key", map.containsKey(null));

        // Equality but not identity: a new String instance equal to an existing key
        assertTrue("Map should contain a key equal to \"alpha\" (different instance)",
                map.containsKey(new String("alpha")));

        // Negative cases: keys that are not present
        assertFalse("Map should not contain key \"gamma\"", map.containsKey("gamma"));
        assertFalse("Map should not contain a key that was never added", map.containsKey("delta"));

        // Remove a key and verify that containsKey reflects the removal
        map.remove("beta");
        assertFalse("Map should not contain key \"beta\" after removal", map.containsKey("beta"));

        // Remove the null key and verify
        map.remove(null);
        assertFalse("Map should not contain null key after removal", map.containsKey(null));

        // Clear the map and verify that no keys remain
        map.clear();
        assertFalse("Map should not contain any keys after clear", map.containsKey("alpha"));
        assertFalse("Map should not contain any keys after clear (null)", map.containsKey(null));
    }
}
