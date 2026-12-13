package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.function.Predicate;

public class SystemUtilities_getEnvironmentVariables_11_SBTest {

    @Test
    public void testGetEnvironmentVariables() {
        // 1. Null predicate should return a map identical to System.getenv()
        Map<String, String> all = SystemUtilities.getEnvironmentVariables(null);
        assertEquals("Map size should match System.getenv()", System.getenv().size(), all.size());
        assertTrue("All entries should be present", all.entrySet().containsAll(System.getenv().entrySet()));

        // 2. Filtered predicate – only keys that start with "JAVA"
        Predicate<String> startsWithJava = key -> key != null && key.startsWith("JAVA");
        Map<String, String> filtered = SystemUtilities.getEnvironmentVariables(startsWithJava);

        // Every key in the result must satisfy the predicate
        for (String key : filtered.keySet()) {
            assertTrue("Key should start with JAVA: " + key, startsWithJava.test(key));
        }

        // Values must match the original environment
        for (String key : filtered.keySet()) {
            assertEquals("Value must match System.getenv()", System.getenv().get(key), filtered.get(key));
        }

        // 3. Verify that the order of entries is the same as the order produced by the stream
        List<String> expectedOrder = new ArrayList<>();
        for (Map.Entry<String, String> entry : System.getenv().entrySet()) {
            if (startsWithJava.test(entry.getKey())) {
                expectedOrder.add(entry.getKey());
            }
        }
        List<String> actualOrder = new ArrayList<>(filtered.keySet());
        assertEquals("Insertion order must be preserved", expectedOrder, actualOrder);
    }
}
