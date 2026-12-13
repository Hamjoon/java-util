package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_size_4_SBTest {

    @Test
    public void testSize() {
        // Create an empty SealableList and verify its initial size is zero
        SealableList<String> list = new SealableList<String>();
        assertEquals("Initial size should be 0", 0, list.size());

        // Add elements and verify the size updates accordingly
        list.add("first");
        assertEquals("Size should be 1 after adding one element", 1, list.size());

        list.add("second");
        list.add("third");
        assertEquals("Size should be 3 after adding three elements", 3, list.size());

        // Remove an element and verify the size decreases
        list.remove("second");
        assertEquals("Size should be 2 after removing one element", 2, list.size());

        // Clear the list and verify the size returns to zero
        list.clear();
        assertEquals("Size should be 0 after clearing the list", 0, list.size());
    }
}
