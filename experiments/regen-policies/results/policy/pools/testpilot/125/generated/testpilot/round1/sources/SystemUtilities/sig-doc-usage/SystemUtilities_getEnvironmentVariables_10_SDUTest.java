package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.function.Predicate;

public class SystemUtilities_getEnvironmentVariables_10_SDUTest {

    @Test
    public void testGetEnvironmentVariables() {
        // 1. Retrieve all environment variables (no filtering)
        Map<String, String> allVars = SystemUtilities.getEnvironmentVariables(k -> true);
        assertNotNull("The returned map should never be null", allVars);
        assertFalse("The environment should contain at least one variable", allVars.isEmpty());

        // Pick an arbitrary key that is guaranteed to exist in the map
        String anyKey = allVars.keySet().iterator().next();
        String expectedValue = System.getenv(anyKey);
        assertEquals("Value from SystemUtilities must match System.getenv", expectedValue, allVars.get(anyKey));

        // 2. Retrieve a single known variable using a predicate that matches only that key
        Predicate<String> singleKeyPredicate = k -> k.equals(anyKey);
        Map<String, String> singleVar = SystemUtilities.getEnvironmentVariables(singleKeyPredicate);
        assertEquals("Filtered map should contain exactly one entry", 1, singleVar.size());
        assertTrue("Filtered map must contain the expected key", singleVar.containsKey(anyKey));
        assertEquals("Filtered value must match System.getenv", expectedValue, singleVar.get(anyKey));

        // 3. Retrieve with a predicate that matches nothing – expect an empty map
        Map<String, String> emptyResult = SystemUtilities.getEnvironmentVariables(k -> false);
        assertNotNull("Result should never be null even when filtered out", emptyResult);
        assertTrue("Result should be empty when predicate matches nothing", emptyResult.isEmpty());
    }
}
