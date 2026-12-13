package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassLoader_11_SBDTest {

    @Test
    public void testGetClassLoader() {
        // Preserve original context class loader
        ClassLoader original = Thread.currentThread().getContextClassLoader();

        // -----------------------------------------------------------------
        // 1. Verify that a null anchor class throws IllegalArgumentException
        // -----------------------------------------------------------------
        try {
            ClassUtilities.getClassLoader(null);
            fail("Expected IllegalArgumentException for null anchor class");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // -----------------------------------------------------------------
        // 2. When a context class loader is present it should be returned
        // -----------------------------------------------------------------
        ClassLoader customLoader = new ClassLoader() { };
        Thread.currentThread().setContextClassLoader(customLoader);
        try {
            ClassLoader result = ClassUtilities.getClassLoader(ClassUtilities_getClassLoader_11_SBDTest.class);
            assertSame("Should return the thread context class loader", customLoader, result);
        } finally {
            // Reset to null for the next scenario
            Thread.currentThread().setContextClassLoader(null);
        }

        // -----------------------------------------------------------------
        // 3. With no context class loader, the anchor class's loader should be used
        // -----------------------------------------------------------------
        ClassLoader anchorLoader = ClassUtilities_getClassLoader_11_SBDTest.class.getClassLoader();
        ClassLoader result = ClassUtilities.getClassLoader(ClassUtilities_getClassLoader_11_SBDTest.class);
        assertSame("Should fall back to the anchor class's class loader", anchorLoader, result);

        // -----------------------------------------------------------------
        // 4. Clean up – restore original context class loader
        // -----------------------------------------------------------------
        Thread.currentThread().setContextClassLoader(original);
    }
}
