package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

public class MapUtilities_isEmpty_3_SBTest {

    @Test
    public void testIsEmpty() {
        // null map should be considered empty
        assertTrue("null map should be empty", MapUtilities.isEmpty(null));

        // an actual empty map should be considered empty
        Map<String, String> emptyMap = new HashMap<>();
        assertTrue("empty map should be empty", MapUtilities.isEmpty(emptyMap));

        // a map with at least one entry should not be empty
        Map<String, String> nonEmptyMap = new HashMap<>();
        nonEmptyMap.put("key", "value");
        assertFalse("non‑empty map should not be empty", MapUtilities.isEmpty(nonEmptyMap));

        // using a Mockito mock to verify that the method delegates to Map.isEmpty()
        @SuppressWarnings("unchecked")
        Map<Object, Object> mockMap = Mockito.mock(Map.class);
        Mockito.when(mockMap.isEmpty()).thenReturn(true);
        assertTrue("mocked empty map should be empty", MapUtilities.isEmpty(mockMap));

        Mockito.when(mockMap.isEmpty()).thenReturn(false);
        assertFalse("mocked non‑empty map should not be empty", MapUtilities.isEmpty(mockMap));
    }
}
