package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.URL;
import java.net.URLClassLoader;

/**
 * Tests for {@link ClassUtilities#getClassLoader(Class)}.
 */
public class ClassUtilities_getClassLoader_12_SBDUTest {

    @Test
    public void testGetClassLoader() {
        // --------------------------------------------------------------------
        // 1) Normal case – the thread context ClassLoader should be returned.
        // --------------------------------------------------------------------
        ClassLoader originalContext = Thread.currentThread().getContextClassLoader();
        URLClassLoader customLoader = new URLClassLoader(new URL[0], originalContext);
        try {
            Thread.currentThread().setContextClassLoader(customLoader);
            ClassLoader result = ClassUtilities.getClassLoader(ClassUtilities_getClassLoader_12_SBDUTest.class);
            assertSame("When a context ClassLoader is present it must be returned", customLoader, result);
        } finally {
            // Restore original context loader to avoid side‑effects for other tests.
            Thread.currentThread().setContextClassLoader(originalContext);
        }

        // --------------------------------------------------------------------
        // 2) Fallback case – no context loader, anchor class loaded by bootstrap.
        //    Expect the system ClassLoader (the constant used as last resort).
        // --------------------------------------------------------------------
        Thread.currentThread().setContextClassLoader(null);
        ClassLoader fallback = ClassUtilities.getClassLoader(String.class);
        assertNotNull("Fallback ClassLoader must not be null", fallback);
        assertSame("When no context loader and anchor's loader is null, system loader is used",
                ClassLoader.getSystemClassLoader(), fallback);

        // --------------------------------------------------------------------
        // 3) Illegal argument – null anchor class should throw IAE.
        // --------------------------------------------------------------------
        try {
            ClassUtilities.getClassLoader(null);
            fail("Calling getClassLoader(null) must throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected path
        } finally {
            // Ensure the context loader is restored for any subsequent tests.
            Thread.currentThread().setContextClassLoader(originalContext);
        }
    }
}
