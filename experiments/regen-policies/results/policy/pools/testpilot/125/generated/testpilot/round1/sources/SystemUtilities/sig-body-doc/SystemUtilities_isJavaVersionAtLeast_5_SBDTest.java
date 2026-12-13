package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

public class SystemUtilities_isJavaVersionAtLeast_5_SBDTest {

    @Test
    public void testIsJavaVersionAtLeast() throws Exception {
        // Simulate Java 1.8
        setJavaVersion("1.8.0_231");
        assertTrue("1.8 should be at least 1.7", SystemUtilities.isJavaVersionAtLeast(1, 7));
        assertTrue("1.8 should be at least 1.8", SystemUtilities.isJavaVersionAtLeast(1, 8));
        assertFalse("1.8 should NOT be at least 1.9", SystemUtilities.isJavaVersionAtLeast(1, 9));
        assertFalse("1.8 should NOT be at least 2.0", SystemUtilities.isJavaVersionAtLeast(2, 0));

        // Simulate Java 11
        setJavaVersion("11.0.2");
        assertTrue("11.0 should be at least 11.0", SystemUtilities.isJavaVersionAtLeast(11, 0));
        assertTrue("11.0 should be at least 10.5", SystemUtilities.isJavaVersionAtLeast(10, 5));
        assertFalse("11.0 should NOT be at least 12.0", SystemUtilities.isJavaVersionAtLeast(12, 0));
    }

    /**
     * Uses reflection to replace the private static final {@code JAVA_VERSION}
     * field inside {@link SystemUtilities} with the supplied value.
     */
    private static void setJavaVersion(String version) throws Exception {
        Field field = SystemUtilities.class.getDeclaredField("JAVA_VERSION");
        field.setAccessible(true);

        // Remove the final modifier if present
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.setInt(field, field.getModifiers() & ~Modifier.FINAL);

        field.set(null, version);
    }
}
