package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.Collections;

public class ConcurrentList_retainAll_22_SBUTest {

    @Test
    public void testRetainAll() {
        // Setup a list with several elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3, 4));

        // Retain a subset that is present – the list should change
        boolean changed = list.retainAll(Arrays.asList(2, 3));
        assertTrue("retainAll should report a change when elements are removed", changed);
        assertEquals("List should contain only the retained elements", 2, list.size());
        assertThat("List contents after retainAll", list, Matchers.contains(2, 3));

        // Retain the same subset again – no change expected
        boolean unchanged = list.retainAll(Arrays.asList(2, 3));
        assertFalse("retainAll should report no change when the list is already a subset", unchanged);
        assertEquals("List size should remain unchanged", 2, list.size());
        assertThat("List contents should stay the same", list, Matchers.contains(2, 3));

        // Retain an empty collection – the list should become empty
        boolean cleared = list.retainAll(Collections.emptyList());
        assertTrue("retainAll should report a change when all elements are removed", cleared);
        assertTrue("List should be empty after retaining an empty collection", list.isEmpty());
    }
}
