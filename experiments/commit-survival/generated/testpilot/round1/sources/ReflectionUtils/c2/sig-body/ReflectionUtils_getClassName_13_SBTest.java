package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReflectionUtils_getClassName_13_SBTest {

    @Test
    public void testGetClassName() {
        // null should be reported as the literal string "null"
        assertEquals("null", ReflectionUtils.getClassName(null));

        // a simple String instance should return java.lang.String
        String str = "sample";
        assertEquals(String.class.getName(), ReflectionUtils.getClassName(str));

        // a generic Object instance should return java.lang.Object
        Object obj = new Object();
        assertEquals(Object.class.getName(), ReflectionUtils.getClassName(obj));

        // an array instance should return the JVM's internal array class name
        int[] intArray = new int[0];
        assertEquals(intArray.getClass().getName(), ReflectionUtils.getClassName(intArray));
    }
}
