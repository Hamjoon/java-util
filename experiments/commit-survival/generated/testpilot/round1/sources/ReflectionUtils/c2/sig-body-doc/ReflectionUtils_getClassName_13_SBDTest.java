package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReflectionUtils_getClassName_13_SBDTest {

    /** Simple static inner class used for testing non‑standard types. */
    private static class Sample {}

    @Test
    public void testGetClassName() {
        // ----- non‑null objects -------------------------------------------------
        // Standard library class
        String str = "hello";
        assertEquals("java.lang.String", ReflectionUtils.getClassName(str));

        // Wrapper class
        Integer integer = 42;
        assertEquals("java.lang.Integer", ReflectionUtils.getClassName(integer));

        // Custom static inner class
        Sample sample = new Sample();
        assertEquals(Sample.class.getName(), ReflectionUtils.getClassName(sample));

        // ----- null object ------------------------------------------------------
        assertEquals("null", ReflectionUtils.getClassName(null));
    }
}
