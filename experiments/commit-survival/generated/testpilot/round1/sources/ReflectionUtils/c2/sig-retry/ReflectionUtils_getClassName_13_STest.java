package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReflectionUtils_getClassName_13_STest {

    @Test
    public void testGetClassName() {
        // Test with a regular non‑null object
        String sample = "sample";
        String className = ReflectionUtils.getClassName(sample);
        assertEquals("java.lang.String", className);

        // Test with a null reference – the utility returns the string "null"
        assertEquals("null", ReflectionUtils.getClassName(null));
    }
}
