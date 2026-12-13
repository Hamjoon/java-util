package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_loadResourceAsBytes_15_SDUTest {

    @Test
    public void testLoadResourceAsBytes() {
        // ---- 1. Load an existing resource (the compiled test class itself) ----
        String existingResource = "com/cedarsoftware/util/ClassUtilities_loadResourceAsBytes_15_SDUTest.class";
        byte[] bytes = ClassUtilities.loadResourceAsBytes(existingResource);
        assertNotNull("Resource bytes should not be null", bytes);
        assertTrue("Resource bytes should contain data", bytes.length > 0);

        // ---- 2. Verify that a null argument throws NullPointerException ----
        try {
            ClassUtilities.loadResourceAsBytes(null);
            fail("Expected NullPointerException for null resource name");
        } catch (NullPointerException expected) {
            // expected path
        }

        // ---- 3. Verify that a missing resource throws IllegalArgumentException ----
        try {
            ClassUtilities.loadResourceAsBytes("nonexistent_resource_12345.xyz");
            fail("Expected IllegalArgumentException for missing resource");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
