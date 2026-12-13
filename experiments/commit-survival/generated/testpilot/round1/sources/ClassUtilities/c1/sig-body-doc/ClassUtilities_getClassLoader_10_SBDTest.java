package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassLoader_10_SBDTest {

    @Test
    public void testGetClassLoader() {
        // Act: obtain the ClassLoader via the utility method
        ClassLoader loaderFromUtility = ClassUtilities.getClassLoader();

        // Assert: the returned ClassLoader should not be null
        assertNotNull("ClassUtilities.getClassLoader() returned null", loaderFromUtility);

        // Assert: it should be the same ClassLoader that would be used for the ClassUtilities class itself
        ClassLoader expectedLoader = ClassUtilities.class.getClassLoader();
        assertSame("ClassUtilities.getClassLoader() did not return the expected ClassLoader",
                   expectedLoader, loaderFromUtility);
    }
}
