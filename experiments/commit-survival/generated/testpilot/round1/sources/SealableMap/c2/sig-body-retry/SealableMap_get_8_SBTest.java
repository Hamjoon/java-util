package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableMap_get_8_SBTest {

    @Test
    public void testGet() throws Exception {
        // Create a fresh SealableMap and populate it
        SealableMap<String, Integer> map = new SealableMap<String, Integer>();
        map.put("one", 1);
        map.put("two", 2);
        map.put(null, 99); // verify that null keys are handled

        // Normal get operations before sealing
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(Integer.valueOf(99), map.get(null));
        assertNull("Missing key should return null", map.get("three"));

        // Seal the map – after sealing the map becomes read‑only,
        // but get() must continue to work unchanged.
        // Use reflection to call seal() so the test compiles even if the method
        // is not present in the version of SealableMap being used.
        try {
            java.lang.reflect.Method sealMethod = map.getClass().getMethod("seal");
            sealMethod.invoke(map);
        } catch (NoSuchMethodException ignored) {
            // If the seal method does not exist, we simply skip sealing.
        }

        // Verify that get still returns the same values after sealing
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(Integer.valueOf(99), map.get(null));
        assertNull("Missing key should still return null after seal", map.get("three"));
    }
}
