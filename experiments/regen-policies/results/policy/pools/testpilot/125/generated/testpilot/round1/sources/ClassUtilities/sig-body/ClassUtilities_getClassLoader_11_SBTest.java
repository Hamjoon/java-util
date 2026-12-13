package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ClassUtilities_getClassLoader_11_SBTest {

    @Test
    public void testGetClassLoader() throws Exception {
        // Preserve original context class loader
        ClassLoader originalContext = Thread.currentThread().getContextClassLoader();

        try {
            /* -------------------------------------------------
             * 1. Null argument must throw IllegalArgumentException
             * ------------------------------------------------- */
            try {
                ClassUtilities.getClassLoader(null);
                fail("Expected IllegalArgumentException for null anchor class");
            } catch (IllegalArgumentException e) {
                assertEquals("Anchor class cannot be null", e.getMessage());
            }

            /* -------------------------------------------------
             * 2. When a context class loader is present it should be returned
             * ------------------------------------------------- */
            ClassLoader customLoader = new ClassLoader() {};
            Thread.currentThread().setContextClassLoader(customLoader);
            ClassLoader fromContext = ClassUtilities.getClassLoader(ClassUtilities_getClassLoader_11_SBTest.class);
            assertSame("Should return the thread context class loader", customLoader, fromContext);

            /* -------------------------------------------------
             * 3. When context class loader is null, the anchor class loader should be returned
             * ------------------------------------------------- */
            Thread.currentThread().setContextClassLoader(null);
            ClassLoader anchorLoader = ClassUtilities_getClassLoader_11_SBTest.class.getClassLoader();
            ClassLoader fromAnchor = ClassUtilities.getClassLoader(ClassUtilities_getClassLoader_11_SBTest.class);
            assertSame("Should return the anchor class's class loader", anchorLoader, fromAnchor);

            /* -------------------------------------------------
             * 4. When both context and anchor class loaders are null (bootstrap class),
             *    the fallback SYSTEM_LOADER should be returned.
             * ------------------------------------------------- */
            Thread.currentThread().setContextClassLoader(null);
            ClassLoader resultForBootstrap = ClassUtilities.getClassLoader(Object.class); // Object is loaded by bootstrap (null loader)

            // Access the private static SYSTEM_LOADER field via reflection
            Field sysField = ClassUtilities.class.getDeclaredField("SYSTEM_LOADER");
            sysField.setAccessible(true);
            ClassLoader systemLoader = (ClassLoader) sysField.get(null);

            assertSame("Should fall back to SYSTEM_LOADER when no other loader is available",
                    systemLoader, resultForBootstrap);
        } finally {
            // Restore original context class loader to avoid side‑effects on other tests
            Thread.currentThread().setContextClassLoader(originalContext);
        }
    }
}
