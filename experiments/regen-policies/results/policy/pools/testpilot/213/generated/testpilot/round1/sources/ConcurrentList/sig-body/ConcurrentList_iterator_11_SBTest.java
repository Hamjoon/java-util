package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Tests for {@link ConcurrentList#iterator()}.
 */
public class ConcurrentList_iterator_11_SBTest {

    @Test
    public void testIterator() {
        // Create a ConcurrentList and populate it with two elements.
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("first");
        list.add("second");

        // Obtain an iterator – this should capture a snapshot of the current state.
        Iterator<String> snapshotIter = list.iterator();

        // Mutate the original list after the iterator has been created.
        list.add("third");
        list.remove("first");

        // Collect the elements produced by the snapshot iterator.
        List<String> iterated = new ArrayList<>();
        while (snapshotIter.hasNext()) {
            iterated.add(snapshotIter.next());
        }

        // The iterator must reflect the state of the list at the moment of its creation,
        // i.e., it should contain only "first" and "second" in that order.
        List<String> expected = new ArrayList<>();
        expected.add("first");
        expected.add("second");
        assertEquals("Iterator should return a snapshot of the list at creation time", expected, iterated);

        // Verify that a fresh iterator sees the updated list.
        Iterator<String> freshIter = list.iterator();
        List<String> freshIterated = new ArrayList<>();
        freshIter.forEachRemaining(freshIterated::add);
        List<String> expectedFresh = new ArrayList<>();
        expectedFresh.add("second");
        expectedFresh.add("third");
        assertEquals("New iterator should reflect the current list contents", expectedFresh, freshIterated);

        // Ensure that an iterator on an empty ConcurrentList yields no elements.
        ConcurrentList<Integer> empty = new ConcurrentList<>();
        Iterator<Integer> emptyIter = empty.iterator();
        assertFalse("Iterator on empty list should have no next element", emptyIter.hasNext());
    }
}
