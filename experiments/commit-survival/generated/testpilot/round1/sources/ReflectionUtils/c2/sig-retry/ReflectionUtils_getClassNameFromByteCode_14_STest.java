package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class ReflectionUtils_getClassNameFromByteCode_14_STest {

    @Test
    public void testGetClassNameFromByteCode() throws Exception {
        // ----- Positive test: read the bytecode of ReflectionUtils itself -----
        byte[] classBytes = readClassBytes(ReflectionUtils.class);
        String className = ReflectionUtils.getClassNameFromByteCode(classBytes);
        assertEquals("com.cedarsoftware.util.ReflectionUtils", className);

        // ----- Negative test: feed malformed bytecode and expect an exception -----
        byte[] badBytes = new byte[] {0, 1, 2, 3, 4};
        try {
            ReflectionUtils.getClassNameFromByteCode(badBytes);
            fail("Expected an exception when parsing malformed bytecode");
        } catch (Exception e) {
            // Expected path – any exception indicates the method correctly rejected the input
            // No need to assert on the exception message; just ensure an exception was thrown.
            assertNotNull("Exception should not be null", e);
        }
    }

    /**
     * Utility method to load the .class file bytes for a given class.
     */
    private static byte[] readClassBytes(Class<?> clazz) throws IOException {
        String resourcePath = "/" + clazz.getName().replace('.', '/') + ".class";
        try (InputStream is = clazz.getResourceAsStream(resourcePath);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            if (is == null) {
                throw new IOException("Unable to locate class file for " + clazz.getName());
            }
            byte[] buffer = new byte[4096];
            int read;
            while ((read = is.read(buffer)) != -1) {
                baos.write(buffer, 0, read);
            }
            return baos.toByteArray();
        }
    }
}
