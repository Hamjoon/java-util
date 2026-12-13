package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_add_17_SBTest {

    @Test
    public void testAdd() {
        // Create a fresh SealableList and verify normal add behavior
        SealableList<String> list = new SealableList<>();
        assertTrue("add should return true for a new element", list.add("first"));
        assertEquals("list size should be 1 after one add", 1, list.size());
        assertEquals("first", list.get(0));

        // Seal the list and verify that add now throws IllegalStateException
        list.seal(); // assuming SealableList provides a seal() method

        try {
            list.add("second");
            fail("Expected IllegalStateException when adding to a sealed list");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes
        }
    }
}
