package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ClassUtilities_setUseUnsafe_19_SDUTest {

    @Test
    public void testSetUseUnsafe() throws Exception {
        // Access the private static field that stores the unsafe flag.
        Field unsafeField = ClassUtilities.class.getDeclaredField("useUnsafe");
        unsafeField.setAccessible(true);

        // Remember the original value so we can restore it after the test.
        boolean original = (boolean) unsafeField.get(null);

        try {
            // Flip the flag using the public API.
            ClassUtilities.setUseUnsafe(!original);

            // Verify that the internal flag has been updated accordingly.
            boolean afterSet = (boolean) unsafeField.get(null);
            assertEquals("The unsafe flag should be flipped by setUseUnsafe()", !original, afterSet);

            // Flip it back to the original state and verify again.
            ClassUtilities.setUseUnsafe(original);
            boolean restored = (boolean) unsafeField.get(null);
            assertEquals("The unsafe flag should be restored to its original value", original, restored);
        } finally {
            // Ensure the original state is restored even if the test fails.
            ClassUtilities.setUseUnsafe(original);
        }
    }
}
