package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassLoader_11_SBUTest {

    @Test
    public void testGetClassLoader() {
        // The no‑arg version should return the ClassLoader that loaded ClassUtilities
        ClassLoader noArgLoader = ClassUtilities.getClassLoader();
        assertNotNull("ClassUtilities.getClassLoader() returned null", noArgLoader);

        // The overload that takes an anchor class should return the same loader for the same class
        ClassLoader anchorLoader = ClassUtilities.getClassLoader(ClassUtilities.class);
        assertNotNull("ClassUtilities.getClassLoader(Class<?>) returned null", anchorLoader);

        // Both loaders must be identical
        assertSame("No‑arg loader and anchor loader differ", anchorLoader, noArgLoader);
    }
}
