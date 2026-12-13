package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;

import static org.junit.Assert.*;

public class SealableList_toString_3_STest {

    @Test
    public void testToString() {
        // Empty list should render as "[]"
        SealableList<Integer> list = new SealableList<>();
        assertEquals("[]", list.toString());

        // Populate the list and verify the string representation matches the standard List format
        list.add(10);
        list.add(20);
        list.add(30);
        assertEquals("[10, 20, 30]", list.toString());

        // Seal the list – the representation must stay the same
        list.seal();
        assertEquals("[10, 20, 30]", list.toString());

        // Attempting to modify a sealed list should throw, but toString must still work
        try {
            list.add(40);
            fail("Expected IllegalStateException when adding to a sealed SealableList");
        } catch (IllegalStateException ignored) {
            // expected
        }
        assertEquals("[10, 20, 30]", list.toString());
    }
}
