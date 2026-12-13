package com.cedarsoftware.util;

import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public class SealableList_size_4_STest {

    @Test
    public void testSize() {
        // Create an empty SealableList and verify its initial size
        SealableList list = new SealableList();
        assertEquals("New list should be empty", 0, list.size());

        // Add elements and verify size updates correctly
        list.add("first");
        list.add("second");
        list.add("third");
        assertEquals("List should contain three elements", 3, list.size());

        // Seal the list using the static seal method provided by SealableList
        // (the current version of SealableList does not expose an instance method `seal()`)
        List<String> sealed = SealableList.seal(list);
        assertEquals("Sealed list should retain its size", 3, sealed.size());

        // Attempting to modify a sealed list should throw UnsupportedOperationException
        try {
            sealed.add("fourth");
            fail("Expected UnsupportedOperationException when adding to a sealed list");
        } catch (UnsupportedOperationException ignored) {
            // Expected – the list is sealed
        }

        // Verify the size is unchanged after the failed modification attempt
        assertEquals("Size should stay the same after a failed add on a sealed list", 3, sealed.size());
    }
}
