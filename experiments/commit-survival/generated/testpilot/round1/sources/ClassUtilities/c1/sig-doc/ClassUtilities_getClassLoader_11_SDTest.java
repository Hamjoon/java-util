package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ClassUtilities#getClassLoader(Class)}.
 */
public class ClassUtilities_getClassLoader_11_SDTest {

    @Test
    public void testGetClassLoader() {
        // 1. For a regular class (the test class itself) the returned loader should be the same
        //    as the class's own loader.
        ClassLoader expected = ClassUtilities_getClassLoader_11_SDTest.class.getClassLoader();
        ClassLoader actual = ClassUtilities.getClassLoader(ClassUtilities_getClassLoader_11_SDTest.class);
        assertSame("Class loader for the test class should be returned unchanged", expected, actual);

        // 2. For a bootstrap class (e.g., java.lang.String) the class loader is null.
        //    The utility method must fall back to a usable loader (context or system).
        ClassLoader fallbackContext = Thread.currentThread().getContextClassLoader();
        ClassLoader fallbackSystem = ClassLoader.getSystemClassLoader();

        ClassLoader stringLoader = ClassUtilities.getClassLoader(String.class);
        assertNotNull("Fallback class loader for bootstrap classes must not be null", stringLoader);
        // Accept either the context class loader or the system class loader as a valid fallback.
        assertThat("Fallback loader should be the thread context or system class loader",
                stringLoader, Matchers.isOneOf(fallbackContext, fallbackSystem));
    }
}
