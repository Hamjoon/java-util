package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;

public class ClassUtilities_loadResourceAsBytes_15_STest {

    @Test
    public void testLoadResourceAsBytes() {
        // The resource we will load is this test class's compiled .class file.
        String resourceName = "com/cedarsoftware/util/ClassUtilities_loadResourceAsBytes_15_STest.class";

        // Load bytes using the method under test.
        byte[] bytesFromUtility = ClassUtilities.loadResourceAsBytes(resourceName);
        assertNotNull("Returned byte array should not be null", bytesFromUtility);
        assertTrue("Returned byte array should have content", bytesFromUtility.length > 0);

        // Load the same resource manually via the class loader for verification.
        byte[] bytesFromStream = null;
        try (InputStream is = Thread.currentThread().getContextClassLoader().getResourceAsStream(resourceName)) {
            assertNotNull("Resource stream should not be null", is);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int read;
            while ((read = is.read(buffer)) != -1) {
                baos.write(buffer, 0, read);
            }
            bytesFromStream = baos.toByteArray();
        } catch (IOException e) {
            fail("IOException while reading resource stream: " + e.getMessage());
        }

        assertNotNull("Manually read byte array should not be null", bytesFromStream);
        assertEquals("Byte arrays should be of equal length", bytesFromStream.length, bytesFromUtility.length);
        assertTrue("Byte arrays content should be identical", Arrays.equals(bytesFromStream, bytesFromUtility));
    }
}
