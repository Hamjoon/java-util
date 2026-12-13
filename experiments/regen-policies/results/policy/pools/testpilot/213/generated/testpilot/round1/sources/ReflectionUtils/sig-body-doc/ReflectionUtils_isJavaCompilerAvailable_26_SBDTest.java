package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReflectionUtils_isJavaCompilerAvailable_26_SBDTest {

    @Test
    public void testIsJavaCompilerAvailable() {
        // Preserve any existing value of the system property so we can restore it later.
        String original = System.getProperty("java.util.force.jre");
        try {
            // 1. Ensure the property is not set and capture the “natural” result.
            System.clearProperty("java.util.force.jre");
            boolean naturalResult = ReflectionUtils.isJavaCompilerAvailable();

            // 2. Force the JRE mode via the system property and verify the method returns false.
            System.setProperty("java.util.force.jre", "true");
            boolean forcedResult = ReflectionUtils.isJavaCompilerAvailable();
            assertFalse("When java.util.force.jre is true, isJavaCompilerAvailable() must return false", forcedResult);

            // 3. Remove the forcing property again and verify the result matches the original natural result.
            System.clearProperty("java.util.force.jre");
            boolean afterClearResult = ReflectionUtils.isJavaCompilerAvailable();
            assertEquals("After clearing java.util.force.jre, result should match the natural result", naturalResult, afterClearResult);
        } finally {
            // Restore the original property value (or clear it if it was not set).
            if (original != null) {
                System.setProperty("java.util.force.jre", original);
            } else {
                System.clearProperty("java.util.force.jre");
            }
        }
    }
}
