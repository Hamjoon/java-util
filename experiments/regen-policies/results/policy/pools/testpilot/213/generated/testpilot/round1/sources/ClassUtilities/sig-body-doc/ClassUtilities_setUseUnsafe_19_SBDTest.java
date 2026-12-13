package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link ClassUtilities#setUseUnsafe(boolean)}.
 */
public class ClassUtilities_setUseUnsafe_19_SBDTest {

    @Test
    public void testSetUseUnsafe() throws Exception {
        // Access the private static fields that control the unsafe behaviour.
        Field useUnsafeField = ClassUtilities.class.getDeclaredField("useUnsafe");
        useUnsafeField.setAccessible(true);
        Field unsafeField = ClassUtilities.class.getDeclaredField("unsafe");
        unsafeField.setAccessible(true);

        // 1. Explicitly turn unsafe off and verify the flag is false and no Unsafe instance exists.
        ClassUtilities.setUseUnsafe(false);
        assertFalse("useUnsafe should be false after disabling", (Boolean) useUnsafeField.get(null));
        assertNull("unsafe should be null when disabled", unsafeField.get(null));

        // 2. Turn unsafe on.  The method may succeed (setting useUnsafe to true and creating an Unsafe instance)
        //    or fail (leaving useUnsafe false and unsafe null).  In either case the method must not throw.
        ClassUtilities.setUseUnsafe(true);
        boolean afterState = (Boolean) useUnsafeField.get(null);
        Object unsafeInstance = unsafeField.get(null);

        // Verify internal consistency: if the flag is true we must have a non‑null Unsafe instance,
        // otherwise both should be false/null.
        if (afterState) {
            assertNotNull("unsafe should be non‑null when useUnsafe is true", unsafeInstance);
        } else {
            assertNull("unsafe should be null when useUnsafe is false", unsafeInstance);
        }
    }
}
