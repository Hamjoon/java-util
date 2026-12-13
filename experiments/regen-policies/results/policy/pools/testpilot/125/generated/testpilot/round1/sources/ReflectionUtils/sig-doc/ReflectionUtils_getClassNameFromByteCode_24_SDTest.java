package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Tests for {@link ReflectionUtils#getClassNameFromByteCode(byte[])}.
 */
public class ReflectionUtils_getClassNameFromByteCode_24_SDTest {

    /** Simple inner class used to verify that inner‑class names are handled correctly. */
    static class Dummy {}

    @Test
    public void testGetClassNameFromByteCode() throws Exception {
        // ---- Test with a core JDK class (java.lang.String) ----
        byte[] stringBytes = readAllBytes(String.class.getResourceAsStream("String.class"));
        String stringName = ReflectionUtils.getClassNameFromByteCode(stringBytes);
        assertEquals("java.lang.String", stringName);

        // ---- Test with a user‑defined inner class (Dummy) ----
        // Resource name for the inner class follows the pattern Outer$Inner.class
        String dummyResourceName = ReflectionUtils_getClassNameFromByteCode_24_SDTest.class.getSimpleName()
                + "$Dummy.class";
        byte[] dummyBytes = readAllBytes(
                ReflectionUtils_getClassNameFromByteCode_24_SDTest.class.getResourceAsStream(dummyResourceName));
        String dummyName = ReflectionUtils.getClassNameFromByteCode(dummyBytes);
        String expectedDummyName = "com.cedarsoftware.util.ReflectionUtils_getClassNameFromByteCode_24_SDTest$Dummy";
        assertEquals(expectedDummyName, dummyName);
    }

    /**
     * Utility method to read an entire InputStream into a byte array.
     *
     * @param in the InputStream (may be null)
     * @return the byte contents
     * @throws IOException if an I/O error occurs
     */
    private static byte[] readAllBytes(InputStream in) throws IOException {
        if (in == null) {
            throw new IOException("Resource not found");
        }
        try (InputStream input = in;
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
