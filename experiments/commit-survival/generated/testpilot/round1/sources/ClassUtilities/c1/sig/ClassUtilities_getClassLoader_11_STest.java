package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassLoader_11_STest {

    @Test
    public void testGetClassLoader() {
        // The context class loader that should be used as a fallback
        ClassLoader contextClassLoader = Thread.currentThread().getContextClassLoader();

        // 1. A regular user‑defined class (this test class) has a non‑null class loader.
        // The utility should return exactly that loader.
        ClassLoader loaderFromTestClass = ClassUtilities.getClassLoader(this.getClass());
        assertSame("The loader for a regular class should be its own class loader",
                this.getClass().getClassLoader(), loaderFromTestClass);

        // 2. A bootstrap class such as java.lang.String has a null class loader.
        // The utility should fall back to the thread's context class loader.
        ClassLoader loaderFromString = ClassUtilities.getClassLoader(String.class);
        assertSame("The loader for a bootstrap class should fall back to the context class loader",
                contextClassLoader, loaderFromString);
    }
}
