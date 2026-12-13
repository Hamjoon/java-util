package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassLoader_12_SDTest {

    @Test
    public void testGetClassLoader() {
        // Scenario 1: a user‑defined class (this test class) has a non‑null class loader.
        ClassLoader expectedForTestClass = ClassUtilities_getClassLoader_12_SDTest.class.getClassLoader();
        ClassLoader actualForTestClass = ClassUtilities.getClassLoader(ClassUtilities_getClassLoader_12_SDTest.class);
        assertSame("ClassUtilities should return the class loader of the supplied class when it is non‑null",
                expectedForTestClass, actualForTestClass);

        // Scenario 2: a core JDK class (e.g., java.lang.String) has a null class loader (bootstrap).
        // In this case ClassUtilities is expected to fall back to the thread context class loader.
        ClassLoader fallback = Thread.currentThread().getContextClassLoader();
        ClassLoader actualForString = ClassUtilities.getClassLoader(String.class);
        assertNotNull("Fallback class loader must not be null", actualForString);
        assertSame("When the anchor class's loader is null, ClassUtilities should return the thread context class loader",
                fallback, actualForString);
    }
}
