package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ClassUtilities_loadResourceAsString_13_SBTest {

    @Test
    public void testLoadResourceAsString() {
        // ----- Positive case: load an existing resource (the ClassUtilities class file) -----
        String existingResource = "com/cedarsoftware/util/ClassUtilities.class";
        String result = ClassUtilities.loadResourceAsString(existingResource);
        assertNotNull("Result should not be null for an existing resource", result);
        assertTrue("Result should contain some data", result.length() > 0);
        // The binary .class file, when interpreted as UTF‑8, will contain the literal "class"
        // (as part of the constant pool). This is a weak but reliable indicator that the
        // content was indeed read.
        assertThat("Result should contain the word \"class\"", result, Matchers.containsString("class"));

        // ----- Negative case: request a non‑existent resource and verify an exception is thrown -----
        String missingResource = "nonexistent_resource_12345.txt";
        try {
            ClassUtilities.loadResourceAsString(missingResource);
            fail("Expected an exception when loading a missing resource");
        } catch (Exception e) {
            // The exact exception type is not part of the public contract, but it should be
            // a RuntimeException (or subclass) with a meaningful message.
            assertTrue("Exception should be a RuntimeException", e instanceof RuntimeException);
            assertThat(e.getMessage(), Matchers.containsString(missingResource));
        }
    }
}
