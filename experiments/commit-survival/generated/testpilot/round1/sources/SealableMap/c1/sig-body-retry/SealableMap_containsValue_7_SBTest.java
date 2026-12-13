package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SealableMap_containsValue_7_SBTest {

    @Test
    public void testContainsValue() {
        // Create a SealableMap and populate it with some entries
        SealableMap<String, Integer> map = new SealableMap<String, Integer>();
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

        // The SealableMap may support sealing, but the current version under test
        // does not expose a seal() method. The contract of containsValue is
        // independent of sealing, so we simply ensure it continues to work.
        assertTrue("Map should still contain value 2 after any internal state changes", map.containsValue(2));
        assertFalse("Map should not contain value 100 after any internal state changes", map.containsValue(100));
    }
}
