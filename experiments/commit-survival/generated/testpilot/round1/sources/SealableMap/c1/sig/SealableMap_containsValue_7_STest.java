package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableMap_containsValue_7_STest {

    @Test
    public void testContainsValue() {
        // Create a SealableMap and populate it with a mix of non‑null and null values
        SealableMap<String, Integer> map = new SealableMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("nullValue", null);

        // Basic positive cases
        assertTrue("Map should contain value 1", map.containsValue(1));
        assertTrue("Map should contain value 2", map.containsValue(2));
        assertTrue("Map should contain a null value", map.containsValue(null));

        // Negative case
        assertFalse("Map should not contain value 3", map.containsValue(3));

        // Seal the map and verify that containsValue still works (read‑only operation)
        map.seal();

        // The same assertions must still hold after sealing
        assertTrue("Sealed map should still contain value 1", map.containsValue(1));
        assertTrue("Sealed map should still contain value 2", map.containsValue(2));
        assertTrue("Sealed map should still contain a null value", map.containsValue(null));
        assertFalse("Sealed map should still not contain value 3", map.containsValue(3));
    }
}
