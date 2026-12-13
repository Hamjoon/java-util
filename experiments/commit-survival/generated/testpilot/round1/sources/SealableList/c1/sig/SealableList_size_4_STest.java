package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_size_4_STest {

    @Test
    public void testSize() {
        // Create an empty SealableList and verify its initial size
        SealableList<String> list = new SealableList<>();
        assertEquals("New list should be empty", 0, list.size());

        // Add elements and verify size updates correctly
        list.add("first");
        list.add("second");
        list.add("third");
        assertEquals("List should contain three elements", 3, list.size());

        // Seal the list and ensure size remains unchanged
        list.seal();
        assertEquals("Sealed list should retain its size", 3, list.size());

        // Attempting to modify a sealed list should not affect size
        try {
            list.add("fourth");
        } catch (UnsupportedOperationException ignored) {
            // Expected – the list is sealed
        }
        assertEquals("Size should stay the same after a failed add on a sealed list", 3, list.size());
    }
}
