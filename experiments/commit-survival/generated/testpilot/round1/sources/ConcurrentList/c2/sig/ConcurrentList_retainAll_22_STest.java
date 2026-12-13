package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ConcurrentList_retainAll_22_STest {

    @Test
    public void testRetainAll() {
        // Create a list with three elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // Retain only a subset of the elements
        List<String> retain = Arrays.asList("a", "c");
        boolean changed = list.retainAll(retain);

        // The list should have changed and now contain only the retained elements
        assertTrue("retainAll should report a change", changed);
        assertEquals("List size after retainAll", 2, list.size());
        assertTrue("List should contain 'a'", list.contains("a"));
        assertTrue("List should contain 'c'", list.contains("c"));
        assertFalse("List should not contain 'b'", list.contains("b"));

        // Calling retainAll with the same collection again should report no change
        boolean changedAgain = list.retainAll(retain);
        assertFalse("retainAll should report no change when list already matches", changedAgain);
        assertEquals("List size should remain unchanged", 2, list.size());

        // Retain with an empty collection should clear the list
        boolean cleared = list.retainAll(Collections.emptyList());
        assertTrue("retainAll should report a change when clearing the list", cleared);
        assertTrue("List should be empty after retaining an empty collection", list.isEmpty());
    }
}
