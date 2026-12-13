package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link ClassUtilities#getClassLoader()}.
 */
public class ClassUtilities_getClassLoader_11_SUTest {

    @Test
    public void testGetClassLoader() {
        // Preserve the original context ClassLoader so we can restore it after the test.
        ClassLoader originalContextLoader = Thread.currentThread().getContextClassLoader();

        // Create a distinct ClassLoader instance to use as a test double.
        ClassLoader testLoader = new ClassLoader(null) {
            // No additional behaviour required; we only need a unique instance.
        };

        try {
            // -----------------------------------------------------------------
            // Scenario 1: a non‑null context ClassLoader should be returned.
            // -----------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(testLoader);
            ClassLoader result = ClassUtilities.getClassLoader();
            assertSame("When a context ClassLoader is set, getClassLoader() must return it",
                    testLoader, result);

            // -----------------------------------------------------------------
            // Scenario 2: a null context ClassLoader should fall back to the
            // ClassUtilities class's own ClassLoader.
            // -----------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(null);
            ClassLoader fallback = ClassUtilities.class.getClassLoader();
            ClassLoader resultFallback = ClassUtilities.getClassLoader();
            assertSame("When the context ClassLoader is null, getClassLoader() must fall back to the ClassUtilities class loader",
                    fallback, resultFallback);
        } finally {
            // Restore the original context ClassLoader to avoid side‑effects on other tests.
            Thread.currentThread().setContextClassLoader(originalContextLoader);
        }
    }
}
