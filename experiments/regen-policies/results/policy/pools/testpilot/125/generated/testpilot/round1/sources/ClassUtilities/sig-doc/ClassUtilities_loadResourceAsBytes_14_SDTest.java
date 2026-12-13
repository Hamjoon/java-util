package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_loadResourceAsBytes_14_SDTest {

    @Test
    public void testLoadResourceAsBytes() {
        // 1. Load a known resource (the ClassUtilities class file itself)
        String knownResource = "com/cedarsoftware/util/ClassUtilities.class";
        byte[] bytes = ClassUtilities.loadResourceAsBytes(knownResource);
        assertNotNull("Returned byte array should not be null for an existing resource", bytes);
        assertTrue("Returned byte array should have positive length", bytes.length > 0);

        // 2. Verify that a null argument throws NullPointerException
        try {
            ClassUtilities.loadResourceAsBytes(null);
            fail("Expected NullPointerException when resourceName is null");
        } catch (NullPointerException expected) {
            // expected
        }

        // 3. Verify that a non‑existent resource throws IllegalArgumentException
        String missingResource = "nonexistent/path/does/not/exist.txt";
        try {
            ClassUtilities.loadResourceAsBytes(missingResource);
            fail("Expected IllegalArgumentException for a missing resource");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
