package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReflectionUtils_getClassName_23_SBTest {

    @Test
    public void testGetClassName() {
        // Null input should return the literal string "null"
        assertEquals("null", ReflectionUtils.getClassName(null));

        // Simple object (String) should return its fully‑qualified class name
        String str = "sample";
        assertEquals(String.class.getName(), ReflectionUtils.getClassName(str));

        // Plain Object instance
        Object obj = new Object();
        assertEquals(Object.class.getName(), ReflectionUtils.getClassName(obj));

        // Primitive array – the class name includes the leading '[' characters
        int[] intArray = new int[0];
        assertEquals(intArray.getClass().getName(), ReflectionUtils.getClassName(intArray));
    }
}
