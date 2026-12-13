package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CollectionUtilities_isEmpty_1_SDTest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertTrue("null collection should be empty", CollectionUtilities.isEmpty(null));

        // an empty List should be considered empty
        List<String> emptyList = new ArrayList<>();
        assertTrue("empty List should be empty", CollectionUtilities.isEmpty(emptyList));

        // a non‑empty List should not be considered empty
        List<String> nonEmptyList = new ArrayList<>();
        nonEmptyList.add("item");
        assertFalse("non‑empty List should not be empty", CollectionUtilities.isEmpty(nonEmptyList));

        // an empty Set should be considered empty
        Set<Integer> emptySet = new HashSet<>();
        assertTrue("empty Set should be empty", CollectionUtilities.isEmpty(emptySet));

        // a non‑empty Set should not be considered empty
        Set<Integer> nonEmptySet = new HashSet<>(Arrays.asList(1, 2, 3));
        assertFalse("non‑empty Set should not be empty", CollectionUtilities.isEmpty(nonEmptySet));

        // an empty Map's values collection should be considered empty
        Map<String, String> emptyMap = new HashMap<>();
        assertTrue("empty Map values collection should be empty", CollectionUtilities.isEmpty(emptyMap.values()));

        // a non‑empty Map's values collection should not be considered empty
        Map<String, String> nonEmptyMap = new HashMap<>();
        nonEmptyMap.put("k", "v");
        assertFalse("non‑empty Map values collection should not be empty", CollectionUtilities.isEmpty(nonEmptyMap.values()));
    }
}
