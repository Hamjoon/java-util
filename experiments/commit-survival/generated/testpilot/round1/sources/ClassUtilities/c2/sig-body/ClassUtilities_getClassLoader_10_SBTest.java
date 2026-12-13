package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassLoader_10_SBTest {

    @Test
    public void testGetClassLoader() {
        // Act: obtain the ClassLoader via the utility method
        ClassLoader loaderFromUtility = ClassUtilities.getClassLoader();

        // Assert: the returned ClassLoader should not be null
        assertNotNull("ClassUtilities.getClassLoader() returned null", loaderFromUtility);

        // Assert: it should be the same ClassLoader that loaded ClassUtilities itself
        ClassLoader expectedLoader = ClassUtilities.class.getClassLoader();
        assertEquals("ClassLoader returned by utility does not match the ClassUtilities class loader",
                     expectedLoader, loaderFromUtility);

        // Additional sanity check: the loader should be able to load a known class (e.g., java.lang.String)
        try {
            Class<?> stringClass = loaderFromUtility.loadClass("java.lang.String");
            assertEquals("Loaded class is not java.lang.String", String.class, stringClass);
        } catch (ClassNotFoundException e) {
            fail("ClassLoader from ClassUtilities could not load java.lang.String: " + e.getMessage());
        }
    }
}
