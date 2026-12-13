package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReflectionUtils_getClassLoaderName_15_SBTest {

    // A simple user‑defined class that will be loaded by the test’s class loader (not the bootstrap loader)
    private static class Dummy {}

    @Test
    public void testGetClassLoaderName() {
        // 1. Bootstrap class – its class loader is null, so the method must return "bootstrap"
        String bootstrapResult = ReflectionUtils.getClassLoaderName(String.class);
        assertEquals("bootstrap", bootstrapResult);

        // 2. User‑defined class – its class loader is non‑null, the method must return loader.toString()
        ClassLoader dummyLoader = Dummy.class.getClassLoader();
        assertNotNull("Dummy class should have a non‑null class loader", dummyLoader);
        String expected = dummyLoader.toString();
        String actual = ReflectionUtils.getClassLoaderName(Dummy.class);
        assertEquals(expected, actual);
    }
}
