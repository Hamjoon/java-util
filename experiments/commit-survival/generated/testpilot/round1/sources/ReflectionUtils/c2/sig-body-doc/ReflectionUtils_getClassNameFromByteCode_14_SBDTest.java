package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class ReflectionUtils_getClassNameFromByteCode_14_SBDTest {

    @Test
    public void testGetClassNameFromByteCode() throws Exception {
        // Load the compiled bytecode of a known class (ReflectionUtils itself)
        InputStream is = ReflectionUtils.class.getResourceAsStream("ReflectionUtils.class");
        assertNotNull("Unable to locate ReflectionUtils.class resource", is);

        byte[] byteCode = readAllBytes(is);
        // Verify that the utility extracts the correct fully‑qualified class name
        String className = ReflectionUtils.getClassNameFromByteCode(byteCode);
        assertEquals("com.cedarsoftware.util.ReflectionUtils", className);
    }

    /**
     * Helper that reads an InputStream fully into a byte array.
     */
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
