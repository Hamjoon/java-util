package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class SystemUtilities_isJavaVersionAtLeast_5_SUTest {

    @Test
    public void testIsJavaVersionAtLeast() {
        // Obtain the major version of the JDK the tests are running on.
        int currentMajor = SystemUtilities.currentJdkMajorVersion();

        // The current version should be reported as at least itself (with any minor version, 0 is safe).
        assertTrue("Current major version should be considered at least itself",
                SystemUtilities.isJavaVersionAtLeast(currentMajor, 0));

        // A version lower than the current one must also be reported as at least.
        assertTrue("A lower major version should be considered at least",
                SystemUtilities.isJavaVersionAtLeast(currentMajor - 1, 0));

        // A version higher than the current one must NOT be reported as at least.
        assertFalse("A higher major version should not be considered at least",
                SystemUtilities.isJavaVersionAtLeast(currentMajor + 1, 0));
    }
}
