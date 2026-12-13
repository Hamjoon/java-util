package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.net.URL;
import java.net.URLClassLoader;

/**
 * Tests for {@link ClassUtilities#getClassLoader()}.
 */
public class ClassUtilities_getClassLoader_11_SDTest {

    @Test
    public void testGetClassLoader() {
        // Preserve the original context class loader so we can restore it after the test.
        ClassLoader original = Thread.currentThread().getContextClassLoader();

        try {
            // -----------------------------------------------------------------
            // 1. When a thread context class loader is present, the method should
            //    return it unchanged.
            // -----------------------------------------------------------------
            ClassLoader custom = new URLClassLoader(new URL[0], null);
            Thread.currentThread().setContextClassLoader(custom);

            ClassLoader result = ClassUtilities.getClassLoader();
            assertSame("Should return the thread context class loader when it is set", custom, result);

            // -----------------------------------------------------------------
            // 2. When the thread context class loader is null, the method should
            //    fall back to a non‑null loader (either the class's own loader or
            //    the system class loader).
            // -----------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(null);

            ClassLoader fallback = ClassUtilities.getClassLoader();
            assertNotNull("Fallback class loader must not be null", fallback);

            ClassLoader classLoader = ClassUtilities.class.getClassLoader();
            ClassLoader systemLoader = ClassLoader.getSystemClassLoader();

            assertThat("Fallback should be either the class's loader or the system loader",
                    fallback, Matchers.anyOf(Matchers.is(classLoader), Matchers.is(systemLoader)));
        } finally {
            // Restore the original context class loader regardless of test outcome.
            Thread.currentThread().setContextClassLoader(original);
        }
    }
}
