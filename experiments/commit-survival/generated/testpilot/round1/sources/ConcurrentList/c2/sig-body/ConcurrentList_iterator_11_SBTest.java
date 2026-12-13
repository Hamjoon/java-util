package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Tests for {@link ConcurrentList#iterator()}.
 */
public class ConcurrentList_iterator_11_SBTest {

    @Test
    public void testIterator() {
        // Create a ConcurrentList and populate it
        ConcurrentList<Integer> clist = new ConcurrentList<>();
        clist.add(1);
        clist.add(2);
        clist.add(3);

        // Obtain an iterator – this should be a snapshot of the current state
        Iterator<Integer> snapshotIter = clist.iterator();

        // Modify the original list after the iterator has been created
        clist.add(4);
        clist.remove(Integer.valueOf(2));

        // Collect elements from the snapshot iterator
        List<Integer> snapshotElements = new ArrayList<>();
        while (snapshotIter.hasNext()) {
            snapshotElements.add(snapshotIter.next());
        }

        // The snapshot iterator must contain the original three elements in order,
        // unaffected by later modifications to the ConcurrentList.
        assertThat(snapshotElements, Matchers.contains(1, 2, 3));

        // Verify that the underlying list reflects the modifications
        List<Integer> currentElements = new ArrayList<>();
        for (Integer i : clist) {
            currentElements.add(i);
        }
        assertThat(currentElements, Matchers.contains(1, 3, 4));

        // Ensure that calling remove on the snapshot iterator does not affect the original list
        Iterator<Integer> iterForRemove = clist.iterator(); // fresh snapshot
        assertTrue(iterForRemove.hasNext());
        iterForRemove.next(); // points to first element (1)
        iterForRemove.remove(); // removes from snapshot only

        // Original list must still contain its elements
        List<Integer> afterRemoveSnapshot = new ArrayList<>();
        for (Integer i : clist) {
            afterRemoveSnapshot.add(i);
        }
        assertThat(afterRemoveSnapshot, Matchers.contains(1, 3, 4));

        // Finally, verify iterator on an empty ConcurrentList yields no elements
        ConcurrentList<String> empty = new ConcurrentList<>();
        Iterator<String> emptyIter = empty.iterator();
        assertFalse(emptyIter.hasNext());
    }
}
