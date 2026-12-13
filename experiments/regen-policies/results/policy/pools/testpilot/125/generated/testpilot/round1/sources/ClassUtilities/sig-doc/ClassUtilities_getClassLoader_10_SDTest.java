package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link ClassUtilities#getClassLoader()}.
 */
public class ClassUtilities_getClassLoader_10_SDTest {

    @Test
    public void testGetClassLoader() {
        // Preserve the original context class loader so we can restore it after the test.
        ClassLoader originalContextLoader = Thread.currentThread().getContextClassLoader();

        // Create a distinct class loader instance to use as a test double.
        ClassLoader customLoader = new ClassLoader() {
            // No additional behavior needed; the identity is sufficient for the test.
        };

        try {
            // -----------------------------------------------------------------
            // Scenario 1: The thread context class loader is set.
            // -----------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(customLoader);
            ClassLoader result = ClassUtilities.getClassLoader();
            // The utility should return the thread‑context loader when it is non‑null.
            assertSame("When a thread context ClassLoader is present, getClassLoader() should return it.",
                    customLoader, result);

            // -----------------------------------------------------------------
            // Scenario 2: The thread context class loader is cleared (null).
            // -----------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(null);
            result = ClassUtilities.getClassLoader();
            // The utility should fall back to its own class loader.
            ClassLoader expectedFallback = ClassUtilities.class.getClassLoader();
            assertSame("When the thread context ClassLoader is null, getClassLoader() should fall back to the ClassUtilities class loader.",
                    expectedFallback, result);
        } finally {
            // Restore the original context class loader to avoid side‑effects for other tests.
            Thread.currentThread().setContextClassLoader(originalContextLoader);
        }
    }
}
