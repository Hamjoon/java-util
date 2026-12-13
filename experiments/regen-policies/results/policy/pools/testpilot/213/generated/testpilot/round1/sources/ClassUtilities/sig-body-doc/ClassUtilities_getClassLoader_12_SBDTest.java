package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.URL;
import java.net.URLClassLoader;

/**
 * Tests for {@link ClassUtilities#getClassLoader(Class)}.
 */
public class ClassUtilities_getClassLoader_12_SBDTest {

    @Test
    public void testGetClassLoader() {
        // 1. Null argument must throw IllegalArgumentException
        try {
            ClassUtilities.getClassLoader(null);
            fail("Expected IllegalArgumentException for null anchor class");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // Preserve original context class loader
        ClassLoader originalContext = Thread.currentThread().getContextClassLoader();

        try {
            // -----------------------------------------------------------------
            // 2. When a context class loader is present it should be returned,
            //    regardless of the anchor class's own loader.
            // -----------------------------------------------------------------
            URLClassLoader customContext = new URLClassLoader(new URL[0], null);
            Thread.currentThread().setContextClassLoader(customContext);

            ClassLoader result = ClassUtilities.getClassLoader(ClassUtilities.class);
            assertSame("Should return the thread context class loader", customContext, result);

            // -----------------------------------------------------------------
            // 3. When the context class loader is null, the method should fall back
            //    to the anchor class's loader.
            // -----------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(null);
            ClassLoader anchorLoader = ClassUtilities.class.getClassLoader(); // normally not null
            result = ClassUtilities.getClassLoader(ClassUtilities.class);
            assertSame("Should return the anchor class's loader when context is null", anchorLoader, result);

            // -----------------------------------------------------------------
            // 4. When both the context loader and the anchor class loader are null
            //    (e.g., a bootstrap class like java.lang.String), the method must
            //    return the system class loader as the last resort.
            // -----------------------------------------------------------------
            // Ensure context is still null
            Thread.currentThread().setContextClassLoader(null);
            result = ClassUtilities.getClassLoader(String.class);
            assertNotNull("Result must never be null", result);
            // The system loader is the expected fallback for bootstrap classes
            assertSame("Should fall back to the system class loader", ClassLoader.getSystemClassLoader(), result);
        } finally {
            // Restore original context class loader to avoid side‑effects for other tests
            Thread.currentThread().setContextClassLoader(originalContext);
        }
    }
}
