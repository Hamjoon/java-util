package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassLoader_11_SDUTest {

    @Test
    public void testGetClassLoader() {
        // Obtain the ClassLoader via the utility method
        ClassLoader loaderFromUtility = ClassUtilities.getClassLoader();

        // The utility should never return null
        assertNotNull("ClassUtilities.getClassLoader() returned null", loaderFromUtility);

        // The expected ClassLoader is the one that loaded ClassUtilities itself
        ClassLoader expectedLoader = ClassUtilities.class.getClassLoader();

        // Verify that the returned loader matches the expected loader
        assertSame("Returned ClassLoader does not match the ClassUtilities class loader", expectedLoader, loaderFromUtility);

        // Verify that repeated calls return the same instance (caching / consistency)
        ClassLoader secondCall = ClassUtilities.getClassLoader();
        assertSame("Subsequent call to getClassLoader() returned a different instance", loaderFromUtility, secondCall);
    }
}
