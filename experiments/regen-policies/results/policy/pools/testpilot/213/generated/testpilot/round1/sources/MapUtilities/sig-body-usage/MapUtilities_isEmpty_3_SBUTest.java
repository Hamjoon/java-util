package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.util.Collections;
import org.mockito.Mockito;

public class MapUtilities_isEmpty_3_SBUTest {

    @Test
    public void testIsEmpty() {
        // null map should be considered empty
        assertTrue("null map should be empty", MapUtilities.isEmpty(null));

        // truly empty map instances
        assertTrue("Collections.emptyMap() should be empty", MapUtilities.isEmpty(Collections.emptyMap()));
        Map<String, Integer> emptyHashMap = new HashMap<>();
        assertTrue("new HashMap<>() should be empty", MapUtilities.isEmpty(emptyHashMap));

        // map with a single entry should not be empty
        emptyHashMap.put("key", 1);
        assertFalse("HashMap with one entry should not be empty", MapUtilities.isEmpty(emptyHashMap));

        // Mockito mock to verify that the method delegates to Map.isEmpty()
        @SuppressWarnings("unchecked")
        Map<String, String> mockMap = Mockito.mock(Map.class);
        Mockito.when(mockMap.isEmpty()).thenReturn(true);
        assertTrue("Mocked map returning true for isEmpty() should be reported empty", MapUtilities.isEmpty(mockMap));

        Mockito.when(mockMap.isEmpty()).thenReturn(false);
        assertFalse("Mocked map returning false for isEmpty() should be reported non‑empty", MapUtilities.isEmpty(mockMap));
    }
}
