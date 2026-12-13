package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.NavigableSet;
import java.util.TreeSet;
import java.util.Iterator;

/**
 * Tests for {@link SealableNavigableSet#descendingSet()}.
 */
public class SealableNavigableSet_descendingSet_19_STest {

    @Test
    public void testDescendingSet() {
        // Create a mutable SealableNavigableSet backed by a TreeSet
        NavigableSet<Integer> backing = new TreeSet<>();
        // Explicitly specify the generic type on the constructor to avoid inference issues
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(backing);

        // Populate the set
        set.add(1);
        set.add(2);
        set.add(3);

        // Obtain the descending view
        NavigableSet<Integer> descending = set.descendingSet();

        // Verify size and contents are identical (just order differs)
        assertEquals(3, descending.size());
        assertTrue(descending.containsAll(set));

        // Verify ordering – iterator should return elements in reverse natural order
        Iterator<Integer> it = descending.iterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(1), it.next());
        assertFalse(it.hasNext());

        // first() should be the greatest element, last() the smallest
        assertEquals(Integer.valueOf(3), descending.first());
        assertEquals(Integer.valueOf(1), descending.last());

        // Modifications through the descending view must affect the original set
        descending.add(0);               // adds the smallest element
        assertTrue(set.contains(0));
        assertEquals(Integer.valueOf(0), descending.last());

        // Removing via descending view must also remove from the original set
        descending.remove(2);
        assertFalse(set.contains(2));
        assertFalse(descending.contains(2));
        assertEquals(3, set.size());    // now contains 0,1,3

        // The descending view should stay consistent after modifications
        assertThat(descending, Matchers.contains(3, 1, 0));
    }
}
