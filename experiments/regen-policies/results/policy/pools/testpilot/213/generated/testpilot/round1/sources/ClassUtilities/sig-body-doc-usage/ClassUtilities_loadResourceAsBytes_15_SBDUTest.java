package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_loadResourceAsBytes_15_SBDUTest {

    @Test
    public void testLoadResourceAsBytes() {
        // 1. Successful load of a known class‑file resource.
        String knownResource = "com/cedarsoftware/util/ClassUtilities.class";
        byte[] data = ClassUtilities.loadResourceAsBytes(knownResource);
        assertNotNull("Returned byte array should not be null", data);
        assertTrue("Returned byte array should contain data", data.length > 0);

        // 2. Loading a non‑existent resource must throw IllegalArgumentException.
        try {
            ClassUtilities.loadResourceAsBytes("nonexistent_resource_12345.xyz");
            fail("Expected IllegalArgumentException for missing resource");
        } catch (IllegalArgumentException expected) {
            // expected path
        }

        // 3. Passing a null argument must throw NullPointerException.
        try {
            ClassUtilities.loadResourceAsBytes(null);
            fail("Expected NullPointerException for null resource name");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
