package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.InputStream;

public class ReflectionUtils_getClassNameFromByteCode_14_SDTest {

    @Test
    public void testGetClassNameFromByteCode() throws Exception {
        // Load the compiled .class file bytes for ReflectionUtils itself
        InputStream is = ReflectionUtils.class.getResourceAsStream("ReflectionUtils.class");
        assertNotNull("Could not locate class file for ReflectionUtils", is);
        byte[] byteCode;
        try (InputStream in = is) {
            byteCode = in.readAllBytes();
        }

        // Invoke the method under test
        String className = ReflectionUtils.getClassNameFromByteCode(byteCode);

        // Verify that the fully‑qualified class name is correctly extracted
        assertEquals("com.cedarsoftware.util.ReflectionUtils", className);
    }
}
