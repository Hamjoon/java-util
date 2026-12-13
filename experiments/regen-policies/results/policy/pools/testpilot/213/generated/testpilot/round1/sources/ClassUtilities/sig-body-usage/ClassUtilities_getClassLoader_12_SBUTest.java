package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassLoader_12_SBUTest {

    @Test
    public void testGetClassLoader() {
        // 1. Verify that a null anchor class throws IllegalArgumentException
        try {
            ClassUtilities.getClassLoader((Class<?>) null);
            fail("Expected IllegalArgumentException for null anchor class");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // 2. Verify the loader selection order when OSGi and context loaders are absent.
        // Save the original context class loader so we can restore it later.
        ClassLoader originalContext = Thread.currentThread().getContextClassLoader();
        try {
            // Remove the context class loader to force the method to fall back to the anchor class loader.
            Thread.currentThread().setContextClassLoader(null);

            // Use this test class as the anchor; its class loader should be returned.
            ClassLoader loader = ClassUtilities.getClassLoader(ClassUtilities_getClassLoader_12_SBUTest.class);

            assertNotNull("Class loader should not be null", loader);
            assertEquals("Should return the anchor class's loader when no OSGi or context loader is present",
                    ClassUtilities_getClassLoader_12_SBUTest.class.getClassLoader(),
                    loader);
        } finally {
            // Restore the original context class loader to avoid side‑effects on other tests.
            Thread.currentThread().setContextClassLoader(originalContext);
        }
    }
}
