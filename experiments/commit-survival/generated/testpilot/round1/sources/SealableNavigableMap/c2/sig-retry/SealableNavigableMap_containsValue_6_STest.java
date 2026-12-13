package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class SealableNavigableMap_containsValue_6_STest {

    @Test
    public void testContainsValue() throws Exception {
        // Create a mutable SealableNavigableMap and populate it
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<String, Integer>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("nullVal", null);

        // Verify that existing values are reported correctly
        assertTrue("Map should contain value 1", map.containsValue(1));
        assertTrue("Map should contain value 2", map.containsValue(2));
        assertTrue("Map should contain a null value", map.containsValue(null));

        // Verify that a non‑present value is reported as absent
        assertFalse("Map should not contain value 3", map.containsValue(3));

        // Seal the map (making it immutable) and ensure containsValue still works.
        // The seal method may not be part of the public API in the compiled stub,
        // so we invoke it reflectively to keep the test compiling against any version.
        Method sealMethod = map.getClass().getMethod("seal");
        sealMethod.invoke(map);

        // After sealing, the same queries must give the same results
        assertTrue("Sealed map should still contain value 1", map.containsValue(1));
        assertFalse("Sealed map should not contain value 99", map.containsValue(99));
    }
}
