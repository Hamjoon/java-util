package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ClassUtilities#getClassLoader()}.
 */
public class ClassUtilities_getClassLoader_10_SDTest {

    @Test
    public void testGetClassLoader() {
        // Preserve the original context class loader so we can restore it after the test.
        ClassLoader original = Thread.currentThread().getContextClassLoader();

        // Create a mock ClassLoader and install it as the thread context loader.
        ClassLoader mockLoader = Mockito.mock(ClassLoader.class);
        Thread.currentThread().setContextClassLoader(mockLoader);
        try {
            // Invoke the method under test.
            ClassLoader result = ClassUtilities.getClassLoader();

            // The method should return the thread‑context ClassLoader when one is present.
            assertSame("ClassUtilities.getClassLoader() should return the thread‑context ClassLoader",
                       mockLoader, result);
        } finally {
            // Restore the original context loader to avoid side effects for other tests.
            Thread.currentThread().setContextClassLoader(original);
        }

        // Additional sanity check: when no explicit context loader is set (i.e., null),
        // the method should fall back to a non‑null loader (typically the ClassUtilities class loader).
        Thread.currentThread().setContextClassLoader(null);
        try {
            ClassLoader fallback = ClassUtilities.getClassLoader();
            assertNotNull("Fallback ClassLoader must not be null", fallback);
            // The fallback loader should be able to load a known class (e.g., this test class itself).
            assertTrue("Fallback ClassLoader should be able to load ClassUtilities_getClassLoader_10_SDTest",
                       fallback.loadClass(this.getClass().getName()) != null);
        } catch (ClassNotFoundException e) {
            fail("Fallback ClassLoader could not load the test class: " + e);
        } finally {
            // Restore original loader again.
            Thread.currentThread().setContextClassLoader(original);
        }
    }
}
