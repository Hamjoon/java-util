package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassLoader_10_SBTest {

    @Test
    public void testGetClassLoader() throws Exception {
        // Exercise the method under test
        ClassLoader loader = ClassUtilities.getClassLoader();

        // Verify that a non‑null ClassLoader is returned
        assertNotNull("ClassUtilities.getClassLoader() must not return null", loader);

        // Verify that the returned loader is the same one that loaded ClassUtilities
        assertSame("Returned ClassLoader should be the same as ClassUtilities' own ClassLoader",
                ClassUtilities.class.getClassLoader(), loader);

        // Additional sanity check: the loader can load a well‑known class
        Class<?> stringClass = loader.loadClass("java.lang.String");
        assertEquals("The loader should be able to load java.lang.String", String.class, stringClass);
    }
}
