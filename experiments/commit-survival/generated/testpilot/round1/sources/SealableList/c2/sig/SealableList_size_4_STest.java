package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_size_4_STest {

    @Test
    public void testSize() {
        // Create an empty SealableList and verify its size is zero
        SealableList<String> list = new SealableList<>();
        assertEquals("Empty list should have size 0", 0, list.size());

        // Add elements and verify the size updates accordingly
        list.add("first");
        list.add("second");
        assertEquals("List should have size 2 after adding two elements", 2, list.size());

        // Seal the list (makes it immutable) and verify size remains unchanged
        list.seal();
        assertEquals("Sealed list should retain its size", 2, list.size());

        // Attempting to modify a sealed list should throw, but size must stay the same
        try {
            list.add("third");
            fail("Adding to a sealed list should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }
        assertEquals("Size should remain 2 after failed add on sealed list", 2, list.size());
    }
}
