package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link ClassUtilities#setUseUnsafe(boolean)}.
 */
public class ClassUtilities_setUseUnsafe_19_STest {

    @Test
    public void testSetUseUnsafe() throws Exception {
        // Obtain the private static field that holds the unsafe flag.
        Field unsafeField = ClassUtilities.class.getDeclaredField("useUnsafe");
        unsafeField.setAccessible(true);

        // Preserve the original value so we can restore it after the test.
        boolean original = (boolean) unsafeField.get(null);

        try {
            // Ensure the flag can be switched on.
            ClassUtilities.setUseUnsafe(true);
            assertTrue("useUnsafe should be true after setUseUnsafe(true)", (boolean) unsafeField.get(null));

            // Ensure the flag can be switched off.
            ClassUtilities.setUseUnsafe(false);
            assertFalse("useUnsafe should be false after setUseUnsafe(false)", (boolean) unsafeField.get(null));
        } finally {
            // Restore the original state to avoid side‑effects for other tests.
            ClassUtilities.setUseUnsafe(original);
            // Verify restoration succeeded.
            assertEquals("useUnsafe should be restored to its original value", original, (boolean) unsafeField.get(null));
        }
    }
}
