package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import java.net.URL;
import java.net.URLClassLoader;

import static org.junit.Assert.*;

public class ClassUtilities_getClassLoader_11_STest {

    @Test
    public void testGetClassLoader() throws Exception {
        // Preserve the original context class loader so we can restore it after the test.
        ClassLoader originalContextLoader = Thread.currentThread().getContextClassLoader();

        try {
            // -----------------------------------------------------------------
            // 1. When a thread context class loader is set, getClassLoader() should
            //    return that loader.
            // -----------------------------------------------------------------
            ClassLoader customLoader = new URLClassLoader(new URL[0], null);
            Thread.currentThread().setContextClassLoader(customLoader);

            ClassLoader fromUtility = ClassUtilities.getClassLoader();
            assertNotNull("ClassUtilities.getClassLoader() must not return null when a context loader is present", fromUtility);
            assertSame("Should return the thread context class loader when it is set", customLoader, fromUtility);

            // -----------------------------------------------------------------
            // 2. When the thread context class loader is null, getClassLoader()
            //    should fall back to the class loader that loaded ClassUtilities.
            // -----------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(null);

            ClassLoader fallbackLoader = ClassUtilities.getClassLoader();
            assertNotNull("Fallback class loader must not be null", fallbackLoader);
            assertSame("Should fall back to ClassUtilities' own class loader when context loader is null",
                    ClassUtilities.class.getClassLoader(), fallbackLoader);
        } finally {
            // Restore the original context class loader to avoid side‑effects for other tests.
            Thread.currentThread().setContextClassLoader(originalContextLoader);
        }
    }
}
