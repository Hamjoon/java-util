package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;

public class SystemUtilities_getEnvironmentVariables_10_SUTest {

    @Test
    public void testGetEnvironmentVariables() {
        // Predicate that selects environment variables whose names start with "JAVA_"
        Map<String, String> filtered = SystemUtilities.getEnvironmentVariables(key -> key.startsWith("JAVA_"));

        // The real environment map for reference
        Map<String, String> real = System.getenv();

        // 1. Every entry returned by the method must satisfy the predicate and match the real value
        for (Map.Entry<String, String> entry : filtered.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();

            assertTrue("Key should start with JAVA_: " + key, key.startsWith("JAVA_"));
            assertEquals("Value for key " + key + " should match System.getenv()", real.get(key), value);
        }

        // 2. Every real environment variable that satisfies the predicate must be present in the result
        for (Map.Entry<String, String> entry : real.entrySet()) {
            String key = entry.getKey();
            if (key.startsWith("JAVA_")) {
                assertTrue("Result should contain key: " + key, filtered.containsKey(key));
                assertEquals("Value for key " + key + " should be identical", entry.getValue(), filtered.get(key));
            }
        }
    }
}
