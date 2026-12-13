package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_loadResourceAsBytes_14_SBDTest {

    @Test
    public void testLoadResourceAsBytes() {
        // ----- Successful load -------------------------------------------------
        // Load the bytecode of this test class itself – it is guaranteed to be on the classpath.
        String classResource = ClassUtilities_loadResourceAsBytes_14_SBDTest.class
                .getName()
                .replace('.', '/')
                + ".class";

        byte[] bytes = ClassUtilities.loadResourceAsBytes(classResource);
        assertNotNull("Returned byte array should not be null", bytes);
        assertTrue("Returned byte array should contain data", bytes.length > 0);

        // ----- Null argument ----------------------------------------------------
        try {
            ClassUtilities.loadResourceAsBytes(null);
            fail("Expected NullPointerException for null resource name");
        } catch (NullPointerException ignored) {
            // expected
        }

        // ----- Missing resource -------------------------------------------------
        String missingResource = "this_resource_does_not_exist_12345.xyz";
        try {
            ClassUtilities.loadResourceAsBytes(missingResource);
            fail("Expected IllegalArgumentException for missing resource");
        } catch (IllegalArgumentException ignored) {
            // expected
        }
    }
}
