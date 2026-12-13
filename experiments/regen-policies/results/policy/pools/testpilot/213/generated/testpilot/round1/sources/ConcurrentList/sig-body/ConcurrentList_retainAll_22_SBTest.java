package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link ConcurrentList#retainAll(java.util.Collection)}.
 */
public class ConcurrentList_retainAll_22_SBTest {

    @Test
    public void testRetainAll() {
        // Setup a list with three distinct elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // Retain only a subset of the elements
        List<String> toRetain = Arrays.asList("a", "c");
        boolean changed = list.retainAll(toRetain);

        // The operation should report a change and the list should now contain only the retained elements
        assertTrue("retainAll should return true when the list is modified", changed);
        assertEquals("List size after retainAll should be 2", 2, list.size());
        assertTrue("List should contain 'a' after retainAll", list.contains("a"));
        assertTrue("List should contain 'c' after retainAll", list.contains("c"));
        assertFalse("List should not contain 'b' after retainAll", list.contains("b"));

        // Calling retainAll with a collection that already contains all current elements should not modify the list
        List<String> superset = Arrays.asList("a", "c", "d");
        boolean unchanged = list.retainAll(superset);

        // The operation should report no change and the list should stay the same
        assertFalse("retainAll should return false when the list is not modified", unchanged);
        assertEquals("List size should remain 2 after a no‑op retainAll", 2, list.size());
        assertTrue("List should still contain 'a' after a no‑op retainAll", list.contains("a"));
        assertTrue("List should still contain 'c' after a no‑op retainAll", list.contains("c"));
    }
}
