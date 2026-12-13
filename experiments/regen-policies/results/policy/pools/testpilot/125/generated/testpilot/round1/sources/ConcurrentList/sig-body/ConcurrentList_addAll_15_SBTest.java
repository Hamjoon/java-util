package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

/**
 * Tests for {@link ConcurrentList#addAll(Collection)}.
 */
public class ConcurrentList_addAll_15_SBTest {

    @Test
    public void testAddAll() {
        // Create a list with some initial elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(1);
        list.add(2);
        assertEquals(2, list.size());

        // Add a non‑empty collection
        Collection<Integer> toAdd = Arrays.asList(3, 4);
        boolean changed = list.addAll(toAdd);
        assertTrue("addAll should return true when the list is modified", changed);
        assertEquals("List size should reflect added elements", 4, list.size());
        assertThat("List contents should be in insertion order", list,
                Matchers.contains(1, 2, 3, 4));

        // Add an empty collection – should not modify the list
        Collection<Integer> empty = Collections.emptyList();
        boolean unchanged = list.addAll(empty);
        assertFalse("addAll should return false when the collection is empty", unchanged);
        assertEquals("List size must remain unchanged after adding empty collection", 4, list.size());
        assertThat("List contents must stay the same after adding empty collection", list,
                Matchers.contains(1, 2, 3, 4));
    }
}
