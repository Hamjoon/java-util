package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;

public class ReflectionUtils_getClassNameFromByteCode_24_STest {

    @Test
    public void testGetClassNameFromByteCode() throws IOException {
        // Obtain the byte‑code of a known class (ReflectionUtils itself)
        String className = ReflectionUtils.class.getName();
        String resourcePath = className.replace('.', '/') + ".class";

        byte[] byteCode;
        try (InputStream is = ReflectionUtils.class.getClassLoader().getResourceAsStream(resourcePath)) {
            assertNotNull("Unable to locate class file for " + className, is);
            byteCode = is.readAllBytes();
        }

        // Verify that the byte array is non‑empty
        assertTrue("Byte code should not be empty", byteCode.length > 0);

        // Call the method under test
        String extractedName = ReflectionUtils.getClassNameFromByteCode(byteCode);

        // The method should return the fully‑qualified class name
        assertEquals("The extracted class name does not match the expected value.", className, extractedName);
    }
}
