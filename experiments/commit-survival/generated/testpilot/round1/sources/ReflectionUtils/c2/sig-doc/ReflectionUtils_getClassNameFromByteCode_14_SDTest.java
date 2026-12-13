package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.IOException;

public class ReflectionUtils_getClassNameFromByteCode_14_SDTest {

    @Test
    public void testGetClassNameFromByteCode() throws Exception {
        // Obtain the .class file bytes for a known class (ReflectionUtils itself)
        String expectedClassName = ReflectionUtils.class.getName(); // e.g. "com.cedarsoftware.util.ReflectionUtils"
        String resourcePath = "/" + expectedClassName.replace('.', '/') + ".class";

        InputStream is = ReflectionUtils.class.getResourceAsStream(resourcePath);
        assertNotNull("Unable to locate class file for " + expectedClassName, is);

        byte[] classBytes = readAllBytes(is);
        assertTrue("Class byte array should not be empty", classBytes.length > 0);

        // Invoke the method under test
        String actualClassName = ReflectionUtils.getClassNameFromByteCode(classBytes);

        // Verify that the extracted name matches the expected fully‑qualified name
        assertEquals("The class name extracted from bytecode is incorrect", expectedClassName, actualClassName);
    }

    // Helper to read an InputStream fully into a byte[]
    private static byte[] readAllBytes(InputStream is) throws IOException {
        try (InputStream input = is;
             ByteArrayOutputStream buffer = new ByteArrayOutputStream()) {
            byte[] tmp = new byte[4096];
            int read;
            while ((read = input.read(tmp)) != -1) {
                buffer.write(tmp, 0, read);
            }
            return buffer.toByteArray();
        }
    }
}
