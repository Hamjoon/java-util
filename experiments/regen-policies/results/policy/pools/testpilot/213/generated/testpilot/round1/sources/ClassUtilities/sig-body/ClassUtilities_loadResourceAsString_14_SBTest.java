package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ClassUtilities_loadResourceAsString_14_SBTest {

    @Test
    public void testLoadResourceAsString() {
        // Positive test – load a known class file from the classpath.
        String knownResource = "com/cedarsoftware/util/ClassUtilities.class";
        String result = ClassUtilities.loadResourceAsString(knownResource);
        assertNotNull("Result should not be null for an existing resource", result);
        assertTrue("Resulting string should contain data", result.length() > 0);

        // Negative test – request a resource that does not exist and verify the expected exception.
        String missingResource = "nonexistent/resource/doesNotExist.txt";
        try {
            ClassUtilities.loadResourceAsString(missingResource);
            fail("Expected IllegalArgumentException when loading a missing resource");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the missing resource name.
            assertThat(e.getMessage(), Matchers.containsString(missingResource));
        }
    }
}
