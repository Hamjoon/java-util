package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

/**
 * Tests for {@link SealableList#remove(Object)}.
 */
public class SealableList_remove_18_STest {

    @Test
    public void testRemove() {
        // Create a SealableList and populate it
        SealableList<Integer> list = new SealableList<>();
        list.addAll(Arrays.asList(1, 2, 3, 4, 5));

        // Removing an existing element should return true and shrink the list
        assertTrue("remove should return true for existing element", list.remove(Integer.valueOf(3)));
        assertEquals("size should decrease after removal", 4, list.size());
        assertFalse("list should no longer contain the removed element", list.contains(3));

        // Removing a non‑existing element should return false and leave the list unchanged
        assertFalse("remove should return false for absent element", list.remove(Integer.valueOf(99)));
        assertEquals("size should stay the same after failed removal", 4, list.size());

        // Seal the list – further modifications must be prohibited
        list.seal();

        // Attempting to remove after sealing should throw UnsupportedOperationException
        try {
            list.remove(Integer.valueOf(2));
            fail("Expected UnsupportedOperationException when removing from a sealed list");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }
    }
}
