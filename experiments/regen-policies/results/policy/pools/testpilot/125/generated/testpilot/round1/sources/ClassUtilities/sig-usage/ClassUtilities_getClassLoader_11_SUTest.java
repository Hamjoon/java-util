package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassLoader_11_SUTest {

    @Test
    public void testGetClassLoader() {
        // 1. Verify that the loader returned for a known class is the class's own loader.
        ClassLoader expectedForClassUtilities = ClassUtilities.class.getClassLoader();
        ClassLoader actualForClassUtilities = ClassUtilities.getClassLoader(ClassUtilities.class);
        assertSame("ClassUtilities.getClassLoader should return the class's own loader",
                expectedForClassUtilities, actualForClassUtilities);

        // 2. Verify that the loader returned for the test class itself matches its loader.
        ClassLoader expectedForTestClass = this.getClass().getClassLoader();
        ClassLoader actualForTestClass = ClassUtilities.getClassLoader(this.getClass());
        assertSame("ClassUtilities.getClassLoader should work for arbitrary classes",
                expectedForTestClass, actualForTestClass);

        // 3. Verify that a null anchor falls back to the thread‑context class loader.
        ClassLoader expectedContext = Thread.currentThread().getContextClassLoader();
        ClassLoader actualForNull = ClassUtilities.getClassLoader(null);
        assertSame("When anchorClass is null, getClassLoader should return the thread context class loader",
                expectedContext, actualForNull);
    }
}
