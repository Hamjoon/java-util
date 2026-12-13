package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ClassUtilities_setUseUnsafe_19_SBDUTest {

    @Test
    public void testSetUseUnsafe() throws Exception {
        // Access the private static fields that back the public API
        Field useUnsafeField = ClassUtilities.class.getDeclaredField("useUnsafe");
        useUnsafeField.setAccessible(true);
        Field unsafeField = ClassUtilities.class.getDeclaredField("unsafe");
        unsafeField.setAccessible(true);

        // Ensure a clean start
        ClassUtilities.setUseUnsafe(false);
        assertFalse("useUnsafe should be false after disabling", (Boolean) useUnsafeField.get(null));
        assertNull("unsafe should be null after disabling", unsafeField.get(null));

        // Enable unsafe mode
        ClassUtilities.setUseUnsafe(true);
        boolean useUnsafe = (Boolean) useUnsafeField.get(null);
        Object unsafeInstance = unsafeField.get(null);

        // The internal state must be consistent: if unsafe is non‑null then useUnsafe must be true,
        // otherwise useUnsafe must be false (the implementation may fall back if Unsafe cannot be obtained)
        assertEquals("useUnsafe flag must reflect presence of unsafe instance",
                unsafeInstance != null, useUnsafe);

        // Disable again and verify both fields are cleared
        ClassUtilities.setUseUnsafe(false);
        assertFalse("useUnsafe should be false after second disabling", (Boolean) useUnsafeField.get(null));
        assertNull("unsafe should be null after second disabling", unsafeField.get(null));
    }
}
