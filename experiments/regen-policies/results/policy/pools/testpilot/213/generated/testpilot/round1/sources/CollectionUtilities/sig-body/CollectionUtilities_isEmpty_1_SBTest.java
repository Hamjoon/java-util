package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CollectionUtilities_isEmpty_1_SBTest {

    @Test
    public void testIsEmpty() {
        // null collection should be considered empty
        assertTrue(CollectionUtilities.isEmpty(null));

        // empty collections
        assertTrue(CollectionUtilities.isEmpty(Collections.emptyList()));
        assertTrue(CollectionUtilities.isEmpty(Collections.emptySet()));
        assertTrue(CollectionUtilities.isEmpty(new ArrayList<>()));
        assertTrue(CollectionUtilities.isEmpty(new HashSet<>()));

        // non‑empty collections
        List<String> list = new ArrayList<>();
        list.add("item");
        assertFalse(CollectionUtilities.isEmpty(list));

        Set<Integer> set = new HashSet<>(Arrays.asList(1, 2, 3));
        assertFalse(CollectionUtilities.isEmpty(set));
    }
}
