package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.HashMap;
import java.util.Map;

public class MapUtilities_isEmpty_3_STest {

    @Test
    public void testIsEmpty() {
        // null map should be considered empty
        assertTrue("null map should be considered empty", MapUtilities.isEmpty(null));

        // real empty map
        Map<String, String> empty = new HashMap<>();
        assertTrue("empty map should be considered empty", MapUtilities.isEmpty(empty));

        // real non‑empty map
        Map<String, Integer> nonEmpty = new HashMap<>();
        nonEmpty.put("key", 1);
        assertFalse("non‑empty map should not be considered empty", MapUtilities.isEmpty(nonEmpty));

        // mock map that reports empty
        @SuppressWarnings("unchecked")
        Map<String, String> mockEmpty = (Map<String, String>) Mockito.mock(Map.class);
        Mockito.when(mockEmpty.isEmpty()).thenReturn(true);
        assertTrue("mock empty map should be considered empty", MapUtilities.isEmpty(mockEmpty));

        // mock map that reports non‑empty
        Mockito.when(mockEmpty.isEmpty()).thenReturn(false);
        assertFalse("mock non‑empty map should not be considered empty", MapUtilities.isEmpty(mockEmpty));
    }
}
