package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link ClassUtilities#setUseUnsafe(boolean)}.
 * The test verifies that the internal static flag controlling unsafe
 * instantiation is correctly updated when the method is invoked.
 */
public class ClassUtilities_setUseUnsafe_19_SUTest {

    @Test
    public void testSetUseUnsafe() throws Exception {
        // Obtain the private static field that stores the unsafe flag.
        Field unsafeFlag = ClassUtilities.class.getDeclaredField("useUnsafe");
        unsafeFlag.setAccessible(true);

        // Ensure a known starting state (reset to false).
        ClassUtilities.setUseUnsafe(false);
        assertFalse("Flag should be false after resetting", unsafeFlag.getBoolean(null));

        // Enable unsafe mode and verify the flag changes to true.
        ClassUtilities.setUseUnsafe(true);
        assertTrue("Flag should be true after enabling unsafe mode", unsafeFlag.getBoolean(null));

        // Disable unsafe mode again and verify the flag returns to false.
        ClassUtilities.setUseUnsafe(false);
        assertFalse("Flag should be false after disabling unsafe mode", unsafeFlag.getBoolean(null));
    }
}
