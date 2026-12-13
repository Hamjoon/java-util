package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ClassUtilities_loadResourceAsBytes_14_SBTest {

    @Test
    public void testLoadResourceAsBytes() {
        // ----- Successful load of an existing class file resource -----
        String classResource = ClassUtilities.class.getName().replace('.', '/') + ".class";
        byte[] bytes = ClassUtilities.loadResourceAsBytes(classResource);
        assertNotNull("Returned byte array should not be null", bytes);
        assertTrue("Returned byte array should contain data", bytes.length > 0);
        // Verify the class file magic number (0xCAFEBABE)
        assertEquals("First byte should be 0xCA", (byte) 0xCA, bytes[0]);
        assertEquals("Second byte should be 0xFE", (byte) 0xFE, bytes[1]);
        assertEquals("Third byte should be 0xBA", (byte) 0xBA, bytes[2]);
        assertEquals("Fourth byte should be 0xBE", (byte) 0xBE, bytes[3]);

        // ----- Null argument should cause NullPointerException -----
        try {
            ClassUtilities.loadResourceAsBytes(null);
            fail("Expected NullPointerException for null resource name");
        } catch (NullPointerException e) {
            // Expected exception
        }

        // ----- Non‑existent resource should cause IllegalArgumentException -----
        String missing = "this_resource_does_not_exist_12345.xyz";
        try {
            ClassUtilities.loadResourceAsBytes(missing);
            fail("Expected IllegalArgumentException for missing resource");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Resource not found"));
        }
    }
}
