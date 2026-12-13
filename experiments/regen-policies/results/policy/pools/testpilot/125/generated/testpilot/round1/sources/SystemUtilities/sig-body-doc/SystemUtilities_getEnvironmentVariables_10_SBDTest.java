package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import java.util.Map;
import java.util.function.Predicate;
import static org.junit.Assert.*;

public class SystemUtilities_getEnvironmentVariables_10_SBDTest {

    @Test
    public void testGetEnvironmentVariables() {
        // 1. Null filter should return a map that mirrors System.getenv()
        Map<String, String> allEnv = SystemUtilities.getEnvironmentVariables(null);
        Map<String, String> actualEnv = System.getenv();

        // The returned map must contain exactly the same entries as System.getenv()
        assertEquals("Map size should match System.getenv()", actualEnv.size(), allEnv.size());
        assertTrue("All entries from System.getenv() must be present",
                allEnv.entrySet().containsAll(actualEnv.entrySet()));

        // 2. A predicate that rejects every key should yield an empty map
        Predicate<String> rejectAll = key -> false;
        Map<String, String> filteredEnv = SystemUtilities.getEnvironmentVariables(rejectAll);
        assertTrue("Filtered map should be empty when predicate rejects all keys", filteredEnv.isEmpty());
    }
}
