package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.util.Map;
import java.util.function.Predicate;

import static org.junit.Assert.*;

public class SystemUtilities_getEnvironmentVariables_11_SBDTest {

    @Test
    public void testGetEnvironmentVariables() {
        // 1. Null predicate should return a map equal to the real environment map
        Map<String, String> all = SystemUtilities.getEnvironmentVariables(null);
        assertEquals("When filter is null, the returned map must contain all environment variables",
                System.getenv(), all);

        // 2. Predicate that selects keys starting with "JAVA"
        Predicate<String> javaPrefix = key -> key != null && key.startsWith("JAVA");
        Map<String, String> javaVars = SystemUtilities.getEnvironmentVariables(javaPrefix);

        // Every entry in the result must satisfy the predicate
        for (Map.Entry<String, String> entry : javaVars.entrySet()) {
            assertTrue("Key '" + entry.getKey() + "' should start with 'JAVA'",
                    entry.getKey().startsWith("JAVA"));
        }

        // All environment variables that start with "JAVA" must be present in the result
        System.getenv().entrySet().stream()
                .filter(e -> e.getKey().startsWith("JAVA"))
                .forEach(e -> assertTrue("Result map should contain key '" + e.getKey() + "'",
                        javaVars.containsKey(e.getKey())));

        // 3. Predicate that never matches should yield an empty map
        Predicate<String> neverMatch = key -> false;
        Map<String, String> empty = SystemUtilities.getEnvironmentVariables(neverMatch);
        assertTrue("Predicate that never matches must produce an empty map", empty.isEmpty());
    }
}
