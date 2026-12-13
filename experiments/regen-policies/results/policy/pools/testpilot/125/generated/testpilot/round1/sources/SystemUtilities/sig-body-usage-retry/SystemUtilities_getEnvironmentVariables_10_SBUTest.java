package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Predicate;

import static com.github.stefanbirkner.systemlambda.SystemLambda.withEnvironmentVariable;
import static org.junit.Assert.*;

public class SystemUtilities_getEnvironmentVariables_10_SBUTest {

    @Test
    public void testGetEnvironmentVariables() throws Exception {
        // 1) Build a deterministic environment using SystemLambda.
        //    The order of insertion is the order we will later verify.
        Predicate<String> fooFilter = key -> key.startsWith("FOO");

        Map<String, String> filtered = withEnvironmentVariable("FOO_ONE",   "value1")
                .and("BAR_TWO",   "value2")
                .and("FOO_THREE", "value3")
                .execute(() -> SystemUtilities.getEnvironmentVariables(fooFilter));

        // Verify that only the expected entries are present and order is preserved
        assertEquals("Filtered map should contain exactly 2 entries", 2, filtered.size());
        assertTrue("Filtered map must contain FOO_ONE",   filtered.containsKey("FOO_ONE"));
        assertTrue("Filtered map must contain FOO_THREE", filtered.containsKey("FOO_THREE"));
        assertFalse("Filtered map must not contain BAR_TWO", filtered.containsKey("BAR_TWO"));

        // Order check – LinkedHashMap preserves insertion order from the source map
        String[] expectedOrder = {"FOO_ONE", "FOO_THREE"};
        assertArrayEquals("Filtered map order should follow source order",
                expectedOrder,
                filtered.keySet().toArray());

        // 2) Null filter – should return the whole environment map unchanged
        Map<String, String> all = withEnvironmentVariable("FOO_ONE",   "value1")
                .and("BAR_TWO",   "value2")
                .and("FOO_THREE", "value3")
                .execute(() -> SystemUtilities.getEnvironmentVariables(null));

        // Build the expected map in the same insertion order
        LinkedHashMap<String, String> expectedAll = new LinkedHashMap<>();
        expectedAll.put("FOO_ONE",   "value1");
        expectedAll.put("BAR_TWO",   "value2");
        expectedAll.put("FOO_THREE", "value3");

        assertEquals("Null filter should return all entries", expectedAll, all);
        // Ensure the returned map is also a LinkedHashMap (preserves order)
        assertTrue("Returned map should be a LinkedHashMap", all instanceof LinkedHashMap);
    }
}
