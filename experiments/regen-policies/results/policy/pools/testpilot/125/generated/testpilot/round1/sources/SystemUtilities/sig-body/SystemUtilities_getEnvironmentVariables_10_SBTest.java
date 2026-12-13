package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class SystemUtilities_getEnvironmentVariables_10_SBTest {

    @Test
    public void testGetEnvironmentVariables() {
        // 1. When the predicate is null, the method should return a map containing all environment variables.
        Map<String, String> allEnv = SystemUtilities.getEnvironmentVariables(null);
        // Build the expected map using the same logic as the implementation.
        Map<String, String> expectedAll = System.getenv().entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (v1, v2) -> v1,
                        LinkedHashMap::new));

        assertEquals("The map returned with a null predicate should contain all environment variables",
                expectedAll, allEnv);

        // 2. When the predicate always returns false, the result must be an empty map.
        Predicate<String> alwaysFalse = key -> false;
        Map<String, String> emptyEnv = SystemUtilities.getEnvironmentVariables(alwaysFalse);
        assertTrue("The map should be empty when the predicate rejects all keys", emptyEnv.isEmpty());

        // 3. When the predicate always returns true, the result must be identical to the full map.
        Predicate<String> alwaysTrue = key -> true;
        Map<String, String> trueEnv = SystemUtilities.getEnvironmentVariables(alwaysTrue);
        assertEquals("The map returned with a predicate that always returns true should match the full map",
                expectedAll, trueEnv);
    }
}
