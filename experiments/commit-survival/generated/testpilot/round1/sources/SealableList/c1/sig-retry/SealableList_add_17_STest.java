package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_add_17_STest {

    @Test
    public void testAdd() {
        // SealableList in this version is a raw type (no generic parameters)
        SealableList list = new SealableList();
        assertTrue("List should be empty initially", list.isEmpty());

        // Add an element and verify the operation succeeds
        boolean added = list.add("first");
        assertTrue("add() should return true for a successful insertion", added);
        assertEquals("List size should be 1 after adding an element", 1, list.size());
        assertEquals("The element added should be retrievable at index 0", "first", list.get(0));

        // Seal the list – the seal() method is defined in the Sealable interface,
        // so we cast to that interface to make the call compile.
        ((Sealable) list).seal();

        // Adding after sealing must throw IllegalStateException
        try {
            list.add("second");
            fail("Expected IllegalStateException when adding to a sealed list");
        } catch (IllegalStateException expected) {
            // Expected path – the list is sealed and cannot be modified
        }

        // Verify that the list content has not changed after the failed add
        assertEquals("List size should remain 1 after failed add on sealed list", 1, list.size());
        assertEquals("The original element should still be present", "first", list.get(0));
    }
}
