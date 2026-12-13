package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ClassUtilities#getClassLoader(Class)}.
 */
public class ClassUtilities_getClassLoader_11_STest {

    // A simple class that will be loaded by the same class loader as this test class.
    private static class Dummy {}

    @Test
    public void testGetClassLoader() {
        // --------------------------------------------------------------------
        // 1) Anchor class is a user‑defined class (Dummy). The method should
        //    return the class loader that actually loaded Dummy.
        // --------------------------------------------------------------------
        ClassLoader dummyLoader = ClassUtilities.getClassLoader(Dummy.class);
        assertNotNull("Class loader for Dummy should not be null", dummyLoader);
        assertSame("Class loader returned for Dummy must be the same as Dummy's loader",
                Dummy.class.getClassLoader(), dummyLoader);

        // --------------------------------------------------------------------
        // 2) Anchor class is a bootstrap class (java.lang.String). Its
        //    getClassLoader() returns null, so ClassUtilities must fall back
        //    to the thread‑context class loader (or system class loader if the
        //    context loader is null). The result must be non‑null.
        // --------------------------------------------------------------------
        ClassLoader stringLoader = ClassUtilities.getClassLoader(String.class);
        assertNotNull("Class loader for String (bootstrap class) should not be null", stringLoader);

        // The expected fallback is the thread‑context class loader, unless that
        // is null, in which case the system class loader is used.
        ClassLoader expectedFallback = Thread.currentThread().getContextClassLoader();
        if (expectedFallback == null) {
            expectedFallback = ClassLoader.getSystemClassLoader();
        }
        assertSame("Class loader for String should be the thread‑context (or system) loader",
                expectedFallback, stringLoader);
    }
}
