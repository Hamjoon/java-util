package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.util.Map;
import java.util.function.Predicate;

import static org.junit.Assert.*;

public class SystemUtilities_getEnvironmentVariables_11_SBDUTest {

    @Test
    public void testGetEnvironmentVariables() {
        // 1. Null filter should return *all* environment variables
        Map<String, String> allVars = SystemUtilities.getEnvironmentVariables(null);
        // System.getenv() returns an unmodifiable map; compare content
        assertEquals("When filter is null the returned map should contain every environment variable",
                System.getenv(), allVars);

        // 2. Predicate that always returns false should yield an empty map
        Predicate<String> alwaysFalse = key -> false;
        Map<String, String> emptyVars = SystemUtilities.getEnvironmentVariables(alwaysFalse);
        assertTrue("Predicate that rejects every key must produce an empty map", emptyVars.isEmpty());

        // 3. Predicate that selects a known prefix (e.g., \"JAVA_\") – the result may be empty
        // but must contain only keys that satisfy the predicate.
        Predicate<String> javaPrefix = key -> key.startsWith("JAVA_");
        Map<String, String> javaVars = SystemUtilities.getEnvironmentVariables(javaPrefix);
        for (String key : javaVars.keySet()) {
            assertTrue("All keys must start with \"JAVA_\"", key.startsWith("JAVA_"));
        }
        // Additionally, ensure that any environment variable that starts with the prefix is present.
        System.getenv().entrySet().stream()
                .filter(e -> e.getKey().startsWith("JAVA_"))
                .forEach(e -> assertTrue("Filtered map must contain key: " + e.getKey(),
                        javaVars.containsKey(e.getKey())));
    }
}
