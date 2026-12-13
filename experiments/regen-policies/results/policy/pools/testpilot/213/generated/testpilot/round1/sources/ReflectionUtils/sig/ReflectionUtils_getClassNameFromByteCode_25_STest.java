package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;

/**
 * Tests for {@link ReflectionUtils#getClassNameFromByteCode(byte[])}.
 */
public class ReflectionUtils_getClassNameFromByteCode_25_STest {

    @Test
    public void testGetClassNameFromByteCode() throws IOException {
        // Obtain the byte‑code of a known class (ReflectionUtils itself)
        String classResource = ReflectionUtils.class.getName().replace('.', '/') + ".class";
        InputStream is = ReflectionUtils.class.getClassLoader().getResourceAsStream(classResource);
        assertNotNull("Unable to locate class file for ReflectionUtils", is);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int read;
        while ((read = is.read(buffer)) != -1) {
            baos.write(buffer, 0, read);
        }
        is.close();
        byte[] byteCode = baos.toByteArray();

        // Invoke the method under test
        String className = ReflectionUtils.getClassNameFromByteCode(byteCode);

        // Verify that the extracted name matches the expected fully‑qualified name
        assertEquals("com.cedarsoftware.util.ReflectionUtils", className);
    }
}
