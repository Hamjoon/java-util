package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.HashMap;
import java.util.Map;

public class MapUtilities_get_1_SBTest {

    @Test
    public void testGet() {
        // ----- Real map scenarios -----
        Map<String, Integer> realMap = new HashMap<>();
        realMap.put("present", 42);
        realMap.put("nullValue", null);

        // key present with non‑null value -> returns the value
        assertEquals(Integer.valueOf(42), MapUtilities.get(realMap, "present", 99));

        // key absent -> returns the default
        assertEquals(Integer.valueOf(99), MapUtilities.get(realMap, "missing", 99));

        // key present with null value -> returns the default
        assertEquals(Integer.valueOf(99), MapUtilities.get(realMap, "nullValue", 99));

        // ----- Mock map scenario (verifying interaction) -----
        @SuppressWarnings("unchecked")
        Map<String, String> mockMap = (Map<String, String>) Mockito.mock(Map.class);
        Mockito.when(mockMap.get("key")).thenReturn("value");

        // Should return the value supplied by the mock
        assertEquals("value", MapUtilities.get(mockMap, "key", "default"));

        // Verify that Map.get was called exactly once with the expected key
        Mockito.verify(mockMap, Mockito.times(1)).get("key");
    }
}
