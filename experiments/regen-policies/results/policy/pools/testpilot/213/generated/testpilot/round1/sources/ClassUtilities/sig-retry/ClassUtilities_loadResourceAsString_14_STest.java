package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ClassUtilities#loadResourceAsString(String)}.
 */
public class ClassUtilities_loadResourceAsString_14_STest {

    @Test
    public void testLoadResourceAsString_Positive() {
        // Positive case: load a well‑known resource that is packaged with the JAR.
        // META-INF/MANIFEST.MF is present in virtually every JAR and contains the string "Manifest-Version".
        String manifest = ClassUtilities.loadResourceAsString("META-INF/MANIFEST.MF");
        assertNotNull("The manifest resource should be found and not return null.", manifest);
        assertThat("The manifest content should contain the standard header.", manifest,
                Matchers.containsString("Manifest-Version"));
    }

    @Test
    public void testLoadResourceAsString_Negative_MissingResourceThrows() {
        // Negative case: request a resource that does not exist.
        // The contract of loadResourceAsString is to throw IllegalArgumentException when the resource cannot be located.
        try {
            ClassUtilities.loadResourceAsString("this/resource/does/not/exist.txt");
            fail("Expected IllegalArgumentException to be thrown for a missing resource.");
        } catch (IllegalArgumentException expected) {
            // Expected path – optionally verify the message contains the resource name.
            assertTrue("Exception message should contain the missing resource path.",
                    expected.getMessage().contains("this/resource/does/not/exist.txt"));
        }
    }
}
