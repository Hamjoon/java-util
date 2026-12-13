package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

/**
 * Tests for {@link ReflectionUtils#getClassNameFromByteCode(byte[])}.
 */
public class ReflectionUtils_getClassNameFromByteCode_25_SBDUTest {

    /** Simple class used to obtain a known .class file from the test classpath. */
    private static class TestClass {}

    @Test
    public void testGetClassNameFromByteCode() throws Exception {
        // Fully‑qualified name of the class we will read the bytecode for.
        String expectedName = TestClass.class.getName();

        // Locate the compiled .class file as a resource.
        String resourcePath = expectedName.replace('.', '/') + ".class";
        InputStream is = getClass().getClassLoader().getResourceAsStream(resourcePath);
        assertNotNull("Unable to locate class file for " + expectedName, is);

        // Read the entire class file into a byte array.
        byte[] byteCode;
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[1024];
            int read;
            while ((read = is.read(buffer)) != -1) {
                baos.write(buffer, 0, read);
            }
            byteCode = baos.toByteArray();
        }

        // Invoke the method under test.
        String actualName = ReflectionUtils.getClassNameFromByteCode(byteCode);

        // Verify that the extracted name matches the expected fully‑qualified name.
        assertEquals("The class name extracted from byte code is incorrect.", expectedName, actualName);
    }
}
