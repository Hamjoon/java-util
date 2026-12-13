package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class ConcurrentList_retainAll_22_SBTest {

    @Test
    public void testRetainAll() {
        // Setup a ConcurrentList with known elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3, 4, 5));

        // 1. retain a subset – should modify the list and return true
        Collection<Integer> subset = Arrays.asList(2, 4, 6);
        boolean changed = list.retainAll(subset);
        assertTrue("retainAll should report a change when elements are removed", changed);
        assertThat("List should contain only the retained elements", list,
                Matchers.containsInAnyOrder(2, 4));

        // 2. retain the same elements again – no modification, should return false
        changed = list.retainAll(subset);
        assertFalse("retainAll should report no change when the list is already a subset", changed);
        assertThat("List should remain unchanged", list,
                Matchers.containsInAnyOrder(2, 4));

        // 3. retain with an empty collection – list becomes empty, should return true
        changed = list.retainAll(Collections.emptyList());
        assertTrue("retainAll should report a change when all elements are removed", changed);
        assertTrue("List should be empty after retaining an empty collection", list.isEmpty());

        // 4. retain on an already empty list – should return false
        changed = list.retainAll(Collections.emptyList());
        assertFalse("retainAll on an empty list should report no change", changed);
        assertTrue("List should still be empty", list.isEmpty());

        // 5. retain with a collection that contains all possible elements – no change
        list.addAll(Arrays.asList(7, 8, 9));
        Collection<Integer> all = Arrays.asList(7, 8, 9, 10);
        changed = list.retainAll(all);
        assertFalse("retainAll should report no change when all elements are retained", changed);
        assertThat("List should still contain the original elements", list,
                Matchers.containsInAnyOrder(7, 8, 9));
    }
}
