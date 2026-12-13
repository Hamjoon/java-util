package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;

import static org.junit.Assert.*;

public class SealableNavigableMap_containsValue_6_SBTest {

    @Test
    public void testContainsValue() {
        // Create a SealableNavigableMap and populate it with some entries,
        // including a null value to verify that null handling works.
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("nullValue", null);

        // Positive checks – values that are present.
        assertTrue("Map should contain value 1", map.containsValue(1));
        assertTrue("Map should contain value 2", map.containsValue(2));
        assertTrue("Map should contain a null value", map.containsValue(null));

        // Negative checks – values that are not present.
        assertFalse("Map should not contain value 3", map.containsValue(3));
        assertFalse("Map should not contain a different object", map.containsValue("not-an-integer"));

        // Seal the map and verify that containsValue still works after sealing.
        map.seal();

        // The same positive checks after sealing.
        assertTrue("After sealing, map should still contain value 1", map.containsValue(1));
        assertTrue("After sealing, map should still contain a null value", map.containsValue(null));

        // The same negative checks after sealing.
        assertFalse("After sealing, map should still not contain value 99", map.containsValue(99));
    }
}
