package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CollectionUtilities_isEmpty_1_SBTest {

    @Test
    public void testIsEmpty() {
        // null collection should be considered empty
        assertTrue("null collection should be empty", CollectionUtilities.isEmpty(null));

        // an empty List should be considered empty
        List<String> emptyList = Collections.emptyList();
        assertTrue("empty list should be empty", CollectionUtilities.isEmpty(emptyList));

        // a non‑empty List should not be considered empty
        List<Integer> nonEmptyList = Arrays.asList(1, 2, 3);
        assertFalse("non‑empty list should not be empty", CollectionUtilities.isEmpty(nonEmptyList));

        // an empty Set should be considered empty
        Set<Object> emptySet = new HashSet<>();
        assertTrue("empty set should be empty", CollectionUtilities.isEmpty(emptySet));

        // a non‑empty Set should not be considered empty
        Set<String> nonEmptySet = new HashSet<>(Arrays.asList("a"));
        assertFalse("non‑empty set should not be empty", CollectionUtilities.isEmpty(nonEmptySet));
    }
}
