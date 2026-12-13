package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import static org.junit.Assert.*;

public class ClassUtilities_getClassLoader_11_STest {

    @Test
    public void testGetClassLoader() {
        // 1. For a class that is loaded by the application class loader, the method should
        //    return exactly that class loader.
        ClassLoader expectedAppLoader = ClassUtilities_getClassLoader_11_STest.class.getClassLoader();
        ClassLoader actualAppLoader = ClassUtilities.getClassLoader(ClassUtilities_getClassLoader_11_STest.class);
        assertSame("Class loader for the test class should be returned unchanged", expectedAppLoader, actualAppLoader);

        // 2. For a class that is loaded by the bootstrap class loader (e.g., java.lang.Object),
        //    the method should fall back to the current thread's context class loader.
        ClassLoader expectedFallback = Thread.currentThread().getContextClassLoader();
        ClassLoader actualFallback = ClassUtilities.getClassLoader(Object.class);
        assertSame("Bootstrap‑loaded class should cause fallback to the thread context class loader",
                expectedFallback, actualFallback);
    }
}
