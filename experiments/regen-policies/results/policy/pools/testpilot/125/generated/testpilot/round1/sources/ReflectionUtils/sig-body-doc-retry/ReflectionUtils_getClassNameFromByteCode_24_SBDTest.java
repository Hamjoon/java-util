package com.cedarsoftware.util;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

import static org.junit.Assert.*;

public class ReflectionUtils_getClassNameFromByteCode_24_SBDTest {

    /**
     * Tests {@link ReflectionUtils#getClassNameFromByteCode(byte[])} with both a valid
     * class file (the {@code ReflectionUtils} class itself) and an invalid byte array.
     *
     * The original test used an absolute resource path ("/com/cedarsoftware/util/ReflectionUtils.class")
     * which does not resolve correctly when the class files are loaded from the compiled
     * output directory.  Using a path that is relative to the class’s package (i.e.
     * "ReflectionUtils.class") works reliably across IDEs, Maven, Gradle and the JUnit
     * execution environment.
     */
    @Test
    public void testGetClassNameFromByteCode() throws IOException {
        // ----- Valid byte‑code test -----
        // Load the .class file for ReflectionUtils itself from the classpath.
        // The path is relative to the package of ReflectionUtils, so no leading '/'.
        try (InputStream is = ReflectionUtils.class.getResourceAsStream("ReflectionUtils.class")) {
            assertNotNull("Unable to locate class file for ReflectionUtils", is);

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int read;
            while ((read = is.read(buffer)) != -1) {
                baos.write(buffer, 0, read);
            }
            byte[] classBytes = baos.toByteArray();

            // Invoke the method under test.
            String className = ReflectionUtils.getClassNameFromByteCode(classBytes);
            assertEquals("com.cedarsoftware.util.ReflectionUtils", className);
        }

        // ----- Invalid byte‑code test -----
        // Supplying nonsense bytes should trigger an IllegalStateException.
        byte[] bogus = new byte[]{0, 1, 2, 3, 4, 5};
        try {
            ReflectionUtils.getClassNameFromByteCode(bogus);
            fail("Expected IllegalStateException for malformed class bytecode");
        } catch (IllegalStateException expected) {
            // Expected path – nothing to do.
        }
    }
}
