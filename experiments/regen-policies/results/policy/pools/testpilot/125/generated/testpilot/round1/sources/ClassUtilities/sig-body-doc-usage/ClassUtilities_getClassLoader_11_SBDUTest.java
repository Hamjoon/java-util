package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.net.URL;
import java.net.URLClassLoader;

/**
 * Tests for {@link ClassUtilities#getClassLoader(Class)}.
 */
public class ClassUtilities_getClassLoader_11_SBDUTest {

    @Test
    public void testGetClassLoader() {
        // Preserve the original context class loader so we can restore it later.
        ClassLoader originalContext = Thread.currentThread().getContextClassLoader();

        try {
            // -----------------------------------------------------------------
            // 1. Verify that a null anchor class results in IllegalArgumentException.
            // -----------------------------------------------------------------
            try {
                ClassUtilities.getClassLoader(null);
                fail("Expected IllegalArgumentException for null anchor class");
            } catch (IllegalArgumentException e) {
                // expected – message is not part of the contract, just ensure the type.
                assertEquals("Anchor class cannot be null", e.getMessage());
            }

            // -----------------------------------------------------------------
            // 2. When a non‑null context class loader is present, it should be returned.
            // -----------------------------------------------------------------
            // Create a simple custom class loader (no URLs needed – just a subclass).
            ClassLoader customLoader = new URLClassLoader(new URL[0], null);
            Thread.currentThread().setContextClassLoader(customLoader);

            ClassLoader result = ClassUtilities.getClassLoader(ClassUtilities_getClassLoader_11_SBDUTest.class);
            assertSame("Should return the thread‑context class loader when it is set", customLoader, result);

            // -----------------------------------------------------------------
            // 3. When the context class loader is null, the method should fall back
            //    to the anchor class's own class loader.
            // -----------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(null);
            ClassLoader anchorLoader = ClassUtilities_getClassLoader_11_SBDUTest.class.getClassLoader();
            ClassLoader fallbackResult = ClassUtilities.getClassLoader(ClassUtilities_getClassLoader_11_SBDUTest.class);
            assertSame("Should fall back to the anchor class's loader when context loader is null",
                       anchorLoader, fallbackResult);

        } finally {
            // Restore the original context class loader to avoid side effects on other tests.
            Thread.currentThread().setContextClassLoader(originalContext);
        }
    }
}
