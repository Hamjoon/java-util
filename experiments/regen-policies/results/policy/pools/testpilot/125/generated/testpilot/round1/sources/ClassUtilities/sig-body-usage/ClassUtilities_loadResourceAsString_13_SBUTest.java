package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ClassUtilities_loadResourceAsString_13_SBUTest {

    @Test
    public void testLoadResourceAsString() {
        // Verify that a known class‑path resource can be read as a UTF‑8 string.
        String manifest = ClassUtilities.loadResourceAsString("META-INF/MANIFEST.MF");
        assertNotNull("The manifest content should not be null", manifest);
        assertThat("The manifest should contain the standard header", manifest,
                Matchers.containsString("Manifest-Version"));

        // Verify that requesting a non‑existent resource results in an IllegalArgumentException.
        String missing = "nonexistent_resource_12345.txt";
        try {
            ClassUtilities.loadResourceAsString(missing);
            fail("Expected IllegalArgumentException when loading a missing resource");
        } catch (IllegalArgumentException e) {
            // Expected path – ensure the exception mentions the missing resource name.
            assertThat(e.getMessage(), Matchers.containsString(missing));
        }
    }
}
