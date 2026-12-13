package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Comparator;
import java.util.Iterator;

/**
 * Tests for {@link SealableNavigableSet#descendingIterator()}.
 */
public class SealableNavigableSet_descendingIterator_18_STest {

    @Test
    public void testDescendingIterator() {
        // Arrange: create a set with a known natural ordering.
        // SealableNavigableSet does not have a no‑arg constructor, so we provide a natural order comparator.
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(Comparator.naturalOrder());
        set.add(1);
        set.add(3);
        set.add(2);
        set.add(4);

        // Act: obtain a descending iterator.
        Iterator<Integer> descending = set.descendingIterator();

        // Assert: iterator should return elements in reverse natural order.
        int[] expected = {4, 3, 2, 1};
        int index = 0;
        while (descending.hasNext()) {
            Integer actual = descending.next();
            assertEquals("Element at position " + index + " is not as expected",
                         Integer.valueOf(expected[index]), actual);
            index++;
        }

        // All expected elements must have been visited.
        assertEquals("Iterator did not visit the expected number of elements",
                     expected.length, index);

        // After exhaustion, hasNext must be false.
        assertFalse("Iterator should report no more elements after full traversal", descending.hasNext());
    }
}
