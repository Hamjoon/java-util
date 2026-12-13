package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.*;

public class CollectionUtilities_isEmpty_1_SBDTest {

    @Test
    public void testIsEmpty() {
        // Null collection should be considered empty
        assertTrue("null collection should be empty", CollectionUtilities.isEmpty(null));

        // Empty collections of different types should be considered empty
        assertTrue("empty List should be empty", CollectionUtilities.isEmpty(Collections.emptyList()));
        assertTrue("empty Set should be empty", CollectionUtilities.isEmpty(new HashSet<>()));
        assertTrue("empty Queue should be empty", CollectionUtilities.isEmpty(new ArrayDeque<>()));

        // Non‑empty collections should not be considered empty
        List<String> list = new ArrayList<>();
        list.add("element");
        assertFalse("non‑empty List should not be empty", CollectionUtilities.isEmpty(list));

        Set<Integer> set = new HashSet<>();
        set.add(42);
        assertFalse("non‑empty Set should not be empty", CollectionUtilities.isEmpty(set));

        Queue<Double> queue = new LinkedList<>();
        queue.add(3.14);
        assertFalse("non‑empty Queue should not be empty", CollectionUtilities.isEmpty(queue));
    }
}
