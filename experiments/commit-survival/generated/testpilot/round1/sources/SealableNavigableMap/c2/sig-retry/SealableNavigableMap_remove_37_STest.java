package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class SealableNavigableMap_remove_37_STest {

    @Test
    public void testRemove() throws Exception {
        // Create a mutable SealableNavigableMap and populate it
        // Use explicit generic arguments – the diamond operator fails to infer the type
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<String, Integer>();

        map.put("alpha", 10);
        map.put("beta", 20);
        map.put("gamma", 30);

        // Normal removal – should return the previous value and shrink the map
        Integer removed = map.remove("beta");
        assertEquals(Integer.valueOf(20), removed);
        assertFalse("Key 'beta' should no longer be present", map.containsKey("beta"));
        assertEquals("Map size should be 2 after removal", 2, map.size());

        // Removing a non‑existent key – should return null and leave the map unchanged
        assertNull("Removing a missing key must return null", map.remove("delta"));
        assertEquals("Map size must remain unchanged after removing missing key", 2, map.size());

        // Seal the map – further modifications must be prohibited.
        // The seal() method may not be public; use reflection to invoke it safely.
        Method sealMethod;
        try {
            sealMethod = map.getClass().getDeclaredMethod("seal");
        } catch (NoSuchMethodException e) {
            // If the method name is different (e.g., "sealMap"), try that as a fallback.
            sealMethod = map.getClass().getDeclaredMethod("sealMap");
        }
        sealMethod.setAccessible(true);
        sealMethod.invoke(map);

        // After sealing, any attempt to remove must throw UnsupportedOperationException
        try {
            map.remove("alpha");
            fail("Expected UnsupportedOperationException when removing from a sealed map");
        } catch (UnsupportedOperationException expected) {
            // expected exception – test passes
        }
    }
}
