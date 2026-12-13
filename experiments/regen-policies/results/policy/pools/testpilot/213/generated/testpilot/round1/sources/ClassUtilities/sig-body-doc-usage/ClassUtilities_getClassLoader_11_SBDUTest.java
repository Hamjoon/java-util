package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassLoader_11_SBDUTest {

    @Test
    public void testGetClassLoader() {
        // Obtain the ClassLoader via the utility method
        ClassLoader loader = ClassUtilities.getClassLoader();

        // The loader must never be null – it should fall back to a sensible default
        assertNotNull("ClassUtilities.getClassLoader() returned null", loader);

        // It should be able to load a core JDK class
        try {
            Class<?> stringClass = loader.loadClass("java.lang.String");
            assertEquals("Loaded class is not java.lang.String", String.class, stringClass);
        } catch (ClassNotFoundException e) {
            fail("ClassLoader could not load java.lang.String: " + e.getMessage());
        }

        // It should also be able to load the ClassUtilities class itself
        try {
            Class<?> cuClass = loader.loadClass("com.cedarsoftware.util.ClassUtilities");
            assertEquals("Loaded class is not ClassUtilities", ClassUtilities.class, cuClass);
        } catch (ClassNotFoundException e) {
            fail("ClassLoader could not load com.cedarsoftware.util.ClassUtilities: " + e.getMessage());
        }

        // When the anchor class's loader is not null, the utility should return that same loader.
        // This check is tolerant of bootstrap (null) loaders.
        ClassLoader anchorLoader = ClassUtilities.class.getClassLoader();
        if (anchorLoader != null) {
            assertSame("Utility did not return the anchor class's ClassLoader", anchorLoader, loader);
        }
    }
}
