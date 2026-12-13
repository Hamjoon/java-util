package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Tests for {@link SystemUtilities#getEnvironmentVariables(java.util.function.Predicate)}.
 */
public class SystemUtilities_getEnvironmentVariables_10_SDTest {

    @Test
    public void testGetEnvironmentVariables() {
        // Predicate that accepts every key – the result should be identical to System.getenv()
        Predicate<String> acceptAll = key -> true;
        Map<String, String> allVars = SystemUtilities.getEnvironmentVariables(acceptAll);
        assertEquals("When the predicate always returns true, the map should contain all environment variables",
                     System.getenv(), allVars);

        // Predicate that rejects every key – the result should be an empty map
        Predicate<String> rejectAll = key -> false;
        Map<String, String> noVars = SystemUtilities.getEnvironmentVariables(rejectAll);
        assertTrue("When the predicate always returns false, the map should be empty", noVars.isEmpty());

        // Additional sanity check: the returned map should be a new mutable map (not the original unmodifiable map)
        // Attempt to put a dummy entry and verify it does not affect the original environment.
        try {
            allVars.put("DUMMY_TEST_KEY", "DUMMY_VALUE");
            assertFalse("The dummy key should not appear in the real environment map",
                        System.getenv().containsKey("DUMMY_TEST_KEY"));
        } finally {
            // Clean up the dummy entry if the map is mutable
            allVars.remove("DUMMY_TEST_KEY");
        }
    }
}
