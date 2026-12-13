package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.InputStream;

/**
 * Tests for {@link ReflectionUtils#getClassNameFromByteCode(byte[])}.
 */
public class ReflectionUtils_getClassNameFromByteCode_14_STest {

    @Test
    public void testGetClassNameFromByteCode() throws Exception {
        // Load the .class file of this test class as a byte array.
        String classFileName = ReflectionUtils_getClassNameFromByteCode_14_STest.class.getSimpleName() + ".class";
        try (InputStream is = ReflectionUtils_getClassNameFromByteCode_14_STest.class.getResourceAsStream(classFileName)) {
            assertNotNull("Unable to locate class file for the test class", is);
            byte[] byteCode = is.readAllBytes();

            // Invoke the method under test.
            String extractedName = ReflectionUtils.getClassNameFromByteCode(byteCode);

            // Verify that the fully‑qualified class name matches the expected value.
            String expectedName = "com.cedarsoftware.util.ReflectionUtils_getClassNameFromByteCode_14_STest";
            assertEquals("The class name extracted from bytecode is incorrect", expectedName, extractedName);
        }
    }
}
