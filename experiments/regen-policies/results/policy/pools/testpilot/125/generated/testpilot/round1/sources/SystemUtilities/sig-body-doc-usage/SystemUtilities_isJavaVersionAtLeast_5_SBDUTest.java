package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SystemUtilities_isJavaVersionAtLeast_5_SBDUTest {

    @Test
    public void testIsJavaVersionAtLeast() throws Exception {
        // Access the private static field that holds the Java version string.
        Field javaVersionField = SystemUtilities.class.getDeclaredField("JAVA_VERSION");
        javaVersionField.setAccessible(true);

        // Test data: {javaVersionString, major, minor, expectedResult}
        Object[][] testCases = {
                {"11.0.2", 11, 0, true},
                {"11.0.2", 12, 0, false},
                {"1.8.0_231", 1, 8, true},
                {"1.8.0_231", 1, 9, false},
                {"17", 17, 0, true},
                {"17", 16, 5, true},
                {"17", 18, 0, false}
        };

        for (Object[] tc : testCases) {
            String versionString = (String) tc[0];
            int major = (int) tc[1];
            int minor = (int) tc[2];
            boolean expected = (boolean) tc[3];

            // Set the static JAVA_VERSION field to the desired test value.
            javaVersionField.set(null, versionString);

            // Invoke the method under test.
            boolean actual = SystemUtilities.isJavaVersionAtLeast(major, minor);

            // Verify the result.
            assertEquals(
                    String.format("Failed for JAVA_VERSION='%s' with target %d.%d", versionString, major, minor),
                    expected,
                    actual);
        }
    }
}
