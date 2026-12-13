package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_containsKey_3_SDTest {

    @Test
    public void testContainsKey() {
        // Create a CompactMap and populate it with a few entries
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);

        // Keys that were added should be reported as present
        assertTrue("Map should contain key \"one\"", map.containsKey("one"));
        assertTrue("Map should contain key \"two\"", map.containsKey("two"));

        // A key that was never added must not be reported as present
        assertFalse("Map should not contain key \"three\"", map.containsKey("three"));

        // CompactMap supports null keys – verify that behavior
        map.put(null, 0);
        assertTrue("Map should contain a null key after insertion", map.containsKey(null));

        // After removing the null key it should no longer be present
        map.remove(null);
        assertFalse("Map should not contain a null key after removal", map.containsKey(null));
    }
}
