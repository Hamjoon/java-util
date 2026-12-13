package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_remove_26_SBTest {

    @Test
    public void testRemove() {
        // Create a SealableList and populate it
        SealableList<String> list = new SealableList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // Verify initial state
        assertEquals(3, list.size());
        assertEquals("alpha", list.get(0));
        assertEquals("beta",  list.get(1));
        assertEquals("gamma", list.get(2));

        // Remove the element at index 1 (the middle element)
        String removed = list.remove(1);
        assertEquals("beta", removed);

        // Verify list after removal
        assertEquals(2, list.size());
        assertEquals("alpha", list.get(0));
        assertEquals("gamma", list.get(1));

        // Seal the list and verify that further removal is prohibited
        list.seal();

        try {
            list.remove(0);
            fail("Expected an IllegalStateException when removing from a sealed list");
        } catch (IllegalStateException e) {
            // Expected exception – test passes
        }
    }
}
