package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReflectionUtils_getClassName_23_SBDTest {

    @Test
    public void testGetClassName() {
        // Non‑null objects should return their fully‑qualified class name
        String str = "hello";
        assertEquals(String.class.getName(), ReflectionUtils.getClassName(str));

        Integer integer = 42;
        assertEquals(Integer.class.getName(), ReflectionUtils.getClassName(integer));

        // Arrays have a special class name syntax; ensure it is returned correctly
        int[] intArray = new int[]{1, 2, 3};
        assertEquals(int[].class.getName(), ReflectionUtils.getClassName(intArray));

        // Null should be represented by the literal string "null"
        assertEquals("null", ReflectionUtils.getClassName(null));
    }
}
