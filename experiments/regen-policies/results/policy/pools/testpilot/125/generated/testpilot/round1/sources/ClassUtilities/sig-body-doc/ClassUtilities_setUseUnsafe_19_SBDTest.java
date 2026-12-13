package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ClassUtilities_setUseUnsafe_19_SBDTest {

    @Test
    public void testSetUseUnsafe() throws Exception {
        // Access the private static fields that control the unsafe behaviour
        Field useUnsafeField = ClassUtilities.class.getDeclaredField("useUnsafe");
        useUnsafeField.setAccessible(true);
        Field unsafeField = ClassUtilities.class.getDeclaredField("unsafe");
        unsafeField.setAccessible(true);

        // Ensure a clean start: turn unsafe off and verify the state
        ClassUtilities.setUseUnsafe(false);
        assertFalse("useUnsafe should be false after disabling", useUnsafeField.getBoolean(null));
        assertNull("unsafe should be null when disabled", unsafeField.get(null));

        // Turn unsafe on and verify the resulting state
        ClassUtilities.setUseUnsafe(true);
        boolean useUnsafe = useUnsafeField.getBoolean(null);
        Object unsafeInstance = unsafeField.get(null);

        // The contract: if useUnsafe is true then an unsafe instance must have been created,
        // otherwise useUnsafe must be false and the unsafe instance must be null.
        if (useUnsafe) {
            assertNotNull("unsafe instance should be non‑null when useUnsafe is true", unsafeInstance);
        } else {
            assertNull("unsafe instance must be null when useUnsafe is false", unsafeInstance);
        }
    }
}
