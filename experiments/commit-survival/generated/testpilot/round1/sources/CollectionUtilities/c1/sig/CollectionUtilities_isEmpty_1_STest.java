package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CollectionUtilities_isEmpty_1_STest {

    @Test
    public void testIsEmpty() {
        // null collection should be considered empty
        assertTrue("null collection should be considered empty",
                CollectionUtilities.isEmpty(null));

        // empty list
        List<String> emptyList = Collections.emptyList();
        assertTrue("empty list should be considered empty",
                CollectionUtilities.isEmpty(emptyList));

        // non‑empty list
        List<Integer> list = new ArrayList<>();
        list.add(1);
        assertFalse("list with elements should not be empty",
                CollectionUtilities.isEmpty(list));

        // empty set
        Set<Object> emptySet = new HashSet<>();
        assertTrue("empty set should be considered empty",
                CollectionUtilities.isEmpty(emptySet));

        // non‑empty set
        Set<String> set = new HashSet<>();
        set.add("a");
        assertFalse("set with elements should not be empty",
                CollectionUtilities.isEmpty(set));
    }
}
