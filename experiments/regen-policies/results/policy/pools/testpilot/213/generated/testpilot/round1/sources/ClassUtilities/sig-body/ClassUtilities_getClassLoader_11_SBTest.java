package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassLoader_11_SBTest {

    @Test
    public void testGetClassLoader() {
        // Obtain the ClassLoader via the utility method
        ClassLoader loader = ClassUtilities.getClassLoader();

        // It should never be null
        assertNotNull("ClassLoader should not be null", loader);

        // It must be the same ClassLoader that loaded ClassUtilities itself
        ClassLoader expected = ClassUtilities.class.getClassLoader();
        assertSame("ClassLoader should be the same as ClassUtilities' class loader", expected, loader);

        // Verify that the loader can actually load a well‑known class
        try {
            Class<?> stringClass = loader.loadClass("java.lang.String");
            assertEquals("Loaded class should be java.lang.String", String.class, stringClass);
        } catch (ClassNotFoundException e) {
            fail("ClassLoader should be able to load java.lang.String");
        }
    }
}
