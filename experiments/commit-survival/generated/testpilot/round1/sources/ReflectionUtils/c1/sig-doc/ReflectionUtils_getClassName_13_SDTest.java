package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import org.mockito.Mockito;

public class ReflectionUtils_getClassName_13_SDTest {

    @Test
    public void testGetClassName() {
        // Simple non‑null objects
        String s = "hello";
        assertEquals("java.lang.String", ReflectionUtils.getClassName(s));

        Integer i = 42;
        assertEquals("java.lang.Integer", ReflectionUtils.getClassName(i));

        // A local class instance – compare against its runtime name
        class Dummy {}
        Dummy d = new Dummy();
        assertEquals(d.getClass().getName(), ReflectionUtils.getClassName(d));

        // Null handling
        assertEquals("null", ReflectionUtils.getClassName(null));

        // Mockito mock – the class name should be the generated proxy class name
        List<String> mockList = Mockito.mock(List.class);
        assertEquals(mockList.getClass().getName(), ReflectionUtils.getClassName(mockList));
    }
}
