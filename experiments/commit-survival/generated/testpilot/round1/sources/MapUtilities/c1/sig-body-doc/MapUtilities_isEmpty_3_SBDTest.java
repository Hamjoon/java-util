package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapUtilities#isEmpty(Map)}.
 */
public class MapUtilities_isEmpty_3_SBDTest {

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

        // Mockito mock returning false for isEmpty()
        Map mockNonEmpty = Mockito.mock(Map.class);
        Mockito.when(mockNonEmpty.isEmpty()).thenReturn(false);
        assertFalse("mocked non‑empty map should not be empty", MapUtilities.isEmpty(mockNonEmpty));

        // Mockito mock returning true for isEmpty()
        Map mockEmpty = Mockito.mock(Map.class);
        Mockito.when(mockEmpty.isEmpty()).thenReturn(true);
        assertTrue("mocked empty map should be empty", MapUtilities.isEmpty(mockEmpty));
    }
}
