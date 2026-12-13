package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

public class SealableList_clear_23_SBTest {

    @Test
    public void testClear() {
        // create a SealableList backed by a mutable ArrayList
        List<Integer> backing = new ArrayList<>();
        SealableList<Integer> list = new SealableList<>(backing);

        // populate the list and verify size before clear
        list.add(1);
        list.add(2);
        assertEquals("List should contain two elements before clear", 2, list.size());

        // clear when not sealed – should empty the list without exception
        list.clear();
        assertEquals("List should be empty after clear", 0, list.size());

        // seal the list and verify that clear now throws IllegalStateException
        list.seal();
        try {
            list.clear();
            fail("Expected IllegalStateException when calling clear on a sealed list");
        } catch (IllegalStateException expected) {
            // expected exception – test passes
        }
    }
}
