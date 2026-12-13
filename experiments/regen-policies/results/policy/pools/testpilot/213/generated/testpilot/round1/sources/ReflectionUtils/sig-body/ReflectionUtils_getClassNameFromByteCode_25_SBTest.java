package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class ReflectionUtils_getClassNameFromByteCode_25_SBTest {

    @Test
    public void testGetClassNameFromByteCode() throws Exception {
        // Obtain the bytecode of a known class (java.lang.String) from the runtime classpath
        try (InputStream is = String.class.getResourceAsStream("/java/lang/String.class")) {
            assertNotNull("Unable to locate String.class resource", is);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int read;
            while ((read = is.read(buffer)) != -1) {
                baos.write(buffer, 0, read);
            }
            byte[] byteCode = baos.toByteArray();

            // Invoke the method under test
            String className = ReflectionUtils.getClassNameFromByteCode(byteCode);

            // Verify that the fully‑qualified class name is correctly extracted
            assertEquals("java.lang.String", className);
        }
    }
}
