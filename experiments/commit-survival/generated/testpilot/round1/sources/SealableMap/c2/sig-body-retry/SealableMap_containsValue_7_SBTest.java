package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import com.cedarsoftware.util.Sealable;
import java.util.HashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableMap_containsValue_7_SBTest {

    @Test
    public void testContainsValue() {
        // Create a SealableMap and populate it with some entries, including a null value.
        // SealableMap does not provide a no‑arg constructor, so we wrap a regular HashMap.
        SealableMap<String, Integer> map = new SealableMap<>(new HashMap<>());

        map.put("one", 1);
        map.put("two", 2);
        map.put("nullValue", null);

        // Verify that containsValue correctly identifies present values.
        assertTrue("Map should contain value 1", map.containsValue(1));
        assertTrue("Map should contain value 2", map.containsValue(2));
        assertTrue("Map should contain a null value", map.containsValue(null));

        // Verify that containsValue returns false for values that are not present.
        assertFalse("Map should not contain value 3", map.containsValue(3));
        assertFalse("Map should not contain value \"missing\"", map.containsValue("missing"));

        // Seal the map and ensure that containsValue still works after sealing.
        // The seal operation is defined in the Sealable interface; we cast to that type.
        ((Sealable) map).seal();

        assertTrue("Sealed map should still contain value 1", map.containsValue(1));
        assertFalse("Sealed map should not contain value 99", map.containsValue(99));
    }
}
