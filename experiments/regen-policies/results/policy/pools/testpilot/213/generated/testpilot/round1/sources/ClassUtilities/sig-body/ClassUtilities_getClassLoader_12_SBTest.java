package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.URL;
import java.net.URLClassLoader;

public class ClassUtilities_getClassLoader_12_SBTest {

    @Test
    public void testGetClassLoader() throws Exception {
        // 1. Verify that a null anchor class throws IllegalArgumentException
        try {
            ClassUtilities.getClassLoader(null);
            fail("Expected IllegalArgumentException for null anchor class");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // Preserve original context class loader
        ClassLoader originalContext = Thread.currentThread().getContextClassLoader();

        // 2. When a context class loader is present, it should be returned
        URLClassLoader customLoader = new URLClassLoader(new URL[0], null);
        Thread.currentThread().setContextClassLoader(customLoader);
        ClassLoader result = ClassUtilities.getClassLoader(ClassUtilities_getClassLoader_12_SBTest.class);
        assertSame("Should return the thread context class loader when it is non‑null", customLoader, result);

        // 3. When the context class loader is null, the method should fall back to the anchor class loader
        Thread.currentThread().setContextClassLoader(null);
        // For a regular user class the anchor class loader is the same as the system loader
        ClassLoader anchorLoader = ClassUtilities_getClassLoader_12_SBTest.class.getClassLoader();
        result = ClassUtilities.getClassLoader(ClassUtilities_getClassLoader_12_SBTest.class);
        assertSame("Should return the anchor class loader when context loader is null", anchorLoader, result);

        // 4. When both context and anchor class loaders are null (bootstrap class), it should return SYSTEM_LOADER
        // java.lang.Object is loaded by the bootstrap class loader (null)
        result = ClassUtilities.getClassLoader(Object.class);
        ClassLoader systemLoader = ClassLoader.getSystemClassLoader();
        assertSame("Should return the system loader as the last resort", systemLoader, result);

        // Restore original context class loader
        Thread.currentThread().setContextClassLoader(originalContext);
    }
}
