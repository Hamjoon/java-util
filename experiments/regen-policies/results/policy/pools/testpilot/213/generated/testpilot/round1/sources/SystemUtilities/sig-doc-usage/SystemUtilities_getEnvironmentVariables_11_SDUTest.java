package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.function.Predicate;

/**
 * Tests for {@link SystemUtilities#getEnvironmentVariables(java.util.function.Predicate)}.
 */
public class SystemUtilities_getEnvironmentVariables_11_SDUTest {

    @Test
    public void testGetEnvironmentVariables() {
        // Obtain the full environment map directly from the JDK.
        Map<String, String> fullEnv = System.getenv();
        assertFalse("The test environment must contain at least one variable", fullEnv.isEmpty());

        // Pick an arbitrary key from the real environment – this makes the test independent of OS.
        String sampleKey = fullEnv.keySet().iterator().next();
        String expectedValue = fullEnv.get(sampleKey);
        assertNotNull("Sample environment variable value must not be null", expectedValue);

        // Build a predicate that only matches the chosen key.
        Predicate<String> filter = key -> key.equals(sampleKey);

        // Invoke the method under test.
        Map<String, String> filteredEnv = SystemUtilities.getEnvironmentVariables(filter);

        // Verify that the result contains exactly the expected entry.
        assertEquals("Filtered map should contain exactly one entry", 1, filteredEnv.size());
        assertTrue("Filtered map should contain the sample key", filteredEnv.containsKey(sampleKey));
        assertEquals("Value for the sample key should match the system environment",
                     expectedValue, filteredEnv.get(sampleKey));
    }
}
