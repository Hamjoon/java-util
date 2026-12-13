package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;

public class ConcurrentList_retainAll_22_SUTest {

    @Test
    public void testRetainAll() {
        // Setup a list with several elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList("one", "two", "three", "four"));

        // 1. Retain a subset of the elements
        boolean changed = list.retainAll(Arrays.asList("two", "four"));
        assertTrue("retainAll should report a change when elements are removed", changed);
        assertEquals("List should contain only the retained elements", 2, list.size());
        assertTrue(list.contains("two"));
        assertTrue(list.contains("four"));
        assertFalse(list.contains("one"));
        assertFalse(list.contains("three"));

        // 2. Retain the same collection again – no change expected
        changed = list.retainAll(Arrays.asList("two", "four"));
        assertFalse("retainAll should report no change when the collection is already a subset", changed);
        assertEquals("Size should remain unchanged", 2, list.size());

        // 3. Retain an empty collection – list should become empty
        changed = list.retainAll(Collections.emptyList());
        assertTrue("retainAll should report a change when all elements are removed", changed);
        assertTrue("List should be empty after retaining an empty collection", list.isEmpty());

        // 4. Retain an empty collection on an already empty list – no change
        changed = list.retainAll(Collections.emptyList());
        assertFalse("retainAll should report no change when both list and collection are empty", changed);
        assertTrue("List should still be empty", list.isEmpty());
    }
}
