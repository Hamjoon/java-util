package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassLoader_10_STest {

    @Test
    public void testGetClassLoader() throws Exception {
        // Obtain the ClassLoader via the utility method
        ClassLoader loader = ClassUtilities.getClassLoader();

        // It must never be null
        assertNotNull("ClassUtilities.getClassLoader() returned null", loader);

        // The loader should be able to load this test class itself
        Class<?> loaded = loader.loadClass("com.cedarsoftware.util.ClassUtilities_getClassLoader_10_STest");
        assertEquals("Loaded class does not match expected test class",
                ClassUtilities_getClassLoader_10_STest.class, loaded);

        // The returned loader is expected to be either the thread context loader
        // or the loader that loaded ClassUtilities (implementation‑dependent)
        ClassLoader context = Thread.currentThread().getContextClassLoader();
        ClassLoader classUtilLoader = ClassUtilities.class.getClassLoader();
        boolean matchesContext = loader == context;
        boolean matchesClassUtil = loader == classUtilLoader;

        assertTrue("ClassLoader should be either the thread context loader or the ClassUtilities loader",
                matchesContext || matchesClassUtil);
    }
}
