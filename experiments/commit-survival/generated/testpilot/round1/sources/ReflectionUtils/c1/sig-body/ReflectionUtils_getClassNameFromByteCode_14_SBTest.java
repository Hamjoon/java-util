package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.IOException;

/**
 * Tests for {@link ReflectionUtils#getClassNameFromByteCode(byte[])}.
 */
public class ReflectionUtils_getClassNameFromByteCode_14_SBTest {

    @Test
    public void testGetClassNameFromByteCode() throws Exception {
        // Obtain the byte‑code of this test class itself.
        String resourceName = "ReflectionUtils_getClassNameFromByteCode_14_SBTest.class";
        try (InputStream is = this.getClass().getResourceAsStream(resourceName)) {
            assertNotNull("Unable to locate class file for the test class.", is);
            byte[] classBytes = readAllBytes(is);

            // Invoke the method under test.
            String className = ReflectionUtils.getClassNameFromByteCode(classBytes);

            // Verify that the fully‑qualified name matches the expected one.
            String expected = "com.cedarsoftware.util.ReflectionUtils_getClassNameFromByteCode_14_SBTest";
            assertEquals("The class name extracted from byte code is incorrect.", expected, className);
        }
    }

    /**
     * Reads the entire contents of an {@link InputStream} into a byte array.
     *
     * @param is the input stream to read
     * @return a byte array containing all data from the stream
     * @throws IOException if an I/O error occurs
     */
    private static byte[] readAllBytes(InputStream is) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] tmp = new byte[4096];
        int read;
        while ((read = is.read(tmp)) != -1) {
            buffer.write(tmp, 0, read);
        }
        return buffer.toByteArray();
    }
}
