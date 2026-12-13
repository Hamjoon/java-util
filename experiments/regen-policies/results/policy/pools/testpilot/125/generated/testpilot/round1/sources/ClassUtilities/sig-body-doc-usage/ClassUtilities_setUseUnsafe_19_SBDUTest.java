package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ClassUtilities_setUseUnsafe_19_SBDUTest {

    @Test
    public void testSetUseUnsafe() throws Exception {
        // Preserve original state so we can restore it after the test
        Field useUnsafeField = ClassUtilities.class.getDeclaredField("useUnsafe");
        useUnsafeField.setAccessible(true);
        boolean originalUseUnsafe = (boolean) useUnsafeField.get(null);

        Field unsafeField = null;
        try {
            unsafeField = ClassUtilities.class.getDeclaredField("unsafe");
            unsafeField.setAccessible(true);
        } catch (NoSuchFieldException ignored) {
            // Some versions of ClassUtilities may not expose an 'unsafe' field; that's fine.
        }

        try {
            // Ensure we start from a known state (disable unsafe)
            ClassUtilities.setUseUnsafe(false);
            assertFalse("useUnsafe should be false after disabling", (boolean) useUnsafeField.get(null));
            if (unsafeField != null) {
                assertNull("unsafe should be null when disabled", unsafeField.get(null));
            }

            // Enable unsafe and verify the flag is set and unsafe instance is created
            ClassUtilities.setUseUnsafe(true);
            assertTrue("useUnsafe should be true after enabling", (boolean) useUnsafeField.get(null));
            if (unsafeField != null) {
                assertNotNull("unsafe should be non‑null when enabled", unsafeField.get(null));
            }

            // Disable again and verify cleanup
            ClassUtilities.setUseUnsafe(false);
            assertFalse("useUnsafe should be false after second disabling", (boolean) useUnsafeField.get(null));
            if (unsafeField != null) {
                // The implementation may keep the unsafe instance; we only assert the flag.
                // If the field is cleared by the implementation, it will be null.
                // No assertion needed here.
            }
        } finally {
            // Restore original state to avoid side‑effects for other tests
            ClassUtilities.setUseUnsafe(originalUseUnsafe);
        }
    }
}
