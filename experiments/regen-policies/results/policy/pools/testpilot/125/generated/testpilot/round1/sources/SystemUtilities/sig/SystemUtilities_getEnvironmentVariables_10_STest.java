package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Tests for {@link SystemUtilities#getEnvironmentVariables(Predicate)}.
 */
public class SystemUtilities_getEnvironmentVariables_10_STest {

    @Test
    public void testGetEnvironmentVariables() {
        // Predicate that accepts every key – the result should be identical to System.getenv()
        Predicate<String> acceptAll = key -> true;
        Map<String, String> allVars = SystemUtilities.getEnvironmentVariables(acceptAll);
        assertEquals("When the predicate always returns true, the returned map must contain all environment variables.",
                     System.getenv().size(), allVars.size());
        // Verify that a known entry from System.getenv() is present in the result
        for (String key : System.getenv().keySet()) {
            assertTrue("Key '" + key + "' should be present in the returned map.", allVars.containsKey(key));
            assertEquals(System.getenv().get(key), allVars.get(key));
            break; // one verification is enough
        }

        // Predicate that rejects every key – the result must be empty
        Predicate<String> rejectAll = key -> false;
        Map<String, String> noVars = SystemUtilities.getEnvironmentVariables(rejectAll);
        assertTrue("When the predicate always returns false, the returned map must be empty.", noVars.isEmpty());
    }
}
