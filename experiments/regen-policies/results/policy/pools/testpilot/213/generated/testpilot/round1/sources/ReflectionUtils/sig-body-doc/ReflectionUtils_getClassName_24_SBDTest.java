package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.List;

public class ReflectionUtils_getClassName_24_SBDTest {

    // Simple inner class to verify handling of user‑defined types
    static class Sample {}

    @Test
    public void testGetClassName() {
        // 1. Standard library class
        String str = "hello";
        assertEquals("java.lang.String", ReflectionUtils.getClassName(str));

        // 2. Null handling
        assertEquals("null", ReflectionUtils.getClassName(null));

        // 3. User‑defined inner class
        Sample sample = new Sample();
        assertEquals(Sample.class.getName(), ReflectionUtils.getClassName(sample));

        // 4. Mockito mock (dynamic proxy) – should return the proxy class name
        List<?> mockList = Mockito.mock(List.class);
        assertEquals(mockList.getClass().getName(), ReflectionUtils.getClassName(mockList));
    }
}
