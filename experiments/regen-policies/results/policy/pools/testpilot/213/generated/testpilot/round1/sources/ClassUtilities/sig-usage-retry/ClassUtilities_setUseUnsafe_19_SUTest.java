package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;

import static org.junit.Assert.*;

/**
 * Tests for {@link ClassUtilities#setUseUnsafe(boolean)}.
 *
 * The test verifies that when unsafe instantiation is disabled the private constructor is
 * invoked (and therefore its side‑effects are observed), while when unsafe instantiation is
 * enabled the constructor is bypassed.
 */
public class ClassUtilities_setUseUnsafe_19_SUTest {

    /**
     * Verifies that enabling unsafe instantiation allows creation of a class that has only a
     * private constructor which throws an exception, while disabling it causes the constructor
     * to be executed and the exception to be propagated.
     */
    @Test
    public void testSetUseUnsafe() {
        // Ensure a clean start – unsafe disabled.
        ClassUtilities.setUseUnsafe(false);

        // Prepare a mock Converter (the implementation does not matter for this test).
        Converter converter = Mockito.mock(Converter.class);

        // With unsafe disabled the private constructor should be called and therefore
        // the IllegalStateException should be thrown.
        try {
            ClassUtilities.newInstance(converter, PrivateNoArg.class, Collections.emptyList());
            fail("Expected IllegalStateException when unsafe instantiation is disabled");
        } catch (IllegalStateException ignored) {
            // Expected – the constructor was executed.
        } catch (Exception e) {
            fail("Unexpected exception type when unsafe is disabled: " + e);
        }

        // Enable unsafe instantiation.
        ClassUtilities.setUseUnsafe(true);

        // Now the same instantiation should succeed because Unsafe bypasses the constructor.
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

    /** Simple class with a private no‑arg constructor that throws an exception. */
    public static class PrivateNoArg {
        private PrivateNoArg() {
            // If this constructor is executed we know that unsafe was NOT used.
            throw new IllegalStateException("Constructor should not be called when unsafe is enabled");
        }
    }
}
