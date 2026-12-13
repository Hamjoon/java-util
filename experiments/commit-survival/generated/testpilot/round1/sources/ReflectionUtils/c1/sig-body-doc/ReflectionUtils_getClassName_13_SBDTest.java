package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReflectionUtils_getClassName_13_SBDTest {

    @Test
    public void testGetClassName() {
        // Null should return the literal string "null"
        assertEquals("null", ReflectionUtils.getClassName(null));

        // A regular object should return its fully‑qualified class name
        String sample = "sample";
        assertEquals(String.class.getName(), ReflectionUtils.getClassName(sample));

        // An anonymous inner class should return its generated class name
        Object anonymous = new Object() {};
        String expectedAnonymousName = anonymous.getClass().getName();
        assertEquals(expectedAnonymousName, ReflectionUtils.getClassName(anonymous));
    }
}
