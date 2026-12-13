package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_setUseUnsafe_19_SDTest {

    /** A simple class with only a private no‑arg constructor. */
    private static class PrivateCtor {
        private PrivateCtor() { }
    }

    @Test
    public void testSetUseUnsafe() {
        // ------------------------------------------------------------
        // 1. Unsafe disabled – instantiation should fail
        // ------------------------------------------------------------
        ClassUtilities.setUseUnsafe(false);
        try {
            ClassUtilities.newInstance(PrivateCtor.class);
            fail("Expected an exception when unsafe is disabled");
        } catch (Exception ignored) {
            // expected path
        }

        // ------------------------------------------------------------
        // 2. Unsafe enabled – instantiation should succeed
        // ------------------------------------------------------------
        ClassUtilities.setUseUnsafe(true);
        Object instance = null;
        try {
            instance = ClassUtilities.newInstance(PrivateCtor.class);
        } catch (Exception e) {
            fail("Instantiation should succeed when unsafe is enabled, but threw: " + e);
        }
        assertNotNull("Instance should be created when unsafe is enabled", instance);

        // ------------------------------------------------------------
        // 3. Restore original state to avoid side‑effects for other tests
        // ------------------------------------------------------------
        ClassUtilities.setUseUnsafe(false);
    }
}
