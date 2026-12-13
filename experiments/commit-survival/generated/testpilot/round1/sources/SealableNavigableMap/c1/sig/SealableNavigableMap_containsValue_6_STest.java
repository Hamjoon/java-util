package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableNavigableMap_containsValue_6_STest {

    @Test
    public void testContainsValue() {
        // Create a SealableNavigableMap and populate it with some entries
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        map.put("nullValue", null);

        // Positive cases – values that are present
        assertTrue("Map should contain value 1", map.containsValue(1));
        assertTrue("Map should contain value 2", map.containsValue(2));
        assertTrue("Map should contain value 3", map.containsValue(3));
        assertTrue("Map should contain a null value", map.containsValue(null));

        // Negative cases – values that are not present
        assertFalse("Map should not contain value 4", map.containsValue(4));
        assertFalse("Map should not contain a random string", map.containsValue("random"));

        // Ensure that containsValue works after the map is sealed (if sealing is supported)
        try {
            // Some implementations expose a seal() method; if not, this block will be ignored.
            map.seal();
        } catch (NoSuchMethodError | UnsupportedOperationException ignored) {
            // The map implementation may not support sealing; continue testing without it.
        }

        // After sealing, the same assertions must still hold
        assertTrue("After sealing, map should still contain value 1", map.containsValue(1));
        assertFalse("After sealing, map should still not contain value 5", map.containsValue(5));
    }
}
