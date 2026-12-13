package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

import static org.junit.Assert.*;

public class ReflectionUtils_getClassNameFromByteCode_25_SBUTest {

    @Test
    public void testGetClassNameFromByteCode() throws IOException {
        // Obtain the .class file bytes for this test class itself
        String classResource = "/com/cedarsoftware/util/ReflectionUtils_getClassNameFromByteCode_25_SBUTest.class";
        byte[] classBytes;
        try (InputStream is = getClass().getResourceAsStream(classResource)) {
            assertNotNull("Could not locate class resource: " + classResource, is);
            classBytes = readAllBytes(is);
        }

        // Use the method under test
        String className = ReflectionUtils.getClassNameFromByteCode(classBytes);

        // Verify that the extracted name matches the fully‑qualified name of this class
        assertEquals("com.cedarsoftware.util.ReflectionUtils_getClassNameFromByteCode_25_SBUTest", className);
    }

    // Helper to read an InputStream fully into a byte[]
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
