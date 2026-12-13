package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.InputStream;
import java.io.ByteArrayOutputStream;

/**
 * Tests for {@link ReflectionUtils#getClassNameFromByteCode(byte[])}.
 */
public class ReflectionUtils_getClassNameFromByteCode_14_SBTest {

    @Test
    public void testGetClassNameFromByteCode() throws Exception {
        // Load the byte‑code of a known class (this very class) from the class‑path.
        InputStream is = ReflectionUtils.class.getResourceAsStream("ReflectionUtils.class");
        assertNotNull("Unable to locate ReflectionUtils.class resource", is);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int read;
        while ((read = is.read(buffer)) != -1) {
            baos.write(buffer, 0, read);
        }
        is.close();

        byte[] classBytes = baos.toByteArray();

        // Invoke the method under test.
        String className = ReflectionUtils.getClassNameFromByteCode(classBytes);

        // Verify that the fully‑qualified class name is correctly extracted.
        assertEquals("com.cedarsoftware.util.ReflectionUtils", className);
    }
}
