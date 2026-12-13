package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentList_removeAll_21_SBTest {

    @Test
    public void testRemoveAll() {
        // Setup a ConcurrentList with three elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // Remove a subset of elements that are present
        List<String> toRemove = Arrays.asList("a", "c");
        boolean changed = list.removeAll(toRemove);
        assertTrue("removeAll should report a change when elements are removed", changed);
        assertEquals("List should contain only the element that was not removed", 1, list.size());
        assertEquals("Remaining element should be 'b'", "b", list.get(0));

        // Attempt to remove elements that are not present
        List<String> notPresent = Collections.singletonList("x");
        boolean changed2 = list.removeAll(notPresent);
        assertFalse("removeAll should report no change when nothing is removed", changed2);
        assertEquals("List size should remain unchanged", 1, list.size());

        // Remove the last remaining element
        boolean changed3 = list.removeAll(Collections.singletonList("b"));
        assertTrue("removeAll should report a change when the last element is removed", changed3);
        assertTrue("List should be empty after removing all elements", list.isEmpty());
    }
}
