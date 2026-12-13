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
        // Preserve the original context class loader so we can restore it later.
        ClassLoader originalContextLoader = Thread.currentThread().getContextClassLoader();

        // Create a simple custom class loader instance.
        ClassLoader customLoader = new ClassLoader(null) {
            // No additional behaviour needed for this test.
        };

        try {
            // -----------------------------------------------------------------
            // Scenario 1: Thread context class loader is set – the utility should
            // return that loader.
            // -----------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(customLoader);
            ClassLoader result = ClassUtilities.getClassLoader();
            assertThat("When a context ClassLoader is present, getClassLoader() should return it",
                    result, Matchers.sameInstance(customLoader));

            // -----------------------------------------------------------------
            // Scenario 2: Thread context class loader is cleared (null) – the
            // utility should fall back to the ClassUtilities class loader.
            // -----------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(null);
            ClassLoader fallback = ClassUtilities.getClassLoader();
            ClassLoader expectedFallback = ClassUtilities.class.getClassLoader();
            assertThat("When the context ClassLoader is null, getClassLoader() should fall back to the ClassUtilities class loader",
                    fallback, Matchers.sameInstance(expectedFallback));

        } finally {
            // Restore the original context class loader to avoid side‑effects on other tests.
            Thread.currentThread().setContextClassLoader(originalContextLoader);
        }
    }
}
