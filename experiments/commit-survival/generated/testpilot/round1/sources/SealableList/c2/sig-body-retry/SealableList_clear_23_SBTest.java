package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests the basic {@code clear()} functionality of {@link SealableList}.
 * The current version of {@code SealableList} does not expose a {@code seal()}
 * operation, so this test only verifies that {@code clear()} correctly empties
 * the list when it is mutable.
 */
public class SealableList_clear_23_SBTest {

    @Test
    @SuppressWarnings("unchecked")
    public void testClear() {
        // create a SealableList backed by a mutable ArrayList
        List<Integer> backing = new ArrayList<>();
        // The constructor of SealableList is not generic, so we use a raw type
        // and cast to the generic type we need.
        SealableList<Integer> list = (SealableList<Integer>) new SealableList(backing);

        // populate the list and verify size before clear
        list.add(1);
        list.add(2);
        assertEquals("List should contain two elements before clear", 2, list.size());

        // clear when not sealed – should empty the list without exception
        list.clear();
        assertEquals("List should be empty after clear", 0, list.size());

        // The current implementation does not support sealing, so we only verify
        // that clear works on a normal mutable list.
    }
}
