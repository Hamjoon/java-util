package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link ClassUtilities#setUseUnsafe(boolean)}.
 * The test verifies that the internal static flag {@code useUnsafe}
 * reflects the outcome of attempting to create the {@code Unsafe}
 * instance.  When {@code unsafe} is successfully created the flag must be
 * {@code true}; otherwise it must be {@code false}.
 */
public class ClassUtilities_setUseUnsafe_19_SBTest {

    @Test
    public void testSetUseUnsafe() throws Exception {
        // Access the private static fields of ClassUtilities
        Field useUnsafeField = ClassUtilities.class.getDeclaredField("useUnsafe");
        Field unsafeField   = ClassUtilities.class.getDeclaredField("unsafe");
        useUnsafeField.setAccessible(true);
        unsafeField.setAccessible(true);

        // Preserve original values so the test does not affect other tests
        boolean originalUseUnsafe = (boolean) useUnsafeField.get(null);
        Object originalUnsafe = unsafeField.get(null);

        try {
            // 1. Explicitly disable unsafe usage and verify the flag is false
            ClassUtilities.setUseUnsafe(false);
            assertFalse("useUnsafe should be false after disabling", (boolean) useUnsafeField.get(null));
            assertNull("unsafe should be null after disabling", unsafeField.get(null));

            // 2. Enable unsafe usage and verify consistency between the flag and the instance
            ClassUtilities.setUseUnsafe(true);
            boolean flag = (boolean) useUnsafeField.get(null);
            Object unsafeInstance = unsafeField.get(null);

            if (unsafeInstance != null) {
                // Unsafe was created successfully – the flag must be true
                assertTrue("useUnsafe must be true when unsafe instance is available", flag);
            } else {
                // Creation failed – the implementation should have reset the flag to false
                assertFalse("useUnsafe must be false when unsafe instance could not be created", flag);
            }
        } finally {
            // Restore original state to avoid side‑effects for other tests
            useUnsafeField.set(null, originalUseUnsafe);
            unsafeField.set(null, originalUnsafe);
        }
    }
}
