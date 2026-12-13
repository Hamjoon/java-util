package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import java.util.Map;
import java.util.function.Predicate;
import static org.junit.Assert.*;

public class SystemUtilities_getEnvironmentVariables_11_SDTest {

    @Test
    public void testGetEnvironmentVariables() {
        // 1. Predicate that accepts every key – the result should be identical to System.getenv()
        Predicate<String> acceptAll = key -> true;
        Map<String, String> allVars = SystemUtilities.getEnvironmentVariables(acceptAll);
        assertNotNull("Resulting map must not be null", allVars);
        Map<String, String> actualEnv = System.getenv();
        assertEquals("Map size should match the real environment size", actualEnv.size(), allVars.size());
        assertTrue("All entries from System.getenv() must be present", allVars.entrySet().containsAll(actualEnv.entrySet()));

        // 2. Predicate that matches a key that is guaranteed not to exist – the result should be empty
        Predicate<String> matchNone = key -> "THIS_KEY_SHOULD_NOT_EXIST_12345".equals(key);
        Map<String, String> noVars = SystemUtilities.getEnvironmentVariables(matchNone);
        assertNotNull("Resulting map must not be null even when no entries match", noVars);
        assertTrue("Map should be empty when predicate matches no keys", noVars.isEmpty());
    }
}
