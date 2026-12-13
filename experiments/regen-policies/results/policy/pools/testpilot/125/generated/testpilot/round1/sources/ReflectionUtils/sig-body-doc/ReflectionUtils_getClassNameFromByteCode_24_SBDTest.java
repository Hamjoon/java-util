package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

import static org.junit.Assert.*;

public class ReflectionUtils_getClassNameFromByteCode_24_SBDTest {

    @Test
    public void testGetClassNameFromByteCode() throws IOException {
        // ----- Valid byte‑code test -----
        // Load the .class file for ReflectionUtils itself from the classpath.
        String resourcePath = "/com/cedarsoftware/util/ReflectionUtils.class";
        InputStream is = ReflectionUtils.class.getResourceAsStream(resourcePath);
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
