package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_toString_3_STest {

    @Test
    public void testToString() {
        // Create an empty SealableList and verify its string representation
        SealableList<String> list = new SealableList<>();
        assertEquals("[]", list.toString());

        // Add a few elements and verify the updated representation
        list.add("alpha");
        list.add("beta");
        list.add(null);
        assertEquals("[alpha, beta, null]", list.toString());

        // Seal the list (if the API provides a seal method) and ensure toString is unchanged
        try {
            // The SealableList class provides a seal() method that makes the list immutable.
            // If the method does not exist, this block will simply be ignored.
            list.getClass().getMethod("seal").invoke(list);
        } catch (Exception ignored) {
            // If sealing is not supported in this version, we continue without it.
        }

        // The string representation should remain the same after sealing
        assertEquals("[alpha, beta, null]", list.toString());

        // Attempting to modify a sealed list should throw an exception,
        // but the toString result must stay consistent.
        try {
            list.add("gamma");
            fail("Expected UnsupportedOperationException when adding to a sealed list");
        } catch (UnsupportedOperationException expected) {
            // expected behavior
        }

        // Final verification of toString after the failed modification attempt
        assertEquals("[alpha, beta, null]", list.toString());
    }
}
