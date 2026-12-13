package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import static org.junit.Assert.*;

public class SystemUtilities_isJavaVersionAtLeast_5_SBDUTest {

    /**
     * Helper that makes the private static final {@code JAVA_VERSION} field mutable for the duration of the test.
     *
     * @param newValue the value to assign to {@code SystemUtilities.JAVA_VERSION}
     * @throws Exception if reflection fails
     */
    private void setJavaVersion(String newValue) throws Exception {
        // Obtain the field that holds the version string.
        Field versionField = SystemUtilities.class.getDeclaredField("JAVA_VERSION");
        versionField.setAccessible(true);

        // Remove the {@code final} modifier so we can change the value.
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(versionField, versionField.getModifiers() & ~Modifier.FINAL);

        // Assign the new value.
        versionField.set(null, newValue);
    }

    @Test
    public void testIsJavaVersionAtLeast() throws Exception {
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

            // Inject the desired version string into SystemUtilities.
            setJavaVersion(versionString);

            // Call the method under test.
            boolean actual = SystemUtilities.isJavaVersionAtLeast(major, minor);

            // Verify the result.
            assertEquals(
                    String.format("Failed for JAVA_VERSION='%s' with target %d.%d", versionString, major, minor),
                    expected,
                    actual);
        }
    }
}
