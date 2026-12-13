package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ClassUtilities_loadResourceAsBytes_14_SBUTest {

    @Test
    public void testLoadResourceAsBytes() {
        // Verify that a known class file can be loaded as bytes
        byte[] data = ClassUtilities.loadResourceAsBytes("com/cedarsoftware/util/ClassUtilities.class");
        assertNotNull("Returned byte array should not be null", data);
        assertTrue("Returned byte array should contain data", data.length > 0);

        // Verify that a missing resource triggers the expected exception
        try {
            ClassUtilities.loadResourceAsBytes("nonexistent_resource_12345.xyz");
            fail("Expected IllegalArgumentException for missing resource");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Resource not found"));
        }
    }
}
