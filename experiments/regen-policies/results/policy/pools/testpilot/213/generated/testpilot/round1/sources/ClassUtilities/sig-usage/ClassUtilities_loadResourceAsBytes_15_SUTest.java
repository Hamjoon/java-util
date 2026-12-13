package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_loadResourceAsBytes_15_SUTest {

    @Test
    public void testLoadResourceAsBytes() {
        // ---- Positive case: load an existing class file as bytes ----
        // The .class file for ClassUtilities itself is guaranteed to be on the classpath.
        String existingResource = "com/cedarsoftware/util/ClassUtilities.class";
        byte[] data = ClassUtilities.loadResourceAsBytes(existingResource);

        assertNotNull("Returned byte array should not be null", data);
        assertTrue("Returned byte array should contain data", data.length > 0);

        // Verify that the first four bytes correspond to the Java class file magic number 0xCAFEBABE.
        assertEquals("First byte should be 0xCA", 0xCA, data[0] & 0xFF);
        assertEquals("Second byte should be 0xFE", 0xFE, data[1] & 0xFF);
        assertEquals("Third byte should be 0xBA", 0xBA, data[2] & 0xFF);
        assertEquals("Fourth byte should be 0xBE", 0xBE, data[3] & 0xFF);

        // ---- Negative case: request a non‑existent resource ----
        String missingResource = "nonexistent_resource_12345.xyz";
        try {
            ClassUtilities.loadResourceAsBytes(missingResource);
            fail("Expected IllegalArgumentException when loading a missing resource");
        } catch (IllegalArgumentException expected) {
            // Expected exception – test passes.
            assertTrue(expected.getMessage().contains(missingResource));
        }
    }
}
