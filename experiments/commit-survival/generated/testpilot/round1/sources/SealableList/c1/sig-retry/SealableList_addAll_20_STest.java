package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class SealableList_addAll_20_STest {

    @Test
    public void testAddAll() {
        // Create a SealableList with initial elements
        SealableList<Integer> list = new SealableList<Integer>();
        list.add(1);
        list.add(2);
        list.add(3);

        // Add a non‑empty collection at a specific index
        List<Integer> toAdd = Arrays.asList(9, 8);
        boolean changed = list.addAll(1, toAdd);
        assertTrue("addAll should return true when elements are added", changed);
        assertEquals("List content after addAll at index 1",
                Arrays.asList(1, 9, 8, 2, 3), list);

        // Add an empty collection – should return false and not modify the list
        boolean emptyChanged = list.addAll(2, Collections.emptyList());
        assertFalse("addAll should return false when the collection is empty", emptyChanged);
        assertEquals("List should remain unchanged after adding empty collection",
                Arrays.asList(1, 9, 8, 2, 3), list);

        // Seal the list and verify that further modifications throw IllegalStateException
        list.seal(); // make the list immutable
        try {
            list.addAll(0, Arrays.asList(7));
            fail("Expected IllegalStateException when calling addAll on a sealed list");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes
        }
    }
}
