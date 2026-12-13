package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Predicate;

import static org.junit.Assert.*;

public class SystemUtilities_getEnvironmentVariables_10_SBUTest {

    @Test
    public void testGetEnvironmentVariables() {
        // Prepare a deterministic environment map (LinkedHashMap preserves insertion order)
        LinkedHashMap<String, String> fakeEnv = new LinkedHashMap<>();
        fakeEnv.put("FOO_ONE",   "value1");
        fakeEnv.put("BAR_TWO",   "value2");
        fakeEnv.put("FOO_THREE", "value3");

        // Mock the static System.getenv() call to return our fake map
        try (MockedStatic<System> systemMock = Mockito.mockStatic(System.class)) {
            systemMock.when(System::getenv).thenReturn(fakeEnv);

            // 1) Filtered view – only keys that start with "FOO"
            Predicate<String> fooFilter = key -> key.startsWith("FOO");
            Map<String, String> filtered = SystemUtilities.getEnvironmentVariables(fooFilter);

            // Verify that only the expected entries are present and order is preserved
            assertEquals("Filtered map should contain exactly 2 entries", 2, filtered.size());
            assertTrue("Filtered map must contain FOO_ONE", filtered.containsKey("FOO_ONE"));
            assertTrue("Filtered map must contain FOO_THREE", filtered.containsKey("FOO_THREE"));
            assertFalse("Filtered map must not contain BAR_TWO", filtered.containsKey("BAR_TWO"));

            // Order check – LinkedHashMap preserves insertion order from the source map
            String[] expectedOrder = {"FOO_ONE", "FOO_THREE"};
            assertArrayEquals("Filtered map order should follow source order",
                    expectedOrder,
                    filtered.keySet().toArray());

            // 2) Null filter – should return the whole environment map unchanged
            Map<String, String> all = SystemUtilities.getEnvironmentVariables(null);
            assertEquals("Null filter should return all entries", fakeEnv, all);
            // Ensure the returned map is also a LinkedHashMap (preserves order)
            assertTrue("Returned map should be a LinkedHashMap", all instanceof LinkedHashMap);
        }
    }
}
