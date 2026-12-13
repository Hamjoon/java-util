package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_isEmpty_5_SBTest {

    @Test
    public void testIsEmpty() {
        // Create an empty SealableList
        SealableList<String> list = new SealableList<>();

        // The list should report as empty initially
        assertTrue("Newly created list should be empty", list.isEmpty());

        // Add an element and verify that the list is no longer empty
        list.add("first");
        assertFalse("List should not be empty after adding an element", list.isEmpty());

        // Remove the element and verify that it becomes empty again
        list.remove("first");
        assertTrue("List should be empty after removing the only element", list.isEmpty());

        // Seal the list (should not affect emptiness) and verify again
        list.seal();
        assertTrue("Sealed empty list should still report as empty", list.isEmpty());

        // Add another element after sealing should throw an exception,
        // but we only care that isEmpty reflects the state before the exception.
        try {
            list.add("second");
            fail("Adding to a sealed list should throw an IllegalStateException");
        } catch (IllegalStateException ignored) {
            // Expected behavior
        }
        // The list should still be empty because the add failed
        assertTrue("List should remain empty after failed add to sealed list", list.isEmpty());
    }
}
