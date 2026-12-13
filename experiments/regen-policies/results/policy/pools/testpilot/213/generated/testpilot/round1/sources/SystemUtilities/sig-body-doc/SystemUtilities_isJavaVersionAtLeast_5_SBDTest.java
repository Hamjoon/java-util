package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SystemUtilities_isJavaVersionAtLeast_5_SBDTest {

    @Test
    public void testIsJavaVersionAtLeast() {
        // Obtain the current Java version as the SystemUtilities class does.
        String javaVersion = System.getProperty("java.version");
        String[] parts = javaVersion.split("\\.");
        int currentMajor = Integer.parseInt(parts[0]);
        int currentMinor = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;

        // 1. The method must return true for the exact current version.
        assertTrue("Exact current version should be reported as at least",
                SystemUtilities.isJavaVersionAtLeast(currentMajor, currentMinor));

        // 2. It must also return true for a lower version (major-1, any minor).
        assertTrue("Lower major version should be reported as at least",
                SystemUtilities.isJavaVersionAtLeast(currentMajor - 1, 0));

        // 3. It must return false for a higher major version.
        assertFalse("Higher major version should not be reported as at least",
                SystemUtilities.isJavaVersionAtLeast(currentMajor + 1, 0));

        // 4. For the same major version, a higher minor version should be false.
        //    Guard against overflow when currentMinor is Integer.MAX_VALUE (unlikely).
        int higherMinor = currentMinor + 1;
        assertFalse("Higher minor version with same major should not be reported as at least",
                SystemUtilities.isJavaVersionAtLeast(currentMajor, higherMinor));
    }
}
