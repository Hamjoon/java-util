package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Objects;

/**
 * Tests for {@link ClassUtilities#loadResourceAsBytes(String)}.
 */
public class ClassUtilities_loadResourceAsBytes_14_STest {

    @Test
    public void testLoadResourceAsBytes() throws IOException {
        // Choose a resource that is guaranteed to be on the classpath:
        // the compiled class file of ClassUtilities itself.
        String resourceName = "com/cedarsoftware/util/ClassUtilities.class";

        // Load the bytes using the method under test.
        byte[] bytesFromMethod = ClassUtilities.loadResourceAsBytes(resourceName);
        assertNotNull("Returned byte array should not be null", bytesFromMethod);
        assertTrue("Returned byte array should have content", bytesFromMethod.length > 0);

        // Load the same resource manually via the class loader for verification.
        try (InputStream is = ClassUtilities.class.getClassLoader().getResourceAsStream(resourceName)) {
            assertNotNull("Manual resource stream should not be null", is);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int read;
            while ((read = is.read(buffer)) != -1) {
                baos.write(buffer, 0, read);
            }
            byte[] bytesManual = baos.toByteArray();

            // Verify that both byte arrays are identical.
            assertEquals("Byte array lengths should match", bytesManual.length, bytesFromMethod.length);
            assertTrue("Byte contents should be identical",
                    java.util.Arrays.equals(bytesManual, bytesFromMethod));
        }
    }
}
