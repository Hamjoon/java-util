package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.*;

public class ConcurrentList_removeAll_21_STest {

    @Test
    public void testRemoveAll() {
        // Setup a ConcurrentList with known elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3, 4, 5));

        // Remove a collection that partially matches the list
        Collection<Integer> toRemove = Arrays.asList(2, 4, 6);
        boolean changed = list.removeAll(toRemove);

        // Verify that the method reports a change and the list now contains only the expected elements
        assertTrue("removeAll should return true when elements are removed", changed);
        assertEquals("List size should be reduced after removal", 3, list.size());
        assertThat("List should contain the remaining elements", list, Matchers.containsInAnyOrder(1, 3, 5));

        // Attempt to remove a collection that has no matching elements
        Collection<Integer> noMatch = Collections.singleton(10);
        boolean changedAgain = list.removeAll(noMatch);

        // Verify that no change is reported and the list remains unchanged
        assertFalse("removeAll should return false when no elements are removed", changedAgain);
        assertEquals("List size should remain unchanged when nothing is removed", 3, list.size());

        // Verify that passing a null collection throws NullPointerException
        try {
            list.removeAll(null);
            fail("Expected NullPointerException when passing null to removeAll");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}
