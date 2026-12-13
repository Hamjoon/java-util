package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_loadResourceAsBytes_14_SDUTest {

    @Test
    public void testLoadResourceAsBytes() {
        // 1. Successful load of a known class file resource.
        byte[] classBytes = ClassUtilities.loadResourceAsBytes("java/lang/String.class");
        assertNotNull("Returned byte array should not be null", classBytes);
        assertTrue("Returned byte array should have content", classBytes.length > 0);
        // Verify the class file magic number 0xCAFEBABE
        assertEquals("First byte should be 0xCA", 0xCA, classBytes[0] & 0xFF);
        assertEquals("Second byte should be 0xFE", 0xFE, classBytes[1] & 0xFF);
        assertEquals("Third byte should be 0xBA", 0xBA, classBytes[2] & 0xFF);
        assertEquals("Fourth byte should be 0xBE", 0xBE, classBytes[3] & 0xFF);

        // 2. Null argument should result in NullPointerException.
        try {
            ClassUtilities.loadResourceAsBytes(null);
            fail("Expected NullPointerException for null resource name");
        } catch (NullPointerException expected) {
            // expected path
        }

        // 3. Non‑existent resource should result in IllegalArgumentException.
        try {
            ClassUtilities.loadResourceAsBytes("nonexistent_resource_12345.xyz");
            fail("Expected IllegalArgumentException for missing resource");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
