package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

public class ConcurrentSet_addAll_13_STest {

    @Test
    public void testAddAll() {
        // Create an empty ConcurrentSet and verify its initial state
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        assertTrue("Set should be empty initially", set.isEmpty());

        // Add a single element to have a baseline
        set.add(1);
        assertEquals("Set should contain exactly one element", 1, set.size());

        // First addAll: collection contains a duplicate (1) and new elements (2,3)
        List<Integer> first = Arrays.asList(1, 2, 3);
        boolean changedFirst = set.addAll(first);
        assertTrue("addAll must return true when new elements are added", changedFirst);
        assertEquals("Set should now contain three distinct elements", 3, set.size());
        assertTrue("Set should contain 1, 2, and 3", set.containsAll(Arrays.asList(1, 2, 3)));

        // Second addAll: collection contains only elements already present
        List<Integer> second = Arrays.asList(1, 2, 3);
        boolean changedSecond = set.addAll(second);
        assertFalse("addAll must return false when no new elements are added", changedSecond);
        assertEquals("Set size must remain unchanged after adding only duplicates", 3, set.size());

        // Verify that passing a null collection results in NullPointerException
        try {
            set.addAll(null);
            fail("addAll should throw NullPointerException when the argument collection is null");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
