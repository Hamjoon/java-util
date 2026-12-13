package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

public class SystemUtilities_isJavaVersionAtLeast_5_SBUTest {

    @Test
    public void testIsJavaVersionAtLeast() throws Exception {
        // Obtain the private static final field that holds the Java version string.
        Field versionField = SystemUtilities.class.getDeclaredField("JAVA_VERSION");
        versionField.setAccessible(true);

        // Remove the final modifier so we can change the value during the test.
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(versionField, versionField.getModifiers() & ~Modifier.FINAL);

        // Preserve the original value to restore it after the test.
        String originalVersion = (String) versionField.get(null);

        try {
            // ---- Test case 1: modern version "17.0.1" ----
            versionField.set(null, "17.0.1");
            assertTrue("17.0.1 should be at least 17.0", SystemUtilities.isJavaVersionAtLeast(17, 0));
            assertFalse("17.0.1 should not be at least 18.0", SystemUtilities.isJavaVersionAtLeast(18, 0));
            assertFalse("17.0.1 should not be at least 17.1", SystemUtilities.isJavaVersionAtLeast(17, 1));

            // ---- Test case 2: older version "1.8.0_271" ----
            versionField.set(null, "1.8.0_271");
            assertTrue("1.8.0_271 should be at least 1.8", SystemUtilities.isJavaVersionAtLeast(1, 8));
            assertFalse("1.8.0_271 should not be at least 1.9", SystemUtilities.isJavaVersionAtLeast(1, 9));
            assertFalse("1.8.0_271 should not be at least 2.0", SystemUtilities.isJavaVersionAtLeast(2, 0));

            // ---- Test case 3: edge case "11" (no minor part) ----
            versionField.set(null, "11");
            assertTrue("11 should be at least 11.0", SystemUtilities.isJavaVersionAtLeast(11, 0));
            assertFalse("11 should not be at least 11.1", SystemUtilities.isJavaVersionAtLeast(11, 1));
            assertFalse("11 should not be at least 12.0", SystemUtilities.isJavaVersionAtLeast(12, 0));

        } finally {
            // Restore the original Java version string so other tests are not affected.
            versionField.set(null, originalVersion);
        }
    }
}
