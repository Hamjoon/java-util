package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Tests for {@link SystemUtilities#getEnvironmentVariables(java.util.function.Predicate)}.
 */
public class SystemUtilities_getEnvironmentVariables_10_SBDUTest {

    @Test
    public void testGetEnvironmentVariables() {
        // 1. Null filter should return a map containing *all* environment variables.
        Map<String, String> allVars = SystemUtilities.getEnvironmentVariables(null);
        Map<String, String> actualEnv = System.getenv();
        assertEquals("Map size should match System.getenv()", actualEnv.size(), allVars.size());
        assertTrue("All entries from System.getenv() must be present", allVars.entrySet().containsAll(actualEnv.entrySet()));

        // 2. Predicate that always returns false should yield an empty map.
        Predicate<String> never = key -> false;
        Map<String, String> none = SystemUtilities.getEnvironmentVariables(never);
        assertTrue("Map should be empty when predicate always returns false", none.isEmpty());

        // 3. Predicate that selects keys starting with "JAVA_" (common on many JVMs).
        Predicate<String> javaPrefix = key -> key.startsWith("JAVA_");
        Map<String, String> javaVars = SystemUtilities.getEnvironmentVariables(javaPrefix);
        // Verify that every key in the result satisfies the predicate.
        for (String key : javaVars.keySet()) {
            assertTrue("Key should start with JAVA_", javaPrefix.test(key));
        }
        // Verify that the result matches a manual filter of System.getenv().
        Map<String, String> expectedJavaVars = System.getenv().entrySet().stream()
                .filter(e -> javaPrefix.test(e.getKey()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (v1, v2) -> v1
                ));
        assertEquals("Filtered map should match manual filtering", expectedJavaVars, javaVars);
    }
}
