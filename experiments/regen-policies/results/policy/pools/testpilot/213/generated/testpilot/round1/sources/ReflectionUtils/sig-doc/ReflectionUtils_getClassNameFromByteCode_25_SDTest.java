package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.io.InputStream;

import static org.junit.Assert.*;

public class ReflectionUtils_getClassNameFromByteCode_25_SDTest {

    @Test
    public void testGetClassNameFromByteCode() throws Exception {
        // Obtain the byte‑code of a known class (the class under test itself)
        try (InputStream is = ReflectionUtils.class.getResourceAsStream("ReflectionUtils.class")) {
            assertNotNull("Unable to locate ReflectionUtils.class resource", is);
            byte[] byteCode = is.readAllBytes();

            // Invoke the method under test
            String className = ReflectionUtils.getClassNameFromByteCode(byteCode);

            // Verify that the fully‑qualified name matches the expected value
            assertEquals("com.cedarsoftware.util.ReflectionUtils", className);
        }
    }
}
