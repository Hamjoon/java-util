package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.io.InputStream;

/**
 * Tests for {@link ReflectionUtils#getClassNameFromByteCode(byte[])}.
 */
public class ReflectionUtils_getClassNameFromByteCode_25_SUTest {

    /** Simple class used only for obtaining its byte‑code. */
    private static class Dummy {}

    @Test
    public void testGetClassNameFromByteCode() throws IOException {
        // Obtain the .class file bytes for the Dummy class.
        String resourcePath = Dummy.class.getName().replace('.', '/') + ".class";
        byte[] byteCode;
        try (InputStream is = Dummy.class.getClassLoader().getResourceAsStream(resourcePath)) {
            assertNotNull("Unable to locate class file for Dummy", is);
            byteCode = is.readAllBytes();
        }

        // Exercise the method under test.
        String className = ReflectionUtils.getClassNameFromByteCode(byteCode);

        // Verify that the fully‑qualified class name matches the expected value.
        assertEquals("The class name extracted from byte‑code is incorrect",
                     Dummy.class.getName(), className);
    }
}
