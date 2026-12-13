package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.net.URL;
import java.net.URLClassLoader;

/**
 * Tests for {@link ClassUtilities#getClassLoader(Class)}.
 */
public class ClassUtilities_getClassLoader_11_SBDTest {

    @Test
    public void testGetClassLoader() {
        // Preserve the original context class loader so we can restore it after the test.
        ClassLoader originalContextCl = Thread.currentThread().getContextClassLoader();

        try {
            // -----------------------------------------------------------------
            // 1) When a non‑null context class loader is present it should be
            //    returned, regardless of the anchor class's own loader.
            // -----------------------------------------------------------------
            ClassLoader customCl = new URLClassLoader(new URL[0], null);
            Thread.currentThread().setContextClassLoader(customCl);

            ClassLoader result = ClassUtilities.getClassLoader(ClassUtilities.class);
            assertSame("The method should return the thread‑context ClassLoader when it is non‑null",
                       customCl, result);

            // -----------------------------------------------------------------
            // 2) When the context class loader is null the method should fall back
            //    to the anchor class's loader (which for this test is the system
            //    class loader).
            // -----------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(null);

            ClassLoader expectedFallback = ClassUtilities.class.getClassLoader();
            // In normal JVMs this is the system class loader, but we compare against
            // the actual loader of the anchor class to keep the test robust.
            ClassLoader fallbackResult = ClassUtilities.getClassLoader(ClassUtilities.class);
            assertSame("With a null context ClassLoader the method should return the anchor class's ClassLoader",
                       expectedFallback, fallbackResult);

        } finally {
            // Restore the original context class loader to avoid side effects on other tests.
            Thread.currentThread().setContextClassLoader(originalContextCl);
        }
    }
}
