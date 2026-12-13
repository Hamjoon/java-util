package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.io.InputStream;

/**
 * Tests for {@link ReflectionUtils#getClassNameFromByteCode(byte[])}.
 */
public class ReflectionUtils_getClassNameFromByteCode_25_SDUTest {

    /** Simple class whose .class file we will read as byte‑code. */
    public static class DummyClass {}

    @Test
    public void testGetClassNameFromByteCode() throws IOException {
        // Locate the compiled .class file for DummyClass.
        String resourcePath = DummyClass.class.getName().replace('.', '/') + ".class";
        InputStream is = DummyClass.class.getClassLoader().getResourceAsStream(resourcePath);
        assertNotNull("Unable to locate DummyClass byte‑code resource", is);

        // Read the entire byte array.
        byte[] byteCode = is.readAllBytes();
        is.close();

        // Extract the class name using the method under test.
        String extractedName = ReflectionUtils.getClassNameFromByteCode(byteCode);

        // Verify that the extracted name matches the actual fully‑qualified name.
        assertEquals("The class name extracted from byte‑code is incorrect",
                     DummyClass.class.getName(),
                     extractedName);
    }
}
