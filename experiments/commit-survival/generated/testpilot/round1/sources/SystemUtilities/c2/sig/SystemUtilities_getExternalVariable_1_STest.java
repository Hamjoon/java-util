package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SystemUtilities#getExternalVariable(String)}.
 */
public class SystemUtilities_getExternalVariable_1_STest {

    @Test
    public void testGetExternalVariable() {
        // Use a unique key to avoid colliding with any real system property / env var.
        final String key = "test.external.variable.12345";

        // Preserve any existing value so we can restore it after the test.
        final String original = System.getProperty(key);
        try {
            // Ensure the property is not set initially.
            System.clearProperty(key);
            // The method should return null when nothing is defined.
            assertNull("Expected null when no property or env var is present",
                       SystemUtilities.getExternalVariable(key));

            // Define a system property and verify the method returns it.
            final String expected = "myValue";
            System.setProperty(key, expected);
            String actual = SystemUtilities.getExternalVariable(key);
            assertEquals("Method should return the system property value", expected, actual);

            // Remove the property and verify the method falls back to null again.
            System.clearProperty(key);
            assertNull("Expected null after property removal", SystemUtilities.getExternalVariable(key));
        } finally {
            // Restore the original value (if any) to avoid side‑effects for other tests.
            if (original != null) {
                System.setProperty(key, original);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
