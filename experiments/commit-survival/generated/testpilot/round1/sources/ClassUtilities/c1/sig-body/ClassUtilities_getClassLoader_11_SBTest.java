package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.URL;
import java.net.URLClassLoader;

/**
 * Tests for {@link ClassUtilities#getClassLoader(Class)}.
 * The method should first try an OSGi class loader (which is not present in this test environment),
 * then fall back to the thread's context class loader, then to the anchor class's loader,
 * and finally to the system class loader.
 *
 * This single test verifies the two most common paths:
 *   1. When the thread context class loader is {@code null}, the method returns the anchor class's loader.
 *   2. When the thread context class loader is set, the method returns that loader.
 */
public class ClassUtilities_getClassLoader_11_SBTest {

    @Test
    public void testGetClassLoader() {
        // Preserve the original context class loader so we can restore it after the test.
        ClassLoader originalContextCl = Thread.currentThread().getContextClassLoader();

        try {
            // -----------------------------------------------------------------
            // Scenario 1: No thread‑context class loader → should return the
            //            anchor class's loader.
            // -----------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(null);
            ClassLoader resultWhenNoContext = ClassUtilities.getClassLoader(ClassUtilities.class);
            ClassLoader expectedWhenNoContext = ClassUtilities.class.getClassLoader();
            assertSame("When the thread context class loader is null, the method should fall back to the anchor class's loader",
                       expectedWhenNoContext, resultWhenNoContext);

            // -----------------------------------------------------------------
            // Scenario 2: Thread‑context class loader is set → should be returned.
            // -----------------------------------------------------------------
            // Create a simple, isolated class loader (no parent) to make the
            // identity check unambiguous.
            URLClassLoader customContextCl = new URLClassLoader(new URL[0], null);
            Thread.currentThread().setContextClassLoader(customContextCl);

            ClassLoader resultWithContext = ClassUtilities.getClassLoader(ClassUtilities.class);
            assertSame("When a thread context class loader is present, the method should return it",
                       customContextCl, resultWithContext);
        } finally {
            // Restore the original context class loader to avoid side effects on other tests.
            Thread.currentThread().setContextClassLoader(originalContextCl);
        }
    }
}
