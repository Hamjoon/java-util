package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Map;

public class MapUtilities_get_1_SBUTest {

    @Test
    public void testGet() {
        // Arrange: create a mock map and define its behaviour
        @SuppressWarnings("unchecked")
        Map<String, Integer> mockMap = (Map<String, Integer>) Mockito.mock(Map.class);
        Mockito.when(mockMap.get("present")).thenReturn(42);
        Mockito.when(mockMap.get("missing")).thenReturn(null);
        // Note: no stubbing for "unknown" – it will return null by default

        // Act & Assert: value present in the map
        Integer resultPresent = MapUtilities.get(mockMap, "present", 99);
        assertEquals(Integer.valueOf(42), resultPresent);

        // Act & Assert: key maps to null, default should be returned
        Integer resultMissing = MapUtilities.get(mockMap, "missing", 99);
        assertEquals(Integer.valueOf(99), resultMissing);

        // Act & Assert: key not defined at all, default should be returned
        Integer resultUnknown = MapUtilities.get(mockMap, "unknown", 77);
        assertEquals(Integer.valueOf(77), resultUnknown);

        // Verify that the map's get method was called with the exact keys
        Mockito.verify(mockMap).get("present");
        Mockito.verify(mockMap).get("missing");
        Mockito.verify(mockMap).get("unknown");
    }
}
