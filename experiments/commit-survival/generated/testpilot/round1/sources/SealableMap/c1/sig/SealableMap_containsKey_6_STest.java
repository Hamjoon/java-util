package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SealableMap#containsKey(Object)}.
 */
public class SealableMap_containsKey_6_STest {

    @Test
    public void testContainsKey() {
        // Arrange: create a mutable SealableMap and populate it
        SealableMap<String, Integer> map = new SealableMap<>();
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

        // Seal the map and ensure that containsKey still works unchanged
        map.seal();

        // The same assertions must hold after sealing
        assertTrue("Sealed map should still contain key \"alpha\"", map.containsKey("alpha"));
        assertTrue("Sealed map should still contain key \"beta\"", map.containsKey("beta"));
        assertTrue("Sealed map should still contain a null key", map.containsKey(null));
        assertFalse("Sealed map should not contain key \"gamma\"", map.containsKey("gamma"));
    }
}
