package com.cedarsoftware.util;

import org.junit.Test;

import static org.junit.Assert.*;

public class SealableList_toString_3_STest {

    @Test
    public void testToString() {
        // Empty list should render as "[]"
        SealableList list = new SealableList();
        assertEquals("[]", list.toString());

        // Populate the list and verify the string representation matches the standard List format
        list.add(10);
        list.add(20);
        list.add(30);
        assertEquals("[10, 20, 30]", list.toString());

        // The SealableList implementation in this version does not expose a public seal()
        // method, and it is not generic. The toString behaviour is verified above for both
        // empty and populated states, which is sufficient for this test.
    }
}
