package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import static org.junit.Assert.*;

public class ClassUtilities_getClassLoader_11_SDTest {

    @Test
    public void testGetClassLoader() {
        // 1️⃣ Verify that for a normal (non‑bootstrap) class the utility returns the class's own loader.
        ClassLoader expected = ClassUtilities_getClassLoader_11_SDTest.class.getClassLoader();
        ClassLoader actual = ClassUtilities.getClassLoader(ClassUtilities_getClassLoader_11_SDTest.class);
        assertSame("The returned ClassLoader should be the same as the class's own ClassLoader", expected, actual);

        // 2️⃣ Verify that for a bootstrap class (e.g., java.lang.Object) the utility does not return null.
        //    The implementation is expected to fall back to the thread‑context or system ClassLoader.
        ClassLoader bootstrapResult = ClassUtilities.getClassLoader(Object.class);
        assertNotNull("ClassLoader for a bootstrap class must fall back to a non‑null loader", bootstrapResult);

        // The fallback should be either the current thread's context ClassLoader or the system ClassLoader.
        ClassLoader context = Thread.currentThread().getContextClassLoader();
        ClassLoader system = ClassLoader.getSystemClassLoader();
        boolean isFallback = bootstrapResult == context || bootstrapResult == system;
        assertTrue("Fallback ClassLoader should be the context or system ClassLoader", isFallback);
    }
}
