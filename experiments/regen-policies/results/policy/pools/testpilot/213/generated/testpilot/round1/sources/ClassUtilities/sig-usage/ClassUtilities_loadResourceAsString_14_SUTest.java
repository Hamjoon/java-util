package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ClassUtilities#loadResourceAsString(String)}.
 */
public class ClassUtilities_loadResourceAsString_14_SUTest {

    @Test
    public void testLoadResourceAsString() {
        // Positive test – load a known text resource that ships with the library.
        // The Cedar‑Software jar contains a top‑level LICENSE.txt file.
        String license = ClassUtilities.loadResourceAsString("LICENSE.txt");
        assertNotNull("The resource should be found and not return null", license);
        // The license file contains the word "Copyright", verify that it appears.
        assertThat("The content of LICENSE.txt should contain the word 'Copyright'",
                license, Matchers.containsString("Copyright"));

        // Negative test – request a resource that does not exist.
        // The method is expected to throw an IllegalArgumentException (or a subclass of RuntimeException)
        // when the resource cannot be located.
        String missingResourceName = "this_resource_does_not_exist_12345.txt";
        try {
            ClassUtilities.loadResourceAsString(missingResourceName);
            fail("Expected an exception when loading a non‑existent resource");
        } catch (RuntimeException ex) {
            // Verify that the exception message mentions the missing resource name.
            assertThat("Exception message should contain the missing resource name",
                    ex.getMessage(), Matchers.containsString(missingResourceName));
        }
    }
}
