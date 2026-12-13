package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import org.junit.Assume;
import java.util.Map;
import java.util.function.Predicate;
import static org.junit.Assert.*;

public class SystemUtilities_getEnvironmentVariables_11_STest {

    @Test
    public void testGetEnvironmentVariables() {
        // Obtain the current environment map to base our expectations on.
        Map<String, String> currentEnv = System.getenv();

        // If the environment is empty (unlikely on most platforms), skip the test.
        Assume.assumeTrue("Environment must contain at least one variable for this test", !currentEnv.isEmpty());

        // Pick a deterministic key – the first one in the key set.
        String sampleKey = currentEnv.keySet().iterator().next();
        String expectedValue = currentEnv.get(sampleKey);

        // Predicate that only accepts the selected key.
        Predicate<String> filter = key -> sampleKey.equals(key);

        // Invoke the method under test.
        Map<String, String> filtered = SystemUtilities.getEnvironmentVariables(filter);

        // Verify that the result contains exactly the expected entry.
        assertNotNull("Resulting map must not be null", filtered);
        assertEquals("Resulting map must contain exactly one entry", 1, filtered.size());
        assertTrue("Resulting map must contain the sample key", filtered.containsKey(sampleKey));
        assertEquals("Value for the sample key must match the system environment", expectedValue, filtered.get(sampleKey));
    }
}
