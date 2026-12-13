package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

import static org.junit.Assert.assertEquals;

public class ReflectionUtils_getClassNameFromByteCode_24_SBTest {

    @Test
    public void testGetClassNameFromByteCode() throws IOException {
        // Load the byte‑code of a known class (ReflectionUtils itself)
        byte[] byteCode = loadClassBytes(ReflectionUtils.class);

        // Expected fully‑qualified class name
        String expected = "com.cedarsoftware.util.ReflectionUtils";

        // Invoke the method under test
        String actual = ReflectionUtils.getClassNameFromByteCode(byteCode);

        // Verify that the extracted name matches the expected one
        assertEquals(expected, actual);
    }

    /**
     * Reads the .class file for the supplied class and returns its raw byte array.
     *
     * @param clazz the class whose byte‑code should be loaded
     * @return a byte array containing the class file contents
     * @throws IOException if the class resource cannot be read
     */
    private static byte[] loadClassBytes(Class<?> clazz) throws IOException {
        String resourceName = clazz.getSimpleName() + ".class";
        try (InputStream is = Objects.requireNonNull(
                clazz.getResourceAsStream(resourceName),
                "Unable to locate class file for " + clazz.getName())) {

            // Read the entire stream into a byte array
            return is.readAllBytes();
        }
    }
}
