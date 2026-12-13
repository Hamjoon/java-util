package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassLoader_10_SDUTest {

    @Test
    public void testGetClassLoader() {
        // Exercise the method under test
        ClassLoader loader = ClassUtilities.getClassLoader();

        // The method must never return null
        assertNotNull("ClassUtilities.getClassLoader() returned null", loader);

        // In a normal (non‑OSGi, non‑JPMS) environment the implementation
        // usually returns either the thread context class loader or the
        // class loader that loaded ClassUtilities itself.  Verify that the
        // returned loader matches one of those expectations.
        ClassLoader contextLoader = Thread.currentThread().getContextClassLoader();
        ClassLoader classUtilitiesLoader = ClassUtilities.class.getClassLoader();

        boolean matches = loader == contextLoader || loader == classUtilitiesLoader;
        assertTrue("Returned ClassLoader should be either the thread context loader or the ClassUtilities class loader", matches);
    }
}
