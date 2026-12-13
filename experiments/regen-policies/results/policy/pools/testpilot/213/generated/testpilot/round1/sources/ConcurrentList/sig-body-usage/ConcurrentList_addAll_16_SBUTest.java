package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ConcurrentList_addAll_16_SBUTest {

    @Test
    public void testAddAll() {
        // Prepare a list with initial elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("a", "b", "c"));

        // Add a non‑empty collection at a valid index
        List<String> toAdd = Arrays.asList("x", "y");
        boolean changed = list.addAll(1, toAdd);
        assertTrue("addAll should report a change when elements are inserted", changed);
        assertEquals("List size should reflect the added elements", 5, list.size());
        assertEquals("Elements must be inserted at the correct position",
                Arrays.asList("a", "x", "y", "b", "c"), list);

        // Adding an empty collection must not modify the list and must return false
        boolean unchanged = list.addAll(2, Collections.emptyList());
        assertFalse("addAll should return false when the collection is empty", unchanged);
        assertEquals("List size must remain unchanged after adding an empty collection", 5, list.size());

        // Adding at an illegal index must throw IndexOutOfBoundsException
        try {
            list.addAll(10, toAdd);
            fail("Expected IndexOutOfBoundsException for index out of range");
        } catch (IndexOutOfBoundsException expected) {
            // Expected exception – test passes
        }
    }
}
