package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

import static org.junit.Assert.assertEquals;

public class ReflectionUtils_getClassNameFromByteCode_14_SBDTest {

    @Test
    public void testGetClassNameFromByteCode() throws Exception {
        // Load the byte‑code of a known class (java.lang.String) from the class‑path.
        byte[] classBytes = readClassBytes("java/lang/String.class");

        // Use the method under test to extract the fully qualified class name.
        String extractedName = ReflectionUtils.getClassNameFromByteCode(classBytes);

        // Verify that the extracted name matches the expected one.
        assertEquals("java.lang.String", extractedName);
    }

    /**
     * Reads the entire contents of a class file located via the context class loader.
     *
     * @param resourcePath the path to the .class resource, e.g. "java/lang/String.class"
     * @return a byte array containing the class file bytes
     * @throws IOException if the resource cannot be read
     */
    private static byte[] readClassBytes(String resourcePath) throws IOException {
        try (InputStream is = Thread.currentThread().getContextClassLoader().getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new IOException("Resource not found: " + resourcePath);
            }
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] tmp = new byte[4096];
            int read;
            while ((read = is.read(tmp)) != -1) {
                buffer.write(tmp, 0, read);
            }
            return buffer.toByteArray();
        }
    }
}
