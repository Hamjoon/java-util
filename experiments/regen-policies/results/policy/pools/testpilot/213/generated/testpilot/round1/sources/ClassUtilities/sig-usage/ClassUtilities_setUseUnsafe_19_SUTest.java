package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Collections;

/**
 * Tests for {@link ClassUtilities#setUseUnsafe(boolean)}.
 */
public class ClassUtilities_setUseUnsafe_19_SUTest {

    /**
     * Verifies that enabling unsafe instantiation allows creation of a class that has only a private
     * constructor, while disabling it causes the instantiation to fail.
     */
    @Test
    public void testSetUseUnsafe() {
        // Ensure a clean start – unsafe disabled.
        ClassUtilities.setUseUnsafe(false);

        // Prepare a mock Converter (the implementation does not matter for this test).
        Converter converter = Mockito.mock(Converter.class);

        // Attempt to instantiate a class with a private constructor while unsafe is disabled.
        try {
            ClassUtilities.newInstance(converter, PrivateNoArg.class, Collections.emptyList());
            fail("Expected an exception when unsafe instantiation is disabled");
        } catch (Exception ignored) {
            // Expected path – the class cannot be instantiated without unsafe.
        }

        // Enable unsafe instantiation.
        ClassUtilities.setUseUnsafe(true);

        // Now the same instantiation should succeed.
        Object instance = null;
        try {
            instance = ClassUtilities.newInstance(converter, PrivateNoArg.class, Collections.emptyList());
        } catch (Exception e) {
            fail("Unexpected exception when unsafe instantiation is enabled: " + e);
        }
        assertNotNull("Instance should be created when unsafe is enabled", instance);
        assertTrue("Instance should be of type PrivateNoArg", instance instanceof PrivateNoArg);

        // Clean up – reset the flag to its default (disabled) to avoid side‑effects for other tests.
        ClassUtilities.setUseUnsafe(false);
    }

    /** Simple class with only a private no‑arg constructor. */
    public static class PrivateNoArg {
        private PrivateNoArg() { }
    }
}
