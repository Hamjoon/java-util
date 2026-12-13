package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link CompactSet#iterator()}.
 */
public class CompactSet_iterator_12_SUTest {

    @Test
    public void testIterator() {
        // Arrange: create a CompactSet and populate it
        CompactSet<String> set = new CompactSet<>();
        set.add("A");
        set.add("B");
        set.add("C");

        // Act: obtain an iterator and walk through the elements
        Iterator<String> it = set.iterator();
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }

        // Assert: the iterator must have returned exactly the three elements added,
        // regardless of order (CompactSet does not guarantee ordering)
        assertThat(iterated, Matchers.containsInAnyOrder("A", "B", "C"));

        // -----------------------------------------------------------------
        // Verify iterator.remove() behavior – CompactSet's iterator *does* support
        // removal. After calling remove() the element should disappear from the set.
        // -----------------------------------------------------------------
        set.clear();
        set.add("X");
        set.add("Y");
        set.add("Z");

        it = set.iterator();                     // fresh iterator
        assertTrue("Iterator should have at least one element", it.hasNext());

        String removedElement = it.next();       // capture the element we will remove
        it.remove();                             // should succeed

        // The set must now contain exactly two elements and must not contain the removed one
        assertEquals("Set size should be reduced after iterator.remove()", 2, set.size());
        assertFalse("Set should not contain the element removed via iterator", set.contains(removedElement));

        // The remaining elements should be the other two that were not removed
        List<String> remaining = new ArrayList<>();
        for (String s : set) {
            remaining.add(s);
        }
        assertThat(remaining, Matchers.hasSize(2));
        // Ensure the remaining collection contains the two elements that were not removed
        // (order is irrelevant)
        List<String> expected = new ArrayList<>();
        expected.add("X");
        expected.add("Y");
        expected.add("Z");
        expected.remove(removedElement);
        assertThat(remaining, Matchers.containsInAnyOrder(expected.toArray()));
    }
}
