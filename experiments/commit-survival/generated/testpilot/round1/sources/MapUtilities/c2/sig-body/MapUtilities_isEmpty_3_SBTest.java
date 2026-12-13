package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;
import java.util.HashMap;

public class MapUtilities_isEmpty_3_SBTest {

    @Test
    public void testIsEmpty() {
        // Case 1: null map should be considered empty
        Map<?, ?> nullMap = null;
        assertTrue("null map should be empty", MapUtilities.isEmpty(nullMap));

        // Case 2: an explicitly created empty map should be considered empty
        Map<String, String> emptyMap = new HashMap<>();
        assertTrue("empty map should be empty", MapUtilities.isEmpty(emptyMap));

        // Case 3: a map containing at least one entry should not be considered empty
        Map<String, Integer> nonEmptyMap = new HashMap<>();
        nonEmptyMap.put("key", 42);
        assertFalse("non‑empty map should not be empty", MapUtilities.isEmpty(nonEmptyMap));

        // Additional verification using Hamcrest for completeness
        assertThat("null map is empty", MapUtilities.isEmpty(nullMap), Matchers.is(true));
        assertThat("empty map is empty", MapUtilities.isEmpty(emptyMap), Matchers.is(true));
        assertThat("non‑empty map is not empty", MapUtilities.isEmpty(nonEmptyMap), Matchers.is(false));
    }
}
