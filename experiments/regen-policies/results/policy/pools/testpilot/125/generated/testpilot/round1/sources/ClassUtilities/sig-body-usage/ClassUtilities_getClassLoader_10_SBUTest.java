package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassLoader_10_SBUTest {

    @Test
    public void testGetClassLoader() {
        // Obtain the ClassLoader via the utility method
        ClassLoader loader1 = ClassUtilities.getClassLoader();
        assertNotNull("ClassLoader should not be null", loader1);

        // It should be the same as the ClassLoader that loaded ClassUtilities itself
        ClassLoader expected = ClassUtilities.class.getClassLoader();
        assertSame("ClassLoader should match ClassUtilities' own ClassLoader", expected, loader1);

        // Repeated invocations should return the same instance
        ClassLoader loader2 = ClassUtilities.getClassLoader();
        assertSame("Subsequent calls should return the same ClassLoader instance", loader1, loader2);

        // Verify that the loader can load a well‑known class
        try {
            Class<?> stringClass = loader1.loadClass("java.lang.String");
            assertEquals("Loaded class should be java.lang.String", String.class, stringClass);
        } catch (ClassNotFoundException e) {
            fail("ClassLoader should be able to load java.lang.String");
        }
    }
}
