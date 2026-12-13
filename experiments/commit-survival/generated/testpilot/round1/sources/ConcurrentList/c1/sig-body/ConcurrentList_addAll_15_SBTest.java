package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ConcurrentList_addAll_15_SBTest {

    @Test
    public void testAddAll() {
        // Create a ConcurrentList with some initial elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(1);
        list.add(2);

        // Add a non‑empty collection
        List<Integer> toAdd = Arrays.asList(3, 4);
        boolean changed = list.addAll(toAdd);
        assertTrue("addAll should return true when the list is modified", changed);
        assertEquals("List size should reflect added elements", 4, list.size());
        assertThat("Elements should be appended in order", list, Matchers.contains(1, 2, 3, 4));

        // Add an empty collection – should not modify the list
        boolean unchanged = list.addAll(Collections.emptyList());
        assertFalse("addAll should return false when the collection is empty", unchanged);
        assertEquals("List size should remain unchanged after adding empty collection", 4, list.size());

        // Adding a null collection should throw NullPointerException
        try {
            list.addAll(null);
            fail("addAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
