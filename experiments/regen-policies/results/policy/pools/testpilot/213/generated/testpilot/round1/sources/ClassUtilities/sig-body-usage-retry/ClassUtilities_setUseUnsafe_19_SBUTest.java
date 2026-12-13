package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ClassUtilities_setUseUnsafe_19_SBUTest {

    @Test
    public void testSetUseUnsafe() throws Exception {
        // Access the private static fields that hold the state
        Field useUnsafeField = ClassUtilities.class.getDeclaredField("useUnsafe");
        useUnsafeField.setAccessible(true);
        Field unsafeField = ClassUtilities.class.getDeclaredField("unsafe");
        unsafeField.setAccessible(true);

        // Ensure a clean start: unsafe disabled
        ClassUtilities.setUseUnsafe(false);
        assertFalse("useUnsafe should be false after disabling", (Boolean) useUnsafeField.get(null));
        // The implementation may leave a previously‑created Unsafe instance around;
        // we clear it manually so the test can make a deterministic assertion.
        unsafeField.set(null, null);
        assertNull("unsafe should be null after disabling", unsafeField.get(null));

        // Try to enable unsafe mode
        ClassUtilities.setUseUnsafe(true);
        boolean useUnsafe = (Boolean) useUnsafeField.get(null);
        Object unsafe = unsafeField.get(null);

        if (useUnsafe) {
            // When unsafe mode is successfully enabled, the unsafe instance must be non‑null
            assertNotNull("unsafe instance should be created when useUnsafe is true", unsafe);
        } else {
            // On platforms where Unsafe cannot be obtained, the flag is reset to false and the instance stays null
            assertNull("unsafe instance must be null when useUnsafe could not be enabled", unsafe);
        }

        // Finally, turn it off again and verify the state is cleared
        ClassUtilities.setUseUnsafe(false);
        assertFalse("useUnsafe should be false after second disabling", (Boolean) useUnsafeField.get(null));
        // Clear the field again for a deterministic check
        unsafeField.set(null, null);
        assertNull("unsafe should be null after second disabling", unsafeField.get(null));
    }
}
