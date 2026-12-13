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
        assertTrue("null map must be empty", MapUtilities.isEmpty(null));
        assertThat("null map must be empty (hamcrest)", MapUtilities.isEmpty(null), Matchers.is(true));

        // an actual empty map should be considered empty
        Map<String, String> emptyMap = new HashMap<>();
        assertTrue("empty map must be empty", MapUtilities.isEmpty(emptyMap));
        assertThat("empty map must be empty (hamcrest)", MapUtilities.isEmpty(emptyMap), Matchers.is(true));

        // a map with at least one entry must not be considered empty
        Map<String, String> nonEmptyMap = new HashMap<>();
        nonEmptyMap.put("key", "value");
        assertFalse("non‑empty map must not be empty", MapUtilities.isEmpty(nonEmptyMap));
        assertThat("non‑empty map must not be empty (hamcrest)", MapUtilities.isEmpty(nonEmptyMap), Matchers.is(false));

        // verify behavior with a Mockito mock (null check is still handled first)
        @SuppressWarnings("unchecked")
        Map<String, String> mockMap = Mockito.mock(Map.class);
        Mockito.when(mockMap.isEmpty()).thenReturn(false);
        assertFalse("mocked non‑empty map must not be empty", MapUtilities.isEmpty(mockMap));
    }
}
