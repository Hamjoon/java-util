package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SealableList_remove_18_SBTest {

    @Test
    public void testRemove() {
        // Create a SealableList and populate it
        SealableList<String> list = new SealableList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // Removing an existing element should return true and actually remove it
        assertTrue("Existing element should be removed", list.remove("beta"));
        assertFalse("Removed element should no longer be present", list.contains("beta"));
        assertEquals("List size should decrease after removal", 2, list.size());

        // Removing a non‑existing element should return false and leave the list unchanged
        assertFalse("Non‑existing element removal should return false", list.remove("delta"));
        assertEquals("List size should stay the same after failed removal", 2, list.size());

        // Seal the list and verify that any further modification attempts throw
        list.seal();
        try {
            list.remove("alpha");
            fail("Expected IllegalStateException when removing from a sealed list");
        } catch (IllegalStateException e) {
            // Expected exception – test passes
        }

        // Ensure the list content is still intact after the failed removal attempt
        assertTrue("List should still contain 'alpha' after failed removal", list.contains("alpha"));
        assertTrue("List should still contain 'gamma' after failed removal", list.contains("gamma"));
    }
}
