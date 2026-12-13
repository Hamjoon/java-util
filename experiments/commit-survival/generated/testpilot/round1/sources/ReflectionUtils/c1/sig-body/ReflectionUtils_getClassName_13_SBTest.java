package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReflectionUtils_getClassName_13_SBTest {

    @Test
    public void testGetClassName() {
        // null should be reported as the literal string "null"
        assertEquals("null", ReflectionUtils.getClassName(null));

        // Simple object – should return the fully‑qualified class name
        String str = "hello";
        assertEquals(String.class.getName(), ReflectionUtils.getClassName(str));

        // Primitive wrapper – also returns the fully‑qualified class name
        Integer integer = 42;
        assertEquals(Integer.class.getName(), ReflectionUtils.getClassName(integer));

        // Array – getName() returns the JVM internal name for arrays
        int[] intArray = new int[]{1, 2, 3};
        assertEquals(intArray.getClass().getName(), ReflectionUtils.getClassName(intArray));

        // Custom inner class – ensure the method works for user‑defined types
        class Custom {}
        Custom custom = new Custom();
        assertEquals(Custom.class.getName(), ReflectionUtils.getClassName(custom));
    }
}
