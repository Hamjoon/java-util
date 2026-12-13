package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.function.Predicate;

public class SystemUtilities_getEnvironmentVariables_11_SUTest {

    @Test
    public void testGetEnvironmentVariables() {
        // 1. Predicate that accepts everything – the result should be identical to System.getenv()
        Predicate<String> acceptAll = key -> true;
        Map<String, String> allVars = SystemUtilities.getEnvironmentVariables(acceptAll);
        Map<String, String> actualEnv = System.getenv();

        // The returned map must contain exactly the same entries as the real environment map
        assertEquals("Size of filtered map should equal size of System.getenv()", actualEnv.size(), allVars.size());
        assertTrue("All entries from System.getenv() must be present in the filtered map",
                allVars.entrySet().containsAll(actualEnv.entrySet()));

        // 2. Predicate that matches a known key (if present) – e.g., "PATH" on Unix/Windows
        Predicate<String> pathKey = key -> "PATH".equals(key);
        Map<String, String> pathVars = SystemUtilities.getEnvironmentVariables(pathKey);
        if (actualEnv.containsKey("PATH")) {
            assertEquals("When PATH exists, filtered map should contain exactly one entry", 1, pathVars.size());
            assertEquals("Value for PATH should match System.getenv()", actualEnv.get("PATH"), pathVars.get("PATH"));
        } else {
            assertTrue("When PATH does not exist, filtered map should be empty", pathVars.isEmpty());
        }

        // 3. Predicate that matches no keys – the result should be an empty map
        Predicate<String> noneMatch = key -> key.startsWith("NON_EXISTENT_PREFIX_");
        Map<String, String> emptyVars = SystemUtilities.getEnvironmentVariables(noneMatch);
        assertTrue("Predicate that matches no keys should return an empty map", emptyVars.isEmpty());
    }
}
