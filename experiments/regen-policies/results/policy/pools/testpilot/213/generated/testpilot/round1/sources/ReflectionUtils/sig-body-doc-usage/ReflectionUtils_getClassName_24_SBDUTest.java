package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReflectionUtils_getClassName_24_SBDUTest {

    @Test
    public void testGetClassName() {
        // Non‑null object: should return the fully‑qualified class name
        String sample = "sample";
        assertEquals(String.class.getName(), ReflectionUtils.getClassName(sample));

        // Null object: should return the literal string "null"
        assertEquals("null", ReflectionUtils.getClassName(null));

        // Array object: should return the JVM internal name for the array type
        int[] intArray = new int[3];
        assertEquals(int[].class.getName(), ReflectionUtils.getClassName(intArray));

        // Primitive wrapper: should return its class name
        Integer integer = 42;
        assertEquals(Integer.class.getName(), ReflectionUtils.getClassName(integer));
    }
}
