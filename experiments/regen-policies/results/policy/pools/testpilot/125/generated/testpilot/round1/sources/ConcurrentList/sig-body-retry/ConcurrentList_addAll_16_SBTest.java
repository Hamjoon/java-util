package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Collection;
import java.util.ArrayList;

public class ConcurrentList_addAll_16_SBTest {

    @Test
    public void testAddAll() {
        // Initialise a ConcurrentList with three elements.
        // Use a mutable backing list (ArrayList) because Arrays.asList returns a fixed‑size list
        // which would cause UnsupportedOperationException when addAll is invoked.
        ConcurrentList<Integer> list = new ConcurrentList<>(new ArrayList<>(Arrays.asList(1, 2, 3)));

        // Prepare a collection to insert.
        List<Integer> toAdd = Arrays.asList(9, 8);

        // Insert at index 1 and verify the operation reports a change.
        boolean changed = list.addAll(1, toAdd);
        assertTrue("addAll should return true when elements are added", changed);
        // Verify the resulting order.
        assertThat(list, Matchers.contains(1, 9, 8, 2, 3));

        // Attempt to add an empty collection; the method should return false
        // and the list must stay unchanged.
        Collection<Integer> empty = Collections.emptyList();
        boolean unchanged = list.addAll(2, empty);
        assertFalse("addAll should return false when the collection is empty", unchanged);
        // List content must be identical to the previous state.
        assertThat(list, Matchers.contains(1, 9, 8, 2, 3));
    }
}
