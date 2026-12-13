package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link ConcurrentList#addAll(java.util.Collection)}.
 */
public class ConcurrentList_addAll_15_SBTest {

    @Test
    public void testAddAll() {
        // Arrange: create a list with some initial elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(1);
        list.add(2);

        // Act: add a non‑empty collection
        List<Integer> toAdd = Arrays.asList(3, 4, 5);
        boolean changed = list.addAll(toAdd);

        // Assert: the method reports a change, size is updated and order is preserved
        assertTrue("addAll should return true when the list changes", changed);
        assertEquals("List size should reflect added elements", 5, list.size());
        assertThat("List contents should be in insertion order",
                list, Matchers.contains(1, 2, 3, 4, 5));

        // Act: add an empty collection
        boolean unchanged = list.addAll(Collections.emptyList());

        // Assert: the method reports no change and the list remains unchanged
        assertFalse("addAll should return false when adding an empty collection", unchanged);
        assertEquals("List size should remain unchanged after adding empty collection", 5, list.size());
        assertThat("List contents should still be in original order",
                list, Matchers.contains(1, 2, 3, 4, 5));
    }
}
