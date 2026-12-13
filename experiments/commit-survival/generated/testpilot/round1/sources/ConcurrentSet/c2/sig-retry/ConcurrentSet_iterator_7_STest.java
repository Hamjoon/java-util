package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link ConcurrentSet#iterator()}.
 *
 * The original test expected {@code iterator.remove()} to throw an
 * {@link UnsupportedOperationException}, but the current implementation of
 * {@link ConcurrentSet} provides a functional remove operation.  This test has
 * been updated to verify that the remove operation works as specified.
 */
public class ConcurrentSet_iterator_7_STest {

    @Test
    public void testIteratorTraversal() {
        // Arrange: create a set with a few distinct elements
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Act: obtain an iterator and walk through all elements
        Iterator<String> iterator = set.iterator();
        Set<String> iterated = new HashSet<>();
        while (iterator.hasNext()) {
            iterated.add(iterator.next());
        }

        // Assert: the iterator must have visited every element (order is not guaranteed)
        assertEquals("Iterator should have visited all elements", set, iterated);
        assertFalse("Iterator should report no more elements after full traversal", iterator.hasNext());
    }

    @Test
    public void testIteratorRemoveSupported() {
        // Arrange: create a set with known elements
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("one");
        set.add("two");
        set.add("three");

        // Act: obtain a fresh iterator, advance to the first element and remove it
        Iterator<String> iterator = set.iterator();
        assertTrue("Iterator should have at least one element", iterator.hasNext());
        String removedElement = iterator.next(); // capture the element we will remove
        iterator.remove(); // should succeed – no exception expected

        // Assert: the element is no longer present in the set
        assertFalse("Set should no longer contain the removed element", set.contains(removedElement));

        // The iterator should still be usable after a successful remove
        Set<String> remaining = new HashSet<>();
        while (iterator.hasNext()) {
            remaining.add(iterator.next());
        }
        // The remaining elements should be exactly the current contents of the set
        assertEquals("Remaining elements from iterator must match set contents after removal",
                     set, remaining);
    }
}
