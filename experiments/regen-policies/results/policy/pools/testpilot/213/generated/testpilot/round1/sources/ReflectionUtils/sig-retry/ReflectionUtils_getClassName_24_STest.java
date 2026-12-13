package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReflectionUtils_getClassName_24_STest {

    @Test
    public void testGetClassName() {
        // Simple object
        String str = "hello";
        assertEquals(String.class.getName(), ReflectionUtils.getClassName(str));

        // Wrapper type
        Integer integer = 42;
        assertEquals(Integer.class.getName(), ReflectionUtils.getClassName(integer));

        // Primitive array
        int[] intArray = {1, 2, 3};
        assertEquals(intArray.getClass().getName(), ReflectionUtils.getClassName(intArray));

        // Null handling – the method returns the literal string "null"
        assertEquals("null", ReflectionUtils.getClassName(null));
    }
}
