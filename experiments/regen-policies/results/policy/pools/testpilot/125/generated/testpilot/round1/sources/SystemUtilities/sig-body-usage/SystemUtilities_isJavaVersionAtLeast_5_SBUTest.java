package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Tests for {@link SystemUtilities#isJavaVersionAtLeast(int, int)}.
 * <p>
 * The method relies on the private static {@code JAVA_VERSION} field.  This test
 * uses reflection to inject different version strings and verifies the
 * comparison logic.
 */
public class SystemUtilities_isJavaVersionAtLeast_5_SBUTest {

    @Test
    public void testIsJavaVersionAtLeast() throws Exception {
        // Helper to set the private static final JAVA_VERSION field.
        Field javaVersionField = SystemUtilities.class.getDeclaredField("JAVA_VERSION");
        javaVersionField.setAccessible(true);

        // Remove the final modifier (required for JDK 8+).
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(javaVersionField, javaVersionField.getModifiers() & ~Modifier.FINAL);

        // ---- Test with a modern version (11.0) ----
        javaVersionField.set(null, "11.0.2");
        assertTrue("11.0.2 should be at least 11.0", SystemUtilities.isJavaVersionAtLeast(11, 0));
        assertTrue("11.0.2 should be at least 10.5", SystemUtilities.isJavaVersionAtLeast(10, 5));
        assertFalse("11.0.2 should not be at least 12.0", SystemUtilities.isJavaVersionAtLeast(12, 0));

        // ---- Test with an older version (1.8) ----
        javaVersionField.set(null, "1.8.0_271");
        assertTrue("1.8.0_271 should be at least 1.8", SystemUtilities.isJavaVersionAtLeast(1, 8));
        assertFalse("1.8.0_271 should not be at least 9.0", SystemUtilities.isJavaVersionAtLeast(9, 0));

        // ---- Test edge cases: missing minor component ----
        javaVersionField.set(null, "15");
        assertTrue("15 should be at least 15.0", SystemUtilities.isJavaVersionAtLeast(15, 0));
        assertFalse("15 should not be at least 15.1", SystemUtilities.isJavaVersionAtLeast(15, 1));
    }
}
