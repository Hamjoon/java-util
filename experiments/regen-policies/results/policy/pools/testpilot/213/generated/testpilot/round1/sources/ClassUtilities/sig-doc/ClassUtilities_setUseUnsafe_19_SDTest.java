package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@code ClassUtilities#setUseUnsafe(boolean)} method.
 * The test verifies that the internal static flag controlling the
 * unsafe instantiation mode is correctly updated.
 */
public class ClassUtilities_setUseUnsafe_19_SDTest {

    @Test
    public void testSetUseUnsafe() throws Exception {
        // Access the private static field that stores the unsafe flag.
        Field unsafeField = ClassUtilities.class.getDeclaredField("useUnsafe");
        unsafeField.setAccessible(true);

        // Preserve the original value so we can restore it after the test.
        boolean original = (boolean) unsafeField.get(null);

        try {
            // Set the flag to false and verify.
            ClassUtilities.setUseUnsafe(false);
            assertFalse("useUnsafe should be false after setUseUnsafe(false)",
                    (boolean) unsafeField.get(null));

            // Set the flag to true and verify.
            ClassUtilities.setUseUnsafe(true);
            assertTrue("useUnsafe should be true after setUseUnsafe(true)",
                    (boolean) unsafeField.get(null));
        } finally {
            // Restore the original state to avoid side‑effects for other tests.
            ClassUtilities.setUseUnsafe(original);
            // Ensure the field reflects the restored value.
            assertEquals("useUnsafe should be restored to its original value",
                    original, (boolean) unsafeField.get(null));
        }
    }
}
