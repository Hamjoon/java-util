package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import java.net.URL;
import java.net.URLClassLoader;

import static org.junit.Assert.*;

public class ClassUtilities_getClassLoader_11_SBTest {

    @Test
    public void testGetClassLoader() {
        // Save the original context class loader so we can restore it after the test
        ClassLoader originalContextCl = Thread.currentThread().getContextClassLoader();

        try {
            // -----------------------------------------------------------------
            // Scenario 1: a non‑null thread‑context ClassLoader should be returned
            // -----------------------------------------------------------------
            URLClassLoader customCl = new URLClassLoader(new URL[0], null);
            Thread.currentThread().setContextClassLoader(customCl);

            ClassLoader result1 = ClassUtilities.getClassLoader(ClassUtilities_getClassLoader_11_SBTest.class);
            assertSame("When a thread‑context ClassLoader is present it must be returned",
                    customCl, result1);

            // -----------------------------------------------------------------
            // Scenario 2: a null thread‑context ClassLoader forces fallback to the
            //               anchor class's own ClassLoader
            // -----------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(null);

            ClassLoader expectedFallback = ClassUtilities_getClassLoader_11_SBTest.class.getClassLoader();
            ClassLoader result2 = ClassUtilities.getClassLoader(ClassUtilities_getClassLoader_11_SBTest.class);
            assertSame("When the thread‑context ClassLoader is null the anchor class's ClassLoader must be returned",
                    expectedFallback, result2);

        } finally {
            // Restore the original context ClassLoader to avoid side‑effects on other tests
            Thread.currentThread().setContextClassLoader(originalContextCl);
        }
    }
}
