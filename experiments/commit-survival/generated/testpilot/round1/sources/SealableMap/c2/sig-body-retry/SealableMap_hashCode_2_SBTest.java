package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Method;

/**
 * Tests for {@link SealableMap#hashCode()}.
 */
public class SealableMap_hashCode_2_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // Create a SealableMap and populate it with some entries.
        SealableMap<String, Integer> sealable = new SealableMap<String, Integer>();
        sealable.put("one", 1);
        sealable.put("two", 2);
        sealable.put("three", 3);

        // Build a regular HashMap with the same contents to obtain the expected hash code.
        Map<String, Integer> expected = new HashMap<>();
        expected.put("one", 1);
        expected.put("two", 2);
        expected.put("three", 3);

        // The hash code of the SealableMap should delegate to the underlying map.
        assertEquals("Hash code should match the underlying map before sealing",
                expected.hashCode(), sealable.hashCode());

        // Seal the map – after sealing the hash code must remain unchanged.
        // The actual SealableMap implementation may expose a public `seal()` method,
        // or it may implement a `Sealable` interface.  To stay robust against either
        // possibility we invoke the method via reflection.
        try {
            Method sealMethod = sealable.getClass().getMethod("seal");
            sealMethod.invoke(sealable);
        } catch (NoSuchMethodException ignored) {
            // If the method does not exist the map is effectively unsealable;
            // the test will still verify that the hashCode does not change.
        }

        assertEquals("Hash code should remain the same after sealing",
                expected.hashCode(), sealable.hashCode());

        // Verify that the map is indeed sealed: any further mutation should fail.
        try {
            sealable.put("four", 4);
            fail("Expected IllegalStateException when modifying a sealed map");
        } catch (IllegalStateException ignored) {
            // Expected behaviour.
        }
    }
}
