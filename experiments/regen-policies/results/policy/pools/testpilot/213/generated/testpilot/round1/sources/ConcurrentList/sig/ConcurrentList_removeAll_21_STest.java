package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link ConcurrentList#removeAll(java.util.Collection)}.
 */
public class ConcurrentList_removeAll_21_STest {

    @Test
    public void testRemoveAll() {
        // Prepare a list with three distinct elements.
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // Remove a subset of the elements.
        List<String> toRemove = Arrays.asList("a", "c");
        boolean changed = list.removeAll(toRemove);
        assertTrue("removeAll should report a change when elements are removed", changed);
        assertEquals("List should contain only the element that was not removed", 1, list.size());
        assertEquals("Remaining element should be 'b'", "b", list.get(0));

        // Attempt to remove elements that are not present.
        List<String> notPresent = Collections.singletonList("x");
        changed = list.removeAll(notPresent);
        assertFalse("removeAll should report no change when nothing matches", changed);
        assertEquals("List size should remain unchanged", 1, list.size());

        // Remove the last remaining element.
        changed = list.removeAll(Collections.singletonList("b"));
        assertTrue("removeAll should report a change when the last element is removed", changed);
        assertTrue("List should be empty after removing all elements", list.isEmpty());
    }
}
