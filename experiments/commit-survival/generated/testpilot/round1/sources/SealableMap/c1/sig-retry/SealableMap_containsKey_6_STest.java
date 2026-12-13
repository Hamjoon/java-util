package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests for {@link SealableMap#containsKey(Object)}.
 */
public class SealableMap_containsKey_6_STest {

    @Test
    public void testContainsKey() {
        // Arrange: create a mutable SealableMap and populate it
        // SealableMap in this version is a raw type (no generic parameters)
        SealableMap map = new SealableMap();
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put(null, 99); // SealableMap permits null keys like a regular HashMap

        // Act & Assert: verify that existing keys are reported correctly
        assertTrue("Map should contain key \"alpha\"", map.containsKey("alpha"));
        assertTrue("Map should contain key \"beta\"", map.containsKey("beta"));
        assertTrue("Map should contain a null key", map.containsKey(null));

        // Act & Assert: verify that a missing key is reported as absent
        assertFalse("Map should not contain key \"gamma\"", map.containsKey("gamma"));
        assertFalse("Map should not contain key \"delta\"", map.containsKey("delta"));

        // Seal the map and ensure that containsKey still works unchanged.
        // The seal() method is not publicly visible in this version, so we invoke it via reflection.
        try {
            Method sealMethod = map.getClass().getMethod("seal");
            sealMethod.invoke(map);
        } catch (Exception e) {
            fail("Unable to seal the map via reflection: " + e);
        }

        // The same assertions must hold after sealing
        assertTrue("Sealed map should still contain key \"alpha\"", map.containsKey("alpha"));
        assertTrue("Sealed map should still contain key \"beta\"", map.containsKey("beta"));
        assertTrue("Sealed map should still contain a null key", map.containsKey(null));
        assertFalse("Sealed map should not contain key \"gamma\"", map.containsKey("gamma"));
    }
}
