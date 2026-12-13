package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ConcurrentList_addAll_15_STest {

    @Test
    public void testAddAll() {
        // Create an empty ConcurrentList of Integer
        ConcurrentList<Integer> list = new ConcurrentList<>();

        // Verify that the list starts empty
        assertTrue(list.isEmpty());

        // Add a non‑empty collection
        List<Integer> toAdd = Arrays.asList(1, 2, 3);
        boolean changed = list.addAll(toAdd);
        assertTrue("addAll should return true when the list changes", changed);
        assertEquals("List size should reflect added elements", 3, list.size());
        assertThat("List contents should match the added collection in order",
                list, Matchers.contains(1, 2, 3));

        // Add an empty collection – should not change the list
        boolean changedEmpty = list.addAll(Collections.emptyList());
        assertFalse("addAll should return false when adding an empty collection", changedEmpty);
        assertEquals("List size should remain unchanged after adding empty collection", 3, list.size());

        // Adding a null collection should throw NullPointerException
        try {
            list.addAll(null);
            fail("Expected NullPointerException when adding a null collection");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
