package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;

/**
 * Tests for {@link SealableList#remove(Object)}.
 */
public class SealableList_remove_18_SBTest {

    @Test
    public void testRemove() {
        // Create a SealableList with some initial elements.
        SealableList<String> list = new SealableList<>(new ArrayList<>(Arrays.asList("alpha", "beta", "gamma")));

        // Verify that remove works when the list is not sealed.
        assertTrue("Element should be removed", list.remove("beta"));
        assertFalse("Removed element should no longer be present", list.contains("beta"));
        assertEquals("List size should shrink after removal", 2, list.size());

        // Attempt to remove an element that is not present – should return false.
        assertFalse("Removing a non‑existent element should return false", list.remove("delta"));

        // Seal the list and verify that further removal attempts throw an exception.
        list.seal();

        try {
            list.remove("alpha");
            fail("Expected IllegalStateException when removing from a sealed list");
        } catch (IllegalStateException expected) {
            // Expected path – the list is sealed.
        }

        // Ensure the list content is unchanged after the failed removal attempt.
        assertTrue("List should still contain 'alpha' after failed removal", list.contains("alpha"));
        assertEquals("List size should remain unchanged after failed removal", 2, list.size());
    }
}
