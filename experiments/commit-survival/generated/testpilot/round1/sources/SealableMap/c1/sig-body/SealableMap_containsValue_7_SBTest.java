package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableMap_containsValue_7_SBTest {

    @Test
    public void testContainsValue() {
        // Create a SealableMap and populate it with some entries
        SealableMap<String, Integer> map = new SealableMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Verify that existing values are reported correctly
        assertTrue("Map should contain value 1", map.containsValue(1));
        assertTrue("Map should contain value 2", map.containsValue(2));
        assertTrue("Map should contain value 3", map.containsValue(3));

        // Verify that a non‑present value returns false
        assertFalse("Map should not contain value 99", map.containsValue(99));

        // Verify handling of null values
        map.put("nullKey", null);
        assertTrue("Map should contain a null value", map.containsValue(null));

        // Verify that containsValue works after sealing the map (if sealing is supported)
        // SealableMap provides a seal() method that prevents further modifications.
        // The containsValue contract should remain unchanged after sealing.
        map.seal();
        assertTrue("After sealing, map should still contain value 2", map.containsValue(2));
        assertFalse("After sealing, map should not contain value 100", map.containsValue(100));
    }
}
