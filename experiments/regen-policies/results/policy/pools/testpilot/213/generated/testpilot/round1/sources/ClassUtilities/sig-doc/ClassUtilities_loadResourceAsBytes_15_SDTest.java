package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class ClassUtilities_loadResourceAsBytes_15_SDTest {

    @Test
    public void testLoadResourceAsBytes() {
        // ----- Happy path: load an existing class file as a resource -----
        String existingResource = "com/cedarsoftware/util/ClassUtilities.class";
        byte[] bytes = ClassUtilities.loadResourceAsBytes(existingResource);
        assertNotNull("Returned byte array should not be null", bytes);
        assertTrue("Returned byte array should contain data", bytes.length > 0);

        // Verify that the bytes match what we get by reading the stream directly
        InputStream is = ClassUtilities.class.getClassLoader().getResourceAsStream(existingResource);
        assertNotNull("ClassLoader should locate the same resource", is);
        byte[] manual = readAllBytes(is);
        assertArrayEquals("Byte content should be identical to manual read", manual, bytes);

        // ----- Null argument should throw NullPointerException -----
        try {
            ClassUtilities.loadResourceAsBytes(null);
            fail("Expected NullPointerException for null resource name");
        } catch (NullPointerException ignored) {
            // expected
        }

        // ----- Non‑existent resource should throw IllegalArgumentException -----
        try {
            ClassUtilities.loadResourceAsBytes("nonexistent/resource/doesnotexist.txt");
            fail("Expected IllegalArgumentException for missing resource");
        } catch (IllegalArgumentException ignored) {
            // expected
        }
    }

    // Helper to read an InputStream fully into a byte[]
    private static byte[] readAllBytes(InputStream is) {
        try (InputStream input = is;
             ByteArrayOutputStream buffer = new ByteArrayOutputStream()) {
            byte[] tmp = new byte[4096];
            int n;
            while ((n = input.read(tmp)) != -1) {
                buffer.write(tmp, 0, n);
            }
            return buffer.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Failed to read resource stream", e);
        }
    }
}
