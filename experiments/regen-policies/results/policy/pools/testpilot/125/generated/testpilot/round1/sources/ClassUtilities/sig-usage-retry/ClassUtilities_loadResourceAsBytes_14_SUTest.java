package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_loadResourceAsBytes_14_SUTest {

    @Test
    public void testLoadResourceAsBytes() {
        // ------------------------------------------------------------
        // Positive case: load a known class file that must be present on the
        // classpath (the test class itself). The resource name uses '/' as the
        // separator and must be absolute (no leading '/').
        // ------------------------------------------------------------
        String selfResource = "com/cedarsoftware/util/ClassUtilities_loadResourceAsBytes_14_SUTest.class";
        byte[] data = ClassUtilities.loadResourceAsBytes(selfResource);
        assertNotNull("Returned byte array should not be null for existing resource", data);
        assertTrue("Returned byte array should contain data for existing resource", data.length > 0);

        // ------------------------------------------------------------
        // Negative case: request a resource that does not exist. The API
        // contract states that an IllegalArgumentException is thrown.
        // ------------------------------------------------------------
        String missingResource = "this/does/not/exist/foobar.xyz";
        try {
            ClassUtilities.loadResourceAsBytes(missingResource);
            fail("Expected IllegalArgumentException for missing resource");
        } catch (IllegalArgumentException expected) {
            // Verify that the exception message mentions the missing resource name
            assertTrue("Exception message should contain the missing resource name",
                    expected.getMessage().contains(missingResource));
        }

        // ------------------------------------------------------------
        // Edge case: null argument – the current implementation throws
        // NullPointerException, so we assert that behavior.
        // ------------------------------------------------------------
        try {
            ClassUtilities.loadResourceAsBytes(null);
            fail("Expected NullPointerException for null resource name");
        } catch (NullPointerException expected) {
            // No further checks needed; just confirming the exception type.
        }
    }
}
