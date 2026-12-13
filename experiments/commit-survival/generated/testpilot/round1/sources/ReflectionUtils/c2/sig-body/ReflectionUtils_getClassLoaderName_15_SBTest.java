package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReflectionUtils_getClassLoaderName_15_SBTest {

    @Test
    public void testGetClassLoaderName() {
        // 1. Bootstrap class loader case – a core JDK class has a null class loader.
        String bootstrapResult = ReflectionUtils.getClassLoaderName(String.class);
        assertEquals("bootstrap", bootstrapResult);

        // 2. Application class loader case – the test class itself is loaded by a non‑null loader.
        Class<?> testClass = ReflectionUtils_getClassLoaderName_15_SBTest.class;
        ClassLoader loader = testClass.getClassLoader();
        assertNotNull("The test class should have a non‑null class loader", loader);

        String expected = loader.toString();
        String actual = ReflectionUtils.getClassLoaderName(testClass);
        assertEquals("The returned loader name should match loader.toString()", expected, actual);
    }
}
