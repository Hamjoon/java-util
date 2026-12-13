package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.URL;
import java.net.URLClassLoader;
import java.lang.reflect.Field;

/**
 * Tests for {@link ClassUtilities#getClassLoader(Class)}.
 */
public class ClassUtilities_getClassLoader_11_SBUTest {

    @Test
    public void testGetClassLoader() throws Exception {
        // Preserve original context class loader
        ClassLoader originalContext = Thread.currentThread().getContextClassLoader();

        try {
            // -----------------------------------------------------------------
            // 1. Null argument must throw IllegalArgumentException
            // -----------------------------------------------------------------
            try {
                ClassUtilities.getClassLoader(null);
                fail("Expected IllegalArgumentException for null anchor class");
            } catch (IllegalArgumentException e) {
                // expected
            }

            // -----------------------------------------------------------------
            // 2. When a thread context class loader is present it should be returned
            // -----------------------------------------------------------------
            URLClassLoader customLoader = new URLClassLoader(new URL[0], null);
            Thread.currentThread().setContextClassLoader(customLoader);
            ClassLoader result = ClassUtilities.getClassLoader(ClassUtilities_getClassLoader_11_SBUTest.class);
            assertSame("Should return the thread context class loader", customLoader, result);

            // -----------------------------------------------------------------
            // 3. When thread context loader is null, the anchor class's loader is used
            // -----------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(null);
            // Use a user‑defined class (this test class) whose loader is non‑null
            ClassLoader anchorLoader = ClassUtilities_getClassLoader_11_SBUTest.class.getClassLoader();
            result = ClassUtilities.getClassLoader(ClassUtilities_getClassLoader_11_SBUTest.class);
            assertSame("Should fall back to the anchor class's loader", anchorLoader, result);

            // -----------------------------------------------------------------
            // 4. When both thread context and anchor loaders are null, the system loader is returned
            // -----------------------------------------------------------------
            // java.lang.String is loaded by the bootstrap class loader (null)
            Thread.currentThread().setContextClassLoader(null);
            result = ClassUtilities.getClassLoader(String.class);
            // Obtain the private static SYSTEM_LOADER field via reflection
            Field sysField = ClassUtilities.class.getDeclaredField("SYSTEM_LOADER");
            sysField.setAccessible(true);
            ClassLoader systemLoader = (ClassLoader) sysField.get(null);
            assertSame("Should return the system class loader as last resort", systemLoader, result);
        } finally {
            // Restore original context class loader to avoid side effects on other tests
            Thread.currentThread().setContextClassLoader(originalContext);
        }
    }
}
