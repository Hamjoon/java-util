package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_loadResourceAsBytes_15_SBTest {

    @Test
    public void testLoadResourceAsBytes() {
        // ----- Positive case: load an existing class file as a resource -----
        // The ClassUtilities class itself is guaranteed to be on the classpath.
        String existingResource = "com/cedarsoftware/util/ClassUtilities.class";
        byte[] bytes = ClassUtilities.loadResourceAsBytes(existingResource);
        assertNotNull("Returned byte array should not be null for existing resource", bytes);
        assertTrue("Returned byte array should contain data", bytes.length > 0);

        // ----- Negative case 1: non‑existent resource should throw IllegalArgumentException -----
        String missingResource = "nonexistent/resource/does/not/exist.txt";
        try {
            ClassUtilities.loadResourceAsBytes(missingResource);
            fail("Expected IllegalArgumentException for missing resource");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains(missingResource));
        }

        // ----- Negative case 2: null argument should throw NullPointerException -----
        try {
            ClassUtilities.loadResourceAsBytes(null);
            fail("Expected NullPointerException for null resource name");
        } catch (NullPointerException e) {
            assertTrue(e.getMessage().contains("resourceName cannot be null"));
        }
    }
}
